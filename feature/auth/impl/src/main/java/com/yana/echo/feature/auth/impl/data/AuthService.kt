package com.yana.echo.feature.auth.impl.data

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import retrofit2.http.Body
import retrofit2.http.Header
import retrofit2.http.POST

internal interface AuthService {
    @POST("auth/v1/token?grant_type=password")
    suspend fun signIn(@Body credentials: Credentials): SessionResponse

    @POST("auth/v1/signup")
    suspend fun signUp(@Body credentials: Credentials): SessionResponse

    @POST("auth/v1/token?grant_type=refresh_token")
    suspend fun refresh(@Body request: RefreshRequest): SessionResponse

    @POST("auth/v1/logout?scope=local")
    suspend fun signOut(@Header("Authorization") authorization: String)
}

@Serializable
internal class Credentials(val email: String, val password: String)

@Serializable
internal class RefreshRequest(@SerialName("refresh_token") val token: String)

@Serializable
internal class SessionResponse(
    @SerialName("access_token") val accessToken: String? = null,
    @SerialName("refresh_token") val refreshToken: String? = null,
    @SerialName("expires_at") val expiresAt: Long? = null,
    @SerialName("expires_in") val expiresIn: Long? = null,
    val user: AuthUser? = null
)

@Serializable
internal class AuthUser(val id: String)

@Serializable
internal class AuthError(
    @SerialName("error_code") val errorCode: String? = null,
    val code: String? = null
)

internal fun SessionResponse.toSession(now: Long, previousUserId: String?): Session? {
    val userId = user?.id ?: previousUserId
    val expiry = expiresAt ?: expiresIn?.let { now + it }
    val sameUser = previousUserId == null || userId == previousUserId
    return when {
        !sameUser || userId.isNullOrBlank() -> null
        accessToken.isNullOrBlank() || refreshToken.isNullOrBlank() -> null
        expiry == null -> null
        else -> Session(userId, accessToken, refreshToken, expiry)
    }
}
