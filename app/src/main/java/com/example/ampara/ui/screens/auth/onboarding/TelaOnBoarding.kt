package com.example.ampara.ui.screens.auth.onboarding

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ampara.R
import com.example.ampara.model.enums.PerfilAcessibilidade
import com.example.ampara.ui.theme.backgroundLight
import com.example.ampara.ui.theme.borderLight
import com.example.ampara.ui.theme.onPrimaryLight
import com.example.ampara.ui.theme.primaryLight
import com.example.ampara.ui.theme.surfaceLight
import com.example.ampara.ui.theme.textPrimaryLight
import com.example.ampara.ui.theme.textSecondaryLight

private const val TOTAL_STEPS = 3

@Composable
fun OnboardingScreen(
    onFinish: () -> Unit
) {
    var currentStep by remember { mutableIntStateOf(0) }
    var selectedProfile by remember { mutableStateOf<PerfilAcessibilidade?>(null) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(backgroundLight)
            .padding(24.dp)
    ) {
        Text(
            text = "Etapa ${currentStep + 1} de $TOTAL_STEPS",
            style = MaterialTheme.typography.labelSmall,
            color = textSecondaryLight
        )
        Spacer(modifier = Modifier.height(8.dp))
        LinearProgressIndicator(
            progress = { (currentStep + 1) / TOTAL_STEPS.toFloat() },
            color = primaryLight,
            trackColor = borderLight,
            modifier = Modifier
                .fillMaxWidth()
                .height(6.dp)
        )

        Spacer(modifier = Modifier.height(32.dp))

        Box(modifier = Modifier.weight(1f)) {
            when (currentStep) {
                0 -> WelcomeStep()
                1 -> AccessibilityProfileStep(
                    selected = selectedProfile,
                    onSelect = { selectedProfile = it }
                )
                else -> AssistedModeStep()
            }
        }

        Row(
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            if (currentStep > 0) {
                OutlinedButton(
                    onClick = { currentStep-- },
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = primaryLight),
                    modifier = Modifier
                        .weight(1f)
                        .height(52.dp)
                ) {
                    Text("Voltar", fontSize = 16.sp)
                }
            }

            Button(
                onClick = {
                    if (currentStep == TOTAL_STEPS - 1) onFinish() else currentStep++
                },
                colors = ButtonDefaults.buttonColors(
                    containerColor = primaryLight,
                    contentColor = onPrimaryLight
                ),
                modifier = Modifier
                    .weight(1f)
                    .height(52.dp)
            ) {
                Text(if (currentStep == TOTAL_STEPS - 1) "Concluir" else "Próximo", fontSize = 16.sp)
            }
        }
    }
}

@Composable
private fun WelcomeStep() {
    Column(
        modifier = Modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = "Olá, meu nome é Ara",
            style = MaterialTheme.typography.displaySmall,
            color = textPrimaryLight
        )
        Spacer(modifier = Modifier.height(12.dp))
        Text(
            textAlign = TextAlign.Center,
            text = "Vou te ajudar a gerenciar seus medicamentos e tarefas do dia",
            style = MaterialTheme.typography.bodyLarge,
            color = textSecondaryLight
        )
        // quando a TTS estiver pronta, chamar a fala automática do texto
    }
}

@Composable
private fun AccessibilityProfileStep(
    selected: PerfilAcessibilidade?,
    onSelect: (PerfilAcessibilidade) -> Unit
) {
    Column {
        Text(
            text = "Qual desses perfis combina com você?",
            style = MaterialTheme.typography.titleMedium,
            color = textPrimaryLight
        )
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = "Isso ajusta o tamanho da fonte e como a Ara fala com você.",
            style = MaterialTheme.typography.bodySmall,
            color = textSecondaryLight
        )
        Spacer(modifier = Modifier.height(22.dp))

        PerfilAcessibilidade.entries.forEach { profile ->
            ProfileOptionCard(
                label = profile.label,
                isSelected = profile == selected,
                onClick = { onSelect(profile) }
            )
            Spacer(modifier = Modifier.height(12.dp))
        }
    }
}

@Composable
private fun ProfileOptionCard(
    label: String,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .background(surfaceLight, RoundedCornerShape(14.dp))
            .border(
                width = if (isSelected) 2.dp else 1.5.dp,
                color = if (isSelected) primaryLight else borderLight,
                shape = RoundedCornerShape(14.dp)
            )
            .padding(16.dp)
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .size(22.dp)
                .background(
                    color = if (isSelected) primaryLight else Color.Transparent,
                    shape = CircleShape
                )
                .border(
                    width = 1.5.dp,
                    color = if (isSelected) primaryLight else borderLight,
                    shape = CircleShape
                )
        ) {
            if (isSelected) {
                Icon(
                    painter = painterResource(id = R.drawable.radio_button_checked),
                    contentDescription = null,
                    tint = onPrimaryLight,
                    modifier = Modifier.size(14.dp)
                )
            }
        }
        Spacer(modifier = Modifier.width(12.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.bodyLarge,
            color = textPrimaryLight
        )
    }
}

@Composable
private fun AssistedModeStep() {
    Column(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = "Quer convidar alguém de confiança?",
            style = MaterialTheme.typography.titleMedium,
            color = textPrimaryLight
        )
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = "É opcional — você pode fazer isso depois, nas configurações.",
            style = MaterialTheme.typography.bodySmall,
            color = textSecondaryLight
        )
        // lógica do RF08 — gerar/inserir token de pareamento entra aqui
    }
}



@Composable
@Preview
private fun OnboardingScreenPreview() {
    OnboardingScreen(onFinish = {})
}