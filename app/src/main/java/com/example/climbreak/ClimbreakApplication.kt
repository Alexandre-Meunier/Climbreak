package com.example.climbreak

import android.app.Application
import com.example.climbreak.data.AppContainer

class ClimbreakApplication : Application() {
    lateinit var container: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)
    }
}