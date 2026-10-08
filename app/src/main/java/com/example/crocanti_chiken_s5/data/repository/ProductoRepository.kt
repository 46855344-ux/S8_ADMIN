package com.example.crocanti_chiken_s5.data.repository

import com.example.crocanti_chiken_s5.data.local.dao.ProductoDao
import com.example.crocanti_chiken_s5.data.local.entities.Producto
import kotlinx.coroutines.flow.Flow

class ProductoRepository(
    private val productoDao: ProductoDao,
    private val syncRepository: SyncRepository? = null
) {

    fun obtenerTodos(): Flow<List<Producto>> = productoDao.obtenerTodos()

    fun obtenerPorCategoria(categoria: String): Flow<List<Producto>> =
        productoDao.obtenerPorCategoria(categoria)

    suspend fun obtenerPorId(id: Int): Producto? = productoDao.obtenerPorId(id)

    suspend fun insertar(producto: Producto) {
        if (syncRepository != null) {
            syncRepository.guardarProductoTransaccional(producto)
        } else {
            productoDao.insertarProducto(producto)
        }
    }

    suspend fun actualizar(producto: Producto) {
        if (syncRepository != null) {
            syncRepository.guardarProductoTransaccional(producto)
        } else {
            productoDao.actualizarProducto(producto)
        }
    }

    suspend fun eliminar(producto: Producto) {
        if (syncRepository != null) {
            syncRepository.eliminarProductoTransaccional(producto)
        } else {
            productoDao.eliminarProducto(producto)
        }
    }

    suspend fun cambiarDisponibilidad(id: Int, disponible: Boolean) {
        if (syncRepository != null) {
            syncRepository.cambiarDisponibilidadProductoTransaccional(id, disponible)
        } else {
            productoDao.cambiarDisponibilidad(id, disponible)
        }
    }
}
