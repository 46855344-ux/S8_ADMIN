package com.example.crocanti_chiken_s5.util

import java.util.Locale

/**
 * Reglas de estado que usa la app ADMIN para filtrar pedidos y decidir
 * qué acción mostrar. Se mantienen sin Compose para poder probarlas.
 */
object EstadoPedido {

    fun normalizar(estado: String): String =
        estado.trim().uppercase(Locale.getDefault())

    fun esDelivery(tipoEntrega: String): Boolean =
        tipoEntrega.trim().equals("DELIVERY", ignoreCase = true)

    fun estaEnCocina(estado: String): Boolean =
        normalizar(estado) in listOf("PENDIENTE", "RECIBIDO", "EN_COCINA")

    fun estaListo(estado: String): Boolean = normalizar(estado) == "LISTO"

    /**
     * Columna del tablero de cocina. PENDIENTE y RECIBIDO comparten la
     * primera columna porque la comanda aún no ha entrado a preparación.
     */
    fun columnaCocina(estado: String): String? {
        return when (normalizar(estado)) {
            "PENDIENTE", "RECIBIDO" -> "RECIBIDO"
            "EN_COCINA" -> "EN_COCINA"
            "LISTO" -> "LISTO"
            else -> null
        }
    }

    /**
     * Siguiente paso del cocinero. LISTO ya no se toca desde cocina:
     * queda a la espera del repartidor o de la entrega en tienda.
     */
    fun siguienteEstadoCocina(estado: String): String? {
        return when (columnaCocina(estado)) {
            "RECIBIDO" -> "EN_COCINA"
            "EN_COCINA" -> "LISTO"
            else -> null
        }
    }

    /** Indica si el pedido pertenece al filtro seleccionado en la pantalla. */
    fun coincideFiltro(estado: String, tipoEntrega: String, filtro: String): Boolean {
        return when (filtro.trim().uppercase(Locale.getDefault())) {
            "COCINA" -> estaEnCocina(estado)
            "DELIVERY" -> esDelivery(tipoEntrega)
            "LISTOS" -> estaListo(estado)
            else -> true
        }
    }

    /**
     * Siguiente estado del flujo operativo. Devuelve null cuando no hay
     * una transición automática disponible para ese estado.
     */
    fun siguienteEstado(estado: String): String? {
        return when (normalizar(estado)) {
            "PENDIENTE", "RECIBIDO" -> "EN_COCINA"
            "EN_COCINA" -> "LISTO"
            "LISTO", "EN_CAMINO" -> "ENTREGADO"
            "ENTREGADO" -> "ENTREGADO_PAGADO"
            else -> null
        }
    }

    /**
     * Texto del botón de acción según el estado. En un pedido delivery
     * listo la acción es asignar repartidor, por eso devuelve null.
     */
    fun etiquetaAccion(estado: String, esDelivery: Boolean): String? {
        return when (normalizar(estado)) {
            "PENDIENTE", "RECIBIDO" -> "A cocina"
            "EN_COCINA" -> "Marcar listo"
            "LISTO" -> if (esDelivery) null else "Entregar en tienda"
            "EN_CAMINO" -> "Confirmar entrega"
            "ENTREGADO" -> "Confirmar pago"
            else -> null
        }
    }
}
