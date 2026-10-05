package com.example.ampara.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

private val LightColorScheme = lightColorScheme(
    primary = primaryLight,
    onPrimary = onPrimaryLight,
    background = backgroundLight,
    onBackground = textPrimaryLight,
    surface = surfaceLight,
    onSurface = textPrimaryLight,
    error = dangerLight,
    onError = onPrimaryLight
)

private val DarkColorScheme = darkColorScheme(
    primary = primaryDark,
    onPrimary = onPrimaryDark,
    background = backgroundDark,
    onBackground = textPrimaryDark,
    surface = surfaceDark,
    onSurface = textPrimaryDark,
    error = dangerDark,
    onError = onDangerDark
)

@Composable
fun textFieldColors() = OutlinedTextFieldDefaults.colors(
    focusedTextColor = textPrimaryLight,
    unfocusedTextColor = textPrimaryLight,
    focusedBorderColor = primaryLight,
    unfocusedBorderColor = borderLight,
    focusedLabelColor = primaryLight,
    unfocusedLabelColor = textPrimaryLight,
    focusedPlaceholderColor = textSecondaryLight,
    unfocusedPlaceholderColor = textSecondaryLight,
    focusedContainerColor = surfaceLight,
    unfocusedContainerColor = surfaceLight,
    cursorColor = primaryLight
)

@Composable
fun AmparaTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    fontScale: FontScale = FontScale.MEDIO,
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = amparaTypography(fontScale),
        content = content
    )
}
