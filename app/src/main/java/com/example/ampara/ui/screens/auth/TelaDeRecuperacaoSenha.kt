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
import com.example.ampara.ui.theme.textFieldColors
@Composable
fun RecoverPasswordScreen(
    onNavigateToLogin: () -> Unit,
    onBack: () -> Unit
) {
    Column {
        TopBackButtonBar { onBack() }
        Text("A recuperação de senha local ainda não está disponível. Nenhum e-mail será enviado.", modifier = Modifier.padding(24.dp))
        Text("Se sua sessão neste aparelho ainda for válida, ela continua disponível. Não limpe os dados do aplicativo.", modifier = Modifier.padding(24.dp))
        Button(onClick = onNavigateToLogin, modifier = Modifier.padding(24.dp)) { Text("Voltar ao login") }
    }
}
