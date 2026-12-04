package com.example.crocanti_chiken_s5.util

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class TiempoCocinaTest {

    private val inicioCocina = "2026-11-23T10:00:00.000Z"

    @Test
    fun `calcula los minutos transcurridos desde el ingreso a cocina`() {
        val base = TiempoCocina.parsearTimestamp(inicioCocina)
        assertNotNull(base)
        val ahora = (base ?: 0L) + 25 * 60_000L
        assertEquals(25L, TiempoCocina.minutosDesde(inicioCocina, ahora))
    }

    @Test
    fun `una comanda en cocina se marca demorada despues de 20 minutos`() {
        val base = TiempoCocina.parsearTimestamp(inicioCocina) ?: 0L
        assertFalse(
            TiempoCocina.estaDemorado("EN_COCINA", inicioCocina, base + 20 * 60_000L)
        )
        assertTrue(
            TiempoCocina.estaDemorado("EN_COCINA", inicioCocina, base + 21 * 60_000L)
        )
        assertFalse(
            TiempoCocina.estaDemorado("LISTO", inicioCocina, base + 30 * 60_000L)
        )
    }

    @Test
    fun `acepta la fecha local que envia el cliente`() {
        assertNotNull(TiempoCocina.parsearTimestamp("23/11/2026 10:00"))
    }

    @Test
    fun `presenta la espera en minutos y horas`() {
        assertEquals("Ahora", TiempoCocina.textoEspera(0))
        assertEquals("18 min", TiempoCocina.textoEspera(18))
        assertEquals("1 h", TiempoCocina.textoEspera(60))
        assertEquals("1 h 15 min", TiempoCocina.textoEspera(75))
        assertEquals("Sin registro de hora", TiempoCocina.textoEspera(null))
    }
}
