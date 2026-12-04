package com.example.crocanti_chiken_s5.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.crocanti_chiken_s5.data.remote.dto.ProduccionDto
import com.example.crocanti_chiken_s5.data.repository.ProduccionRepository
import kotlinx.coroutines.launch

data class ProduccionUiState(
    val produccion: ProduccionDto? = null,
    val isLoading: Boolean = false,
    val isSaving: Boolean = false,
    val offline: Boolean = false,
    val mensaje: String? = null
)

class ProduccionViewModel(
    private val repository: ProduccionRepository
) : ViewModel() {

    var uiState by mutableStateOf(ProduccionUiState())
        private set

    fun cargar(fecha: String) {
        viewModelScope.launch {
            uiState = uiState.copy(isLoading = true, mensaje = null)
            val resultado = repository.cargar(fecha)
            uiState = uiState.copy(
                produccion = resultado.produccion,
                isLoading = false,
                offline = resultado.offline,
                mensaje = resultado.mensaje
            )
        }
    }

    fun guardarPreparado(fecha: String, franja: String, preparado: Int, sobrante: Int) {
        viewModelScope.launch {
            uiState = uiState.copy(isSaving = true, mensaje = null)
            val resultado = repository.guardarPreparado(fecha, franja, preparado, sobrante)

            if (resultado.exito && resultado.produccion == null) {
                // Guardado en línea: se refresca desde el servidor.
                val recarga = repository.cargar(fecha)
                uiState = uiState.copy(
                    produccion = recarga.produccion,
                    isSaving = false,
                    offline = recarga.offline,
                    mensaje = "Producción guardada"
                )
            } else {
                uiState = uiState.copy(
                    produccion = resultado.produccion ?: uiState.produccion,
                    isSaving = false,
                    offline = resultado.offline,
                    mensaje = resultado.mensaje
                )
            }
        }
    }

    fun limpiarMensaje() {
        uiState = uiState.copy(mensaje = null)
    }
}
