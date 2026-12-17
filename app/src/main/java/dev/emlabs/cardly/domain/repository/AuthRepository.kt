package dev.emlabs.cardly.domain.repository

import dev.emlabs.cardly.domain.model.AppResult
import dev.emlabs.cardly.domain.model.UserSession
import kotlinx.coroutines.flow.Flow

interface AuthRepository {
    fun observeActiveSession(): Flow<UserSession?>
    suspend fun login(email: String, password: String): AppResult<UserSession>
    suspend fun logout()
}
