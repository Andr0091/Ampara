package com.example.ampara

import android.app.NotificationManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.test.platform.app.InstrumentationRegistry
import com.example.ampara.alarmes.AlarmesLocais
import com.example.ampara.data.local.*
import com.example.ampara.data.local.entity.UsuarioEntity
import com.example.ampara.data.repository.PlannerRepository
import com.example.ampara.model.*
import dagger.hilt.android.EntryPointAccessors
import kotlinx.coroutines.*
import org.junit.Assert.*
import org.junit.Test
import java.time.*
import java.time.format.DateTimeFormatter
import java.util.UUID

/** Fases explícitas para observar disparos entre processos, sem limpeza dos dados. */
class AlarmesLocaisTest {
    private val ctx get() = InstrumentationRegistry.getInstrumentation().targetContext
    private val c get() = EntryPointAccessors.fromApplication(ctx, ComponentesTesteAlarmes::class.java)
    private val evidencia get() = ctx.getSharedPreferences("validacao_alarmes_32", Context.MODE_PRIVATE)
    private val indice get() = ctx.getSharedPreferences("ampara_alarmes", Context.MODE_PRIVATE)
    private fun agendados() = indice.getStringSet("agendados", emptySet()).orEmpty().toSet()
    private fun user(id:String)=UsuarioEntity(id,"Alarme Fictício","Teste",null,null,null,null,"PADRAO","MEDIO",false,false,true,true,"2026-10-17","2026-10-17",null)
    private fun selecionar(id: String?) {
        c.sessao().usuarioIdAtual=id
        check(ctx.getSharedPreferences("ampara_sessao_prefs",0).edit().commit())
    }
    private fun notificacoes() = ctx.getSystemService(NotificationManager::class.java).activeNotifications.filter { it.tag?.startsWith("ampara:") == true }

