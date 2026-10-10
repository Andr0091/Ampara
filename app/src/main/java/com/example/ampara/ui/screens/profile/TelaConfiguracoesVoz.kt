package com.example.ampara.ui.screens.profile

import android.content.Context
import android.media.AudioManager
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.ampara.R
import com.example.ampara.ui.theme.backgroundLight
import com.example.ampara.ui.theme.borderLight
import com.example.ampara.ui.theme.onPrimaryLight
import com.example.ampara.ui.theme.primaryContainerLight
import com.example.ampara.ui.theme.primaryLight
import com.example.ampara.ui.theme.successLight
import com.example.ampara.ui.theme.surfaceLight
import com.example.ampara.ui.theme.textPrimaryLight
import com.example.ampara.ui.theme.textSecondaryLight
import kotlin.math.roundToInt

data class ConfiguracoesVoz(
    val saudacaoAutomatica: Boolean = true,
    val respostasEmVoz: Boolean = true,
    val volume: Int = 80,
    val velocidadeFala: Float = 1f,
    val lerMedicamentos: Boolean = true,
    val lerAlertasEmergencia: Boolean = true,
    val lerCompromissos: Boolean = false
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ConfiguracoesVozScreen(
    configuracoesIniciais: ConfiguracoesVoz = ConfiguracoesVoz(),
    onBack: () -> Unit,
    onPerfil: () -> Unit,
    onSalvar: (ConfiguracoesVoz) -> Unit
) {
    var saudacaoAutomatica by remember(configuracoesIniciais) { mutableStateOf(configuracoesIniciais.saudacaoAutomatica) }
    var respostasEmVoz by remember(configuracoesIniciais) { mutableStateOf(configuracoesIniciais.respostasEmVoz) }
    var volume by remember(configuracoesIniciais) { mutableFloatStateOf(configuracoesIniciais.volume.toFloat()) }
    var velocidadeFala by remember(configuracoesIniciais) { mutableFloatStateOf(configuracoesIniciais.velocidadeFala) }
    var lerMedicamentos by remember(configuracoesIniciais) { mutableStateOf(configuracoesIniciais.lerMedicamentos) }
    var lerAlertasEmergencia by remember(configuracoesIniciais) { mutableStateOf(configuracoesIniciais.lerAlertasEmergencia) }
    var lerCompromissos by remember(configuracoesIniciais) { mutableStateOf(configuracoesIniciais.lerCompromissos) }
    var mensagemSucesso by remember { mutableStateOf<String?>(null) }

    val context = LocalContext.current
    val audioManager = remember { context.getSystemService(Context.AUDIO_SERVICE) as? AudioManager }

    Scaffold(
        containerColor = backgroundLight,
        topBar = {
            Column {
                CenterAlignedTopAppBar(
                    title = {
                        Text(
                            text = "Ampara",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            color = primaryLight
                        )
                    },
                    navigationIcon = {
                        IconButton(onClick = onBack) {
                            Icon(
                                painter = painterResource(id = R.drawable.arrow_back),
                                contentDescription = "Voltar",
                                tint = primaryLight
                            )
                        }
                    },
                    actions = {
                        IconButton(onClick = onPerfil) {
                            Icon(
                                painter = painterResource(id = R.drawable.account_circle),
                                contentDescription = "Perfil",
                                tint = primaryLight
                            )
                        }
                    },
                    colors = TopAppBarDefaults.centerAlignedTopAppBarColors(containerColor = surfaceLight)
                )
                HorizontalDivider(color = borderLight, thickness = 1.dp)
            }
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .verticalScroll(rememberScrollState())
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text(
                text = "Configurações de Voz",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = textPrimaryLight
            )

            if (mensagemSucesso != null) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(primaryContainerLight, RoundedCornerShape(12.dp))
                        .border(1.dp, successLight, RoundedCornerShape(12.dp))
                        .padding(12.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = mensagemSucesso!!,
                        style = MaterialTheme.typography.bodyLarge,
                        color = successLight,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center
                    )
                }
            }

            CardConfiguracao(titulo = "Interação Básica") {
                LinhaComSwitch(
                    titulo = "Saudação automática",
                    descricao = "Ara dirá \"Olá\" ao abrir o aplicativo.",
                    marcado = saudacaoAutomatica,
                    onMarcadoChange = {
                        saudacaoAutomatica = it
                        mensagemSucesso = null
                    }
                )
                HorizontalDivider(color = borderLight, modifier = Modifier.padding(vertical = 12.dp))
                LinhaComSwitch(
                    titulo = "Respostas em voz",
                    descricao = "Ara falará as respostas em voz alta.",
                    marcado = respostasEmVoz,
                    onMarcadoChange = {
                        respostasEmVoz = it
                        mensagemSucesso = null
                    }
                )
            }

            CardConfiguracao(titulo = "Ajustes de Áudio e Amplificação") {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Volume da Mídia: ${volume.roundToInt()}%",
                        style = MaterialTheme.typography.bodyLarge,
                        color = textPrimaryLight
                    )
                    Icon(
                        painter = painterResource(id = R.drawable.volume_up),
                        contentDescription = null,
                        tint = primaryLight
                    )
                }
                Slider(
                    value = volume,
                    onValueChange = { novoVolume ->
                        volume = novoVolume
                        mensagemSucesso = null
                        audioManager?.let { am ->
                            val maxVol = am.getStreamMaxVolume(AudioManager.STREAM_MUSIC)
                            val targetVol = ((novoVolume / 100f) * maxVol).roundToInt()
                            am.setStreamVolume(AudioManager.STREAM_MUSIC, targetVol, 0)
                        }
                    },
                    valueRange = 0f..100f,
                    colors = SliderDefaults.colors(
                        thumbColor = primaryLight,
                        activeTrackColor = primaryLight,
                        inactiveTrackColor = borderLight
                    )
                )

                Spacer(modifier = Modifier.height(8.dp))

                Text(text = "Velocidade da fala", style = MaterialTheme.typography.bodyLarge, color = textPrimaryLight)
                Spacer(modifier = Modifier.height(4.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(text = "Lento", style = MaterialTheme.typography.bodyMedium, color = textSecondaryLight)
                    Slider(
                        value = velocidadeFala,
                        onValueChange = {
                            velocidadeFala = it
                            mensagemSucesso = null
                        },
                        valueRange = 0.5f..2f,
                        modifier = Modifier.weight(1f).padding(horizontal = 8.dp),
                        colors = SliderDefaults.colors(
                            thumbColor = primaryLight,
                            activeTrackColor = primaryLight,
                            inactiveTrackColor = borderLight
                        )
                    )
                    Text(text = "Rápido", style = MaterialTheme.typography.bodyMedium, color = textSecondaryLight)
                }
            }

            CardConfiguracao {
                Text(
                    text = "O que ler em voz alta automaticamente?",
                    style = MaterialTheme.typography.bodyLarge,
                    fontWeight = FontWeight.Bold,
                    color = textPrimaryLight
                )
                Spacer(modifier = Modifier.height(4.dp))
                LinhaComCheckbox(
                    texto = "Lembretes de Medicamentos",
                    marcado = lerMedicamentos,
                    onMarcadoChange = {
                        lerMedicamentos = it
                        mensagemSucesso = null
                    }
                )
                LinhaComCheckbox(
                    texto = "Alertas de Saúde",
                    marcado = lerAlertasEmergencia,
                    onMarcadoChange = {
                        lerAlertasEmergencia = it
                        mensagemSucesso = null
                    }
                )
                LinhaComCheckbox(
                    texto = "Eventos da Agenda",
                    marcado = lerCompromissos,
                    onMarcadoChange = {
                        lerCompromissos = it
                        mensagemSucesso = null
                    }
                )
            }

            Button(
                onClick = {
                    onSalvar(
                        ConfiguracoesVoz(
                            saudacaoAutomatica = saudacaoAutomatica,
                            respostasEmVoz = respostasEmVoz,
                            volume = volume.roundToInt(),
                            velocidadeFala = velocidadeFala,
                            lerMedicamentos = lerMedicamentos,
                            lerAlertasEmergencia = lerAlertasEmergencia,
                            lerCompromissos = lerCompromissos
                        )
                    )
                    mensagemSucesso = "Configurações de voz salvas com sucesso."
                },
                shape = RoundedCornerShape(percent = 50),
                colors = ButtonDefaults.buttonColors(
                    containerColor = primaryLight,
                    contentColor = onPrimaryLight
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp)
            ) {
                Icon(
                    painter = painterResource(id = R.drawable.save),
                    contentDescription = null,
                    tint = onPrimaryLight,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(text = "Salvar Preferências", style = MaterialTheme.typography.labelLarge)
            }
        }
    }
}

