package com.example.ampara

import android.content.ContextWrapper
import android.os.Bundle
import androidx.test.platform.app.InstrumentationRegistry
import com.example.ampara.data.local.entity.UsuarioEntity
import com.example.ampara.data.remote.*
import com.example.ampara.data.repository.*
import com.example.ampara.di.SupabaseModule
import com.example.ampara.sincronizacao.MotorIdentidade
import dagger.Lazy
import dagger.hilt.android.EntryPointAccessors
import kotlinx.coroutines.runBlocking
import org.json.JSONArray
import org.json.JSONObject
import org.junit.Test
import java.io.File
import java.time.Instant
import java.util.UUID

/** Execução manual, autorizada em 19/10/2026: até cinco Auth anônimos e perfis mínimos.
 * Nunca incluir em suíte geral. Slots/cofres fixos impedem repetir signup ao retomar. */
class CincoUsuariosSupabaseTest {
    @Test fun criarOuConfirmarCincoPerfisFicticios():Unit=runBlocking {
        val inst=InstrumentationRegistry.getInstrumentation()
        val args=InstrumentationRegistry.getArguments()
        check(args.getString("avdIsolado")=="Ampara_Integrada27" && args.getString("autorizaCinco")=="SIM")
        val ctx=inst.targetContext
        val c=EntryPointAccessors.fromApplication(ctx,ComponentesTesteAlarmes::class.java)
        check(c.servicoOnline().configurado && c.servicoOnline().temInternet())
        val donoAntes=c.cofre().ler()
        val sessaoAntes=c.sessao().usuarioIdAtual
        val modoAntes=c.sessao().modoApoiadorAtivo
        val usuarios=UsuarioRepository(c.banco().usuarioDao())
        val journal=ctx.getSharedPreferences("cinco_usuarios_supabase_20261019",0)
        val diretorio=File(ctx.noBackupFilesDir,"cinco-usuarios-supabase-20261019").apply { check(mkdirs() || isDirectory) }
        val resultado=JSONObject().put("data","2026-10-19").put("limite_autorizado",5)
            .put("metodo","Auth anônimo + INSERT/SELECT mínimo; motor/repositório reais, sem UI")
        val linhas=JSONArray();resultado.put("usuarios",linhas)
        val arquivo=File(ctx.getExternalFilesDir(null),"cinco-usuarios-supabase-20261019.json")
        fun guardar() { arquivo.writeText(resultado.toString(2)) }
        try {
            for(slot in 1..5) {
                val nome="Teste Ampara %02d".format(slot)
                var id=journal.getString("local-$slot",null)
                if(id==null) {
                    id=UUID.randomUUID().toString()
                    check(journal.edit().putString("local-$slot",id).putString("criado-$slot",Instant.now().toString()).commit())
                }
                val localId=checkNotNull(id)
                val criado=checkNotNull(journal.getString("criado-$slot",null))
                val local=usuarios.buscarUsuario(localId)
                if(local==null) usuarios.criarUsuarioLocal(UsuarioEntity(
                    id=localId,nome=nome,sobrenome="Fictício",dataNascimento=null,telefone=null,
                    perfilAcessibilidade="PADRAO",tamanhoFonte="MEDIO",altoContraste=false,
                    biometriaHabilitada=false,modoAssistidoAtivo=true,onBoardingConcluido=true,
                    criadoEm=criado,atualizadoEm=criado,excluidoEm=null,papelLocal="ASSISTIDO"))
                val confirmado=checkNotNull(usuarios.buscarUsuario(localId))
                check(confirmado.nome==nome && confirmado.papelLocal=="ASSISTIDO" && confirmado.excluidoEm==null)
                val contexto=object:ContextWrapper(ctx) {
                    override fun getNoBackupFilesDir()=File(diretorio,"slot-$slot").apply { check(mkdirs() || isDirectory) }
                }
                val cofre=CofreIdentidadeOnline(contexto)
                // Cofre novo de fixture: impedir migração da sessão legada/global de outra conta.
                if(!cofre.ler().legadoVerificado) cofre.alterar { atual ->
                    check(atual.sessao==null && atual.remotoId==null && !atual.criacaoPendente)
                    atual.copy(legadoVerificado=true)
                }
                val cliente=SupabaseModule.provideSupabaseClient(cofre)
                val linha=JSONObject().put("nome",nome).put("papel","assistido").put("confirmado",false)
                linhas.put(linha);guardar()
                try {
                    val servico=ServicoSupabaseIdentidade(Lazy { cliente },cofre,contexto)
                    val remoto=IdentidadeOnlineRepository(servico,cofre,usuarios)
                    val motor=MotorIdentidade(cofre,usuarios,remoto) { localId }
                    if(cofre.ler().pedidos[localId]==null) motor.autorizar(localId,"assistido")
                    motor.executar(localId)
                    val registro=cofre.ler()
                    linha.put("estado",registro.pedidos[localId]?.estado ?: "SEM_PEDIDO");guardar()
                    check(registro.pedidos[localId]?.estado=="CONCLUIDO")
                    val uid=checkNotNull(registro.vinculos[localId]);check(uid!=localId)
                    check(remoto.verificar(localId).confirmado)
                    val perfil=checkNotNull(servico.buscarPerfil(uid))
                    check(perfil.id==uid && perfil.idLocal==localId)
                    check(servico.restaurar()?.anonima==true)
                    linha.put("confirmado",true).put("uuid_distintos",true).put("releitura_confirmada",true)
                    guardar()
                    inst.sendStatus(0,Bundle().apply { putString("evidencia","$nome: Auth anônimo e perfil mínimo confirmados por SELECT; sessão própria preservada") })
                } catch(e:Exception) {
                    linha.put("erro_classe",e.javaClass.simpleName);guardar()
                    throw AssertionError("Slot $slot não confirmado; sem recriação automática. Consulte evidência sanitizada.")
                } finally { cliente.close() }
                kotlinx.coroutines.delay(1200)
            }
            resultado.put("total_confirmado",5)
        } finally {
            val depois=c.cofre().ler()
            check(depois.donoLocal==donoAntes.donoLocal && depois.remotoId==donoAntes.remotoId && depois.vinculos==donoAntes.vinculos)
            check(c.sessao().usuarioIdAtual==sessaoAntes && c.sessao().modoApoiadorAtivo==modoAntes)
            resultado.put("sessao_principal_preservada",true);guardar()
        }
    }
}
