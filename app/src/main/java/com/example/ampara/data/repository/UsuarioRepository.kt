package com.example.ampara.data.repository

import com.example.ampara.data.local.dao.UsuarioDao
import com.example.ampara.data.local.entity.UsuarioEntity
import com.example.ampara.seguranca.CredenciaisLocais
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class UsuarioRepository @Inject constructor(
    private val usuarioDao: UsuarioDao,
) {
    suspend fun buscarUsuario(id: String): UsuarioEntity? {
        return usuarioDao.buscarPorId(id)
    }

    suspend fun salvarUsuarioLocal(usuario: UsuarioEntity) {
        criarUsuarioLocal(usuario)
    }

    suspend fun criarUsuarioLocal(usuario: UsuarioEntity): UsuarioEntity {
        return withContext(Dispatchers.Default) {
            val email = usuario.email?.takeIf { it.isNotBlank() }?.let(CredenciaisLocais::normalizarEmail)
            require(email == null || CredenciaisLocais.emailValido(email)) { "Informe um e-mail válido." }
            require(usuario.nome.isNotBlank()) { "Informe o nome." }
            require(usuario.papelLocal in listOf(null, "ASSISTIDO", "CUIDADOR")) { "Papel local inválido." }
            val entrada = usuario.copy(email = email)
            val existente = usuarioDao.buscarPorId(usuario.id)
            if (existente != null) {
                val mesmaSenha = if (entrada.senha == null) existente.senha == null
                    else CredenciaisLocais.verificar(entrada.senha, existente.senha)
                check(mesmaSenha && existente.copy(senha = null) == entrada.copy(senha = null)) {
                    "Cadastro já existente com dados diferentes. Nenhum dado foi substituído."
                }
                existente
            } else {
                if (entrada.senha != null) {
                    require(email != null && entrada.senha.isNotBlank() && entrada.senha.length in 12..1024) { "Informe e-mail e senha de 12 a 1024 caracteres." }
                }
                usuarioDao.criarSeAusente(entrada.copy(senha = entrada.senha?.let(CredenciaisLocais::proteger)))
            }
        }
    }

    suspend fun autenticar(email: String, senha: String): UsuarioEntity? = withContext(Dispatchers.Default) {
        val chave = CredenciaisLocais.normalizarEmail(email)
        if (!CredenciaisLocais.emailValido(chave) || senha.isBlank()) return@withContext null
        val candidatos = usuarioDao.buscarCandidatosEmail(chave)
        // Verificar todos os duplicados, sem escolher arbitrariamente o primeiro registro.
        val validos = candidatos.filter { CredenciaisLocais.verificar(senha, it.senha) && it.excluidoEm == null }
        if (candidatos.isEmpty()) CredenciaisLocais.proteger(senha) // custo também para conta inexistente
        val unico = validos.singleOrNull() ?: return@withContext null
        usuarioDao.buscarPorId(unico.id)?.takeIf { it == unico && it.excluidoEm == null }
    }

    suspend fun atualizarUsuarioNoOnboarding(
        idEsperado: String,
        aplicarAlteracoes: (UsuarioEntity) -> UsuarioEntity
    ): UsuarioEntity {
        return usuarioDao.atualizarNoOnboarding(idEsperado, aplicarAlteracoes)
    }

    suspend fun atualizarUsuarioLocal(usuario: UsuarioEntity): Int {
        return usuarioDao.atualizarPreferencias(usuario)
    }

    suspend fun atualizarDadosPessoais(id: String, nome: String, sobrenome: String, telefone: String?): UsuarioEntity {
        require(nome.trim().isNotEmpty()) { "Informe o nome." }
        require(telefoneValido(telefone.orEmpty())) { "Informe um telefone com 10 a 15 dígitos ou deixe em branco." }
        return usuarioDao.atualizarDadosPessoais(id, nome.trim(), sobrenome.trim(),
            telefone?.trim()?.takeIf { it.isNotEmpty() }, java.time.Instant.now().toString())
    }

    companion object {
        fun telefoneValido(valor: String): Boolean = valor.isBlank() ||
            (valor.all { it.isDigit() || it in "+()- " } && valor.count { it.isDigit() } in 10..15)
    }

    suspend fun excluirUsuarioLocal(usuario: UsuarioEntity) {
        usuarioDao.excluir(usuario)
    }
}
