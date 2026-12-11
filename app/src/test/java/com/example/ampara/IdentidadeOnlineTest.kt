package com.example.ampara

import com.example.ampara.data.local.dao.UsuarioDao
import com.example.ampara.data.local.entity.UsuarioEntity
import com.example.ampara.data.remote.*
import com.example.ampara.data.repository.IdentidadeOnlineRepository
import com.example.ampara.data.repository.UsuarioRepository
import kotlinx.coroutines.async
import kotlinx.coroutines.runBlocking
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.boolean
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import org.junit.Assert.*
import org.junit.Test

class IdentidadeOnlineTest {
    private val a = usuario("local-a", "Pessoa de teste A")
    private val b = usuario("local-b", "Pessoa de teste B")
    private val storage = Memoria()
    private val backend = Backend(storage)
    private val dao = Usuarios(a, b)
    private fun repo() = IdentidadeOnlineRepository(backend, storage, UsuarioRepository(dao))

    @Test fun somenteLocalNaoInicializaServicoNemModificaRoom() = runBlocking {
        assertTrue(repo().registrarSomenteLocal(a.id))
        assertTrue(storage.ler().decisoes[a.id]!!.startsWith("LOCAL:"))
        assertEquals(0, backend.restauracoes)
        assertEquals(0, backend.criacoes)
        assertEquals(listOf(a, b), dao.usuarios.values.toList())
    }

    @Test fun autorizacaoCriaPerfilMinimoComNomeRealEPapelExplicito() = runBlocking {
        val resultado = repo().conectar(a.id, true, "cuidador")
        assertTrue(resultado.confirmado)
        assertEquals("remoto-teste", resultado.remotoId)
        assertEquals(CriacaoPerfilRemoto("remoto-teste", a.id, a.nome, "cuidador", true), backend.enviado)
        assertEquals(a.id, storage.ler().donoLocal)
        assertEquals("remoto-teste", storage.ler().vinculos[a.id])
        assertEquals(a, dao.usuarios[a.id])
    }

    @Test fun payloadEnviaConclusaoMesmoComSerializadorPadraoDoSdk() {
        val perfil = CriacaoPerfilRemoto("remoto-teste", a.id, a.nome, "assistido", true)
        val json = Json { ignoreUnknownKeys = true }
        val campos = json.parseToJsonElement(json.encodeToString(perfil)).jsonObject
        assertEquals(setOf("id", "id_local", "nome", "papel", "onboarding_concluido"), campos.keys)
        assertTrue(campos.getValue("onboarding_concluido").jsonPrimitive.boolean)
        assertEquals(a.id, campos.getValue("id_local").jsonPrimitive.content)
        assertEquals(a.nome, campos.getValue("nome").jsonPrimitive.content)
    }

    @Test fun semAutorizacaoNaoHaCriacaoOuTransmissao() = runBlocking {
        assertFalse(repo().conectar(a.id, false, "assistido").confirmado)
        assertEquals(0, backend.restauracoes)
        assertEquals(0, backend.criacoes)
        assertNull(backend.enviado)
    }

    @Test fun falhaAntesDoAuthPermiteNovaTentativaSemDuplicar() = runBlocking {
        backend.falharRestauracao = true
        assertFalse(repo().conectar(a.id, true, "assistido").confirmado)
        assertFalse(storage.ler().criacaoPendente)
        assertEquals(0, backend.criacoes)
        backend.falharRestauracao = false
        assertTrue(repo().conectar(a.id, true, "assistido").confirmado)
        assertEquals(1, backend.criacoes)
    }

    @Test fun falhaAposAuthReutilizaSessaoParaCompletarPerfil() = runBlocking {
        backend.falharPerfil = true
        assertFalse(repo().conectar(a.id, true, "assistido").confirmado)
        assertNotNull(backend.identidade)
        assertTrue(storage.ler().criacaoPendente)
        backend.falharPerfil = false
        assertTrue(repo().conectar(a.id, true, "assistido").confirmado)
        assertEquals(1, backend.criacoes)
        assertEquals(1, backend.perfis.size)
    }

    @Test fun restauracaoConfirmaVinculoSemNovaCriacao() = runBlocking {
        assertTrue(repo().conectar(a.id, true, "assistido").confirmado)
        assertTrue(repo().verificar(a.id).confirmado)
        assertEquals(1, backend.criacoes)
        assertEquals(1, backend.insercoes)
    }

