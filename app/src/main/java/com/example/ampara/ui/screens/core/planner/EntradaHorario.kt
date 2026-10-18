package com.example.ampara.ui.screens.lembretes

/** Formata só ao confirmar; não altera o cursor nem reinterpreta dígitos a cada tecla. */
internal fun normalizarHorarioInput(raw: String): String {
    val entrada = raw.trim()
    val partes = when {
        entrada.matches(Regex("[0-9]{1,2}:[0-9]{1,2}")) -> entrada.split(":")
        entrada.matches(Regex("[0-9]{3,4}")) -> listOf(entrada.dropLast(2), entrada.takeLast(2))
        else -> return entrada
    }
    return partes.joinToString(":") { it.padStart(2, '0') }
}
internal fun validarHorario(horario: String): Boolean =
    horario.matches(Regex("[0-9]{2}:[0-9]{2}")) &&
        horario.take(2).toInt() in 0..23 && horario.takeLast(2).toInt() in 0..59
