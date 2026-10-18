package com.example.ampara.di

import android.content.Context
import androidx.room.Room
import com.example.ampara.data.local.AmparaDatabase
import com.example.ampara.data.local.MIGRATION_1_2
import com.example.ampara.data.local.MIGRATION_2_3
import com.example.ampara.data.local.MIGRATION_3_4
import com.example.ampara.data.local.MIGRATION_4_5
import com.example.ampara.data.local.MIGRATION_5_6
import com.example.ampara.data.local.MIGRATION_7_8
import com.example.ampara.data.local.MIGRATION_6_7
import com.example.ampara.data.local.dao.CheckinLembreteDao
import com.example.ampara.data.local.dao.ConfiguracaoSaudacaoDao
import com.example.ampara.data.local.dao.ConsentimentoDao
import com.example.ampara.data.local.dao.ConversaAraDao
import com.example.ampara.data.local.dao.LembreteDao
import com.example.ampara.data.local.dao.NotificacaoSegurancaDao
import com.example.ampara.data.local.dao.RedeApoioDao
import com.example.ampara.data.local.dao.UsuarioDao
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    @Provides
    @Singleton
    fun provideDatabase(
        @ApplicationContext context: Context
    ): AmparaDatabase {
        return Room.databaseBuilder(
            context,
            AmparaDatabase::class.java,
            "ampara_database"
        )
        .addMigrations(MIGRATION_1_2, MIGRATION_2_3, MIGRATION_3_4, MIGRATION_4_5, MIGRATION_5_6, MIGRATION_6_7, MIGRATION_7_8)
        .build()
    }

    @Provides
    fun provideUsuarioDao(
        database: AmparaDatabase
    ): UsuarioDao {
        return database.usuarioDao()
    }

    @Provides
    fun provideCheckinLembreteDao(
        database: AmparaDatabase
    ): CheckinLembreteDao{
        return database.checkinLembreteDao()
    }

    @Provides
    fun provideConfiguracaoSaudacaoDao(
        database: AmparaDatabase
    ): ConfiguracaoSaudacaoDao {
        return database.configuracaoSaudacaoDao()
    }

    @Provides
    fun provideConsentimentoDao(
        database: AmparaDatabase
    ): ConsentimentoDao {
        return database.consentimentoDao()
    }

    @Provides
    fun provideConversaAraDao(
        database: AmparaDatabase
    ): ConversaAraDao {
        return database.conversaAraDao()
    }

    @Provides
    fun provideLembreteDao(
        database: AmparaDatabase
    ): LembreteDao {
        return database.lembreteDao()
    }

    @Provides
    fun provideNotificacaoSegurancaDao(
        database: AmparaDatabase
    ): NotificacaoSegurancaDao {
        return database.notificacaoSegurancaDao()
    }

    @Provides
    fun provideRedeApoioDao(
        database: AmparaDatabase
    ): RedeApoioDao {
        return database.redeApoioDao()
    }
}
