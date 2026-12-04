package com.example.crocanti_chiken_s5.data.local.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.crocanti_chiken_s5.data.local.entities.Promocion
import kotlinx.coroutines.flow.Flow

@Dao
interface PromocionDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertarPromocion(promocion: Promocion): Long

    @Update
    suspend fun actualizarPromocion(promocion: Promocion)

    @Delete
    suspend fun eliminarPromocion(promocion: Promocion)

    @Query("SELECT * FROM promociones ORDER BY id DESC")
    fun obtenerTodas(): Flow<List<Promocion>>

    @Query("SELECT * FROM promociones ORDER BY id ASC")
    suspend fun obtenerTodasLista(): List<Promocion>

    @Query("SELECT * FROM promociones WHERE activa = 1 ORDER BY id DESC")
    fun obtenerActivas(): Flow<List<Promocion>>

    @Query("SELECT * FROM promociones WHERE id = :id LIMIT 1")
    suspend fun obtenerPorId(id: Int): Promocion?

    @Query("SELECT * FROM promociones WHERE idRemoto = :idRemoto LIMIT 1")
    suspend fun obtenerPorIdRemoto(idRemoto: Int): Promocion?

    @Query("UPDATE promociones SET idRemoto = :idRemoto WHERE id = :id")
    suspend fun actualizarIdRemoto(id: Int, idRemoto: Int)

    @Query("UPDATE promociones SET activa = :activa WHERE id = :id")
    suspend fun cambiarEstado(id: Int, activa: Boolean)

    @Query("DELETE FROM promociones WHERE productoId = :productoId")
    suspend fun eliminarPorProducto(productoId: Int)
}
