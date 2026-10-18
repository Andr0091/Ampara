package com.example.ampara.data.local

import android.content.Context
import android.content.SharedPreferences
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class SessaoManager internal constructor(
    private val prefs: SharedPreferences
) {
    @Inject
    constructor(@ApplicationContext context: Context) : this(
        context.getSharedPreferences("ampara_sessao_prefs", Context.MODE_PRIVATE)
    )

    private val _usuarioIdState = MutableStateFlow(prefs.getString("usuario_id_atual", null))
    val usuarioIdState = _usuarioIdState.asStateFlow()

    var usuarioIdAtual: String?
        get() = _usuarioIdState.value
        set(value) {
            val edicao = prefs.edit().putString("usuario_id_atual", value)
            if (value != _usuarioIdState.value) edicao.putBoolean("modo_apoiador_ativo", false)
            edicao.apply()
            _usuarioIdState.value = value
        }

    var modoApoiadorAtivo: Boolean
        get() = prefs.getBoolean("modo_apoiador_ativo", false)
        set(value) {
            prefs.edit().putBoolean("modo_apoiador_ativo", value).apply()
        }

    fun encerarSessao() {
        prefs.edit().clear().apply()
        _usuarioIdState.value = null
    }
}
