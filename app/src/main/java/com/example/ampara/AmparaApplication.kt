package com.example.ampara

import android.app.Application
import dagger.hilt.android.HiltAndroidApp

@HiltAndroidApp
class AmparaApplication : Application() {
    @javax.inject.Inject lateinit var alarmes: com.example.ampara.alarmes.AlarmesLocais
    override fun onCreate() {
        super.onCreate()
        alarmes.iniciar()
    }
}