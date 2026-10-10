package com.example.ampara.ui.screens.profile

import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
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
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.ampara.R
import com.example.ampara.ui.components.BottomNavBar
import com.example.ampara.ui.components.MainDestination
import com.example.ampara.ui.theme.backgroundLight
import com.example.ampara.ui.theme.borderLight
import com.example.ampara.ui.theme.dangerContainerLight
import com.example.ampara.ui.theme.dangerLight
import com.example.ampara.ui.theme.onPrimaryLight
import com.example.ampara.ui.theme.primaryLight
import com.example.ampara.ui.theme.surfaceLight
import com.example.ampara.ui.theme.textPrimaryLight
import com.example.ampara.ui.theme.textSecondaryLight

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileScreen(
    name: String,
    email: String?,
    photoUrl: String? = null,
    isApoiador: Boolean = false,
    onBack: () -> Unit,
    onPersonalData: () -> Unit,
    onAccessibility: () -> Unit,
    onVoiceSettings: () -> Unit,
    onSupportNetwork: () -> Unit,
    onTerms: () -> Unit,
    onSignOut: () -> Unit,
    onNavigate: (MainDestination) -> Unit
) {
    Scaffold(
        containerColor = backgroundLight,
        topBar = {
            Column {
                CenterAlignedTopAppBar(
                    title = {
                        Text(
                            text = if (isApoiador) "Perfil do Apoiador" else "Ampara",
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
        },
        bottomBar = {
            BottomNavBar(
                currentDestination = MainDestination.SETTINGS,
                onNavigate = onNavigate
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .verticalScroll(rememberScrollState())
                .padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            ProfileAvatar(name = name, photoUrl = photoUrl)
            Spacer(modifier = Modifier.height(12.dp))
            Text(text = name, style = MaterialTheme.typography.titleLarge, color = textPrimaryLight)
            
            if (!email.isNullOrBlank() && email != "usuario@ampara.com") {
                Text(text = email, style = MaterialTheme.typography.bodyMedium, color = textSecondaryLight)
            }

            Spacer(modifier = Modifier.height(24.dp))

            if (!isApoiador) {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    ProfileItem(
                        title = "Dados Pessoais",
                        description = "Atualize suas informações de contato",
                        iconId = R.drawable.person,
                        onClick = onPersonalData
                    )
                    ProfileItem(
                        title = "Acessibilidade",
                        description = "Ajuste o tamanho do texto e contraste",
                        iconId = R.drawable.accessibility_new,
                        onClick = onAccessibility
                    )
                    ProfileItem(
                        title = "Voz e Saudações",
                        description = "Configure como a Ara fala com você",
                        iconId = R.drawable.record_voice_over,
                        onClick = onVoiceSettings
                    )
                    ProfileItem(
                        title = "Rede de Apoio",
                        description = "Gerencie seus contatos de emergência",
                        iconId = R.drawable.group,
                        onClick = onSupportNetwork
                    )
                    ProfileItem(
                        title = "Termos e Privacidade",
                        description = "Leia sobre como protegemos seus dados",
                        iconId = R.drawable.privacy_tip,
                        onClick = onTerms
                    )
                }

                Spacer(modifier = Modifier.height(20.dp))
            } else {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(surfaceLight, RoundedCornerShape(14.dp))
                        .border(1.dp, borderLight, RoundedCornerShape(14.dp))
                        .padding(16.dp)
                ) {
                    Text(
                        text = "Modo Apoiador ativo. As configurações pessoais do usuário assistido são gerenciadas individualmente pelo perfil principal.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = textSecondaryLight
                    )
                }

                Spacer(modifier = Modifier.height(32.dp))
            }

            Button(
                onClick = onSignOut,
                shape = RoundedCornerShape(percent = 50),
                colors = ButtonDefaults.buttonColors(
                    containerColor = dangerContainerLight,
                    contentColor = dangerLight
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp)
            ) {
                Icon(
                    painter = painterResource(id = R.drawable.logout),
                    contentDescription = null,
                    tint = dangerLight,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(text = "Sair da conta", style = MaterialTheme.typography.labelLarge)
            }
        }
    }
}

@Composable
private fun ProfileAvatar(name: String, photoUrl: String?, size: Dp = 88.dp) {
    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .size(size)
            .background(primaryLight, CircleShape)
    ) {
        Text(
            text = name.firstOrNull()?.uppercase() ?: "?",
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold,
            color = onPrimaryLight
        )
    }
}

@Composable
private fun ProfileItem(
    title: String,
    description: String,
    iconId: Int,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .background(surfaceLight, RoundedCornerShape(14.dp))
            .border(1.dp, borderLight, RoundedCornerShape(14.dp))
            .padding(14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .size(40.dp)
                .background(primaryLight, CircleShape)
        ) {
            Icon(
                painter = painterResource(id = iconId),
                contentDescription = null,
                tint = onPrimaryLight,
                modifier = Modifier.size(20.dp)
            )
        }
        Spacer(modifier = Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(text = title, style = MaterialTheme.typography.bodyLarge, color = textPrimaryLight)
            Text(text = description, style = MaterialTheme.typography.bodyMedium, color = textSecondaryLight)
        }
        Icon(
            painter = painterResource(id = R.drawable.chevron_right),
            contentDescription = null,
            tint = borderLight
        )
    }
}

@Composable
@Preview
private fun ProfileScreenPreview() {
    ProfileScreen(
        name = "Maria Silva",
        email = "maria.silva@exemplo.com",
        isApoiador = false,
        onBack = {},
        onPersonalData = {},
        onAccessibility = {},
        onVoiceSettings = {},
        onSupportNetwork = {},
        onTerms = {},
        onSignOut = {},
        onNavigate = {}
    )
}
