package com.example.crocanti_chiken_s5.data.remote

/**
 * Token JWT de la sesión administrativa.
 * Se guarda en memoria; la app vuelve a iniciar sesión al abrirse.
 */
object TokenStore {

    @Volatile
    var token: String? = null

    fun actualizar(valor: String?) {
        token = valor?.takeIf { it.isNotBlank() }
    }

    fun limpiar() {
        token = null
    }

    fun hayToken(): Boolean = !token.isNullOrBlank()
}
