package com.example.ampara

import android.content.SharedPreferences
import com.example.ampara.data.local.SessaoManager
import java.lang.reflect.Proxy
import kotlinx.coroutines.CoroutineStart
import kotlinx.coroutines.flow.take
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.yield
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Test

class SessaoManagerTest {
    @Test
    fun observadoresAcompanhamLoginTrocaDeContaELogout() = runBlocking {
        val prefs = preferenciasEmMemoria()
        val sessao = SessaoManager(prefs)
        val ids = mutableListOf<String?>()
        val observador = launch(start = CoroutineStart.UNDISPATCHED) {
            sessao.usuarioIdState.take(4).toList(ids)
        }

        sessao.usuarioIdAtual = "usuario-a"
        yield()
        sessao.usuarioIdAtual = "usuario-b"
        yield()
        sessao.modoApoiadorAtivo = true
        sessao.encerarSessao()
        observador.join()

        assertEquals(listOf(null, "usuario-a", "usuario-b", null), ids)
        assertNull(sessao.usuarioIdAtual)
        assertFalse(sessao.modoApoiadorAtivo)
        assertNull(SessaoManager(prefs).usuarioIdState.value)
    }

    @Test
    fun novaInstanciaRestauraSomenteASessaoPersistidaAtual() {
        val prefs = preferenciasEmMemoria()
        val sessao = SessaoManager(prefs)
        sessao.usuarioIdAtual = "usuario-a"
        assertEquals("usuario-a", SessaoManager(prefs).usuarioIdState.value)
        sessao.usuarioIdAtual = "usuario-b"
        assertEquals("usuario-b", SessaoManager(prefs).usuarioIdState.value)
        sessao.encerarSessao()
        assertNull(SessaoManager(prefs).usuarioIdState.value)
    }

    // Somente a interface de preferências é simulada; nenhum Context, arquivo ou Room é aberto.
    private fun preferenciasEmMemoria(): SharedPreferences {
        val valores = mutableMapOf<String, Any?>()
        val editor = Proxy.newProxyInstance(
            SharedPreferences.Editor::class.java.classLoader,
            arrayOf(SharedPreferences.Editor::class.java)
        ) { proxy, metodo, argumentos ->
            when (metodo.name) {
                "putString", "putBoolean" -> {
                    valores[argumentos!![0] as String] = argumentos[1]
                    proxy
                }
                "clear" -> { valores.clear(); proxy }
                "apply" -> null
                else -> error("Operação inesperada no teste: ${metodo.name}")
            }
        } as SharedPreferences.Editor
        return Proxy.newProxyInstance(
            SharedPreferences::class.java.classLoader,
            arrayOf(SharedPreferences::class.java)
        ) { _, metodo, argumentos ->
            when (metodo.name) {
                "getString", "getBoolean" -> valores[argumentos!![0]] ?: argumentos[1]
                "edit" -> editor
                else -> error("Operação inesperada no teste: ${metodo.name}")
            }
        } as SharedPreferences
    }
}
