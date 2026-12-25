package com.yana.echo.feature.auth.impl.domain

import com.yana.echo.feature.auth.api.AuthProblem
import com.yana.echo.feature.auth.api.AuthRepository
import com.yana.echo.feature.auth.api.AuthResult
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class AuthenticateTest {
    private val repository = FakeRepository()
    private val authenticate = Authenticate(repository)

    @Test
    fun rejectsInvalidEmailBeforeCallingRepository() = runTest {
        assertEquals(AuthResult.Failed(AuthProblem.InvalidEmail), authenticate("wrong", "password", false))
        assertNull(repository.email)
    }

    @Test
    fun rejectsEmptyPassword() = runTest {
        assertEquals(AuthResult.Failed(AuthProblem.MissingPassword), authenticate("test@example.com", "", false))
        assertNull(repository.email)
    }

    @Test
    fun rejectsShortRegistrationPassword() = runTest {
        assertEquals(AuthResult.Failed(AuthProblem.WeakPassword), authenticate("test@example.com", "abcde", true))
        assertNull(repository.email)
    }

    @Test
    fun trimsEmailAndPreservesPasswordForSignIn() = runTest {
        assertEquals(AuthResult.SignedIn(1000), authenticate(" test@example.com ", " password ", false))
        assertEquals("test@example.com", repository.email)
        assertEquals(" password ", repository.password)
    }

    @Test
    fun propagatesEmailConfirmationDuringRegistration() = runTest {
        assertEquals(AuthResult.ConfirmEmail, authenticate("test@example.com", "abcdef", true))
        assertEquals("test@example.com", repository.email)
    }

    private class FakeRepository : AuthRepository {
        var email: String? = null
        var password: String? = null

        override suspend fun signIn(email: String, password: String): AuthResult {
            this.email = email
            this.password = password
            return AuthResult.SignedIn(1000)
        }

        override suspend fun signUp(email: String, password: String): AuthResult {
            this.email = email
            return AuthResult.ConfirmEmail
        }

        override suspend fun restore(): AuthResult = AuthResult.SignedOut

        override suspend fun signOut(): AuthResult = AuthResult.SignedOut
    }
}
