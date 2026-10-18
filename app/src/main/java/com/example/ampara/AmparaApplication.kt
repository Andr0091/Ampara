package com.example.ampara

import android.app.Application
import dagger.hilt.android.HiltAndroidApp

@HiltAndroidApp
class AmparaApplication : Application() {
    @javax.inject.Inject lateinit var alarmes: com.example.ampara.alarmes.AlarmesLocais
    @javax.inject.Inject lateinit var sincronizacao: com.example.ampara.sincronizacao.SincronizacaoIdentidade
    override fun onCreate() {
        super.onCreate()
        alarmes.iniciar()
        sincronizacao.iniciar()
    }
}