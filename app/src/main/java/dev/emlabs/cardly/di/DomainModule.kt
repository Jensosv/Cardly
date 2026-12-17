package dev.emlabs.cardly.di

import dev.emlabs.cardly.domain.usecase.GetGreetingPeriodUseCase
import dev.emlabs.cardly.domain.usecase.LoginUseCase
import dev.emlabs.cardly.domain.usecase.LogoutUseCase
import dev.emlabs.cardly.domain.usecase.ObserveActiveSessionUseCase
import dev.emlabs.cardly.domain.usecase.RegisterCardUseCase
import dev.emlabs.cardly.domain.usecase.ValidateCardNumberUseCase
import org.koin.dsl.module

val domainModule = module {
    factory { ObserveActiveSessionUseCase(authRepository = get()) }
    factory { LoginUseCase(authRepository = get()) }
    factory { LogoutUseCase(authRepository = get()) }
    factory { ValidateCardNumberUseCase() }
    factory {
        RegisterCardUseCase(
            validateCardNumberUseCase = get(),
            cardRepository = get()
        )
    }
    factory { GetGreetingPeriodUseCase() }
}
