package dev.emlabs.cardly.presentation.cardscan

import dev.emlabs.cardly.domain.model.GreetingPeriod
import dev.emlabs.cardly.presentation.components.AlertDialogState

data class CardScanUiState(
    val userEmail: String = "",
    val greetingPeriod: GreetingPeriod = GreetingPeriod.MORNING,
    val cardDigits: String = "",
    val isSaving: Boolean = false,
    val showLogoutConfirmation: Boolean = false,
    val alertDialog: AlertDialogState? = null
) {
    val canSave: Boolean
        get() = cardDigits.length == 16 && !isSaving
}
