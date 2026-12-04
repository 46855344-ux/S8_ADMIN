package com.example.crocanti_chiken_s5.data.local.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.crocanti_chiken_s5.data.local.entities.OperacionPendienteEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface OperacionPendienteDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertar(operacion: OperacionPendienteEntity): Long

    @Update
    suspend fun actualizar(operacion: OperacionPendienteEntity)

    @Delete
    suspend fun eliminar(operacion: OperacionPendienteEntity)

    @Query("DELETE FROM operaciones_pendientes WHERE id = :id")
    suspend fun eliminarPorId(id: Long)

    @Query("SELECT * FROM operaciones_pendientes ORDER BY fechaCreacion ASC")
    fun obtenerTodasFlow(): Flow<List<OperacionPendienteEntity>>

    @Query("SELECT * FROM operaciones_pendientes WHERE estadoSync IN ('PENDIENTE', 'ERROR') ORDER BY fechaCreacion ASC")
    suspend fun obtenerPendientes(): List<OperacionPendienteEntity>

    @Query("SELECT * FROM operaciones_pendientes WHERE estadoSync IN ('PENDIENTE', 'ERROR') ORDER BY fechaCreacion ASC")
    fun obtenerPendientesFlow(): Flow<List<OperacionPendienteEntity>>

    @Query("SELECT * FROM operaciones_pendientes WHERE uuidOperation = :uuid LIMIT 1")
    suspend fun obtenerPorUuid(uuid: String): OperacionPendienteEntity?

    @Query("UPDATE operaciones_pendientes SET estadoSync = :estado, mensajeError = :mensajeError, intentos = intentos + 1 WHERE id = :id")
    suspend fun cambiarEstado(id: Long, estado: String, mensajeError: String? = null)

    @Query("SELECT COUNT(*) FROM operaciones_pendientes WHERE estadoSync IN ('PENDIENTE', 'ERROR')")
    fun contarPendientesFlow(): Flow<Int>

    @Query("UPDATE operaciones_pendientes SET estadoSync = 'PENDIENTE' WHERE estadoSync = 'ENVIANDO'")
    suspend fun reiniciarOperacionesEnviando()
}
