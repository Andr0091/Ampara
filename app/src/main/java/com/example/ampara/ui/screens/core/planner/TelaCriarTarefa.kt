package com.example.ampara.ui.screens.lembretes

import androidx.activity.compose.BackHandler
import android.app.DatePickerDialog
import android.app.TimePickerDialog
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuAnchorType
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.ampara.R
import com.example.ampara.model.enums.TipoLembrete
import com.example.ampara.ui.theme.textFieldColors
import java.util.Calendar
import com.example.ampara.model.DadosLembrete
import androidx.compose.runtime.saveable.rememberSaveable
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import androidx.compose.foundation.layout.imePadding

enum class RecurrenceOption(val label: String) {
    ONCE("Apenas uma vez"),
    EVERY_DAY("Todos os dias")
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CreateReminderScreen(
    onBack: () -> Unit,
    inicial: DadosLembrete? = null,
    salvando: Boolean = false,
    erro: String? = null,
    onSaveLembrete: (DadosLembrete) -> Unit = {}
) {
    BackHandler(enabled = salvando) {}
    var name by rememberSaveable { mutableStateOf(inicial?.nome ?: "") }
    var type by rememberSaveable { mutableStateOf(TipoLembrete.valueOf(inicial?.tipo ?: "MEDICAMENTO")) }
    var dosage by rememberSaveable { mutableStateOf(inicial?.dosagem ?: "") }
    var observacoes by rememberSaveable { mutableStateOf(inicial?.observacoes ?: "") }
    var startDate by rememberSaveable { mutableStateOf(inicial?.data ?: LocalDate.now().format(DateTimeFormatter.ofPattern("dd/MM/uuuu"))) }
    var time by rememberSaveable { mutableStateOf(inicial?.horario ?: "") }
    var recurrence by rememberSaveable { mutableStateOf(if (inicial?.diario == true) RecurrenceOption.EVERY_DAY else RecurrenceOption.ONCE) }
    var isDropdownExpanded by remember { mutableStateOf(false) }
    var timeErrorMessage by remember { mutableStateOf<String?>(null) }

    val context = LocalContext.current
    val calendar = remember { Calendar.getInstance() }

    val datePickerDialog = remember {
        DatePickerDialog(
            context,
            { _, year, month, dayOfMonth ->
                val dayStr = dayOfMonth.toString().padStart(2, '0')
                val monthStr = (month + 1).toString().padStart(2, '0')
                startDate = "$dayStr/$monthStr/$year"
            },
            calendar.get(Calendar.YEAR),
            calendar.get(Calendar.MONTH),
            calendar.get(Calendar.DAY_OF_MONTH)
        )
    }

    val timePickerDialog = remember {
        TimePickerDialog(
            context,
            { _, hourOfDay, minute ->
                val hourStr = hourOfDay.toString().padStart(2, '0')
                val minuteStr = minute.toString().padStart(2, '0')
                time = "$hourStr:$minuteStr"
                timeErrorMessage = null
            },
            calendar.get(Calendar.HOUR_OF_DAY),
            calendar.get(Calendar.MINUTE),
            true
        )
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            Column {
                CenterAlignedTopAppBar(
                    title = {
                        Text(
                            text = if (inicial == null) "Criar Lembrete" else "Editar Lembrete",
                            style = MaterialTheme.typography.titleMedium,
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
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .imePadding()
                .verticalScroll(rememberScrollState())
                .padding(20.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(MaterialTheme.colorScheme.surface, RoundedCornerShape(16.dp))
                    .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(16.dp))
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(18.dp)
            ) {

                LabeledField("Nome do lembrete") {
                    OutlinedTextField(
                            enabled = !salvando,
                        value = name,
                        onValueChange = { name = it },
                        placeholder = { Text("Ex: Tomar Remédio da Pressão") },
                        singleLine = true,
                        colors = textFieldColors(),
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                LabeledField("Tipo de lembrete") {
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        TypeToggleButton(
                            text = "Medicamento",
                            iconId = R.drawable.medication,
                            isSelected = type == TipoLembrete.MEDICAMENTO,
                            onClick = { if (!salvando) type = TipoLembrete.MEDICAMENTO },
                            modifier = Modifier.weight(1f)
                        )
                        TypeToggleButton(
                            text = "Compromisso",
                            iconId = R.drawable.event,
                            isSelected = type == TipoLembrete.COMPROMISSO,
                            onClick = { if (!salvando) type = TipoLembrete.COMPROMISSO },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }

                AnimatedVisibility(visible = type == TipoLembrete.MEDICAMENTO) {
                    LabeledField("Dosagem (Opcional)") {
                        OutlinedTextField(
                            enabled = !salvando,
                            value = dosage,
                            onValueChange = { dosage = it },
                            placeholder = { Text("Ex: 1 comprimido") },
                            singleLine = true,
                            colors = textFieldColors(),
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }

                Column {
                    LabeledField("Data de início") {
                        OutlinedTextField(
                            enabled = !salvando,
                            value = startDate,
                            onValueChange = { input ->
                                startDate = formatarDataInput(input)
                            },
                            placeholder = { Text("dd / mm / aaaa") },
                            trailingIcon = {
                                IconButton(enabled = !salvando, onClick = { datePickerDialog.show() }) {
                                    Icon(
                                        painter = painterResource(id = R.drawable.calendar_month),
                                        contentDescription = "Selecionar data no calendário",
                                        tint = MaterialTheme.colorScheme.primary
                                    )
                                }
                            },
                            singleLine = true,
                            colors = textFieldColors(),
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }

                LabeledField("Horário") {
                    Column {
                        OutlinedTextField(
                            enabled = !salvando,
                            value = time,
                            onValueChange = { input ->
                                time = normalizarHorarioInput(input)
                                timeErrorMessage = if (time.isNotBlank() && !validarHorario(time)) {
                                    "Horário inválido (use HH:mm de 00:00 a 23:59)"
                                } else null
                            },
                            placeholder = { Text("HH:mm") },
                            trailingIcon = {
                                IconButton(enabled = !salvando, onClick = { timePickerDialog.show() }) {
                                    Icon(
                                        painter = painterResource(id = R.drawable.schedule),
                                        contentDescription = "Selecionar horário",
                                        tint = MaterialTheme.colorScheme.primary
                                    )
                                }
                            },
                            singleLine = true,
                            colors = textFieldColors(),
                            modifier = Modifier.fillMaxWidth()
                        )
                        if (timeErrorMessage != null) {
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = timeErrorMessage!!,
                                color = MaterialTheme.colorScheme.error,
                                style = MaterialTheme.typography.bodySmall
                            )
                        }
                    }
                }

                LabeledField("Recorrência") {
                    ExposedDropdownMenuBox(
                        expanded = isDropdownExpanded,
                        onExpandedChange = { if (!salvando) isDropdownExpanded = it }
                    ) {
                        OutlinedTextField(
                            enabled = !salvando,
                            value = recurrence.label,
                            onValueChange = {},
                            readOnly = true,
                            trailingIcon = {
                                Icon(
                                    painter = painterResource(id = R.drawable.info),
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            },
                            colors = textFieldColors(),
                            modifier = Modifier
                                .fillMaxWidth()
                                .menuAnchor(ExposedDropdownMenuAnchorType.PrimaryNotEditable)
                        )
                        ExposedDropdownMenu(
                            expanded = isDropdownExpanded,
                            onDismissRequest = { isDropdownExpanded = false }
                        ) {
                            RecurrenceOption.entries.forEach { option ->
                                DropdownMenuItem(
                                    text = { Text(option.label) },
                                    onClick = {
                                        recurrence = option
                                        isDropdownExpanded = false
                                    }
                                )
                            }
                        }
                    }
                }
            }

            if (inicial != null) Text("A edição altera a programação futura. Ocorrências vencidas ou já registradas conservam seus dados.")
            LabeledField("Observações / descrição (opcional)") {
                OutlinedTextField(value = observacoes, onValueChange = { observacoes = it },
                    enabled = !salvando, modifier = Modifier.fillMaxWidth(), colors = textFieldColors())
            }
            if (timeErrorMessage != null) Text(timeErrorMessage!!, color = MaterialTheme.colorScheme.error)
            if (erro != null) Text(erro, color = MaterialTheme.colorScheme.error)
            Spacer(modifier = Modifier.height(24.dp))

            Button(
                onClick = {
                    if (salvando) return@Button
                    val horarioFinal = normalizarHorarioInput(time)
                    if (validarHorario(horarioFinal)) {
                        val dados = DadosLembrete(name, type.name, dosage.ifBlank { null }, observacoes.ifBlank { null },
                            startDate, horarioFinal, recurrence == RecurrenceOption.EVERY_DAY)
                        try { dados.programacao(); onSaveLembrete(dados) }
                        catch (e: IllegalArgumentException) { timeErrorMessage = e.message }
                    } else {
                        timeErrorMessage = "Horário inválido (use HH:mm de 00:00 a 23:59)"
                    }
                },
                enabled = !salvando && name.isNotBlank() && time.isNotBlank(),
                shape = RoundedCornerShape(percent = 50),
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary,
                    disabledContainerColor = MaterialTheme.colorScheme.outline,
                    disabledContentColor = MaterialTheme.colorScheme.surface
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 56.dp)
            ) {
                Icon(
                    painter = painterResource(id = R.drawable.save),
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onPrimary,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(text = if (salvando) "Salvando..." else "Salvar lembrete", style = MaterialTheme.typography.labelLarge)
            }
        }
    }
}

private fun normalizarHorarioInput(raw: String): String {
    val digits = raw.filter { it.isDigit() }
    return when {
        raw.contains(":") -> raw
        digits.length == 4 -> "${digits.substring(0, 2)}:${digits.substring(2, 4)}"
        digits.length == 3 -> "0${digits.substring(0, 1)}:${digits.substring(1, 3)}"
        else -> raw
    }
}

private fun validarHorario(horario: String): Boolean {
    if (!horario.contains(":")) return false
    val partes = horario.split(":")
    if (partes.size != 2) return false
    val hora = partes[0].toIntOrNull() ?: return false
    val minuto = partes[1].toIntOrNull() ?: return false
    return hora in 0..23 && minuto in 0..59
}

private fun formatarDataInput(raw: String): String {
    val digits = raw.filter { it.isDigit() }
    return if (digits.length == 8) {
        "${digits.substring(0, 2)}/${digits.substring(2, 4)}/${digits.substring(4, 8)}"
    } else {
        raw
    }
}

@Composable
private fun LabeledField(label: String, field: @Composable () -> Unit) {
    Column {
        Text(text = label, style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurface)
        Spacer(modifier = Modifier.height(6.dp))
        field()
    }
}

@Composable
private fun TypeToggleButton(
    text: String,
    iconId: Int,
    isSelected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center,
        modifier = modifier
            .clickable(onClick = onClick)
            .background(if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surface, RoundedCornerShape(12.dp))
            .border(1.dp, if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline, RoundedCornerShape(12.dp))
            .padding(vertical = 14.dp)
    ) {
        Icon(
            painter = painterResource(id = iconId),
            contentDescription = null,
            tint = if (isSelected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.size(18.dp)
        )
        Spacer(modifier = Modifier.width(6.dp))
        Text(
            text = text,
            style = MaterialTheme.typography.labelLarge,
            color = if (isSelected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface
        )
    }
}

@Composable
@Preview
private fun CreateReminderPreview() {
    CreateReminderScreen(onBack = {}, onSaveLembrete = {})
}
