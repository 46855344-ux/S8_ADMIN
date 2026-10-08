package com.example.crocanti_chiken_s5.data.repository

import com.example.crocanti_chiken_s5.data.local.dao.PromocionDao
import com.example.crocanti_chiken_s5.data.local.entities.Promocion
import kotlinx.coroutines.flow.Flow

class PromocionRepository(
    private val promocionDao: PromocionDao,
    private val syncRepository: SyncRepository? = null
) {

    fun obtenerTodas(): Flow<List<Promocion>> = promocionDao.obtenerTodas()

    fun obtenerActivas(): Flow<List<Promocion>> = promocionDao.obtenerActivas()

    suspend fun insertar(promocion: Promocion) {
        if (syncRepository != null) {
            syncRepository.guardarPromocionTransaccional(promocion)
        } else {
            promocionDao.insertarPromocion(promocion)
        }
    }

    suspend fun actualizar(promocion: Promocion) {
        if (syncRepository != null) {
            syncRepository.guardarPromocionTransaccional(promocion)
        } else {
            promocionDao.actualizarPromocion(promocion)
        }
    }

    suspend fun eliminar(promocion: Promocion) {
        if (syncRepository != null) {
            syncRepository.eliminarPromocionTransaccional(promocion)
        } else {
            promocionDao.eliminarPromocion(promocion)
        }
    }

    suspend fun cambiarEstado(id: Int, activa: Boolean) {
        val promocion = promocionDao.obtenerPorId(id)
        if (promocion != null) {
            val promocionActualizada = promocion.copy(activa = activa)
            if (syncRepository != null) {
                syncRepository.guardarPromocionTransaccional(promocionActualizada)
            } else {
                promocionDao.cambiarEstado(id, activa)
            }
        } else {
            promocionDao.cambiarEstado(id, activa)
        }
    }
}
