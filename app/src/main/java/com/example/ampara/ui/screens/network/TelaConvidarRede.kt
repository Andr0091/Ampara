package com.example.ampara.ui.screens.network

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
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
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.ampara.R
import com.example.ampara.model.enums.PermissionLevel
import com.example.ampara.ui.components.SelectCard
import com.example.ampara.ui.theme.backgroundLight
import com.example.ampara.ui.theme.borderLight
import com.example.ampara.ui.theme.textFieldColors
import com.example.ampara.ui.theme.onPrimaryLight
import com.example.ampara.ui.theme.primaryLight
import com.example.ampara.ui.theme.surfaceLight
import com.example.ampara.ui.theme.textPrimaryLight
import com.example.ampara.ui.theme.textSecondaryLight

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun InviteMemberScreen(
    onBack: () -> Unit,
    onProfile: () -> Unit,
    onSendInvite: (contact: String, level: PermissionLevel) -> Unit
) {
    var contact by remember { mutableStateOf("") }
    var selectedLevel by remember { mutableStateOf(PermissionLevel.NIVEL_1) }

    Scaffold(
        containerColor = backgroundLight,
        topBar = {
            Column {
                CenterAlignedTopAppBar(
                    title = {
                        Text(
                            text = "Convidar Membro Secundário",
                            style = MaterialTheme.typography.titleMedium,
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
                    actions = {
                        IconButton(onClick = onProfile) {
                            Icon(
                                painter = painterResource(id = R.drawable.account_circle),
                                contentDescription = "Perfil",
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
                .padding(20.dp)
        ) {
            Text(
                text = "Adicione alguém de confiança para receber alertas ou acompanhar a rotina.",
                style = MaterialTheme.typography.bodyLarge,
                color = textSecondaryLight
            )

            Spacer(modifier = Modifier.height(24.dp))

            Text(
                text = "Contato (E-mail ou Telefone)",
                style = MaterialTheme.typography.labelLarge,
                color = textPrimaryLight
            )
            Spacer(modifier = Modifier.height(8.dp))
            OutlinedTextField(
                value = contact,
                onValueChange = { contact = it },
                placeholder = { Text("Ex: email@exemplo.com ou (11) 99999-9999") },
                leadingIcon = {
                    Icon(
                        painter = painterResource(id = R.drawable.person),
                        contentDescription = null,
                        tint = textSecondaryLight
                    )
                },
                singleLine = true,
                colors = textFieldColors(),
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(24.dp))

            Text(
                text = "Nível de Permissão",
                style = MaterialTheme.typography.labelLarge,
                color = textPrimaryLight
            )
            Spacer(modifier = Modifier.height(8.dp))

            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                SelectCard(
                    titulo = "Nível 1 - Alertas de emergência",
                    descricao = "Recebe notificações imediatas caso o usuário principal necessite de ajuda.",
                    selecionado = selectedLevel == PermissionLevel.NIVEL_1,
                    onClick = { selectedLevel = PermissionLevel.NIVEL_1 }
                )
                SelectCard(
                    titulo = "Nível 2 - Visão geral",
                    descricao = "Além dos alertas, pode visualizar o painel geral de bem-estar e atividades recentes.",
                    selecionado = selectedLevel == PermissionLevel.NIVEL_2,
                    onClick = { selectedLevel = PermissionLevel.NIVEL_2 }
                )
            }

            Spacer(modifier = Modifier.height(28.dp))

            Button(
                onClick = { onSendInvite(contact, selectedLevel) },
                enabled = contact.isNotBlank(),
                shape = RoundedCornerShape(percent = 50),
                colors = ButtonDefaults.buttonColors(
                    containerColor = primaryLight,
                    contentColor = onPrimaryLight,
                    disabledContainerColor = borderLight,
                    disabledContentColor = surfaceLight
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp)
            ) {
                Icon(
                    painter = painterResource(id = R.drawable.send),
                    contentDescription = null,
                    tint = onPrimaryLight,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(text = "Enviar convite", style = MaterialTheme.typography.labelLarge)
            }
        }
    }
}

@Composable
@Preview
private fun InviteMemberPreview() {
    InviteMemberScreen(onBack = {}, onProfile = {}, onSendInvite = { _, _ -> })
}
