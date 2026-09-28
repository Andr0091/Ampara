package com.example.ampara.ui.screens.lembretes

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
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.ampara.R
import com.example.ampara.model.enums.TipoLembrete
import com.example.ampara.ui.theme.backgroundLight
import com.example.ampara.ui.theme.borderLight
import com.example.ampara.ui.theme.textFieldColors
import com.example.ampara.ui.theme.onPrimaryLight
import com.example.ampara.ui.theme.primaryLight
import com.example.ampara.ui.theme.surfaceLight
import com.example.ampara.ui.theme.textPrimaryLight
import com.example.ampara.ui.theme.textSecondaryLight

enum class RecurrenceOption(val label: String) {
    ONCE("Apenas uma vez"),
    EVERY_DAY("Todos os dias")
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CreateReminderScreen(
    onBack: () -> Unit,
    onSaveLembrete: (nome: String, tipo: TipoLembrete, dosagem: String?, horario: String) -> Unit = { _, _, _, _ -> }
) {
    var name by remember { mutableStateOf("") }
    var type by remember { mutableStateOf(TipoLembrete.MEDICAMENTO) }
    var dosage by remember { mutableStateOf("") }
    var startDate by remember { mutableStateOf("") }
    var time by remember { mutableStateOf("") }
    var recurrence by remember { mutableStateOf(RecurrenceOption.ONCE) }
    var isDropdownExpanded by remember { mutableStateOf(false) }

    Scaffold(
        containerColor = backgroundLight,
        topBar = {
            Column {
                CenterAlignedTopAppBar(
                    title = {
                        Text(
                            text = "Criar Lembrete",
                            style = MaterialTheme.typography.titleMedium,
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
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .verticalScroll(rememberScrollState())
                .padding(20.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(surfaceLight, RoundedCornerShape(16.dp))
                    .border(1.dp, borderLight, RoundedCornerShape(16.dp))
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(18.dp)
            ) {

                LabeledField("Nome do lembrete") {
                    OutlinedTextField(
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
                            onClick = { type = TipoLembrete.MEDICAMENTO },
                            modifier = Modifier.weight(1f)
                        )
                        TypeToggleButton(
                            text = "Compromisso",
                            iconId = R.drawable.event,
                            isSelected = type == TipoLembrete.COMPROMISSO,
                            onClick = { type = TipoLembrete.COMPROMISSO },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }

                AnimatedVisibility(visible = type == TipoLembrete.MEDICAMENTO) {
                    LabeledField("Dosagem (Opcional)") {
                        OutlinedTextField(
                            value = dosage,
                            onValueChange = { dosage = it },
                            placeholder = { Text("Ex: 1 comprimido") },
                            singleLine = true,
                            colors = textFieldColors(),
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }

                AnimatedVisibility(visible = recurrence == RecurrenceOption.ONCE) {
                    LabeledField("Data de início") {
                        OutlinedTextField(
                            value = startDate,
                            onValueChange = { startDate = it },
                            placeholder = { Text("dd / mm / aaaa") },
                            trailingIcon = {
                                Icon(
                                    painter = painterResource(id = R.drawable.calendar_month),
                                    contentDescription = null,
                                    tint = textSecondaryLight
                                )
                            },
                            singleLine = true,
                            colors = textFieldColors(),
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }

                LabeledField("Horário") {
                    OutlinedTextField(
                        value = time,
                        onValueChange = { time = it },
                        placeholder = { Text("--:--") },
                        trailingIcon = {
                            Icon(
                                painter = painterResource(id = R.drawable.schedule),
                                contentDescription = null,
                                tint = textSecondaryLight
                            )
                        },
                        singleLine = true,
                        colors = textFieldColors(),
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                LabeledField("Recorrência") {
                    ExposedDropdownMenuBox(
                        expanded = isDropdownExpanded,
                        onExpandedChange = { isDropdownExpanded = it }
                    ) {
                        OutlinedTextField(
                            value = recurrence.label,
                            onValueChange = {},
                            readOnly = true,
                            trailingIcon = {
                                Icon(
                                    painter = painterResource(id = R.drawable.info),
                                    contentDescription = null,
                                    tint = textSecondaryLight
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

            Spacer(modifier = Modifier.height(24.dp))

            Button(
                onClick = { onSaveLembrete(name, type, dosage.ifBlank { null }, time) },
                enabled = name.isNotBlank() && time.isNotBlank(),
                shape = RoundedCornerShape(percent = 50),
                colors = ButtonDefaults.buttonColors(
                    containerColor = primaryLight,
                    contentColor = onPrimaryLight,
                    disabledContainerColor = borderLight,
                    disabledContentColor = surfaceLight
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp)
            ) {
                Icon(
                    painter = painterResource(id = R.drawable.save),
                    contentDescription = null,
                    tint = onPrimaryLight,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(text = "Salvar lembrete", style = MaterialTheme.typography.labelLarge)
            }
        }
    }
}

@Composable
private fun LabeledField(label: String, field: @Composable () -> Unit) {
    Column {
        Text(text = label, style = MaterialTheme.typography.labelLarge, color = textPrimaryLight)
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
            .background(if (isSelected) primaryLight else surfaceLight, RoundedCornerShape(12.dp))
            .border(1.dp, if (isSelected) primaryLight else borderLight, RoundedCornerShape(12.dp))
            .padding(vertical = 14.dp)
    ) {
        Icon(
            painter = painterResource(id = iconId),
            contentDescription = null,
            tint = if (isSelected) onPrimaryLight else textSecondaryLight,
            modifier = Modifier.size(18.dp)
        )
        Spacer(modifier = Modifier.width(6.dp))
        Text(
            text = text,
            style = MaterialTheme.typography.labelLarge,
            color = if (isSelected) onPrimaryLight else textPrimaryLight
        )
    }
}

@Composable
@Preview
private fun CreateReminderPreview() {
    CreateReminderScreen(onBack = {}, onSaveLembrete = { _, _, _, _ -> })
}
