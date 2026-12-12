package com.stellar.app

import android.app.Application
import com.stellar.app.core.di.AppContainer
import com.stellar.app.core.di.DefaultAppContainer

class StellarApplication : Application() {

    lateinit var container: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        container = DefaultAppContainer(applicationContext)
    }
}
