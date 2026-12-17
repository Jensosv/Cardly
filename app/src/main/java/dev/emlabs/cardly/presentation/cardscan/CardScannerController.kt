package dev.emlabs.cardly.presentation.cardscan

import android.util.Log
import androidx.activity.ComponentActivity
import com.stripe.android.stripecardscan.cardscan.CardScanSheet
import com.stripe.android.stripecardscan.cardscan.CardScanSheetResult
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.asSharedFlow

sealed interface CardScannerOutcome {
    data class Scanned(val pan: String) : CardScannerOutcome
    data object Canceled : CardScannerOutcome
    data class Failed(val errorMessage: String?) : CardScannerOutcome
}

class CardScannerController(activity: ComponentActivity) : CardScanSheet.CardScanResultCallback {

    private val _outcomes = MutableSharedFlow<CardScannerOutcome>(extraBufferCapacity = 1)
    val outcomes: SharedFlow<CardScannerOutcome> = _outcomes.asSharedFlow()

    private val cardScanSheet: CardScanSheet = CardScanSheet.create(
        from = activity,
        cardScanSheetResultCallback = this,
        registry = activity.activityResultRegistry
    )

    fun launch() {
        cardScanSheet.present()
    }

    override fun onCardScanSheetResult(cardScanSheetResult: CardScanSheetResult) {
        when (cardScanSheetResult) {
            is CardScanSheetResult.Completed -> {
                _outcomes.tryEmit(CardScannerOutcome.Scanned(cardScanSheetResult.scannedCard.pan))
            }
            is CardScanSheetResult.Canceled -> {
                _outcomes.tryEmit(CardScannerOutcome.Canceled)
            }
            is CardScanSheetResult.Failed -> {
                Log.e("CardScannerController", "Error scanning card", cardScanSheetResult.error)
                _outcomes.tryEmit(CardScannerOutcome.Failed(cardScanSheetResult.error.localizedMessage))
            }
        }
    }
}
