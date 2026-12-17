package dev.emlabs.cardly.presentation.cardscan

sealed interface CardScanEvent {
    data object LaunchCardScanner : CardScanEvent
    data class ShowMessage(val message: String) : CardScanEvent
    data object NavigateToLogin : CardScanEvent
}
