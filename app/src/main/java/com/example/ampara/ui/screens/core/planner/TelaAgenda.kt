package com.example.ampara.ui.screens.core.planner

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.material3.minimumInteractiveComponentSize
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
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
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
import com.example.ampara.ui.components.MainTopAppBar
import androidx.compose.material3.TextButton
data class AgendaItem(
    val id: String,
    val name: String,
    val time: String,
    val type: TipoLembrete,
    val status: StatusLembrete,
    val dosagem: String? = null,
    val lembreteId: String = id,
    val prevista: String? = null
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PlannerScreen(
    items: List<AgendaItem>,
    dateText: String? = null,
    permissoes: @Composable () -> Unit = {},
    onAnterior: () -> Unit = {}, onProximo: () -> Unit = {}, onHistorico: () -> Unit = {},
    mensagem: String? = null, ocupado: Boolean = false,
    orientacao: String? = null, onAmpliar: ((AgendaItem) -> Unit)? = null,
    onBack: () -> Unit,
    onPerfil: () -> Unit,
    onCriarLembrete: () -> Unit,
    onAbrirLembrete: (AgendaItem) -> Unit,
    onConfirmarLembrete: (AgendaItem) -> Unit,
    onExcluirLembrete: (AgendaItem) -> Unit = {},
    onNavigate: (MainDestination) -> Unit
) {
    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            MainTopAppBar(
                title = "Agenda",
                onBack = onBack,
                onProfile = onPerfil
            )
        },
        bottomBar = {
            Column {
                Row(Modifier.fillMaxWidth().padding(horizontal = 20.dp), horizontalArrangement = Arrangement.End) {
                    FloatingActionButton(onClick = onCriarLembrete, modifier = Modifier.padding(vertical = 8.dp),
                        containerColor = MaterialTheme.colorScheme.primary, contentColor = MaterialTheme.colorScheme.onPrimary) {
                        Icon(painterResource(R.drawable.add), "Criar lembrete")
                    }
                }
                BottomNavBar(currentDestination = MainDestination.PLANNER, onNavigate = onNavigate)
            }
        }

    ) { paddingValues ->
        Column(Modifier.padding(paddingValues)) {
        permissoes()
        if (dateText != null) {
            androidx.compose.material3.Surface(modifier=Modifier.padding(horizontal=20.dp,vertical=12.dp),
                shape=MaterialTheme.shapes.large,color=MaterialTheme.colorScheme.surface,
                border=androidx.compose.foundation.BorderStroke(1.dp,MaterialTheme.colorScheme.outlineVariant)) {
            Row(Modifier.fillMaxWidth().padding(horizontal = 8.dp),verticalAlignment = Alignment.CenterVertically) {
                TextButton(onClick = onAnterior, modifier = Modifier.weight(1f)) { Text("Dia anterior", textAlign = TextAlign.Center) }
                Text(dateText, modifier = Modifier.weight(1f), textAlign = TextAlign.Center,
                    style=MaterialTheme.typography.titleSmall,color=MaterialTheme.colorScheme.primary)
                TextButton(onClick = onProximo, modifier = Modifier.weight(1f)) { Text("Próximo dia", textAlign = TextAlign.Center) }
            }
            }
            TextButton(onClick = onHistorico) { Text("Histórico de lembretes") }
        }
        orientacao?.let { Text(it, Modifier.padding(12.dp)) }
        if (mensagem != null) Text(mensagem, modifier = Modifier.padding(12.dp).semantics { liveRegion = LiveRegionMode.Polite })
        if (ocupado) Text("Gravando no aparelho...", modifier = Modifier.padding(12.dp))
        if (items.isEmpty()) {
            EstadoVazioAgenda()
        } else {
            val pendentes = items.filter { it.status == StatusLembrete.PENDENTE || it.status == StatusLembrete.ATRASADO }
            val concluidos = items.filter { it.status == StatusLembrete.CONCLUIDO || it.status == StatusLembrete.PERDIDO }

            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 20.dp),
                contentPadding = PaddingValues(top = 16.dp, bottom = 16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                if (pendentes.isNotEmpty()) {
                    item {
                        Text(
                            text = "Pendentes",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.padding(top = 6.dp, bottom = 2.dp)
                        )
                    }
                    items(pendentes) { item ->
                        Column {
                        CardItemAgenda(
                            item = item,
                            onClick = { onAbrirLembrete(item) },
                            onConfirmar = { if (!ocupado) onConfirmarLembrete(item) },
                            onExcluir = { if (!ocupado) onExcluirLembrete(item) }
                        )
                        onAmpliar?.let { ampliar -> TextButton(onClick = { ampliar(item) }) { Text("Ampliar leitura de ${item.name}") } }
                        }
                    }
                }

                if (concluidos.isNotEmpty()) {
                    item {
                        Text(
                            text = "Registros do dia",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.tertiary,
                            modifier = Modifier.padding(top = 14.dp, bottom = 2.dp)
                        )
                    }
                    items(concluidos) { item ->
                        Column {
                        CardItemAgenda(
                            item = item,
                            onClick = { onAbrirLembrete(item) },
                            onConfirmar = { if (!ocupado) onConfirmarLembrete(item) },
                            onExcluir = { if (!ocupado) onExcluirLembrete(item) }
                        )
                        onAmpliar?.let { ampliar -> TextButton(onClick = { ampliar(item) }) { Text("Ampliar leitura de ${item.name}") } }
                        }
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
    onConfirmar: () -> Unit,
    onExcluir: () -> Unit
) {
    val ehConcluido = item.status == StatusLembrete.CONCLUIDO

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(role = Role.Button, onClickLabel = "Editar lembrete", onClick = onClick).minimumInteractiveComponentSize()
            .background(
                if (ehConcluido) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surface,
                RoundedCornerShape(14.dp)
            )
            .border(
                width = if (ehConcluido) 1.5.dp else 1.dp,
                color = if (ehConcluido) MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.outlineVariant,
                shape = RoundedCornerShape(14.dp)
            )
            .padding(14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            painter = painterResource(
                id = if (item.type == TipoLembrete.MEDICAMENTO) R.drawable.medication else R.drawable.event
            ),
            contentDescription = null,
            tint = if (ehConcluido) MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(24.dp)
        )
        Spacer(modifier = Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = item.name,
                style = MaterialTheme.typography.bodyLarge,
                fontWeight = if (ehConcluido) FontWeight.Bold else FontWeight.Normal,
                color = if (ehConcluido) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurface
            )
            if (item.status == StatusLembrete.ATRASADO) Text("Atrasado", color = MaterialTheme.colorScheme.secondary)
            val subtext = if (!item.dosagem.isNullOrBlank()) "${item.time} - ${item.dosagem}" else item.time
            Text(text = subtext, style = MaterialTheme.typography.bodyMedium, color = if (ehConcluido) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurfaceVariant)
        }

        when (item.status) {
            StatusLembrete.PENDENTE, StatusLembrete.ATRASADO -> {
                IconButton(onClick = onConfirmar, enabled = item.prevista != null) {
                    Icon(
                        painter = painterResource(id = R.drawable.check_circle),
                        contentDescription = "Confirmar ${item.name}",
                        tint = MaterialTheme.colorScheme.outline
                    )
                }
            }
            StatusLembrete.CONCLUIDO -> BadgeStatus(texto = "Concluído", cor = MaterialTheme.colorScheme.tertiary, iconeId = R.drawable.check_circle)
            StatusLembrete.PERDIDO -> BadgeStatus(texto = "Perdido", cor = MaterialTheme.colorScheme.error, iconeId = R.drawable.cancel)
        }

        IconButton(onClick = onExcluir) {
            Icon(
                painter = painterResource(id = R.drawable.delete_forever),
                contentDescription = "Excluir ${item.name}",
                tint = MaterialTheme.colorScheme.error,
                modifier = Modifier.size(20.dp)
            )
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
            tint = MaterialTheme.colorScheme.outline,
            modifier = Modifier.size(56.dp)
        )
        Spacer(modifier = Modifier.height(16.dp))
        Text(
            text = "Nenhum lembrete neste dia",
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurface,
            textAlign = TextAlign.Center
        )
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = "Toque no botão + para criar o primeiro lembrete.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center
        )
    }
}

@Composable
@Preview
private fun PlannerScreenPreview() {
    PlannerScreen(
        items = listOf(
            AgendaItem("1", "Losartana 50mg", "08:00", TipoLembrete.MEDICAMENTO, StatusLembrete.CONCLUIDO, "50mg"),
            AgendaItem("2", "Metformina", "12:30", TipoLembrete.MEDICAMENTO, StatusLembrete.ATRASADO, "850mg"),
            AgendaItem("3", "Consulta cardiologista", "16:30", TipoLembrete.COMPROMISSO, StatusLembrete.PENDENTE),
            AgendaItem("4", "Sinvastatina", "22:00", TipoLembrete.MEDICAMENTO, StatusLembrete.PENDENTE, "20mg")
        ),
        onBack = {},
        onPerfil = {},
        onCriarLembrete = {},
        onAbrirLembrete = {},
        onConfirmarLembrete = {},
        onExcluirLembrete = {},
        onNavigate = {}
    )
}
