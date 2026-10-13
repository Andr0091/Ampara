package com.example.ampara

import androidx.sqlite.db.SupportSQLiteDatabase
import androidx.sqlite.db.framework.FrameworkSQLiteOpenHelperFactory
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.example.ampara.data.local.MIGRATION_4_5
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class MigrationTest {

    @Test
    fun testRealMigration4Para5() {
        val context = InstrumentationRegistry.getInstrumentation().targetContext

        val db = FrameworkSQLiteOpenHelperFactory().create(
            androidx.sqlite.db.SupportSQLiteOpenHelper.Configuration.builder(context)
                .name(null)
                .callback(object : androidx.sqlite.db.SupportSQLiteOpenHelper.Callback(4) {
                    override fun onCreate(db: SupportSQLiteDatabase) {
                        db.execSQL("""
                            CREATE TABLE IF NOT EXISTS usuarios (
                                id TEXT NOT NULL PRIMARY KEY,
                                nome TEXT NOT NULL,
                                sobrenome TEXT NOT NULL,
                                dataNascimento TEXT,
                                telefone TEXT,
                                senha TEXT,
                                perfilAcessibilidade TEXT NOT NULL,
                                tamanhoFonte TEXT NOT NULL,
                                altoContraste INTEGER NOT NULL,
                                biometriaHabilitada INTEGER NOT NULL,
                                modoAssistidoAtivo INTEGER NOT NULL,
                                onBoardingConcluido INTEGER NOT NULL,
                                criadoEm TEXT NOT NULL,
                                atualizadoEm TEXT NOT NULL,
                                excluidoEm TEXT
                            )
                        """.trimIndent())
                    }

                    override fun onUpgrade(db: SupportSQLiteDatabase, oldVersion: Int, newVersion: Int) {}
                }).build()
        ).writableDatabase

        db.execSQL(
            """
    INSERT INTO usuarios (
        id, nome, sobrenome, telefone, senha,
        perfilAcessibilidade, tamanhoFonte, altoContraste,
        biometriaHabilitada, modoAssistidoAtivo,
        onBoardingConcluido, criadoEm, atualizadoEm
    )
    VALUES (
        'u1', 'João', 'Silva', 'joao.antigo@exemplo.com',
        'senha-teste', 'idoso', 'MEDIO', 0, 0, 1, 1,
        '2026-01-01', '2026-01-01'
    )
    """.trimIndent()
        )

        db.execSQL("""
            INSERT INTO usuarios (id, nome, sobrenome, telefone, perfilAcessibilidade, tamanhoFonte, altoContraste, biometriaHabilitada, modoAssistidoAtivo, onBoardingConcluido, criadoEm, atualizadoEm)
            VALUES ('u2', 'Maria', 'Costa', '11999998888', 'idoso', 'MEDIO', 0, 0, 1, 1, '2026-01-01', '2026-01-01')
        """.trimIndent())

        MIGRATION_4_5.migrate(db)

        val cursor1 = db.query(
            """
    SELECT id, nome, sobrenome, email, telefone, senha
    FROM usuarios
    WHERE id = 'u1'
    """.trimIndent()
        )

        assertTrue(cursor1.moveToFirst())

        assertEquals("u1", cursor1.getString(cursor1.getColumnIndexOrThrow("id")))
        assertEquals("João", cursor1.getString(cursor1.getColumnIndexOrThrow("nome")))
        assertEquals("Silva", cursor1.getString(cursor1.getColumnIndexOrThrow("sobrenome")))
        assertEquals(
            "joao.antigo@exemplo.com",
            cursor1.getString(cursor1.getColumnIndexOrThrow("email"))
        )
        assertTrue(cursor1.isNull(cursor1.getColumnIndexOrThrow("telefone")))
        assertEquals(
            "senha-teste",
            cursor1.getString(cursor1.getColumnIndexOrThrow("senha"))
        )

        cursor1.close()

        val cursor2 = db.query("SELECT email, telefone FROM usuarios WHERE id = 'u2'")
        assertTrue(cursor2.moveToFirst())
        assertEquals("11999998888", cursor2.getString(cursor2.getColumnIndexOrThrow("telefone")))
        assertTrue(cursor2.isNull(cursor2.getColumnIndexOrThrow("email")))
        cursor2.close()

        db.close()
    }
}
