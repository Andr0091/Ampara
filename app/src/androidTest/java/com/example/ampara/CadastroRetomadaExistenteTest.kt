package com.example.ampara

import androidx.test.platform.app.InstrumentationRegistry
import dagger.hilt.android.EntryPointAccessors
import kotlinx.coroutines.*
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import com.example.ampara.data.remote.PedidoIdentidade
import org.junit.Assert.*
import org.junit.Test

/** Duas fases sobre a identidade já vinculada. Nunca chama signup nem remove cofres. */
class CadastroRetomadaExistenteTest {
    @Test fun fasesOfflineEReconexao():Unit=runBlocking {
        val inst=InstrumentationRegistry.getInstrumentation()
        val args=InstrumentationRegistry.getArguments()
        check(args.getString("avdIsolado")=="Ampara_Integrada27")
        val ctx=inst.targetContext
        val c=EntryPointAccessors.fromApplication(ctx,ComponentesTesteAlarmes::class.java)
        val registro=c.cofre().ler()
        val id=checkNotNull(registro.donoLocal)
        val remoto=checkNotNull(registro.vinculos[id]);check(registro.sessao!=null)
        val journal=ctx.getSharedPreferences("cadastro_retomada_existente",0)
        when(args.getString("fase")) {
            "offline" -> {
                check(!c.servicoOnline().temInternet())
                check(!journal.getBoolean("pendente",false)) { "Retome a fase anterior; não sobrescreva evidência" }
                check(journal.edit().putBoolean("pendente",true)
                    .putString("sessao",c.sessao().usuarioIdAtual).putBoolean("modo",c.sessao().modoApoiadorAtivo)
                    .putInt("pid",android.os.Process.myPid())
                    .putString("pedido",registro.pedidos[id]?.let { Json.encodeToString(it) }).commit())
                c.sessao().usuarioIdAtual=id
                val usuario=checkNotNull(c.banco().usuarioDao().buscarPorId(id))
                c.sincronizacao().registrarCadastro(id,usuario.papelLocal!!.lowercase(),true)
                assertEquals("PENDENTE",c.cofre().ler().pedidos[id]?.estado)
                assertEquals(remoto,c.cofre().ler().remotoId)
            }
            "reconectar" -> {
                check(journal.getBoolean("pendente",false))
                check(journal.getInt("pid",0)!=android.os.Process.myPid())
                check(c.servicoOnline().temInternet())
                // Apenas aguarda o Worker durável; nenhuma execução manual do motor.
                try {
                    val anterior=journal.getString("pedido",null)?.let { Json.decodeFromString<PedidoIdentidade>(it) }
                    val nomeAtual=checkNotNull(c.banco().usuarioDao().buscarPorId(id)).nome
                    val divergente=anterior!=null && anterior.nomeAutorizado!=nomeAtual
                    withTimeout(90_000) {
                        while(c.cofre().ler().pedidos[id]?.estado !in setOf("CONCLUIDO","BLOQUEADO","AUTENTICACAO","ERRO")) delay(250)
                    }
                    assertEquals(if(divergente) "BLOQUEADO" else "CONCLUIDO",c.cofre().ler().pedidos[id]?.estado)
                    assertEquals(remoto,c.cofre().ler().remotoId)
                    assertEquals(registro.vinculos,c.cofre().ler().vinculos)
                    assertTrue(c.online().verificar(id).confirmado)
                    inst.sendStatus(0,android.os.Bundle().apply { putString("evidencia",
                        if(divergente) "Novo processo/reconexão: bloqueio de nome divergente confirmado; perfil real e vínculo preservados; retomada positiva pendente"
                        else "Worker real após novo processo/reconexão: perfil mínimo confirmado com UID existente; nenhum signup") })
                } finally {
                    val anterior=journal.getString("pedido",null)?.let { Json.decodeFromString<PedidoIdentidade>(it) }
                    c.cofre().alterar { it.copy(pedidos=if(anterior==null) it.pedidos-id else it.pedidos+(id to anterior)) }
                    c.sincronizacao().motor.atualizar()
                    c.sessao().usuarioIdAtual=journal.getString("sessao",null)
                    c.sessao().modoApoiadorAtivo=journal.getBoolean("modo",false)
                    check(journal.edit().putBoolean("pendente",false).commit())
                }
            }
            else -> error("Fase obrigatória")
        }
    }
}
