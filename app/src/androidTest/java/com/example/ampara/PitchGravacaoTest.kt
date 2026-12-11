package com.example.ampara

import android.os.SystemClock
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createEmptyComposeRule
import androidx.test.core.app.ActivityScenario
import androidx.test.espresso.Espresso
import androidx.test.platform.app.InstrumentationRegistry
import dagger.hilt.android.EntryPointAccessors
import kotlinx.coroutines.runBlocking
import org.json.JSONArray
import org.json.JSONObject
import org.junit.Rule
import org.junit.Test
import java.io.File
import java.util.UUID

/** Captação somente pela MainActivity. Nenhuma criação/edição de registro por DAO. */
class PitchGravacaoTest {
    @get:Rule val compose=createEmptyComposeRule()
    private val instrumentacao get()=InstrumentationRegistry.getInstrumentation()
    private val run=InstrumentationRegistry.getArguments().getString("pitchRun") ?: "pitch-20261019-"+System.currentTimeMillis()
    private val remoto="/sdcard/Movies/$run"
    private var inicio=0L
    private var eventos=JSONArray()
    private var redesenho:ActivityScenario<MainActivity>?=null
    private val resumo=JSONObject().put("diretorio",remoto).put("clipes",JSONArray())
    private fun gravador(acao:String,nome:String) {
        val base=instrumentacao.targetContext.getExternalFilesDir(null)!!
        File(base,"pitch-step.json").writeText(JSONObject().put("run",run).put("acao",acao).put("nome",nome).toString())
        val ack=File(base,"pitch-ack.txt")
        val limite=SystemClock.elapsedRealtime()+45_000
        while(!ack.exists() || ack.readText()!= "$run:$acao:$nome") {
            check(SystemClock.elapsedRealtime()<limite) { "Controlador screenrecord não respondeu." }
            Thread.sleep(150)
        }
    }
    private fun pausa(ms:Long=1000) {
        compose.waitForIdle()
        if(redesenho==null) Thread.sleep(ms) else {
            val fim=SystemClock.elapsedRealtime()+ms
            while(SystemClock.elapsedRealtime()<fim) {
                redesenho?.onActivity { it.window.decorView.invalidate() }
                Thread.sleep(100)
            }
        }
    }
    private fun marcar(nome:String) { eventos.put(JSONObject().put("evento",nome).put("s",(SystemClock.elapsedRealtime()-inicio)/1000.0)) }
    private fun esperar(texto:String) = compose.waitUntil(35_000) {
        compose.onAllNodesWithText(texto).fetchSemanticsNodes().isNotEmpty()
    }
    private fun tocar(texto:String) {
        esperar(texto)
        val no=compose.onAllNodesWithText(texto).onLast()
        if(runCatching { no.assertIsDisplayed() }.isFailure) no.performScrollTo()
        pausa(300);no.performClick();pausa(650)
    }
    private fun voltar() { compose.onNodeWithContentDescription("Voltar").performClick();pausa(700) }
    private fun campo(label:String,valor:String) {
        val no=compose.onNodeWithText(label)
        if(runCatching { no.assertIsDisplayed() }.isFailure) no.performScrollTo()
        no.performTextReplacement(valor);pausa(450)
    }
    private fun fecharTeclado() { Espresso.closeSoftKeyboard();pausa(500) }
    private fun guardar() {
        val f=File(instrumentacao.targetContext.getExternalFilesDir(null),"pitch-gravacao.json")
        f.writeText(resumo.toString(2))
    }
    private fun gravar(nome:String,bloco:()->Unit) {
        gravador("start",nome)
        inicio=SystemClock.elapsedRealtime();eventos=JSONArray()
        var sucesso=false
        try { pausa(1200);marcar("inicio");bloco();pausa(1500);marcar("fim");sucesso=true }
        finally {
            gravador("stop",nome)
            (resumo.getJSONArray("clipes")).put(JSONObject().put("arquivo","$nome.mp4").put("concluido",sucesso).put("eventos",eventos))
            guardar()
        }
    }
    private fun criarLembrete(nome:String,hora:String) {
        compose.onNodeWithContentDescription("Criar lembrete").performClick();pausa()
        if(nome=="Alongamento leve") tocar("Compromisso")
        compose.onAllNodes(hasSetTextAction())[0].performTextReplacement(nome);pausa(600)
        compose.onNodeWithTag("lembrete-horario").performScrollTo().performTextReplacement(hora)
        fecharTeclado();marcar("formulario_preenchido")
        tocar("Salvar lembrete");esperar(nome);pausa(1000);marcar("lembrete_salvo")
    }
    @Test fun retomarConfiguracoesDaFixtureJaCriada():Unit=runBlocking {
        check(InstrumentationRegistry.getArguments().getString("avdIsolado")=="Ampara_Integrada35")
        val ctx=instrumentacao.targetContext
        val c=EntryPointAccessors.fromApplication(ctx,ComponentesTesteAlarmes::class.java)
        val original=c.sessao().usuarioIdAtual;val modo=c.sessao().modoApoiadorAtivo
        // Retoma somente a fixture criada pela UI na primeira captação; não demonstra login.
        val id=c.banco().openHelper.readableDatabase.query(
            "SELECT id FROM usuarios WHERE nome=? AND criadoEm LIKE ? AND senha IS NULL AND onBoardingConcluido=1 ORDER BY criadoEm DESC LIMIT 1",
            arrayOf("Ana Demonstração","2026-10-19%")
        ).use { check(it.moveToFirst());it.getString(0) }
        val antes=checkNotNull(c.banco().usuarioDao().buscarPorId(id))
        try {
            c.sessao().usuarioIdAtual=id;c.sessao().modoApoiadorAtivo=false
            ActivityScenario.launch(MainActivity::class.java).use { scenario ->
                redesenho=scenario
                compose.waitUntil(35_000){compose.onAllNodesWithTag("home-agenda").fetchSemanticsNodes().isNotEmpty()}
                gravar("04-configuracoes") {
                    tocar("Ajustes");esperar("Dados Pessoais");pausa(1200);marcar("ajustes")
                    tocar("Dados Pessoais");esperar("Salvar alterações");pausa(1800);marcar("dados_pessoais")
                    voltar();esperar("Acessibilidade");pausa(1800);marcar("retorno_ajustes")
                }
                redesenho=null
            }
            check(c.banco().usuarioDao().buscarPorId(id)==antes)
            resumo.put("dados_da_fixture_inalterados",true)
        } finally {
            redesenho=null
            c.sessao().usuarioIdAtual=original;c.sessao().modoApoiadorAtivo=modo
            check(ctx.getSharedPreferences("ampara_sessao_prefs",0).edit().commit())
            c.alarmes().reconciliar();resumo.put("sessao_original_restaurada",true);guardar()
        }
    }
    @Test fun gravarFluxosLocaisReais():Unit=runBlocking {
        check(InstrumentationRegistry.getArguments().getString("avdIsolado")=="Ampara_Integrada35")
        val ctx=instrumentacao.targetContext
        val c=EntryPointAccessors.fromApplication(ctx,ComponentesTesteAlarmes::class.java)
        val sessaoOriginal=c.sessao().usuarioIdAtual
        val modoOriginal=c.sessao().modoApoiadorAtivo
        var scenario:ActivityScenario<MainActivity>?=null
        try {
            scenario=ActivityScenario.launch(MainActivity::class.java)
            if(sessaoOriginal!=null) {
                compose.waitUntil(35_000) {
                    compose.onAllNodesWithContentDescription("Perfil").fetchSemanticsNodes().isNotEmpty() ||
                    compose.onAllNodesWithContentDescription("Perfil / Configurações").fetchSemanticsNodes().isNotEmpty() ||
                    compose.onAllNodesWithText("Entrar ou criar conta").fetchSemanticsNodes().isNotEmpty()
                }
                if(compose.onAllNodesWithText("Entrar ou criar conta").fetchSemanticsNodes().isEmpty()) {
                    val desc=if(compose.onAllNodesWithContentDescription("Perfil").fetchSemanticsNodes().isNotEmpty()) "Perfil" else "Perfil / Configurações"
                    compose.onNodeWithContentDescription(desc).performClick();tocar("Sair da conta")
                }
            }
            esperar("Entrar ou criar conta")
            tocar("Entrar ou criar conta");esperar("Bem-vindo de volta")
            val senha="Pitch-"+UUID.randomUUID().toString()
            val email="pitch."+UUID.randomUUID().toString().take(12)+"@example.invalid"
            gravar("07-cadastro") {
                tocar("Criar conta");marcar("formulario")
                campo("Nome","Helena");campo("Sobrenome","Demonstração");campo("E-mail",email)
                campo("Senha",senha);campo("Confirmar senha",senha);fecharTeclado();marcar("credenciais_preenchidas")
                // Senha nunca revelada e nunca escrita nas evidências.
                tocar("Termos de Uso e Política de Privacidade");esperar("1. Aceitação dos Termos");pausa();marcar("termos")
                voltar()
                compose.onNode(isToggleable()).performScrollTo().assertIsOff().performClick();pausa(500);marcar("aceite")
                tocar("Criar conta");esperar("Personalize sua experiência");marcar("cadastro_persistido")
                tocar("Agora não")
                compose.waitUntil(35_000){compose.onAllNodesWithTag("home-agenda").fetchSemanticsNodes().isNotEmpty()}
            }
            val a=checkNotNull(c.sessao().usuarioIdAtual)
            val usuarioA=checkNotNull(c.banco().usuarioDao().buscarPorId(a))
            check(usuarioA.email==email && usuarioA.senha!=senha && !usuarioA.senha.isNullOrBlank())
            check(c.banco().consentimentoDao().buscarPorUsuario(a).any { it.aceito })
            resumo.put("cadastro_ui_persistido",true).put("senha_protegida",true).put("termos_aceitos",true);guardar()
            // Preparação pela UI, não pelo banco: Home com um lembrete persistido.
            tocar("Agenda");criarLembrete("Alongamento leve","15:30");tocar("Início")
            scenario?.close();scenario=null
            gravar("01-home") {
                scenario=ActivityScenario.launch(MainActivity::class.java)
                compose.waitUntil(35_000){compose.onAllNodesWithTag("home-agenda").fetchSemanticsNodes().isNotEmpty()}
                esperar("Alongamento leve");pausa(2500);marcar("home_carregada")
                tocar("Histórico");esperar("Histórico de lembretes");pausa(900)
                tocar("Início");esperar("Alongamento leve");marcar("retorno_home")
            }
            gravar("02-criar-lembrete") {
                tocar("Agenda");marcar("agenda")
                criarLembrete("Tomar medicamento","14:00")
                check(runBlocking { c.banco().lembreteDao().buscarPorUsuario(a).any {it.nome=="Tomar medicamento" && it.horario=="14:00"} })
            }
            gravar("03-historico") {
                esperar("Tomar medicamento");pausa(1000)
                compose.onNodeWithContentDescription("Confirmar Tomar medicamento").performClick()
                esperar("Concluído");pausa(1200);marcar("confirmado")
                tocar("Histórico de lembretes");esperar("Tomar medicamento");pausa(2000);marcar("historico")
                check(runBlocking { c.banco().checkinLembreteDao().buscarPorUsuario(a).any {it.nomeLembrete=="Tomar medicamento" && it.dataHoraConfirmacao!=null} })
            }
            resumo.put("lembretes_criados_pela_ui",true).put("confirmacao_real_no_room",true);guardar()
            gravar("04-configuracoes") {
                tocar("Ajustes");esperar("Dados Pessoais");pausa(1300);marcar("ajustes")
                tocar("Dados Pessoais");esperar("Salvar alterações");pausa(1800);marcar("dados_pessoais")
                voltar();esperar("Dados Pessoais");marcar("retorno_ajustes")
            }
            tocar("Acessibilidade");esperar("Perfil de Acessibilidade")
            fun salvo(perfil:String?=null,escuro:Boolean?=null,contraste:Boolean?=null) {
                compose.waitUntil(25_000) { runBlocking {
                    val u=c.banco().usuarioDao().buscarPorId(a)!!
                    (perfil==null || u.perfilAcessibilidade==perfil) && (escuro==null || u.modoEscuro==escuro) &&
                        (contraste==null || u.altoContraste==contraste)
                } };pausa(1400)
            }
            gravar("05-acessibilidade") {
                tocar("Idoso");salvo(perfil="idoso");marcar("idoso")
                tocar("Deficiência visual");salvo(perfil="deficiencia_visual",contraste=true);marcar("visual")
                tocar("Perfil padrão");salvo(perfil="padrao",contraste=false);marcar("padrao")
            }
            gravar("05b-contraste-tema") {
                compose.onNodeWithContentDescription("Alto contraste").performScrollTo().performClick();salvo(contraste=true);marcar("alto_contraste")
                compose.onNodeWithContentDescription("Modo escuro").performScrollTo().performClick();salvo(escuro=true);marcar("escuro")
                compose.onNodeWithContentDescription("Modo escuro").performScrollTo().performClick();salvo(escuro=false);marcar("claro")
                compose.onNodeWithContentDescription("Alto contraste").performScrollTo().performClick();salvo(contraste=false);marcar("restaurado")
            }
            val restaurado=checkNotNull(c.banco().usuarioDao().buscarPorId(a))
            check(restaurado.perfilAcessibilidade==usuarioA.perfilAcessibilidade && restaurado.tamanhoFonte==usuarioA.tamanhoFonte &&
                restaurado.altoContraste==usuarioA.altoContraste && restaurado.modoEscuro==usuarioA.modoEscuro)
            resumo.put("preferencias_fixture_restauradas",true);guardar();voltar()
            gravar("06-sair-da-conta") {
                tocar("Sair da conta");esperar("Entrar ou criar conta");pausa(1800);marcar("fluxo_publico")
                check(c.sessao().usuarioIdAtual==null)
            }
            gravar("08-onboarding") {
                esperar("Qual desses perfis combina mais com você?");pausa(1300);marcar("inicial_ampliado")
                tocar("Perfil padrão");pausa();marcar("previa_padrao")
                tocar("Idoso");pausa();marcar("previa_idoso")
                tocar("Continuar");campo("Nome completo","Ana Demonstração");tocar("Próximo");marcar("nome")
                campo("Telefone / Celular","11900000000");fecharTeclado();marcar("telefone")
                tocar("Próximo");tocar("Não sei meu e-mail");pausa(900);marcar("ajuda_email")
                tocar("Continuar cadastro sem e-mail");pausa(900);marcar("etapa_cinco")
                tocar("Continuar")
                compose.waitUntil(35_000){compose.onAllNodesWithTag("home-agenda").fetchSemanticsNodes().isNotEmpty()}
                pausa(2000);marcar("home_perfil_preservado")
                val b=checkNotNull(c.sessao().usuarioIdAtual)
                val u=checkNotNull(runBlocking { c.banco().usuarioDao().buscarPorId(b) })
                check(b!=a && u.onBoardingConcluido && u.perfilAcessibilidade=="idoso" && u.tamanhoFonte=="GRANDE")
            }
            resumo.put("onboarding_ui_persistido",true).put("perfil_preservado_na_home",true)
        } finally {
            scenario?.close()
            c.sessao().usuarioIdAtual=sessaoOriginal;c.sessao().modoApoiadorAtivo=modoOriginal
            check(ctx.getSharedPreferences("ampara_sessao_prefs",0).edit().commit())
            c.alarmes().reconciliar()
            resumo.put("sessao_original_restaurada",c.sessao().usuarioIdAtual==sessaoOriginal)
            guardar()
        }
    }
}
