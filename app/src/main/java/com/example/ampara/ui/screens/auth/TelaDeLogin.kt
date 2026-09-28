package com.example.ampara.ui.screens.auth

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.ampara.R
import com.example.ampara.ui.theme.AmparaTheme
import com.example.ampara.ui.theme.backgroundLight
import com.example.ampara.ui.theme.borderLight
import com.example.ampara.ui.theme.linkLight
import com.example.ampara.ui.theme.onPrimaryLight
import com.example.ampara.ui.theme.primaryLight
import com.example.ampara.ui.theme.surfaceLight
import com.example.ampara.ui.theme.textFieldColors
import com.example.ampara.ui.theme.textPrimaryLight
import com.example.ampara.ui.theme.textSecondaryLight

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LoginScreen(
    onRegisterAccount: () -> Unit,
    onForgotPassword: () -> Unit,
    onLoginSuccess: () -> Unit,
    onLoginGoogle: () -> Unit,
    onAutenticar: (email: String, senha: String, onResultado: (Boolean, String?) -> Unit) -> Unit = { _, _, cb -> cb(true, null) }
) {
    var email by remember { mutableStateOf("") }
    var senha by remember { mutableStateOf("") }
    var mensagemErro by remember { mutableStateOf<String?>(null) }

    Column(
        modifier = Modifier
            .background(backgroundLight)
            .fillMaxSize()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Bottom
        ) {
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .weight(4f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                style = MaterialTheme.typography.displayLarge,
                text = "Bem-vindo de volta",
                color = textSecondaryLight
            )

            Spacer(modifier = Modifier.height(28.dp))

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
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = primaryLight,
                    unfocusedBorderColor = borderLight,
                    focusedLabelColor = primaryLight,
                    unfocusedLabelColor = textPrimaryLight,
                    focusedContainerColor = surfaceLight,
                    unfocusedContainerColor = surfaceLight
                ),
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

            Spacer(modifier = Modifier.height(10.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Start
            ) {
                Text(
                    text = "Esqueci minha senha",
                    color = linkLight,
                    style = MaterialTheme.typography.bodyLarge,
                    modifier = Modifier.clickable { onForgotPassword() }
                )
            }

            Spacer(modifier = Modifier.height(24.dp))

            Button(
                onClick = {
                    val domainRegex = Regex("^[a-zA-Z0-9._%+-]+@(gmail\\.com|outlook\\.com|hotmail\\.com)$")
                    if (email.isBlank() || senha.isBlank()) {
                        mensagemErro = "Preencha o e-mail e a senha para entrar."
                    } else if (!domainRegex.matches(email.trim().lowercase())) {
                        mensagemErro = "Informe um e-mail válido (@gmail.com, @outlook.com ou @hotmail.com)."
                    } else {
                        onAutenticar(email, senha) { sucesso, erro ->
                            if (sucesso) {
                                mensagemErro = null
                                onLoginSuccess()
                            } else {
                                mensagemErro = erro ?: "E-mail ou senha incorretos."
                            }
                        }
                    }
                },
                colors = ButtonDefaults.buttonColors(
                    containerColor = primaryLight,
                    contentColor = onPrimaryLight
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp)
            ) {
                Text(
                    text = "Entrar",
                    style = MaterialTheme.typography.labelLarge
                )

                Spacer(modifier = Modifier.width(4.dp))

                Image(
                    modifier = Modifier.size(24.dp),
                    painter = painterResource(R.drawable.login),
                    contentDescription = null,
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            OutlinedButton(
                onClick = { onRegisterAccount() },
                border = BorderStroke(1.5.dp, primaryLight),
                colors = ButtonDefaults.outlinedButtonColors(
                    contentColor = linkLight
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
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .padding(horizontal = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                HorizontalDivider(modifier = Modifier.weight(1f), color = borderLight)
                Text(
                    text = "Ou entre com",
                    color = textSecondaryLight,
                    style = MaterialTheme.typography.labelLarge,
                    modifier = Modifier.padding(horizontal = 10.dp)
                )
                HorizontalDivider(modifier = Modifier.weight(1f), color = borderLight)
            }

            Spacer(modifier = Modifier.height(14.dp))

            OutlinedButton(
                onClick = { onLoginGoogle() },
                border = BorderStroke(1.5.dp, borderLight),
                colors = ButtonDefaults.outlinedButtonColors(
                    contentColor = textPrimaryLight
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp)
            ) {
                Image(
                    painter = painterResource(id = R.drawable.google_logo),
                    contentDescription = "Continuar com o Google",
                    modifier = Modifier.size(56.dp),
                    contentScale = ContentScale.Fit
                )
                Spacer(modifier = Modifier.size(2.dp))
                Spacer(modifier = Modifier.width(10.dp))
                Text(
                    text = "Continuar com Google",
                    style = MaterialTheme.typography.labelMedium
                )
            }
        }
    }
}

@Composable
@Preview
fun LoginPreview() {
    AmparaTheme {
        LoginScreen(
            onRegisterAccount = {},
            onForgotPassword = {},
            onLoginSuccess = {},
            onLoginGoogle = {}
        )
    }
}
