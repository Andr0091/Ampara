package com.example.ampara.model.enums

enum class PerfilAcessibilidade(val perfil: String, val label: String) {
    PADRAO("padrao", "Perfil padrão"),
    ELDER("idoso", "Idoso / Leitura facilitada"),
    AUDITION("deficiencia_auditiva", "Deficiência auditiva"),
    VISUAL("deficiencia_visual", "Deficiência visual / Leitura acessível"),
    MOTORA("deficiencia_motora", "Deficiência motora / Toque ampliado");

    companion object {
        fun deStringBanco(valor: String?): PerfilAcessibilidade {
            if (valor.isNullOrBlank()) return PADRAO
            return when (valor.lowercase().trim()) {
                "foco_visual", "deficiencia_visual", "visual", "cego" -> VISUAL
                "foco_auditivo", "deficiencia_auditiva", "auditiva", "surdo" -> AUDITION
                "foco_motor", "deficiencia_motora", "motora" -> MOTORA
                "padrao", "default" -> PADRAO
                "idoso" -> ELDER
                else -> PADRAO
            }
        }
    }
}
