package dev.emlabs.cardly.presentation.login

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dev.emlabs.cardly.domain.model.AppResult
import dev.emlabs.cardly.domain.model.DomainError
import dev.emlabs.cardly.domain.usecase.LoginUseCase
import dev.emlabs.cardly.presentation.components.AlertDialogState
import dev.emlabs.cardly.presentation.components.AlertType
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class LoginViewModel(
    private val loginUseCase: LoginUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(LoginUiState())
    val uiState: StateFlow<LoginUiState> = _uiState.asStateFlow()

    private val _events = MutableSharedFlow<LoginEvent>()
    val events: SharedFlow<LoginEvent> = _events.asSharedFlow()

    fun onEmailChange(email: String) {
        _uiState.update { it.copy(email = email, emailError = null) }
    }

    fun onPasswordChange(password: String) {
        _uiState.update { it.copy(password = password, passwordError = null) }
    }

    fun onTogglePasswordVisibility() {
        _uiState.update { it.copy(isPasswordVisible = !it.isPasswordVisible) }
    }

    fun onDismissDialog() {
        _uiState.update { it.copy(alertDialog = null) }
    }

    fun onLoginClick() {
        val current = _uiState.value
        if (current.isLoading) return

        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, emailError = null, passwordError = null) }
            when (val result = loginUseCase(current.email, current.password)) {
                is AppResult.Success -> {
                    _uiState.update { it.copy(isLoading = false) }
                    _events.emit(LoginEvent.NavigateToCardScan)
                }
                is AppResult.Error -> {
                    handleLoginError(result.error)
                }
            }
        }
    }

    private fun handleLoginError(error: DomainError) {
        when (error) {
            DomainError.EmptyEmail -> {
                _uiState.update {
                    it.copy(isLoading = false, emailError = "Ingrese su correo electrónico")
                }
            }
            DomainError.EmptyPassword -> {
                _uiState.update {
                    it.copy(isLoading = false, passwordError = "Ingrese su contraseña")
                }
            }
            DomainError.InvalidCredentials -> {
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        alertDialog = AlertDialogState(
                            title = "Credenciales incorrectas",
                            message = "Las credenciales ingresadas son incorrectas. Por favor, inténtalo de nuevo.",
                            type = AlertType.ERROR
                        )
                    )
                }
            }
            else -> {
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        alertDialog = AlertDialogState(
                            title = "Error",
                            message = "No se pudo iniciar sesión. Inténtalo nuevamente.",
                            type = AlertType.ERROR
                        )
                    )
                }
            }
        }
    }
}
