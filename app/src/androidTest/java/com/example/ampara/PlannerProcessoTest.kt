package com.example.ampara

import androidx.room.Room
import androidx.test.platform.app.InstrumentationRegistry
import com.example.ampara.data.local.AmparaDatabase
import com.example.ampara.data.local.MIGRATION_7_8
import com.example.ampara.data.local.MIGRATION_6_7
import com.example.ampara.data.local.entity.UsuarioEntity
import com.example.ampara.data.repository.PlannerRepository
import com.example.ampara.model.DadosLembrete
import kotlinx.coroutines.runBlocking
import org.junit.Test
import java.time.Instant
import java.util.UUID

class PlannerProcessoTest {
    @Test fun persistenciaEntreProcessos() = runBlocking {
        val inst=InstrumentationRegistry.getInstrumentation()
        val ctx=inst.targetContext
        val prefs=ctx.getSharedPreferences("validacao_planner_31b",0)
        val fase=InstrumentationRegistry.getArguments().getString("fase")
        val nome=if(fase=="preparar") "planner-processo-${UUID.randomUUID()}.db" else checkNotNull(prefs.getString("db",null))
        val db=Room.databaseBuilder(ctx,AmparaDatabase::class.java,nome).addMigrations(MIGRATION_6_7, MIGRATION_7_8).build()
        try {
            if(fase=="preparar") {
                db.usuarioDao().criarSeAusente(UsuarioEntity("a","Teste Processo","Fictício",null,null,null,null,"PADRAO","MEDIO",false,false,true,true,"x","x",null))
                val repo=PlannerRepository(db)
                repo.salvar("a","persistente",DadosLembrete("Teste Processo","COMPROMISSO",null,"Persistido","17/10/2026","09:30",true),false)
                val c=repo.confirmar("a","persistente","2026-10-17T09:30",Instant.parse("2026-10-17T14:00:00Z"))
                check(prefs.edit().putString("db",nome).putString("checkin",c.id).putInt("pid",android.os.Process.myPid()).commit())
            } else {
                check(fase=="ler")
                check(prefs.getInt("pid",-1)!=android.os.Process.myPid())
                val l=checkNotNull(db.lembreteDao().buscarPorId("persistente"))
                check(l.dataHora=="2026-10-17T09:30" && l.horario=="09:30" && l.recorrente)
                val c=checkNotNull(db.checkinLembreteDao().buscarPorId(checkNotNull(prefs.getString("checkin",null))))
                check(c.nomeLembrete=="Teste Processo" && c.dataHoraConfirmacao=="2026-10-17T14:00:00Z")
                check(db.checkinLembreteDao().buscarPorUsuario("a").size==1)
            }
            inst.sendStatus(0,android.os.Bundle().apply{putString("evidencia","Planner fase=$fase; pid=${android.os.Process.myPid()}; Room persistente conferido")})
        } finally { db.close() }
    }
}
