package com.example.crocanti_chiken_s5.data.local.entities

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * Última respuesta de producción sugerida para una fecha.
 * Permite abrir la pantalla sin conexión.
 */
@Entity(tableName = "produccion_cache")
data class ProduccionCacheEntity(
    @PrimaryKey val fecha: String,
    val json: String,
    val actualizadoEn: Long = System.currentTimeMillis()
)
