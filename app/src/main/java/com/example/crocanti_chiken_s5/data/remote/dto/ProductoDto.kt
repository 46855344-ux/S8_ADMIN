package com.example.crocanti_chiken_s5.data.remote.dto

data class ProductoDto(
    val id: Int = 0,
    val nombre: String,
    val categoria: String,
    val precio: Double,
    val descripcion: String = "",
    val imagenEmoji: String = "🍗",
    val imagenUrl: String? = null,
    val disponible: Boolean = true,
    val enPromocion: Boolean = false,
    val uuidOperation: String? = null
)
