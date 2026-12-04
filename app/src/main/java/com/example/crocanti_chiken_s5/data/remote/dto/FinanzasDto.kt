package com.example.crocanti_chiken_s5.data.remote.dto

import com.google.gson.annotations.SerializedName

// ------------------------------------------------------------
// CAJA
// ------------------------------------------------------------
data class CierreCajaDto(
    val fecha: String = "",
    val pedidos: Int = 0,
    val totalVentas: Double = 0.0,
    val totalEntregado: Double = 0.0,
    val totalQrRecojo: Double = 0.0,
    val totalQrContraentrega: Double = 0.0,
    val totalQr: Double = 0.0,
    val totalEfectivo: Double = 0.0,
    val totalAbonos: Double = 0.0,
    val abonosBanco: Double = 0.0,
    val diferencia: Double = 0.0,
    val cantidadDiferencias: Int = 0,
    val totalPedidosSinAbono: Double = 0.0,
    val totalAbonosSinPedido: Double = 0.0,
    val requiereJustificacion: Boolean = false,
    val pedidosSinAbono: List<PedidoSinAbonoDto> = emptyList(),
    val abonosSinPedido: List<AbonoSinPedidoDto> = emptyList(),
    val cierre: CierreRegistroDto? = null
)

data class PedidoSinAbonoDto(
    val pedidoId: Int = 0,
    val numeroOrden: String = "",
    val total: Double = 0.0,
    val estado: String = "",
    val tipoEntrega: String = "RECOJO",
    val pagoId: Int? = null,
    val pagoEstado: String? = null,
    val montoAbono: Double? = null,
    val referencia: String? = null,
    val motivo: String = "",
    val diferencia: Double = 0.0
)

data class AbonoSinPedidoDto(
    val pagoId: Int = 0,
    val pedidoId: Int? = null,
    val numeroOrden: String? = null,
    val referencia: String = "",
    val monto: Double = 0.0,
    val nroOperacionBanco: String? = null,
    val fechaAbono: String? = null,
    val motivo: String = ""
)

data class CierreRegistroDto(
    val id: Int = 0,
    val fecha: String = "",
    val totalVentas: Double = 0.0,
    val totalEntregado: Double = 0.0,
    val totalEfectivo: Double = 0.0,
    val totalQr: Double = 0.0,
    val totalAbonos: Double = 0.0,
    val diferencia: Double = 0.0,
    val estado: String = "CERRADO",
    val justificacion: String? = null,
    val cerradoEn: String? = null
)

data class CerrarCajaRequest(
    val fecha: String,
    val abonosBanco: Double,
    val justificacion: String? = null
)

data class CerrarCajaResponse(
    val ok: Boolean = true,
    val cierre: CierreRegistroDto
)

// ------------------------------------------------------------
// CRÉDITO
// ------------------------------------------------------------
data class ResumenCreditoDto(
    val ventasUltimoMes: Double = 0.0,
    val pedidosUltimoMes: Int = 0,
    val ticketPromedio: Double = 0.0,
    val ventasPorMes: List<VentaMesCreditoDto> = emptyList(),
    val comprobantesTotal: Int = 0,
    val tasaAnual: Double = 18.0,
    val plazosDisponibles: List<Int> = listOf(3, 6, 9, 12, 18, 24, 36),
    val solicitudActiva: SolicitudCreditoDto? = null,
    val cronograma: CronogramaCreditoDto? = null,
    val solicitudes: List<SolicitudCreditoDto> = emptyList()
)

data class VentaMesCreditoDto(
    val mes: String = "",
    val etiqueta: String = "",
    val ventas: Double = 0.0,
    val comprobantes: Int = 0
)

data class SolicitudCreditoDto(
    val id: Int = 0,
    val montoSolicitado: Double = 0.0,
    val ventasUltimoMes: Double = 0.0,
    val autorizaCompartir: Boolean = false,
    val estado: String = "ENVIADO",
    val observacion: String? = null,
    val plazoMeses: Int = 6,
    val tasaAnual: Double = 18.0,
    val cuotaMensual: Double = 0.0,
    val totalPagar: Double = 0.0,
    val finalidad: String = "",
    val decididoEn: String? = null,
    val desembolsadoEn: String? = null,
    val creadoEn: String? = null
)

data class CronogramaCreditoDto(
    val solicitudId: Int = 0,
    val estado: String = "",
    val monto: Double = 0.0,
    val plazoMeses: Int = 6,
    val tasaAnual: Double = 18.0,
    val cuotaMensual: Double = 0.0,
    val totalPagar: Double = 0.0,
    val cuotas: List<CuotaCreditoDto> = emptyList()
)

data class CuotaCreditoDto(
    val id: Int = 0,
    val numero: Int = 0,
    val fechaVencimiento: String = "",
    val capital: Double = 0.0,
    val interes: Double = 0.0,
    val cuota: Double = 0.0,
    val saldo: Double = 0.0,
    val estado: String = "PENDIENTE",
    val pagadoEn: String? = null,
    val nroOperacionBanco: String? = null,
    val diasParaVencer: Int = 0
)

