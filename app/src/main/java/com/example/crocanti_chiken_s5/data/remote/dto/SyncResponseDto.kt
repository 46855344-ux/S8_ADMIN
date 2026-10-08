package com.example.crocanti_chiken_s5.data.remote.dto

data class SyncResultItemDto(
    val uuidOperation: String,
    val idRemoto: Int?,
    val exito: Boolean,
    val mensajeError: String? = null
)

data class SyncResponseDto(
    val resultados: List<SyncResultItemDto>
)
