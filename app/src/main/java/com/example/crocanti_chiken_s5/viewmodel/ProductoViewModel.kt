package com.example.crocanti_chiken_s5.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.crocanti_chiken_s5.data.local.entities.Producto
import com.example.crocanti_chiken_s5.data.repository.ProductoRepository
import com.example.crocanti_chiken_s5.state.ProductoUiState
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

class ProductoViewModel(private val repository: ProductoRepository) : ViewModel() {

    var uiState: ProductoUiState = ProductoUiState()
        private set

    init {
        cargarProductos()
    }

    fun cargarProductos() {
        viewModelScope.launch {
            repository.obtenerTodos().collectLatest { productos ->
                uiState = uiState.copy(productos = productos, isLoading = false)
            }
        }
    }

    fun filtrarPorCategoria(categoria: String) {
        viewModelScope.launch {
            if (categoria == "Todos") {
                repository.obtenerTodos().collectLatest { productos ->
                    uiState = uiState.copy(productos = productos)
                }
            } else {
                repository.obtenerPorCategoria(categoria).collectLatest { productos ->
                    uiState = uiState.copy(productos = productos)
                }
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
            uiState = uiState.copy(mensaje = "El precio debe ser mayor a 0")
            return
        }
        if (nombre.isBlank()) {
            uiState = uiState.copy(mensaje = "El nombre es obligatorio")
            return
        }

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
                uiState = uiState.copy(mensaje = "Producto creado exitosamente")
            } else {
                repository.actualizar(producto)
                uiState = uiState.copy(mensaje = "Producto actualizado exitosamente")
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
        uiState = uiState.copy(mensaje = null)
    }
}
