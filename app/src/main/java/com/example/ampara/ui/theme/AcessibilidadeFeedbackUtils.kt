package com.example.ampara.ui.theme

import android.app.Activity
import android.app.NotificationManager
import android.content.Context
import android.content.pm.PackageManager
import android.media.AudioAttributes
import android.media.AudioManager
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import android.provider.Settings
import android.view.HapticFeedbackConstants
import android.view.View
import com.example.ampara.model.enums.PerfilAcessibilidade
import java.util.UUID

data class PreferenciasFeedback(val tatil: Boolean = false, val sonoro: Boolean = false)
enum class TipoFeedback { SUCESSO, ERRO, NAVEGACAO }
data class PlanoFeedback(val pulsos: List<Long> = emptyList(), val sonoro: Boolean = false)
data class ExecucaoFeedback(val aceito: Boolean, val vibracaoSolicitada: Boolean = false, val somSolicitado: Boolean = false)

/** Deduplica eventos, não estados de tela. Não contém dados de lembretes. */
internal class ControleFeedback {
    private val consumidos = linkedSetOf<String>()
    @Synchronized fun consumir(usuario: String, evento: String): Boolean {
        if (usuario.isBlank() || evento.isBlank()) return false
        if (!consumidos.add("$usuario:$evento")) return false
        if (consumidos.size > 128) consumidos.remove(consumidos.first())
        return true
    }
}

internal fun planejarFeedback(
    tipo: TipoFeedback, perfil: PerfilAcessibilidade, preferencias: PreferenciasFeedback,
    sistemaLivre: Boolean, tatilAndroid: Boolean, somAndroid: Boolean, temVibrador: Boolean
): PlanoFeedback {
    if (!sistemaLivre) return PlanoFeedback()
    val pulsos = if (!preferencias.tatil || !tatilAndroid || !temVibrador) emptyList() else when {
        tipo == TipoFeedback.NAVEGACAO -> listOf(0L, 15L)
        perfil == PerfilAcessibilidade.VISUAL && tipo == TipoFeedback.ERRO -> listOf(0L, 50L, 60L, 50L)
        perfil == PerfilAcessibilidade.VISUAL -> listOf(0L, 35L, 45L, 35L)
        tipo == TipoFeedback.ERRO -> listOf(0L, 55L)
        else -> listOf(0L, 30L)
    }
    return PlanoFeedback(pulsos, preferencias.sonoro && somAndroid)
}

object AcessibilidadeFeedbackUtils {
    private val controle = ControleFeedback()
    private fun prefs(context: Context) = context.getSharedPreferences("ampara_feedback_acessibilidade", Context.MODE_PRIVATE)
    private fun ativo(context: Context, usuario: String) = usuario.isNotBlank() &&
        context.getSharedPreferences("ampara_sessao_prefs", Context.MODE_PRIVATE).getString("usuario_id_atual", null) == usuario

    fun ler(context: Context, usuario: String): PreferenciasFeedback = if (!ativo(context, usuario)) PreferenciasFeedback() else
        PreferenciasFeedback(prefs(context).getBoolean("$usuario:tatil", false), prefs(context).getBoolean("$usuario:sonoro", false))

    // Novos controles, próprios de cada usuário; não há campo equivalente no Room v8.
    // Não são sessão nem autorização e não alteram as preferências visuais do Room.
    fun guardar(context: Context, usuario: String, valor: PreferenciasFeedback): Boolean = runCatching {
        ativo(context, usuario) && prefs(context).edit().putBoolean("$usuario:tatil", valor.tatil)
            .putBoolean("$usuario:sonoro", valor.sonoro).commit()
    }.getOrDefault(false)

    fun executar(view: View, usuario: String, perfil: PerfilAcessibilidade, tipo: TipoFeedback, evento: String): ExecucaoFeedback {
        val context = view.context
        val emPrimeiroPlano = (context as? androidx.lifecycle.LifecycleOwner)?.lifecycle?.currentState
            ?.isAtLeast(androidx.lifecycle.Lifecycle.State.RESUMED) ?: view.hasWindowFocus()
        if (!ativo(context, usuario) || !view.isAttachedToWindow || !view.isShown || !emPrimeiroPlano) return ExecucaoFeedback(false)
        if (!controle.consumir(usuario, evento)) return ExecucaoFeedback(false)
        var vibrou = false
        var soou = false
        runCatching {
            val audio = context.getSystemService(AudioManager::class.java)
            val notificacoes = context.getSystemService(NotificationManager::class.java)
            val sistemaLivre = audio?.ringerMode == AudioManager.RINGER_MODE_NORMAL &&
                notificacoes?.currentInterruptionFilter == NotificationManager.INTERRUPTION_FILTER_ALL
            val vibrator = if (Build.VERSION.SDK_INT >= 31) context.getSystemService(VibratorManager::class.java)?.defaultVibrator
                else @Suppress("DEPRECATION") (context.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator)
            val plano = planejarFeedback(tipo, perfil, ler(context, usuario), sistemaLivre,
                Settings.System.getInt(context.contentResolver, Settings.System.HAPTIC_FEEDBACK_ENABLED, 0) != 0 && view.isHapticFeedbackEnabled,
                Settings.System.getInt(context.contentResolver, Settings.System.SOUND_EFFECTS_ENABLED, 0) != 0 && view.isSoundEffectsEnabled,
                vibrator?.hasVibrator() == true && context.checkSelfPermission(android.Manifest.permission.VIBRATE) == PackageManager.PERMISSION_GRANTED)
            if (plano.pulsos.isNotEmpty()) runCatching {
                if (tipo == TipoFeedback.NAVEGACAO) vibrou = view.performHapticFeedback(HapticFeedbackConstants.VIRTUAL_KEY)
                else {
                    val atributos = AudioAttributes.Builder().setUsage(AudioAttributes.USAGE_ASSISTANCE_SONIFICATION)
                        .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION).build()
                    vibrator?.vibrate(VibrationEffect.createWaveform(plano.pulsos.toLongArray(), -1), atributos)
                    vibrou = true // Solicitação de API; não comprova percepção física.
                }
            }
            if (plano.sonoro) runCatching {
                val efeito = when (tipo) {
                    TipoFeedback.SUCESSO -> AudioManager.FX_KEYPRESS_RETURN
                    TipoFeedback.ERRO -> AudioManager.FX_KEYPRESS_INVALID
                    TipoFeedback.NAVEGACAO -> AudioManager.FX_KEY_CLICK
                }
                audio?.playSoundEffect(efeito)
                soou = audio != null // O Android ainda pode suprimir a saída.
            }
        }
        return ExecucaoFeedback(true, vibrou, soou)
    }

    /** Compatibilidade das interações existentes; não sinaliza gravação no Room. */
    fun executarVibracaoSucesso(context: Context, ePerfilCegoOuVisual: Boolean = false) {
        val view = (context as? Activity)?.findViewById<View>(android.R.id.content) ?: return
        val usuario = context.getSharedPreferences("ampara_sessao_prefs", Context.MODE_PRIVATE).getString("usuario_id_atual", null) ?: return
        executar(view, usuario, if (ePerfilCegoOuVisual) PerfilAcessibilidade.VISUAL else PerfilAcessibilidade.PADRAO,
            TipoFeedback.NAVEGACAO, UUID.randomUUID().toString())
    }
}
