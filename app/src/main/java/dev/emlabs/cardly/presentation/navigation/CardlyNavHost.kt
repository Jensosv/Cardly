package dev.emlabs.cardly.presentation.navigation

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import dev.emlabs.cardly.domain.usecase.ObserveActiveSessionUseCase
import dev.emlabs.cardly.presentation.cardscan.CardScanScreen
import dev.emlabs.cardly.presentation.cardscan.CardScannerController
import dev.emlabs.cardly.presentation.login.LoginScreen
import kotlinx.coroutines.flow.first
import org.koin.compose.koinInject

@Composable
fun CardlyNavHost(
    scannerController: CardScannerController,
    observeActiveSessionUseCase: ObserveActiveSessionUseCase = koinInject()
) {
    var startDestination by remember { mutableStateOf<Any?>(null) }

    LaunchedEffect(Unit) {
        val activeSession = observeActiveSessionUseCase().first()
        startDestination = if (activeSession != null) CardScanRoute else LoginRoute
    }

    val destination = startDestination
    if (destination == null) {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            CircularProgressIndicator()
        }
        return
    }

    val navController = rememberNavController()

    NavHost(
        navController = navController,
        startDestination = destination
    ) {
        composable<LoginRoute> {
            LoginScreen(
                onLoginSuccess = {
                    navController.navigate(CardScanRoute) {
                        popUpTo<LoginRoute> { inclusive = true }
                    }
                }
            )
        }

        composable<CardScanRoute> {
            CardScanScreen(
                scannerController = scannerController,
                onLoggedOut = {
                    navController.navigate(LoginRoute) {
                        popUpTo<CardScanRoute> { inclusive = true }
                    }
                }
            )
        }
    }
}
