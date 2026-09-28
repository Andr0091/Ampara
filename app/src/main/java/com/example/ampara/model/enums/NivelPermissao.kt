package com.example.ampara.model.enums

import androidx.compose.ui.graphics.Color

enum class NivelPermissao(
    val nivel: String,
    val label: String,
    val color: Color = Color(0xFF1B4332)
) {
    CUIDADOR_PRINCIPAL("cuidador_principal", "Cuidado Total", Color(0xFF1B4332)),
    NIVEL_1("nivel_1_alertas_emergencia", "Apenas Alertas", Color(0xFFD32F2F)),
    NIVEL_2("nivel_2_visao_geral", "Visão Geral", Color(0xFF1976D2))
}
