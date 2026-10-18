package com.example.ampara.ui.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.selection.selectable
import androidx.compose.material3.RadioButton
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import com.example.ampara.viewmodel.EstadoIdentidadeOnlineUi

@Composable
fun DialogoIdentidadeOnline(
    estado: EstadoIdentidadeOnlineUi,
    exigirAutorizacao: Boolean,
    onTentar: (String) -> Unit,
    onContinuar: () -> Unit
) {
    var online by remember { mutableStateOf(false) }
    var autorizado by remember { mutableStateOf(false) }
    var papel by remember { mutableStateOf("") }
    AlertDialog(
        onDismissRequest = onContinuar,
        title = { Text("Conta local preservada") },
        text = {
            Column(Modifier.heightIn(max = 420.dp).verticalScroll(rememberScrollState())) {
                Text(estado.mensagem, Modifier.semantics { liveRegion = LiveRegionMode.Polite })
                if (estado.carregando) CircularProgressIndicator()
                if (exigirAutorizacao) {
                    Text("Escolha seu papel para a conexão online:")
                    listOf("assistido" to "Usuário assistido", "cuidador" to "Cuidador / apoiador").forEach { (valor, titulo) ->
                        Row(Modifier.selectable(papel == valor, enabled = !estado.carregando,
                            role = Role.RadioButton, onClick = { papel = valor; autorizado = false })) {
                            RadioButton(papel == valor, onClick = null, enabled = !estado.carregando)
                            Text(titulo)
                        }
                    }
                    OpcoesIdentidadeOnline(
                        online, autorizado, !estado.carregando,
                        onOnline = { online = it; autorizado = false },
                        onAutorizacao = { autorizado = it })
                }
            }
        },
        confirmButton = { TextButton(onClick = onContinuar) { Text("Continuar no aplicativo") } },
        dismissButton = {
            if (!estado.confirmado) TextButton(
                enabled = !estado.carregando && (!exigirAutorizacao || (online && autorizado && papel.isNotBlank())),
                onClick = { onTentar(papel) }
            ) { Text(if (exigirAutorizacao) "Autorizar e tentar" else "Tentar novamente") }
        }
    )
}
