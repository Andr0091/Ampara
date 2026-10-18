package com.example.ampara.ui.screens.perfil

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.layout.heightIn
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.ui.semantics.*
import com.example.ampara.model.enums.PerfilAcessibilidade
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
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
import com.example.ampara.ui.components.CardConfiguration
import com.example.ampara.ui.theme.AcessibilidadeFeedbackUtils
import com.example.ampara.ui.theme.FontScale
import com.example.ampara.viewmodel.OperacaoStatus

enum class TamanhoFonteOpcao(val rotulo: String, val scale: FontScale, val descricao: String) {
    PEQUENO("P", FontScale.PEQUENO, "Pequeno"),
    MEDIO("M", FontScale.MEDIO, "Médio"),
    GRANDE("G", FontScale.GRANDE, "Grande"),
    EXTRA_GRANDE("EG", FontScale.EXTRA_GRANDE, "Extra grande")
}

data class ConfiguracoesAcessibilidade(
    val tamanhoFonte: TamanhoFonteOpcao = TamanhoFonteOpcao.MEDIO,
    val altoContraste: Boolean = false,
    val perfil: PerfilAcessibilidade? = null,
    val modoEscuro: Boolean = false
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AcessibilidadeScreen(
    configuracoesIniciais: ConfiguracoesAcessibilidade = ConfiguracoesAcessibilidade(),
    usuarioCarregado: Boolean = true,
    usuarioId: String = "",
    operacaoStatus: OperacaoStatus = OperacaoStatus.Idle,
    onPreviewFonte: (FontScale) -> Unit = {},
    onPreviewContraste: (Boolean) -> Unit = {},
    onPreviewModoEscuro: (Boolean?) -> Unit = {},
    onBack: () -> Unit,
    onSalvar: (ConfiguracoesAcessibilidade) -> Unit
) {
    var tamanhoFonte by remember { mutableStateOf(configuracoesIniciais.tamanhoFonte) }
    var altoContraste by remember { mutableStateOf(configuracoesIniciais.altoContraste) }
    var perfilSelecionado by remember { mutableStateOf(configuracoesIniciais.perfil) }
    var modoEscuro by remember { mutableStateOf(configuracoesIniciais.modoEscuro) }
    var dadosInicializados by remember { mutableStateOf(false) }

    LaunchedEffect(usuarioCarregado) {
        if (usuarioCarregado && !dadosInicializados) {
            tamanhoFonte = configuracoesIniciais.tamanhoFonte
            altoContraste = configuracoesIniciais.altoContraste
            perfilSelecionado = configuracoesIniciais.perfil
            modoEscuro = configuracoesIniciais.modoEscuro

            dadosInicializados = true
        }
    }

    LaunchedEffect(tamanhoFonte, usuarioCarregado, dadosInicializados) {
        if (usuarioCarregado && dadosInicializados) {
            onPreviewFonte(tamanhoFonte.scale)
        }
    }

    LaunchedEffect(altoContraste, usuarioCarregado, dadosInicializados) {
        if (usuarioCarregado && dadosInicializados) {
            onPreviewContraste(altoContraste)
        }
    }

    LaunchedEffect(modoEscuro, usuarioCarregado, dadosInicializados) {
        if (usuarioCarregado && dadosInicializados) {
            onPreviewModoEscuro(modoEscuro)
        }
    }

    val context = LocalContext.current

    var feedback by remember(usuarioId) { mutableStateOf(AcessibilidadeFeedbackUtils.ler(context, usuarioId)) }
    var mensagemFeedback by remember(usuarioId) { mutableStateOf<String?>(null) }
    fun guardarFeedback(novas: com.example.ampara.ui.theme.PreferenciasFeedback) {
        if (AcessibilidadeFeedbackUtils.guardar(context, usuarioId, novas)) {
            feedback = novas
            mensagemFeedback = "Preferências de feedback salvas para esta conta."
        } else mensagemFeedback = "Não foi possível salvar o feedback. Tente novamente."
    }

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
                    colors = TopAppBarDefaults.centerAlignedTopAppBarColors(containerColor = MaterialTheme.colorScheme.surface)
                )
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant, thickness = 1.dp)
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
                text = "Acessibilidade",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )

            Text("Fonte e cores são uma prévia. Toque em Salvar Configurações para guardar as alterações na sua conta.", style = MaterialTheme.typography.bodyMedium)

            when (operacaoStatus) {
                is OperacaoStatus.Sucesso -> {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .semantics { liveRegion = LiveRegionMode.Polite }
                            .background(MaterialTheme.colorScheme.primaryContainer, RoundedCornerShape(12.dp))
                            .border(1.dp, MaterialTheme.colorScheme.tertiary, RoundedCornerShape(12.dp))
                            .padding(12.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = operacaoStatus.mensagem,
                            style = MaterialTheme.typography.bodyLarge,
                            color = MaterialTheme.colorScheme.tertiary,
                            fontWeight = FontWeight.Bold,
                            textAlign = TextAlign.Center
                        )
                    }
                }
                is OperacaoStatus.Erro -> {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .semantics { liveRegion = LiveRegionMode.Polite }
                            .background(MaterialTheme.colorScheme.errorContainer, RoundedCornerShape(12.dp))
                            .border(1.dp, MaterialTheme.colorScheme.error, RoundedCornerShape(12.dp))
                            .padding(12.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = operacaoStatus.mensagem,
                            style = MaterialTheme.typography.bodyLarge,
                            color = MaterialTheme.colorScheme.error,
                            fontWeight = FontWeight.Bold,
                            textAlign = TextAlign.Center
                        )
                    }
                }
                else -> Unit
            }

            CardConfiguration(titulo = "Orientação para TalkBack (Leitor de Tela)", iconeId = R.drawable.accessibility_new) {
                Text(
                    text = "Para usar o leitor de tela, abra Configurações do Android → Acessibilidade → TalkBack. A ativação é uma escolha sua; selecionar um perfil no Ampara não ativa o TalkBack.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            CardConfiguration(titulo = "Sinais de interação", iconeId = R.drawable.touch_app) {
                Text("Estes controles são salvos ao mudar, só para sua conta. Som e vibração dependem do aparelho e respeitam o silêncio, Não Perturbe e os ajustes do Android. Confirmações e erros também aparecem em texto.")
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    Text("Vibração de interação", Modifier.weight(1f))
                    Switch(checked = feedback.tatil, enabled = usuarioCarregado && usuarioId.isNotBlank(),
                        onCheckedChange = { guardarFeedback(feedback.copy(tatil = it)) },
                        modifier = Modifier.semantics { contentDescription = "Vibração de interação" })
                }
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    Text("Sons de interação", Modifier.weight(1f))
                    Switch(checked = feedback.sonoro, enabled = usuarioCarregado && usuarioId.isNotBlank(),
                        onCheckedChange = { guardarFeedback(feedback.copy(sonoro = it)) },
                        modifier = Modifier.semantics { contentDescription = "Sons de interação" })
                }
                mensagemFeedback?.let { Text(it, Modifier.semantics { liveRegion = LiveRegionMode.Polite }) }
            }

            CardConfiguration(titulo = "Tamanho da Fonte", iconeId = R.drawable.format_size) {
                Text(
                    text = "Ajuste o tamanho dos textos no aplicativo.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(12.dp))
                Row(
                    modifier = Modifier.fillMaxWidth().selectableGroup(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    TamanhoFonteOpcao.entries.forEach { opcao ->
                        val ativo = opcao == tamanhoFonte
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .selectable(selected = ativo, role = Role.RadioButton, onClick = { tamanhoFonte = opcao })
                                .semantics { contentDescription = "Tamanho da fonte: ${opcao.descricao}" }
                                .minimumInteractiveComponentSize()
                                .background(
                                    if (ativo) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surface,
                                    RoundedCornerShape(12.dp)
                                )
                                .border(
                                    width = if (ativo) 2.dp else 1.dp,
                                    color = if (ativo) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline,
                                    shape = RoundedCornerShape(12.dp)
                                )
                                .padding(vertical = 14.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = opcao.rotulo,
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold,
                                color = if (ativo) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }
            }

            CardConfiguration(titulo = "Alto Contraste", iconeId = R.drawable.contrast) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Aumenta o contraste das cores para facilitar a leitura.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.weight(1f)
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Switch(
                        checked = altoContraste,
                        modifier = Modifier.semantics { contentDescription = "Alto contraste"; stateDescription = if (altoContraste) "Ativado" else "Desativado" },
                        onCheckedChange = {
                            altoContraste = it
                        },
                        colors = SwitchDefaults.colors(
                            checkedTrackColor = MaterialTheme.colorScheme.primary,
                            checkedThumbColor = MaterialTheme.colorScheme.onPrimary,
                            uncheckedTrackColor = MaterialTheme.colorScheme.surface,
                            uncheckedThumbColor = MaterialTheme.colorScheme.outline,
                            uncheckedBorderColor = MaterialTheme.colorScheme.outline
                        )
                    )
                }
            }

            CardConfiguration(titulo = "Modo escuro", iconeId = R.drawable.contrast) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Utilizar cores escuras em todo o aplicativo.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.weight(1f)
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Switch(
                        checked = modoEscuro,
                        modifier = Modifier.semantics { contentDescription = "Modo escuro"; stateDescription = if (modoEscuro) "Ativado" else "Desativado" },
                        onCheckedChange = {
                            modoEscuro = it
                        },
                        colors = SwitchDefaults.colors(
                            checkedTrackColor = MaterialTheme.colorScheme.primary,
                            checkedThumbColor = MaterialTheme.colorScheme.onPrimary,
                            uncheckedTrackColor = MaterialTheme.colorScheme.surface,
                            uncheckedThumbColor = MaterialTheme.colorScheme.outline,
                            uncheckedBorderColor = MaterialTheme.colorScheme.outline
                        )
                    )
                }
            }

            CardConfiguration(titulo = "Perfil de Acessibilidade", iconeId = R.drawable.accessibility_new) {
                Text(
                    text = "Escolha seu perfil. Fonte, contraste e tema são ajustes independentes e serão preservados.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(12.dp))
                Column(modifier = Modifier.selectableGroup(), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    PerfilAcessibilidade.entries.forEach { perfil ->
                        CardPerfilAcessibilidade(
                            perfil = perfil,
                            selecionado = perfil == perfilSelecionado,
                            onClick = {
                                perfilSelecionado = perfil
                            }
                        )
                    }
                }
            }

            Button(
                onClick = {
                    onSalvar(
                        ConfiguracoesAcessibilidade(
                            tamanhoFonte = tamanhoFonte,
                            altoContraste = altoContraste,
                            perfil = perfilSelecionado,
                            modoEscuro = modoEscuro
                        )
                    )
                },
                enabled = usuarioCarregado && operacaoStatus !is OperacaoStatus.Carregando,
                shape = RoundedCornerShape(percent = 50),
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary,
                    disabledContainerColor = MaterialTheme.colorScheme.outline,
                    disabledContentColor = MaterialTheme.colorScheme.surface
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 56.dp)
            ) {
                Icon(
                    painter = painterResource(id = R.drawable.save),
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onPrimary,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = if (operacaoStatus is OperacaoStatus.Carregando) "Salvando..." else "Salvar Configurações",
                    style = MaterialTheme.typography.labelLarge
                )
            }
        }
    }
}

