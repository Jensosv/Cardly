package dev.emlabs.cardly.presentation.login

sealed interface LoginEvent {
    data object NavigateToCardScan : LoginEvent
}
