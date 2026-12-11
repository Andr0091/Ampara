package com.example.ampara

import com.example.ampara.data.local.dao.UsuarioDao
import com.example.ampara.data.local.entity.UsuarioEntity
import com.example.ampara.data.repository.UsuarioRepository
import kotlinx.coroutines.async
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.yield
import org.junit.Assert.*
import org.junit.Test

class IntegridadeUsuarioTest {
    private val original = UsuarioEntity(
        id = "id-existente", nome = "Nome", sobrenome = "Sobrenome",
        dataNascimento = "1950-01-01", telefone = "11999999999",
        email = "teste@gmail.com", senha = "senha-legada",
        perfilAcessibilidade = "padrao", tamanhoFonte = "MEDIO", altoContraste = false,
        biometriaHabilitada = true, modoAssistidoAtivo = true, onBoardingConcluido = false,
        criadoEm = "2026-01-01", atualizadoEm = "2026-01-01", excluidoEm = null, modoEscuro = true
    )

    @Test
    fun atualizacaoParteDoRegistroLidoEPreservaIdentidadeECredenciais() = runBlocking {
        val dao = UsuarioDaoEmMemoria(original)
        val atualizado = UsuarioRepository(dao).atualizarUsuarioNoOnboarding(original.id) {
            it.copy(nome = "Nome atualizado", onBoardingConcluido = true)
        }
        assertEquals(original.copy(nome = "Nome atualizado", onBoardingConcluido = true), atualizado)
        assertEquals(0, dao.insercoes)
        assertEquals(1, dao.atualizacoes)
    }

    @Test
    fun falhaOuAusenciaNaLeituraNaoCriaNemSubstituiUsuario() = runBlocking {
        val dao = UsuarioDaoEmMemoria(original)
        val repo = UsuarioRepository(dao)
        dao.falharLeitura = true
        assertTrue(runCatching { repo.atualizarUsuarioNoOnboarding(original.id) { it.copy(nome = "Outro") } }.isFailure)
        dao.falharLeitura = false
        assertTrue(runCatching { repo.atualizarUsuarioNoOnboarding("id-ausente") { it } }.isFailure)
        assertEquals(original, dao.registros[original.id])
        assertEquals(0, dao.insercoes)
        assertEquals(0, dao.atualizacoes)
    }

    @Test
    fun novaTentativaComMesmoIdNaoInsereNovamente() = runBlocking {
        val dao = UsuarioDaoEmMemoria()
        val repo = UsuarioRepository(dao)
        val primeira = repo.criarUsuarioLocal(original)
        assertTrue(com.example.ampara.seguranca.CredenciaisLocais.verificar(original.senha!!, primeira.senha))
        assertEquals(primeira, repo.criarUsuarioLocal(original))
        assertEquals(1, dao.insercoes)
        assertEquals(1, dao.registros.size)
    }

    @Test
    fun criacoesConcorrentesNaoSubstituemNemDuplicamIdentidade() = runBlocking {
        val dao = UsuarioDaoEmMemoria()
        val repo = UsuarioRepository(dao)
        val primeira = async { runCatching { repo.criarUsuarioLocal(original) } }
        val segunda = async { runCatching { repo.criarUsuarioLocal(original) } }
        val resultados = listOf(primeira.await(), segunda.await())
        assertTrue(resultados.any { it.isSuccess })
        assertEquals(1, dao.insercoes)
        assertEquals(1, dao.registros.size)
        assertTrue(com.example.ampara.seguranca.CredenciaisLocais.verificar(original.senha!!, dao.registros.getValue(original.id).senha))
    }

    @Test
    fun idExistenteComOutroConteudoOuAlteracaoDeSenhaSaoRejeitados() = runBlocking {
        val dao = UsuarioDaoEmMemoria(original)
        val repo = UsuarioRepository(dao)
        assertTrue(runCatching { repo.criarUsuarioLocal(original.copy(senha = null)) }.isFailure)
        assertTrue(runCatching { repo.atualizarUsuarioNoOnboarding(original.id) { it.copy(senha = null) } }.isFailure)
        assertTrue(runCatching { repo.atualizarUsuarioNoOnboarding(original.id) { it.copy(id = "outro-id") } }.isFailure)
        assertEquals(original, dao.registros[original.id])
        assertEquals(0, dao.insercoes)
        assertEquals(0, dao.atualizacoes)
    }

