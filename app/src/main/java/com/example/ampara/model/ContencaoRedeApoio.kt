package com.example.ampara.model

/** Indisponibilidade do produto durante a contenção. Não é autorização de acesso. */
object ContencaoRedeApoio {
    const val mensagem = "Compartilhamento remoto indisponível por segurança. Não é possível consultar ou alterar vínculos agora."
    fun bloquear(): Nothing = throw IllegalStateException(mensagem)
}

enum class AcaoRedeApoio(val titulo: String, val explicacao: String) {
    SOLICITAR("Solicitar vínculo", "A solicitação dependerá de identidades recuperáveis e autorização no servidor."),
    RESPONDER("Aceitar ou recusar vínculo", "As solicitações não podem ser consultadas durante o bloqueio."),
    CONSULTAR("Consultar pessoas apoiadas", "A consulta está bloqueada. Não podemos afirmar se existem vínculos cadastrados."),
    PERMISSOES("Níveis de permissão", "Permissões dependerão de vínculo e consentimento válidos no servidor."),
    PRINCIPAL("Cuidador principal", "A definição de cuidador principal não está disponível."),
    REVOGAR("Revogar vínculo", "A revogação pelo aplicativo está indisponível. Não alteramos nem removemos vínculos existentes."),
    ACOMPANHAR("Consultar acompanhamento", "Agenda, histórico e notificações de outra pessoa permanecem protegidos.")
}
