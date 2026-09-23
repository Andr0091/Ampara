package com.example.ampara.ui.screens.network

import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.ampara.R
import com.example.ampara.ui.theme.backgroundLight
import com.example.ampara.ui.theme.borderLight
import com.example.ampara.ui.theme.onPrimaryLight
import com.example.ampara.ui.theme.primaryLight
import com.example.ampara.ui.theme.primaryContainerLight
import com.example.ampara.ui.theme.surfaceLight
import com.example.ampara.ui.theme.textPrimaryLight
import com.example.ampara.ui.theme.textSecondaryLight

private const val TAMANHO_CODIGO = 6

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CodigoPareamentoScreen(
    onBack: () -> Unit,
    onConfirmar: (String) -> Unit
) {
    var codigo by remember { mutableStateOf("") }

    Scaffold(
        containerColor = backgroundLight,
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "Código de pareamento",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = onPrimaryLight
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(
                            painter = painterResource(id = R.drawable.arrow_back),
                            contentDescription = "Voltar",
                            tint = onPrimaryLight
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = primaryLight)
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(horizontal = 24.dp, vertical = 32.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(88.dp)
                    .background(primaryContainerLight, CircleShape)
            ) {
                Icon(
                    painter = painterResource(id = R.drawable.qr_code),
                    contentDescription = null,
                    tint = primaryLight,
                    modifier = Modifier.size(40.dp)
                )
            }

            Spacer(modifier = Modifier.height(20.dp))

            Text(
                text = "Digite o código de 6 dígitos gerado no aparelho do cuidador principal para vincular as contas.",
                style = MaterialTheme.typography.bodyLarge,
                color = textSecondaryLight,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(28.dp))

            Text(
                text = "Código de 6 dígitos",
                style = MaterialTheme.typography.labelLarge,
                color = textPrimaryLight,
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(8.dp))

            CampoCodigoPareamento(
                codigo = codigo,
                onCodigoChange = { codigo = it }
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = "${codigo.length}/$TAMANHO_CODIGO dígitos",
                style = MaterialTheme.typography.bodyMedium,
                color = textSecondaryLight,
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(24.dp))

            Button(
                onClick = {
                    // TODO: validar o código via RPC do Supabase contra "tokens_pareamento"
                    // (security definer, conforme comentário da tabela) e criar o vínculo em "rede_apoio"
                    onConfirmar(codigo)
                },
                enabled = codigo.length == TAMANHO_CODIGO,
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
                    painter = painterResource(id = R.drawable.link),
                    contentDescription = null,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(text = "Confirmar pareamento", style = MaterialTheme.typography.labelLarge)
            }
        }
    }
}

@Composable
private fun CampoCodigoPareamento(
    codigo: String,
    onCodigoChange: (String) -> Unit
) {
    BasicTextField(
        value = codigo,
        onValueChange = { novo ->
            if (novo.length <= TAMANHO_CODIGO && novo.all { it.isDigit() }) {
                onCodigoChange(novo)
            }
        },
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
        decorationBox = { campoInterno ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp)
                    .background(surfaceLight, RoundedCornerShape(12.dp))
                    .border(1.5.dp, borderLight, RoundedCornerShape(12.dp)),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically
            ) {
                repeat(TAMANHO_CODIGO) { indice ->
                    val digito = codigo.getOrNull(indice)?.toString()
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier.weight(1f)
                    ) {
                        Text(
                            text = digito ?: "0",
                            style = MaterialTheme.typography.titleMedium,
                            color = if (digito != null) textPrimaryLight else borderLight
                        )
                    }
                    if (indice < TAMANHO_CODIGO - 1) {
                        Box(
                            modifier = Modifier
                                .width(1.dp)
                                .height(28.dp)
                                .background(borderLight)
                        )
                    }
                }
            }
            // campo real invisível, só pra capturar teclado/foco/cursor
            Box(modifier = Modifier.size(0.dp)) { campoInterno() }
        }
    )
}

@Composable
@Preview
private fun CodigoPareamentoPreview() {
    CodigoPareamentoScreen(onBack = {}, onConfirmar = {})
}

