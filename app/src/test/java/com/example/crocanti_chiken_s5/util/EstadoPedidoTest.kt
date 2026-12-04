package com.example.crocanti_chiken_s5.util

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class EstadoPedidoTest {

    @Test
    fun `normaliza el estado recibido del backend`() {
        assertEquals("EN_COCINA", EstadoPedido.normalizar("  en_cocina "))
    }

    @Test
    fun `el filtro de cocina agrupa pendientes y en cocina`() {
        assertTrue(EstadoPedido.coincideFiltro("PENDIENTE", "RECOJO", "COCINA"))
        assertTrue(EstadoPedido.coincideFiltro("RECIBIDO", "DELIVERY", "COCINA"))
        assertTrue(EstadoPedido.coincideFiltro("EN_COCINA", "RECOJO", "COCINA"))
        assertFalse(EstadoPedido.coincideFiltro("EN_CAMINO", "DELIVERY", "COCINA"))
    }

    @Test
    fun `los filtros de delivery y listos usan sus propias reglas`() {
        assertTrue(EstadoPedido.coincideFiltro("PENDIENTE", "delivery", "DELIVERY"))
        assertFalse(EstadoPedido.coincideFiltro("PENDIENTE", "RECOJO", "DELIVERY"))
        assertTrue(EstadoPedido.coincideFiltro("LISTO", "RECOJO", "LISTOS"))
        assertFalse(EstadoPedido.coincideFiltro("EN_CAMINO", "RECOJO", "LISTOS"))
    }

    @Test
    fun `el filtro todos no descarta ningun pedido`() {
        assertTrue(EstadoPedido.coincideFiltro("CANCELADO", "RECOJO", "TODOS"))
        assertTrue(EstadoPedido.coincideFiltro("ENTREGADO", "DELIVERY", "todos"))
    }

    @Test
    fun `el siguiente estado respeta el flujo operativo`() {
        assertEquals("EN_COCINA", EstadoPedido.siguienteEstado("PENDIENTE"))
        assertEquals("EN_COCINA", EstadoPedido.siguienteEstado("RECIBIDO"))
        assertEquals("LISTO", EstadoPedido.siguienteEstado("EN_COCINA"))
        assertEquals("ENTREGADO", EstadoPedido.siguienteEstado("LISTO"))
        assertEquals("ENTREGADO", EstadoPedido.siguienteEstado("EN_CAMINO"))
        assertEquals("ENTREGADO_PAGADO", EstadoPedido.siguienteEstado("ENTREGADO"))
        assertNull(EstadoPedido.siguienteEstado("CANCELADO"))
    }

    @Test
    fun `el delivery listo se asigna en lugar de mostrar boton de entrega`() {
        assertNull(EstadoPedido.etiquetaAccion("LISTO", esDelivery = true))
        assertEquals(
            "Entregar en tienda",
            EstadoPedido.etiquetaAccion("LISTO", esDelivery = false)
        )
        assertEquals("A cocina", EstadoPedido.etiquetaAccion("PENDIENTE", esDelivery = true))
        assertEquals("Confirmar pago", EstadoPedido.etiquetaAccion("ENTREGADO", esDelivery = true))
    }

    @Test
    fun `el tablero de cocina agrupa las comandas en tres columnas`() {
        assertEquals("RECIBIDO", EstadoPedido.columnaCocina("PENDIENTE"))
        assertEquals("RECIBIDO", EstadoPedido.columnaCocina("RECIBIDO"))
        assertEquals("EN_COCINA", EstadoPedido.columnaCocina("EN_COCINA"))
        assertEquals("LISTO", EstadoPedido.columnaCocina("LISTO"))
        assertNull(EstadoPedido.columnaCocina("EN_CAMINO"))
        assertNull(EstadoPedido.columnaCocina("ENTREGADO"))
        assertNull(EstadoPedido.columnaCocina("CANCELADO"))
    }

    @Test
    fun `el toque en la comanda avanza recibido a en cocina y en cocina a listo`() {
        assertEquals("EN_COCINA", EstadoPedido.siguienteEstadoCocina("PENDIENTE"))
        assertEquals("EN_COCINA", EstadoPedido.siguienteEstadoCocina("RECIBIDO"))
        assertEquals("LISTO", EstadoPedido.siguienteEstadoCocina("EN_COCINA"))
        assertNull(EstadoPedido.siguienteEstadoCocina("LISTO"))
        assertNull(EstadoPedido.siguienteEstadoCocina("EN_CAMINO"))
    }
}
