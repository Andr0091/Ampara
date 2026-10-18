package com.example.ampara.ui.screens.core.home

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.example.ampara.R
import com.example.ampara.model.enums.TipoLembrete
import com.example.ampara.ui.components.*
import java.util.Calendar

data class ReminderSummary(val id: String, val name: String, val time: String, val type: TipoLembrete)

@Composable
fun HomeScreen(
    userName: String, pendingReminders: List<ReminderSummary>,
    onOpenAgenda: () -> Unit, onOpenHistory: () -> Unit,
    onOpenProfile: () -> Unit, onConfirmReminder: (ReminderSummary) -> Unit,
    onNavigate: (MainDestination) -> Unit,
    ultimaAtividade: String? = null
) {
    Scaffold(
        topBar = { MainTopAppBar(onProfile = onOpenProfile, title = "Início") },
        bottomBar = { BottomNavBar(MainDestination.HOME, onNavigate) },

    ) { padding ->
        Column(Modifier.fillMaxSize().padding(padding)) {
            // Atalhos permanecem antes e fora da rolagem da lista de ocorrências.
            Column(Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 20.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text("${saudacao()}, $userName", style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onBackground,
                    modifier = Modifier.semantics { heading() })
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    OutlinedButton(onClick = onOpenAgenda, modifier = Modifier.weight(1f).testTag("home-agenda").heightIn(min = 64.dp)) {
                        Icon(painterResource(R.drawable.calendar_month),null,Modifier.size(22.dp));Spacer(Modifier.width(8.dp))
                        Text("Agenda")
                    }
                    OutlinedButton(onClick = onOpenHistory, modifier = Modifier.weight(1f).testTag("home-historico").heightIn(min = 64.dp)) {
                        Icon(painterResource(R.drawable.history),null,Modifier.size(22.dp));Spacer(Modifier.width(8.dp))
                        Text("Histórico")
                    }
                }
            }
            Column(Modifier.weight(1f).verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp).padding(bottom = 20.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text("Lembretes de hoje", style = MaterialTheme.typography.titleMedium,
                    modifier = Modifier.semantics { heading() })
                if (pendingReminders.isEmpty()) {
                    Text("Você está em dia com tudo por hoje.")
                } else {
                    pendingReminders.take(3).forEach { item ->
                        OutlinedCard(Modifier.fillMaxWidth()) {
                            Row(Modifier.fillMaxWidth().padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                                Column(Modifier.weight(1f)) {
                                    Text(item.name, style = MaterialTheme.typography.titleMedium)
                                    Text(item.time, style = MaterialTheme.typography.labelLarge,color=MaterialTheme.colorScheme.primary)
                                }
                                IconButton(onClick = { onConfirmReminder(item) }) {
                                    Icon(painterResource(R.drawable.check_circle), "Confirmar ${item.name}")
                                }
                            }
                        }
                    }
                    TextButton(onClick = onOpenAgenda) {
                        Text(if (pendingReminders.size > 3) "Ver todos na Agenda (${pendingReminders.size})" else "Abrir Agenda")
                    }
                }
                ultimaAtividade?.let { atividade ->
                    Text("Última atividade", style = MaterialTheme.typography.titleMedium)
                    OutlinedCard(Modifier.fillMaxWidth().testTag("home-ultima-atividade")) {
                        Row(Modifier.fillMaxWidth().padding(16.dp),verticalAlignment=Alignment.CenterVertically) {
                            Icon(painterResource(R.drawable.history),null,tint=MaterialTheme.colorScheme.primary)
                            Spacer(Modifier.width(12.dp))
                            Column(Modifier.weight(1f),verticalArrangement=Arrangement.spacedBy(6.dp)) {
                                val partes=atividade.split(" · ",limit=2)
                                Text(partes.first(),style=MaterialTheme.typography.titleSmall)
                                partes.getOrNull(1)?.let { Text(it,style=MaterialTheme.typography.bodyMedium,
                                    color=MaterialTheme.colorScheme.onSurfaceVariant) }
                            }
                        }
                    }
                }
            }
        }
    }
}

private fun saudacao() = when(Calendar.getInstance().get(Calendar.HOUR_OF_DAY)) {
    in 5..11 -> "Bom dia"
    in 12..17 -> "Boa tarde"
    else -> "Boa noite"
}