    @Test fun repeticaoConcorrenteNaoDuplicaIdentidade() = runBlocking {
        val r = repo()
        val primeira = async { r.conectar(a.id, true, "assistido") }
        val segunda = async { r.conectar(a.id, true, "assistido") }
        assertTrue(primeira.await().confirmado)
        assertTrue(segunda.await().confirmado)
        assertEquals(1, backend.criacoes)
        assertEquals(1, backend.insercoes)
    }

    @Test fun trocaParaBNaoUsaSessaoDeAParaLerOuGravarPerfilDeB() = runBlocking {
        assertTrue(repo().conectar(a.id, true, "assistido").confirmado)
        val consultas = backend.consultas
        val restauracoes = backend.restauracoes
        assertFalse(repo().conectar(b.id, true, "cuidador").confirmado)
        assertFalse(repo().verificar(b.id).confirmado)
        assertEquals(consultas, backend.consultas)
        assertEquals(restauracoes, backend.restauracoes)
        assertEquals(a.id, backend.enviado!!.idLocal)
        assertEquals(1, backend.criacoes)
        assertEquals(b, dao.usuarios[b.id])
    }

    @Test fun semConfiguracaoMantemUsoLocal() = runBlocking {
        backend.configurado = false
        assertFalse(repo().conectar(a.id, true, "assistido").confirmado)
        assertEquals(0, backend.restauracoes)
        assertEquals(0, backend.criacoes)
        assertEquals(a, dao.usuarios[a.id])
    }

    @Test fun semInternetNaoIniciaAuth() = runBlocking {
        backend.internet = false
        assertFalse(repo().conectar(a.id, true, "assistido").confirmado)
        assertEquals(0, backend.criacoes)
        assertFalse(storage.ler().criacaoPendente)
    }

    @Test fun contaLocalAusenteOuIncompletaNaoCriaIdentidade() = runBlocking {
        assertFalse(repo().conectar("ausente", true, "assistido").confirmado)
        dao.usuarios[a.id] = a.copy(onBoardingConcluido = false)
        assertFalse(repo().conectar(a.id, true, "assistido").confirmado)
        assertEquals(0, backend.criacoes)
        assertEquals(0, backend.restauracoes)
    }

    @Test fun respostaAuthPerdidaSemSessaoNaoPermiteOutraCriacao() = runBlocking {
        backend.falharAuthSemResposta = true
        val falha = repo().conectar(a.id, true, "assistido")
        assertFalse(falha.confirmado)
        assertFalse(falha.mensagem.contains("segredo-na-excecao"))
        assertTrue(storage.ler().criacaoPendente)
        backend.falharAuthSemResposta = false
        assertFalse(repo().conectar(a.id, true, "assistido").confirmado)
        assertEquals(1, backend.criacoes)
    }

    @Test fun perfilDeOutroLocalNaoPodeSerReassociado() = runBlocking {
        backend.identidade = IdentidadeAutenticada("remoto-antigo", true)
        backend.perfis["remoto-antigo"] = PerfilIdentidadeRemota("remoto-antigo", b.id)
        assertFalse(repo().conectar(a.id, true, "assistido").confirmado)
        assertEquals(0, backend.insercoes)
        assertEquals(0, backend.criacoes)
        assertEquals(b.id, backend.perfis["remoto-antigo"]!!.idLocal)
    }

    @Test fun perdaDeSessaoVinculadaNaoCriaSubstituta() = runBlocking {
        assertTrue(repo().conectar(a.id, true, "assistido").confirmado)
        backend.identidade = null
        assertFalse(repo().conectar(a.id, true, "assistido").confirmado)
        assertEquals(1, backend.criacoes)
    }

    @Test fun papelInvalidoNaoPodeSerInferidoDoNome() = runBlocking {
        assertFalse(repo().conectar(a.id, true, "").confirmado)
        assertEquals(0, backend.criacoes)
        assertNull(backend.enviado)
    }

    @Test fun configuracaoRecusaSegredosETransporteInseguro() {
        assertFalse(configuracaoSupabaseValida("", ""))
        assertFalse(configuracaoSupabaseValida("https://teste.supabase.co", "sb_secret_teste"))
        assertFalse(configuracaoSupabaseValida("http://teste.supabase.co", "sb_publishable_teste"))
        assertTrue(configuracaoSupabaseValida("https://teste.supabase.co", "sb_publishable_teste"))
    }

