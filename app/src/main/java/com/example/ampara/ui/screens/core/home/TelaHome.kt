package com.example.ampara.ui.screens.core.home

import android.content.Context
import android.view.accessibility.AccessibilityManager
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
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.Role
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.ampara.R
import com.example.ampara.model.enums.TipoLembrete
import com.example.ampara.ui.components.BottomNavBar
import com.example.ampara.ui.components.MainDestination
import com.example.ampara.ui.components.MainTopAppBar
import java.util.Calendar

data class ReminderSummary(
    val id: String,
    val name: String,
    val time: String,
    val type: TipoLembrete
)

@Composable
fun HomeScreen(
    userName: String,
    pendingReminders: List<ReminderSummary>,
    onOpenAgenda: () -> Unit,
    onOpenHistory: () -> Unit,
    onOpenAra: () -> Unit,
    onOpenProfile: () -> Unit,
    onConfirmReminder: (ReminderSummary) -> Unit,
    onNavigate: (MainDestination) -> Unit
) {
    val context = LocalContext.current
    val isTalkBackActive = remember {
        val manager = context.getSystemService(Context.ACCESSIBILITY_SERVICE) as? AccessibilityManager
        manager?.isTouchExplorationEnabled == true
    }
    val greeting = remember { getGreeting() }

    LaunchedEffect(Unit) {
        if (!isTalkBackActive) {
            // TODO: Trigger Ara TTS
        }
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            MainTopAppBar(
                onProfile = onOpenProfile
            )
        },
        bottomBar = {
            BottomNavBar(
                currentDestination = MainDestination.HOME,
                onNavigate = onNavigate
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .background(MaterialTheme.colorScheme.background)
        ) {
            Column(
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp, vertical = 16.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .semantics(mergeDescendants = true) {
                        }
                ) {
                    Text(
                        text = "$greeting, $userName",
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = getShortSummaryText(pendingReminders),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                Spacer(modifier = Modifier.height(20.dp))

                if (pendingReminders.isEmpty()) {
                    AllSetCard()
                } else {
                    pendingReminders.forEach { item ->
                        ReminderSummaryCard(item = item, onConfirm = { onConfirmReminder(item) })
                        Spacer(modifier = Modifier.height(10.dp))
                    }
                }

                Spacer(modifier = Modifier.height(20.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    ShortcutCard(
                        text = "Agenda",
                        drawableId = R.drawable.calendar_month,
                        onClick = onOpenAgenda,
                        modifier = Modifier.weight(1f)
                    )
                    ShortcutCard(
                        text = "Histórico",
                        drawableId = R.drawable.history,
                        onClick = onOpenHistory,
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .background(MaterialTheme.colorScheme.surface)
                    .clickable(role = Role.Button, onClick = onOpenAra).minimumInteractiveComponentSize(),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .size(96.dp)
                            .background(MaterialTheme.colorScheme.primary, CircleShape)
                    ) {
                        Icon(
                            painter = painterResource(id = R.drawable.radio_button_checked),
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onPrimary,
                            modifier = Modifier.size(44.dp)
                        )
                    }
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(
                        text = "Toque para falar com a Ara",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }
        }
    }
}

@Composable
private fun ReminderSummaryCard(item: ReminderSummary, onConfirm: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.surface, RoundedCornerShape(14.dp))
            .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(14.dp))
            .padding(14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            painter = painterResource(
                id = if (item.type == TipoLembrete.MEDICAMENTO) R.drawable.medication else R.drawable.event
            ),
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(24.dp)
        )
        Spacer(modifier = Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(text = item.name, style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.onSurface)
            Text(text = item.time, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        IconButton(onClick = onConfirm) {
            Icon(
                painter = painterResource(id = R.drawable.check_circle),
                contentDescription = "Confirmar ${item.name}",
                tint = MaterialTheme.colorScheme.tertiary
            )
        }
    }
}

@Composable
private fun AllSetCard() {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.surface, RoundedCornerShape(14.dp))
            .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(14.dp))
            .padding(16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            painter = painterResource(id = R.drawable.check_circle),
            contentDescription = null,
            tint = MaterialTheme.colorScheme.tertiary,
            modifier = Modifier.size(24.dp)
        )
        Spacer(modifier = Modifier.width(10.dp))
        Text(
            text = "Tudo certo por aqui! Nenhuma tarefa pendente no momento.",
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurface
        )
    }
}

@Composable
private fun ShortcutCard(
    text: String,
    drawableId: Int,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .clickable(role = Role.Button, onClick = onClick).minimumInteractiveComponentSize()
            .background(MaterialTheme.colorScheme.surface, RoundedCornerShape(14.dp))
            .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(14.dp))
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Icon(
            painter = painterResource(id = drawableId),
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(26.dp)
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(text = text, style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurface)
    }
}

private fun getGreeting(): String {
    val hour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY)
    return when (hour) {
        in 5..11 -> "Bom dia"
        in 12..17 -> "Boa tarde"
        else -> "Boa noite"
    }
}

private fun getShortSummaryText(reminders: List<ReminderSummary>): String {
    if (reminders.isEmpty()) return "Você está em dia com tudo por hoje."
    val plural = if (reminders.size == 1) "tarefa pendente" else "tarefas pendentes"
    return "Você tem ${reminders.size} $plural hoje."
}

private fun getScreenReaderText(greeting: String, name: String, reminders: List<ReminderSummary>): String {
    val base = "$greeting, $name. ${getShortSummaryText(reminders)}"
    if (reminders.isEmpty()) return base
    val details = reminders.joinToString(separator = ", ") { "${it.name} às ${it.time}" }
    return "$base $details."
}

@Composable
@Preview
private fun HomeScreenPreview() {
    HomeScreen(
        userName = "André",
        pendingReminders = listOf(
            ReminderSummary("1", "Losartana 50mg", "14:00", TipoLembrete.MEDICAMENTO),
            ReminderSummary("2", "Consulta cardiologista", "16:30", TipoLembrete.COMPROMISSO)
        ),
        onOpenAgenda = {},
        onOpenHistory = {},
        onOpenAra = {},
        onOpenProfile = {},
        onConfirmReminder = {},
        onNavigate = {}
    )
}
