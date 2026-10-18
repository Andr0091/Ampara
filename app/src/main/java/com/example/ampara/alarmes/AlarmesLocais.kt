package com.example.ampara.alarmes

import android.app.*
import android.content.*
import android.net.Uri
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import com.example.ampara.MainActivity
import com.example.ampara.R
import com.example.ampara.data.local.AmparaDatabase
import com.example.ampara.data.local.SessaoManager
import com.example.ampara.model.Ocorrencia
import com.example.ampara.model.Ocorrencias
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import java.time.*
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AlarmesLocais @Inject constructor(
    @ApplicationContext private val contexto: Context,
    private val db: AmparaDatabase,
    private val sessao: SessaoManager
) {
    companion object {
        const val CANAL = "lembretes_locais_v1"
        const val DISPARAR = "com.example.ampara.DISPARAR_LEMBRETE"
        const val ABRIR = "com.example.ampara.ABRIR_OCORRENCIA"
    }
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private val mutex = Mutex()
    private val alarmes = contexto.getSystemService(AlarmManager::class.java)
    private val notificacoes = contexto.getSystemService(NotificationManager::class.java)
    // Apenas índices de operações do Android e deduplicação. Nunca são a fonte da programação.
    private val prefs = contexto.getSharedPreferences("ampara_alarmes", Context.MODE_PRIVATE)
    private val sessaoPrefs = contexto.getSharedPreferences("ampara_sessao_prefs", Context.MODE_PRIVATE)
    private fun usuario() = sessaoPrefs.getString("usuario_id_atual", null)
    private fun conjunto(chave: String) = prefs.getStringSet(chave, emptySet()).orEmpty().toSet()
    private fun gravar(chave: String, valores: Set<String>) { check(prefs.edit().putStringSet(chave, valores).commit()) }
    private var iniciado = false
    private val listener = SharedPreferences.OnSharedPreferenceChangeListener { _, chave ->
        if (chave == null || chave == "usuario_id_atual") {
            // Não deixar conteúdo da conta anterior visível enquanto Room carrega a próxima.
            notificacoes.activeNotifications.filter { it.tag?.startsWith("ampara:") == true }
                .forEach { notificacoes.cancel(it.tag, it.id) }
            scope.launch { runCatching { reconciliar() }.onFailure { android.util.Log.e("AMPARA_ALARME", "Reconciliação indisponível") } }
        }
    }

    @OptIn(kotlinx.coroutines.ExperimentalCoroutinesApi::class)
    fun iniciar() {
        if (iniciado) return
        iniciado = true
        criarCanal()
        sessaoPrefs.registerOnSharedPreferenceChangeListener(listener)
        scope.launch {
            sessao.usuarioIdState.flatMapLatest { id ->
                if (id.isNullOrBlank()) flowOf(Unit) else combine(
                    db.lembreteDao().observar(id), db.checkinLembreteDao().observar(id),
                    db.usuarioDao().observarPorId(id)
                ) { _, _, _ -> Unit }
            }.catch { android.util.Log.e("AMPARA_ALARME", "Observação local indisponível") }
                .collect { runCatching { reconciliar() }.onFailure { android.util.Log.e("AMPARA_ALARME", "Reconciliação indisponível") } }
        }
    }

    fun criarCanal() {
        notificacoes.createNotificationChannel(NotificationChannel(CANAL, "Lembretes", NotificationManager.IMPORTANCE_HIGH).apply {
            description = "Avisos das programações locais do Planner"
            enableVibration(true)
            lockscreenVisibility = Notification.VISIBILITY_PRIVATE
            // Som padrão de notificação e escolhas posteriores do usuário pertencem ao Android.
        })
    }
    fun exatosPermitidos() = Build.VERSION.SDK_INT < 31 || alarmes.canScheduleExactAlarms()
    fun avisosPermitidos() = NotificationManagerCompat.from(contexto).areNotificationsEnabled() &&
        notificacoes.getNotificationChannel(CANAL)?.importance != NotificationManager.IMPORTANCE_NONE

    private fun uri(o: Ocorrencia, revisao: String, instante: Instant): Uri = Uri.Builder()
        .scheme("ampara-alarme").authority("local").appendPath(o.usuarioId).appendPath(o.lembreteId)
        .appendPath(o.previstaOriginal).appendQueryParameter("r", revisao)
        .appendQueryParameter("at", instante.toEpochMilli().toString()).build()
    private fun operacao(uri: Uri) = PendingIntent.getBroadcast(contexto, 0,
        Intent(contexto, AlarmeReceiver::class.java).setAction(DISPARAR).setData(uri),
        PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)
    private fun cancelar(valor: String) { val pi = operacao(Uri.parse(valor)); alarmes.cancel(pi); pi.cancel() }

    private suspend fun validar(uri: Uri): Ocorrencia? {
        if (uri.scheme != "ampara-alarme" || uri.authority != "local" || uri.pathSegments.size != 3) return null
        val (dono, id, data) = uri.pathSegments
        if (usuario() != dono) return null
        val user = db.usuarioDao().buscarPorId(dono) ?: return null
        if (user.excluidoEm != null || !user.onBoardingConcluido) return null
        val l = db.lembreteDao().buscarPorId(id) ?: return null
        if (l.usuarioId != dono || !l.ativo || l.atualizadoEm != uri.getQueryParameter("r")) return null
        val prevista = runCatching { LocalDateTime.parse(data) }.getOrNull() ?: return null
        val o = Ocorrencias.emData(l, prevista.toLocalDate())?.takeIf { it.prevista == prevista } ?: return null
        if (!ProgramacaoAlarmes.pendente(o, db.checkinLembreteDao().buscarPorUsuario(dono))) return null
        return o.takeIf { usuario() == dono }
    }

    suspend fun reconciliar(descartarVencidos: Boolean = false) = mutex.withLock { reconciliarInterno(descartarVencidos) }

    private suspend fun reconciliarInterno(descartarVencidos: Boolean) {
        criarCanal()
        val agora = Instant.now()
        val fuso = ZoneId.systemDefault()
        val anteriores = conjunto("agendados")
        val enviados = conjunto("enviados")
        val desejados = mutableSetOf<String>()
        val id = usuario()
        val user = id?.let { db.usuarioDao().buscarPorId(it) }
        if (user != null && user.excluidoEm == null && user.onBoardingConcluido) {
            val registros = db.checkinLembreteDao().buscarPorUsuario(user.id)
            for (l in db.lembreteDao().buscarAtivosPorUsuario(user.id)) {
                // Mantém apenas um disparo atrasado já agendado, por até uma hora.
                // Boot/mudança de relógio nunca recuperam avisos vencidos.
                val emTransito = if (descartarVencidos) null else anteriores.firstOrNull { valor ->
                    val u = Uri.parse(valor)
                    val at = u.getQueryParameter("at")?.toLongOrNull()?.let(Instant::ofEpochMilli)
                    u.pathSegments.getOrNull(1) == l.id && at != null && at <= agora &&
                        Duration.between(at, agora) <= Duration.ofHours(1) && validar(u)?.id?.let { it !in enviados } == true
                }
                if (emTransito != null) desejados += emTransito
                else ProgramacaoAlarmes.proxima(l, registros, enviados, agora, fuso)?.let {
                    desejados += uri(it, l.atualizadoEm, ProgramacaoAlarmes.instante(it.prevista!!, fuso)).toString()
                }
            }
        }
        // Persistir antes de registrar no SO permite recuperação após morte do processo.
        gravar("agendados", desejados)
        (anteriores - desejados).forEach(::cancelar)
        for (valor in desejados) {
            val u = Uri.parse(valor)
            val quando = u.getQueryParameter("at")!!.toLong()
            if (quando <= agora.toEpochMilli()) continue // entrega que já está em trânsito
            val pi = operacao(u)
            try {
                if (exatosPermitidos()) alarmes.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, quando, pi)
                else alarmes.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, quando, pi)
            } catch (_: SecurityException) {
                // A permissão especial pode ser revogada entre a consulta e a chamada.
                alarmes.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, quando, pi)
            }
        }
        for (valor in conjunto("visiveis")) {
            if (validar(Uri.parse(valor)) == null) {
                val u = Uri.parse(valor)
                val tag = tag(u)
                notificacoes.cancel(tag, 1)
                gravar("visiveis", conjunto("visiveis") - valor)
            }
        }
    }

    private fun tag(u: Uri) = "ampara:" + u.pathSegments.joinToString("|")

    suspend fun receber(uri: Uri) = mutex.withLock {
        val valor = uri.toString()
        if (valor !in conjunto("agendados")) return@withLock
        val o = validar(uri)
        val at = uri.getQueryParameter("at")?.toLongOrNull()?.let(Instant::ofEpochMilli)
        val agora = Instant.now()
        if (o != null && at != null && agora >= at && Duration.between(at, agora) <= Duration.ofHours(1) &&
            ProgramacaoAlarmes.instante(o.prevista!!, ZoneId.systemDefault()) == at && o.id !in conjunto("enviados")) {
            // Commit antecede notify: evita duplicação mesmo se o processo morrer logo depois.
            gravar("enviados", conjunto("enviados") + o.id)
            if (avisosPermitidos() && usuario() == o.usuarioId) {
                val abrir = PendingIntent.getActivity(contexto, 0, Intent(contexto, MainActivity::class.java)
                    .setAction(ABRIR).setData(uri).addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP),
                    PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)
                val publico = NotificationCompat.Builder(contexto, CANAL).setSmallIcon(R.drawable.ic_lembrete_notificacao)
                    .setContentTitle("Ampara").setContentText("Você tem um lembrete. Abra o aplicativo.").build()
                val aviso = NotificationCompat.Builder(contexto, CANAL).setSmallIcon(R.drawable.ic_lembrete_notificacao)
                    .setContentTitle(o.nome ?: "Lembrete")
                    .setContentText("Horário programado: ${o.prevista.toLocalTime()}")
                    .setContentIntent(abrir).setAutoCancel(true).setOnlyAlertOnce(true)
                    .setVisibility(NotificationCompat.VISIBILITY_PRIVATE).setPublicVersion(publico)
                    .setCategory(NotificationCompat.CATEGORY_REMINDER).build()
                try {
                    gravar("visiveis", conjunto("visiveis") + valor)
                    notificacoes.notify(tag(uri), 1, aviso)
                    // Uma troca de sessão concorrente não deve deixar conteúdo antigo na bandeja.
                    if (usuario() != o.usuarioId) notificacoes.cancel(tag(uri), 1)
                } catch (_: SecurityException) { /* Notificação revogada durante a entrega. */ }
            }
        }
        gravar("agendados", conjunto("agendados") - valor)
        reconciliarInterno(false)
    }

    suspend fun abrirValidada(intent: Intent): Ocorrencia? = mutex.withLock {
        if (intent.action != ABRIR) return@withLock null
        intent.data?.let { validar(it) }
    }
}
