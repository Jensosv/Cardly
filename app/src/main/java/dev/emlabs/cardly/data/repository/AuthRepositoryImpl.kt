package dev.emlabs.cardly.data.repository

import dev.emlabs.cardly.BuildConfig
import dev.emlabs.cardly.data.local.SessionDataStore
import dev.emlabs.cardly.domain.model.AppResult
import dev.emlabs.cardly.domain.model.DomainError
import dev.emlabs.cardly.domain.model.UserSession
import dev.emlabs.cardly.domain.repository.AuthRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class AuthRepositoryImpl(
    private val sessionDataStore: SessionDataStore,
    private val expectedEmail: String = BuildConfig.DEMO_EMAIL,
    private val expectedPassword: String = BuildConfig.DEMO_PASSWORD
) : AuthRepository {

    override fun observeActiveSession(): Flow<UserSession?> {
        return sessionDataStore.activeEmailFlow.map { email ->
            email?.let { UserSession(email = it) }
        }
    }

    override suspend fun login(email: String, password: String): AppResult<UserSession> {
        return if (email == expectedEmail && password == expectedPassword) {
            sessionDataStore.saveEmail(email)
            AppResult.Success(UserSession(email = email))
        } else {
            AppResult.Error(DomainError.InvalidCredentials)
        }
    }

    override suspend fun logout() {
        sessionDataStore.clear()
    }
}
