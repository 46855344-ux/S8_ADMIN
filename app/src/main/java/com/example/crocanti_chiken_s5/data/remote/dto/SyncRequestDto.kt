package com.example.crocanti_chiken_s5.data.remote.dto

data class SyncItemDto(
    val uuidOperation: String,
    val entidad: String, // "PRODUCTO" o "PROMOCION"
    val idLocal: Int,
    val idRemoto: Int? = null,
    val tipoOperacion: String, // "INSERT", "UPDATE", "DELETE"
    val datosJson: String,
    val fechaCreacion: Long
)

data class SyncRequestDto(
    val operaciones: List<SyncItemDto>
)
