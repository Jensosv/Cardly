package dev.emlabs.cardly.domain.usecase

import dev.emlabs.cardly.domain.model.AppResult
import dev.emlabs.cardly.domain.model.Card
import dev.emlabs.cardly.domain.model.DomainError

class ValidateCardNumberUseCase {
    operator fun invoke(rawPan: String): AppResult<Card> {
        val normalized = rawPan.replace("\\s".toRegex(), "")
        if (normalized.isEmpty()) {
            return AppResult.Error(DomainError.EmptyCardNumber)
        }
        if (normalized.length != CARD_LENGTH || !normalized.all { it.isDigit() }) {
            return AppResult.Error(DomainError.InvalidCardFormat(normalized))
        }
        return AppResult.Success(Card(pan = normalized))
    }

    companion object {
        const val CARD_LENGTH = 16
    }
}
