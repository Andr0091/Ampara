package com.example.ampara

import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createEmptyComposeRule
import androidx.test.core.app.ActivityScenario
import androidx.test.platform.app.InstrumentationRegistry
import com.example.ampara.data.local.entity.UsuarioEntity
import com.example.ampara.data.repository.UsuarioRepository
import dagger.hilt.android.EntryPointAccessors
import kotlinx.coroutines.*
import org.junit.Assert.*
import org.junit.Rule
import org.junit.Test
import java.util.UUID
import java.util.concurrent.CountDownLatch
import java.util.concurrent.TimeUnit

/** Apenas AVD novo. Transação normal bloqueada/ABORT restrito à fixture; nunca corrupção. */
class ResistenciaGravacaoTest {
    @get:Rule val compose=createEmptyComposeRule()
    private fun esperar(t:String)=compose.waitUntil(30_000){compose.onAllNodesWithText(t).fetchSemanticsNodes().isNotEmpty()}
    @Test fun rotacaoDuranteGravacaoEErrosRoomReais()=runBlocking {
        check(InstrumentationRegistry.getArguments().getString("avdIsolado")=="Ampara_Integrada35")
        val ctx=InstrumentationRegistry.getInstrumentation().targetContext
        val c=EntryPointAccessors.fromApplication(ctx,ComponentesTesteAlarmes::class.java)
        val original=c.sessao().usuarioIdAtual;val modo=c.sessao().modoApoiadorAtivo
        val repo=UsuarioRepository(c.banco().usuarioDao());val id=UUID.randomUUID().toString()
        repo.criarUsuarioLocal(UsuarioEntity(id,"Pessoa fictícia resistente","",null,null,
            perfilAcessibilidade="PADRAO",tamanhoFonte="MEDIO",altoContraste=false,
            biometriaHabilitada=false,modoAssistidoAtivo=true,onBoardingConcluido=true,
            criadoEm="2026-10-18",atualizadoEm="2026-10-18",excluidoEm=null,papelLocal="ASSISTIDO"))
        val db=c.banco().openHelper.writableDatabase
        val liberar=CountDownLatch(1);val entrou=CountDownLatch(1)
        var trava:Job?=null
        try {
            c.sessao().usuarioIdAtual=id
            ActivityScenario.launch(MainActivity::class.java).use { scenario ->
                compose.waitUntil(30_000){compose.onAllNodesWithContentDescription("Perfil").fetchSemanticsNodes().isNotEmpty()}
                compose.onNodeWithContentDescription("Perfil").performClick()
                esperar("Dados Pessoais");compose.onNodeWithText("Dados Pessoais").performScrollTo().performClick()
                esperar("Salvar alterações")
                compose.onAllNodes(hasSetTextAction())[0].performTextReplacement("Nome salvo após rotação")
                trava=launch(Dispatchers.IO){c.banco().runInTransaction{entrou.countDown();check(liberar.await(30,TimeUnit.SECONDS))}}
                check(entrou.await(5,TimeUnit.SECONDS))
                compose.onNodeWithText("Salvar alterações").performClick()
                esperar("Salvando alterações…")
                scenario.recreate()
                compose.onNodeWithText("Dados pessoais salvos.").assertDoesNotExist()
                liberar.countDown();trava!!.join()
                esperar("Dados pessoais salvos.")
                assertEquals("Nome salvo após rotação",repo.buscarUsuario(id)!!.nome)
                compose.onNodeWithText("Salvar alterações").assertIsNotEnabled()
                // RAISE ABORT real e atômico; sem alterar registros de outra conta.
                db.execSQL("CREATE TRIGGER teste_integrada_usuario_abort BEFORE UPDATE ON usuarios WHEN NEW.id='$id' BEGIN SELECT RAISE(ABORT,'Falha controlada'); END")
                compose.onAllNodes(hasSetTextAction())[0].performTextReplacement("Edição preservada no erro")
                compose.onNodeWithText("Salvar alterações").performClick()
                esperar("Não foi possível confirmar a gravação. Seus campos foram mantidos; tente novamente.")
                assertEquals("Nome salvo após rotação",repo.buscarUsuario(id)!!.nome)
                compose.onAllNodes(hasSetTextAction())[0].assertTextContains("Edição preservada no erro")
                db.execSQL("DROP TRIGGER teste_integrada_usuario_abort")
                compose.onNodeWithText("Salvar alterações").performClick();esperar("Dados pessoais salvos.")
                assertEquals("Edição preservada no erro",repo.buscarUsuario(id)!!.nome)
                esperar("Concluído: Dados pessoais salvos e conferidos.")
                compose.waitUntil(15_000){compose.onAllNodesWithText("Concluído: Dados pessoais salvos e conferidos.").fetchSemanticsNodes().isEmpty()}
                compose.onNodeWithContentDescription("Voltar").performClick()
                compose.onNodeWithText("Termos e Privacidade").performScrollTo().performClick()
                esperar("Aceitar Termos")
                val antes=c.banco().consentimentoDao().buscarPorUsuario(id).size
                db.execSQL("CREATE TRIGGER teste_integrada_consent_abort BEFORE INSERT ON consentimentos WHEN NEW.usuarioId='$id' BEGIN SELECT RAISE(ABORT,'Falha controlada'); END")
                compose.onNodeWithText("Aceitar Termos").performScrollTo().performClick()
                esperar("Não foi possível confirmar o aceite. Tente novamente.")
                assertEquals(antes,c.banco().consentimentoDao().buscarPorUsuario(id).size)
                db.execSQL("DROP TRIGGER teste_integrada_consent_abort")
                val liberarTermos=CountDownLatch(1);val entrouTermos=CountDownLatch(1)
                val travaTermos=launch(Dispatchers.IO){c.banco().runInTransaction{entrouTermos.countDown();check(liberarTermos.await(30,TimeUnit.SECONDS))}}
                try {
                    check(entrouTermos.await(5,TimeUnit.SECONDS))
                    compose.onNodeWithText("Aceitar Termos").performScrollTo().performClick()
                    esperar("Salvando aceite...");scenario.recreate()
                } finally {liberarTermos.countDown();travaTermos.join()}
                esperar("Sair da conta")
                assertEquals(antes+1,c.banco().consentimentoDao().buscarPorUsuario(id).size)
                assertEquals(id,c.sessao().usuarioIdAtual)
                compose.onNodeWithText("Termos de Uso").assertDoesNotExist()
            }
        } finally {
            liberar.countDown();trava?.join()
            db.execSQL("DROP TRIGGER IF EXISTS teste_integrada_usuario_abort")
            db.execSQL("DROP TRIGGER IF EXISTS teste_integrada_consent_abort")
            c.sessao().usuarioIdAtual=original;c.sessao().modoApoiadorAtivo=modo
            check(ctx.getSharedPreferences("ampara_sessao_prefs",0).edit().commit())
            c.alarmes().reconciliar()
        }
    }
    @Test fun preferenciasComErroSqliteNaoConfirmamSucesso()=runBlocking {
        val ctx=InstrumentationRegistry.getInstrumentation().targetContext
        val banco=androidx.room.Room.inMemoryDatabaseBuilder(ctx,com.example.ampara.data.local.AmparaDatabase::class.java).build()
        val id=UUID.randomUUID().toString()
        val usuario=UsuarioEntity(id,"Preferências fictícias","",null,null,perfilAcessibilidade="PADRAO",tamanhoFonte="MEDIO",altoContraste=false,
            biometriaHabilitada=false,modoAssistidoAtivo=true,onBoardingConcluido=true,criadoEm="2026",atualizadoEm="2026",excluidoEm=null,papelLocal="ASSISTIDO")
        banco.usuarioDao().criarSeAusente(usuario)
        val vm=com.example.ampara.viewmodel.UsuarioViewModel(UsuarioRepository(banco.usuarioDao()))
        val store=androidx.lifecycle.ViewModelStore()
        InstrumentationRegistry.getInstrumentation().runOnMainSync{store.put("fixture",vm)}
        try {
            banco.openHelper.writableDatabase.execSQL("CREATE TRIGGER erro_preferencia BEFORE UPDATE ON usuarios BEGIN SELECT RAISE(ABORT,'Falha controlada'); END")
            val fim=CountDownLatch(1);var sucesso=true
            InstrumentationRegistry.getInstrumentation().runOnMainSync{vm.atualizarUsuario(usuario.copy(tamanhoFonte="GRANDE",altoContraste=true)){ok,_->sucesso=ok;fim.countDown()}}
            check(fim.await(10,TimeUnit.SECONDS));assertFalse(sucesso)
            assertTrue(vm.operacaoState.value is com.example.ampara.viewmodel.OperacaoStatus.Erro)
            assertEquals(usuario,banco.usuarioDao().buscarPorId(id))
            banco.openHelper.writableDatabase.execSQL("DROP TRIGGER erro_preferencia")
            val repeticao=CountDownLatch(1)
            InstrumentationRegistry.getInstrumentation().runOnMainSync{vm.atualizarUsuario(usuario.copy(tamanhoFonte="GRANDE",altoContraste=true)){ok,_->sucesso=ok;repeticao.countDown()}}
            check(repeticao.await(10,TimeUnit.SECONDS));assertTrue(sucesso)
            assertEquals("GRANDE",banco.usuarioDao().buscarPorId(id)!!.tamanhoFonte)
            assertTrue(banco.usuarioDao().buscarPorId(id)!!.altoContraste)
        } finally {InstrumentationRegistry.getInstrumentation().runOnMainSync{store.clear()};banco.close()}
    }

}