    @Test fun fasesDeValidacaoReal() = runBlocking {
        when(InstrumentationRegistry.getArguments().getString("fase")) {
            "preparar" -> preparar()
            "verificar" -> verificar()
            "prepararReboot" -> prepararReboot()
            "verificarReboot" -> verificarReboot()
            "verificarVencidoBoot" -> {
                val id=evidencia.getString("rebootId",null)!!
                assertTrue(notificacoes().none { it.tag?.contains(id)==true })
                assertTrue(agendados().none { Uri.parse(it).pathSegments[1]==id })
                assertEquals(1,c.banco().checkinLembreteDao().buscarPorUsuario(evidencia.getString("a",null)!!).size)
            }
            "prepararNegacao" -> prepararNegacao()
            "verificarNegacao" -> verificarNegacao()
            "restaurar" -> restaurar()
            else -> error("Informe uma fase explícita; não cria fixtures automaticamente.")
        }
    }
    private suspend fun preparar() {
        check(!evidencia.getBoolean("pendente",false)) { "Fixture anterior pendente; não duplicar." }
        val original=c.sessao().usuarioIdAtual
        val a=UUID.randomUUID().toString(); val b=UUID.randomUUID().toString()
        evidencia.edit().putString("original",original).putBoolean("modo",c.sessao().modoApoiadorAtivo)
            .putString("a",a).putString("b",b).putBoolean("pendente",true).commit()
        c.banco().usuarioDao().criarSeAusente(user(a)); c.banco().usuarioDao().criarSeAusente(user(b))
        selecionar(a)
        val repo=PlannerRepository(c.banco())
        val primeiro=LocalDateTime.now().withSecond(0).withNano(0).plusMinutes(1)
        val segundo=primeiro.plusMinutes(1)
        val formato=DateTimeFormatter.ofPattern("dd/MM/uuuu")
        fun dados(t:LocalDateTime,diario:Boolean=false)=DadosLembrete("Teste fictício 3.2","COMPROMISSO",null,null,t.toLocalDate().format(formato),t.toLocalTime().toString(),diario)
        val criado=repo.salvar(a,UUID.randomUUID().toString(),dados(primeiro),false)
        val editado=repo.salvar(a,UUID.randomUUID().toString(),dados(primeiro),false)
        val excluido=repo.salvar(a,UUID.randomUUID().toString(),dados(primeiro),false)
        val diario=repo.salvar(a,UUID.randomUUID().toString(),dados(primeiro,true),false)
        c.alarmes().reconciliar()
        val antigos=agendados()
        assertEquals(4,antigos.size)
        repo.salvar(a,editado.id,dados(segundo),true)
        repo.excluir(a,excluido.id)
        val confirmada=repo.confirmar(a,diario.id,primeiro.toString())
        c.alarmes().reconciliar();val atuais=agendados();c.alarmes().reconciliar()
        assertEquals(atuais,agendados());assertEquals(3,atuais.size)
        assertTrue(antigos.filter { Uri.parse(it).pathSegments[1] in setOf(editado.id,excluido.id,diario.id) }.none { it in atuais })
        assertEquals("CONCLUIDO",confirmada.status)
        assertTrue(atuais.any { Uri.parse(it).pathSegments[1]==diario.id && Uri.parse(it).pathSegments[2]==primeiro.plusDays(1).toString() })
        evidencia.edit().putString("criado",criado.id).putString("editado",editado.id).putString("excluido",excluido.id)
            .putString("diario",diario.id).putString("confirmada",confirmada.id).putString("primeiro",primeiro.toString())
            .putString("segundo",segundo.toString()).putInt("pid",android.os.Process.myPid()).commit()
        println("AMPARA_TESTE: PREPARADO; disparos locais=$primeiro e $segundo; pid=${android.os.Process.myPid()}; alarmes=${atuais.size}")
    }
    private suspend fun verificar() {
        check(evidencia.getBoolean("pendente",false))
        val a=evidencia.getString("a",null)!!;val b=evidencia.getString("b",null)!!
        assertEquals(a,c.sessao().usuarioIdAtual)
        val visiveis=notificacoes()
        assertEquals("Dois disparos reais devem estar na bandeja",2,visiveis.size)
        assertTrue(visiveis.all { it.notification.publicVersion != null && it.notification.visibility == android.app.Notification.VISIBILITY_PRIVATE })
        val ids=visiveis.map { it.tag!!.split('|')[1] }.toSet()
        assertEquals(setOf(evidencia.getString("criado",null),evidencia.getString("editado",null)),ids)
        val checkins=c.banco().checkinLembreteDao().buscarPorUsuario(a)
        assertEquals(1,checkins.size);assertEquals(evidencia.getString("confirmada",null),checkins.single().id)
        assertNotNull(checkins.single().dataHoraConfirmacao)
        val visiveisUris=indice.getStringSet("visiveis",emptySet()).orEmpty().toList()
        val uri=Uri.parse(visiveisUris.first { it.contains(evidencia.getString("criado",null)!!) })
        val intent=Intent().setAction(AlarmesLocais.ABRIR).setData(uri)
        assertNotNull(c.alarmes().abrirValidada(intent))
        c.alarmes().receber(uri);c.alarmes().reconciliar();c.alarmes().reconciliar()
        assertEquals(2,notificacoes().size)
        selecionar(b);c.alarmes().reconciliar()
        // Cancelamento no NotificationManager é assíncrono; exigir confirmação limitada.
        withTimeout(5_000) { while (notificacoes().isNotEmpty()) delay(25) }
        assertTrue(notificacoes().isEmpty());assertTrue(agendados().isEmpty());assertNull(c.alarmes().abrirValidada(intent))
        selecionar(null);c.alarmes().reconciliar();assertTrue(agendados().isEmpty())
        selecionar(a);c.alarmes().reconciliar()
        assertEquals(1,agendados().size);assertTrue(notificacoes().isEmpty())
        assertNotEquals(evidencia.getInt("pid",0),android.os.Process.myPid())
        println("AMPARA_TESTE: 2 notificações reais, edição/exclusão/confirmação/isolamento/deduplicação validados; checkins=1; pid=${android.os.Process.myPid()}")
    }
    private suspend fun prepararReboot() {
        val a=evidencia.getString("a",null)!!;selecionar(a)
        val programada=LocalDateTime.now().withSecond(0).withNano(0).plusMinutes(4)
        val repo=PlannerRepository(c.banco())
        val idAnterior=evidencia.getString("rebootId",null)
        val l=repo.salvar(a,idAnterior ?: UUID.randomUUID().toString(),DadosLembrete("Reboot fictício 3.2","COMPROMISSO",null,null,
            programada.toLocalDate().format(DateTimeFormatter.ofPattern("dd/MM/uuuu")),programada.toLocalTime().toString(),false),idAnterior != null)
        c.alarmes().reconciliar()
        evidencia.edit().putString("rebootId",l.id).putString("rebootHora",programada.toString())
            .putInt("checkinsAposEdicao",c.banco().checkinLembreteDao().buscarPorUsuario(a).size).commit()
        println("AMPARA_TESTE: reboot preparado para $programada")
    }
    private suspend fun verificarReboot() {
        val id=evidencia.getString("rebootId",null)!!
        assertTrue("Disparo real após reboot",notificacoes().any { it.tag?.contains(id)==true })
        assertEquals(evidencia.getInt("checkinsAposEdicao",-1),c.banco().checkinLembreteDao().buscarPorUsuario(evidencia.getString("a",null)!!).size)
        println("AMPARA_TESTE: disparo após reboot observado; nenhum check-in automático")
    }
    private suspend fun prepararNegacao() {
        val a=evidencia.getString("a",null)!!;selecionar(a)
        assertFalse("Bloqueio real de notificações deve estar ativo",c.alarmes().avisosPermitidos())
        val hora=LocalDateTime.now().withSecond(0).withNano(0).plusMinutes(1)
        val l=PlannerRepository(c.banco()).salvar(a,UUID.randomUUID().toString(),DadosLembrete("Permissão fictícia 3.2",
            "COMPROMISSO",null,null,hora.toLocalDate().format(DateTimeFormatter.ofPattern("dd/MM/uuuu")),hora.toLocalTime().toString(),false),false)
        c.alarmes().reconciliar()
        evidencia.edit().putString("negacaoId",l.id).putString("negacaoHora",hora.toString()).commit()
    }
    private suspend fun verificarNegacao() {
        val id=evidencia.getString("negacaoId",null)!!
        val a=evidencia.getString("a",null)!!
        val l=c.banco().lembreteDao().buscarPorId(id)!!
        val o=Ocorrencias.emData(l,Ocorrencias.inicio(l)!!.toLocalDate())!!
        assertTrue("Entrega real deve ter sido processada",indice.getStringSet("enviados",emptySet()).orEmpty().contains(o.id))
        assertTrue(notificacoes().none { it.tag?.contains(id)==true })
        assertEquals(evidencia.getInt("checkinsAposEdicao",-1),c.banco().checkinLembreteDao().buscarPorUsuario(a).size)
        assertTrue(agendados().none { Uri.parse(it).pathSegments[1]==id })
    }
    private suspend fun restaurar() {
        c.sessao().modoApoiadorAtivo=evidencia.getBoolean("modo",false)
        selecionar(evidencia.getString("original",null));c.alarmes().reconciliar()
        evidencia.edit().putBoolean("pendente",false).commit()
        println("AMPARA_TESTE: sessão original restaurada; dados fictícios preservados")
    }
}
