package dev.emlabs.cardly.domain.usecase

import dev.emlabs.cardly.domain.repository.AuthRepository

class LogoutUseCase(
    private val authRepository: AuthRepository
) {
    suspend operator fun invoke() {
        authRepository.logout()
    }
}
