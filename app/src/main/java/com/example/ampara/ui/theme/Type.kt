package com.example.ampara.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.example.ampara.R

val AtkinsonHyperlegible = FontFamily(
    Font(R.font.atkinson_hyperlegible_next_regular, FontWeight.Normal),
    Font(R.font.atkinson_hyperlegible_next_bold, FontWeight.Bold)
)

enum class FontScale(val multiplier: Float) {
    PEQUENO(0.85f),
    MEDIO(1f),
    GRANDE(1.15f),
    EXTRA_GRANDE(1.3f)
}

fun amparaTypography(scale: FontScale = FontScale.MEDIO): Typography {
    val m = scale.multiplier
    return Typography(
        displayLarge = TextStyle(
            fontFamily = AtkinsonHyperlegible, fontWeight = FontWeight.Bold,
            fontSize = (30 * m).sp, lineHeight = (40 * m).sp
        ),
        displayMedium = TextStyle(
            fontFamily = AtkinsonHyperlegible, fontWeight = FontWeight.Bold,
            fontSize = (28 * m).sp, lineHeight = (36 * m).sp
        ),
        displaySmall = TextStyle(
            fontFamily = AtkinsonHyperlegible, fontWeight = FontWeight.Bold,
            fontSize = (26 * m).sp, lineHeight = (34 * m).sp
        ),
        titleLarge = TextStyle(
            fontFamily = AtkinsonHyperlegible, fontWeight = FontWeight.Bold,
            fontSize = (24 * m).sp, lineHeight = (32 * m).sp
        ),
        titleMedium = TextStyle(
            fontFamily = AtkinsonHyperlegible, fontWeight = FontWeight.Medium,
            fontSize = (22 * m).sp, lineHeight = (30 * m).sp
        ),
        titleSmall = TextStyle(
            fontFamily = AtkinsonHyperlegible, fontWeight = FontWeight.Medium,
            fontSize = (20 * m).sp, lineHeight = (26 * m).sp
        ),
        bodyLarge = TextStyle(
            fontFamily = AtkinsonHyperlegible, fontWeight = FontWeight.Normal,
            fontSize = (20 * m).sp, lineHeight = (28 * m).sp
        ),
        bodyMedium = TextStyle(
            fontFamily = AtkinsonHyperlegible, fontWeight = FontWeight.Normal,
            fontSize = (18 * m).sp, lineHeight = (26 * m).sp
        ),
        bodySmall = TextStyle(
            fontFamily = AtkinsonHyperlegible, fontWeight = FontWeight.Normal,
            fontSize = (16 * m).sp, lineHeight = (24 * m).sp
        ),
        labelLarge = TextStyle(
            fontFamily = AtkinsonHyperlegible, fontWeight = FontWeight.Medium,
            fontSize = (18 * m).sp, lineHeight = (24 * m).sp
        ),
        labelMedium = TextStyle(
            fontFamily = AtkinsonHyperlegible, fontWeight = FontWeight.Medium,
            fontSize = (17 * m).sp, lineHeight = (22 * m).sp
        ),
        labelSmall = TextStyle(
            fontFamily = AtkinsonHyperlegible, fontWeight = FontWeight.Medium,
            fontSize = (16 * m).sp, lineHeight = (22 * m).sp
        )
    )
}