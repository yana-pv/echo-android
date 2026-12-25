package com.yana.echo.feature.auth.impl.data

import android.content.Context
import com.yana.echo.feature.auth.api.AuthProblem
import com.yana.echo.feature.auth.api.AuthRepository
import com.yana.echo.feature.auth.api.AuthResult
import java.io.IOException
import java.security.GeneralSecurityException
import java.time.Instant
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import kotlinx.serialization.SerializationException
import kotlinx.serialization.json.Json
import retrofit2.HttpException
import retrofit2.Retrofit

fun createAuthRepository(
    context: Context,
    configured: Boolean,
    retrofit: () -> Retrofit,
    clearAccountData: suspend (String) -> Unit
): AuthRepository = SupabaseAuthRepository(
    SessionStore(context.applicationContext),
    configured,
    serviceFactory = { retrofit().create(AuthService::class.java) },
    clearAccountData = clearAccountData
)

internal class SupabaseAuthRepository(
    private val store: SessionStore,
    private val configured: Boolean,
    serviceFactory: () -> AuthService,
    private val clearAccountData: suspend (String) -> Unit
) : AuthRepository {
    private val service by lazy(serviceFactory)
    private val lock = Mutex()

    override suspend fun signIn(email: String, password: String): AuthResult = execute {
        if (!configured) return@execute failed(AuthProblem.MissingConfiguration)
        persist(service.signIn(Credentials(email, password)))
    }

    override suspend fun signUp(email: String, password: String): AuthResult = execute {
        if (!configured) return@execute failed(AuthProblem.MissingConfiguration)
        val response = service.signUp(Credentials(email, password))
        if (response.accessToken == null) AuthResult.ConfirmEmail else persist(response)
    }

    override suspend fun restore(): AuthResult = execute {
        val session = store.read() ?: return@execute AuthResult.SignedOut
        val secondsLeft = session.expiresAt - now()
        if (secondsLeft > REFRESH_MARGIN) return@execute active(session)
        if (!configured) return@execute failed(AuthProblem.MissingConfiguration)

        try {
            persist(service.refresh(RefreshRequest(session.refreshToken)), session.userId)
        } catch (error: HttpException) {
            if (!error.isInvalidRefresh()) throw error
            store.clear()
            clearAccountData(session.userId)
            AuthResult.SignedOut
        }
    }

    override suspend fun signOut(): AuthResult = execute {
        val session = store.read() ?: return@execute AuthResult.SignedOut
        withContext(NonCancellable) {
            store.clear()
            clearAccountData(session.userId)
        }
        if (configured) revoke(session)
        AuthResult.SignedOut
    }

    private suspend fun revoke(session: Session) {
        try {
            val token = if (session.expiresAt > now()) {
                session.accessToken
            } else {
                service.refresh(RefreshRequest(session.refreshToken)).accessToken ?: return
            }
            service.signOut("Bearer " + token)
        } catch (_: IOException) {
            // Локальная сессия уже удалена.
        } catch (_: HttpException) {
            // Supabase мог уже отозвать сессию.
        } catch (_: SerializationException) {
            // Ответ сервера не требуется для локального выхода.
        }
    }

    private suspend fun persist(response: SessionResponse, previousUserId: String? = null): AuthResult {
        val session = response.toSession(now(), previousUserId) ?: return failed(AuthProblem.Service)
        withContext(NonCancellable) { store.write(session) }
        return active(session)
    }

    private fun active(session: Session): AuthResult.SignedIn {
        val secondsToRefresh = (session.expiresAt - now() - REFRESH_MARGIN).coerceAtLeast(1L)
        return AuthResult.SignedIn(secondsToRefresh * MILLIS_PER_SECOND)
    }

    private suspend fun execute(operation: suspend () -> AuthResult): AuthResult =
        withContext(Dispatchers.IO) {
            lock.withLock {
                try {
                    operation()
                } catch (error: HttpException) {
                    failed(error.problem())
                } catch (_: GeneralSecurityException) {
                    failed(AuthProblem.Storage)
                } catch (_: SerializationException) {
                    failed(AuthProblem.Service)
                } catch (_: IOException) {
                    failed(AuthProblem.Network)
                }
            }
        }

    private fun now(): Long = Instant.now().epochSecond

    private fun failed(problem: AuthProblem) = AuthResult.Failed(problem)

    private companion object {
        const val REFRESH_MARGIN = 30L
        const val MILLIS_PER_SECOND = 1000L
    }
}

private const val HTTP_UNAUTHORIZED = 401
private const val HTTP_TOO_MANY_REQUESTS = 429
private val invalidRefreshCodes = setOf("refresh_token_not_found", "refresh_token_already_used", "session_not_found")
private val errorJson = Json { ignoreUnknownKeys = true }

private fun HttpException.isInvalidRefresh(): Boolean =
    code() == HTTP_UNAUTHORIZED || authCode() in invalidRefreshCodes

private fun HttpException.problem(): AuthProblem = when (authCode()) {
    "invalid_credentials" -> AuthProblem.InvalidCredentials
    "email_not_confirmed" -> AuthProblem.EmailNotConfirmed
    "weak_password" -> AuthProblem.WeakPassword
    "email_exists", "user_already_exists" -> AuthProblem.EmailInUse
    else -> if (code() == HTTP_TOO_MANY_REQUESTS) AuthProblem.RateLimited else AuthProblem.Service
}

private fun HttpException.authCode(): String? = runCatching {
    val body = response()?.errorBody()?.use { it.string() } ?: return null
    val error = errorJson.decodeFromString<AuthError>(body)
    error.errorCode ?: error.code
}.getOrNull()
