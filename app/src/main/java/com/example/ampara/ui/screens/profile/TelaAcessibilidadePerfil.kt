package com.example.ampara.ui.screens.perfil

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

enum class TamanhoFonteOpcao(val rotulo: String, val scale: FontScale) {
    PEQUENO("P", FontScale.PEQUENO),
    MEDIO("M", FontScale.MEDIO),
    GRANDE("G", FontScale.GRANDE),
    EXTRA_GRANDE("EG", FontScale.EXTRA_GRANDE)
}

enum class PerfilAcessibilidade(
    val valorBanco: String,
    val titulo: String,
    val descricao: String,
    val iconeId: Int
) {
    FOCO_VISUAL(
        "foco_visual", "Foco Visual / Cego",
        "Amplia textos e botões, ativa leitor de tela e suporte a TalkBack.",
        R.drawable.visibility
    ),
    FOCO_AUDITIVO(
        "foco_auditivo", "Foco Auditivo",
        "Ativa legendas em todas as mídias, transcrição e alertas visuais.",
        R.drawable.hearing
    ),
    FOCO_MOTOR(
        "foco_motor", "Foco Motor",
        "Aumenta o tempo de resposta e áreas de toque.",
        R.drawable.touch_app
    );

    companion object {
        fun deStringBanco(valor: String?): PerfilAcessibilidade {
            if (valor.isNullOrBlank()) return FOCO_MOTOR
            return when (valor.lowercase().trim()) {
                "foco_visual", "deficiencia_visual", "visual", "cego" -> FOCO_VISUAL
                "foco_auditivo", "deficiencia_auditiva", "auditiva", "surdo" -> FOCO_AUDITIVO
                "foco_motor", "deficiencia_motora", "motora" -> FOCO_MOTOR
                else -> FOCO_MOTOR
            }
        }
    }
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

            when (operacaoStatus) {
                is OperacaoStatus.Sucesso -> {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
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
                    text = "Para usar o leitor de tela do sistema, acesse as Configurações do Android -> Acessibilidade -> TalkBack e ative a opção. O Ampara é totalmente compatível com descrições auditivas e navegação por gestos.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            CardConfiguration(titulo = "Tamanho da Fonte", iconeId = R.drawable.format_size) {
                Text(
                    text = "Ajuste o tamanho dos textos no aplicativo.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(12.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    TamanhoFonteOpcao.entries.forEach { opcao ->
                        val ativo = opcao == tamanhoFonte
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clickable {
                                    tamanhoFonte = opcao
                                }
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
                    text = "Otimizações pré-configuradas para diferentes necessidades.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(12.dp))
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    PerfilAcessibilidade.entries.forEach { perfil ->
                        CardPerfilAcessibilidade(
                            perfil = perfil,
                            selecionado = perfil == perfilSelecionado,
                            onClick = {
                                perfilSelecionado = perfil
                                when (perfil) {
                                    PerfilAcessibilidade.FOCO_VISUAL -> {
                                        tamanhoFonte = TamanhoFonteOpcao.EXTRA_GRANDE
                                        altoContraste = true
                                    }
                                    PerfilAcessibilidade.FOCO_AUDITIVO -> {
                                        tamanhoFonte = TamanhoFonteOpcao.MEDIO
                                        altoContraste = true
                                    }
                                    PerfilAcessibilidade.FOCO_MOTOR -> {
                                        tamanhoFonte = TamanhoFonteOpcao.GRANDE
                                        altoContraste = false
                                    }
                                }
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
                    val ehCego = perfilSelecionado == PerfilAcessibilidade.FOCO_VISUAL
                    AcessibilidadeFeedbackUtils.executarVibracaoSucesso(context, ePerfilCegoOuVisual = ehCego)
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
                    .height(56.dp)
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
            .clickable(onClick = onClick)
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
                painter = painterResource(id = perfil.iconeId),
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(20.dp)
            )
        }
        Spacer(modifier = Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = perfil.titulo,
                style = MaterialTheme.typography.bodyLarge,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = perfil.descricao,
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
