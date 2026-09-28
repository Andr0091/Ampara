package com.example.ampara.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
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
    version = 2,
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
