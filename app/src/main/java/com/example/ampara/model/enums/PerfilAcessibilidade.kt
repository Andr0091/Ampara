package com.example.ampara.model.enums

enum class PerfilAcessibilidade(val perfil: String, val label: String) {
    PADRAO("padrao", "Perfil padrão"),
    ELDER("idoso", "Idoso / Leitura facilitada"),
    AUDITION("deficiencia_auditiva", "Deficiência auditiva"),
    VISUAL("deficiencia_visual", "Deficiência visual / Resposta por voz"),
    MOTORA("deficiencia_motora", "Deficiência motora / Toque ampliado")
}
