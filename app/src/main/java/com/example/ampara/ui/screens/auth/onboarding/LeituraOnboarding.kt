package com.example.ampara.ui.screens.auth.onboarding

import android.accessibilityservice.AccessibilityServiceInfo
import android.content.Intent
import android.provider.Settings
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import android.view.accessibility.AccessibilityManager
import androidx.compose.foundation.layout.Column
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import java.util.Locale

/** Apenas perguntas públicas do onboarding; nunca lê campos pessoais ou senhas. */
@Composable
internal fun LeituraOnboarding(pergunta: String, automatica: Boolean, salvando: Boolean) {
    val context=LocalContext.current
    val lifecycle=LocalLifecycleOwner.current.lifecycle
    val manager=remember(context) { context.getSystemService(AccessibilityManager::class.java) }
    fun leitorAtivo() = manager?.let { it.isTouchExplorationEnabled ||
        it.getEnabledAccessibilityServiceList(AccessibilityServiceInfo.FEEDBACK_SPOKEN).isNotEmpty() } ?: false
    var leitor by remember { mutableStateOf(leitorAtivo()) }
    var engine by remember { mutableStateOf<TextToSpeech?>(null) }
    var pronto by remember { mutableStateOf(false) }
    var indisponivel by remember { mutableStateOf(false) }
    var falando by remember { mutableStateOf(false) }
    var pausado by rememberSaveable { mutableStateOf(false) }
    var ultima by rememberSaveable { mutableStateOf<String?>(null) }
    val main=remember { android.os.Handler(android.os.Looper.getMainLooper()) }
    DisposableEffect(context) {
        var fechado=false
        var instancia:TextToSpeech?=null
        instancia=runCatching { TextToSpeech(context.applicationContext) { status ->
            main.post {
                if(!fechado) {
                    val t=instancia
                    val idioma=if(status==TextToSpeech.SUCCESS) runCatching { t?.setLanguage(Locale("pt","BR")) }.getOrNull() else null
                    pronto=idioma!=null && idioma>=TextToSpeech.LANG_AVAILABLE
                    indisponivel=!pronto
                }
            }
        } }.getOrNull()
        engine=instancia
        if(instancia==null) indisponivel=true
        instancia?.setOnUtteranceProgressListener(object:UtteranceProgressListener() {
            override fun onStart(id:String?) { main.post { if(!fechado) falando=true } }
            override fun onDone(id:String?) { main.post { if(!fechado) falando=false } }
            @Deprecated("Callback da plataforma") override fun onError(id:String?) {
                main.post { if(!fechado) { falando=false;indisponivel=true } }
            }
        })
        onDispose { fechado=true;instancia?.stop();instancia?.shutdown() }
    }
    DisposableEffect(manager,lifecycle) {
        fun atualizar() { leitor=leitorAtivo();if(leitor) {engine?.stop();falando=false} }
        val estado=AccessibilityManager.AccessibilityStateChangeListener { atualizar() }
        val toque=AccessibilityManager.TouchExplorationStateChangeListener { atualizar() }
        val observer=LifecycleEventObserver { _,event ->
            if(event==Lifecycle.Event.ON_RESUME) atualizar()
            if(event==Lifecycle.Event.ON_STOP) {engine?.stop();falando=false}
        }
        manager?.addAccessibilityStateChangeListener(estado)
        manager?.addTouchExplorationStateChangeListener(toque)
        lifecycle.addObserver(observer)
        onDispose { manager?.removeAccessibilityStateChangeListener(estado)
            manager?.removeTouchExplorationStateChangeListener(toque);lifecycle.removeObserver(observer) }
    }
    fun ouvir() {
        if(leitorAtivo() || !pronto || !lifecycle.currentState.isAtLeast(Lifecycle.State.STARTED)) return
        val resultado=engine?.speak(pergunta,TextToSpeech.QUEUE_FLUSH,null,"onboarding-pergunta")
        if(resultado==TextToSpeech.ERROR) {indisponivel=true;falando=false}
        else falando=resultado==TextToSpeech.SUCCESS
    }
    LaunchedEffect(pergunta,automatica,pronto,leitor,pausado) {
        engine?.stop();falando=false
        if(automatica && pronto && !leitor && !pausado && ultima!=pergunta) {
            ultima=pergunta;ouvir()
        }
    }
    Column {
        if(leitor) Text("Leitor de tela detectado. Use seus controles de leitura.")
        else if(indisponivel) Text("Leitura em voz indisponível neste aparelho. Você pode continuar pelo texto.")
        else FilledTonalButton(enabled=pronto && !salvando,
            colors=ButtonDefaults.filledTonalButtonColors(containerColor=MaterialTheme.colorScheme.primaryContainer,
                contentColor=MaterialTheme.colorScheme.onPrimaryContainer),onClick={
            if(falando) {pausado=true;engine?.stop();falando=false}
            else {pausado=false;ultima=pergunta;ouvir()}
        }) { Text(if(falando) "Parar leitura" else "Ouvir instrução") }
        TextButton(enabled=!salvando,onClick={runCatching {
            context.startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS))
        }}) { Text("TalkBack: ative nas configurações do aparelho") }
    }
}
