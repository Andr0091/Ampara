package com.example.ampara.ui.screens.profile

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.semantics.*
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.input.TransformedText
import androidx.compose.ui.text.input.OffsetMapping
import com.example.ampara.ui.screens.auth.onboarding.TelefoneBrasilVisual
import androidx.compose.ui.unit.dp
import com.example.ampara.data.local.entity.UsuarioEntity
import com.example.ampara.data.repository.UsuarioRepository
import com.example.ampara.ui.components.TopBackButtonBar
import com.example.ampara.ui.theme.textFieldColors

@Composable
fun DadosPessoaisScreen(
    usuario: UsuarioEntity,
    onBack: () -> Unit,
    onSalvar: (String, String, String?, (Boolean, String?) -> Unit) -> Unit,
    operacaoGravacao: com.example.ampara.viewmodel.OperacaoStatus = com.example.ampara.viewmodel.OperacaoStatus.Idle
) {
    var nome by rememberSaveable(usuario.id) { mutableStateOf(usuario.nome) }
    var sobrenome by rememberSaveable(usuario.id) { mutableStateOf(usuario.sobrenome) }
    var telefone by rememberSaveable(usuario.id) { mutableStateOf(usuario.telefone.orEmpty()) }
    var mensagem by rememberSaveable(usuario.id) { mutableStateOf<String?>(null) }
    var erro by rememberSaveable(usuario.id) { mutableStateOf(false) }
    var salvandoInterno by remember { mutableStateOf(false) }
    val salvando = salvandoInterno || operacaoGravacao is com.example.ampara.viewmodel.OperacaoStatus.Carregando
    LaunchedEffect(operacaoGravacao) {
        when (operacaoGravacao) {
            is com.example.ampara.viewmodel.OperacaoStatus.Sucesso -> { mensagem = operacaoGravacao.mensagem; erro = false; salvandoInterno = false }
            is com.example.ampara.viewmodel.OperacaoStatus.Erro -> { mensagem = operacaoGravacao.mensagem; erro = true; salvandoInterno = false }
            else -> Unit
        }
    }
    androidx.activity.compose.BackHandler(enabled = salvando) {}
    val foco = LocalFocusManager.current
    val telefoneEditavel = usuario.senha.isNullOrBlank()
    val telefoneValido = UsuarioRepository.telefoneValido(telefone)
    val alterado = nome.trim() != usuario.nome || sobrenome.trim() != usuario.sobrenome ||
        telefone.trim() != usuario.telefone.orEmpty()
    fun limparMensagem() { mensagem = null }

    Scaffold(
        modifier = Modifier.imePadding(),
        topBar = { com.example.ampara.ui.components.MainTopAppBar(title = "Dados Pessoais", backEnabled = !salvando, onBack = { if (!salvando) onBack() }) },
        bottomBar = {
            Surface(tonalElevation = 3.dp) {
                Column(Modifier.fillMaxWidth().navigationBarsPadding().padding(16.dp)) {
                    mensagem?.let {
                        Text(it, color = if (erro) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.padding(bottom = 8.dp).semantics {
                                liveRegion = LiveRegionMode.Polite
                            })
                    }
                    Button(
                        modifier = Modifier.fillMaxWidth().heightIn(min = 56.dp),
                        enabled = !salvando && alterado && nome.isNotBlank() && telefoneValido,
                        onClick = {
                            if (!salvando) {
                                foco.clearFocus()
                                salvandoInterno = true
                                mensagem = null
                                onSalvar(nome, sobrenome, telefone.trim().takeIf { it.isNotEmpty() }) { sucesso, falha ->
                                    salvandoInterno = false
                                    erro = !sucesso
                                    mensagem = if (sucesso) "Dados pessoais salvos." else falha ?: "Não foi possível salvar. Tente novamente."
                                }
                            }
                        }
                    ) {
                        Text(if (salvando) "Salvando alterações…" else "Salvar alterações")
                    }
                }
            }
        }
    ) { padding ->
        Column(
            Modifier.fillMaxSize().padding(padding).consumeWindowInsets(padding)
                .verticalScroll(rememberScrollState()).padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text("Mantenha seus dados de contato atualizados.", style = MaterialTheme.typography.bodyMedium,
                modifier = Modifier.semantics { heading() })
            OutlinedTextField(
                value = nome, onValueChange = { nome = it; limparMensagem() },
                label = { Text("Nome") }, singleLine = true, enabled = !salvando,
                isError = nome.isBlank(),
                supportingText = if (nome.isBlank()) ({ Text("Informe o nome.") }) else null,
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
                colors = textFieldColors(), modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = sobrenome, onValueChange = { sobrenome = it; limparMensagem() },
                label = { Text("Sobrenome") }, singleLine = true, enabled = !salvando,
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
                colors = textFieldColors(), modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = telefone, onValueChange = { telefone = it; limparMensagem() },
                label = { Text("Telefone") }, singleLine = true, readOnly = !telefoneEditavel,
                visualTransformation = VisualTransformation { texto ->
                    if(texto.text.all { it in '0'..'9' } && texto.length <= 11) TelefoneBrasilVisual.filter(texto)
                    else TransformedText(texto,OffsetMapping.Identity)
                },
                enabled = !salvando, isError = !telefoneValido,
                supportingText = {
                    Text(when {
                        !telefoneValido -> "Informe de 10 a 15 dígitos ou deixe em branco."
                        !telefoneEditavel -> "Telefone de acesso. Alteração exige verificação de identidade."
                        else -> "Opcional. Inclua o DDD."
                    })
                },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone, imeAction = ImeAction.Done),
                colors = textFieldColors(), modifier = Modifier.fillMaxWidth()
            )
            Text("Informações da conta", style = MaterialTheme.typography.titleSmall,
                modifier = Modifier.semantics { heading() })
            OutlinedTextField(
                value = usuario.email.orEmpty(), onValueChange = {}, readOnly = true,
                label = { Text("E-mail cadastrado") },
                placeholder = { Text("E-mail não informado") },
                supportingText = { Text(if (usuario.email.isNullOrBlank()) "E-mail não informado. Alteração exige verificação de identidade." else "Alteração exige verificação de identidade.") },
                colors = textFieldColors(), modifier = Modifier.fillMaxWidth()
            )
            usuario.dataNascimento?.takeIf { it.isNotBlank() }?.let {
                Text("Informações complementares", style = MaterialTheme.typography.titleSmall,
                    modifier = Modifier.semantics { heading() })
                Text("Data de nascimento: $it")
            }
        }
    }
}
