package com.example.crocanti_chiken_s5.data.mapper

import com.example.crocanti_chiken_s5.data.local.entities.Promocion
import com.example.crocanti_chiken_s5.data.remote.dto.PromocionDto

object PromocionMapper {

    fun toDto(entity: Promocion, uuidOperation: String? = null): PromocionDto {
        return PromocionDto(
            id = entity.id,
            productoId = entity.productoId,
            descuentoPorcentaje = entity.descuentoPorcentaje,
            activa = entity.activa,
            uuidOperation = uuidOperation
        )
    }

    fun toEntity(dto: PromocionDto): Promocion {
        return Promocion(
            id = dto.id,
            productoId = dto.productoId,
            descuentoPorcentaje = dto.descuentoPorcentaje,
            activa = dto.activa
        )
    }
}
