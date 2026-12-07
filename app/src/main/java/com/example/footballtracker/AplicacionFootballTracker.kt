package com.example.footballtracker

import android.app.Application

class AplicacionFootballTracker : Application() {

    lateinit var appContainer: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        appContainer = AppContainer(this)
        appContainer.inicializarDatos()
    }
}
