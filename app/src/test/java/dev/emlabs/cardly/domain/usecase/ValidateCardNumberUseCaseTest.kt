package dev.emlabs.cardly.domain.usecase

import dev.emlabs.cardly.domain.model.AppResult
import dev.emlabs.cardly.domain.model.Card
import dev.emlabs.cardly.domain.model.DomainError
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ValidateCardNumberUseCaseTest {

    private val useCase = ValidateCardNumberUseCase()

    @Test
    fun `returns Success when pan has 16 digits`() {
        val result = useCase("5241890012345678")
        assertEquals(AppResult.Success(Card("5241890012345678")), result)
    }

    @Test
    fun `strips spaces and returns Success when normalized pan has 16 digits`() {
        val result = useCase("5241 8900 1234 5678")
        assertEquals(AppResult.Success(Card("5241890012345678")), result)
    }

    @Test
    fun `returns EmptyCardNumber when blank`() {
        val result = useCase("   ")
        assertEquals(AppResult.Error(DomainError.EmptyCardNumber), result)
    }

    @Test
    fun `returns InvalidCardFormat when fewer than 16 digits`() {
        val result = useCase("52418900")
        assertTrue(result is AppResult.Error && result.error is DomainError.InvalidCardFormat)
    }

    @Test
    fun `returns InvalidCardFormat when contains letters`() {
        val result = useCase("52418900ABCD5678")
        assertTrue(result is AppResult.Error && result.error is DomainError.InvalidCardFormat)
    }
}
