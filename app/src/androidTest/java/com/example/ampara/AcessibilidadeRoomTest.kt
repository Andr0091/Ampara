package com.example.ampara

import androidx.room.Room
import androidx.test.platform.app.InstrumentationRegistry
import com.example.ampara.data.local.AmparaDatabase
import com.example.ampara.data.local.entity.UsuarioEntity
import com.example.ampara.data.repository.UsuarioRepository
import kotlinx.coroutines.runBlocking
import org.junit.Assert.*
import org.junit.Test
import java.util.UUID

class AcessibilidadeRoomTest {
    @Test fun salvarPerfilEFonteSemAlterarPapelOuDadosPessoais() = runBlocking {
        val ctx = InstrumentationRegistry.getInstrumentation().targetContext
        val nome = "acessibilidade-36a-${UUID.randomUUID()}.db"
        var db = Room.databaseBuilder(ctx, AmparaDatabase::class.java, nome).build()
        try {
            val a = UsuarioEntity("a", "Fictício A", "Original", null, null, null, null,
                "deficiencia_visual", "EXTRA_GRANDE", true, false, true, true, "2026", "2026", null, papelLocal = "ASSISTIDO")
            val b = a.copy(id = "b", nome = "Fictício B", perfilAcessibilidade = "idoso", tamanhoFonte = "PEQUENO", altoContraste = false)
            db.usuarioDao().criarSeAusente(a); db.usuarioDao().criarSeAusente(b)
            UsuarioRepository(db.usuarioDao()).atualizarUsuarioLocal(a.copy(
                perfilAcessibilidade = "deficiencia_motora", tamanhoFonte = "GRANDE", modoEscuro = true,
                nome = "Cópia antiga", papelLocal = "CUIDADOR", senha = "valor-indevido"))
            val salvo = db.usuarioDao().buscarPorId(a.id)!!
            assertEquals("deficiencia_motora", salvo.perfilAcessibilidade)
            assertEquals("GRANDE", salvo.tamanhoFonte); assertTrue(salvo.altoContraste); assertTrue(salvo.modoEscuro)
            assertEquals(a.papelLocal, salvo.papelLocal); assertEquals(a.nome, salvo.nome); assertNull(salvo.senha)
            assertEquals(b, db.usuarioDao().buscarPorId(b.id))
            db.close()
            db = Room.databaseBuilder(ctx, AmparaDatabase::class.java, nome).build()
            assertEquals(salvo, db.usuarioDao().buscarPorId(a.id))
        } finally { db.close() } // Banco fictício separado; nenhum arquivo é apagado.
    }
}
