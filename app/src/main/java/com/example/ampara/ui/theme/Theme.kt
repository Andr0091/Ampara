package com.example.ampara.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Shapes
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.runtime.DisposableEffect
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.toArgb
import androidx.compose.material3.LocalMinimumInteractiveComponentSize
import androidx.compose.ui.platform.LocalViewConfiguration
import androidx.compose.ui.platform.ViewConfiguration
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import com.example.ampara.model.enums.PerfilAcessibilidade
import androidx.compose.ui.graphics.Color

private val LightColorScheme = lightColorScheme(
    primary = primaryLight,
    onPrimary = onPrimaryLight,
    secondary = warningLight,
    onSecondary = onWarningLight,
    tertiary = successLight,
    onTertiary = onSuccessLight,
    primaryContainer = primaryContainerLight,
    onPrimaryContainer = textPrimaryLight,
    background = backgroundLight,
    onBackground = textPrimaryLight,
    surface = surfaceLight,
    onSurface = textPrimaryLight,
    surfaceVariant = surfaceLight,
    onSurfaceVariant = textSecondaryLight,
    outline = borderLight,
    outlineVariant = dividerLight,
    error = dangerLight,
    onError = onPrimaryLight,
    errorContainer = dangerContainerLight,
    onErrorContainer = dangerLight
)

private val DarkColorScheme = darkColorScheme(
    primary = primaryDark,
    onPrimary = onPrimaryDark,
    secondary = warningDark,
    onSecondary = onWarningDark,
    tertiary = successDark,
    onTertiary = onSuccessDark,
    primaryContainer = primaryContainerDark,
    onPrimaryContainer = textPrimaryDark,
    background = backgroundDark,
    onBackground = textPrimaryDark,
    surface = surfaceDark,
    onSurface = textPrimaryDark,
    surfaceVariant = surfaceDark,
    onSurfaceVariant = textSecondaryDark,
    outline = borderDark,
    outlineVariant = dividerDark,
    error = dangerDark,
    onError = onDangerDark,
    errorContainer = dangerContainerDark,
    onErrorContainer = dangerDark
)

private val HighContrastLightColorScheme = lightColorScheme(
    primary = Color(0xFF003B70),
    onPrimary = Color.White,
    secondary = Color(0xFF704700),
    onSecondary = Color.White,
    tertiary = Color(0xFF00653E),
    onTertiary = Color.White,
    primaryContainer = Color(0xFFD0E4FF),
    onPrimaryContainer = Color.Black,
    background = Color.White,
    onBackground = Color.Black,
    surface = Color.White,
    onSurface = Color.Black,
    surfaceVariant = Color(0xFFF0F0F0),
    onSurfaceVariant = Color(0xFF1F1F1F),
    outline = Color.Black,
    outlineVariant = Color(0xFF404040),
    error = Color(0xFFB00020),
    onError = Color.White,
    errorContainer = Color(0xFFFCD8DF),
    onErrorContainer = Color(0xFFB00020)
)

private val HighContrastDarkColorScheme = darkColorScheme(
    primary = Color(0xFF9DD5FF),
    onPrimary = Color.Black,
    secondary = Color(0xFFFFD28A),
    onSecondary = Color.Black,
    tertiary = Color(0xFF7CE7B0),
    onTertiary = Color.Black,
    primaryContainer = Color(0xFF004987),
    onPrimaryContainer = Color.White,
    background = Color.Black,
    onBackground = Color.White,
    surface = Color.Black,
    onSurface = Color.White,
    surfaceVariant = Color(0xFF262626),
    onSurfaceVariant = Color(0xFFE0E0E0),
    outline = Color.White,
    outlineVariant = Color(0xFFC0C0C0),
    error = Color(0xFFFFB4AB),
    onError = Color.Black,
    errorContainer = Color(0xFF93000A),
    onErrorContainer = Color(0xFFFFDAD6)
)

