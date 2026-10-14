package com.example.ampara.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.graphics.luminance

@Composable
fun BadgeStatus(texto: String, cor: Color, iconeId: Int? = null) {
    val corConteudo = if (cor.luminance() > 0.179f) Color.Black else Color.White
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .background(cor, RoundedCornerShape(percent = 50))
            .padding(horizontal = 10.dp, vertical = 4.dp)
    ) {
        if (iconeId != null) {
            Icon(
                painter = painterResource(id = iconeId),
                contentDescription = null,
                tint = corConteudo,
                modifier = Modifier.width(14.dp)
            )
            Spacer(modifier = Modifier.width(4.dp))
        }
        Text(
            text = texto,
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.Medium,
            color = corConteudo
        )
    }
}