package com.example.ampara.data.remote

import android.content.Context
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import com.example.ampara.BuildConfig
import dagger.Lazy
import dagger.hilt.android.qualifiers.ApplicationContext
import io.github.jan.supabase.SupabaseClient
import io.github.jan.supabase.auth.auth
import io.github.jan.supabase.postgrest.from
import io.github.jan.supabase.postgrest.query.Columns
import java.net.URI
import java.util.Base64
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.booleanOrNull
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive

@Singleton
class ServicoSupabaseIdentidade @Inject constructor(
    private val cliente: Lazy<SupabaseClient>,
    private val cofre: CofreIdentidadeOnline,
    @ApplicationContext private val context: Context
) : ServicoIdentidadeOnline {
    private var armazenamentoCarregado = false
    override val configurado: Boolean
        get() = configuracaoSupabaseValida(BuildConfig.SUPABASE_URL, BuildConfig.SUPABASE_PUBLISHABLE_KEY)

    override fun temInternet(): Boolean {
        val manager = context.getSystemService(ConnectivityManager::class.java)
        val rede = manager.activeNetwork ?: return false
        val capacidades = manager.getNetworkCapabilities(rede) ?: return false
        return capacidades.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET) &&
            capacidades.hasCapability(NetworkCapabilities.NET_CAPABILITY_VALIDATED)
    }

    override suspend fun restaurar(): IdentidadeAutenticada? {
        check(configurado)
        val auth = cliente.get().auth
        auth.awaitInitialization()
        if (!armazenamentoCarregado) {
            auth.loadFromStorage()
            check(!cofre.erroSessao) { "Falha ao restaurar sessão protegida" }
            armazenamentoCarregado = true
        }
        check(!cofre.erroSessao) { "Persistência da sessão precisa ser restabelecida" }
        val persistida = cofre.ler().sessao
        if (auth.currentSessionOrNull() == null) {
            check(persistida == null) { "Sessão existente precisa ser restabelecida" }
            return null
        }
        return identidadeValidada()
    }

    private suspend fun identidadeValidada(): IdentidadeAutenticada {
        val auth = cliente.get().auth
        val usuario = auth.retrieveUserForCurrentSession()
        val sessao = checkNotNull(auth.currentSessionOrNull())
        check(!cofre.erroSessao && cofre.ler().sessao?.user?.id == usuario.id) { "Sessão não confirmada no armazenamento protegido" }
        val partes = sessao.accessToken.split('.')
        check(partes.size == 3)
        val claims = Json.parseToJsonElement(Base64.getUrlDecoder().decode(partes[1]).decodeToString()).jsonObject
        check(claims["sub"]?.jsonPrimitive?.content == usuario.id)
        // O claim é interpretado somente após validação do token pelo servidor Auth.
        return IdentidadeAutenticada(usuario.id, claims["is_anonymous"]?.jsonPrimitive?.booleanOrNull ?: true)
    }

    override suspend fun criarAnonima(): IdentidadeAutenticada {
        cliente.get().auth.signInAnonymously()
        return identidadeValidada()
    }

    override suspend fun buscarPerfil(idRemoto: String): PerfilIdentidadeRemota? {
        check(cliente.get().auth.currentUserOrNull()?.id == idRemoto)
        return cliente.get().from("usuarios").select(Columns.list("id", "id_local")) {
            filter { eq("id", idRemoto) }
        }.decodeList<PerfilIdentidadeRemota>().singleOrNull()
    }

    override suspend fun inserirPerfil(perfil: CriacaoPerfilRemoto) {
        check(cliente.get().auth.currentUserOrNull()?.id == perfil.id)
        // id é o UUID autenticado. O backend deve exigir id = auth.uid() no WITH CHECK.
        cliente.get().from("usuarios").insert(perfil)
    }
}

fun configuracaoSupabaseValida(url: String, chave: String): Boolean = runCatching {
    val uri = URI(url)
    uri.scheme == "https" && !uri.host.isNullOrBlank() && uri.userInfo == null &&
        uri.query == null && uri.fragment == null && chave.startsWith("sb_publishable_")
}.getOrDefault(false)
