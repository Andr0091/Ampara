package com.example.ampara.data

import androidx.room.Database
import androidx.room.RoomDatabase
import com.example.ampara.data.dao.CheckinLembreteDao
import com.example.ampara.data.dao.ConfiguracaoSaudacaoDao
import com.example.ampara.data.dao.ConsentimentoDao
import com.example.ampara.data.dao.ConversaAraDao
import com.example.ampara.data.dao.LembreteDao
import com.example.ampara.data.dao.NotificacaoSegurancaDao
import com.example.ampara.data.dao.RedeApoioDao
import com.example.ampara.data.dao.UsuarioDao
import com.example.ampara.data.entity.CheckinLembreteEntity
import com.example.ampara.data.entity.ConfiguracaoSaudacaoEntity
import com.example.ampara.data.entity.ConsentimentoEntity
import com.example.ampara.data.entity.ConversaAraEntity
import com.example.ampara.data.entity.LembreteEntity
import com.example.ampara.data.entity.NotificacaoSegurancaEntity
import com.example.ampara.data.entity.RedeApoioEntity
import com.example.ampara.data.entity.UsuarioEntity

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
    version = 1,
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