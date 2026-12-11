package com.example.ampara

import android.content.Context
import android.database.sqlite.SQLiteDatabase
import androidx.room.Room
import androidx.test.platform.app.InstrumentationRegistry
import com.example.ampara.data.local.*
import com.example.ampara.data.local.entity.UsuarioEntity
import com.example.ampara.data.repository.PlannerRepository
import com.example.ampara.model.*
import java.time.*
import java.util.UUID
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.first
import org.junit.Assert.*
import org.junit.Test

class PlannerRoomTest {
    private val ctx get() = InstrumentationRegistry.getInstrumentation().targetContext
    private fun abrir(nome:String) = Room.databaseBuilder(ctx,AmparaDatabase::class.java,nome).addMigrations(MIGRATION_6_7, MIGRATION_7_8).build()
    private fun usuario(id:String)=UsuarioEntity(id,"Teste Planner","Fictício",null,null,null,null,"PADRAO","MEDIO",false,false,true,true,"2026-10-17","2026-10-17",null)
    private fun dados(nome:String="Original", diario:Boolean=true)=DadosLembrete(nome,"MEDICAMENTO","1 comprimido","Descrição","16/10/2026","08:00",diario)
    private val t = Instant.parse("2026-10-17T15:00:00Z")

    @Test fun persistenciaEdicaoRecorrenciaExclusaoEIsolamento() = runBlocking {
        val nome="planner-31b-${UUID.randomUUID()}.db"
        var db=abrir(nome)
        try {
            db.usuarioDao().criarSeAusente(usuario("a")); db.usuarioDao().criarSeAusente(usuario("b"))
            var repo=PlannerRepository(db)
            val l=repo.salvar("a","lembrete",dados(),false,t)
            assertEquals("2026-10-16T08:00",l.dataHora)
            assertEquals("08:00",l.horario);assertTrue(l.recorrente);assertEquals("Descrição",l.observacoes)
            assertEquals(listOf(l),repo.observarLembretes("a").first())
            assertTrue(repo.observarLembretes("b").first().isEmpty())
            val inicio=Ocorrencias.inicio(l)!!
            val hoje=inicio.plusDays(1)
            val primeiro=repo.confirmar("a",l.id,inicio.toString(),t)
            val repetido=repo.confirmar("a",l.id,inicio.toString(),t.plusSeconds(60))
            assertEquals(primeiro,repetido)
            coroutineScope { List(4) { async { repo.confirmar("a",l.id,hoje.toString(),t) } }.awaitAll() }
            assertEquals(2,db.checkinLembreteDao().buscarPorUsuario("a").size)
            assertEquals(inicio.toString(),primeiro.dataHoraPrevista)
            assertEquals(t.toString(),primeiro.dataHoraConfirmacao)
            assertTrue(runCatching { repo.confirmar("b",l.id,inicio.toString(),t) }.isFailure)
            assertTrue(runCatching { repo.excluir("b",l.id,t) }.isFailure)
            assertTrue(runCatching { repo.salvar("b",l.id,dados("Intruso"),true,t) }.isFailure)
            val editado=repo.salvar("a",l.id,dados("Editado"),true,t)
            assertEquals(l.id,editado.id);assertEquals(l.criadoEm,editado.criadoEm)
            assertEquals("Original",db.checkinLembreteDao().buscarPorId(primeiro.id)?.nomeLembrete)
            val lista=Ocorrencias.listar(listOf(editado),db.checkinLembreteDao().buscarPorUsuario("a"),LocalDate.of(2026,10,18))
            assertEquals("PENDENTE",lista.single { it.prevista?.toLocalDate()==LocalDate.of(2026,10,18) }.status)
            repo.excluir("a",l.id,t)
            assertFalse(db.lembreteDao().buscarPorId(l.id)!!.ativo)
            assertNotNull(db.checkinLembreteDao().buscarPorId(primeiro.id))
            db.close();db=abrir(nome);repo=PlannerRepository(db)
            assertEquals(primeiro,db.checkinLembreteDao().buscarPorId(primeiro.id))
            assertFalse(repo.observarLembretes("a").first().single().ativo)
            assertTrue(runCatching { repo.salvar("a","invalido",dados().copy(data="31/02/2026"),false,t) }.isFailure)
            assertNull(db.lembreteDao().buscarPorId("invalido"))
            // Falha de INSERT (PK duplicada) não pode substituir a entidade anterior.
            assertTrue(runCatching { repo.salvar("a",l.id,dados("Substituição"),false,t) }.isFailure)
            assertEquals("Editado",db.lembreteDao().buscarPorId(l.id)?.nome)
        } finally { db.close() } // Arquivo isolado preservado; não toca no banco do app.
    }

    @Test fun migracaoSeisParaSetePreservaRegistrosEDadosLegados() = runBlocking {
        // Cria somente bancos de teste novos; o banco ampara_database nunca é limpo.
        val referencia=abrir("planner-schema-${UUID.randomUUID()}.db")
        val sqls=mutableListOf<String>()
        referencia.openHelper.writableDatabase.query("SELECT sql FROM sqlite_master WHERE type IN ('table','index') AND sql IS NOT NULL AND name NOT IN ('room_master_table','android_metadata','sqlite_sequence') ORDER BY CASE type WHEN 'table' THEN 0 ELSE 1 END, name").use { c ->
            while(c.moveToNext()) sqls+=c.getString(0)
        }
        referencia.close()
        val nome="planner-migracao-${UUID.randomUUID()}.db"
        val arquivo=ctx.getDatabasePath(nome);arquivo.parentFile!!.mkdirs()
        SQLiteDatabase.openOrCreateDatabase(arquivo,null).use { antigo ->
            sqls.forEach { sql ->
                var v6=sql
                listOf("inicioVersao","nomeLembrete","tipoLembrete","dosagemLembrete","observacoesLembrete","papelLocal").forEach {
                    v6=v6.replace(Regex(",?\\s*`$it` TEXT DEFAULT NULL"),"")
                }
                antigo.execSQL(v6)
            }
            antigo.execSQL("INSERT INTO lembretes (id,usuarioId,tipo,nome,dosagem,observacoes,recorrente,horario,diasSemana,dataHora,criadoVia,ativo,criadoEm,atualizadoEm) VALUES ('antigo','a','MEDICAMENTO','Nome legado',NULL,'Preservar',0,'08:00',NULL,'2026-10-16T08:00','MANUAL',1,'x','x')")
            antigo.execSQL("INSERT INTO checkins_lembretes (id,lembreteId,usuarioId,dataHoraPrevista,dataHoraConfirmacao,status,confirmadoVia,criadoEm) VALUES ('checkin-antigo','antigo','a','08:00',NULL,'PENDENTE',NULL,'x')")
            antigo.version=6
        }
        val migrado=abrir(nome)
        try {
            assertEquals(8,migrado.openHelper.writableDatabase.version)
            assertEquals("Preservar",migrado.lembreteDao().buscarPorId("antigo")!!.observacoes)
            assertNull(migrado.lembreteDao().buscarPorId("antigo")!!.inicioVersao)
            val c=migrado.checkinLembreteDao().buscarPorId("checkin-antigo")!!
            assertEquals("08:00",c.dataHoraPrevista); assertNull(c.dataHoraConfirmacao);assertNull(c.nomeLembrete)
        } finally { migrado.close() }
    }
}
