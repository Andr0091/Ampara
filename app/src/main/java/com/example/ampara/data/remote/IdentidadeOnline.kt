package com.example.ampara.data.remote

import io.github.jan.supabase.auth.user.UserSession
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class PerfilIdentidadeRemota(val id: String, @SerialName("id_local") val idLocal: String)

@Serializable
data class CriacaoPerfilRemoto(
    val id: String,
    @SerialName("id_local") val idLocal: String,
    val nome: String,
    val papel: String,
    @SerialName("onboarding_concluido") val onboardingConcluido: Boolean
)

@Serializable
data class RegistroIdentidadeOnline(
    val projeto: String = "",
    val donoLocal: String? = null,
    val remotoId: String? = null,
    val criacaoPendente: Boolean = false,
    val vinculos: Map<String, String> = emptyMap(),
    val decisoes: Map<String, String> = emptyMap(),
    val papeis: Map<String, String> = emptyMap(),
    val legadoVerificado: Boolean = false,
    val pedidos: Map<String, PedidoIdentidade> = emptyMap(),
    val sessao: UserSession? = null
)

interface PersistenciaIdentidadeOnline {
    fun ler(): RegistroIdentidadeOnline
    fun alterar(transformar: (RegistroIdentidadeOnline) -> RegistroIdentidadeOnline)
}

data class IdentidadeAutenticada(val id: String, val anonima: Boolean)

interface ServicoIdentidadeOnline {
    val configurado: Boolean
    fun temInternet(): Boolean
    suspend fun restaurar(): IdentidadeAutenticada?
    suspend fun criarAnonima(): IdentidadeAutenticada
    suspend fun buscarPerfil(idRemoto: String): PerfilIdentidadeRemota?
    suspend fun inserirPerfil(perfil: CriacaoPerfilRemoto)
}

@Serializable
data class PedidoIdentidade(
    val papel: String,
    val nomeAutorizado: String,
    val revisao: String,
    val estado: String = "PENDENTE",
    val tentativas: Int = 0,
    val mensagem: String = "Alterações pendentes: vínculo mínimo de identidade."
)

enum class CodigoIdentidade { LOCAL, CONFIRMADO, SEM_REDE, RETENTAR, AUTENTICACAO, BLOQUEADO, CONTA_ALTERADA }

data class ResultadoIdentidadeOnline(
    val mensagem: String,
    val confirmado: Boolean = false,
    val remotoId: String? = null,
    val codigo: CodigoIdentidade = CodigoIdentidade.LOCAL
)

const val AVISO_IDENTIDADE_TEMPORARIA =
    "O Ampara enviará ao Supabase os identificadores local e online, seu nome cadastrado, " +
    "o papel escolhido (assistido ou cuidador) e a confirmação de conclusão do onboarding, para criar e vincular seu perfil. " +
    "O serviço também recebe dados técnicos da conexão, como o endereço IP. Telefone, e-mail, " +
    "preferências, medicamentos, histórico e conversas não serão enviados nesta etapa. " +
    "Você pode começar sem e-mail. Esta identidade temporária não tem recuperação garantida após " +
    "perda da sessão, logout ou troca de aparelho sem vincular um método de acesso. " +
    "A proteção por e-mail ou Google será disponibilizada em outra etapa. " +
    "Compartilhamento com cuidadores será configurado separadamente e permanece indisponível."
