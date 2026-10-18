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
import androidx.compose.foundation.layout.heightIn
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
    onNavigate: (MainDestination) -> Unit,
    onOnlineIdentity: () -> Unit = {}
) {
    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            Column {
                CenterAlignedTopAppBar(
                    title = {
                        Text(
                            text = if (isApoiador) "Perfil do Apoiador" else "Ampara",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                    },
                    navigationIcon = {
                        IconButton(onClick = onBack) {
                            Icon(
                                painter = painterResource(id = R.drawable.arrow_back),
                                contentDescription = "Voltar",
                                tint = MaterialTheme.colorScheme.primary
                            )
                        }
                    },
                    colors = TopAppBarDefaults.centerAlignedTopAppBarColors(containerColor = MaterialTheme.colorScheme.surface)
                )
                HorizontalDivider(color = MaterialTheme.colorScheme.outline, thickness = 1.dp)
            }
        },
        bottomBar = {
            BottomNavBar(
                currentDestination = MainDestination.SETTINGS,
                isApoiador = isApoiador,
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
            Text(text = name, style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.onSurface)
            
            if (!email.isNullOrBlank() && email != "usuario@ampara.com") {
                Text(text = email, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }

            Spacer(modifier = Modifier.height(24.dp))
            ProfileItem(
                title = "Identidade online",
                description = "Conectar ou verificar o vínculo sem alterar seus dados locais",
                iconId = R.drawable.lock,
                onClick = onOnlineIdentity
            )
            Spacer(modifier = Modifier.height(16.dp))

            ProfileItem(
                title = "Dados Pessoais",
                description = "Consulte e atualize seus próprios dados",
                iconId = R.drawable.person,
                onClick = onPersonalData
            )
            Spacer(modifier = Modifier.height(10.dp))
            Column(modifier = Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                ProfileItem("Acessibilidade", "Ajuste seu texto, contraste e tema neste aparelho",
                    R.drawable.accessibility_new, onAccessibility)
                if (!isApoiador) ProfileItem("Voz e Saudações", "Volume e preferências; leitura em voz alta indisponível",
                    R.drawable.record_voice_over, onVoiceSettings)
                ProfileItem("Rede de Apoio", "Vínculos e acompanhamento remoto indisponíveis",
                    R.drawable.group, onSupportNetwork)
                ProfileItem("Termos e Privacidade", "Leia sobre como protegemos seus dados",
                    R.drawable.privacy_tip, onTerms)
                if (isApoiador) Text("Dados Pessoais e preferências pertencem somente à sua conta local.")
            }
            Spacer(modifier = Modifier.height(20.dp))

            Button(
                onClick = onSignOut,
                shape = RoundedCornerShape(percent = 50),
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.errorContainer,
                    contentColor = MaterialTheme.colorScheme.error
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 56.dp)
            ) {
                Icon(
                    painter = painterResource(id = R.drawable.logout),
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.error,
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
            .background(MaterialTheme.colorScheme.primary, CircleShape)
    ) {
        Text(
            text = name.firstOrNull()?.uppercase() ?: "?",
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onPrimary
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
            .clickable(role = androidx.compose.ui.semantics.Role.Button, onClick = onClick)
            .background(MaterialTheme.colorScheme.surface, RoundedCornerShape(14.dp))
            .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(14.dp))
            .padding(14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .size(40.dp)
                .background(MaterialTheme.colorScheme.primary, CircleShape)
        ) {
            Icon(
                painter = painterResource(id = iconId),
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onPrimary,
                modifier = Modifier.size(20.dp)
            )
        }
        Spacer(modifier = Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(text = title, style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.onSurface)
            Text(text = description, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        Icon(
            painter = painterResource(id = R.drawable.chevron_right),
            contentDescription = null,
            tint = MaterialTheme.colorScheme.outline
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
