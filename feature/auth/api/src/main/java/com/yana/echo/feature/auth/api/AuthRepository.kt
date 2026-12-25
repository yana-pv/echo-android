package com.yana.echo.feature.auth.api

interface AuthRepository {
    suspend fun signIn(email: String, password: String): AuthResult
    suspend fun signUp(email: String, password: String): AuthResult
    suspend fun restore(): AuthResult
    suspend fun signOut(): AuthResult
}

sealed interface AuthResult {
    data class SignedIn(val refreshInMillis: Long) : AuthResult
    data object SignedOut : AuthResult
    data object ConfirmEmail : AuthResult
    data class Failed(val problem: AuthProblem) : AuthResult
}

enum class AuthProblem {
    InvalidEmail, MissingPassword, WeakPassword, InvalidCredentials, EmailNotConfirmed,
    EmailInUse, RateLimited, MissingConfiguration, Network, Storage, Service
}
