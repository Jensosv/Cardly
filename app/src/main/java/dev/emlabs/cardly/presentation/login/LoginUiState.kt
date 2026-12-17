package dev.emlabs.cardly.presentation.login

import dev.emlabs.cardly.presentation.components.AlertDialogState

data class LoginUiState(
    val email: String = "",
    val password: String = "",
    val isPasswordVisible: Boolean = false,
    val emailError: String? = null,
    val passwordError: String? = null,
    val isLoading: Boolean = false,
    val alertDialog: AlertDialogState? = null
)
