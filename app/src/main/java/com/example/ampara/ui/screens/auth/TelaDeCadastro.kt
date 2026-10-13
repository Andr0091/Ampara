package com.example.ampara.ui.screens.auth

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.ampara.ui.components.TopBackButtonBar
import com.example.ampara.ui.theme.backgroundLight
import com.example.ampara.ui.theme.borderLight
import com.example.ampara.ui.theme.linkLight
import com.example.ampara.ui.theme.onPrimaryLight
import com.example.ampara.ui.theme.primaryLight
import com.example.ampara.ui.theme.textFieldColors
import com.example.ampara.ui.theme.textPrimaryLight
import com.example.ampara.ui.theme.textSecondaryLight

@Composable
fun RegisterScreen(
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

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(backgroundLight)
    ) {
        TopBackButtonBar { onBack() }
        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp),
            verticalArrangement = Arrangement.Center,
        ) {
            Text(
                text = "Criar conta",
                style = MaterialTheme.typography.displaySmall,
                color = textPrimaryLight
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "Fale mais sobre você...",
                style = MaterialTheme.typography.bodyMedium,
                color = textSecondaryLight
            )

            Spacer(modifier = Modifier.height(24.dp))

            OutlinedTextField(
                value = nome,
                onValueChange = {
                    nome = it
                    mensagemErro = null
                },
                label = { Text("Nome") },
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
                singleLine = true,
                visualTransformation = PasswordVisualTransformation(),
                colors = textFieldColors(),
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(16.dp))

            OutlinedTextField(
                value = confirmarSenha,
                onValueChange = {
                    confirmarSenha = it
                    mensagemErro = null
                },
                label = { Text("Confirmar senha") },
                singleLine = true,
                visualTransformation = PasswordVisualTransformation(),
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

            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                Checkbox(
                    checked = aceitouTermos,
                    onCheckedChange = { aceitouTermos = it },
                    colors = CheckboxDefaults.colors(
                        checkedColor = primaryLight,
                        uncheckedColor = borderLight,
                        checkmarkColor = onPrimaryLight
                    )
                )
                Text(
                    text = "Li e aceito os Termos de Uso e a Política de Privacidade",
                    style = MaterialTheme.typography.bodyLarge,
                    color = textPrimaryLight
                )
            }

            Spacer(modifier = Modifier.height(22.dp))

            Button(
                onClick = {
                    val domainRegex = Regex("^[a-zA-Z0-9._%+-]+@(gmail\\.com|outlook\\.com|hotmail\\.com)$")
                    val emailLimpo = email.trim().lowercase()
                    if (nome.isBlank()) {
                        mensagemErro = "Informe o seu nome."
                    } else if (!domainRegex.matches(emailLimpo)) {
                        mensagemErro = "Informe um e-mail válido (@gmail.com, @outlook.com ou @hotmail.com)."
                    } else if (senha.length < 4) {
                        mensagemErro = "A senha deve ter pelo menos 4 caracteres."
                    } else if (senha != confirmarSenha) {
                        mensagemErro = "As senhas não coincidem."
                    } else {
                        mensagemErro = null
                        onCriarConta(nome.trim(), sobrenome.trim(), emailLimpo, senha) { erro ->
                            mensagemErro = erro
                        }
                    }
                },
                enabled = aceitouTermos && nome.isNotBlank(),
                colors = ButtonDefaults.buttonColors(
                    containerColor = primaryLight,
                    contentColor = onPrimaryLight
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp)
            ) {
                Text(
                    text = "Criar conta",
                    style = MaterialTheme.typography.labelLarge
                )
            }

            Spacer(modifier = Modifier.height(24.dp))
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 16.dp),
            horizontalArrangement = Arrangement.Center
        ) {
            Text(
                text = "Já tem uma conta? ",
                style = MaterialTheme.typography.bodyLarge,
                color = textSecondaryLight
            )
            Text(
                text = "Entrar",
                style = MaterialTheme.typography.bodyLarge,
                color = linkLight,
                modifier = Modifier.clickable(onClick = onNavigateToLogin)
            )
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
