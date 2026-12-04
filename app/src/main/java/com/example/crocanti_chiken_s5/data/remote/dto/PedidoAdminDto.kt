package com.example.crocanti_chiken_s5.data.remote.dto

data class DetallePedidoAdminDto(
    val id: Int = 0,
    val productoId: Int = 0,
    val nombreProducto: String = "",
    val cantidad: Int = 0,
    val precioUnitario: Double = 0.0,
    val subtotal: Double = 0.0
)

data class PedidoAdminDto(
    val id: Int = 0,
    val numeroOrden: String = "",
    val total: Double = 0.0,
    val tienda: String = "",
    val tiendaId: Int? = null,
    val tiendaNombre: String? = null,
    val usuarioId: Int? = null,
    val clienteNombre: String? = null,
    val clienteCorreo: String? = null,
    val tipoPago: String = "",
    val codigoOperacion: String = "",
    val direccionEntrega: String = "",
    val telefonoEntrega: String = "",
    val tipoEntrega: String = "RECOJO",
    val costoDelivery: Double = 0.0,
    val latitudEntrega: Double? = null,
    val longitudEntrega: Double? = null,
    val estado: String = "",
    val fecha: String = "",
    val creadoEn: String? = null,
    val enCocinaDesde: String? = null,
    val uuidOperation: String? = null,
    val repartidorId: Int? = null,
    val repartidorNombre: String? = null,
    val repartidorCorreo: String? = null,
    val pagoEstado: String? = null,
    val detalles: List<DetallePedidoAdminDto> = emptyList()
)

data class RepartidorDto(
    val id: Int = 0,
    val nombre: String = "",
    val correo: String = "",
    val telefono: String = "",
    val turnoActivo: Boolean = false,
    val disponible: Boolean = true,
    val latitud: Double? = null,
    val longitud: Double? = null,
    val pedidosActivos: Int = 0
)

data class AsignarRepartidorRequest(
    val repartidorCorreo: String,
    val pedidoIds: List<Int>? = null
)

data class CambiarEstadoRequest(
    val estado: String,
    val usuarioCorreo: String? = null,
    val nota: String = ""
)

data class CambioEstadoResponse(
    val ok: Boolean = false,
    val id: Int = 0,
    val estado: String = ""
)
