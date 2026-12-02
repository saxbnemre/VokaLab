package com.vokalab.app

import android.app.Application
import com.vokalab.app.di.AppContainer

class VokaLabApplication : Application() {
    lateinit var container: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        container = AppContainer()
    }
}
