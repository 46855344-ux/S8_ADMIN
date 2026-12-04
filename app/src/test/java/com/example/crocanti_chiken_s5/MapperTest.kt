package com.example.crocanti_chiken_s5

import com.example.crocanti_chiken_s5.data.local.entities.Producto
import com.example.crocanti_chiken_s5.data.local.entities.Promocion
import com.example.crocanti_chiken_s5.data.mapper.ProductoMapper
import com.example.crocanti_chiken_s5.data.mapper.PromocionMapper
import com.example.crocanti_chiken_s5.data.remote.dto.ProductoDto
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class MapperTest {

    @Test
    fun `el producto usa el id remoto cuando ya existe en Neon`() {
        val producto = Producto(
            id = 3,
            nombre = "Pollo Entero",
            categoria = "Pollo",
            precio = 25.90,
            idRemoto = 41
        )

        assertEquals(41, ProductoMapper.toDto(producto).id)
    }

    @Test
    fun `el producto sin id remoto no envia el id local como id remoto`() {
        val producto = Producto(
            id = 3,
            nombre = "Pollo Entero",
            categoria = "Pollo",
            precio = 25.90
        )

        assertEquals(0, ProductoMapper.toDto(producto).id)
    }

    @Test
    fun `al descargar un producto se conserva su id remoto`() {
        val dto = ProductoDto(
            id = 7,
            nombre = "Pollo Entero",
            categoria = "Pollo",
            precio = 25.90
        )

        val entity = ProductoMapper.toEntity(dto)

        assertEquals(7, entity.idRemoto)
    }

    @Test
    fun `la promocion viaja con el id remoto del producto`() {
        val promocion = Promocion(
            id = 2,
            productoId = 5,
            descuentoPorcentaje = 15.0,
            idRemoto = 8
        )

        val dto = PromocionMapper.toDto(promocion, "uuid-1", productoIdRemoto = 12)

        assertEquals(8, dto.id)
        assertEquals(12, dto.productoIdRemoto)
        assertEquals("uuid-1", dto.uuidOperation)
    }

    @Test
    fun `la promocion sin id remoto no envia el id local como id remoto`() {
        val promocion = Promocion(
            id = 2,
            productoId = 5,
            descuentoPorcentaje = 15.0
        )

        val dto = PromocionMapper.toDto(promocion)

        assertEquals(0, dto.id)
        assertNull(dto.productoIdRemoto)
    }
}
