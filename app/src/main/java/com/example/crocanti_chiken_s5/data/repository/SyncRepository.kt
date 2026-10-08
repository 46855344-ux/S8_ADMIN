package com.example.crocanti_chiken_s5.data.repository

import androidx.room.withTransaction
import com.example.crocanti_chiken_s5.data.local.AppDatabase
import com.example.crocanti_chiken_s5.data.local.entities.OperacionPendienteEntity
import com.example.crocanti_chiken_s5.data.local.entities.Producto
import com.example.crocanti_chiken_s5.data.local.entities.Promocion
import com.example.crocanti_chiken_s5.data.local.entities.SyncMetadataEntity
import com.example.crocanti_chiken_s5.data.mapper.ProductoMapper
import com.example.crocanti_chiken_s5.data.mapper.PromocionMapper
import com.example.crocanti_chiken_s5.data.remote.api.ApiService
import com.example.crocanti_chiken_s5.data.remote.dto.SyncItemDto
import com.example.crocanti_chiken_s5.data.remote.dto.SyncRequestDto
import com.example.crocanti_chiken_s5.model.EstadoSincronizacion
import com.example.crocanti_chiken_s5.model.TipoOperacion
import com.google.gson.Gson
import kotlinx.coroutines.flow.Flow
import java.util.UUID

