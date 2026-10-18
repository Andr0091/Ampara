package com.example.ampara.ui.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ampara.model.Ocorrencia
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter

/** Leitura pontual, solicitada pelo usuário; não modifica a fonte nem confirma a ocorrência. */
@Composable
fun DialogoLeituraOcorrencia(o: Ocorrencia, agora: LocalDateTime, fechar: () -> Unit) {
    val tamanho = maxOf(26f, MaterialTheme.typography.bodyLarge.fontSize.value * 1.25f)
    AlertDialog(onDismissRequest = fechar,
        title = { Text("Leitura ampliada", Modifier.semantics { heading() }) },
        text = {
            Column(Modifier.heightIn(max = 400.dp).verticalScroll(rememberScrollState())) {
                val dados = listOfNotNull(
                    o.nome ?: "Nome não registrado",
                    "Programado: ${o.prevista?.format(DateTimeFormatter.ofPattern("dd/MM/uuuu HH:mm")) ?: o.previstaOriginal}",
                    "Estado: ${o.estado(agora).lowercase().replaceFirstChar { it.uppercase() }}",
                    o.dosagem?.let { "Dosagem: $it" }, o.observacoes?.let { "Observações: $it" },
                    o.confirmadaEm?.let { "Confirmação registrada: $it" })
                dados.forEach { Text(it, fontSize = tamanho.sp, lineHeight = (tamanho * 1.4f).sp) }
            }
        }, confirmButton = { TextButton(onClick = fechar) { Text("Fechar leitura") } })
}
