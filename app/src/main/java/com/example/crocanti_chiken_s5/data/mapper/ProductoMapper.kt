package com.example.crocanti_chiken_s5.data.mapper

import com.example.crocanti_chiken_s5.data.local.entities.Producto
import com.example.crocanti_chiken_s5.data.remote.dto.ProductoDto

object ProductoMapper {

    fun toDto(entity: Producto, uuidOperation: String? = null): ProductoDto {
        return ProductoDto(
            id = entity.idRemoto ?: 0,
            nombre = entity.nombre,
            categoria = entity.categoria,
            precio = entity.precio,
            descripcion = entity.descripcion,
            imagenEmoji = entity.imagenEmoji,
            imagenUrl = entity.imagenUrl,
            disponible = entity.disponible,
            enPromocion = entity.enPromocion,
            uuidOperation = uuidOperation
        )
    }

    fun toEntity(dto: ProductoDto): Producto {
        return Producto(
            id = dto.id,
            nombre = dto.nombre,
            categoria = dto.categoria,
            precio = dto.precio,
            descripcion = dto.descripcion,
            imagenEmoji = dto.imagenEmoji,
            imagenUrl = dto.imagenUrl,
            disponible = dto.disponible,
            enPromocion = dto.enPromocion,
            idRemoto = dto.id
        )
    }
}
