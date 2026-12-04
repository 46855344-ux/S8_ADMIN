package com.example.crocanti_chiken_s5.state

import com.example.crocanti_chiken_s5.data.remote.dto.PedidoAdminDto
import com.example.crocanti_chiken_s5.data.remote.dto.RepartidorDto

data class PedidoUiState(
    val pedidos: List<PedidoAdminDto> = emptyList(),
    val repartidores: List<RepartidorDto> = emptyList(),
    val isLoading: Boolean = false,
    val isAccionando: Boolean = false,
    val mensaje: String? = null
)
