package com.example.crocanti_chiken_s5.util

import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.sin
import kotlin.math.sqrt

/**
 * Reglas para agrupar pedidos listos en una sola salida de delivery.
 * Deben ser de la misma tienda, no tener repartidor y estar a 2 km o menos
 * entre sí. Una salida admite como máximo 3 pedidos.
 */
object AgrupacionSalidas {

    const val MAX_PEDIDOS = 3
    const val RADIO_KM = 2.0

    fun distanciaKm(
        latitudOrigen: Double,
        longitudOrigen: Double,
        latitudDestino: Double,
        longitudDestino: Double
    ): Double {
        val radioTierra = 6371.0
        val dLat = Math.toRadians(latitudDestino - latitudOrigen)
        val dLng = Math.toRadians(longitudDestino - longitudOrigen)
        val a = sin(dLat / 2) * sin(dLat / 2) +
            cos(Math.toRadians(latitudOrigen)) *
            cos(Math.toRadians(latitudDestino)) *
            sin(dLng / 2) * sin(dLng / 2)
        val c = 2 * atan2(sqrt(a), sqrt(1 - a))
        return redondear(radioTierra * c)
    }

    fun esCercano(
        latitudOrigen: Double,
        longitudOrigen: Double,
        latitudDestino: Double,
        longitudDestino: Double
    ): Boolean {
        return distanciaKm(
            latitudOrigen,
            longitudOrigen,
            latitudDestino,
            longitudDestino
        ) <= RADIO_KM
    }

    fun hayCapacidad(pedidosActivos: Int, nuevos: Int): Boolean {
        val actuales = pedidosActivos.coerceAtLeast(0)
        return actuales + nuevos.coerceAtLeast(0) <= MAX_PEDIDOS
    }

    fun redondear(valor: Double): Double = Math.round(valor * 100.0) / 100.0

    fun textoDistancia(km: Double?): String {
        if (km == null) return "Sin coordenadas"
        return String.format(java.util.Locale.getDefault(), "%.1f km", km)
    }
}
