package com.example.ampara.ui.screens.perfil

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.ampara.R
import com.example.ampara.ui.theme.backgroundLight
import com.example.ampara.ui.theme.borderLight
import com.example.ampara.ui.theme.dangerContainerLight
import com.example.ampara.ui.theme.dangerLight
import com.example.ampara.ui.theme.onPrimaryLight
import com.example.ampara.ui.theme.primaryLight
import com.example.ampara.ui.theme.surfaceLight
import com.example.ampara.ui.theme.textPrimaryLight
import com.example.ampara.ui.theme.textSecondaryLight

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ExcluirContaScreen(
    onBack: () -> Unit,
    onPerfil: () -> Unit,
    onConfirmarExclusao: () -> Unit,
    onCancelar: () -> Unit
) {
    Scaffold(
        containerColor = backgroundLight,
        topBar = {
            Column {
                CenterAlignedTopAppBar(
                    title = {
                        Text(
                            text = "Ampara",
                            style = MaterialTheme.typography.titleLarge,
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
                    actions = {
                        IconButton(onClick = onPerfil) {
                            Icon(
                                painter = painterResource(id = R.drawable.account_circle),
                                contentDescription = "Perfil",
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
                .padding(20.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(surfaceLight, RoundedCornerShape(20.dp))
                    .border(1.dp, borderLight, RoundedCornerShape(20.dp))
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .size(88.dp)
                        .background(dangerContainerLight, CircleShape)
                ) {
                    Icon(
                        painter = painterResource(id = R.drawable.warning),
                        contentDescription = null,
                        tint = dangerLight,
                        modifier = Modifier.size(40.dp)
                    )
                }

                Spacer(modifier = Modifier.height(20.dp))

                Text(
                    text = "Excluir conta?",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = textPrimaryLight,
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(12.dp))

                Text(
                    text = buildAnnotatedString {
                        append("Você está prestes a excluir sua conta permanentemente. ")
                        withStyle(SpanStyle(fontWeight = FontWeight.Bold, color = textPrimaryLight)) {
                            append("Todos os seus dados, histórico e configurações serão perdidos")
                        }
                        append(" e esta ação não poderá ser desfeita. Tem certeza de que deseja continuar?")
                    },
                    style = MaterialTheme.typography.bodyLarge,
                    color = textSecondaryLight,
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(24.dp))

                // Ação segura — em destaque, preenchida, primeira na ordem de leitura
                Button(
                    onClick = onCancelar,
                    shape = RoundedCornerShape(percent = 50),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = primaryLight,
                        contentColor = onPrimaryLight
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(56.dp)
                ) {
                    Text(text = "Cancelar", style = MaterialTheme.typography.labelLarge)
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Ação destrutiva — contornada (menos peso visual), mas continua vermelha:
                // identificável como perigosa, só não compete em destaque com a segura
                OutlinedButton(
                    onClick = {
                        // TODO: setar "excluido_em" no Supabase (exclusão lógica, RNF06),
                        // encerrar a sessão e navegar de volta pro Login
                        onConfirmarExclusao()
                    },
                    border = BorderStroke(1.5.dp, dangerLight),
                    shape = RoundedCornerShape(percent = 50),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = dangerLight),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(56.dp)
                ) {
                    Icon(
                        painter = painterResource(id = R.drawable.delete_forever),
                        contentDescription = null,
                        tint = dangerLight,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(text = "Confirmar exclusão", style = MaterialTheme.typography.labelLarge, color = dangerLight)
                }
            }
        }
    }
}

@Composable
@Preview
private fun ExcluirContaPreview() {
    ExcluirContaScreen(onBack = {}, onPerfil = {}, onConfirmarExclusao = {}, onCancelar = {})
}