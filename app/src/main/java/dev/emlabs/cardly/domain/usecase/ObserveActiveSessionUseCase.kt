package dev.emlabs.cardly.domain.usecase

import dev.emlabs.cardly.domain.model.UserSession
import dev.emlabs.cardly.domain.repository.AuthRepository
import kotlinx.coroutines.flow.Flow

class ObserveActiveSessionUseCase(
    private val authRepository: AuthRepository
) {
    operator fun invoke(): Flow<UserSession?> = authRepository.observeActiveSession()
}
