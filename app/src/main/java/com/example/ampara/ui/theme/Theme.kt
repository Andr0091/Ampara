package com.example.ampara.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.example.ampara.R
import android.os.Build
import androidx.compose.foundation.background
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.tooling.preview.Preview

val AtkinsonHyperlegible = FontFamily(
    Font(R.font.atkinson_hyperlegible_next_regular, FontWeight.Normal),
    Font(R.font.atkinson_hyperlegible_next_bold, FontWeight.Bold)
)

val AmparaTypography = Typography(
    displayLarge = TextStyle(
        fontFamily = AtkinsonHyperlegible,
        fontWeight = FontWeight.Bold,
        fontSize = 28.sp
    ),

    displayMedium = TextStyle(),
    displaySmall = TextStyle(),

    titleLarge = TextStyle(
        fontFamily = AtkinsonHyperlegible,
        fontWeight = FontWeight.Bold,
        fontSize = 24.sp
    ),

    titleMedium = TextStyle(
        fontFamily = AtkinsonHyperlegible,
        fontWeight = FontWeight.Medium,
        fontSize = 22.sp
    ),

    bodyLarge = TextStyle(
        fontFamily = AtkinsonHyperlegible,
        fontWeight = FontWeight.Normal,
        fontSize = 20.sp
    ),

    bodyMedium = TextStyle(
        fontFamily = AtkinsonHyperlegible,
        fontWeight = FontWeight.Normal,
        fontSize = 18.sp
    ),

    bodySmall = TextStyle(
        fontFamily = AtkinsonHyperlegible,
        fontWeight = FontWeight.Normal,
        fontSize = 16.sp
    ),

    labelLarge = TextStyle(
        fontFamily = AtkinsonHyperlegible,
        fontWeight = FontWeight.Medium,
        fontSize = 15.sp
    ),

    labelMedium = TextStyle(),
    labelSmall = TextStyle(),
)

@Preview
@Composable
private fun ViewTypography() {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(backgroundLight),
    ) {
        Text(
            style = AmparaTypography.displayLarge,
            text = "displayLarge"
        )

        Text(
            style = AmparaTypography.titleLarge,
            text = "titleLarge"
        )

        Text(
            style = AmparaTypography.bodyLarge,
            text = "bodyLarge"
        )

        Text(
            style = AmparaTypography.bodyMedium,
            text = "bodyMedium"
        )

        Text(
            style = AmparaTypography.bodyMedium,
            text = "bodySmall"
        )

        Text(
            style = AmparaTypography.labelLarge,
            text = "labelLarge"
        )
    }
}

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
fun camposCores() = OutlinedTextFieldDefaults.colors(
    focusedBorderColor = primaryLight,
    unfocusedBorderColor = borderLight,
    focusedLabelColor = primaryLight,
    unfocusedLabelColor = textPrimaryLight,
    focusedContainerColor = surfaceLight,
    unfocusedContainerColor = surfaceLight
)

@Composable
fun AmparaTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    // Dynamic color is available on Android 12+
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit
) {
    val colorScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            val context = LocalContext.current
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }

        darkTheme -> DarkColorScheme
        else -> LightColorScheme
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = AmparaTypography,
        content = content
    )
}