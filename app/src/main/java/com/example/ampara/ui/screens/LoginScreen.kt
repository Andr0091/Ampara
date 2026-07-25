package com.example.ampara.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.ampara.R
import com.example.ampara.ui.theme.backgroundLight
import com.example.ampara.ui.theme.borderLight
import com.example.ampara.ui.theme.defaultTextLight
import com.example.ampara.ui.theme.mainBlueLight
import com.example.ampara.ui.theme.textBlueLight

@OptIn(ExperimentalMaterial3Api::class)
@Composable
@Preview
fun LoginScreen() {
    Column(
        modifier = Modifier.background(backgroundLight).fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Image(
            painter = painterResource(id = R.drawable.logo),
            contentDescription = "app logo",
            modifier = Modifier.size(140.dp)
        )

        OutlinedTextField(
            value = "",
            onValueChange = {},
            label = { Text("E-mail") },
            singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = mainBlueLight,
                unfocusedBorderColor = borderLight,
                focusedLabelColor = mainBlueLight,
                unfocusedLabelColor = defaultTextLight
            ),
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(16.dp))

        OutlinedTextField(
            value = "",
            onValueChange = {},
            label = { Text("Senha") },
            singleLine = true,
            visualTransformation = PasswordVisualTransformation(),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = mainBlueLight,
                unfocusedBorderColor = borderLight,
                focusedLabelColor = mainBlueLight,
                unfocusedLabelColor = defaultTextLight
            ),
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = "Esqueci minha senha",
            color = textBlueLight,
            textAlign = TextAlign.End,
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(24.dp))

        // Botão principal — preenchido (containerColor = fundo, contentColor = texto)
        Button(
            onClick = {},
            colors = ButtonDefaults.buttonColors(
                containerColor = mainBlueLight,
                contentColor = Color.White
            ),
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp)
        ) {
            Text(text = "Entrar")
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Botão secundário — contorno (border = linha, contentColor = texto, sem preenchimento)
        OutlinedButton(
            onClick = {},
            border = BorderStroke(1.5.dp, mainBlueLight),
            colors = ButtonDefaults.outlinedButtonColors(
                contentColor = textBlueLight
            ),
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp)
        ) {
            Text(text = "Criar conta")
        }
    }
}

@Composable
@Preview
fun LoginPreview() {
    LoginScreen()
}