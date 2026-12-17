package dev.emlabs.cardly.presentation.cardscan

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dev.emlabs.cardly.domain.model.AppResult
import dev.emlabs.cardly.domain.model.DomainError
import dev.emlabs.cardly.domain.usecase.GetGreetingPeriodUseCase
import dev.emlabs.cardly.domain.usecase.LogoutUseCase
import dev.emlabs.cardly.domain.usecase.ObserveActiveSessionUseCase
import dev.emlabs.cardly.domain.usecase.RegisterCardUseCase
import dev.emlabs.cardly.presentation.components.AlertDialogState
import dev.emlabs.cardly.presentation.components.AlertType
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class CardScanViewModel(
    observeActiveSessionUseCase: ObserveActiveSessionUseCase,
    getGreetingPeriodUseCase: GetGreetingPeriodUseCase,
    private val registerCardUseCase: RegisterCardUseCase,
    private val logoutUseCase: LogoutUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(
        CardScanUiState(greetingPeriod = getGreetingPeriodUseCase())
    )
    val uiState: StateFlow<CardScanUiState> = _uiState.asStateFlow()

    private val _events = MutableSharedFlow<CardScanEvent>()
    val events: SharedFlow<CardScanEvent> = _events.asSharedFlow()

    init {
        observeActiveSessionUseCase()
            .onEach { session ->
                _uiState.update { it.copy(userEmail = session?.email.orEmpty()) }
            }
            .launchIn(viewModelScope)
    }

    fun onCardDigitsChange(digits: String) {
        val sanitized = digits.filter { it.isDigit() }.take(16)
        _uiState.update { it.copy(cardDigits = sanitized) }
    }

    fun onScanClick() {
        viewModelScope.launch {
            _events.emit(CardScanEvent.LaunchCardScanner)
        }
    }

    fun onScannerOutcome(outcome: CardScannerOutcome) {
        when (outcome) {
            is CardScannerOutcome.Scanned -> {
                val sanitized = outcome.pan.filter { it.isDigit() }.take(16)
                _uiState.update { it.copy(cardDigits = sanitized) }
            }
            CardScannerOutcome.Canceled -> {
                viewModelScope.launch {
                    _events.emit(CardScanEvent.ShowMessage("Escaneo cancelado"))
                }
            }
            is CardScannerOutcome.Failed -> {
                viewModelScope.launch {
                    _events.emit(CardScanEvent.ShowMessage("Escaneo fallido, inténtalo de nuevo"))
                }
            }
        }
    }

    fun onSaveClick() {
        val current = _uiState.value
        if (current.isSaving) return

        viewModelScope.launch {
            _uiState.update { it.copy(isSaving = true) }
            when (val result = registerCardUseCase(current.cardDigits)) {
                is AppResult.Success -> {
                    _uiState.update {
                        it.copy(
                            isSaving = false,
                            cardDigits = "",
                            alertDialog = AlertDialogState(
                                title = "Éxito",
                                message = "Número de tarjeta registrado correctamente.",
                                type = AlertType.SUCCESS
                            )
                        )
                    }
                }
                is AppResult.Error -> {
                    _uiState.update {
                        it.copy(
                            isSaving = false,
                            alertDialog = mapErrorToDialog(result.error)
                        )
                    }
                }
            }
        }
    }

    fun onLogoutClick() {
        _uiState.update { it.copy(showLogoutConfirmation = true) }
    }

    fun onDismissLogoutConfirmation() {
        _uiState.update { it.copy(showLogoutConfirmation = false) }
    }

    fun onConfirmLogout() {
        viewModelScope.launch {
            _uiState.update { it.copy(showLogoutConfirmation = false) }
            logoutUseCase()
            _events.emit(CardScanEvent.NavigateToLogin)
        }
    }

    fun onDismissDialog() {
        _uiState.update { it.copy(alertDialog = null) }
    }

    private fun mapErrorToDialog(error: DomainError): AlertDialogState {
        return when (error) {
            DomainError.EmptyCardNumber -> AlertDialogState(
                title = "Escaneo necesario",
                message = "Debe escanear o ingresar una tarjeta antes de guardar.",
                type = AlertType.ERROR
            )
            is DomainError.InvalidCardFormat -> AlertDialogState(
                title = "Error de formato",
                message = "El número de tarjeta ${error.rawPan} no tiene el formato correcto. Debe tener 16 dígitos.",
                type = AlertType.ERROR
            )
            DomainError.NetworkUnavailable -> AlertDialogState(
                title = "Sin conexión",
                message = "No se pudo conectar con el servidor. Verifica tu conexión a internet e inténtalo de nuevo.",
                type = AlertType.WARNING
            )
            is DomainError.ServerError -> AlertDialogState(
                title = "Error del servidor",
                message = "Error al registrar el número de tarjeta (HTTP ${error.statusCode}). Inténtalo de nuevo.",
                type = AlertType.ERROR
            )
            else -> AlertDialogState(
                title = "Error",
                message = "Error al registrar el número de tarjeta, inténtalo de nuevo.",
                type = AlertType.ERROR
            )
        }
    }
}
