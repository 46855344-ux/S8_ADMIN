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
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import java.util.UUID

class SyncRepository(
    private val database: AppDatabase,
    private val apiService: ApiService
) {
    private val gson = Gson()
    private val syncMutex = Mutex()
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
    suspend fun guardarProductoTransaccional(producto: Producto): String = withContext(Dispatchers.IO) {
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
                idRemoto = producto.idRemoto,
                tipoOperacion = tipo.name,
                datosJson = json,
                estadoSync = EstadoSincronizacion.PENDIENTE.name
            )
            operacionDao.insertar(operacion)
        }
        uuid
    }

    suspend fun eliminarProductoTransaccional(producto: Producto): String = withContext(Dispatchers.IO) {
        val uuid = UUID.randomUUID().toString()
        database.withTransaction {
            val pendientes = operacionDao.obtenerPendientes()
            // Si el producto nunca llegó a Neon, se anula su INSERT pendiente
            // para no dejar una fila huérfana en el servidor.
            val insertPendiente = pendientes.firstOrNull {
                it.entidad == "PRODUCTO" && it.idLocal == producto.id && it.tipoOperacion == "INSERT"
            }

            // Al borrar el producto también se retiran sus promociones locales
            // y las operaciones pendientes que ya no tendrían sentido.
            val promocionesDelProducto = promocionDao.obtenerTodasLista()
                .filter { it.productoId == producto.id }
            promocionesDelProducto.forEach { promocion ->
                pendientes.filter {
                    it.entidad == "PROMOCION" && it.idLocal == promocion.id
                }.forEach { operacionDao.eliminarPorId(it.id) }
            }
            promocionDao.eliminarPorProducto(producto.id)
            productoDao.eliminarProducto(producto)

            if (insertPendiente == null) {
                val json = gson.toJson(ProductoMapper.toDto(producto, uuid))
                val operacion = OperacionPendienteEntity(
                    uuidOperation = uuid,
                    entidad = "PRODUCTO",
                    idLocal = producto.id,
                    idRemoto = producto.idRemoto,
                    tipoOperacion = TipoOperacion.DELETE.name,
                    datosJson = json,
                    estadoSync = EstadoSincronizacion.PENDIENTE.name
                )
                operacionDao.insertar(operacion)
            } else {
                operacionDao.eliminarPorId(insertPendiente.id)
            }
        }
        uuid
    }

    suspend fun cambiarDisponibilidadProductoTransaccional(id: Int, disponible: Boolean): String = withContext(Dispatchers.IO) {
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
                    idRemoto = productoActual.idRemoto,
                    tipoOperacion = TipoOperacion.UPDATE.name,
                    datosJson = json,
                    estadoSync = EstadoSincronizacion.PENDIENTE.name
                )
                operacionDao.insertar(operacion)
            }
        }
        uuid
    }

    // -------------------------------------------------------------
    // TRANSACCIONES ATÓMICAS LOCALES PARA PROMOCIONES
    // -------------------------------------------------------------
    suspend fun guardarPromocionTransaccional(promocion: Promocion): String = withContext(Dispatchers.IO) {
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
            val productoRemoto = productoDao.obtenerPorId(promocionGuardada.productoId)?.idRemoto
            val json = gson.toJson(PromocionMapper.toDto(promocionGuardada, uuid, productoRemoto))

            val operacion = OperacionPendienteEntity(
                uuidOperation = uuid,
                entidad = "PROMOCION",
                idLocal = idLocal,
                idRemoto = promocion.idRemoto,
                tipoOperacion = tipo.name,
                datosJson = json,
                estadoSync = EstadoSincronizacion.PENDIENTE.name
            )
            operacionDao.insertar(operacion)
        }
        uuid
    }

    suspend fun eliminarPromocionTransaccional(promocion: Promocion): String = withContext(Dispatchers.IO) {
        val uuid = UUID.randomUUID().toString()
        database.withTransaction {
            val insertPendiente = operacionDao.obtenerPendientes().firstOrNull {
                it.entidad == "PROMOCION" && it.idLocal == promocion.id && it.tipoOperacion == "INSERT"
            }

            promocionDao.eliminarPromocion(promocion)

            if (insertPendiente == null) {
                val productoRemoto = productoDao.obtenerPorId(promocion.productoId)?.idRemoto
                val json = gson.toJson(PromocionMapper.toDto(promocion, uuid, productoRemoto))
                val operacion = OperacionPendienteEntity(
                    uuidOperation = uuid,
                    entidad = "PROMOCION",
                    idLocal = promocion.id,
                    idRemoto = promocion.idRemoto,
                    tipoOperacion = TipoOperacion.DELETE.name,
                    datosJson = json,
                    estadoSync = EstadoSincronizacion.PENDIENTE.name
                )
                operacionDao.insertar(operacion)
            } else {
                operacionDao.eliminarPorId(insertPendiente.id)
            }
        }
        uuid
    }

    // -------------------------------------------------------------
    // SUBIDA COMPLETA DEL CATÁLOGO LOCAL A NEON
    // Encola los productos y promociones que aún no tienen idRemoto
    // para que Room quede replicado en PostgreSQL.
    // -------------------------------------------------------------
    suspend fun encolarCatalogoCompleto(): Int = withContext(Dispatchers.IO) {
        var encolados = 0
        database.withTransaction {
            val pendientes = operacionDao.obtenerPendientes()
            val productos = productoDao.obtenerTodosLista().filter { it.idRemoto == null }

            productos.forEach { producto ->
                val yaPendiente = pendientes.any {
                    it.entidad == "PRODUCTO" && it.idLocal == producto.id
                }
                if (!yaPendiente) {
                    val uuid = UUID.randomUUID().toString()
                    val json = gson.toJson(ProductoMapper.toDto(producto, uuid))
                    operacionDao.insertar(
                        OperacionPendienteEntity(
                            uuidOperation = uuid,
                            entidad = "PRODUCTO",
                            idLocal = producto.id,
                            idRemoto = null,
                            tipoOperacion = TipoOperacion.INSERT.name,
                            datosJson = json,
                            estadoSync = EstadoSincronizacion.PENDIENTE.name
                        )
                    )
                    encolados++
                }
            }

            val promociones = promocionDao.obtenerTodasLista().filter { it.idRemoto == null }
            promociones.forEach { promocion ->
                val yaPendiente = pendientes.any {
                    it.entidad == "PROMOCION" && it.idLocal == promocion.id
                }
                if (!yaPendiente) {
                    val uuid = UUID.randomUUID().toString()
                    val productoRemoto = productoDao.obtenerPorId(promocion.productoId)?.idRemoto
                    val json = gson.toJson(PromocionMapper.toDto(promocion, uuid, productoRemoto))
                    operacionDao.insertar(
                        OperacionPendienteEntity(
                            uuidOperation = uuid,
                            entidad = "PROMOCION",
                            idLocal = promocion.id,
                            idRemoto = null,
                            tipoOperacion = TipoOperacion.INSERT.name,
                            datosJson = json,
                            estadoSync = EstadoSincronizacion.PENDIENTE.name
                        )
                    )
                    encolados++
                }
            }
        }
        encolados
    }

    // -------------------------------------------------------------
    // PROCESAMIENTO DE COLA DE SINCRONIZACIÓN (VIA RETROFIT / API)
    // -------------------------------------------------------------
    suspend fun sincronizarColaPendientes(): Boolean = syncMutex.withLock {
        withContext(Dispatchers.IO) {
        // Si una sincronización anterior se interrumpió, las operaciones
        // quedaron en ENVIANDO. Se vuelven a poner en cola para reintentar.
        operacionDao.reiniciarOperacionesEnviando()
        val pendientes = operacionDao.obtenerPendientes()
        if (pendientes.isEmpty()) {
            return@withContext true
        }

        pendientes.forEach { op ->
            operacionDao.cambiarEstado(op.id, EstadoSincronizacion.ENVIANDO.name)
        }

        val items = pendientes.map { op ->
            SyncItemDto(
                uuidOperation = op.uuidOperation,
                entidad = op.entidad,
                idLocal = op.idLocal,
                idRemoto = op.idRemoto,
                tipoOperacion = op.tipoOperacion,
                datosJson = op.datosJson,
                fechaCreacion = op.fechaCreacion
            )
        }

        try {
            val response = apiService.sincronizarOperaciones(SyncRequestDto(items))
            if (response.isSuccessful && response.body() != null) {
                val resultados = response.body()!!.resultados
                resultados.forEach { res ->
                    val opLocal = operacionDao.obtenerPorUuid(res.uuidOperation)
                    if (opLocal != null) {
                        if (res.exito) {
                            if (res.idRemoto != null) {
                                when (opLocal.entidad) {
                                    "PRODUCTO" -> productoDao.actualizarIdRemoto(opLocal.idLocal, res.idRemoto)
                                    "PROMOCION" -> promocionDao.actualizarIdRemoto(opLocal.idLocal, res.idRemoto)
                                }
                            }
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

                // Operaciones que el servidor no devolvió quedan reintentables.
                val devueltas = resultados.map { it.uuidOperation }.toSet()
                pendientes.filter { it.uuidOperation !in devueltas }.forEach { op ->
                    operacionDao.cambiarEstado(
                        id = op.id,
                        estado = EstadoSincronizacion.PENDIENTE.name,
                        mensajeError = "El servidor no devolvió resultado para esta operación"
                    )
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
    }

    // -------------------------------------------------------------
    // DESCARGA REMOTA (VIA RETROFIT / API)
    // -------------------------------------------------------------
    suspend fun descargarDatosRemotos(): Boolean = syncMutex.withLock {
        withContext(Dispatchers.IO) {
            try {
                val pendientes = operacionDao.obtenerPendientes()
                val productosPendientesLocales = pendientes
                    .filter { it.entidad == "PRODUCTO" }
                    .map { it.idLocal }
                    .toSet()
                val productosPendientesRemotos = pendientes
                    .filter { it.entidad == "PRODUCTO" && it.idRemoto != null }
                    .mapNotNull { it.idRemoto }
                    .toSet()
                val promocionesPendientesLocales = pendientes
                    .filter { it.entidad == "PROMOCION" }
                    .map { it.idLocal }
                    .toSet()
                val promocionesPendientesRemotas = pendientes
                    .filter { it.entidad == "PROMOCION" && it.idRemoto != null }
                    .mapNotNull { it.idRemoto }
                    .toSet()

                val resProductos = apiService.getProductos()
                if (resProductos.isSuccessful && resProductos.body() != null) {
                    val listaDto = resProductos.body()!!
                    val idsRemotos = listaDto.map { it.id }.toSet()

                    database.withTransaction {
                        listaDto.forEach { dto ->
                            // No reinsertar un producto con un borrado o una
                            // edición pendiente de subir al servidor.
                            if (productosPendientesRemotos.contains(dto.id)) return@forEach

                            val entity = ProductoMapper.toEntity(dto)
                            val existente = productoDao.obtenerPorIdRemoto(dto.id)
                                ?: productoDao.obtenerPorNombre(dto.nombre)

                            if (existente != null) {
                                if (!productosPendientesLocales.contains(existente.id)) {
                                    productoDao.actualizarProducto(entity.copy(id = existente.id))
                                }
                            } else {
                                productoDao.insertarProducto(entity.copy(id = 0))
                            }
                        }

                        // Los productos que ya no existen en Neon también se
                        // quitan de Room. Si tienen operaciones pendientes se
                        // conservan hasta que la cola termine. Los productos
                        // ocultos localmente tampoco se borran por una respuesta
                        // parcial (por ejemplo, si el token aún no cargó).
                        productoDao.obtenerTodosLista()
                            .filter { local ->
                                val idRemoto = local.idRemoto
                                idRemoto != null &&
                                    !idsRemotos.contains(idRemoto) &&
                                    !productosPendientesLocales.contains(local.id) &&
                                    local.disponible
                            }
                            .forEach { local ->
                                val promociones = promocionDao.obtenerTodasLista()
                                    .filter { it.productoId == local.id }
                                promociones.forEach { promocion ->
                                    pendientes.filter {
                                        it.entidad == "PROMOCION" && it.idLocal == promocion.id
                                    }.forEach { operacionDao.eliminarPorId(it.id) }
                                }
                                promocionDao.eliminarPorProducto(local.id)
                                productoDao.eliminarProducto(local)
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
                    val idsRemotos = listaDto.map { it.id }.toSet()

                    database.withTransaction {
                        listaDto.forEach { dto ->
                            if (promocionesPendientesRemotas.contains(dto.id)) return@forEach

                            val productoLocal = productoDao.obtenerPorIdRemoto(dto.productoId)
                                ?: productoDao.obtenerPorId(dto.productoId)
                                ?: return@forEach

                            val entity = PromocionMapper.toEntity(dto, productoLocal.id)
                            val existente = promocionDao.obtenerPorIdRemoto(dto.id)

                            if (existente != null) {
                                if (!promocionesPendientesLocales.contains(existente.id)) {
                                    promocionDao.actualizarPromocion(entity.copy(id = existente.id))
                                }
                            } else {
                                promocionDao.insertarPromocion(entity.copy(id = 0))
                            }
                        }

                        // Quitar promociones eliminadas en Neon o cuyo producto
                        // ya no existe localmente (por ejemplo, tras un borrado).
                        promocionDao.obtenerTodasLista().forEach { local ->
                            val productoExiste = productoDao.obtenerPorId(local.productoId) != null
                            val borradaRemotamente = local.idRemoto != null &&
                                !idsRemotos.contains(local.idRemoto) &&
                                !promocionesPendientesLocales.contains(local.id)

                            if (!productoExiste || borradaRemotamente) {
                                pendientes.filter {
                                    it.entidad == "PROMOCION" && it.idLocal == local.id
                                }.forEach { operacionDao.eliminarPorId(it.id) }
                                promocionDao.eliminarPromocion(local)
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
}
