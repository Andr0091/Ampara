package com.example.ampara.ui.screens.perfil

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.*
import androidx.compose.ui.unit.dp
import com.example.ampara.model.enums.PerfilAcessibilidade
import com.example.ampara.ui.components.MainTopAppBar
import com.example.ampara.ui.theme.AcessibilidadeFeedbackUtils
import com.example.ampara.ui.theme.FontScale
import com.example.ampara.ui.theme.PreferenciasFeedback
import com.example.ampara.viewmodel.OperacaoStatus

enum class TamanhoFonteOpcao(val rotulo: String, val scale: FontScale, val descricao: String) {
    PEQUENO("P", FontScale.PEQUENO, "Pequeno"), MEDIO("M", FontScale.MEDIO, "Médio"),
    GRANDE("G", FontScale.GRANDE, "Grande"), EXTRA_GRANDE("EG", FontScale.EXTRA_GRANDE, "Extra grande")
}
data class ConfiguracoesAcessibilidade(
    val tamanhoFonte: TamanhoFonteOpcao = TamanhoFonteOpcao.MEDIO,
    val altoContraste: Boolean = false, val perfil: PerfilAcessibilidade? = null,
    val modoEscuro: Boolean = false
)

/** Somente uma seleção explícita aplica recomendações; restaurar a conta preserva seus ajustes. */
internal fun ConfiguracoesAcessibilidade.recomendada(perfil: PerfilAcessibilidade) = copy(
    perfil = perfil,
    tamanhoFonte = when(perfil) {
        PerfilAcessibilidade.VISUAL -> TamanhoFonteOpcao.EXTRA_GRANDE
        PerfilAcessibilidade.ELDER, PerfilAcessibilidade.MOTORA -> TamanhoFonteOpcao.GRANDE
        else -> TamanhoFonteOpcao.MEDIO
    }, altoContraste = perfil == PerfilAcessibilidade.VISUAL
)