    @Test
    fun erroDeGravacaoPermiteTentarNovamenteSemApagarRegistro() = runBlocking {
        val dao = UsuarioDaoEmMemoria(original)
        val repo = UsuarioRepository(dao)
        dao.falharGravacao = true
        assertTrue(runCatching { repo.atualizarUsuarioNoOnboarding(original.id) { it.copy(nome = "Novo") } }.isFailure)
        assertEquals(original, dao.registros[original.id])
        dao.falharGravacao = false
        assertEquals("Novo", repo.atualizarUsuarioNoOnboarding(original.id) { it.copy(nome = "Novo") }.nome)
        assertEquals(1, dao.registros.size)
    }

    @Test
    fun dadosPessoaisPreservamCredenciaisPreferenciasEOutrasContas() = runBlocking {
        val outra = original.copy(id = "outra-conta", nome = "Outra")
        val dao = UsuarioDaoEmMemoria(original, outra)
        val salvo = UsuarioRepository(dao).atualizarDadosPessoais(original.id, " Novo ", " Silva ", original.telefone)
        assertEquals(original.copy(nome = "Novo", sobrenome = "Silva", atualizadoEm = salvo.atualizadoEm), salvo)
        assertEquals(outra, dao.registros[outra.id])
        assertEquals(0, dao.insercoes)
        assertTrue(runCatching {
            UsuarioRepository(dao).atualizarDadosPessoais(original.id, "Novo", "Silva", "21999999999")
        }.isFailure)
    }

    @Test
    fun dadosPessoaisValidamCamposEConfirmamGravacao() = runBlocking {
        val local = original.copy(senha = null, email = null)
        val dao = UsuarioDaoEmMemoria(local)
        val repo = UsuarioRepository(dao)
        assertTrue(runCatching { repo.atualizarDadosPessoais(local.id, " ", "", null) }.isFailure)
        assertTrue(runCatching { repo.atualizarDadosPessoais(local.id, "Nome", "", "abc") }.isFailure)
        dao.falharGravacao = true
        assertTrue(runCatching { repo.atualizarDadosPessoais(local.id, "Novo", "", "21999999999") }.isFailure)
        assertEquals(local, dao.registros[local.id])
        dao.falharGravacao = false
        val salvo = repo.atualizarDadosPessoais(local.id, "Novo", "", "21999999999")
        assertEquals(salvo, repo.buscarUsuario(local.id))
        assertNull(salvo.email)
        assertEquals("21999999999", salvo.telefone)
    }

    private class UsuarioDaoEmMemoria(vararg usuarios: UsuarioEntity) : UsuarioDao {
        val registros = usuarios.associateBy { it.id }.toMutableMap()
        var insercoes = 0
        var atualizacoes = 0
        var falharLeitura = false
        var falharGravacao = false

        override suspend fun inserir(usuario: UsuarioEntity) {
            error("INSERT OR REPLACE não deve ser utilizado nestes fluxos")
        }

        override suspend fun inserirNovo(usuario: UsuarioEntity) {
            yield()
            check(!falharGravacao) { "Falha de gravação controlada" }
            // INSERT com PK/ABORT é atômico no SQLite; o HashMap do dublê também deve ser.
            synchronized(registros) {
                check(usuario.id !in registros) { "Conflito de chave primária" }
                registros[usuario.id] = usuario
                insercoes++
            }
        }

        override suspend fun buscarCandidatosEmail(email: String): List<UsuarioEntity> =
            registros.values.filter { it.email?.trim()?.lowercase(java.util.Locale.ROOT) == email }
        override fun observarPorId(id: String): kotlinx.coroutines.flow.Flow<UsuarioEntity?> =
            kotlinx.coroutines.flow.flow { emit(buscarPorId(id)) }
        override suspend fun buscarPorId(id: String): UsuarioEntity? {
            check(!falharLeitura) { "Falha de leitura controlada" }
            return registros[id]
        }


        override suspend fun atualizar(usuario: UsuarioEntity): Int {
            check(!falharGravacao) { "Falha de gravação controlada" }
            if (usuario.id !in registros) return 0
            registros[usuario.id] = usuario
            atualizacoes++
            return 1
        }

        override suspend fun excluir(usuario: UsuarioEntity) { registros.remove(usuario.id) }
    }
}
