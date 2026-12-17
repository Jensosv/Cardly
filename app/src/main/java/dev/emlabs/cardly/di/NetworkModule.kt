package dev.emlabs.cardly.di

import android.util.Log
import dev.emlabs.cardly.BuildConfig
import dev.emlabs.cardly.data.remote.CardApiClient
import io.ktor.client.HttpClient
import io.ktor.client.engine.okhttp.OkHttp
import io.ktor.client.plugins.HttpTimeout
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.plugins.defaultRequest
import io.ktor.client.plugins.logging.LogLevel
import io.ktor.client.plugins.logging.Logger
import io.ktor.client.plugins.logging.Logging
import io.ktor.serialization.kotlinx.json.json
import kotlinx.serialization.json.Json
import org.koin.dsl.module

val networkModule = module {
    single {
        Json {
            ignoreUnknownKeys = true
            isLenient = true
            encodeDefaults = true
        }
    }

    single {
        HttpClient(OkHttp) {
            install(ContentNegotiation) {
                json(get())
            }
            install(HttpTimeout) {
                requestTimeoutMillis = 15_000
                connectTimeoutMillis = 15_000
                socketTimeoutMillis = 15_000
            }
            if (BuildConfig.DEBUG) {
                install(Logging) {
                    logger = object : Logger {
                        override fun log(message: String) {
                            Log.d("KtorHttpClient", message)
                        }
                    }
                    level = LogLevel.HEADERS
                }
            }
            if (BuildConfig.CARD_API_BASE_URL.isNotBlank()) {
                defaultRequest {
                    url(BuildConfig.CARD_API_BASE_URL)
                }
            }
        }
    }

    single { CardApiClient(httpClient = get()) }
}
