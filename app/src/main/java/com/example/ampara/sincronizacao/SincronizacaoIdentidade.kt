package com.example.ampara.sincronizacao

import android.content.Context
import androidx.work.*
import com.example.ampara.data.local.SessaoManager
import com.example.ampara.data.local.dao.UsuarioDao
import com.example.ampara.data.remote.PersistenciaIdentidadeOnline
import com.example.ampara.data.repository.IdentidadeOnlineRepository
import com.example.ampara.data.repository.UsuarioRepository
import dagger.hilt.EntryPoint
import dagger.hilt.InstallIn
import dagger.hilt.android.EntryPointAccessors
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.collectLatest
import java.util.concurrent.TimeUnit
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class SincronizacaoIdentidade @Inject constructor(
    @ApplicationContext private val context: Context,
    cofre: PersistenciaIdentidadeOnline,
    usuarios: UsuarioRepository,
    remoto: IdentidadeOnlineRepository,
    private val sessao: SessaoManager,
    private val dao: UsuarioDao
) {
    val motor = MotorIdentidade(cofre, usuarios, remoto) { sessao.usuarioIdAtual }
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private var iniciado = false
    @Synchronized fun iniciar() {
        if (iniciado) return
        iniciado = true
        scope.launch {
            sessao.usuarioIdState.collectLatest { id ->
                if (!id.isNullOrBlank()) dao.observarPorId(id).collectLatest {
                    // Cofre ilegível bloqueia somente a integração online; nunca a sessão local.
                    runCatching {
                        motor.verificarAlteracaoLocal(id)
                        agendar(id)
                    }.onFailure { if (it is CancellationException) throw it }
                }
            }
        }
    }
    suspend fun agendar(id: String) = withContext(Dispatchers.IO) {
        val pedido = motor.estados.value[id] ?: return@withContext
        if (pedido.estado !in setOf("PENDENTE", "ENVIANDO", "AGUARDANDO_CONTA")) return@withContext
        val requisicao = OneTimeWorkRequestBuilder<IdentidadeWorker>()
            .setInputData(workDataOf("local" to id))
            .setConstraints(Constraints.Builder().setRequiredNetworkType(NetworkType.CONNECTED).build())
            .setBackoffCriteria(BackoffPolicy.EXPONENTIAL, 30, TimeUnit.SECONDS).build()
        WorkManager.getInstance(context).enqueueUniqueWork("identidade-minima-$id", ExistingWorkPolicy.APPEND_OR_REPLACE, requisicao).result.get(10, TimeUnit.SECONDS)
    }
    /** Confirma somente o commit local; nenhuma chamada de rede participa da navegação. */
    suspend fun registrarCadastro(id: String, papel: String, autorizado: Boolean) = withContext(Dispatchers.IO) {
        if (autorizado) {
            motor.autorizar(id, papel)
            check(motor.estados.value[id]?.estado != "BLOQUEADO")
        } else motor.manterDecisaoCadastro(id)
        // O pedido cifrado já é durável. A inicialização também recupera eventual falha de enqueue.
        scope.launch { runCatching { agendar(id) }.onFailure { if (it is CancellationException) throw it } }
    }
    suspend fun autorizar(id: String, papel: String) {
        motor.autorizar(id, papel) // commit atômico primeiro; não afirmar sucesso se falhar.
        agendar(id)
    }
}

@EntryPoint
@InstallIn(SingletonComponent::class)
interface DependenciasSincronizacao { fun sincronizacaoIdentidade(): SincronizacaoIdentidade }

class IdentidadeWorker(context: Context, parametros: WorkerParameters) : CoroutineWorker(context, parametros) {
    override suspend fun doWork(): Result {
        val id = inputData.getString("local") ?: return Result.failure()
        return try {
            val sync = EntryPointAccessors.fromApplication(applicationContext, DependenciasSincronizacao::class.java).sincronizacaoIdentidade()
            if (sync.motor.executar(id)) Result.success() else Result.retry()
        } catch (e: CancellationException) { throw e
        } catch (_: Exception) {
            // Não apagar pedido nem expor erro bruto que possa conter headers ou tokens.
            if (runAttemptCount < 8) Result.retry() else Result.failure()
        }
    }
}
