package com.example.ampara.ui.screens.network

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import com.example.ampara.R
import com.example.ampara.model.AcaoRedeApoio
import com.example.ampara.model.ContencaoRedeApoio
import com.example.ampara.ui.components.BottomNavBar
import com.example.ampara.ui.components.MainDestination

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SupportNetworkScreen(
    isApoiador: Boolean,
    onBack: () -> Unit,
    onProfile: () -> Unit,
    onNavigate: (MainDestination) -> Unit
) {
    // Somente descrições de ações. Não presume ausência de vínculos.
    var acao by remember { mutableStateOf<AcaoRedeApoio?>(null) }
    Scaffold(
        topBar = { com.example.ampara.ui.components.MainTopAppBar(title="Rede de Apoio",
            onBack=onBack,onProfile=onProfile,profileDescription="Perfil / Configurações") },
        bottomBar = { BottomNavBar(MainDestination.ARA, onNavigate, isApoiador) }
    ) { padding ->
        LazyColumn(Modifier.fillMaxSize().padding(padding),
            contentPadding = PaddingValues(20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            item { Surface(shape=MaterialTheme.shapes.large,color=MaterialTheme.colorScheme.primaryContainer,
                contentColor=MaterialTheme.colorScheme.onPrimaryContainer) {
                Column(Modifier.fillMaxWidth().padding(20.dp),verticalArrangement=Arrangement.spacedBy(12.dp)) {
                    Icon(painterResource(R.drawable.group),null,Modifier.size(32.dp))
                    Text("Conexões com cuidado",style=MaterialTheme.typography.titleMedium)
                    Text(ContencaoRedeApoio.mensagem, style = MaterialTheme.typography.bodyMedium)
                }
            } }
            item { Text("Ser cuidador não concede acesso aos dados de outra pessoa. A consulta está bloqueada; isso não significa que não existam vínculos.") }
            items(AcaoRedeApoio.entries) { item ->
                OutlinedButton(onClick = { acao = item }, modifier = Modifier.fillMaxWidth().heightIn(min = 56.dp)) {
                    Text(item.titulo)
                }
            }
        }
    }
    acao?.let { item ->
        AlertDialog(onDismissRequest = { acao = null },
            title = { Text(item.titulo + " — indisponível") },
            text = { Text(item.explicacao + "\n\n" + ContencaoRedeApoio.mensagem) },
            confirmButton = { TextButton(onClick = { acao = null }) { Text("Entendi") } })
    }
}
