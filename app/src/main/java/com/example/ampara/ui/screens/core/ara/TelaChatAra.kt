package com.example.ampara.ui.screens.ara

import android.content.Intent
import android.os.Bundle
import android.speech.RecognitionListener
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.ampara.R
import com.example.ampara.data.local.entity.ConversaAraEntity
import com.example.ampara.ui.theme.AcessibilidadeFeedbackUtils
import com.example.ampara.ui.theme.textFieldColors
data class MensagemChat(
    val texto: String,
    val deUsuario: Boolean
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ConversaAraScreen(
    onBack: () -> Unit,
    historicoLocal: List<ConversaAraEntity> = emptyList(),
    onEnviarMensagem: (String) -> Unit = {}
) {
    var textoDigitado by remember { mutableStateOf("") }
    var estaOuvindo by remember { mutableStateOf(false) }
    var mensagemStatusVoz by remember { mutableStateOf<String?>(null) }
    var araEstaPensando by remember { mutableStateOf(false) }
    val listState = rememberLazyListState()

    val context = LocalContext.current

    val speechRecognizer = remember {
        if (SpeechRecognizer.isRecognitionAvailable(context)) {
            SpeechRecognizer.createSpeechRecognizer(context)
        } else null
    }

    DisposableEffect(Unit) {
        onDispose {
            speechRecognizer?.destroy()
        }
    }

    fun iniciarEscutaVoz() {
        if (speechRecognizer == null) {
            mensagemStatusVoz = "Reconhecimento de voz não disponível neste aparelho."
            return
        }

        val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
            putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
            putExtra(RecognizerIntent.EXTRA_LANGUAGE, "pt-BR")
            putExtra(RecognizerIntent.EXTRA_PROMPT, "Fale com a Ara...")
        }

        speechRecognizer.setRecognitionListener(object : RecognitionListener {
            override fun onReadyForSpeech(params: Bundle?) {
                estaOuvindo = true
                mensagemStatusVoz = "Ouvindo... Fale agora."
            }

            override fun onBeginningOfSpeech() {}
            override fun onRmsChanged(rmsdB: Float) {}
            override fun onBufferReceived(buffer: ByteArray?) {}
            override fun onEndOfSpeech() {
                estaOuvindo = false
                mensagemStatusVoz = "Transcrevendo..."
            }

            override fun onError(error: Int) {
                estaOuvindo = false
                mensagemStatusVoz = "Não foi possível ouvir. Tente novamente ou digite."
            }

            override fun onResults(results: Bundle?) {
                estaOuvindo = false
                val matches = results?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
                if (!matches.isNullOrEmpty()) {
                    val textoReconhecido = matches[0]
                    textoDigitado = textoReconhecido
                    mensagemStatusVoz = "Texto transcrito com sucesso!"
                    AcessibilidadeFeedbackUtils.executarVibracaoSucesso(context, ePerfilCegoOuVisual = false)
                }
            }

            override fun onPartialResults(partialResults: Bundle?) {}
            override fun onEvent(eventType: Int, params: Bundle?) {}
        })

        speechRecognizer.startListening(intent)
    }

    val mensagensList = remember(historicoLocal) {
        if (historicoLocal.isEmpty()) {
            listOf(
                MensagemChat(
                    texto = "Olá! Sou a Ara. Pode me perguntar sobre seus remédios, compromissos, ou como usar o app.",
                    deUsuario = false
                )
            )
        } else {
            historicoLocal.flatMap { conversa ->
                listOf(
                    MensagemChat(texto = conversa.mensagemUsuario, deUsuario = true),
                    MensagemChat(texto = conversa.respostaAra, deUsuario = false)
                )
            }
        }
    }

    LaunchedEffect(mensagensList.size, araEstaPensando) {
        val ultimoIndice = mensagensList.size - 1 + if (araEstaPensando) 1 else 0
        if (ultimoIndice >= 0) listState.animateScrollToItem(ultimoIndice)
    }

    fun enviarMensagem() {
        if (textoDigitado.isBlank()) return
        val mensagemParaEnviar = textoDigitado
        textoDigitado = ""
        mensagemStatusVoz = null
        AcessibilidadeFeedbackUtils.executarVibracaoSucesso(context, ePerfilCegoOuVisual = false)
        onEnviarMensagem(mensagemParaEnviar)
    }

    Scaffold(
        modifier = Modifier.imePadding(),
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                title = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        AvatarAra(corFundo = MaterialTheme.colorScheme.onPrimary, corTexto = MaterialTheme.colorScheme.primary, tamanho = 28.dp)
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(text = "Ara", color = MaterialTheme.colorScheme.onPrimary)
                    }
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Voltar",
                            tint = MaterialTheme.colorScheme.onPrimary
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.primary)
            )
        },
        bottomBar = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(MaterialTheme.colorScheme.surface)
                    .windowInsetsPadding(
                        WindowInsets.safeDrawing.only(WindowInsetsSides.Horizontal + WindowInsetsSides.Bottom)
                    )
            ) {
                if (mensagemStatusVoz != null) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(MaterialTheme.colorScheme.primaryContainer)
                            .padding(vertical = 6.dp, horizontal = 16.dp)
                    ) {
                        Text(
                            text = mensagemStatusVoz!!,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.primary,
                            fontWeight = FontWeight.Bold,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedTextField(
                        value = textoDigitado,
                        onValueChange = { textoDigitado = it },
                        placeholder = { Text(if (estaOuvindo) "Ouvindo sua fala..." else "Escreva ou toque no microfone") },
                        colors = textFieldColors(),
                        maxLines = 3,
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 52.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    IconButton(
                        onClick = {
                            if (textoDigitado.isNotBlank()) {
                                enviarMensagem()
                            } else {
                                iniciarEscutaVoz()
                            }
                        },
                        modifier = Modifier
                            .size(52.dp)
                            .background(MaterialTheme.colorScheme.primary, CircleShape)
                    ) {
                        Icon(
                            painter = painterResource(
                                id = if (textoDigitado.isNotBlank()) R.drawable.send else R.drawable.mic
                            ),
                            contentDescription = if (textoDigitado.isNotBlank()) "Enviar" else "Falar com a Ara",
                            tint = MaterialTheme.colorScheme.onPrimary
                        )
                    }
                }
            }
        }
    ) { paddingValues ->
        LazyColumn(
            state = listState,
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .consumeWindowInsets(paddingValues)
                .padding(horizontal = 16.dp),
            contentPadding = PaddingValues(vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(mensagensList) { msg -> BolhaChat(msg) }
            if (araEstaPensando) {
                item { BolhaPensando() }
            }
        }
    }
}

