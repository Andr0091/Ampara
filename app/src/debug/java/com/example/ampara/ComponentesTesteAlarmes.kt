package com.example.ampara

import com.example.ampara.alarmes.AlarmesLocais
import com.example.ampara.data.local.*
import dagger.hilt.EntryPoint
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

// Acesso ao componente real apenas no APK debug, para validação instrumentada.
@EntryPoint @InstallIn(SingletonComponent::class)
interface ComponentesTesteAlarmes {
    fun clienteOnline(): io.github.jan.supabase.SupabaseClient
    fun cofre(): com.example.ampara.data.remote.CofreIdentidadeOnline
    fun servicoOnline(): com.example.ampara.data.remote.ServicoIdentidadeOnline
    fun online(): com.example.ampara.data.repository.IdentidadeOnlineRepository
    fun sincronizacao(): com.example.ampara.sincronizacao.SincronizacaoIdentidade
    fun banco(): AmparaDatabase
    fun sessao(): SessaoManager
    fun alarmes(): AlarmesLocais
}

