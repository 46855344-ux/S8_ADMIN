package com.example.crocanti_chiken_s5.data.local.entities

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

/**
 * Registro de producción preparado sin conexión.
 * Se reintenta contra POST /api/produccion/preparado.
 */
@Entity(
    tableName = "produccion_pendientes",
    indices = [Index(value = ["fecha", "franja"], unique = true)]
)
data class ProduccionPendienteEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val fecha: String,
    val franja: String,
    val preparado: Int,
    val sobrante: Int,
    val uuidOperation: String,
    val creadoEn: Long = System.currentTimeMillis(),
    val estado: String = "PENDIENTE",
    val error: String? = null
)