class SyncRepository(
    private val database: AppDatabase,
    private val apiService: ApiService
) {
    private val gson = Gson()
    private val operacionDao = database.operacionPendienteDao()
    private val syncMetadataDao = database.syncMetadataDao()
    private val productoDao = database.productoDao()
    private val promocionDao = database.promocionDao()

    val operacionesPendientesFlow: Flow<List<OperacionPendienteEntity>> = operacionDao.obtenerPendientesFlow()
    val totalPendientesFlow: Flow<Int> = operacionDao.contarPendientesFlow()
    val syncMetadataFlow: Flow<List<SyncMetadataEntity>> = syncMetadataDao.obtenerTodasFlow()

    // -------------------------------------------------------------
    // TRANSACCIONES ATÓMICAS LOCALES PARA PRODUCTOS
    // -------------------------------------------------------------
    suspend fun guardarProductoTransaccional(producto: Producto): String {
        val uuid = UUID.randomUUID().toString()
        database.withTransaction {
            val tipo = if (producto.id == 0) TipoOperacion.INSERT else TipoOperacion.UPDATE
            val rowId = if (producto.id == 0) {
                productoDao.insertarProducto(producto)
            } else {
                productoDao.actualizarProducto(producto)
                producto.id.toLong()
            }

            val idLocal = if (producto.id == 0) rowId.toInt() else producto.id
            val productoGuardado = producto.copy(id = idLocal)
            val json = gson.toJson(ProductoMapper.toDto(productoGuardado, uuid))

            val operacion = OperacionPendienteEntity(
                uuidOperation = uuid,
                entidad = "PRODUCTO",
                idLocal = idLocal,
                tipoOperacion = tipo.name,
                datosJson = json,
                estadoSync = EstadoSincronizacion.PENDIENTE.name
            )
            operacionDao.insertar(operacion)
        }
        return uuid
    }

    suspend fun eliminarProductoTransaccional(producto: Producto): String {
        val uuid = UUID.randomUUID().toString()
        database.withTransaction {
            productoDao.eliminarProducto(producto)
            val json = gson.toJson(ProductoMapper.toDto(producto, uuid))

            val operacion = OperacionPendienteEntity(
                uuidOperation = uuid,
                entidad = "PRODUCTO",
                idLocal = producto.id,
                tipoOperacion = TipoOperacion.DELETE.name,
                datosJson = json,
                estadoSync = EstadoSincronizacion.PENDIENTE.name
            )
            operacionDao.insertar(operacion)
        }
        return uuid
    }

    suspend fun cambiarDisponibilidadProductoTransaccional(id: Int, disponible: Boolean): String {
        val uuid = UUID.randomUUID().toString()
        database.withTransaction {
            productoDao.cambiarDisponibilidad(id, disponible)
            val productoActual = productoDao.obtenerPorId(id)
            if (productoActual != null) {
                val json = gson.toJson(ProductoMapper.toDto(productoActual, uuid))
                val operacion = OperacionPendienteEntity(
                    uuidOperation = uuid,
                    entidad = "PRODUCTO",
                    idLocal = id,
                    tipoOperacion = TipoOperacion.UPDATE.name,
                    datosJson = json,
                    estadoSync = EstadoSincronizacion.PENDIENTE.name
                )
                operacionDao.insertar(operacion)
            }
        }
        return uuid
    }

    // -------------------------------------------------------------
    // TRANSACCIONES ATÓMICAS LOCALES PARA PROMOCIONES
    // -------------------------------------------------------------
    suspend fun guardarPromocionTransaccional(promocion: Promocion): String {
        val uuid = UUID.randomUUID().toString()
        database.withTransaction {
            val tipo = if (promocion.id == 0) TipoOperacion.INSERT else TipoOperacion.UPDATE
            val rowId = if (promocion.id == 0) {
                promocionDao.insertarPromocion(promocion)
            } else {
                promocionDao.actualizarPromocion(promocion)
                promocion.id.toLong()
            }

            val idLocal = if (promocion.id == 0) rowId.toInt() else promocion.id
            val promocionGuardada = promocion.copy(id = idLocal)
            val json = gson.toJson(PromocionMapper.toDto(promocionGuardada, uuid))

            val operacion = OperacionPendienteEntity(
                uuidOperation = uuid,
                entidad = "PROMOCION",
                idLocal = idLocal,
                tipoOperacion = tipo.name,
                datosJson = json,
                estadoSync = EstadoSincronizacion.PENDIENTE.name
            )
            operacionDao.insertar(operacion)
        }
        return uuid
    }

    suspend fun eliminarPromocionTransaccional(promocion: Promocion): String {
        val uuid = UUID.randomUUID().toString()
        database.withTransaction {
            promocionDao.eliminarPromocion(promocion)
            val json = gson.toJson(PromocionMapper.toDto(promocion, uuid))

            val operacion = OperacionPendienteEntity(
                uuidOperation = uuid,
                entidad = "PROMOCION",
                idLocal = promocion.id,
                tipoOperacion = TipoOperacion.DELETE.name,
                datosJson = json,
                estadoSync = EstadoSincronizacion.PENDIENTE.name
            )
            operacionDao.insertar(operacion)
        }
        return uuid
    }

    // -------------------------------------------------------------
    // PROCESAMIENTO DE COLA DE SINCRONIZACIÓN OFFLINE -> ONLINE
    // -------------------------------------------------------------
    suspend fun sincronizarColaPendientes(): Boolean {
        val pendientes = operacionDao.obtenerPendientes()
        if (pendientes.isEmpty()) {
            return true
        }

        // Marcar estado como ENVIANDO
        pendientes.forEach { op ->
            operacionDao.cambiarEstado(op.id, EstadoSincronizacion.ENVIANDO.name)
        }

        val items = pendientes.map { op ->
            SyncItemDto(
                uuidOperation = op.uuidOperation,
                entidad = op.entidad,
                idLocal = op.idLocal,
                tipoOperacion = op.tipoOperacion,
                datosJson = op.datosJson,
                fechaCreacion = op.fechaCreacion
            )
        }

        return try {
            val response = apiService.sincronizarOperaciones(SyncRequestDto(items))
            if (response.isSuccessful && response.body() != null) {
                val resultados = response.body()!!.resultados
                resultados.forEach { res ->
                    val opLocal = operacionDao.obtenerPorUuid(res.uuidOperation)
                    if (opLocal != null) {
                        if (res.exito) {
                            operacionDao.eliminarPorId(opLocal.id)
                        } else {
                            operacionDao.cambiarEstado(
                                id = opLocal.id,
                                estado = EstadoSincronizacion.ERROR.name,
                                mensajeError = res.mensajeError ?: "Error en el servidor"
                            )
                        }
                    }
                }

                syncMetadataDao.guardar(
                    SyncMetadataEntity(
                        tabla = "GENERAL",
                        ultimaSyncTimestamp = System.currentTimeMillis(),
                        estadoSyncGlobal = EstadoSincronizacion.SINCRONIZADO.name
                    )
                )
                true
            } else {
                pendientes.forEach { op ->
                    operacionDao.cambiarEstado(op.id, EstadoSincronizacion.ERROR.name, "Error HTTP ${response.code()}")
                }
                false
            }
        } catch (e: Exception) {
            pendientes.forEach { op ->
                operacionDao.cambiarEstado(op.id, EstadoSincronizacion.ERROR.name, e.localizedMessage ?: "Error de red")
            }
            false
        }
    }

    // -------------------------------------------------------------
    // DESCARGA REMOTA SIN SOBRESCRIBIR CAMBIOS PENDIENTES LOCALES
    // -------------------------------------------------------------
    suspend fun descargarDatosRemotos(): Boolean {
        return try {
            val resProductos = apiService.getProductos()
            if (resProductos.isSuccessful && resProductos.body() != null) {
                val listaDto = resProductos.body()!!
                val pendientesLocales = operacionDao.obtenerPendientes().map { it.idLocal }

                database.withTransaction {
                    listaDto.forEach { dto ->
                        if (!pendientesLocales.contains(dto.id)) {
                            val entity = ProductoMapper.toEntity(dto)
                            productoDao.insertarProducto(entity)
                        }
                    }
                }
                syncMetadataDao.guardar(
                    SyncMetadataEntity(
                        tabla = "PRODUCTO",
                        ultimaSyncTimestamp = System.currentTimeMillis(),
                        estadoSyncGlobal = EstadoSincronizacion.SINCRONIZADO.name
                    )
                )
            }

            val resPromociones = apiService.getPromociones()
            if (resPromociones.isSuccessful && resPromociones.body() != null) {
                val listaDto = resPromociones.body()!!
                val pendientesLocales = operacionDao.obtenerPendientes().map { it.idLocal }

                database.withTransaction {
                    listaDto.forEach { dto ->
                        if (!pendientesLocales.contains(dto.id)) {
                            val entity = PromocionMapper.toEntity(dto)
                            promocionDao.insertarPromocion(entity)
                        }
                    }
                }
                syncMetadataDao.guardar(
                    SyncMetadataEntity(
                        tabla = "PROMOCION",
                        ultimaSyncTimestamp = System.currentTimeMillis(),
                        estadoSyncGlobal = EstadoSincronizacion.SINCRONIZADO.name
                    )
                )
            }
            true
        } catch (e: Exception) {
            e.printStackTrace()
            false
        }
    }
}
