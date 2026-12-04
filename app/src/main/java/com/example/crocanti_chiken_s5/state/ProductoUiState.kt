package com.example.crocanti_chiken_s5.state

import com.example.crocanti_chiken_s5.data.local.entities.Producto

data class ProductoUiState(
    val productos: List<Producto> = emptyList(),
    val productoSeleccionado: Producto? = null,
    val mensaje: String? = null,
    val isLoading: Boolean = false,
    val guardadoExitoso: Boolean = false
)