@Composable
fun textFieldColors() = OutlinedTextFieldDefaults.colors(
    focusedTextColor = MaterialTheme.colorScheme.onSurface,
    unfocusedTextColor = MaterialTheme.colorScheme.onSurface,
    focusedBorderColor = MaterialTheme.colorScheme.primary,
    unfocusedBorderColor = MaterialTheme.colorScheme.outline,
    focusedLabelColor = MaterialTheme.colorScheme.primary,
    unfocusedLabelColor = MaterialTheme.colorScheme.onSurface,
    focusedPlaceholderColor = MaterialTheme.colorScheme.onSurfaceVariant,
    unfocusedPlaceholderColor = MaterialTheme.colorScheme.onSurfaceVariant,
    focusedContainerColor = MaterialTheme.colorScheme.surface,
    unfocusedContainerColor = MaterialTheme.colorScheme.surface,
    cursorColor = MaterialTheme.colorScheme.primary
)

@Composable
fun AmparaTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    fontScale: FontScale = FontScale.MEDIO,
    altoContraste: Boolean = false,
    perfil: PerfilAcessibilidade = PerfilAcessibilidade.PADRAO,
    content: @Composable () -> Unit
) {
    val colorScheme = coresAmpara(darkTheme, altoContraste)
    val view = LocalView.current
    DisposableEffect(view, colorScheme.background) {
        val activity = generateSequence(view.context) { (it as? android.content.ContextWrapper)?.baseContext }
            .filterIsInstance<android.app.Activity>().firstOrNull()
        val controller = activity?.let { androidx.core.view.WindowCompat.getInsetsController(it.window, view) }
        val statusAnterior = controller?.isAppearanceLightStatusBars
        val navegacaoAnterior = controller?.isAppearanceLightNavigationBars
        val fundoAnterior = activity?.window?.decorView?.background
        activity?.window?.setBackgroundDrawable(android.graphics.drawable.ColorDrawable(colorScheme.background.toArgb()))
        controller?.isAppearanceLightStatusBars = colorScheme.background.luminance() > .5f
        controller?.isAppearanceLightNavigationBars = colorScheme.background.luminance() > .5f
        onDispose {
            activity?.window?.setBackgroundDrawable(fundoAnterior)
            statusAnterior?.let { controller?.isAppearanceLightStatusBars = it }
            navegacaoAnterior?.let { controller?.isAppearanceLightNavigationBars = it }
        }
    }
    val toque = tamanhoMinimoToque(perfil)
    val configuracaoSistema = LocalViewConfiguration.current
    val configuracaoToque = remember(configuracaoSistema, toque) {
        object : ViewConfiguration by configuracaoSistema {
            override val minimumTouchTargetSize = DpSize(
                maxOf(toque, configuracaoSistema.minimumTouchTargetSize.width),
                maxOf(toque, configuracaoSistema.minimumTouchTargetSize.height)
            )
        }
    }
    CompositionLocalProvider(
        LocalMinimumInteractiveComponentSize provides toque,
        LocalViewConfiguration provides configuracaoToque
    ) {
    MaterialTheme(
        colorScheme = colorScheme,
        typography = amparaTypography(fontScale),
        shapes = Shapes(extraSmall=RoundedCornerShape(8.dp), small=RoundedCornerShape(12.dp),
            medium=RoundedCornerShape(16.dp), large=RoundedCornerShape(20.dp), extraLarge=RoundedCornerShape(28.dp)),
        content = content
    )
    }
}

internal fun tamanhoMinimoToque(perfil: PerfilAcessibilidade) =
    if (perfil == PerfilAcessibilidade.MOTORA) 64.dp else 48.dp

internal fun coresAmpara(darkTheme: Boolean, altoContraste: Boolean) = when {
    altoContraste && darkTheme -> HighContrastDarkColorScheme
    altoContraste -> HighContrastLightColorScheme
    darkTheme -> DarkColorScheme
    else -> LightColorScheme
}