    private var ativa: String? = a.id
    private fun motor(): com.example.ampara.sincronizacao.MotorIdentidade {
        dao.usuarios[a.id] = dao.usuarios.getValue(a.id).copy(papelLocal = "ASSISTIDO")
        return com.example.ampara.sincronizacao.MotorIdentidade(storage, UsuarioRepository(dao), repo()) { ativa }
    }
    @Test fun filaOfflineSobreviveNovaInstanciaERetryNaoDuplica() = runBlocking {
        backend.internet = false
        val m = motor(); m.autorizar(a.id, "assistido")
        assertFalse(m.executar(a.id)); assertEquals(0, backend.criacoes)
        assertEquals("PENDENTE", storage.ler().pedidos[a.id]?.estado)
        backend.internet = true
        val reiniciado = motor()
        assertTrue(reiniciado.executar(a.id)); assertTrue(reiniciado.executar(a.id))
        assertEquals(1, backend.criacoes); assertEquals(1, backend.insercoes)
        assertEquals("CONCLUIDO", storage.ler().pedidos[a.id]?.estado)
    }
    @Test fun filaDeANaoEnviaQuandoBAtiva() = runBlocking {
        val m=motor();m.autorizar(a.id,"assistido");ativa=b.id
        assertTrue(m.executar(a.id));assertEquals(0,backend.restauracoes)
        assertEquals("AGUARDANDO_CONTA",storage.ler().pedidos[a.id]?.estado)
        ativa=a.id;assertTrue(m.executar(a.id));assertEquals(1,backend.criacoes)
    }
    @Test fun filaRecuperaPerfilAposFalhaParcialSemNovaAuth() = runBlocking {
        val m=motor();m.autorizar(a.id,"assistido");backend.falharPerfil=true
        assertFalse(m.executar(a.id));backend.falharPerfil=false
        assertTrue(motor().executar(a.id));assertEquals(1,backend.criacoes)
        assertEquals(1,backend.insercoes)
    }
    @Test fun respostaAuthIncertaBloqueiaRetryDuplicador() = runBlocking {
        val m=motor();m.autorizar(a.id,"assistido");backend.falharAuthSemResposta=true
        assertFalse(m.executar(a.id));backend.falharAuthSemResposta=false
        assertTrue(m.executar(a.id));assertEquals(1,backend.criacoes)
        assertEquals("AUTENTICACAO",storage.ler().pedidos[a.id]?.estado)
    }
    @Test fun alteracaoPosteriorDoNomeNaoGeraUpdateProibido() = runBlocking {
        val m=motor();m.autorizar(a.id,"assistido");assertTrue(m.executar(a.id))
        dao.usuarios[a.id]=dao.usuarios.getValue(a.id).copy(nome="Nome local alterado")
        m.verificarAlteracaoLocal(a.id)
        assertEquals("BLOQUEADO",storage.ler().pedidos[a.id]?.estado)
        assertEquals(1,backend.insercoes)
    }
    @Test fun oitoFalhasLimitamRetriesSemApagarPedido() = runBlocking {
        val m=motor();m.autorizar(a.id,"assistido");backend.internet=false
        repeat(7){assertFalse(m.executar(a.id))};assertTrue(m.executar(a.id))
        assertEquals("ERRO",storage.ler().pedidos[a.id]?.estado)
        assertEquals(8,storage.ler().pedidos[a.id]?.tentativas)
    }

    @Test fun somenteLocalSuspendeFilaAtomicamenteSemApagarIdentidade() = runBlocking {
        val m=motor();m.autorizar(a.id,"assistido")
        assertTrue(m.suspender(a.id));assertTrue(m.executar(a.id))
        assertEquals("SUSPENSO_LOCAL",storage.ler().pedidos[a.id]?.estado)
        assertTrue(storage.ler().decisoes[a.id]!!.startsWith("LOCAL:"))
        assertEquals(0,backend.criacoes)
    }
    @Test fun falhaAoPersistirFilaNaoDisparaAuthNemMostraPedidoConfirmado() = runBlocking {
        val m=motor();storage.falharEscrita=true
        assertTrue(runCatching{m.autorizar(a.id,"assistido")}.isFailure)
        assertTrue(storage.ler().pedidos.isEmpty());assertEquals(0,backend.criacoes)
    }
    @Test fun respostaPerdidaDepoisDoInsertConfirmaPorReleitura() = runBlocking {
        val m=motor();m.autorizar(a.id,"assistido");backend.falharAposInserir=true
        assertTrue(m.executar(a.id));assertTrue(m.executar(a.id))
        assertEquals(1,backend.insercoes);assertEquals(1,backend.criacoes)
    }
    @Test fun trocaDeContaDuranteRestauracaoInterrompeAntesDoEnvio() = runBlocking {
        val m=motor();m.autorizar(a.id,"assistido");backend.aposRestaurar={ativa=b.id}
        assertTrue(m.executar(a.id));assertEquals(0,backend.criacoes)
        assertEquals("AGUARDANDO_CONTA",storage.ler().pedidos[a.id]?.estado)
    }
    @Test fun politicaHttpDistingueAutenticacaoProibicaoELimitesTemporarios() {
        val politica=mapOf(401 to CodigoIdentidade.AUTENTICACAO,403 to CodigoIdentidade.BLOQUEADO,
            409 to CodigoIdentidade.BLOQUEADO,408 to CodigoIdentidade.RETENTAR,429 to CodigoIdentidade.RETENTAR,
            500 to CodigoIdentidade.RETENTAR,503 to CodigoIdentidade.RETENTAR)
        politica.forEach{(http,esperado)->assertEquals(esperado,com.example.ampara.data.repository.classificarFalhaIdentidade(http))}
    }
    @Test fun pedidoPreservaRevisaoEstadoETentativasNaSerializacao() = runBlocking {
        val m=motor();m.autorizar(a.id,"assistido");backend.internet=false;m.executar(a.id)
        val json=Json.encodeToString(storage.ler())
        assertEquals(storage.ler(),Json.decodeFromString<RegistroIdentidadeOnline>(json))
    }

