package com.example.ampara.data.local

import android.content.Context
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class SessaoManager @Inject constructor(
    @ApplicationContext context: Context
) {
    private val prefs = context.getSharedPreferences("ampara_sessao_prefs", Context.MODE_PRIVATE)

    var usuarioIdAtual: String?
        get() = prefs.getString("usuario_id_atual", null)
        set(value) {
            prefs.edit().putString("usuario_id_atual", value).apply()
        }

    var modoApoiadorAtivo: Boolean
        get() = prefs.getBoolean("modo_apoiador_ativo", false)
        set(value) {
            prefs.edit().putBoolean("modo_apoiador_ativo", value).apply()
        }

    fun encerarSessao() {
        prefs.edit().clear().apply()
    }
}
