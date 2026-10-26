package com.example.ampara.ui.screens.auth

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.selection.toggleable
import androidx.compose.ui.semantics.Role
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.Icon
import androidx.compose.ui.res.painterResource
import com.example.ampara.R
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.material3.TextButton
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.ampara.ui.components.TopBackButtonBar
import com.example.ampara.ui.theme.textFieldColors
@Composable
fun RegisterScreen(
    salvando: Boolean = false,
    salvarOnline: Boolean = false,
    onSalvarOnlineChange: (Boolean) -> Unit = {},
    onBack: () -> Unit,
    onNavigateToLogin: () -> Unit,
    onCriarConta: (nome: String, sobrenome: String, email: String, senha: String, onErro: (String) -> Unit) -> Unit = { _, _, _, _, _ -> }
) {
    var nome by remember { mutableStateOf("") }
    var sobrenome by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var senha by remember { mutableStateOf("") }
    var confirmarSenha by remember { mutableStateOf("") }
    var aceitouTermos by remember { mutableStateOf(false) }
    var mensagemErro by remember { mutableStateOf<String?>(null) }
    var mostrarSenha by remember { mutableStateOf(false) }
    var mostrarConfirmacao by remember { mutableStateOf(false) }
    val comprimentoValido = senha.isNotBlank() && senha.length in 12..1024
    val variedade = listOf(senha.any { it.isLowerCase() }, senha.any { it.isUpperCase() },
        senha.any { it.isDigit() }, senha.any { !it.isLetterOrDigit() }).count { it }
    val forte = comprimentoValido && senha.length >= 16 && variedade >= 3
    val corForca = when { !comprimentoValido -> MaterialTheme.colorScheme.error
        forte -> if (MaterialTheme.colorScheme.background.red < .5f) Color(0xFF81C784) else Color(0xFF237A35)
        else -> if (MaterialTheme.colorScheme.background.red < .5f) Color(0xFFFFB74D) else Color(0xFFA65F00) }

    var lendoTermos by rememberSaveable { mutableStateOf(false) }
    if (lendoTermos) {
        androidx.activity.compose.BackHandler { lendoTermos = false }
        com.example.ampara.ui.screens.PrivacyPolicyScreen(
            onBack = { lendoTermos = false }, onProfile = {}, onAcceptTerms = {}, somenteLeitura = true)
        return
    }
    Column(
        modifier = Modifier
            .fillMaxSize()
            .safeDrawingPadding().imePadding()
            .background(MaterialTheme.colorScheme.background)
        , horizontalAlignment = Alignment.CenterHorizontally
    ) {
        TopBackButtonBar { onBack() }
        Column(
            modifier = Modifier
                .weight(1f)
                .widthIn(max = 480.dp)
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.Top,
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(
                text = "Criar conta",
                style = MaterialTheme.typography.displaySmall,
                color = MaterialTheme.colorScheme.onSurface
                , textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "Preencha seus dados para começar.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(24.dp))

            OutlinedTextField(
                value = nome,
                onValueChange = {
                    nome = it
                    mensagemErro = null
                },
                label = { Text("Nome") },
                enabled = !salvando,
                singleLine = true,
                colors = textFieldColors(),
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(16.dp))

            OutlinedTextField(
                value = sobrenome,
                onValueChange = {
                    sobrenome = it
                    mensagemErro = null
                },
                label = { Text("Sobrenome") },
                enabled = !salvando,
                singleLine = true,
                colors = textFieldColors(),
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(16.dp))

            OutlinedTextField(
                value = email,
                onValueChange = {
                    email = it
                    mensagemErro = null
                },
                label = { Text("E-mail") },
                enabled = !salvando,
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                colors = textFieldColors(),
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(16.dp))

            OutlinedTextField(
                value = senha,
                onValueChange = {
                    senha = it
                    mensagemErro = null
                },
                label = { Text("Senha") },
                enabled = !salvando,
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                visualTransformation = if (mostrarSenha) VisualTransformation.None else PasswordVisualTransformation(),
                trailingIcon = {
                    IconButton(enabled = !salvando, onClick = { mostrarSenha = !mostrarSenha }) {
                        Icon(painterResource(if (mostrarSenha) R.drawable.visibility_off else R.drawable.visibility),
                            contentDescription = if (mostrarSenha) "Ocultar senha" else "Mostrar senha")
                    }
                },
                colors = textFieldColors(),
                modifier = Modifier.fillMaxWidth()
            )

            if (senha.isNotEmpty()) {
                Spacer(Modifier.height(8.dp))
                LinearProgressIndicator(progress = { if (!comprimentoValido) .25f else if (forte) 1f else .6f },
                    color = corForca, modifier = Modifier.fillMaxWidth())
                Text("Senha ${if (!comprimentoValido) "fraca" else if (forte) "forte" else "média"}",
                    color = corForca, style = MaterialTheme.typography.labelLarge,
                    modifier = Modifier.fillMaxWidth().padding(top = 4.dp))
                if (!comprimentoValido) Text(if (senha.length > 1024) "A senha está muito longa." else "Use pelo menos 12 caracteres.",
                    style = MaterialTheme.typography.bodySmall, modifier = Modifier.fillMaxWidth())
            }
            Text("Prefira uma frase longa, com letras, números ou símbolos.",
                style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.fillMaxWidth().padding(top = 4.dp))
            Spacer(modifier = Modifier.height(16.dp))

            OutlinedTextField(
                value = confirmarSenha,
                onValueChange = {
                    confirmarSenha = it
                    mensagemErro = null
                },
                label = { Text("Confirmar senha") },
                enabled = !salvando,
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                visualTransformation = if (mostrarConfirmacao) VisualTransformation.None else PasswordVisualTransformation(),
                trailingIcon = {
                    IconButton(enabled = !salvando, onClick = { mostrarConfirmacao = !mostrarConfirmacao }) {
                        Icon(painterResource(if (mostrarConfirmacao) R.drawable.visibility_off else R.drawable.visibility),
                            contentDescription = if (mostrarConfirmacao) "Ocultar confirmação da senha" else "Mostrar confirmação da senha")
                    }
                },
                colors = textFieldColors(),
                modifier = Modifier.fillMaxWidth()
            )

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

            Spacer(modifier = Modifier.height(20.dp))

            Row(Modifier.fillMaxWidth().background(MaterialTheme.colorScheme.surface,MaterialTheme.shapes.medium)
                .padding(8.dp), verticalAlignment = Alignment.CenterVertically) {
                Checkbox(checked = aceitouTermos, enabled = !salvando, onCheckedChange = { aceitouTermos = it },
                    modifier = Modifier.minimumInteractiveComponentSize())
                Column(Modifier.weight(1f)) {
                    Text("Li e aceito", style = MaterialTheme.typography.bodyLarge)
                    TextButton(enabled = !salvando, onClick = { lendoTermos = true }) { Text("Termos de Uso e Política de Privacidade") }
                }
            }

            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Checkbox(checked = salvarOnline, enabled = !salvando, onCheckedChange = onSalvarOnlineChange)
                Text("Salvar também meu perfil básico online.", modifier = Modifier.weight(1f))
            }
            Text("Envia nome, papel e identificadores. Identidade temporária, sem recuperação por e-mail ou senha.",
                style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)

            Spacer(modifier = Modifier.height(22.dp))

            Button(
                onClick = cadastro@{
                    if (salvando) return@cadastro
                    val emailLimpo = com.example.ampara.seguranca.CredenciaisLocais.normalizarEmail(email)
                    if (nome.isBlank()) {
                        mensagemErro = "Informe o seu nome."
                    } else if (!com.example.ampara.seguranca.CredenciaisLocais.emailValido(emailLimpo)) {
                        mensagemErro = "Informe um e-mail válido."
                    } else if (senha.isBlank() || senha.length !in 12..1024) {
                        mensagemErro = "Use uma senha de 12 a 1024 caracteres."
                    } else if (senha != confirmarSenha) {
                        mensagemErro = "As senhas não coincidem."
                    } else {
                        mensagemErro = null
                        onCriarConta(nome.trim(), sobrenome.trim(), emailLimpo, senha) { erro ->
                            mensagemErro = erro
                        }
                    }
                },
                enabled = !salvando && aceitouTermos && nome.isNotBlank() && comprimentoValido,
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 56.dp)
            ) {
                if (salvando) CircularProgressIndicator(modifier = Modifier.size(20.dp), strokeWidth = 2.dp)
                Text(
                    text = if (salvando) "Salvando..." else "Criar conta",
                    style = MaterialTheme.typography.labelLarge
                )
            }

            Spacer(modifier = Modifier.height(24.dp))
        Column(Modifier.fillMaxWidth().padding(bottom = 12.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Text("Já tem uma conta?", style = MaterialTheme.typography.bodyLarge)
            TextButton(enabled = !salvando, onClick = onNavigateToLogin) { Text("Entrar") }
        }
        }
    }
}

@Composable
@Preview
private fun RegisterScreenPreview() {
    RegisterScreen(
        onBack = {},
        onNavigateToLogin = {}
    )
}
