package com.example.crocanti_chiken_s5.data.remote.dto

data class PromocionDto(
    val id: Int = 0,
    val productoId: Int,
    val descuentoPorcentaje: Double,
    val activa: Boolean = true,
    val uuidOperation: String? = null,
    val productoIdRemoto: Int? = null
)
