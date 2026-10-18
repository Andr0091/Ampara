package com.example.ampara.alarmes

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.*
import javax.inject.Inject

@AndroidEntryPoint
class AlarmeReceiver : BroadcastReceiver() {
    @Inject lateinit var alarmes: AlarmesLocais
    override fun onReceive(context: Context, intent: Intent) {
        val disparo = intent.action == AlarmesLocais.DISPARAR
        if (!disparo && intent.action !in setOf(Intent.ACTION_BOOT_COMPLETED, Intent.ACTION_MY_PACKAGE_REPLACED,
                Intent.ACTION_TIME_CHANGED, Intent.ACTION_TIMEZONE_CHANGED,
                "android.app.action.SCHEDULE_EXACT_ALARM_PERMISSION_STATE_CHANGED")) return
        val resultado = goAsync()
        CoroutineScope(Dispatchers.IO).launch {
            try {
                withTimeout(8_000) {
                    if (disparo) intent.data?.let { alarmes.receber(it) }
                    else alarmes.reconciliar(descartarVencidos = intent.action != "android.app.action.SCHEDULE_EXACT_ALARM_PERMISSION_STATE_CHANGED")
                }
            } catch (_: Exception) {
                android.util.Log.e("AMPARA_ALARME", "Recebimento indisponível; recuperação na próxima abertura")
            } finally { resultado.finish() }
        }
    }
}
