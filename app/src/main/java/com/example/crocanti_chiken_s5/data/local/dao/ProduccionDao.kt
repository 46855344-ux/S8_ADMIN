package com.example.crocanti_chiken_s5.data.local.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.crocanti_chiken_s5.data.local.entities.ProduccionCacheEntity
import com.example.crocanti_chiken_s5.data.local.entities.ProduccionPendienteEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface ProduccionDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun guardarCache(cache: ProduccionCacheEntity)

    @Query("SELECT * FROM produccion_cache WHERE fecha = :fecha LIMIT 1")
    suspend fun obtenerCache(fecha: String): ProduccionCacheEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun guardarPendiente(pendiente: ProduccionPendienteEntity): Long

    @Query("SELECT * FROM produccion_pendientes ORDER BY creadoEn ASC")
    suspend fun obtenerPendientes(): List<ProduccionPendienteEntity>

    @Query("SELECT COUNT(*) FROM produccion_pendientes WHERE estado IN ('PENDIENTE', 'ERROR')")
    fun contarPendientesFlow(): Flow<Int>

    @Delete
    suspend fun eliminarPendiente(pendiente: ProduccionPendienteEntity)

    @Query("UPDATE produccion_pendientes SET estado = :estado, error = :error WHERE id = :id")
    suspend fun cambiarEstado(id: Long, estado: String, error: String? = null)
}
