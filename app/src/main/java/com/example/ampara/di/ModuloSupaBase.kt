package com.example.ampara.di

import com.example.ampara.BuildConfig
import com.example.ampara.data.remote.CofreIdentidadeOnline
import com.example.ampara.data.remote.PersistenciaIdentidadeOnline
import com.example.ampara.data.remote.ServicoIdentidadeOnline
import com.example.ampara.data.remote.ServicoSupabaseIdentidade
import com.example.ampara.data.remote.configuracaoSupabaseValida
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import io.github.jan.supabase.SupabaseClient
import io.github.jan.supabase.auth.Auth
import io.github.jan.supabase.auth.auth
import io.github.jan.supabase.createSupabaseClient
import io.github.jan.supabase.postgrest.Postgrest
import io.github.jan.supabase.postgrest.postgrest
import io.github.jan.supabase.logging.LogLevel
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object SupabaseModule {
    private const val SUPABASE_URL = BuildConfig.SUPABASE_URL
    private const val SUPABASE_KEY = BuildConfig.SUPABASE_PUBLISHABLE_KEY

    @Provides
    @Singleton
    fun provideSupabaseClient(cofre: CofreIdentidadeOnline): SupabaseClient {
        check(configuracaoSupabaseValida(SUPABASE_URL, SUPABASE_KEY)) { "Conexão online não configurada" }
        return createSupabaseClient(
            supabaseUrl = SUPABASE_URL,
            supabaseKey = SUPABASE_KEY
        ) {
            defaultLogLevel = LogLevel.NONE
            install(Postgrest)
            install(Auth) {
                sessionManager = cofre
                // A carga é aguardada pelo serviço para que erros de armazenamento não escapem
                // em uma coroutine de inicialização do SDK e interrompam o uso local.
                autoLoadFromStorage = false
            }
        }
    }

    @Provides
    @Singleton
    fun provideSupabaseDatabase(client: SupabaseClient): Postgrest {
        return client.postgrest
    }

    @Provides
    @Singleton
    fun provideSupabaseAuth(client: SupabaseClient): Auth {
        return client.auth
    }

    @Provides
    fun providePersistenciaOnline(cofre: CofreIdentidadeOnline): PersistenciaIdentidadeOnline = cofre

    @Provides
    fun provideServicoOnline(servico: ServicoSupabaseIdentidade): ServicoIdentidadeOnline = servico
}
