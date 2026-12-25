package com.yana.echo.feature.auth.impl.domain

import com.yana.echo.feature.auth.api.AuthProblem
import com.yana.echo.feature.auth.api.AuthRepository
import com.yana.echo.feature.auth.api.AuthResult

internal class Authenticate(private val repository: AuthRepository) {
    suspend operator fun invoke(email: String, password: String, register: Boolean): AuthResult {
        val address = email.trim()
        return when {
            !EMAIL.matches(address) -> AuthResult.Failed(AuthProblem.InvalidEmail)
            password.isEmpty() -> AuthResult.Failed(AuthProblem.MissingPassword)
            register && password.length < MIN_PASSWORD_LENGTH -> AuthResult.Failed(AuthProblem.WeakPassword)
            register -> repository.signUp(address, password)
            else -> repository.signIn(address, password)
        }
    }

    private companion object {
        val EMAIL = Regex("""[^@\s]+@[^@\s]+\.[^@\s]+""")
        const val MIN_PASSWORD_LENGTH = 6
    }
}
