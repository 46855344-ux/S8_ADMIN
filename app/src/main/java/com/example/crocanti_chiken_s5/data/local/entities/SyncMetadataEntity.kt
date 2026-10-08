package com.example.crocanti_chiken_s5.data.local.entities

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.example.crocanti_chiken_s5.model.EstadoSincronizacion

@Entity(tableName = "sync_metadata")
data class SyncMetadataEntity(
    @PrimaryKey
    val tabla: String, // "PRODUCTO", "PROMOCION", etc.
    val ultimaSyncTimestamp: Long = 0,
    val estadoSyncGlobal: String = EstadoSincronizacion.SINCRONIZADO.name,
    val totalPendientes: Int = 0
)
