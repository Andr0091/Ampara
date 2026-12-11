package com.example.ampara

import android.content.ContextWrapper
import android.os.Process
import androidx.test.platform.app.InstrumentationRegistry
import com.example.ampara.data.local.entity.UsuarioEntity
import com.example.ampara.data.remote.*
import com.example.ampara.data.repository.*
import com.example.ampara.di.SupabaseModule
import dagger.Lazy
import dagger.hilt.android.EntryPointAccessors
import io.github.jan.supabase.auth.auth
import io.github.jan.supabase.postgrest.from
import io.github.jan.supabase.postgrest.query.Columns
import io.github.jan.supabase.exceptions.RestException
import kotlinx.coroutines.runBlocking
import org.junit.Assert.*
import org.junit.Test
import java.io.File
import java.util.UUID

/** Somente AVD novo deste período, projeto de desenvolvimento autorizado, máximo A e B fictícios. */
class IntegradaIdentidadeRealTest {
    @Test fun fasesReproduziveisSemDuplicarIdentidades() = runBlocking {
        val inst = InstrumentationRegistry.getInstrumentation()
        val args = InstrumentationRegistry.getArguments()
        check(args.getString("avdIsolado") == "Ampara_Integrada27")
        val ctx = inst.targetContext
        val c = EntryPointAccessors.fromApplication(ctx, ComponentesTesteAlarmes::class.java)
        val journal = ctx.getSharedPreferences("integrada_ficticia", 0)
        val fase = args.getString("fase") ?: error("Fase obrigatória")
        try {
            val salvo = journal.getString("local", null)
            check(salvo != null || c.cofre().ler().let { it.remotoId == null && !it.criacaoPendente && it.sessao == null })
            val id = salvo ?: UUID.randomUUID().toString().also {
                check(journal.edit().putString("local", it).commit())
            }
            val usuarios = UsuarioRepository(c.banco().usuarioDao())
            if (usuarios.buscarUsuario(id) == null) usuarios.criarUsuarioLocal(UsuarioEntity(
                id, "Pessoa fictícia integrada A", "", null, null, perfilAcessibilidade="PADRAO", tamanhoFonte="MEDIO",
                altoContraste=false, biometriaHabilitada=false, modoAssistidoAtivo=true, onBoardingConcluido=true,
                criadoEm="2026-10-18", atualizadoEm="2026-10-18", excluidoEm=null, papelLocal="ASSISTIDO"))
            check(usuarios.buscarUsuario(id)!!.nome in setOf("Pessoa fictícia integrada A","Pessoa fictícia integrada A alterada offline"))
            c.sessao().usuarioIdAtual=id
            check(ctx.getSharedPreferences("ampara_sessao_prefs",0).edit().commit())
            val motor=c.sincronizacao().motor
            when (fase) {
                "preparar_offline" -> {
                    check(!c.servicoOnline().temInternet())
                    c.sincronizacao().autorizar(id,"assistido")
                    assertFalse(motor.executar(id))
                    check(c.cofre().ler().pedidos[id]?.estado=="PENDENTE")
                    check(c.cofre().ler().remotoId==null)
                    journal.edit().putInt("pid_preparar",Process.myPid()).commit()
                }
                "enviar" -> {
                    check(c.servicoOnline().temInternet())
                    check(journal.getInt("pid_preparar",0)!=Process.myPid())
                    // A rede acorda o Worker persistido; não chamar executar para fabricar envio automático.
                    var esperas=0
                    while(c.cofre().ler().pedidos[id]?.estado!="CONCLUIDO" && esperas++<600) kotlinx.coroutines.delay(100)
                    check(c.cofre().ler().pedidos[id]?.estado=="CONCLUIDO")
                    val remoto=checkNotNull(c.cofre().ler().vinculos[id]);check(remoto!=id)
                    check(c.online().verificar(id).confirmado)
                    val antes=c.cofre().ler().remotoId
                    repeat(2){check(motor.executar(id))};check(c.cofre().ler().remotoId==antes)
                    journal.edit().putInt("pid_enviar",Process.myPid()).commit()
                }
                "confirmar" -> {
                    check(journal.getInt("pid_enviar",0)!=Process.myPid())
                    val remoto=checkNotNull(c.cofre().ler().vinculos[id])
                    check(c.online().verificar(id).confirmado)
                    val sessao=checkNotNull(c.cofre().ler().sessao)
                    val bytes=File(ctx.noBackupFilesDir,"identidade-online.enc").readBytes().toString(Charsets.ISO_8859_1)
                    check(!bytes.contains(sessao.accessToken) && !bytes.contains(sessao.refreshToken))
                    // Refresh real pelo SDK; não usar token expirado fabricado como autorização.
                    val cliente=c.clienteOnline()
                    try {
                        cliente.auth.awaitInitialization();cliente.auth.refreshCurrentSession()
                        check(cliente.auth.retrieveUserForCurrentSession().id==remoto)
                        var bloqueadas=0
                        listOf("lembretes","checkins_lembrete","configuracoes_saudacao","consentimentos","conversas_ara","notificacoes_seguranca","rede_apoio","tokens_pareamento").forEach { tabela ->
                            try { cliente.from(tabela).select(Columns.list("id"));error("Leitura sensível não bloqueada") }
                            catch(e:RestException){check(e.statusCode==403);bloqueadas++}
                        }
                        check(bloqueadas==8)
                        inst.sendStatus(0,android.os.Bundle().apply{putString("autorizacao","8 tabelas: SELECT HTTP403 confirmado")})
                        val bctx=object:ContextWrapper(ctx){ override fun getNoBackupFilesDir()=File(ctx.noBackupFilesDir,"fixture-b").apply{mkdirs()} }
                        val bcofre=CofreIdentidadeOnline(bctx)
                        val bcliente=SupabaseModule.provideSupabaseClient(bcofre)
                        try {
                            val bservico=ServicoSupabaseIdentidade(Lazy{bcliente},bcofre,bctx)
                            var b=bservico.restaurar()
                            if(b==null){check(!bcofre.ler().criacaoPendente && bcofre.ler().remotoId==null)
                                bcofre.alterar{it.copy(criacaoPendente=true)};b=bservico.criarAnonima()}
                            check(b.id!=remoto)
                            val cruzado=bcliente.from("usuarios").select(Columns.list("id","id_local")){filter{eq("id",remoto)}}.decodeList<PerfilIdentidadeRemota>()
                            check(cruzado.isEmpty())
                            var negado=false
                            try{ bcliente.from("usuarios").insert(CriacaoPerfilRemoto(remoto,UUID.randomUUID().toString(),"Tentativa fictícia","assistido",true)) }
                            catch(e:RestException){check(e.statusCode == 403);negado=true}
                            check(negado)
                            inst.sendStatus(0,android.os.Bundle().apply{putString("autorizacao","JWT B válido: SELECT de A vazio e INSERT como A HTTP403")})
                            check(c.online().verificar(id).confirmado)
                        }finally{bcliente.close()}
                    } finally { /* Cliente Hilt compartilhado permanece disponível. */ }
                }
                "alterar_offline" -> {
                    check(!c.servicoOnline().temInternet())
                    val antes=checkNotNull(usuarios.buscarUsuario(id))
                    usuarios.atualizarDadosPessoais(id,"Pessoa fictícia integrada A alterada offline",antes.sobrenome,antes.telefone)
                    motor.verificarAlteracaoLocal(id)
                    check(c.cofre().ler().pedidos[id]?.estado=="BLOQUEADO")
                    check(c.cofre().ler().vinculos[id]!=null)
                }
                "nome_bloqueado" -> {
                    check(c.online().verificar(id).confirmado)
                    val remoto=checkNotNull(c.cofre().ler().vinculos[id])
                    var negado=false
                    try { c.clienteOnline().from("usuarios").update(mapOf("nome" to "Mudança fictícia negada")){filter{eq("id",remoto)}} }
                    catch(e:RestException){check(e.statusCode==403);negado=true}
                    check(negado)
                    check(usuarios.buscarUsuario(id)!!.nome=="Pessoa fictícia integrada A alterada offline")
                    check(c.cofre().ler().pedidos[id]?.estado=="BLOQUEADO")
                    inst.sendStatus(0,android.os.Bundle().apply{putString("evidencia","UPDATE perfil HTTP403; nome offline preservado; mesmo vínculo mínimo")})
                }
                else -> error("Fase desconhecida")
            }
            inst.sendStatus(0,android.os.Bundle().apply{putString("evidencia","fase=$fase; verificações concluídas; sem tokens/UUIDs no relatório")})
        }catch(e:Throwable){throw AssertionError("Integração fictícia não confirmada: ${e.javaClass.simpleName}"+(if(e is RestException) "; HTTP ${e.statusCode}" else ""))}
    }
}
