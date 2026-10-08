package com.example.crocanti_chiken_s5.data.local.entities

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.example.crocanti_chiken_s5.model.EstadoSincronizacion

@Entity(tableName = "operaciones_pendientes")
data class OperacionPendienteEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val uuidOperation: String,
    val entidad: String, // "PRODUCTO" o "PROMOCION"
    val idLocal: Int,
    val idRemoto: Int? = null,
    val tipoOperacion: String, // INSERT, UPDATE, DELETE
    val datosJson: String,
    val fechaCreacion: Long = System.currentTimeMillis(),
    val estadoSync: String = EstadoSincronizacion.PENDIENTE.name,
    val mensajeError: String? = null,
    val intentos: Int = 0
)
