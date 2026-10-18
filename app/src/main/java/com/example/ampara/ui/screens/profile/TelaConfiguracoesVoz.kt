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
import androidx.compose.material3.CircularProgressIndicator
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
    onSalvar: (ConfiguracoesVoz, onResultado: (Boolean, String?) -> Unit) -> Unit
) {
    var saudacaoAutomatica by remember { mutableStateOf(configuracoesIniciais.saudacaoAutomatica) }
    var respostasEmVoz by remember { mutableStateOf(configuracoesIniciais.respostasEmVoz) }
    var volume by remember { mutableFloatStateOf(configuracoesIniciais.volume.toFloat()) }
    var velocidadeFala by remember { mutableFloatStateOf(configuracoesIniciais.velocidadeFala) }
    var lerMedicamentos by remember { mutableStateOf(configuracoesIniciais.lerMedicamentos) }
    var lerAlertasEmergencia by remember { mutableStateOf(configuracoesIniciais.lerAlertasEmergencia) }
    var lerCompromissos by remember { mutableStateOf(configuracoesIniciais.lerCompromissos) }
    var mensagemSucesso by remember { mutableStateOf<String?>(null) }

    var salvando by remember { mutableStateOf(false) }
    var mensagemErro by remember { mutableStateOf<String?>(null) }

    val context = LocalContext.current
    val audioManager = remember { context.getSystemService(Context.AUDIO_SERVICE) as? AudioManager }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            Column {
                CenterAlignedTopAppBar(
                    title = {
                        Text(
                            text = "Ampara",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                    },
                    navigationIcon = {
                        IconButton(onClick = onBack) {
                            Icon(
                                painter = painterResource(id = R.drawable.arrow_back),
                                contentDescription = "Voltar",
                                tint = MaterialTheme.colorScheme.primary
                            )
                        }
                    },
                    actions = {
                        IconButton(onClick = onPerfil) {
                            Icon(
                                painter = painterResource(id = R.drawable.account_circle),
                                contentDescription = "Perfil",
                                tint = MaterialTheme.colorScheme.primary
                            )
                        }
                    },
                    colors = TopAppBarDefaults.centerAlignedTopAppBarColors(containerColor = MaterialTheme.colorScheme.surface)
                )
                HorizontalDivider(color = MaterialTheme.colorScheme.outline, thickness = 1.dp)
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
                color = MaterialTheme.colorScheme.onSurface
            )

            Text(
                "Saudação e leitura em voz alta ainda não estão disponíveis. As preferências de voz são guardadas para uso futuro. O controle de volume ajusta a mídia do Android.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurface
            )

            if (mensagemSucesso != null || mensagemErro != null) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(MaterialTheme.colorScheme.primaryContainer, RoundedCornerShape(12.dp))
                        .border(1.dp, MaterialTheme.colorScheme.tertiary, RoundedCornerShape(12.dp))
                        .padding(12.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = mensagemSucesso ?: mensagemErro.orEmpty(),
                        style = MaterialTheme.typography.bodyLarge,
                        color = if (mensagemErro != null) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.tertiary,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center
                    )
                }
            }

            CardConfiguracao(titulo = "Interação Básica") {
                LinhaComSwitch(
                    titulo = "Saudação automática",
                    descricao = "Preferência futura de saudação (recurso indisponível).",
                    enabled = !salvando,
                    marcado = saudacaoAutomatica,
                    onMarcadoChange = {
                        saudacaoAutomatica = it
                        mensagemSucesso = null
                        mensagemErro = null
                    }
                )
                HorizontalDivider(color = MaterialTheme.colorScheme.outline, modifier = Modifier.padding(vertical = 12.dp))
                LinhaComSwitch(
                    titulo = "Respostas em voz",
                    descricao = "Preferência futura de leitura em voz alta (indisponível).",
                    enabled = !salvando,
                    marcado = respostasEmVoz,
                    onMarcadoChange = {
                        respostasEmVoz = it
                        mensagemSucesso = null
                        mensagemErro = null
                    }
                )
            }

            CardConfiguracao(titulo = "Volume da mídia e preferências de fala") {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Volume da Mídia: ${volume.roundToInt()}%",
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Icon(
                        painter = painterResource(id = R.drawable.volume_up),
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary
                    )
                }
                Slider(
                    enabled = !salvando,
                    value = volume,
                    onValueChange = { novoVolume ->
                        volume = novoVolume
                        mensagemSucesso = null
                        mensagemErro = null
                        audioManager?.let { am ->
                            val maxVol = am.getStreamMaxVolume(AudioManager.STREAM_MUSIC)
                            val targetVol = ((novoVolume / 100f) * maxVol).roundToInt()
                            am.setStreamVolume(AudioManager.STREAM_MUSIC, targetVol, 0)
                        }
                    },
                    valueRange = 0f..100f,
                    colors = SliderDefaults.colors(
                        thumbColor = MaterialTheme.colorScheme.primary,
                        activeTrackColor = MaterialTheme.colorScheme.primary,
                        inactiveTrackColor = MaterialTheme.colorScheme.outline
                    )
                )

                Spacer(modifier = Modifier.height(8.dp))

                Text(text = "Velocidade preferida (voz indisponível)", style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.onSurface)
                Spacer(modifier = Modifier.height(4.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(text = "Lento", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Slider(
                        enabled = !salvando,
                        value = velocidadeFala,
                        onValueChange = {
                            velocidadeFala = it
                            mensagemSucesso = null
                            mensagemErro = null
                        },
                        valueRange = 0.5f..2f,
                        modifier = Modifier.weight(1f).padding(horizontal = 8.dp),
                        colors = SliderDefaults.colors(
                            thumbColor = MaterialTheme.colorScheme.primary,
                            activeTrackColor = MaterialTheme.colorScheme.primary,
                            inactiveTrackColor = MaterialTheme.colorScheme.outline
                        )
                    )
                    Text(text = "Rápido", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }

            CardConfiguracao {
                Text(
                    text = "Preferências futuras de leitura em voz alta",
                    style = MaterialTheme.typography.bodyLarge,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Spacer(modifier = Modifier.height(4.dp))
                LinhaComCheckbox(
                    texto = "Lembretes de Medicamentos",
                    enabled = !salvando,
                    marcado = lerMedicamentos,
                    onMarcadoChange = {
                        lerMedicamentos = it
                        mensagemSucesso = null
                        mensagemErro = null
                    }
                )
                LinhaComCheckbox(
                    texto = "Alertas de Saúde",
                    enabled = !salvando,
                    marcado = lerAlertasEmergencia,
                    onMarcadoChange = {
                        lerAlertasEmergencia = it
                        mensagemSucesso = null
                        mensagemErro = null
                    }
                )
                LinhaComCheckbox(
                    texto = "Eventos da Agenda",
                    enabled = !salvando,
                    marcado = lerCompromissos,
                    onMarcadoChange = {
                        lerCompromissos = it
                        mensagemSucesso = null
                        mensagemErro = null
                    }
                )
            }

            Button(
                onClick = {
                    if (!salvando) {
                        salvando = true
                        mensagemSucesso = null
                        mensagemErro = null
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
                        ) { sucesso, erro ->
                            salvando = false
                            if (sucesso) {
                                mensagemSucesso = "Configurações de voz salvas com sucesso."
                            } else {
                                mensagemErro = erro ?: "Não foi possível salvar as configurações de voz."
                            }
                        }
                    }
                },
                enabled = !salvando,
                shape = RoundedCornerShape(percent = 50),
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp)
            ) {
                if (salvando) {
                    CircularProgressIndicator(modifier = Modifier.size(20.dp), strokeWidth = 2.dp)
                } else Icon(
                    painter = painterResource(id = R.drawable.save),
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onPrimary,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(text = if (salvando) "Salvando..." else "Salvar Preferências", style = MaterialTheme.typography.labelLarge)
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
            .background(MaterialTheme.colorScheme.surface, RoundedCornerShape(16.dp))
            .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(16.dp))
            .padding(16.dp)
    ) {
        if (titulo != null) {
            Text(
                text = titulo,
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant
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
    enabled: Boolean = true,
    marcado: Boolean,
    onMarcadoChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(text = titulo, style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.onSurface)
            Text(text = descricao, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        Spacer(modifier = Modifier.width(12.dp))
        Switch(
            enabled = enabled,
            checked = marcado,
            onCheckedChange = onMarcadoChange,
            thumbContent = if (marcado) {
                {
                    Icon(
                        painter = painterResource(id = R.drawable.check),
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(SwitchDefaults.IconSize)
                    )
                }
            } else null,
            colors = SwitchDefaults.colors(
                checkedTrackColor = MaterialTheme.colorScheme.primary,
                checkedThumbColor = MaterialTheme.colorScheme.onPrimary,
                checkedIconColor = MaterialTheme.colorScheme.primary,
                uncheckedTrackColor = MaterialTheme.colorScheme.surface,
                uncheckedThumbColor = MaterialTheme.colorScheme.outline,
                uncheckedBorderColor = MaterialTheme.colorScheme.outline
            )
        )
    }
}

@Composable
private fun LinhaComCheckbox(
    texto: String,
    enabled: Boolean = true,
    marcado: Boolean,
    onMarcadoChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(enabled = enabled) { onMarcadoChange(!marcado) }
            .padding(vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Checkbox(
            enabled = enabled,
            checked = marcado,
            onCheckedChange = onMarcadoChange,
            colors = CheckboxDefaults.colors(
                checkedColor = MaterialTheme.colorScheme.primary,
                uncheckedColor = MaterialTheme.colorScheme.outline,
                checkmarkColor = MaterialTheme.colorScheme.onPrimary
            )
        )
        Spacer(modifier = Modifier.width(8.dp))
        Text(text = texto, style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.onSurface)
    }
}

@Composable
@Preview
private fun ConfiguracoesVozPreview() {
    ConfiguracoesVozScreen(onBack = {}, onPerfil = {}, onSalvar = { _, resultado -> resultado(true, null) })
}
