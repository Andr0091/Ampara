package com.example.ampara.ui.screens.auth

import androidx.compose.foundation.background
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.ampara.R
import com.example.ampara.ui.components.TopBackButtonBar
import com.example.ampara.ui.theme.backgroundLight
import com.example.ampara.ui.theme.textFieldColors
import com.example.ampara.ui.theme.linkLight
import com.example.ampara.ui.theme.onPrimaryLight
import com.example.ampara.ui.theme.primaryLight
import com.example.ampara.ui.theme.textPrimaryLight
import com.example.ampara.ui.theme.textSecondaryLight

@Composable
fun RecoverPasswordScreen(
    onNavigateToLogin: () -> Unit,
    onBack: () -> Unit
) {
    var email by remember { mutableStateOf("") }
    var linkSent by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(backgroundLight)
    ) {
        TopBackButtonBar { onBack() }

        Column(
            modifier = Modifier
                .weight(1f)
                .padding(horizontal = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            if (!linkSent) {
                FormRecover(
                    email = email,
                    onEmailChange = { email = it },
                    onSend = { linkSent = true }
                )
            } else {
                ConfirmShipping(
                    email = email,
                    onResend = { /* reenviar e-mail via Supabase Auth */ },
                    onBackToLogin = onNavigateToLogin
                )
            }
        }
    }
}

@Composable
private fun FormRecover(
    email: String,
    onEmailChange: (String) -> Unit,
    onSend: () -> Unit
) {
    Column(
        horizontalAlignment = Alignment.Start,
        modifier = Modifier.fillMaxWidth()
    ) {
        Text(
            text = "Recuperar senha",
            style = MaterialTheme.typography.displaySmall,
            color = textPrimaryLight
        )

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = "Digite o e-mail da sua conta. Vamos enviar um link para você criar uma senha nova.",
            style = MaterialTheme.typography.bodyLarge,
            color = textSecondaryLight
        )

        Spacer(modifier = Modifier.height(28.dp))

        OutlinedTextField(
            value = email,
            onValueChange = onEmailChange,
            label = { Text("E-mail") },
            singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
            colors = textFieldColors(),
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(24.dp))

        Button(
            onClick = onSend,
            enabled = email.isNotBlank(),
            colors = ButtonDefaults.buttonColors(
                containerColor = primaryLight,
                contentColor = onPrimaryLight
            ),
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp)
        ) {
            Text(
                text = "Enviar link",
                style = MaterialTheme.typography.labelLarge)
        }
    }
}

@Composable
private fun ConfirmShipping(
    email: String,
    onResend: () -> Unit,
    onBackToLogin: () -> Unit
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .size(64.dp)
                .background(primaryLight, CircleShape)
        ) {
            Icon(
                painter = painterResource(R.drawable.check_circle),
                contentDescription = null,
                tint = onPrimaryLight,
                modifier = Modifier.size(32.dp)
            )
        }

        Spacer(modifier = Modifier.height(20.dp))

        Text(
            text = "E-mail enviado",
            style = MaterialTheme.typography.titleLarge,
            color = textPrimaryLight,
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = "Enviamos um link para $email. Verifique sua caixa de entrada.",
            style = MaterialTheme.typography.bodyLarge,
            color = textSecondaryLight,
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(28.dp))

        Button(
            onClick = onBackToLogin,
            colors = ButtonDefaults.buttonColors(
                containerColor = primaryLight,
                contentColor = onPrimaryLight
            ),
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp)
        ) {
            Text(text = "Voltar para o login", style = MaterialTheme.typography.labelLarge)
        }

        Spacer(modifier = Modifier.height(16.dp))

        Text(
            text = "Não recebeu? Reenviar",
            style = MaterialTheme.typography.labelLarge,
            color = linkLight,
            modifier = Modifier.clickable(onClick = onResend)
        )
    }
}

@Composable
@Preview
private fun RecuperarSenhaPreview() {
    RecoverPasswordScreen(
        onBack = {},
        onNavigateToLogin = {}
    )
}