data class SolicitudCreditoRequest(
    val montoSolicitado: Double,
    val plazoMeses: Int,
    val autorizaCompartir: Boolean,
    val finalidad: String = "Segunda freidora"
)

data class SimulacionCuotaRequest(
    val monto: Double,
    val plazoMeses: Int
)

data class SimulacionCuotaDto(
    val monto: Double = 0.0,
    val plazoMeses: Int = 6,
    val tasaAnual: Double = 18.0,
    val cuotaMensual: Double = 0.0,
    val totalIntereses: Double = 0.0,
    val totalPagar: Double = 0.0,
    val cronograma: List<CuotaCreditoDto> = emptyList()
)

data class PagoCuotaCreditoDto(
    val ok: Boolean = false,
    val yaPagada: Boolean = false,
    val cuota: CuotaCreditoDto = CuotaCreditoDto(),
    val confirmadoPorBanco: Boolean = false,
    val banco: String? = null
)

// ------------------------------------------------------------
// TABLERO
// ------------------------------------------------------------
data class TableroDto(
    val fecha: String = "",
    val hoy: ResumenDiaDto = ResumenDiaDto(),
    val comparacion: ComparacionDiaDto = ComparacionDiaDto(),
    val pronostico: PronosticoDiaDto = PronosticoDiaDto(),
    val ventasPorFranja: List<VentaFranjaDto> = emptyList(),
    val pedidos: Int = 0,
    val ventas: Double = 0.0,
    val ticketPromedio: Double = 0.0,
    val totalQr: Double = 0.0,
    val totalEfectivo: Double = 0.0,
    val pagosDigitalesPct: Double = 0.0,
    val topProductos: List<TopProductoDto> = emptyList(),
    val ventasPorDia: List<VentaDiaDto> = emptyList(),
    val pedidosPorEstado: List<EstadoConteoDto> = emptyList(),
    val calificacionPromedio: Double = 0.0,
    val calificacionesCount: Int = 0
)

data class ResumenDiaDto(
    val fecha: String = "",
    val ventas: Double = 0.0,
    val pedidos: Int = 0,
    val ticketPromedio: Double = 0.0,
    val tiempoMedioEntregaMin: Double = 0.0,
    val mermaUnidades: Int = 0,
    val totalQr: Double = 0.0,
    val totalEfectivo: Double = 0.0,
    val pagosDigitalesPct: Double = 0.0
)

data class ComparacionDiaDto(
    val fecha: String = "",
    val ventas: Double = 0.0,
    val pedidos: Int = 0,
    val ticketPromedio: Double = 0.0,
    val tiempoMedioEntregaMin: Double = 0.0,
    val mermaUnidades: Int = 0,
    val totalQr: Double = 0.0,
    val totalEfectivo: Double = 0.0,
    val pagosDigitalesPct: Double = 0.0,
    val variacionVentasPct: Double = 0.0,
    val variacionPedidosPct: Double = 0.0,
    val variacionTicketPct: Double = 0.0
)

data class VentaFranjaDto(
    val franja: String = "",
    val label: String = "",
    val ventas: Double = 0.0,
    val pedidos: Int = 0
)

data class PronosticoDiaDto(
    val ventas: Double = 0.0,
    val variacionVentasPct: Double = 0.0
)

data class TopProductoDto(
    val nombre: String = "",
    val unidades: Int = 0,
    val ventas: Double = 0.0
)

data class VentaDiaDto(
    val fecha: String = "",
    val pedidos: Int = 0,
    val total: Double = 0.0
)

data class EstadoConteoDto(
    val estado: String = "",
    val cantidad: Int = 0
)

// ------------------------------------------------------------
// MODELO PREDICTIVO ETA
// ------------------------------------------------------------
data class MetricasEtaDto(
    val version: String = "",
    val algoritmo: String = "",
    val dataset: String = "",
    val target: String = "",
    val features: List<String> = emptyList(),
    val metricas: MetricasEtaValoresDto = MetricasEtaValoresDto(),
    @SerializedName("importancia_features")
    val importanciaFeatures: Map<String, Double> = emptyMap(),
    val nota: String = ""
)

data class MetricasEtaValoresDto(
    @SerializedName("n_entrenamiento")
    val nEntrenamiento: Int = 0,
    @SerializedName("n_prueba")
    val nPrueba: Int = 0,
    @SerializedName("mae_modelo")
    val maeModelo: Double = 0.0,
    @SerializedName("rmse_modelo")
    val rmseModelo: Double = 0.0,
    @SerializedName("r2_modelo")
    val r2Modelo: Double = 0.0,
    @SerializedName("mae_heuristico")
    val maeHeuristico: Double = 0.0,
    @SerializedName("rmse_heuristico")
    val rmseHeuristico: Double = 0.0,
    @SerializedName("mejora_mae_porcentaje")
    val mejoraMaePorcentaje: Double = 0.0
)
