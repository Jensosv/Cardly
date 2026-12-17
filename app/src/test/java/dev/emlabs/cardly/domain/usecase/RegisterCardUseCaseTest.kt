package dev.emlabs.cardly.domain.usecase

import dev.emlabs.cardly.domain.model.AppResult
import dev.emlabs.cardly.domain.model.Card
import dev.emlabs.cardly.domain.model.DomainError
import dev.emlabs.cardly.domain.repository.CardRepository
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class RegisterCardUseCaseTest {

    private class FakeCardRepository(
        var nextResult: AppResult<Unit> = AppResult.Success(Unit)
    ) : CardRepository {
        var lastRegisteredCard: Card? = null

        override suspend fun registerCard(card: Card): AppResult<Unit> {
            lastRegisteredCard = card
            return nextResult
        }
    }

    @Test
    fun `does not call repository when card format is invalid`() = runTest {
        val repo = FakeCardRepository()
        val useCase = RegisterCardUseCase(ValidateCardNumberUseCase(), repo)

        val result = useCase("12345")

        assertEquals(AppResult.Error(DomainError.InvalidCardFormat("12345")), result)
        assertNull(repo.lastRegisteredCard)
    }

    @Test
    fun `delegates normalized card to repository when valid`() = runTest {
        val repo = FakeCardRepository()
        val useCase = RegisterCardUseCase(ValidateCardNumberUseCase(), repo)

        val result = useCase("5241 8900 1234 5678")

        assertEquals(AppResult.Success(Unit), result)
        assertEquals(Card("5241890012345678"), repo.lastRegisteredCard)
    }

    @Test
    fun `propagates network error from repository`() = runTest {
        val repo = FakeCardRepository(AppResult.Error(DomainError.NetworkUnavailable))
        val useCase = RegisterCardUseCase(ValidateCardNumberUseCase(), repo)

        val result = useCase("5241890012345678")

        assertEquals(AppResult.Error(DomainError.NetworkUnavailable), result)
    }
}