@Composable
private fun CardPerfilAcessibilidade(
    perfil: PerfilAcessibilidade,
    selecionado: Boolean,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .selectable(selected = selecionado, role = Role.RadioButton, onClick = onClick)
            .minimumInteractiveComponentSize()
            .background(MaterialTheme.colorScheme.surface, RoundedCornerShape(14.dp))
            .border(
                width = if (selecionado) 2.dp else 1.dp,
                color = if (selecionado) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline,
                shape = RoundedCornerShape(14.dp)
            )
            .padding(12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .size(40.dp)
                .background(MaterialTheme.colorScheme.primaryContainer, CircleShape)
        ) {
            Icon(
                painter = painterResource(id = when (perfil) {
                    PerfilAcessibilidade.VISUAL -> R.drawable.visibility
                    PerfilAcessibilidade.AUDITION -> R.drawable.hearing
                    PerfilAcessibilidade.MOTORA -> R.drawable.touch_app
                    else -> R.drawable.accessibility_new
                }),
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(20.dp)
            )
        }
        Spacer(modifier = Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = perfil.label,
                style = MaterialTheme.typography.bodyLarge,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = when (perfil) {
                    PerfilAcessibilidade.PADRAO -> "Ajustes individuais para seu uso diário."
                    PerfilAcessibilidade.ELDER -> "Leitura facilitada; ajuste a fonte e o contraste como preferir."
                    PerfilAcessibilidade.VISUAL -> "Leitura acessível e orientação para ativar o TalkBack no Android."
                    PerfilAcessibilidade.AUDITION -> "Informações e confirmações em texto. Transcrição indisponível."
                    PerfilAcessibilidade.MOTORA -> "Áreas de toque ampliadas nos controles."
                },
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        Spacer(modifier = Modifier.width(8.dp))
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .size(22.dp)
                .background(if (selecionado) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surface, CircleShape)
                .border(1.5.dp, if (selecionado) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline, CircleShape)
        ) {
            if (selecionado) {
                Box(
                    modifier = Modifier
                        .size(9.dp)
                        .background(MaterialTheme.colorScheme.onPrimary, CircleShape)
                )
            }
        }
    }
}

@Composable
@Preview
private fun AcessibilidadeScreenPreview() {
    AcessibilidadeScreen(onBack = {}, onSalvar = {})
}
