package com.example.ampara.ui.screens.profile

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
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
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.ampara.R
import com.example.ampara.ui.theme.backgroundLight
import com.example.ampara.ui.theme.borderLight
import com.example.ampara.ui.theme.onPrimaryLight
import com.example.ampara.ui.theme.primaryContainerLight
import com.example.ampara.ui.theme.primaryLight
import com.example.ampara.ui.theme.successLight
import com.example.ampara.ui.theme.surfaceLight
import com.example.ampara.ui.theme.textFieldColors
import com.example.ampara.ui.theme.textPrimaryLight
import com.example.ampara.ui.theme.textSecondaryLight

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DadosPessoaisScreen(
    nomeInicial: String = "",
    sobrenomeInicial: String = "",
    emailInicial: String = "",
    onBack: () -> Unit,
    onSalvar: (nome: String, sobrenome: String, email: String) -> Unit
) {
    var nome by remember(nomeInicial) { mutableStateOf(nomeInicial) }
    var sobrenome by remember(sobrenomeInicial) { mutableStateOf(sobrenomeInicial) }
    var email by remember(emailInicial) { mutableStateOf(emailInicial) }
    var mensagemSucesso by remember { mutableStateOf<String?>(null) }

    Scaffold(
        containerColor = backgroundLight,
        topBar = {
            Column {
                CenterAlignedTopAppBar(
                    title = {
                        Text(
                            text = "Ampara",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            color = primaryLight
                        )
                    },
                    navigationIcon = {
                        IconButton(onClick = onBack) {
                            Icon(
                                painter = painterResource(id = R.drawable.arrow_back),
                                contentDescription = "Voltar",
                                tint = primaryLight
                            )
                        }
                    },
                    colors = TopAppBarDefaults.centerAlignedTopAppBarColors(containerColor = surfaceLight)
                )
                HorizontalDivider(color = borderLight, thickness = 1.dp)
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
                text = "Dados Pessoais",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = textPrimaryLight
            )

            if (mensagemSucesso != null) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(primaryContainerLight, RoundedCornerShape(12.dp))
                        .border(1.dp, successLight, RoundedCornerShape(12.dp))
                        .padding(12.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = mensagemSucesso!!,
                        style = MaterialTheme.typography.bodyLarge,
                        color = successLight,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center
                    )
                }
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(surfaceLight, RoundedCornerShape(16.dp))
                    .border(1.dp, borderLight, RoundedCornerShape(16.dp))
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Column {
                    Text(text = "Nome", style = MaterialTheme.typography.labelLarge, color = textPrimaryLight)
                    Spacer(modifier = Modifier.height(6.dp))
                    OutlinedTextField(
                        value = nome,
                        onValueChange = {
                            nome = it
                            mensagemSucesso = null
                        },
                        singleLine = true,
                        colors = textFieldColors(),
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                Column {
                    Text(text = "Sobrenome", style = MaterialTheme.typography.labelLarge, color = textPrimaryLight)
                    Spacer(modifier = Modifier.height(6.dp))
                    OutlinedTextField(
                        value = sobrenome,
                        onValueChange = {
                            sobrenome = it
                            mensagemSucesso = null
                        },
                        singleLine = true,
                        colors = textFieldColors(),
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                Column {
                    Text(text = "E-mail / Telefone", style = MaterialTheme.typography.labelLarge, color = textPrimaryLight)
                    Spacer(modifier = Modifier.height(6.dp))
                    OutlinedTextField(
                        value = email,
                        onValueChange = {
                            email = it
                            mensagemSucesso = null
                        },
                        singleLine = true,
                        colors = textFieldColors(),
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            Button(
                onClick = {
                    onSalvar(nome, sobrenome, email)
                    mensagemSucesso = "Dados pessoais atualizados com sucesso."
                },
                enabled = nome.isNotBlank(),
                shape = RoundedCornerShape(percent = 50),
                colors = ButtonDefaults.buttonColors(
                    containerColor = primaryLight,
                    contentColor = onPrimaryLight
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp)
            ) {
                Icon(
                    painter = painterResource(id = R.drawable.save),
                    contentDescription = null,
                    tint = onPrimaryLight,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(text = "Salvar Dados", style = MaterialTheme.typography.labelLarge)
            }
        }
    }
}

@Composable
@Preview
private fun DadosPessoaisPreview() {
    DadosPessoaisScreen(onBack = {}, onSalvar = { _, _, _ -> })
}
