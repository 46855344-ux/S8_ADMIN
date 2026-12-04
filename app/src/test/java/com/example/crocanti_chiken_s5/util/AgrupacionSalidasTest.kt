package com.example.crocanti_chiken_s5.util

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class AgrupacionSalidasTest {

    @Test
    fun `calcula la distancia entre dos entregas`() {
        val distancia = AgrupacionSalidas.distanciaKm(-6.7714, -79.8409, -6.7750, -79.8430)
        assertTrue(distancia in 0.4..0.6)
    }

    @Test
    fun `solo considera cercanos los puntos dentro de 2 km`() {
        assertTrue(AgrupacionSalidas.esCercano(-6.7714, -79.8409, -6.7800, -79.8450))
        assertFalse(AgrupacionSalidas.esCercano(-6.7714, -79.8409, -6.9000, -79.9000))
    }

    @Test
    fun `una salida admite hasta 3 pedidos`() {
        assertTrue(AgrupacionSalidas.hayCapacidad(0, 3))
        assertTrue(AgrupacionSalidas.hayCapacidad(1, 2))
        assertFalse(AgrupacionSalidas.hayCapacidad(2, 2))
        assertFalse(AgrupacionSalidas.hayCapacidad(3, 1))
    }

    @Test
    fun `presenta la distancia o advierte que faltan coordenadas`() {
        assertEquals("Sin coordenadas", AgrupacionSalidas.textoDistancia(null))
        assertTrue(AgrupacionSalidas.textoDistancia(1.25).contains("km"))
    }
}
