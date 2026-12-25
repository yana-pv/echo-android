package com.yana.echo.feature.auth.impl.presentation

import androidx.lifecycle.viewModelScope
import com.yana.echo.core.common.mvi.MviViewModel
import com.yana.echo.feature.auth.api.AuthProblem
import com.yana.echo.feature.auth.api.AuthRepository
import com.yana.echo.feature.auth.api.AuthResult
import com.yana.echo.feature.auth.impl.domain.Authenticate
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

data class AuthState(
    val restoring: Boolean = true,
    val busy: Boolean = false,
    val signedIn: Boolean = false,
    val confirmationRequired: Boolean = false,
    val problem: AuthProblem? = null
)

sealed interface AuthIntent {
    class Submit(val email: String, val password: String, val register: Boolean) : AuthIntent
    data object Restore : AuthIntent
    data object SignOut : AuthIntent
    data object ClearMessage : AuthIntent
}

class AuthViewModel(private val repository: AuthRepository) :
    MviViewModel<AuthState, AuthIntent, Nothing>(AuthState()) {

    private val authenticate = Authenticate(repository)
    private var refreshJob: Job? = null

    init {
        onIntent(AuthIntent.Restore)
    }

    override fun onIntent(intent: AuthIntent) {
        when (intent) {
            is AuthIntent.Submit -> launchRequest { authenticate(intent.email, intent.password, intent.register) }
            AuthIntent.SignOut -> launchRequest { repository.signOut() }
            AuthIntent.Restore -> launchRequest(clearOnFailure = true) { repository.restore() }
            AuthIntent.ClearMessage -> updateState { it.copy(problem = null, confirmationRequired = false) }
        }
    }

    private fun launchRequest(clearOnFailure: Boolean = false, request: suspend () -> AuthResult) {
        if (state.value.busy) return
        refreshJob?.cancel()
        updateState { it.copy(busy = true, problem = null, confirmationRequired = false) }
        viewModelScope.launch {
            val result = request()
            updateState { previous ->
                when (result) {
                    is AuthResult.SignedIn -> AuthState(restoring = false, signedIn = true)
                    AuthResult.SignedOut -> AuthState(restoring = false)
                    AuthResult.ConfirmEmail -> AuthState(restoring = false, confirmationRequired = true)
                    is AuthResult.Failed -> AuthState(
                        restoring = false,
                        signedIn = previous.signedIn && !clearOnFailure,
                        problem = result.problem
                    )
                }
            }
            if (result is AuthResult.SignedIn) scheduleRefresh(result.refreshInMillis)
        }
    }

    private fun scheduleRefresh(afterMillis: Long) {
        refreshJob = viewModelScope.launch {
            delay(afterMillis)
            refreshJob = null
            onIntent(AuthIntent.Restore)
        }
    }
}
