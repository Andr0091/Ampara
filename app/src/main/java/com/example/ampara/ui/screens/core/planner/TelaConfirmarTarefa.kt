package com.example.ampara.ui.screens.lembretes

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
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
import com.example.ampara.model.Lembrete
import com.example.ampara.model.enums.CriadoVia
import com.example.ampara.model.enums.TipoLembrete
import com.example.ampara.ui.theme.borderLight
import com.example.ampara.ui.theme.onPrimaryLight
import com.example.ampara.ui.theme.primaryContainerLight
import com.example.ampara.ui.theme.primaryLight
import com.example.ampara.ui.theme.successLight
import com.example.ampara.ui.theme.surfaceLight
import com.example.ampara.ui.theme.textPrimaryLight

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ConfirmReminderScreen(
    reminder: Lembrete,
    onDismiss: () -> Unit,
    onConfirm: () -> Unit,
    onRemindLater: () -> Unit
) {
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = surfaceLight
    ) {
        ConfirmReminderContent(
            reminder = reminder,
            onConfirm = {
                onConfirm()
                onDismiss()
            },
            onRemindLater = {
                onRemindLater()
                onDismiss()
            }
        )
    }
}

@Composable
private fun ConfirmReminderContent(
    reminder: Lembrete,
    onConfirm: () -> Unit,
    onRemindLater: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 24.dp, vertical = 8.dp)
            .padding(bottom = 24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .size(72.dp)
                .background(primaryLight, CircleShape)
        ) {
            Icon(
                painter = painterResource(
                    id = if (reminder.tipo == TipoLembrete.MEDICAMENTO) R.drawable.medication else R.drawable.event
                ),
                contentDescription = null,
                tint = onPrimaryLight,
                modifier = Modifier.size(32.dp)
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        Text(
            text = if (reminder.tipo == TipoLembrete.MEDICAMENTO) "Hora do Remédio" else "Hora do Compromisso",
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold,
            color = textPrimaryLight,
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(16.dp))

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(primaryContainerLight, RoundedCornerShape(10.dp))
                .padding(vertical = 10.dp),
            contentAlignment = Alignment.Center
        ) {
            val infoText = buildString {
                append(reminder.nome)
                if (!reminder.dosagem.isNullOrBlank()) append(" (${reminder.dosagem})")
                if (!reminder.horario.isNullOrBlank()) append(" - ${reminder.horario}")
            }
            Text(
                text = infoText,
                style = MaterialTheme.typography.bodyLarge,
                fontWeight = FontWeight.Bold,
                color = primaryLight
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(130.dp)
                .background(primaryContainerLight, RoundedCornerShape(14.dp)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                painter = painterResource(id = R.drawable.info),
                contentDescription = null,
                tint = borderLight,
                modifier = Modifier.size(36.dp)
            )
        }

        Spacer(modifier = Modifier.height(20.dp))

        Button(
            onClick = onConfirm,
            shape = RoundedCornerShape(14.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = successLight,
                contentColor = onPrimaryLight
            ),
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp)
        ) {
            Icon(
                painter = painterResource(id = R.drawable.check_circle),
                contentDescription = null,
                tint = onPrimaryLight,
                modifier = Modifier.size(20.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = if (reminder.tipo == TipoLembrete.MEDICAMENTO) "Tomei o remédio" else "Concluído",
                style = MaterialTheme.typography.labelLarge
            )
        }

        Spacer(modifier = Modifier.height(10.dp))

        Button(
            onClick = onRemindLater,
            shape = RoundedCornerShape(14.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = primaryContainerLight,
                contentColor = primaryLight
            ),
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp)
        ) {
            Icon(
                painter = painterResource(id = R.drawable.alarm),
                contentDescription = null,
                tint = primaryLight,
                modifier = Modifier.size(20.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(text = "Lembrar em 10 min", style = MaterialTheme.typography.labelLarge)
        }
    }
}

@Composable
@Preview
private fun ConfirmReminderPreview() {
    ConfirmReminderContent(
        reminder = Lembrete(
            id = "1",
            usuarioId = "usr_1",
            nome = "Paracetamol",
            tipo = TipoLembrete.MEDICAMENTO,
            horario = "10:00",
            dosagem = "500mg",
            observacoes = null,
            recorrente = false,
            diasSemana = null,
            dataHora = null,
            criadoVia = CriadoVia.MANUAL,
            ativo = true,
            criadoEm = "2026-01-01T00:00:00Z",
            atualizadoEm = "2026-01-01T00:00:00Z"
        ),
        onConfirm = {},
        onRemindLater = {}
    )
}
