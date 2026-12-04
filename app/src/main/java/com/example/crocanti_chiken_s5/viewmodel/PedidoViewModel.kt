package com.example.crocanti_chiken_s5.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.crocanti_chiken_s5.data.remote.api.ApiService
import com.example.crocanti_chiken_s5.data.remote.dto.AsignarRepartidorRequest
import com.example.crocanti_chiken_s5.data.remote.dto.CambiarEstadoRequest
import com.example.crocanti_chiken_s5.state.PedidoUiState
import kotlinx.coroutines.launch
import org.json.JSONObject

class PedidoViewModel(
    private val apiService: ApiService
) : ViewModel() {

    var uiState by mutableStateOf(PedidoUiState())
        private set

    init {
        cargarPedidos()
        cargarRepartidores()
    }

    fun cargarPedidos() {
        viewModelScope.launch {
            uiState = uiState.copy(isLoading = true, mensaje = null)
            try {
                val response = apiService.getPedidos()
                if (response.isSuccessful) {
                    uiState = uiState.copy(
                        pedidos = response.body().orEmpty(),
                        isLoading = false
                    )
                } else {
                    uiState = uiState.copy(
                        isLoading = false,
                        mensaje = "No se pudieron cargar los pedidos (código ${response.code()})"
                    )
                }
            } catch (e: Exception) {
                uiState = uiState.copy(
                    isLoading = false,
                    mensaje = "Sin conexión con el servidor. Verifica tu red e inténtalo de nuevo."
                )
            }
        }
    }

    fun cargarRepartidores() {
        viewModelScope.launch {
            try {
                val response = apiService.getRepartidores()
                if (response.isSuccessful) {
                    uiState = uiState.copy(repartidores = response.body().orEmpty())
                }
            } catch (_: Exception) {
                // El tablero de cocina sigue funcionando sin repartidores.
            }
        }
    }

    fun asignarRepartidor(pedidoId: Int, correo: String) {
        asignarSalida(listOf(pedidoId), correo)
    }

    /**
     * Asigna hasta 3 pedidos listos al mismo repartidor. El backend valida
     * cercanía, capacidad y disponibilidad antes de confirmar la salida.
     */
    fun asignarSalida(pedidoIds: List<Int>, correo: String) {
        val ids = pedidoIds.distinct().filter { it > 0 }.take(3)
        if (ids.isEmpty() || correo.isBlank()) return
        viewModelScope.launch {
            uiState = uiState.copy(isAccionando = true, mensaje = null)
            try {
                val response = apiService.asignarRepartidor(
                    ids.first(),
                    AsignarRepartidorRequest(
                        repartidorCorreo = correo,
                        pedidoIds = ids
                    )
                )
                if (response.isSuccessful) {
                    uiState = uiState.copy(
                        isAccionando = false,
                        mensaje = if (ids.size == 1) {
                            "Pedido asignado a $correo"
                        } else {
                            "Salida de ${ids.size} pedidos asignada a $correo"
                        }
                    )
                    cargarPedidos()
                    cargarRepartidores()
                } else {
                    val error = response.errorBody()?.string()?.let { crudo ->
                        runCatching { JSONObject(crudo).optString("error") }.getOrNull()
                    }
                    uiState = uiState.copy(
                        isAccionando = false,
                        mensaje = error?.takeIf { it.isNotBlank() }
                            ?: "No se pudo asignar el repartidor (código ${response.code()})"
                    )
                }
            } catch (e: Exception) {
                uiState = uiState.copy(
                    isAccionando = false,
                    mensaje = "Sin conexión: no se pudo asignar el repartidor."
                )
            }
        }
    }

    fun cambiarEstado(
        pedidoId: Int,
        estado: String,
        nota: String = "Cambio desde la app Administrador"
    ) {
        if (pedidoId <= 0 || estado.isBlank()) return
        viewModelScope.launch {
            uiState = uiState.copy(isAccionando = true, mensaje = null)
            try {
                val response = apiService.cambiarEstadoPedido(
                    pedidoId,
                    CambiarEstadoRequest(
                        estado = estado,
                        nota = nota
                    )
                )
                if (response.isSuccessful) {
                    uiState = uiState.copy(
                        isAccionando = false,
                        mensaje = "Pedido actualizado a $estado"
                    )
                    cargarPedidos()
                } else {
                    val error = response.errorBody()?.string()
                    uiState = uiState.copy(
                        isAccionando = false,
                        mensaje = error ?: "No se pudo cambiar el estado (código ${response.code()})"
                    )
                }
            } catch (e: Exception) {
                uiState = uiState.copy(
                    isAccionando = false,
                    mensaje = "Sin conexión: no se pudo cambiar el estado."
                )
            }
        }
    }

    fun limpiarMensaje() {
        uiState = uiState.copy(mensaje = null)
    }
}
