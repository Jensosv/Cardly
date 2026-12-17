package dev.emlabs.cardly.di

import dev.emlabs.cardly.presentation.cardscan.CardScanViewModel
import dev.emlabs.cardly.presentation.login.LoginViewModel
import org.koin.core.module.dsl.viewModel
import org.koin.dsl.module

val presentationModule = module {
    viewModel { LoginViewModel(loginUseCase = get()) }
    viewModel {
        CardScanViewModel(
            observeActiveSessionUseCase = get(),
            getGreetingPeriodUseCase = get(),
            registerCardUseCase = get(),
            logoutUseCase = get()
        )
    }
}
