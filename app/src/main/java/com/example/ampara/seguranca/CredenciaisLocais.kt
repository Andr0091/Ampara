package com.example.ampara.seguranca

import java.security.MessageDigest
import java.security.SecureRandom
import java.util.Base64
import java.util.Locale
import javax.crypto.SecretKeyFactory
import javax.crypto.spec.PBEKeySpec

object CredenciaisLocais {
    private const val PREFIXO = "ampara-pbkdf2"
    const val ITERACOES = 600_000
    fun normalizarEmail(email: String) = email.trim().lowercase(Locale.ROOT)
    fun emailValido(email: String): Boolean = email.length <= 254 &&
        Regex("^[A-Za-z0-9.!#$%&'*+/=?^_`{|}~-]+@[A-Za-z0-9](?:[A-Za-z0-9-]*[A-Za-z0-9])?(?:\\.[A-Za-z0-9](?:[A-Za-z0-9-]*[A-Za-z0-9])?)+$").matches(normalizarEmail(email)) &&
        !email.substringBefore('@').let { it.startsWith('.') || it.endsWith('.') || ".." in it }

    fun proteger(senha: String): String {
        val salt = ByteArray(16).also { SecureRandom().nextBytes(it) }
        val chave = derivar(senha, salt, ITERACOES)
        return listOf(PREFIXO, "1", "sha256", ITERACOES.toString(), Base64.getEncoder().encodeToString(salt),
            Base64.getEncoder().encodeToString(chave)).joinToString("$")
    }
    fun protegida(valor: String?) = valor?.startsWith("$PREFIXO$") == true
    fun verificar(senha: String, valor: String?): Boolean = runCatching {
        if (!protegida(valor)) return false // Nunca aceitar texto puro na versão atual.
        val partes = valor!!.split('$')
        if (partes.size != 6 || partes[1] != "1" || partes[2] != "sha256") return false
        val custo = partes[3].toIntOrNull() ?: return false
        if (custo !in ITERACOES..2_000_000) return false
        val salt = Base64.getDecoder().decode(partes[4])
        val esperado = Base64.getDecoder().decode(partes[5])
        if (salt.size != 16 || esperado.size != 32) return false
        val obtido = derivar(senha, salt, custo)
        try { MessageDigest.isEqual(esperado, obtido) } finally { obtido.fill(0); esperado.fill(0) }
    }.getOrDefault(false)
    private fun derivar(senha: String, salt: ByteArray, custo: Int): ByteArray {
        val caracteres = senha.toCharArray()
        val spec = PBEKeySpec(caracteres, salt, custo, 256)
        return try { SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256").generateSecret(spec).encoded }
        finally { caracteres.fill('\u0000'); spec.clearPassword() }
    }
}
