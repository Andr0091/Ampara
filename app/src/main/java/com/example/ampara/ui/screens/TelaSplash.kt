package com.example.ampara.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import androidx.navigation.compose.rememberNavController
import com.example.ampara.ui.theme.backgroundLight
import com.example.ampara.ui.theme.primaryLight
import com.example.ampara.ui.theme.textPrimaryLight
import com.example.ampara.ui.theme.textSecondaryLight
import kotlinx.coroutines.delay
import kotlin.time.Duration.Companion.milliseconds

@Composable
fun SplashScreen(navController: NavController) {
    var currentProgress by remember { mutableFloatStateOf(0f) }

    LaunchedEffect(Unit) {
        for (i in 1..100) {
            currentProgress = i.toFloat() / 100
            delay(20.milliseconds) // 2s
        }

        navController.navigate("login") {
            popUpTo("splash") { inclusive = true }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(color = backgroundLight)
            .padding(22.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            style = MaterialTheme.typography.displayLarge,
            text = "Ampara",
            color = textPrimaryLight,
        )

        Spacer(modifier = Modifier.height(16.dp))

        LinearProgressIndicator(
            progress = { currentProgress },
            modifier = Modifier
                .fillMaxWidth(0.5f)
                .height(12.dp),
            color = primaryLight,
            trackColor = primaryLight.copy(alpha = 0.2f),
            strokeCap = StrokeCap.Round
        )

        Spacer(modifier = Modifier.height(5.dp))

        Text(
            style = MaterialTheme.typography.labelLarge,
            text = "Carregando...",
            color = textSecondaryLight
        )
    }
}

@Preview
@Composable
private fun SplashScreenPreview() {
    SplashScreen(navController = rememberNavController())
}