@Composable
private fun CardConfiguracao(
    titulo: String? = null,
    content: @Composable () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(surfaceLight, RoundedCornerShape(16.dp))
            .border(1.dp, borderLight, RoundedCornerShape(16.dp))
            .padding(16.dp)
    ) {
        if (titulo != null) {
            Text(
                text = titulo,
                style = MaterialTheme.typography.labelLarge,
                color = textSecondaryLight
            )
            Spacer(modifier = Modifier.height(10.dp))
        }
        content()
    }
}

@Composable
private fun LinhaComSwitch(
    titulo: String,
    descricao: String,
    marcado: Boolean,
    onMarcadoChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(text = titulo, style = MaterialTheme.typography.bodyLarge, color = textPrimaryLight)
            Text(text = descricao, style = MaterialTheme.typography.bodyMedium, color = textSecondaryLight)
        }
        Spacer(modifier = Modifier.width(12.dp))
        Switch(
            checked = marcado,
            onCheckedChange = onMarcadoChange,
            thumbContent = if (marcado) {
                {
                    Icon(
                        painter = painterResource(id = R.drawable.check),
                        contentDescription = null,
                        tint = primaryLight,
                        modifier = Modifier.size(SwitchDefaults.IconSize)
                    )
                }
            } else null,
            colors = SwitchDefaults.colors(
                checkedTrackColor = primaryLight,
                checkedThumbColor = onPrimaryLight,
                checkedIconColor = primaryLight,
                uncheckedTrackColor = surfaceLight,
                uncheckedThumbColor = borderLight,
                uncheckedBorderColor = borderLight
            )
        )
    }
}

@Composable
private fun LinhaComCheckbox(
    texto: String,
    marcado: Boolean,
    onMarcadoChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onMarcadoChange(!marcado) }
            .padding(vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Checkbox(
            checked = marcado,
            onCheckedChange = onMarcadoChange,
            colors = CheckboxDefaults.colors(
                checkedColor = primaryLight,
                uncheckedColor = borderLight,
                checkmarkColor = onPrimaryLight
            )
        )
        Spacer(modifier = Modifier.width(8.dp))
        Text(text = texto, style = MaterialTheme.typography.bodyLarge, color = textPrimaryLight)
    }
}

@Composable
@Preview
private fun ConfiguracoesVozPreview() {
    ConfiguracoesVozScreen(onBack = {}, onPerfil = {}, onSalvar = {})
}
