package com.example.ampara

import android.content.Context
import android.database.sqlite.SQLiteDatabase
import androidx.room.Room
import androidx.test.platform.app.InstrumentationRegistry
import com.example.ampara.data.local.*
import com.example.ampara.data.local.entity.UsuarioEntity
import com.example.ampara.data.repository.UsuarioRepository
import com.example.ampara.seguranca.CredenciaisLocais as C
import kotlinx.coroutines.*
import org.junit.Assert.*
import org.junit.Test
import java.util.UUID

class SegurancaLocalTest {
    private val ctx get()=InstrumentationRegistry.getInstrumentation().targetContext
    private fun abrir(nome:String)=Room.databaseBuilder(ctx,AmparaDatabase::class.java,nome).addMigrations(MIGRATION_6_7,MIGRATION_7_8).build()
    private fun user(id:String=UUID.randomUUID().toString(),email:String?="fixture@exemplo.org",senha:String?="Apenas-fixture-33",papel:String?="ASSISTIDO")=
        UsuarioEntity(id,"Fictício","Silva",null,null,email,senha,"PADRAO","MEDIO",false,false,true,true,"2026-10-17","2026-10-17",null,papelLocal=papel)

    @Test fun cadastroLoginConcorrenciaPapeisEPersistencia()=runBlocking {
        val nome="seguranca-33-${UUID.randomUUID()}.db";var db=abrir(nome)
        try {
            var repo=UsuarioRepository(db.usuarioDao());val a=user(email="  FIXTURE@Exemplo.org ",papel="CUIDADOR")
            val salvo=repo.criarUsuarioLocal(a)
            assertTrue(C.protegida(salvo.senha));assertFalse(salvo.senha==a.senha)
            assertTrue(repo.autenticar("FIXTURE@EXEMPLO.ORG",a.senha!!)!!.id==a.id)
            assertNull(repo.autenticar("fixture@exemplo.org","incorreta"))
            assertNull(repo.autenticar("ausente@exemplo.org",a.senha!!))
            assertTrue(repo.criarUsuarioLocal(a)==salvo)
            assertTrue(runCatching{repo.criarUsuarioLocal(a.copy(id=UUID.randomUUID().toString()))}.isFailure)
            val concorrentes=coroutineScope { (1..2).map { async { runCatching { repo.criarUsuarioLocal(user(email="concorrente@exemplo.org")) } } }.awaitAll() }
            assertTrue(concorrentes.count{it.isSuccess}==1)
            val renomeado=repo.atualizarDadosPessoais(a.id,"Novo","Nome sem marcador",null)
            assertTrue(renomeado.cuidadorLocal);assertTrue(renomeado.senha==salvo.senha)
            val assistido=repo.criarUsuarioLocal(user(email="assistido@exemplo.org"))
            assertFalse(repo.atualizarDadosPessoais(assistido.id,"Novo","Apoiador",null).cuidadorLocal)
            repo.atualizarUsuarioLocal(assistido.copy(papelLocal="CUIDADOR",senha="tentativa",email="outro@x.org",modoEscuro=true))
            val preservado=repo.buscarUsuario(assistido.id)!!
            assertFalse(preservado.cuidadorLocal);assertTrue(preservado.senha==assistido.senha);assertTrue(preservado.email==assistido.email)
            assertTrue(preservado.modoEscuro)
            val sem=repo.criarUsuarioLocal(user(email=null,senha=null).copy(onBoardingConcluido=false))
            assertTrue(repo.buscarUsuario(sem.id)!=null);assertNull(repo.autenticar(sem.id,"qualquer"))
            assertTrue(runCatching { repo.criarUsuarioLocal(user(email=null)) }.isFailure)
            db.close();db=abrir(nome);repo=UsuarioRepository(db.usuarioDao())
            assertTrue(repo.autenticar("fixture@exemplo.org",a.senha!!)!!.id==a.id)
            assertTrue(repo.buscarUsuario(a.id)!!.cuidadorLocal)
        } finally {db.close()}
    }

    @Test fun upgradeSeteOitoConverteLegadoEPreservaDuplicadosSemPrivilegios()=runBlocking {
        val ref=abrir("schema-33-${UUID.randomUUID()}.db")
        val sqls=mutableListOf<String>()
        ref.openHelper.writableDatabase.query("SELECT sql FROM sqlite_master WHERE type IN ('table','index') AND sql IS NOT NULL AND name NOT IN ('room_master_table','android_metadata','sqlite_sequence')").use {
            while(it.moveToNext()) sqls+=it.getString(0).replace(", `papelLocal` TEXT DEFAULT NULL","")
        };ref.close()
        val nome="upgrade-33-${UUID.randomUUID()}.db"
        val p1="Legado-ficticio-A";val p2="Legado-ficticio-B"
        SQLiteDatabase.openOrCreateDatabase(ctx.getDatabasePath(nome),null).use { raw ->
            sqls.forEach(raw::execSQL)
            fun inserir(id:String,email:String?,senha:String?,modo:Int)=raw.execSQL("""INSERT INTO usuarios
                (id,nome,sobrenome,dataNascimento,telefone,email,senha,perfilAcessibilidade,tamanhoFonte,altoContraste,biometriaHabilitada,modoAssistidoAtivo,onBoardingConcluido,criadoEm,atualizadoEm,excluidoEm,modoEscuro)
                VALUES (?, 'Fictício','Apoiador',NULL,NULL,?,?,'PADRAO','GRANDE',1,0,?,1,'2026','2026',NULL,1)""",arrayOf<Any?>(id,email,senha,modo))
            inserir("a","DUP@EXEMPLO.ORG",p1,0);inserir("b"," dup@exemplo.org ",p2,1)
            inserir("sem",null,null,0);raw.version=7
        }
        val db=abrir(nome)
        try {
            val repo=UsuarioRepository(db.usuarioDao())
            assertTrue(db.openHelper.writableDatabase.version==8)
            val a=repo.buscarUsuario("a")!!;val b=repo.buscarUsuario("b")!!
            assertTrue(C.verificar(p1,a.senha));assertTrue(C.verificar(p2,b.senha));assertTrue(a.senha!=b.senha)
            assertNull(a.papelLocal);assertFalse(a.cuidadorLocal);assertTrue(a.modoEscuro);assertTrue(a.altoContraste)
            assertTrue(repo.autenticar("dup@exemplo.org",p1)!!.id=="a")
            assertTrue(repo.autenticar("dup@exemplo.org",p2)!!.id=="b")
            assertTrue(db.usuarioDao().buscarCandidatosEmail("dup@exemplo.org").size==2)
            assertTrue(runCatching{repo.criarUsuarioLocal(user(email="dup@exemplo.org"))}.isFailure)
            db.usuarioDao().atualizar(b.copy(senha=a.senha)) // fixture de ambiguidade, sem tocar no banco do aplicativo
            assertNull(repo.autenticar("dup@exemplo.org",p1))
            db.usuarioDao().atualizar(a.copy(excluidoEm="2026-10-17"));db.usuarioDao().atualizar(b.copy(excluidoEm="2026-10-17"))
            assertNull(repo.autenticar("dup@exemplo.org",p1))
            assertNull(repo.buscarUsuario("sem")!!.senha);assertNull(repo.buscarUsuario("ausente"))
        } finally {db.close()}
    }
}
