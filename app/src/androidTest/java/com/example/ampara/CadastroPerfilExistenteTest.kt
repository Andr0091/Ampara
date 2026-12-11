package com.example.ampara

import androidx.test.platform.app.InstrumentationRegistry
import dagger.hilt.android.EntryPointAccessors
import kotlinx.coroutines.runBlocking
import org.junit.Assert.*
import org.junit.Test

/** Exclusivamente restauração e SELECT da fixture existente: nenhum caminho chama signup. */
class CadastroPerfilExistenteTest {
    @Test fun releituraRealConfirmaMesmoVinculoSemCriarIdentidade():Unit=runBlocking {
        val inst=InstrumentationRegistry.getInstrumentation()
        check(InstrumentationRegistry.getArguments().getString("avdIsolado")=="Ampara_Integrada27")
        val c=EntryPointAccessors.fromApplication(inst.targetContext,ComponentesTesteAlarmes::class.java)
        val antes=c.cofre().ler()
        val local=checkNotNull(antes.donoLocal) { "Fixture protegida ausente; não criar substituta" }
        val remoto=checkNotNull(antes.vinculos[local])
        val usuario=checkNotNull(c.banco().usuarioDao().buscarPorId(local))
        check(antes.sessao!=null && remoto!=local)
        val sessao=c.sessao().usuarioIdAtual
        val modo=c.sessao().modoApoiadorAtivo
        try {
            c.sessao().usuarioIdAtual=local
            assertTrue(c.online().verificar(local).confirmado)
            val perfil=checkNotNull(c.servicoOnline().buscarPerfil(remoto))
            assertEquals(local,perfil.idLocal);assertEquals(remoto,perfil.id)
            assertTrue(c.online().verificar(local).confirmado)
            assertEquals(antes.remotoId,c.cofre().ler().remotoId)
            assertEquals(antes.vinculos,c.cofre().ler().vinculos)
            assertTrue("Room alterado durante a consulta online",usuario==c.banco().usuarioDao().buscarPorId(local))
            inst.sendStatus(0,android.os.Bundle().apply { putString("evidencia","Supabase real: SELECT/reabertura lógica confirmados; mesmo vínculo; nenhuma criação; Room inalterado") })
        } finally {
            c.sessao().usuarioIdAtual=sessao;c.sessao().modoApoiadorAtivo=modo
        }
    }
}
