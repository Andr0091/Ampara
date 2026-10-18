package com.example.ampara.data.remote

import android.content.Context
import android.security.keystore.KeyGenParameterSpec
import android.security.keystore.KeyProperties
import android.util.AtomicFile
import com.example.ampara.BuildConfig
import dagger.hilt.android.qualifiers.ApplicationContext
import io.github.jan.supabase.auth.SessionManager
import io.github.jan.supabase.auth.SettingsSessionManager
import io.github.jan.supabase.auth.user.UserSession
import java.io.File
import java.security.KeyStore
import java.util.Base64
import javax.crypto.Cipher
import javax.crypto.KeyGenerator
import javax.crypto.SecretKey
import javax.crypto.spec.GCMParameterSpec
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import com.russhwolf.settings.Settings

/** Única sessão do SDK; fora de backup e separada do logout local. Falhas nunca apagam o cofre. */
@Singleton
class CofreIdentidadeOnline @Inject constructor(@ApplicationContext context: Context) :
    PersistenciaIdentidadeOnline, SessionManager {
    @Volatile var erroSessao: Boolean = false
        private set

    private val arquivo = AtomicFile(File(context.noBackupFilesDir, "identidade-online.enc"))
    private val json = Json { encodeDefaults = true; ignoreUnknownKeys = true }
    private val projeto = BuildConfig.SUPABASE_URL.trimEnd('/')
    private fun possuiArquivo() = arquivo.baseFile.exists() ||
        File(arquivo.baseFile.path + ".bak").exists() || File(arquivo.baseFile.path + ".new").exists()

    private fun chave(): SecretKey {
        val store = KeyStore.getInstance("AndroidKeyStore").apply { load(null) }
        (store.getKey("ampara_identidade_online_v1", null) as? SecretKey)?.let { return it }
        check(!possuiArquivo()) { "Chave de sessão indisponível" }
        return KeyGenerator.getInstance(KeyProperties.KEY_ALGORITHM_AES, "AndroidKeyStore").apply {
            init(KeyGenParameterSpec.Builder("ampara_identidade_online_v1",
                KeyProperties.PURPOSE_ENCRYPT or KeyProperties.PURPOSE_DECRYPT)
                .setBlockModes(KeyProperties.BLOCK_MODE_GCM)
                .setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE).build())
        }.generateKey()
    }

    @Synchronized
    override fun ler(): RegistroIdentidadeOnline {
        if (!possuiArquivo()) return RegistroIdentidadeOnline(projeto = projeto)
        val bytes = arquivo.openRead().use { it.readBytes() }
        check(bytes.size > 12) { "Sessão protegida indisponível" }
        val cipher = Cipher.getInstance("AES/GCM/NoPadding")
        cipher.init(Cipher.DECRYPT_MODE, chave(), GCMParameterSpec(128, bytes.copyOfRange(0, 12)))
        cipher.updateAAD("ampara-identidade-v1".toByteArray())
        val registro = json.decodeFromString<RegistroIdentidadeOnline>(
            cipher.doFinal(bytes.copyOfRange(12, bytes.size)).decodeToString())
        if (registro.projeto != projeto) {
            check(registro.sessao == null && registro.remotoId == null && !registro.criacaoPendente && registro.vinculos.isEmpty()) {
                "A configuração pertence a outro projeto"
            }
            return registro.copy(projeto = projeto, legadoVerificado = false)
        }
        return registro
    }

    @Synchronized
    override fun alterar(transformar: (RegistroIdentidadeOnline) -> RegistroIdentidadeOnline) {
        val registro = transformar(ler())
        val cipher = Cipher.getInstance("AES/GCM/NoPadding")
        cipher.init(Cipher.ENCRYPT_MODE, chave())
        cipher.updateAAD("ampara-identidade-v1".toByteArray())
        val bytes = cipher.iv + cipher.doFinal(json.encodeToString(registro).toByteArray())
        val stream = arquivo.startWrite()
        try {
            stream.write(bytes)
            arquivo.finishWrite(stream)
        } catch (e: Exception) {
            arquivo.failWrite(stream)
            throw e
        }
    }

    override suspend fun saveSession(session: UserSession) = withContext(Dispatchers.IO) {
        try {
            alterar {
                val id = checkNotNull(session.user?.id) { "Sessão sem identidade" }
                check(it.remotoId == null || it.remotoId == id) { "Outra identidade já está reservada neste aparelho" }
                it.copy(sessao = session, remotoId = id)
            }
            erroSessao = false
        } catch (e: CancellationException) { throw e
        } catch (_: Exception) { erroSessao = true }
    }

    override suspend fun loadSession(): UserSession? = withContext(Dispatchers.IO) {
        try {
            // Migra somente uma sessão legada do mesmo emissor, sem usar seus claims como autorização.
            // O servidor Auth e o perfil protegido por RLS serão consultados antes de confirmar vínculo.
            if (!ler().legadoVerificado) {
                val chaveLegada = "sb-${projeto.replace('/', '-').replace('.', '-')}-session"
                val settings = Settings()
                val legado = SettingsSessionManager(settings = settings, key = chaveLegada)
                val anterior = legado.loadSession()
                check(settings.getStringOrNull(chaveLegada) == null || anterior != null) { "Sessão legada ilegível; criação bloqueada" }
                val protegida = ler().sessao
                check(anterior == null || protegida == null || anterior.user?.id == protegida.user?.id) {
                    "Sessões legada e protegida pertencem a identidades diferentes"
                }
                if (anterior != null && ler().sessao == null) {
                    val partes = anterior.accessToken.split('.')
                    check(partes.size == 3) { "Sessão legada não reconhecida" }
                    val payload = Json.parseToJsonElement(Base64.getUrlDecoder().decode(partes[1]).decodeToString()).jsonObject
                    check(payload["iss"]?.jsonPrimitive?.content == "$projeto/auth/v1") { "Emissor legado diferente" }
                    saveSession(anterior)
                    check(ler().sessao == anterior)
                    legado.deleteSession()
                }
                alterar { it.copy(legadoVerificado = true) }
            }
            val sessao = ler().sessao
            erroSessao = false
            sessao
        } catch (e: CancellationException) { throw e
        } catch (_: Exception) {
            erroSessao = true
            null
        }
    }

    override suspend fun deleteSession() = withContext(Dispatchers.IO) {
        // Conservar reserva/vínculos para não substituir uma identidade que perdeu a sessão.
        try {
            alterar { it.copy(sessao = null) }
            erroSessao = false
        } catch (e: CancellationException) { throw e
        } catch (_: Exception) { erroSessao = true }
    }
}
