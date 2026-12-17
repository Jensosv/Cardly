package dev.emlabs.cardly.di

import dev.emlabs.cardly.data.local.SessionDataStore
import dev.emlabs.cardly.data.repository.AuthRepositoryImpl
import dev.emlabs.cardly.data.repository.CardRepositoryImpl
import dev.emlabs.cardly.domain.repository.AuthRepository
import dev.emlabs.cardly.domain.repository.CardRepository
import org.koin.android.ext.koin.androidContext
import org.koin.dsl.module

val dataModule = module {
    single { SessionDataStore(context = androidContext()) }
    single<AuthRepository> { AuthRepositoryImpl(sessionDataStore = get()) }
    single<CardRepository> { CardRepositoryImpl(cardApiClient = get()) }
}
