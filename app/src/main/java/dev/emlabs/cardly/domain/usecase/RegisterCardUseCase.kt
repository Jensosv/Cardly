package dev.emlabs.cardly.domain.usecase

import dev.emlabs.cardly.domain.model.AppResult
import dev.emlabs.cardly.domain.repository.CardRepository

class RegisterCardUseCase(
    private val validateCardNumberUseCase: ValidateCardNumberUseCase,
    private val cardRepository: CardRepository
) {
    suspend operator fun invoke(rawPan: String): AppResult<Unit> {
        return when (val validation = validateCardNumberUseCase(rawPan)) {
            is AppResult.Error -> validation
            is AppResult.Success -> cardRepository.registerCard(validation.data)
        }
    }
}
