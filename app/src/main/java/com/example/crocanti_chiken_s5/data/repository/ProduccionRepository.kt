package com.example.crocanti_chiken_s5.data.repository

import com.example.crocanti_chiken_s5.data.local.dao.ProduccionDao
import com.example.crocanti_chiken_s5.data.local.entities.ProduccionCacheEntity
import com.example.crocanti_chiken_s5.data.local.entities.ProduccionPendienteEntity
import com.example.crocanti_chiken_s5.data.remote.api.ApiService
import com.example.crocanti_chiken_s5.data.remote.dto.GuardarPreparadoRequest
import com.example.crocanti_chiken_s5.data.remote.dto.ProduccionDto
import com.google.gson.Gson
import java.util.UUID

data class ResultadoProduccion(
    val produccion: ProduccionDto?,
    val offline: Boolean,
    val mensaje: String?
)

data class ResultadoGuardadoProduccion(
    val exito: Boolean,
    val offline: Boolean,
    val mensaje: String,
    val produccion: ProduccionDto? = null
)

class ProduccionRepository(
    private val dao: ProduccionDao,
    private val apiService: ApiService
) {
    private val gson = Gson()

    suspend fun cargar(fecha: String): ResultadoProduccion {
        try {
            val response = apiService.getProduccion(fecha)
            val dto = response.body()
            if (response.isSuccessful && dto != null) {
                dao.guardarCache(ProduccionCacheEntity(fecha, gson.toJson(dto)))
                sincronizarPendientes()
                return ResultadoProduccion(dto, offline = false, mensaje = null)
            }
            if (response.code() in 400..499) {
                return ResultadoProduccion(
                    produccion = null,
                    offline = false,
                    mensaje = errorDe(response.errorBody()?.string(), response.code())
                )
            }
        } catch (_: Exception) {
            // Sin red: se intenta la caché local.
        }

        val cache = dao.obtenerCache(fecha)
        if (cache != null) {
            return ResultadoProduccion(
                produccion = gson.fromJson(cache.json, ProduccionDto::class.java),
                offline = true,
                mensaje = "Sin conexión: mostrando la última producción guardada."
            )
        }
        return ResultadoProduccion(
            produccion = null,
            offline = true,
            mensaje = "Sin conexión y sin producción guardada para esta fecha."
        )
    }

    suspend fun guardarPreparado(
        fecha: String,
        franja: String,
        preparado: Int,
        sobrante: Int
    ): ResultadoGuardadoProduccion {
        try {
            val response = apiService.guardarPreparado(
                GuardarPreparadoRequest(
                    fecha = fecha,
                    franja = franja,
                    preparado = preparado,
                    sobrante = sobrante
                )
            )
            if (response.isSuccessful) {
                return ResultadoGuardadoProduccion(
                    exito = true,
                    offline = false,
                    mensaje = "Producción guardada"
                )
            }
            if (response.code() in 400..499) {
                return ResultadoGuardadoProduccion(
                    exito = false,
                    offline = false,
                    mensaje = errorDe(response.errorBody()?.string(), response.code())
                )
            }
        } catch (_: Exception) {
            // Se guarda en cola para reintentar.
        }

        dao.guardarPendiente(
            ProduccionPendienteEntity(
                fecha = fecha,
                franja = franja,
                preparado = preparado,
                sobrante = sobrante,
                uuidOperation = UUID.randomUUID().toString()
            )
        )
        val actualizada = actualizarCacheLocal(fecha, franja, preparado, sobrante)
        return ResultadoGuardadoProduccion(
            exito = true,
            offline = true,
            mensaje = "Guardado sin conexión. Se enviará cuando vuelva la red.",
            produccion = actualizada
        )
    }

    /**
     * Reintenta las operaciones pendientes. Se llama al abrir la pantalla con
     * red; no bloquea la carga si no hay conexión.
     */
    suspend fun sincronizarPendientes(): Int {
        var enviados = 0
        for (pendiente in dao.obtenerPendientes()) {
            try {
                val response = apiService.guardarPreparado(
                    GuardarPreparadoRequest(
                        fecha = pendiente.fecha,
                        franja = pendiente.franja,
                        preparado = pendiente.preparado,
                        sobrante = pendiente.sobrante
                    )
                )
                if (response.isSuccessful) {
                    dao.eliminarPendiente(pendiente)
                    enviados += 1
                } else {
                    dao.cambiarEstado(
                        pendiente.id,
                        "ERROR",
                        errorDe(response.errorBody()?.string(), response.code())
                    )
                }
            } catch (_: Exception) {
                break
            }
        }
        return enviados
    }

    private suspend fun actualizarCacheLocal(
        fecha: String,
        franja: String,
        preparado: Int,
        sobrante: Int
    ): ProduccionDto? {
        val cache = dao.obtenerCache(fecha) ?: return null
        val dto = try {
            gson.fromJson(cache.json, ProduccionDto::class.java)
        } catch (_: Exception) {
            return null
        }
        val franjas = dto.franjas.map { actual ->
            if (actual.franja == franja) {
                actual.copy(preparado = preparado, sobrante = sobrante)
            } else {
                actual
            }
        }
        val actualizado = dto.copy(
            franjas = franjas,
            totalPreparado = franjas.sumOf { it.preparado },
            totalSobrante = franjas.sumOf { it.sobrante }
        )
        dao.guardarCache(ProduccionCacheEntity(fecha, gson.toJson(actualizado)))
        return actualizado
    }

    private fun errorDe(cuerpo: String?, codigo: Int): String {
        if (!cuerpo.isNullOrBlank()) {
            try {
                val mensaje = org.json.JSONObject(cuerpo).optString("error")
                if (mensaje.isNotBlank()) return mensaje
            } catch (_: Exception) {
                // El cuerpo no era JSON.
            }
        }
        return "No se pudo completar la operación (código $codigo)"
    }
}
