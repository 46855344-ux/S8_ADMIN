package com.example.crocanti_chiken_s5.data.mapper

import com.example.crocanti_chiken_s5.data.local.entities.Promocion
import com.example.crocanti_chiken_s5.data.remote.dto.PromocionDto

object PromocionMapper {

    fun toDto(
        entity: Promocion,
        uuidOperation: String? = null,
        productoIdRemoto: Int? = null
    ): PromocionDto {
        return PromocionDto(
            id = entity.idRemoto ?: 0,
            productoId = entity.productoId,
            descuentoPorcentaje = entity.descuentoPorcentaje,
            activa = entity.activa,
            uuidOperation = uuidOperation,
            productoIdRemoto = productoIdRemoto
        )
    }

    fun toEntity(dto: PromocionDto, productoIdLocal: Int = dto.productoId): Promocion {
        return Promocion(
            id = dto.id,
            productoId = productoIdLocal,
            descuentoPorcentaje = dto.descuentoPorcentaje,
            activa = dto.activa,
            idRemoto = dto.id
        )
    }
}
