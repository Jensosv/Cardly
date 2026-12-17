package dev.emlabs.cardly

import android.app.Application
import dev.emlabs.cardly.di.dataModule
import dev.emlabs.cardly.di.domainModule
import dev.emlabs.cardly.di.networkModule
import dev.emlabs.cardly.di.presentationModule
import org.koin.android.ext.koin.androidContext
import org.koin.android.ext.koin.androidLogger
import org.koin.core.context.startKoin
import org.koin.core.logger.Level

class CardlyApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        startKoin {
            if (BuildConfig.DEBUG) {
                androidLogger(Level.ERROR)
            }
            androidContext(this@CardlyApplication)
            modules(
                networkModule,
                dataModule,
                domainModule,
                presentationModule
            )
        }
    }
}