@Composable
private fun BolhaChat(mensagem: MensagemChat) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = if (mensagem.deUsuario) Arrangement.End else Arrangement.Start
    ) {
        if (!mensagem.deUsuario) {
            AvatarAra()
            Spacer(modifier = Modifier.width(8.dp))
        }
        Box(
            modifier = Modifier
                .widthIn(max = 260.dp)
                .background(
                    color = if (mensagem.deUsuario) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surface,
                    shape = RoundedCornerShape(16.dp)
                )
                .then(
                    if (!mensagem.deUsuario)
                        Modifier.border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(16.dp))
                    else Modifier
                )
                .padding(horizontal = 14.dp, vertical = 10.dp)
        ) {
            Text(
                text = mensagem.texto,
                style = MaterialTheme.typography.bodyLarge,
                color = if (mensagem.deUsuario) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface
            )
        }
    }
}

@Composable
private fun BolhaPensando() {
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Start) {
        AvatarAra()
        Spacer(modifier = Modifier.width(8.dp))
        Box(
            modifier = Modifier
                .background(MaterialTheme.colorScheme.surface, RoundedCornerShape(16.dp))
                .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(16.dp))
                .padding(horizontal = 14.dp, vertical = 10.dp)
        ) {
            Text(
                text = "Ara está pensando...",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun AvatarAra(
    corFundo: Color? = null,
    corTexto: Color? = null,
    tamanho: Dp = 32.dp
) {
    val corFundoEfetiva = corFundo ?: MaterialTheme.colorScheme.primary
    val corTextoEfetiva = corTexto ?: MaterialTheme.colorScheme.onPrimary
    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .size(tamanho)
            .background(corFundoEfetiva, CircleShape)
    ) {
        Text(text = "A", color = corTextoEfetiva, style = MaterialTheme.typography.labelLarge)
    }
}

@Composable
@Preview
private fun ConversaAraPreview() {
    ConversaAraScreen(onBack = {})
}
