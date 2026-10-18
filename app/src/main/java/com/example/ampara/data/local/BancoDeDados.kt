package com.example.ampara.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import com.example.ampara.data.local.dao.CheckinLembreteDao
import com.example.ampara.data.local.dao.ConfiguracaoSaudacaoDao
import com.example.ampara.data.local.dao.ConsentimentoDao
import com.example.ampara.data.local.dao.ConversaAraDao
import com.example.ampara.data.local.dao.LembreteDao
import com.example.ampara.data.local.dao.NotificacaoSegurancaDao
import com.example.ampara.data.local.dao.RedeApoioDao
import com.example.ampara.data.local.dao.UsuarioDao
import com.example.ampara.data.local.entity.CheckinLembreteEntity
import com.example.ampara.data.local.entity.ConfiguracaoSaudacaoEntity
import com.example.ampara.data.local.entity.ConsentimentoEntity
import com.example.ampara.data.local.entity.ConversaAraEntity
import com.example.ampara.data.local.entity.LembreteEntity
import com.example.ampara.data.local.entity.NotificacaoSegurancaEntity
import com.example.ampara.data.local.entity.RedeApoioEntity
import com.example.ampara.data.local.entity.UsuarioEntity

val MIGRATION_1_2 = object : Migration(1, 2) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL("ALTER TABLE usuarios ADD COLUMN senha TEXT DEFAULT NULL")
    }
}

val MIGRATION_2_3 = object : Migration(2, 3) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL("ALTER TABLE configuracoes_saudacao ADD COLUMN respostasEmVoz INTEGER NOT NULL DEFAULT 1")

        db.execSQL("""
            DELETE FROM configuracoes_saudacao 
            WHERE rowid NOT IN (
                SELECT MAX(rowid) FROM configuracoes_saudacao GROUP BY usuarioId
            )
        """.trimIndent())

        db.execSQL("CREATE UNIQUE INDEX IF NOT EXISTS index_configuracoes_saudacao_usuarioId ON configuracoes_saudacao(usuarioId)")
    }
}

val MIGRATION_3_4 = object : Migration(3, 4) {
    override fun migrate(db: SupportSQLiteDatabase) {
        try {
            db.execSQL("ALTER TABLE configuracoes_saudacao ADD COLUMN respostasEmVoz INTEGER NOT NULL DEFAULT 1")
        } catch (_: Exception) {
        }

        db.execSQL("""
            DELETE FROM configuracoes_saudacao 
            WHERE rowid NOT IN (
                SELECT MAX(rowid) FROM configuracoes_saudacao GROUP BY usuarioId
            )
        """.trimIndent())

        db.execSQL("CREATE UNIQUE INDEX IF NOT EXISTS index_configuracoes_saudacao_usuarioId ON configuracoes_saudacao(usuarioId)")
    }
}

val MIGRATION_4_5 = object : Migration(4, 5) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL("ALTER TABLE usuarios ADD COLUMN email TEXT")

        db.execSQL(
            """
        UPDATE usuarios
        SET email = telefone, telefone = NULL
        WHERE telefone LIKE '%@%' AND email IS NULL
        """.trimIndent()
        )
    }
}

val MIGRATION_5_6 = object : Migration(5, 6) {
    override fun migrate(db: SupportSQLiteDatabase) {
        try {
            db.execSQL("ALTER TABLE usuarios ADD COLUMN modoEscuro INTEGER NOT NULL DEFAULT 0")
        } catch (_: Exception) {
        }
    }
}

val MIGRATION_6_7 = object : Migration(6, 7) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL("ALTER TABLE lembretes ADD COLUMN inicioVersao TEXT DEFAULT NULL")
        listOf("nomeLembrete", "tipoLembrete", "dosagemLembrete", "observacoesLembrete").forEach {
            db.execSQL("ALTER TABLE checkins_lembretes ADD COLUMN $it TEXT DEFAULT NULL")
        }
    }
}

val MIGRATION_7_8 = object : Migration(7, 8) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL("ALTER TABLE usuarios ADD COLUMN papelLocal TEXT DEFAULT NULL")
        // Room executa a migração na transação de upgrade: nenhuma conversão parcial.
        // v7 só armazenava senhas em texto puro; converter todas, mesmo sem login.
        db.query("SELECT id, senha FROM usuarios WHERE senha IS NOT NULL").use { cursor ->
            while (cursor.moveToNext()) {
                val id = cursor.getString(0)
                val senha = cursor.getString(1)
                val protegida = if (senha.isBlank()) null else
                    com.example.ampara.seguranca.CredenciaisLocais.proteger(senha)
                db.execSQL("UPDATE usuarios SET senha = ? WHERE id = ?", arrayOf(protegida, id))
            }
        }
    }
}

@Database(
    entities = [
        CheckinLembreteEntity::class,
        ConfiguracaoSaudacaoEntity::class,
        ConsentimentoEntity::class,
        ConversaAraEntity::class,
        LembreteEntity::class,
        NotificacaoSegurancaEntity::class,
        RedeApoioEntity::class,
        UsuarioEntity::class
    ],
    version = 8,
    exportSchema = false
)
abstract class AmparaDatabase : RoomDatabase() {
    abstract fun checkinLembreteDao(): CheckinLembreteDao
    abstract fun configuracaoSaudacaoDao(): ConfiguracaoSaudacaoDao
    abstract fun consentimentoDao(): ConsentimentoDao
    abstract fun conversaAraDao(): ConversaAraDao
    abstract fun lembreteDao(): LembreteDao
    abstract fun notificacaoSegurancaDao(): NotificacaoSegurancaDao
    abstract fun redeApoioDao(): RedeApoioDao
    abstract fun usuarioDao(): UsuarioDao
}
