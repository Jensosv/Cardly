package dev.emlabs.cardly

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import dev.emlabs.cardly.presentation.cardscan.CardScannerController
import dev.emlabs.cardly.presentation.navigation.CardlyNavHost
import dev.emlabs.cardly.presentation.theme.CardlyTheme

class MainActivity : ComponentActivity() {

    private lateinit var cardScannerController: CardScannerController

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        cardScannerController = CardScannerController(this)

        setContent {
            CardlyTheme {
                CardlyNavHost(scannerController = cardScannerController)
            }
        }
    }
}
