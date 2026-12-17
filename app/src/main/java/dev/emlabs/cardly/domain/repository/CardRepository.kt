package dev.emlabs.cardly.domain.repository

import dev.emlabs.cardly.domain.model.AppResult
import dev.emlabs.cardly.domain.model.Card

interface CardRepository {
    suspend fun registerCard(card: Card): AppResult<Unit>
}
