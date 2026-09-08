package com.example.ampara.model.enums

enum class NivelPermissao(val nivel: String, val label: String) {
    CUIDADOR_PRINCIPAL("cuidador_principal", "Cuidado Total"),
    NIVEL_1("nivel_1_alertas_emergencia", "Apenas Alertas"),
    NIVEL_2("nivel_2_visao_geral", "Visão Geral")
}
