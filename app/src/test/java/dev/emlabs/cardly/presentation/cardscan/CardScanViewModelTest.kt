package dev.emlabs.cardly.presentation.cardscan

import dev.emlabs.cardly.domain.model.AppResult
import dev.emlabs.cardly.domain.model.Card
import dev.emlabs.cardly.domain.model.DomainError
import dev.emlabs.cardly.domain.model.GreetingPeriod
import dev.emlabs.cardly.domain.model.UserSession
import dev.emlabs.cardly.domain.repository.AuthRepository
import dev.emlabs.cardly.domain.repository.CardRepository
import dev.emlabs.cardly.domain.usecase.GetGreetingPeriodUseCase
import dev.emlabs.cardly.domain.usecase.LogoutUseCase
import dev.emlabs.cardly.domain.usecase.ObserveActiveSessionUseCase
import dev.emlabs.cardly.domain.usecase.RegisterCardUseCase
import dev.emlabs.cardly.domain.usecase.ValidateCardNumberUseCase
import dev.emlabs.cardly.presentation.components.AlertType
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class CardScanViewModelTest {

    private val testDispatcher = StandardTestDispatcher()

    private class FakeAuthRepo : AuthRepository {
        val session = MutableStateFlow<UserSession?>(UserSession("demo@emlabs.dev"))
        override fun observeActiveSession(): Flow<UserSession?> = session
        override suspend fun login(email: String, password: String): AppResult<UserSession> =
            AppResult.Success(UserSession(email))
        override suspend fun logout() {
            session.value = null
        }
    }

    private class FakeCardRepo(
        var result: AppResult<Unit> = AppResult.Success(Unit)
    ) : CardRepository {
        override suspend fun registerCard(card: Card): AppResult<Unit> = result
    }

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `updates card digits on scan outcome and clears after successful save`() = runTest {
        val authRepo = FakeAuthRepo()
        val cardRepo = FakeCardRepo(AppResult.Success(Unit))
        val viewModel = CardScanViewModel(
            observeActiveSessionUseCase = ObserveActiveSessionUseCase(authRepo),
            getGreetingPeriodUseCase = GetGreetingPeriodUseCase { 9 },
            registerCardUseCase = RegisterCardUseCase(ValidateCardNumberUseCase(), cardRepo),
            logoutUseCase = LogoutUseCase(authRepo)
        )
        advanceUntilIdle()

        assertEquals("demo@emlabs.dev", viewModel.uiState.value.userEmail)
        assertEquals(GreetingPeriod.MORNING, viewModel.uiState.value.greetingPeriod)

        viewModel.onScannerOutcome(CardScannerOutcome.Scanned("5241 8900 1234 5678"))
        assertEquals("5241890012345678", viewModel.uiState.value.cardDigits)
        assertTrue(viewModel.uiState.value.canSave)

        viewModel.onSaveClick()
        advanceUntilIdle()

        assertEquals("", viewModel.uiState.value.cardDigits)
        assertFalse(viewModel.uiState.value.isSaving)
        assertEquals(AlertType.SUCCESS, viewModel.uiState.value.alertDialog?.type)
    }

    @Test
    fun `shows warning dialog when network is unavailable`() = runTest {
        val authRepo = FakeAuthRepo()
        val cardRepo = FakeCardRepo(AppResult.Error(DomainError.NetworkUnavailable))
        val viewModel = CardScanViewModel(
            observeActiveSessionUseCase = ObserveActiveSessionUseCase(authRepo),
            getGreetingPeriodUseCase = GetGreetingPeriodUseCase { 15 },
            registerCardUseCase = RegisterCardUseCase(ValidateCardNumberUseCase(), cardRepo),
            logoutUseCase = LogoutUseCase(authRepo)
        )

        viewModel.onCardDigitsChange("5241890012345678")
        viewModel.onSaveClick()
        advanceUntilIdle()

        assertEquals(GreetingPeriod.AFTERNOON, viewModel.uiState.value.greetingPeriod)
        assertEquals(AlertType.WARNING, viewModel.uiState.value.alertDialog?.type)
        assertEquals("5241890012345678", viewModel.uiState.value.cardDigits)
    }
}
