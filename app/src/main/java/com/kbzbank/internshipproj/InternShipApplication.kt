package com.kbzbank.internshipproj

import android.app.Application
import com.kbzbank.internshipproj.di.appModule
import org.koin.android.ext.koin.androidContext
import org.koin.core.context.startKoin

class InternShipApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        startKoin {
            androidContext(this@InternShipApplication)
            modules(appModule)
        }
    }
}