    @Test fun cadastroSomenteLocalGravaDecisaoSemAutorizarNemEnviar() = runBlocking {
        val m=motor();m.manterDecisaoCadastro(a.id)
        assertTrue(storage.ler().decisoes.getValue(a.id).startsWith("LOCAL:"))
        assertTrue(storage.ler().pedidos.isEmpty());assertEquals(0,backend.restauracoes)
    }
    @Test fun onboardingSemNovaAdesaoPreservaPedidoAutorizadoAnterior() = runBlocking {
        val m=motor();m.autorizar(a.id,"assistido")
        val antes=storage.ler();m.manterDecisaoCadastro(a.id)
        assertEquals(antes,storage.ler());assertEquals(0,backend.criacoes)
        assertTrue(motor().executar(a.id));assertEquals(1,backend.insercoes)
    }
    @Test fun decisaoDoCadastroNaoPodeSerGravadaParaOutraConta() = runBlocking {
        val m=motor();ativa=b.id
        assertTrue(runCatching { m.manterDecisaoCadastro(a.id) }.isFailure)
        assertTrue(storage.ler().decisoes.isEmpty());assertEquals(0,backend.criacoes)
    }
    @Test fun cadastroPreservaDecisaoEVinculoConcluidosSemNovoPedido() = runBlocking {
        val m=motor();m.autorizar(a.id,"assistido");assertTrue(m.executar(a.id))
        val antes=storage.ler();m.manterDecisaoCadastro(a.id)
        assertEquals(antes,storage.ler());assertEquals(1,backend.criacoes)
    }

    @Test fun cadastroDeBPreservaIdentidadeDeAEPersisteBloqueioSemTransmitir() = runBlocking {
        val m=motor();m.autorizar(a.id,"assistido");assertTrue(m.executar(a.id))
        val remoto=storage.ler().remotoId;val vinculos=storage.ler().vinculos
        dao.usuarios[b.id]=b.copy(papelLocal="CUIDADOR");ativa=b.id
        m.autorizar(b.id,"cuidador")
        assertEquals("BLOQUEADO",storage.ler().pedidos[b.id]?.estado)
        assertTrue(m.executar(b.id));assertEquals(1,backend.criacoes)
        assertEquals(remoto,storage.ler().remotoId);assertEquals(vinculos,storage.ler().vinculos)
    }

    @Test fun decisaoDoCadastroNaoEsperaRespostaRemotaDeOutraConta() = runBlocking {
        val m=motor();m.autorizar(a.id,"assistido")
        val entrou=kotlinx.coroutines.CompletableDeferred<Unit>()
        val liberar=kotlinx.coroutines.CompletableDeferred<Unit>()
        backend.aguardarRestauracao={entrou.complete(Unit);liberar.await()}
        val envio=async { m.executar(a.id) }
        entrou.await();ativa=b.id
        try {
            kotlinx.coroutines.withTimeout(500) { m.manterDecisaoCadastro(b.id) }
            assertTrue(storage.ler().decisoes.getValue(b.id).startsWith("LOCAL:"))
            assertFalse(envio.isCompleted)
        } finally { liberar.complete(Unit);envio.await() }
    }

