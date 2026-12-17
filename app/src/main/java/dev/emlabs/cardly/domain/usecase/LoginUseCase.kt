package dev.emlabs.cardly.domain.usecase

import dev.emlabs.cardly.domain.model.AppResult
import dev.emlabs.cardly.domain.model.DomainError
import dev.emlabs.cardly.domain.model.UserSession
import dev.emlabs.cardly.domain.repository.AuthRepository

class LoginUseCase(
    private val authRepository: AuthRepository
) {
    suspend operator fun invoke(email: String, password: String): AppResult<UserSession> {
        val trimmedEmail = email.trim()
        if (trimmedEmail.isBlank()) {
            return AppResult.Error(DomainError.EmptyEmail)
        }
        if (password.isBlank()) {
            return AppResult.Error(DomainError.EmptyPassword)
        }
        return authRepository.login(trimmedEmail, password)
    }
}
