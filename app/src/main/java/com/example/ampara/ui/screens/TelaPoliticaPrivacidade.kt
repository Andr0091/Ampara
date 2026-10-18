package com.example.ampara.ui.screens

import android.content.Intent
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.ampara.R
import androidx.core.net.toUri

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PrivacyPolicyScreen(
    onBack: () -> Unit,
    onProfile: () -> Unit,
    onAcceptTerms: () -> Unit,
    salvando: Boolean = false,
    erro: String? = null
) {
    val context = LocalContext.current

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            Column {
                CenterAlignedTopAppBar(
                    title = {
                        Text(
                            text = "Ampara",
                            style = MaterialTheme.typography.titleLarge,
                            color = MaterialTheme.colorScheme.onPrimary
                        )
                    },
                    navigationIcon = {
                        IconButton(onClick = onBack, enabled = !salvando) {
                            Icon(
                                painter = painterResource(id = R.drawable.arrow_back),
                                contentDescription = "Voltar",
                                tint = MaterialTheme.colorScheme.onPrimary
                            )
                        }
                    },
                    actions = {
                        IconButton(onClick = onProfile, enabled = !salvando) {
                            Icon(
                                modifier = Modifier.size(34.dp),
                                painter = painterResource(id = R.drawable.account_circle),
                                contentDescription = "Perfil",
                                tint = MaterialTheme.colorScheme.onPrimary
                            )
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = MaterialTheme.colorScheme.primary,
                        scrolledContainerColor = Color.Unspecified,
                        navigationIconContentColor = Color.Unspecified,
                        titleContentColor = Color.Unspecified,
                        actionIconContentColor = Color.Unspecified
                    )
                )
            }
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(24.dp)
        ) {
            if (erro != null) Text(erro, color = MaterialTheme.colorScheme.error)
            if (salvando) Text("Salvando aceite...")
            Column {
                Text(
                    text = "Termos de Uso",
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Última atualização: 28 de julho de 2026",
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(MaterialTheme.colorScheme.surface, RoundedCornerShape(12.dp))
                    .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(8.dp))
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(20.dp)
            ) {
                TermsSection(
                    title = "1. Aceitação dos Termos",
                    text = "Ao acessar e utilizar o aplicativo Ampara, você concorda em cumprir e ser regido por estes Termos de Uso. Se você não concordar com qualquer parte destes termos, não deverá utilizar nossos serviços."
                )

                TermsSection(
                    title = "2. Uso do Serviço",
                    text = "O aplicativo destina-se a facilitar o agendamento, acompanhamento e suporte diário. Você concorda em usar o serviço apenas para fins legais e de maneira que não infrinja os direitos de terceiros."
                )

                Column {
                    TermsSection(
                        title = "3. Privacidade e Proteção de Dados",
                        text = "A sua privacidade é uma prioridade para nós. Coletamos e processamos suas informações pessoais de acordo com nossa Política de Privacidade."
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    HighlightedNotice("O aplicativo mantém seus dados no dispositivo. A identidade online é opcional; o compartilhamento remoto sensível permanece indisponível.")
                }

                Column {
                    Text(
                        text = "4. Responsabilidades do Usuário",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    listOf(
                        "Fornecer informações precisas, atualizadas e completas durante o registro.",
                        "Manter a segurança e confidencialidade da sua senha e conta.",
                        "Notificar imediatamente o suporte sobre qualquer uso não autorizado da sua conta.",
                        "Assumir a responsabilidade por todas as atividades que ocorram sob a sua conta."
                    ).forEach { item ->
                        ListItem(item)
                    }
                }

                TermsSection(
                    title = "5. Modificações no Serviço e nos Termos",
                    text = "Reservamo-nos o direito de modificar ou descontinuar o serviço a qualquer momento. Também podemos atualizar estes Termos periodicamente. O uso contínuo do aplicativo após alterações constitui aceitação dos novos termos."
                )

                Column {
                    Text(
                        text = "6. Contato e Suporte",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "Se você tiver alguma dúvida sobre estes Termos ou precisar de assistência, entre em contato:",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    ContactLink(
                        drawableId = R.drawable.shield,
                        text = "suporte@ampara.com",
                        onClick = {
                            context.startActivity(
                                Intent(Intent.ACTION_SENDTO, "mailto:suporte@ampara.com".toUri())
                            )
                        }
                    )
                    ContactLink(
                        drawableId = R.drawable.call,
                        text = "telefone de contato",
                        onClick = {
                            context.startActivity(
                                Intent(Intent.ACTION_DIAL, "tel:08001234567".toUri())
                            )
                        }
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End
            ) {
                Button(
                    onClick = onAcceptTerms,
                    enabled = !salvando,
                    shape = RoundedCornerShape(percent = 50),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.primary,
                        contentColor = MaterialTheme.colorScheme.onPrimary
                    ),
                    modifier = Modifier.height(56.dp)
                ) {
                    Text(text = "Aceitar Termos", style = MaterialTheme.typography.labelLarge)
                    Spacer(modifier = Modifier.width(8.dp))
                    Icon(
                        painter = painterResource(id = R.drawable.check_circle),
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onPrimary,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun TermsSection (title: String, text: String) {
    Column {
        Text(text = title, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primary)
        Spacer(modifier = Modifier.height(6.dp))
        Text(text = text, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

@Composable
private fun HighlightedNotice(text: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.background, RoundedCornerShape(10.dp))
            .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(10.dp))
            .padding(12.dp),
        verticalAlignment = Alignment.Top
    ) {
        Icon(
            painter = painterResource(R.drawable.mail),
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(20.dp)
        )
        Spacer(modifier = Modifier.width(8.dp))
        Text(text = text, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

@Composable
private fun ListItem(text: String) {
    Row(modifier = Modifier.fillMaxWidth()) {
        Text(text = "•", color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.padding(end = 8.dp))
        Text(text = text, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

@Composable
private fun ContactLink(drawableId: Int, text: String, onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .clickable(onClick = onClick)
            .padding(vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            painter = painterResource(id = drawableId),
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(20.dp)
        )
        Spacer(modifier = Modifier.width(8.dp))
        Text(text = text, style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
    }
}

@Composable
@Preview
private fun PrivacyPolicyPreview() {
    PrivacyPolicyScreen(onBack = {}, onProfile = {}, onAcceptTerms = {})
}