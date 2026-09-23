package com.example.ampara.ui.screens.core.planner

import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.ampara.R
import com.example.ampara.model.ReminderStatus
import com.example.ampara.model.ReminderType
import com.example.ampara.ui.components.BadgeStatus
import com.example.ampara.ui.components.BottomNavBar
import com.example.ampara.ui.components.MainDestination
import com.example.ampara.ui.theme.backgroundLight
import com.example.ampara.ui.theme.borderLight
import com.example.ampara.ui.theme.dangerLight
import com.example.ampara.ui.theme.primaryContainerLight
import com.example.ampara.ui.theme.primaryLight
import com.example.ampara.ui.theme.successLight
import com.example.ampara.ui.theme.surfaceLight
import com.example.ampara.ui.theme.textPrimaryLight
import com.example.ampara.ui.theme.textSecondaryLight
import com.example.ampara.ui.theme.warningLight

data class HistoryItem(
    val id: String,
    val name: String,
    val dateText: String,
    val type: ReminderType,
    val status: ReminderStatus
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HistoryScreen(
    items: List<HistoryItem>,
    onBack: () -> Unit,
    onPerfil: () -> Unit,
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
                        IconButton(onClick = onPerfil) {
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
                currentDestination = MainDestination.PLANNER,
                onNavigate = onNavigate
            )
        }
    ) { paddingValues ->
        Column(modifier = Modifier.padding(paddingValues)) {
            Text(
                text = "Histórico de Atividades",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = textPrimaryLight,
                modifier = Modifier.padding(20.dp)
            )

            if (items.isEmpty()) {
                EstadoVazioHistorico()
            } else {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 20.dp),
                    contentPadding = PaddingValues(bottom = 24.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(items) { item -> CardHistorico(item) }
                }
            }
        }
    }
}

@Composable
private fun CardHistorico(item: HistoryItem) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(surfaceLight, RoundedCornerShape(14.dp))
            .border(1.dp, borderLight, RoundedCornerShape(14.dp))
            .padding(14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .size(40.dp)
                .background(primaryContainerLight, CircleShape)
        ) {
            Icon(
                painter = painterResource(
                    id = if (item.type == ReminderType.MEDICAMENTO) R.drawable.medication else R.drawable.event
                ),
                contentDescription = null,
                tint = primaryLight,
                modifier = Modifier.size(20.dp)
            )
        }
        Spacer(modifier = Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(text = item.name, style = MaterialTheme.typography.bodyLarge, color = textPrimaryLight)
            Text(text = item.dateText, style = MaterialTheme.typography.bodyMedium, color = textSecondaryLight)
        }
        Spacer(modifier = Modifier.width(8.dp))
        when (item.status) {
            ReminderStatus.CONCLUIDO -> BadgeStatus("Concluído", successLight, R.drawable.check_circle)
            ReminderStatus.ATRASADO -> BadgeStatus("Atrasado", warningLight, R.drawable.schedule)
            ReminderStatus.PERDIDO -> BadgeStatus("Perdido", dangerLight, R.drawable.cancel)
            ReminderStatus.PENDENTE -> Unit // não deveria aparecer no histórico
        }
    }
}

@Composable
private fun EstadoVazioHistorico() {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Icon(
            painter = painterResource(id = R.drawable.history),
            contentDescription = null,
            tint = borderLight,
            modifier = Modifier.size(56.dp)
        )
        Spacer(modifier = Modifier.height(16.dp))
        Text(
            text = "Nenhuma atividade no histórico ainda.",
            style = MaterialTheme.typography.titleMedium,
            color = textPrimaryLight,
            textAlign = TextAlign.Center
        )
    }
}

@Composable
@Preview
private fun HistoryScreenPreview() {
    HistoryScreen(
        items = listOf(
            HistoryItem("1", "Losartana", "Ontem 22:00", ReminderType.MEDICAMENTO, ReminderStatus.CONCLUIDO),
            HistoryItem("2", "Vitamina", "Ontem 18:00", ReminderType.MEDICAMENTO, ReminderStatus.ATRASADO),
            HistoryItem("3", "Médico", "Segunda 10:00", ReminderType.COMPROMISSO, ReminderStatus.PERDIDO)
        ),
        onBack = {},
        onPerfil = {},
        onNavigate = {}
    )
}
