package dev.emlabs.cardly.domain.usecase

import dev.emlabs.cardly.domain.model.AppResult
import dev.emlabs.cardly.domain.model.DomainError
import dev.emlabs.cardly.domain.model.UserSession
import dev.emlabs.cardly.domain.repository.AuthRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test

class LoginUseCaseTest {

    private class FakeAuthRepository(
        private val validEmail: String = "demo@emlabs.dev",
        private val validPassword: String = "cardly123"
    ) : AuthRepository {
        private val sessionFlow = MutableStateFlow<UserSession?>(null)

        override fun observeActiveSession(): Flow<UserSession?> = sessionFlow

        override suspend fun login(email: String, password: String): AppResult<UserSession> {
            return if (email == validEmail && password == validPassword) {
                val session = UserSession(email)
                sessionFlow.value = session
                AppResult.Success(session)
            } else {
                AppResult.Error(DomainError.InvalidCredentials)
            }
        }

        override suspend fun logout() {
            sessionFlow.value = null
        }
    }

    private val useCase = LoginUseCase(FakeAuthRepository())

    @Test
    fun `returns EmptyEmail when email is blank`() = runTest {
        val result = useCase("   ", "cardly123")
        assertEquals(AppResult.Error(DomainError.EmptyEmail), result)
    }

    @Test
    fun `returns EmptyPassword when password is blank`() = runTest {
        val result = useCase("demo@emlabs.dev", "")
        assertEquals(AppResult.Error(DomainError.EmptyPassword), result)
    }

    @Test
    fun `returns InvalidCredentials when credentials do not match`() = runTest {
        val result = useCase("demo@emlabs.dev", "wrong")
        assertEquals(AppResult.Error(DomainError.InvalidCredentials), result)
    }

    @Test
    fun `trims email and returns Success on valid credentials`() = runTest {
        val result = useCase("  demo@emlabs.dev  ", "cardly123")
        assertEquals(AppResult.Success(UserSession("demo@emlabs.dev")), result)
    }
}
