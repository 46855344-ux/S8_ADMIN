package com.example.crocanti_chiken_s5.data.local.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.crocanti_chiken_s5.data.local.entities.Producto
import kotlinx.coroutines.flow.Flow

@Dao
interface ProductoDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertarProducto(producto: Producto): Long

    @Update
    suspend fun actualizarProducto(producto: Producto)

    @Delete
    suspend fun eliminarProducto(producto: Producto)

    @Query("SELECT * FROM productos ORDER BY id DESC")
    fun obtenerTodos(): Flow<List<Producto>>

    @Query("SELECT * FROM productos WHERE categoria = :categoria ORDER BY id DESC")
    fun obtenerPorCategoria(categoria: String): Flow<List<Producto>>

    @Query("SELECT * FROM productos WHERE id = :id LIMIT 1")
    suspend fun obtenerPorId(id: Int): Producto?

    @Query("SELECT * FROM productos WHERE idRemoto = :idRemoto LIMIT 1")
    suspend fun obtenerPorIdRemoto(idRemoto: Int): Producto?

    @Query("SELECT * FROM productos ORDER BY id ASC")
    suspend fun obtenerTodosLista(): List<Producto>

    @Query("SELECT * FROM productos WHERE lower(trim(nombre)) = lower(trim(:nombre)) LIMIT 1")
    suspend fun obtenerPorNombre(nombre: String): Producto?

    @Query("UPDATE productos SET idRemoto = :idRemoto WHERE id = :id")
    suspend fun actualizarIdRemoto(id: Int, idRemoto: Int)

    @Query("UPDATE productos SET disponible = :disponible WHERE id = :id")
    suspend fun cambiarDisponibilidad(id: Int, disponible: Boolean)
}
