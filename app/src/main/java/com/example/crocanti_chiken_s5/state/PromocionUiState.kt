package com.example.crocanti_chiken_s5.state

import com.example.crocanti_chiken_s5.data.local.entities.Producto
import com.example.crocanti_chiken_s5.data.local.entities.Promocion

data class PromocionUiState(
    val promociones: List<Promocion> = emptyList(),
    val productos: List<Producto> = emptyList(),
    val mensaje: String? = null,
    val isLoading: Boolean = false,
    val guardadoExitoso: Boolean = false
)
