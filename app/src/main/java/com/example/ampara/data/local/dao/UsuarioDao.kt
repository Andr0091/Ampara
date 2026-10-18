package com.example.ampara.data.local.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import androidx.room.Transaction
import com.example.ampara.data.local.entity.UsuarioEntity

@Dao
interface UsuarioDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun inserir(usuario: UsuarioEntity)

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun inserirNovo(usuario: UsuarioEntity)

    @Transaction
    suspend fun criarSeAusente(usuario: UsuarioEntity): UsuarioEntity {
        val existente = buscarPorId(usuario.id)
        if (existente != null) {
            check(existente == usuario) { "Este ID já pertence a um cadastro diferente. Nenhum dado foi substituído." }
            return existente
        }
        usuario.email?.let { email ->
            check(buscarCandidatosEmail(email).isEmpty()) { "Não foi possível cadastrar com este e-mail. Utilize outro endereço ou entre na conta existente." }
        }
        inserirNovo(usuario)
        return checkNotNull(buscarPorId(usuario.id)) { "Não foi possível confirmar a criação do usuário." }
            .also { check(it == usuario) { "A criação do usuário não foi confirmada no banco." } }
    }

    @Transaction
    suspend fun atualizarNoOnboarding(
        idEsperado: String,
        aplicarAlteracoes: (UsuarioEntity) -> UsuarioEntity
    ): UsuarioEntity {
        val existente = checkNotNull(buscarPorId(idEsperado)) { "Usuário não encontrado. Tente novamente sem criar outro cadastro." }
        check(existente.id == idEsperado && existente.excluidoEm == null) { "Usuário indisponível para concluir o onboarding." }
        val atualizado = aplicarAlteracoes(existente)
        check(existente.papelLocal == null || atualizado.papelLocal == existente.papelLocal) { "O papel já confirmado não pode ser alterado neste fluxo." }
        check(atualizado.email == existente.email) { "O onboarding não pode trocar a credencial de acesso." }
        check(atualizado.id == existente.id && atualizado.senha == existente.senha) { "O onboarding não pode alterar a identidade ou senha." }
        check(atualizar(atualizado) == 1) { "Não foi possível atualizar o usuário existente." }
        return checkNotNull(buscarPorId(idEsperado)) { "Não foi possível confirmar a atualização do usuário." }
            .also { check(it == atualizado) { "A atualização do usuário não foi confirmada no banco." } }
    }

    @Transaction
    suspend fun atualizarDadosPessoais(
        id: String, nome: String, sobrenome: String, telefone: String?, atualizadoEm: String
    ): UsuarioEntity {
        val atual = checkNotNull(buscarPorId(id)) { "Usuário não encontrado." }
        check(atual.excluidoEm == null) { "Conta indisponível." }
        check(atual.senha.isNullOrBlank() || telefone == atual.telefone) {
            "O telefone usado para acesso não pode ser alterado nesta tela."
        }
        val novo = atual.copy(nome = nome, sobrenome = sobrenome, telefone = telefone, atualizadoEm = atualizadoEm)
        check(atualizar(novo) == 1) { "Não foi possível atualizar o cadastro." }
        return checkNotNull(buscarPorId(id)).also {
            check(it == novo) { "A gravação não foi confirmada." }
        }
    }

    @Query("SELECT * FROM usuarios WHERE id = :id")
    fun observarPorId(id: String): kotlinx.coroutines.flow.Flow<UsuarioEntity?>

    @Query("SELECT * FROM usuarios WHERE id = :id")
    suspend fun buscarPorId(id: String): UsuarioEntity?

    @Query("SELECT * FROM usuarios WHERE lower(trim(email)) = :email ORDER BY id")
    suspend fun buscarCandidatosEmail(email: String): List<UsuarioEntity>

    @Transaction
    suspend fun atualizarPreferencias(usuario: UsuarioEntity): Int {
        val atual = buscarPorId(usuario.id) ?: return 0
        check(atual.excluidoEm == null)
        // Não reaplicar credenciais ou dados pessoais de uma cópia antiga da UI.
        return atualizar(atual.copy(excluidoEm = usuario.excluidoEm ?: atual.excluidoEm, tamanhoFonte = usuario.tamanhoFonte, altoContraste = usuario.altoContraste,
            biometriaHabilitada = usuario.biometriaHabilitada, modoEscuro = usuario.modoEscuro,
            perfilAcessibilidade = usuario.perfilAcessibilidade,
            atualizadoEm = usuario.atualizadoEm))
    }

    @Update
    suspend fun atualizar(usuario: UsuarioEntity): Int
    @Delete
    suspend fun excluir(usuario: UsuarioEntity)
}
