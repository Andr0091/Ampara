package com.example.ampara.ui.screens.core.planner

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.ampara.R
import com.example.ampara.model.enums.StatusLembrete
import com.example.ampara.model.enums.TipoLembrete
import com.example.ampara.ui.components.BadgeStatus
import com.example.ampara.ui.components.BottomNavBar
import com.example.ampara.ui.components.MainDestination
import com.example.ampara.ui.theme.backgroundLight
import com.example.ampara.ui.theme.borderLight
import com.example.ampara.ui.theme.dangerLight
import com.example.ampara.ui.theme.onPrimaryLight
import com.example.ampara.ui.theme.primaryLight
import com.example.ampara.ui.theme.successLight
import com.example.ampara.ui.theme.surfaceLight
import com.example.ampara.ui.theme.textPrimaryLight
import com.example.ampara.ui.theme.textSecondaryLight
import com.example.ampara.ui.theme.warningLight

data class AgendaItem(
    val id: String,
    val name: String,
    val time: String,
    val type: TipoLembrete,
    val status: StatusLembrete
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PlannerScreen(
    items: List<AgendaItem>,
    onBack: () -> Unit,
    onPerfil: () -> Unit,
    onCriarLembrete: () -> Unit,
    onAbrirLembrete: (AgendaItem) -> Unit,
    onConfirmarLembrete: (AgendaItem) -> Unit,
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
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = surfaceLight
                    )
                )
                HorizontalDivider(color = borderLight, thickness = 1.dp)
            }
        },
        bottomBar = {
            BottomNavBar(
                currentDestination = MainDestination.PLANNER,
                onNavigate = onNavigate
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = onCriarLembrete,
                containerColor = primaryLight,
                contentColor = onPrimaryLight
            ) {
                Icon(
                    painter = painterResource(id = R.drawable.add),
                    contentDescription = "Criar lembrete"
                )
            }
        }
    ) { paddingValues ->
        if (items.isEmpty()) {
            EstadoVazioAgenda(modifier = Modifier.padding(paddingValues))
        } else {
            val grouped = items.groupBy { periodoDoHorario(it.time) }

            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues)
                    .padding(horizontal = 20.dp),
                contentPadding = PaddingValues(top = 16.dp, bottom = 96.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                listOf("Manhã", "Tarde", "Noite").forEach { period ->
                    val list = grouped[period]?.sortedBy { it.time }
                    if (!list.isNullOrEmpty()) {
                        item {
                            Text(
                                text = period,
                                style = MaterialTheme.typography.titleMedium,
                                color = textPrimaryLight,
                                modifier = Modifier.padding(top = 6.dp, bottom = 2.dp)
                            )
                        }
                        items(list) { item ->
                            CardItemAgenda(
                                item = item,
                                onClick = { onAbrirLembrete(item) },
                                onConfirmar = { onConfirmarLembrete(item) }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun CardItemAgenda(
    item: AgendaItem,
    onClick: () -> Unit,
    onConfirmar: () -> Unit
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
        Icon(
            painter = painterResource(
                id = if (item.type == TipoLembrete.MEDICAMENTO) R.drawable.medication else R.drawable.event
            ),
            contentDescription = null,
            tint = primaryLight,
            modifier = Modifier.size(24.dp)
        )
        Spacer(modifier = Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(text = item.name, style = MaterialTheme.typography.bodyLarge, color = textPrimaryLight)
            Text(text = item.time, style = MaterialTheme.typography.bodyMedium, color = textSecondaryLight)
        }

        when (item.status) {
            StatusLembrete.PENDENTE -> {
                IconButton(onClick = onConfirmar) {
                    Icon(
                        painter = painterResource(id = R.drawable.check_circle),
                        contentDescription = "Confirmar ${item.name}",
                        tint = borderLight
                    )
                }
            }
            StatusLembrete.CONCLUIDO -> BadgeStatus(texto = "Concluído", cor = successLight)
            StatusLembrete.ATRASADO -> BadgeStatus(texto = "Atrasado", cor = warningLight)
            StatusLembrete.PERDIDO -> BadgeStatus(texto = "Perdido", cor = dangerLight)
        }
    }
}

@Composable
private fun EstadoVazioAgenda(modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Icon(
            painter = painterResource(id = R.drawable.calendar_month),
            contentDescription = null,
            tint = borderLight,
            modifier = Modifier.size(56.dp)
        )
        Spacer(modifier = Modifier.height(16.dp))
        Text(
            text = "Nenhum lembrete cadastrado ainda",
            style = MaterialTheme.typography.titleMedium,
            color = textPrimaryLight,
            textAlign = TextAlign.Center
        )
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = "Toque no botão + para criar o primeiro lembrete.",
            style = MaterialTheme.typography.bodyMedium,
            color = textSecondaryLight,
            textAlign = TextAlign.Center
        )
    }
}

private fun periodoDoHorario(horario: String): String {
    val hora = horario.substringBefore(":").toIntOrNull() ?: 0
    return when (hora) {
        in 5..11 -> "Manhã"
        in 12..17 -> "Tarde"
        else -> "Noite"
    }
}

@Composable
@Preview
private fun PlannerScreenPreview() {
    PlannerScreen(
        items = listOf(
            AgendaItem("1", "Losartana 50mg", "08:00", TipoLembrete.MEDICAMENTO, StatusLembrete.CONCLUIDO),
            AgendaItem("2", "Metformina", "12:30", TipoLembrete.MEDICAMENTO, StatusLembrete.ATRASADO),
            AgendaItem("3", "Consulta cardiologista", "16:30", TipoLembrete.COMPROMISSO, StatusLembrete.PENDENTE),
            AgendaItem("4", "Sinvastatina", "22:00", TipoLembrete.MEDICAMENTO, StatusLembrete.PENDENTE)
        ),
        onBack = {},
        onPerfil = {},
        onCriarLembrete = {},
        onAbrirLembrete = {},
        onConfirmarLembrete = {},
        onNavigate = {}
    )
}
