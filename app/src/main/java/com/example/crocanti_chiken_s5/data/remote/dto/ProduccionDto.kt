package com.example.crocanti_chiken_s5.data.remote.dto

data class ProduccionDto(
    val fecha: String = "",
    val diaSemana: String = "",
    val modelo: String = "ml_produccion_v1",
    val horizonte: Int = 3,
    val sinMasFranjasHoy: Boolean = false,
    val franjas: List<FranjaProduccionDto> = emptyList(),
    val totalSugerido: Int = 0,
    val totalEsperado: Int = 0,
    val totalMinimo: Int = 0,
    val totalMaximo: Int = 0,
    val totalPreparado: Int = 0,
    val totalVendido: Int = 0,
    val totalSobrante: Int = 0
)

data class FranjaProduccionDto(
    val franja: String = "",
    val label: String = "",
    val sugerido: Int = 0,
    val esperado: Int = 0,
    val minimo: Int = 0,
    val maximo: Int = 0,
    val confianzaPct: Int = 0,
    val muestras: Int = 0,
    val modelo: String = "ml_produccion_v1",
    val respaldo: Boolean = false,
    val preparado: Int = 0,
    val vendido: Int = 0,
    val sobrante: Int = 0
)

data class GuardarPreparadoRequest(
    val fecha: String,
    val franja: String,
    val preparado: Int,
    val sobrante: Int? = null
)

data class GuardarPreparadoResponse(
    val ok: Boolean = true,
    val franja: FranjaProduccionDto
)