@Composable
fun AcessibilidadeScreen(
    configuracoesIniciais: ConfiguracoesAcessibilidade = ConfiguracoesAcessibilidade(),
    usuarioCarregado: Boolean = true, usuarioId: String = "",
    operacaoStatus: OperacaoStatus = OperacaoStatus.Idle,
    onPreviewFonte: (FontScale) -> Unit = {}, onPreviewContraste: (Boolean) -> Unit = {},
    onPreviewModoEscuro: (Boolean?) -> Unit = {}, onBack: () -> Unit,
    onSalvar: (ConfiguracoesAcessibilidade, (Boolean) -> Unit) -> Unit
) {
    var config by remember(usuarioId) { mutableStateOf(configuracoesIniciais) }
    var inicializado by remember(usuarioId) { mutableStateOf(false) }
    var tentativa by remember(usuarioId) { mutableStateOf<ConfiguracoesAcessibilidade?>(null) }
    var solicitando by remember(usuarioId) { mutableStateOf(false) }
    val ocupado = operacaoStatus is OperacaoStatus.Carregando || solicitando
    val habilitado = usuarioCarregado && inicializado && !ocupado
    BackHandler(enabled = ocupado) {}
    LaunchedEffect(usuarioCarregado, configuracoesIniciais, ocupado) {
        if (usuarioCarregado && !ocupado) { config = configuracoesIniciais; inicializado = true }
    }
    fun visualizar(nova: ConfiguracoesAcessibilidade) {
        config = nova
        onPreviewFonte(nova.tamanhoFonte.scale)
        onPreviewContraste(nova.altoContraste)
        onPreviewModoEscuro(nova.modoEscuro)
    }
    fun aplicar(nova: ConfiguracoesAcessibilidade) {
        if (!habilitado || solicitando) return
        solicitando = true
        tentativa = nova
        visualizar(nova)
        onSalvar(nova) { sucesso ->
            solicitando = false
            if (!sucesso) visualizar(configuracoesIniciais)
        }
    }
    LaunchedEffect(operacaoStatus) {
        if (operacaoStatus is OperacaoStatus.Erro) visualizar(configuracoesIniciais)
    }
    val contexto = LocalContext.current
    var feedback by remember(usuarioId) { mutableStateOf(AcessibilidadeFeedbackUtils.ler(contexto, usuarioId)) }
    var mensagemFeedback by remember(usuarioId) { mutableStateOf<String?>(null) }
    fun guardarFeedback(nova: PreferenciasFeedback) {
        if (AcessibilidadeFeedbackUtils.guardar(contexto, usuarioId, nova)) {
            feedback = nova; mensagemFeedback = null
        } else mensagemFeedback = "Não foi possível salvar. Tente novamente."
    }
    Scaffold(topBar = { MainTopAppBar(title = "Acessibilidade", backEnabled = !ocupado, onBack = { if (!ocupado) onBack() }) }) { padding ->
        Column(Modifier.fillMaxSize().padding(padding).verticalScroll(rememberScrollState()).padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)) {
            if(operacaoStatus is OperacaoStatus.Carregando || operacaoStatus is OperacaoStatus.Erro) Text(
                if(operacaoStatus is OperacaoStatus.Erro) operacaoStatus.mensagem else "Salvando preferência…",
                color = if(operacaoStatus is OperacaoStatus.Erro) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite })
            if (operacaoStatus is OperacaoStatus.Erro && tentativa != null) {
                TextButton(onClick = { aplicar(tentativa!!) }) { Text("Tentar novamente") }
            }
            Text("Perfil de Acessibilidade", style = MaterialTheme.typography.titleMedium, modifier = Modifier.semantics { heading() })
            Column(Modifier.selectableGroup(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                PerfilAcessibilidade.entries.forEach { perfil ->
                    Surface(shape = MaterialTheme.shapes.medium,
                        border=androidx.compose.foundation.BorderStroke(if(config.perfil==perfil) 2.dp else 1.dp,
                            if(config.perfil==perfil) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant),
                        color = if(config.perfil == perfil) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surface) {
                        Row(Modifier.fillMaxWidth().heightIn(min = maxOf(64.dp, LocalMinimumInteractiveComponentSize.current))
                            .selectable(selected = config.perfil == perfil, enabled = habilitado, role = Role.RadioButton,
                                onClick = { aplicar(config.recomendada(perfil)) }).padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                            RadioButton(selected = config.perfil == perfil, onClick = null, enabled = habilitado)
                            Text(perfil.label, Modifier.padding(start = 12.dp).weight(1f))
                        }
                    }
                }
            }
            Text(when(config.perfil) {
                PerfilAcessibilidade.ELDER -> "Leitura maior. Você pode ajustar o tamanho abaixo."
                PerfilAcessibilidade.VISUAL -> "Leitura ampliada e alto contraste. Ative o TalkBack nas configurações do Android, se desejar."
                PerfilAcessibilidade.MOTORA -> "Controles com área mínima de toque de 64 dp."
                PerfilAcessibilidade.AUDITION -> "Confirmações e erros aparecem em texto e ícones; o som é opcional."
                else -> "Leitura e controles no tamanho padrão."
            })
            Text("Tamanho da Fonte", style = MaterialTheme.typography.titleMedium, modifier = Modifier.semantics { heading() })
            Column(Modifier.selectableGroup(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                TamanhoFonteOpcao.entries.chunked(2).forEach { linha ->
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        linha.forEach { opcao ->
                            OutlinedCard(Modifier.weight(1f)) {
                                Box(Modifier.fillMaxWidth().heightIn(min = maxOf(64.dp, LocalMinimumInteractiveComponentSize.current))
                                    .selectable(selected = config.tamanhoFonte == opcao, enabled = habilitado, role = Role.RadioButton,
                                        onClick = { aplicar(config.copy(tamanhoFonte = opcao)) })
                                    .semantics { contentDescription = "Tamanho da fonte: ${opcao.descricao}" }
                                    .padding(12.dp), contentAlignment = Alignment.Center) {
                                    Text(opcao.descricao, color = if(config.tamanhoFonte == opcao) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface)
                                }
                            }
                        }
                    }
                }
            }
            PreferenciaSwitch("Alto contraste", config.altoContraste, habilitado) { aplicar(config.copy(altoContraste = it)) }
            PreferenciaSwitch("Modo escuro", config.modoEscuro, habilitado) { aplicar(config.copy(modoEscuro = it)) }
            HorizontalDivider()
            Text("Sinais de interação", style = MaterialTheme.typography.titleMedium, modifier = Modifier.semantics { heading() })
            PreferenciaSwitch("Vibração de interação", feedback.tatil, habilitado && usuarioId.isNotBlank()) { guardarFeedback(feedback.copy(tatil = it)) }
            PreferenciaSwitch("Sons de interação", feedback.sonoro, habilitado && usuarioId.isNotBlank()) { guardarFeedback(feedback.copy(sonoro = it)) }
            mensagemFeedback?.let { Text(it, Modifier.semantics { liveRegion = LiveRegionMode.Polite }) }
            Surface(shape=MaterialTheme.shapes.large,color=MaterialTheme.colorScheme.primaryContainer,
                contentColor=MaterialTheme.colorScheme.onPrimaryContainer) {
                Column(Modifier.fillMaxWidth().padding(20.dp),verticalArrangement=Arrangement.spacedBy(12.dp)) {
                    Text("Orientação para TalkBack", style = MaterialTheme.typography.titleMedium)
                    Text("Abra Configurações do Android → Acessibilidade → TalkBack. O Ampara não ativa o leitor automaticamente.")
                }
            }
        }
    }
}

@Composable
private fun PreferenciaSwitch(titulo: String, marcado: Boolean, habilitado: Boolean, alterar: (Boolean) -> Unit) {
    Row(Modifier.fillMaxWidth().heightIn(min = LocalMinimumInteractiveComponentSize.current).padding(vertical=8.dp), verticalAlignment = Alignment.CenterVertically) {
        Text(titulo, Modifier.weight(1f))
        Switch(checked = marcado, enabled = habilitado, onCheckedChange = alterar,
            modifier = Modifier.semantics { contentDescription = titulo; stateDescription = if(marcado) "Ativado" else "Desativado" })
    }
}
