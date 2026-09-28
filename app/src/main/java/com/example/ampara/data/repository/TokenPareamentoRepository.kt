package com.example.ampara.data.repository

import com.example.ampara.model.TokenPareamento
import io.github.jan.supabase.SupabaseClient
import io.github.jan.supabase.postgrest.postgrest
import io.github.jan.supabase.postgrest.rpc
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class TokenPareamentoRepository @Inject constructor(
    private val supabase: SupabaseClient,
) {
    suspend fun gerarTokenPareamento(
        usuarioId: String,
    ): TokenPareamento {
        return supabase.postgrest
            .rpc(
                function = "gerar_token_pareamento",
                parameters = mapOf(
                    "p_gerado_por" to usuarioId,
                ),
            )
            .decodeSingle()
    }
}
