package com.example.ampara.ui.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.toggleable
import androidx.compose.material3.Checkbox
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.example.ampara.data.remote.AVISO_IDENTIDADE_TEMPORARIA

@Composable
fun OpcoesIdentidadeOnline(
    online: Boolean,
    autorizado: Boolean,
    habilitado: Boolean,
    onOnline: (Boolean) -> Unit,
    onAutorizacao: (Boolean) -> Unit
) {
    Column(Modifier.fillMaxWidth().padding(vertical = 16.dp)) {
        Text("Como deseja começar?", style = MaterialTheme.typography.titleMedium,
            modifier = Modifier.semantics { heading() })
        listOf(false to "Continuar somente neste aparelho", true to "Criar identidade online temporária").forEach { (valor, titulo) ->
            Row(Modifier.fillMaxWidth().selectable(online == valor, enabled = habilitado,
                role = Role.RadioButton, onClick = { onOnline(valor) }).padding(vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically) {
                RadioButton(selected = online == valor, onClick = null, enabled = habilitado)
                Text(titulo, style = MaterialTheme.typography.bodyLarge, modifier = Modifier.weight(1f))
            }
        }
        Text("A conta é salva primeiro neste aparelho. A conexão online é opcional e tem confirmação separada.")
        if (online) {
            Text(AVISO_IDENTIDADE_TEMPORARIA, style = MaterialTheme.typography.bodyMedium)
            Row(Modifier.fillMaxWidth().toggleable(autorizado, enabled = habilitado, role = Role.Checkbox,
                onValueChange = onAutorizacao).padding(vertical = 12.dp), verticalAlignment = Alignment.CenterVertically) {
                Checkbox(checked = autorizado, onCheckedChange = null, enabled = habilitado)
                Text("Entendi as limitações e autorizo a criação online e o envio dos identificadores descritos.", Modifier.weight(1f))
            }
        }
    }
}
