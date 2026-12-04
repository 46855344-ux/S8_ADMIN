package com.example.crocanti_chiken_s5.util

import java.security.MessageDigest
import java.security.SecureRandom
import javax.crypto.SecretKeyFactory
import javax.crypto.spec.PBEKeySpec

/**
 * Hash local de contraseñas con PBKDF2 + sal aleatoria.
 *
 * En Room solo se guarda el resultado (nunca la contraseña en texto plano).
 * El backend sigue recibiendo la contraseña una única vez al registrar o
 * iniciar sesión, para que él aplique bcrypt.
 */
object ClaveUtil {

    private const val PREFIJO = "pbkdf2"
    private const val ITERACIONES = 100_000
    private const val LONGITUD_BITS = 256
    private const val LONGITUD_SAL = 16

    fun hashear(clave: String): String {
        val sal = ByteArray(LONGITUD_SAL).also { SecureRandom().nextBytes(it) }
        val hash = derivar(clave, sal)
        return "$PREFIJO$${aHex(sal)}$${aHex(hash)}"
    }

    fun esHash(valor: String?): Boolean =
        valor != null && valor.startsWith("$PREFIJO$")

    fun verificar(clave: String, almacenado: String?): Boolean {
        if (almacenado.isNullOrBlank()) return false
        if (!esHash(almacenado)) {
            // Compatibilidad con instalaciones antiguas que guardaban texto plano.
            return MessageDigest.isEqual(
                clave.toByteArray(Charsets.UTF_8),
                almacenado.toByteArray(Charsets.UTF_8)
            )
        }
        val partes = almacenado.split("$")
        if (partes.size != 3) return false
        return try {
            val sal = deHex(partes[1])
            val esperado = deHex(partes[2])
            MessageDigest.isEqual(esperado, derivar(clave, sal))
        } catch (_: Exception) {
            false
        }
    }

    private fun derivar(clave: String, sal: ByteArray): ByteArray {
        val spec = PBEKeySpec(clave.toCharArray(), sal, ITERACIONES, LONGITUD_BITS)
        return try {
            SecretKeyFactory.getInstance("PBKDF2WithHmacSHA1")
                .generateSecret(spec)
                .encoded
        } finally {
            spec.clearPassword()
        }
    }

    private fun aHex(bytes: ByteArray): String =
        bytes.joinToString(separator = "") { "%02x".format(it) }

    private fun deHex(texto: String): ByteArray {
        require(texto.length % 2 == 0) { "Hex inválido" }
        return ByteArray(texto.length / 2) { indice ->
            texto.substring(indice * 2, indice * 2 + 2).toInt(16).toByte()
        }
    }
}
