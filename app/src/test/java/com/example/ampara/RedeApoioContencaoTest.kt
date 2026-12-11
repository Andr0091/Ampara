package com.example.ampara

import com.example.ampara.data.local.dao.RedeApoioDao
import com.example.ampara.data.local.entity.RedeApoioEntity
import com.example.ampara.data.repository.RedeApoioRepository
import com.example.ampara.data.repository.TokenPareamentoRepository
import com.example.ampara.model.ContencaoRedeApoio
import com.example.ampara.ui.components.MainDestination
import com.example.ampara.ui.navigation.AmparaRotas
import com.example.ampara.ui.navigation.rotaPrincipal
import kotlinx.coroutines.runBlocking
import org.junit.Assert.*
import org.junit.Test

class RedeApoioContencaoTest {
    private class DaoSentinela : RedeApoioDao {
        var chamadas = 0
        private fun indevido(): Nothing { chamadas++; error("DAO não deveria ser acessado") }
        override suspend fun inserir(rede: RedeApoioEntity) = indevido()
        override suspend fun buscarPorId(id: String): RedeApoioEntity? = indevido()
        override suspend fun buscarPorUsuario(usuarioId: String): List<RedeApoioEntity> = indevido()
        override suspend fun buscarPorCuidador(cuidadorId: String): List<RedeApoioEntity> = indevido()
        override suspend fun atualizar(rede: RedeApoioEntity) = indevido()
        override suspend fun excluir(rede: RedeApoioEntity) = indevido()
    }

    @Test fun nenhumaEntradaDoRepositorioConsultaOuFabricaVinculoLocal() = runBlocking {
        val dao = DaoSentinela()
        val repo = RedeApoioRepository(dao)
        val legado = RedeApoioEntity("legado", "A", "B", "cuidador_principal", "legado", "ATIVO", "2026")
        val entradas: List<suspend () -> Any?> = listOf(
            { repo.buscarPorId("legado") }, { repo.listarMembrosRedeLocal("A") }, { repo.listarPorCuidador("B") },
            { repo.adicionarMembroRedeLocal(legado) }, { repo.atualizarMembroRedeLocal(legado) },
            { repo.excluirMembroRedeLocal(legado) })
        for (entrada in entradas) {
            val erro = runCatching { entrada() }.exceptionOrNull()
            assertTrue(erro is IllegalStateException)
            assertEquals(ContencaoRedeApoio.mensagem, erro?.message)
        }
        assertEquals(0, dao.chamadas)
    }

    @Test fun pareamentoNaoGeraTokenNemRequerClienteSupabase() = runBlocking {
        val erro = runCatching { TokenPareamentoRepository().gerarTokenPareamento("A") }.exceptionOrNull()
        assertEquals(ContencaoRedeApoio.mensagem, erro?.message)
    }

    @Test fun cuidadorNaoRecebeDestinosDoAssistido() {
        assertEquals(AmparaRotas.HOME_APOIO, rotaPrincipal(true, MainDestination.HOME))
        assertEquals(AmparaRotas.REDE_APOIO, rotaPrincipal(true, MainDestination.PLANNER))
        assertEquals(AmparaRotas.REDE_APOIO, rotaPrincipal(true, MainDestination.ARA))
        assertEquals(AmparaRotas.PERFIL, rotaPrincipal(true, MainDestination.SETTINGS))
    }

    @Test fun assistidoMantemSeusDestinos() {
        assertEquals(AmparaRotas.HOME, rotaPrincipal(false, MainDestination.HOME))
        assertEquals(AmparaRotas.AGENDA, rotaPrincipal(false, MainDestination.PLANNER))
        assertEquals(AmparaRotas.CHAT_ARA, rotaPrincipal(false, MainDestination.ARA))
    }
}
