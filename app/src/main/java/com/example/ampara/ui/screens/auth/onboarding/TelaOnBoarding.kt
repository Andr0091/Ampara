package com.example.ampara.ui.screens.auth.onboarding

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.selection.selectable
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.ui.semantics.Role
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ampara.model.enums.PerfilAcessibilidade
import com.example.ampara.ui.theme.textFieldColors
import com.example.ampara.ui.components.OpcoesIdentidadeOnline
data class OnboardingDados(
    val perfil: PerfilAcessibilidade = PerfilAcessibilidade.ELDER,
    val nome: String = "",
    val telefone: String = "",
    val email: String? = null,
    val tamanhoFonte: String = "MEDIO",
    val altoContraste: Boolean = false,
    val eParaMesmoUsuario: Boolean = true,
    val ehApoiador: Boolean = false,
    val criarIdentidadeOnline: Boolean = false,
    val codigoPareamento: String? = null
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun OnboardingScreen(
    salvando: Boolean = false,
    onNavigateToLogin: () -> Unit,
    onConcluirUsuarioPrincipal: (dados: OnboardingDados, onErro: (String) -> Unit) -> Unit,
    onConcluirApoiador: (dados: OnboardingDados, onErro: (String) -> Unit) -> Unit
) {
    var step by remember { mutableIntStateOf(1) }

    var perfilSelecionado by remember { mutableStateOf(PerfilAcessibilidade.ELDER) }
    var tamanhoFonte by remember { mutableStateOf("GRANDE") }
    var altoContraste by remember { mutableStateOf(false) }

    var nome by remember { mutableStateOf("") }
    var telefone by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }

    var mostrarAjudaEmail by remember { mutableStateOf(false) }

    var eParaMesmoUsuario by remember { mutableStateOf(true) }
    var opcaoOutraPessoa by remember { mutableStateOf<String?>(null) } // "CONFIGURAR_OUTRO" ou "REDE_APOIO"

    var identidadeOnline by remember { mutableStateOf(false) }
    var autorizouOnline by remember { mutableStateOf(false) }

    var mensagemErro by remember { mutableStateOf<String?>(null) }

    val totalSteps = if (!eParaMesmoUsuario && opcaoOutraPessoa == "REDE_APOIO") 6 else 5

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .safeDrawingPadding()
            .verticalScroll(rememberScrollState())
            .padding(24.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Etapa $step de $totalSteps",
                modifier = Modifier.weight(1f),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                text = "Entrar ou criar conta",
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.weight(1f).clickable(role = Role.Button, onClick = onNavigateToLogin).minimumInteractiveComponentSize()
            )
        }

        Spacer(modifier = Modifier.height(6.dp))
        LinearProgressIndicator(
            progress = { step / totalSteps.toFloat() },
            color = MaterialTheme.colorScheme.primary,
            trackColor = MaterialTheme.colorScheme.outline,
            modifier = Modifier
                .fillMaxWidth()
                .height(6.dp)
        )

        Spacer(modifier = Modifier.height(24.dp))

        Column {
            when (step) {
                1 -> {
                    Text(
                        text = "Qual desses perfis combina mais com você?",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "As configurações de acessibilidade serão aplicadas automaticamente.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(20.dp))

                    PerfilAcessibilidade.entries.forEach { perfil ->
                        CardOpcao(
                            titulo = perfil.label,
                            selecionado = perfil == perfilSelecionado,
                            onClick = {
                                perfilSelecionado = perfil
                                when (perfil) {
                                    PerfilAcessibilidade.ELDER -> {
                                        tamanhoFonte = "GRANDE"
                                        altoContraste = false
                                    }
                                    PerfilAcessibilidade.VISUAL -> {
                                        tamanhoFonte = "EXTRA_GRANDE"
                                        altoContraste = true
                                    }
                                    PerfilAcessibilidade.AUDITION -> {
                                        tamanhoFonte = "MEDIO"
                                        altoContraste = true
                                    }
                                    PerfilAcessibilidade.MOTORA -> {
                                        tamanhoFonte = "GRANDE"
                                        altoContraste = false
                                    }
                                    PerfilAcessibilidade.PADRAO -> {
                                        tamanhoFonte = "MEDIO"
                                        altoContraste = false
                                    }
                                }
                            }
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                    }
                }

                2 -> {
                    Text(
                        text = "Como devemos te chamar?",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "Informe o seu nome ou como prefere ser identificado pelo aplicativo.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(20.dp))

                    OutlinedTextField(
                        value = nome,
                        onValueChange = {
                            nome = it
                            mensagemErro = null
                        },
                        label = { Text("Nome completo") },
                        singleLine = true,
                        colors = textFieldColors(),
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                3 -> {
                    Text(
                        text = "Qual é o seu telefone de contato?",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "O telefone ajuda na identificação local do seu cadastro.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(20.dp))

                    OutlinedTextField(
                        value = telefone,
                        onValueChange = {
                            telefone = it
                            mensagemErro = null
                        },
                        label = { Text("Telefone / Celular") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                        colors = textFieldColors(),
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                4 -> {
                    if (mostrarAjudaEmail) {
                        Text(
                            text = "Orientação para cadastro de e-mail",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Spacer(modifier = Modifier.height(10.dp))

                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(MaterialTheme.colorScheme.primaryContainer, RoundedCornerShape(16.dp))
                                .border(1.dp, MaterialTheme.colorScheme.primary, RoundedCornerShape(16.dp))
                                .padding(16.dp)
                        ) {
                            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                Text(
                                    text = "Preciso de ajuda?",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.primary
                                )
                                Text(
                                    text = "Você pode pedir auxílio a um familiar, cuidador ou pessoa de confiança para ajudar a cadastrar ou criar um e-mail.",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = "Não se preocupe: o Ampara funciona perfeitamente offline e permite usar o aplicativo sem e-mail.",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(20.dp))

                        Button(
                            onClick = {
                                email = ""
                                mostrarAjudaEmail = false
                                mensagemErro = null
                                step = 5
                            },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = MaterialTheme.colorScheme.primary,
                                contentColor = MaterialTheme.colorScheme.onPrimary
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 52.dp)
                        ) {
                            Text("Continuar cadastro sem e-mail")
                        }
                    } else {
                        Text(
                            text = "Qual é o seu e-mail?",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "O e-mail é opcional. Se você não souber, pode continuar sem e-mail.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(modifier = Modifier.height(20.dp))

                        OutlinedTextField(
                            value = email,
                            onValueChange = {
                                email = it
                                mensagemErro = null
                            },
                            label = { Text("E-mail (opcional)") },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                            colors = textFieldColors(),
                            modifier = Modifier.fillMaxWidth()
                        )

                        Spacer(modifier = Modifier.height(16.dp))

                        OutlinedButton(
                            onClick = {
                                mostrarAjudaEmail = true
                            },
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.primary),
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 52.dp)
                        ) {
                            Text("Não sei meu e-mail")
                        }
                    }
                }

                5 -> {
                    Text(
                        text = "É você que vai usar o aplicativo?",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "Confirme se você é o usuário principal ou se está auxiliando na configuração.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(20.dp))

                    CardOpcao(
                        titulo = "Sim, sou eu que vou usar",
                        selecionado = eParaMesmoUsuario,
                        onClick = {
                            eParaMesmoUsuario = true
                            opcaoOutraPessoa = null
                        }
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    CardOpcao(
                        titulo = "Não, estou configurando para outra pessoa ou vou apoiar",
                        selecionado = !eParaMesmoUsuario,
                        onClick = {
                            eParaMesmoUsuario = false
                        }
                    )

                    if (!eParaMesmoUsuario) {
                        Spacer(modifier = Modifier.height(20.dp))
                        Text(
                            text = "Escolha como deseja continuar:",
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Spacer(modifier = Modifier.height(10.dp))

                        CardOpcao(
                            titulo = "Estou configurando para outra pessoa usar",
                            selecionado = opcaoOutraPessoa == "CONFIGURAR_OUTRO",
                            onClick = { opcaoOutraPessoa = "CONFIGURAR_OUTRO" }
                        )

                        Spacer(modifier = Modifier.height(10.dp))

                        CardOpcao(
                            titulo = "Quero ser um apoio (cuidador)",
                            selecionado = opcaoOutraPessoa == "REDE_APOIO",
                            onClick = { opcaoOutraPessoa = "REDE_APOIO" }
                        )
                    }
                }

                6 -> {
                    if (!eParaMesmoUsuario && opcaoOutraPessoa == "REDE_APOIO") {
                        Text("Quero ser um apoio", style = MaterialTheme.typography.titleMedium)
                        Spacer(modifier = Modifier.height(12.dp))
                        Text("Seu perfil será salvo como cuidador neste aparelho. Isso não cria vínculo com outra pessoa.")
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(com.example.ampara.model.ContencaoRedeApoio.mensagem)
                    }
                }
            }

            val etapaFinal = step == totalSteps || (step == 5 && (eParaMesmoUsuario || opcaoOutraPessoa == "CONFIGURAR_OUTRO"))
            if (etapaFinal) {
                OpcoesIdentidadeOnline(
                    online = identidadeOnline,
                    autorizado = autorizouOnline,
                    habilitado = !salvando,
                    onOnline = { identidadeOnline = it; autorizouOnline = false },
                    onAutorizacao = { autorizouOnline = it }
                )
            }
            if (mensagemErro != null) {
                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    text = mensagemErro!!,
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodyMedium,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        Row(
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            if (step > 1) {
                OutlinedButton(
                    enabled = !salvando,
                    onClick = {
                        step--
                        mensagemErro = null
                    },
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.primary),
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 52.dp)
                ) {
                    Text("Voltar", style = MaterialTheme.typography.labelLarge)
                }
            }

            Button(
                enabled = !salvando,
                onClick = conclusao@{
                    if (salvando) return@conclusao
                    val finalizing = (step == totalSteps) || (step == 5 && eParaMesmoUsuario) || (step == 5 && opcaoOutraPessoa == "CONFIGURAR_OUTRO")

                    if (finalizing && identidadeOnline && !autorizouOnline) {
                        mensagemErro = "Autorize explicitamente a criação online ou escolha continuar somente neste aparelho."
                        return@conclusao
                    }
                    when (step) {
                        1 -> {
                            step++
                            mensagemErro = null
                        }
                        2 -> {
                            if (nome.isBlank()) {
                                mensagemErro = "Por favor, informe o seu nome para continuar."
                            } else {
                                step++
                                mensagemErro = null
                            }
                        }
                        3 -> {
                            if (telefone.isBlank()) {
                                mensagemErro = "Por favor, informe o telefone para continuar."
                            } else {
                                step++
                                mensagemErro = null
                            }
                        }
                        4 -> {
                            step++
                            mensagemErro = null
                        }
                        5 -> {
                            if (!eParaMesmoUsuario && opcaoOutraPessoa == null) {
                                mensagemErro = "Por favor, selecione uma opção para continuar."
                            } else if (finalizing) {
                                val dadosFinais = OnboardingDados(
                                    perfil = perfilSelecionado,
                                    nome = nome.ifBlank { "Usuário Ampara" },
                                    telefone = telefone,
                                    email = email.ifBlank { null },
                                    tamanhoFonte = tamanhoFonte,
                                    altoContraste = altoContraste,
                                    eParaMesmoUsuario = eParaMesmoUsuario,
                                    ehApoiador = false,
                                    criarIdentidadeOnline = identidadeOnline && autorizouOnline,
                                    codigoPareamento = null
                                )
                                onConcluirUsuarioPrincipal(dadosFinais) { erro ->
                                    mensagemErro = erro
                                }
                            } else {
                                step++
                                mensagemErro = null
                            }
                        }
                        6 -> {
                            val dadosFinais = OnboardingDados(
                                perfil = perfilSelecionado,
                                nome = nome.ifBlank { "Usuário Ampara" },
                                telefone = telefone,
                                email = email.ifBlank { null },
                                tamanhoFonte = tamanhoFonte,
                                altoContraste = altoContraste,
                                eParaMesmoUsuario = eParaMesmoUsuario,
                                ehApoiador = !eParaMesmoUsuario && opcaoOutraPessoa == "REDE_APOIO",
                                criarIdentidadeOnline = identidadeOnline && autorizouOnline,
                                codigoPareamento = null
                            )

                            if (dadosFinais.ehApoiador) {
                                onConcluirApoiador(dadosFinais) { erro ->
                                    mensagemErro = erro
                                }
                            } else {
                                onConcluirUsuarioPrincipal(dadosFinais) { erro ->
                                    mensagemErro = erro
                                }
                            }
                        }
                    }
                },
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary
                ),
                modifier = Modifier
                    .weight(1f)
                    .heightIn(min = 52.dp)
            ) {
                val isUltimo = (step == totalSteps) || (step == 5 && eParaMesmoUsuario) || (step == 5 && opcaoOutraPessoa == "CONFIGURAR_OUTRO")
                if (salvando) CircularProgressIndicator(modifier = Modifier.size(20.dp), strokeWidth = 2.dp)
                Text(if (salvando) "Salvando..." else if (isUltimo) "Concluir" else "Próximo", style = MaterialTheme.typography.labelLarge)
            }
        }
    }
}

@Composable
private fun CardOpcao(
    titulo: String,
    selecionado: Boolean,
    onClick: () -> Unit
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .fillMaxWidth()
            .selectable(selected = selecionado, role = Role.RadioButton, onClick = onClick).minimumInteractiveComponentSize()
            .background(
                if (selecionado) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surface,
                RoundedCornerShape(14.dp)
            )
            .border(
                width = if (selecionado) 2.dp else 1.dp,
                color = if (selecionado) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline,
                shape = RoundedCornerShape(14.dp)
            )
            .padding(16.dp)
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .size(20.dp)
                .background(if (selecionado) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surface, CircleShape)
                .border(1.5.dp, if (selecionado) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline, CircleShape)
        ) {
            if (selecionado) {
                Box(
                    modifier = Modifier
                        .size(8.dp)
                        .background(MaterialTheme.colorScheme.onPrimary, CircleShape)
                )
            }
        }
        Spacer(modifier = Modifier.width(12.dp))
        Text(
            text = titulo,
            style = MaterialTheme.typography.bodyLarge,
            fontWeight = if (selecionado) FontWeight.Bold else FontWeight.Normal,
            color = MaterialTheme.colorScheme.onSurface
        )
    }
}

@Composable
@Preview
private fun OnboardingScreenPreview() {
    OnboardingScreen(
        onNavigateToLogin = {},
        onConcluirUsuarioPrincipal = { _, _ -> },
        onConcluirApoiador = { _, _ -> }
    )
}
