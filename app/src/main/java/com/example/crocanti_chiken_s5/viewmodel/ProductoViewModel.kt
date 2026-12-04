package com.example.crocanti_chiken_s5.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.crocanti_chiken_s5.data.local.entities.Producto
import com.example.crocanti_chiken_s5.data.repository.ProductoRepository
import com.example.crocanti_chiken_s5.state.ProductoUiState
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

class ProductoViewModel(private val repository: ProductoRepository) : ViewModel() {

    var uiState by mutableStateOf(ProductoUiState(isLoading = true))
        private set

    private var cargaJob: Job? = null

    init {
        cargarProductos()
    }

    fun cargarProductos() {
        cargaJob?.cancel()
        cargaJob = viewModelScope.launch {
            repository.obtenerTodos().collectLatest { productos ->
                uiState = uiState.copy(productos = productos, isLoading = false)
            }
        }
    }

    fun filtrarPorCategoria(categoria: String) {
        cargaJob?.cancel()
        cargaJob = viewModelScope.launch {
            val flujo = if (categoria == "Todos") {
                repository.obtenerTodos()
            } else {
                repository.obtenerPorCategoria(categoria)
            }
            flujo.collectLatest { productos ->
                uiState = uiState.copy(productos = productos, isLoading = false)
            }
        }
    }

    fun seleccionarProducto(producto: Producto) {
        uiState = uiState.copy(productoSeleccionado = producto)
    }

    fun guardarProducto(
        id: Int,
        nombre: String,
        categoria: String,
        precio: Double,
        descripcion: String,
        imagenEmoji: String,
        imagenUrl: String?,
        disponible: Boolean,
        enPromocion: Boolean
    ) {
        // RF09: Validar que el precio sea mayor a 0
        if (precio <= 0) {
            uiState = uiState.copy(
                mensaje = "El precio debe ser mayor a 0",
                guardadoExitoso = false
            )
            return
        }
        if (nombre.isBlank()) {
            uiState = uiState.copy(
                mensaje = "El nombre es obligatorio",
                guardadoExitoso = false
            )
            return
        }

        uiState = uiState.copy(guardadoExitoso = false, mensaje = null)

        viewModelScope.launch {
            val producto = Producto(
                id = id,
                nombre = nombre,
                categoria = categoria,
                precio = precio,
                descripcion = descripcion,
                imagenEmoji = imagenEmoji,
                imagenUrl = imagenUrl,
                disponible = disponible,
                enPromocion = enPromocion
            )

            if (id == 0) {
                repository.insertar(producto)
                uiState = uiState.copy(
                    mensaje = "Producto creado exitosamente",
                    guardadoExitoso = true
                )
            } else {
                repository.actualizar(producto)
                uiState = uiState.copy(
                    mensaje = "Producto actualizado exitosamente",
                    guardadoExitoso = true
                )
            }
        }
    }

    fun eliminarProducto(producto: Producto) {
        viewModelScope.launch {
            repository.eliminar(producto)
            uiState = uiState.copy(mensaje = "Producto eliminado")
        }
    }

    fun cambiarDisponibilidad(id: Int, disponible: Boolean) {
        viewModelScope.launch {
            repository.cambiarDisponibilidad(id, disponible)
            uiState = uiState.copy(mensaje = "Disponibilidad actualizada")
        }
    }

    fun limpiarMensaje() {
        uiState = uiState.copy(mensaje = null, guardadoExitoso = false)
    }
}
