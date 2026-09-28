package com.example.ampara.ui.screens.network

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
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
import androidx.compose.ui.unit.dp
import com.example.ampara.R
import com.example.ampara.model.enums.NivelPermissao
import com.example.ampara.ui.components.BottomNavBar
import com.example.ampara.ui.components.MainDestination
import com.example.ampara.ui.theme.backgroundLight
import com.example.ampara.ui.theme.borderLight
import com.example.ampara.ui.theme.onPrimaryLight
import com.example.ampara.ui.theme.primaryLight
import com.example.ampara.ui.theme.surfaceLight
import com.example.ampara.ui.theme.textPrimaryLight
import com.example.ampara.ui.theme.textSecondaryLight

data class MembroRedeItem(
    val id: String,
    val nome: String,
    val nivel: NivelPermissao
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SupportNetworkScreen(
    members: List<MembroRedeItem>,
    onBack: () -> Unit,
    onProfile: () -> Unit,
    onOpenMember: (MembroRedeItem) -> Unit,
    onInviteMember: () -> Unit,
    onNavigate: (MainDestination) -> Unit
) {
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
        },
        bottomBar = {
            BottomNavBar(
                currentDestination = MainDestination.SETTINGS,
                onNavigate = onNavigate
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = onInviteMember,
                containerColor = primaryLight,
                contentColor = onPrimaryLight
            ) {
                Icon(
                    painter = painterResource(id = R.drawable.add),
                    contentDescription = "Convidar membro"
                )
            }
        }
    ) { paddingValues ->
        Column(modifier = Modifier.padding(paddingValues)) {
            Column(modifier = Modifier.padding(20.dp)) {
                Text(
                    text = "Rede de Apoio",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = textPrimaryLight
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Gerencie quem tem acesso às suas informações e pode ajudar nos cuidados.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = textSecondaryLight
                )
            }

            if (members.isEmpty()) {
                EmptyNetworkState()
            } else {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 20.dp),
                    contentPadding = PaddingValues(bottom = 96.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(members) { member ->
                        NetworkMemberCard(member = member, onClick = { onOpenMember(member) })
                    }
                }
            }
        }
    }
}

@Composable
private fun NetworkMemberCard(member: MembroRedeItem, onClick: () -> Unit) {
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
                .size(44.dp)
                .background(primaryLight, CircleShape)
        ) {
            Text(
                text = member.nome.firstOrNull()?.uppercase() ?: "?",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = onPrimaryLight
            )
        }
        Spacer(modifier = Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(text = member.nome, style = MaterialTheme.typography.bodyLarge, color = textPrimaryLight)
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(8.dp)
                        .background(member.nivel.color, CircleShape)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = member.nivel.label,
                    style = MaterialTheme.typography.bodyMedium,
                    color = textSecondaryLight
                )
            }
        }
        Icon(
            painter = painterResource(id = R.drawable.chevron_right),
            contentDescription = null,
            tint = borderLight
        )
    }
}

@Composable
private fun EmptyNetworkState() {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Icon(
            painter = painterResource(id = R.drawable.group),
            contentDescription = null,
            tint = borderLight,
            modifier = Modifier.size(56.dp)
        )
        Spacer(modifier = Modifier.height(16.dp))
        Text(
            text = "Você ainda não tem ninguém na sua rede de apoio.",
            style = MaterialTheme.typography.titleMedium,
            color = textPrimaryLight,
            modifier = Modifier.padding(horizontal = 16.dp)
        )
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = "Toque no botão + para convidar alguém de confiança.",
            style = MaterialTheme.typography.bodyMedium,
            color = textSecondaryLight
        )
    }
}

@Composable
@Preview
private fun SupportNetworkScreenPreview() {
    SupportNetworkScreen(
        members = listOf(
            MembroRedeItem("1", "João Silva", NivelPermissao.CUIDADOR_PRINCIPAL),
            MembroRedeItem("2", "Maria Costa", NivelPermissao.NIVEL_1)
        ),
        onBack = {},
        onProfile = {},
        onOpenMember = {},
        onInviteMember = {},
        onNavigate = {}
    )
}