    @Test fun respostaTardiaNaoRetomaPedidoSuspensoNemCriaAuthAposSuspensao() = runBlocking {
        val m=motor();m.autorizar(a.id,"assistido")
        val entrou=kotlinx.coroutines.CompletableDeferred<Unit>()
        val liberar=kotlinx.coroutines.CompletableDeferred<Unit>()
        backend.aguardarRestauracao={entrou.complete(Unit);liberar.await()}
        val envio=async { m.executar(a.id) };entrou.await()
        try {
            kotlinx.coroutines.withTimeout(500) { assertTrue(m.suspender(a.id)) }
        } finally { liberar.complete(Unit);envio.await() }
        assertEquals("SUSPENSO_LOCAL",storage.ler().pedidos[a.id]?.estado)
        assertEquals(0,backend.criacoes);assertEquals(0,backend.insercoes)
    }

    private class Memoria : PersistenciaIdentidadeOnline {
        private var registro = RegistroIdentidadeOnline()
        var falharEscrita=false
        override fun ler() = registro
        override fun alterar(transformar: (RegistroIdentidadeOnline) -> RegistroIdentidadeOnline) { check(!falharEscrita); registro = transformar(registro) }
    }

    private class Backend(private val storage: Memoria) : ServicoIdentidadeOnline {
        override var configurado = true
        var internet = true
        var falharRestauracao = false
        var falharAuthSemResposta = false
        var falharPerfil = false
        var falharAposInserir=false
        var aposRestaurar:(()->Unit)?=null
        var aguardarRestauracao:(suspend ()->Unit)?=null
        var identidade: IdentidadeAutenticada? = null
        val perfis = mutableMapOf<String, PerfilIdentidadeRemota>()
        var enviado: CriacaoPerfilRemoto? = null
        var criacoes = 0
        var insercoes = 0
        var restauracoes = 0
        var consultas = 0
        override fun temInternet() = internet
        override suspend fun restaurar(): IdentidadeAutenticada? {
            restauracoes++
            check(!falharRestauracao) { "Falha controlada antes do Auth" }
            aguardarRestauracao?.invoke()
            aposRestaurar?.invoke()
            return identidade
        }
        override suspend fun criarAnonima(): IdentidadeAutenticada {
            criacoes++
            check(!falharAuthSemResposta) { "segredo-na-excecao" }
            return IdentidadeAutenticada("remoto-teste", true).also {
                identidade = it
                storage.alterar { registro -> registro.copy(remotoId = it.id) }
            }
        }
        override suspend fun buscarPerfil(idRemoto: String): PerfilIdentidadeRemota? {
            consultas++
            return perfis[idRemoto]
        }
        override suspend fun inserirPerfil(perfil: CriacaoPerfilRemoto) {
            check(!falharPerfil) { "Falha controlada de perfil" }
            check(perfil.id !in perfis)
            insercoes++
            enviado = perfil
            perfis[perfil.id] = PerfilIdentidadeRemota(perfil.id, perfil.idLocal)
            if(falharAposInserir) throw java.io.IOException("Resposta perdida controlada")
        }
    }

    private class Usuarios(vararg registros: UsuarioEntity) : UsuarioDao {
        val usuarios = registros.associateBy { it.id }.toMutableMap()
        override suspend fun buscarCandidatosEmail(email: String): List<UsuarioEntity> =
            usuarios.values.filter { it.email?.trim()?.lowercase(java.util.Locale.ROOT) == email }
        override fun observarPorId(id: String): kotlinx.coroutines.flow.Flow<UsuarioEntity?> =
            kotlinx.coroutines.flow.flow { emit(buscarPorId(id)) }
        override suspend fun buscarPorId(id: String) = usuarios[id]
        override suspend fun inserir(usuario: UsuarioEntity) { error("A integração online não deve gravar no Room") }
        override suspend fun inserirNovo(usuario: UsuarioEntity) { error("A integração online não deve gravar no Room") }
        override suspend fun atualizar(usuario: UsuarioEntity): Int = error("A integração online não deve gravar no Room")
        override suspend fun excluir(usuario: UsuarioEntity) { error("A integração online não deve excluir do Room") }
    }

    private fun usuario(id: String, nome: String) = UsuarioEntity(
        id, nome, "", null, null, perfilAcessibilidade = "padrao", tamanhoFonte = "MEDIO",
        altoContraste = false, biometriaHabilitada = false, modoAssistidoAtivo = true,
        onBoardingConcluido = true, criadoEm = "2026-01-01", atualizadoEm = "2026-01-01", excluidoEm = null
    )
}
