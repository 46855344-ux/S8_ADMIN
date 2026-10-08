package com.example.crocanti_chiken_s5.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.crocanti_chiken_s5.data.local.entities.Promocion
import com.example.crocanti_chiken_s5.data.repository.ProductoRepository
import com.example.crocanti_chiken_s5.data.repository.PromocionRepository
import com.example.crocanti_chiken_s5.state.PromocionUiState
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

class PromocionViewModel(
    private val promocionRepository: PromocionRepository,
    private val productoRepository: ProductoRepository
) : ViewModel() {

    var uiState: PromocionUiState = PromocionUiState()
        private set

    init {
        cargarDatos()
    }

    fun cargarDatos() {
        viewModelScope.launch {
            productoRepository.obtenerTodos().collectLatest { productos ->
                uiState = uiState.copy(productos = productos)
            }
        }
        viewModelScope.launch {
            promocionRepository.obtenerTodas().collectLatest { promociones ->
                uiState = uiState.copy(promociones = promociones, isLoading = false)
            }
        }
    }

    fun crearPromocion(productoId: Int, descuento: Double) {
        if (descuento <= 0 || descuento > 100) {
            uiState = uiState.copy(mensaje = "El descuento debe estar entre 1 y 100")
            return
        }

        viewModelScope.launch {
            promocionRepository.insertar(
                Promocion(
                    productoId = productoId,
                    descuentoPorcentaje = descuento,
                    activa = true
                )
            )
            uiState = uiState.copy(mensaje = "Promoción creada exitosamente")
        }
    }

    fun cambiarEstadoPromocion(id: Int, activa: Boolean) {
        viewModelScope.launch {
            promocionRepository.cambiarEstado(id, activa)
            uiState = uiState.copy(mensaje = "Estado de promoción actualizado")
        }
    }

    fun eliminarPromocion(promocion: Promocion) {
        viewModelScope.launch {
            promocionRepository.eliminar(promocion)
            uiState = uiState.copy(mensaje = "Promoción eliminada")
        }
    }

    fun limpiarMensaje() {
        uiState = uiState.copy(mensaje = null)
    }
}
