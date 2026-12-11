package com.example.ampara

import androidx.test.platform.app.InstrumentationRegistry
import dagger.hilt.android.EntryPointAccessors
import com.example.ampara.data.local.entity.UsuarioEntity
import com.example.ampara.data.repository.UsuarioRepository
import com.example.ampara.model.DadosLembrete
import com.example.ampara.data.repository.PlannerRepository
import com.example.ampara.seguranca.CredenciaisLocais as C
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.flow.first
import org.junit.Assert.*
import org.junit.Test
import java.util.UUID

class SegurancaProcessoTest {
    @Test fun fasesSemOperacoesRemotas()=runBlocking {
        val ctx=InstrumentationRegistry.getInstrumentation().targetContext
        val c=EntryPointAccessors.fromApplication(ctx,ComponentesTesteAlarmes::class.java)
        val prefs=ctx.getSharedPreferences("seguranca_33_processo",0)
        val repo=UsuarioRepository(c.banco().usuarioDao())
        val segredo="Fixture-processo-33"
        fun selecionar(id:String?) {c.sessao().usuarioIdAtual=id;check(ctx.getSharedPreferences("ampara_sessao_prefs",0).edit().commit())}
        when(InstrumentationRegistry.getArguments().getString("fase")) {
            "preparar" -> {
                check(!prefs.getBoolean("pendente",false))
                val a=UUID.randomUUID().toString();val b=UUID.randomUUID().toString()
                prefs.edit().putString("original",c.sessao().usuarioIdAtual).putBoolean("modo",c.sessao().modoApoiadorAtivo)
                    .putString("a",a).putString("b",b).putBoolean("pendente",true).putInt("pid",android.os.Process.myPid()).commit()
                fun user(id:String,papel:String)=UsuarioEntity(id,"Fixture 3.3","Fictício",null,null,"$id@exemplo.org",segredo,"PADRAO","GRANDE",true,false,papel=="ASSISTIDO",true,"2026","2026",null,true,papel)
                repo.criarUsuarioLocal(user(a,"ASSISTIDO"));repo.criarUsuarioLocal(user(b,"CUIDADOR").copy(modoEscuro=false,altoContraste=false))
                val autenticado=repo.autenticar("$a@exemplo.org",segredo)!!
                selecionar(autenticado.id)
                PlannerRepository(c.banco()).salvar(a,UUID.randomUUID().toString(),DadosLembrete("Somente A","COMPROMISSO",null,null,"01/01/2099","08:00",false),false)
                c.alarmes().reconciliar()
                assertTrue(c.banco().lembreteDao().observar(a).first().size==1)
                c.sessao().encerarSessao();c.alarmes().reconciliar()
                assertNull(c.sessao().usuarioIdAtual)
                assertTrue(ctx.getSharedPreferences("ampara_alarmes",0).getStringSet("agendados",emptySet()).orEmpty().isEmpty())
                val outro=repo.autenticar("$b@exemplo.org",segredo)!!;selecionar(outro.id)
                assertTrue(outro.cuidadorLocal);assertFalse(outro.modoEscuro);assertFalse(outro.altoContraste)
                assertTrue(c.banco().lembreteDao().observar(b).first().isEmpty())
                assertTrue(c.banco().checkinLembreteDao().observar(b).first().isEmpty())
                c.alarmes().reconciliar()
                assertTrue(ctx.getSharedPreferences("ampara_alarmes",0).getStringSet("agendados",emptySet()).orEmpty().isEmpty())
                // Deixar A selecionado para verificar recuperação real no próximo processo.
                selecionar(a);c.alarmes().reconciliar()
            }
            "ler" -> {
                val a=prefs.getString("a",null)!!;val b=prefs.getString("b",null)!!
                try {
                    assertTrue(prefs.getInt("pid",0)!=android.os.Process.myPid())
                    assertTrue(c.sessao().usuarioIdAtual==a)
                    assertTrue(repo.autenticar("$a@exemplo.org",segredo)!!.id==a)
                    assertTrue(C.protegida(repo.buscarUsuario(a)!!.senha));assertTrue(repo.buscarUsuario(a)!!.modoEscuro)
                    assertTrue(c.banco().lembreteDao().buscarPorUsuario(a).size==1)
                    assertTrue(c.banco().lembreteDao().buscarPorUsuario(b).isEmpty())
                    selecionar("usuario-inexistente-fixture");c.alarmes().reconciliar()
                    assertTrue(ctx.getSharedPreferences("ampara_alarmes",0).getStringSet("agendados",emptySet()).orEmpty().isEmpty())
                } finally {
                    selecionar(prefs.getString("original",null));c.sessao().modoApoiadorAtivo=prefs.getBoolean("modo",false)
                    check(ctx.getSharedPreferences("ampara_sessao_prefs",0).edit().commit())
                    c.alarmes().reconciliar();prefs.edit().putBoolean("pendente",false).commit()
                }
            }
            else -> error("Fase explícita obrigatória")
        }
    }
}
