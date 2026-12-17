package dev.emlabs.cardly.data.repository

import dev.emlabs.cardly.BuildConfig
import dev.emlabs.cardly.data.remote.CardApiClient
import dev.emlabs.cardly.data.remote.dto.RegisterCardRequestDto
import dev.emlabs.cardly.domain.model.AppResult
import dev.emlabs.cardly.domain.model.Card
import dev.emlabs.cardly.domain.repository.CardRepository
import kotlinx.coroutines.delay
import kotlin.time.Duration.Companion.milliseconds

class CardRepositoryImpl(
    private val cardApiClient: CardApiClient,
    private val apiBaseUrl: String = BuildConfig.CARD_API_BASE_URL,
    private val apiToken: String = BuildConfig.CARD_API_TOKEN
) : CardRepository {

    override suspend fun registerCard(card: Card): AppResult<Unit> {
        if (apiBaseUrl.isBlank()) {
            // Demo mode when no backend URL is configured in local.properties
            delay(500.milliseconds)
            return AppResult.Success(Unit)
        }
        val request = RegisterCardRequestDto(cardNumber = card.pan)
        return cardApiClient.registerCardNumber(token = apiToken, request = request)
    }
}
