package com.example.crocanti_chiken_s5.util

import java.text.SimpleDateFormat
import java.util.Locale
import java.util.TimeZone

/**
 * Reglas de tiempo del tablero de cocina. Una comanda se marca en rojo
 * cuando lleva 20 minutos o más en estado EN_COCINA.
 */
object TiempoCocina {

    const val LIMITE_MINUTOS = 20L

    private val FORMATOS_ISO = listOf(
        "yyyy-MM-dd'T'HH:mm:ss.SSSXXX",
        "yyyy-MM-dd'T'HH:mm:ssXXX"
    )

    private val FORMATO_LOCAL = "dd/MM/yyyy HH:mm"

    /**
     * Acepta fechas ISO enviadas por Neon y la fecha local que guarda el
     * cliente Android ("dd/MM/yyyy HH:mm").
     */
    fun parsearTimestamp(valor: String?): Long? {
        if (valor.isNullOrBlank()) return null
        val limpio = Regex("(\\.\\d{3})\\d+").replace(valor.trim(), "$1")

        for (patron in FORMATOS_ISO) {
            val formato = SimpleDateFormat(patron, Locale.US).apply {
                isLenient = false
                timeZone = TimeZone.getTimeZone("UTC")
            }
            runCatching { formato.parse(limpio) }.getOrNull()?.let { return it.time }
        }

        val formatoLocal = SimpleDateFormat(FORMATO_LOCAL, Locale.getDefault()).apply {
            isLenient = false
            timeZone = TimeZone.getDefault()
        }
        return runCatching { formatoLocal.parse(limpio) }.getOrNull()?.time
    }

    fun minutosDesde(valor: String?, ahora: Long = System.currentTimeMillis()): Long? {
        val timestamp = parsearTimestamp(valor) ?: return null
        return ((ahora - timestamp) / 60_000L).coerceAtLeast(0L)
    }

    fun minutosEnCocina(
        enCocinaDesde: String?,
        creadoEn: String?,
        fecha: String?,
        ahora: Long = System.currentTimeMillis()
    ): Long? {
        return minutosDesde(enCocinaDesde ?: creadoEn ?: fecha, ahora)
    }

    fun estaDemorado(
        estado: String,
        enCocinaDesde: String?,
        ahora: Long = System.currentTimeMillis()
    ): Boolean {
        if (estado.trim().uppercase(Locale.getDefault()) != "EN_COCINA") return false
        val minutos = minutosDesde(enCocinaDesde, ahora) ?: return false
        return minutos > LIMITE_MINUTOS
    }

    fun textoEspera(minutos: Long?): String {
        if (minutos == null) return "Sin registro de hora"
        if (minutos <= 0L) return "Ahora"
        if (minutos < 60L) return "$minutos min"
        val horas = minutos / 60L
        val resto = minutos % 60L
        return if (resto == 0L) "$horas h" else "$horas h $resto min"
    }
}
