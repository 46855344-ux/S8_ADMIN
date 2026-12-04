package com.example.crocanti_chiken_s5.data.remote.api

import com.example.crocanti_chiken_s5.data.remote.dto.AsignarRepartidorRequest
import com.example.crocanti_chiken_s5.data.remote.dto.CambiarEstadoRequest
import com.example.crocanti_chiken_s5.data.remote.dto.CambioEstadoResponse
import com.example.crocanti_chiken_s5.data.remote.dto.CerrarCajaRequest
import com.example.crocanti_chiken_s5.data.remote.dto.CerrarCajaResponse
import com.example.crocanti_chiken_s5.data.remote.dto.CierreCajaDto
import com.example.crocanti_chiken_s5.data.remote.dto.CierreRegistroDto
import com.example.crocanti_chiken_s5.data.remote.dto.LoginRequestDto
import com.example.crocanti_chiken_s5.data.remote.dto.LoginResponseDto
import com.example.crocanti_chiken_s5.data.remote.dto.MetricasEtaDto
import com.example.crocanti_chiken_s5.data.remote.dto.PedidoAdminDto
import com.example.crocanti_chiken_s5.data.remote.dto.PagoCuotaCreditoDto
import com.example.crocanti_chiken_s5.data.remote.dto.ProductoDto
import com.example.crocanti_chiken_s5.data.remote.dto.ProduccionDto
import com.example.crocanti_chiken_s5.data.remote.dto.GuardarPreparadoRequest
import com.example.crocanti_chiken_s5.data.remote.dto.GuardarPreparadoResponse
import com.example.crocanti_chiken_s5.data.remote.dto.PromocionDto
import com.example.crocanti_chiken_s5.data.remote.dto.RegisterRequestDto
import com.example.crocanti_chiken_s5.data.remote.dto.RegisterResponseDto
import com.example.crocanti_chiken_s5.data.remote.dto.RepartidorDto
import com.example.crocanti_chiken_s5.data.remote.dto.ResumenCreditoDto
import com.example.crocanti_chiken_s5.data.remote.dto.SimulacionCuotaDto
import com.example.crocanti_chiken_s5.data.remote.dto.SimulacionCuotaRequest
import com.example.crocanti_chiken_s5.data.remote.dto.SolicitudCreditoDto
import com.example.crocanti_chiken_s5.data.remote.dto.SolicitudCreditoRequest
import com.example.crocanti_chiken_s5.data.remote.dto.SyncRequestDto
import com.example.crocanti_chiken_s5.data.remote.dto.SyncResponseDto
import com.example.crocanti_chiken_s5.data.remote.dto.TableroDto
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path
import retrofit2.http.Query

interface ApiService {

    @POST("api/auth/login")
    suspend fun login(@Body request: LoginRequestDto): Response<LoginResponseDto>

    @POST("api/auth/register")
    suspend fun registrarUsuario(@Body request: RegisterRequestDto): Response<RegisterResponseDto>

    @GET("api/productos")
    suspend fun getProductos(
        @Query("incluirNoDisponibles") incluirNoDisponibles: Boolean = true
    ): Response<List<ProductoDto>>

    @GET("api/productos/{id}")
    suspend fun getProductoById(@Path("id") id: Int): Response<ProductoDto>

    @POST("api/productos")
    suspend fun crearProducto(@Body producto: ProductoDto): Response<ProductoDto>

    @PUT("api/productos/{id}")
    suspend fun actualizarProducto(@Path("id") id: Int, @Body producto: ProductoDto): Response<ProductoDto>

    @DELETE("api/productos/{id}")
    suspend fun eliminarProducto(@Path("id") id: Int): Response<Unit>

    @GET("api/promociones")
    suspend fun getPromociones(): Response<List<PromocionDto>>

    @GET("api/promociones/{id}")
    suspend fun getPromocionById(@Path("id") id: Int): Response<PromocionDto>

    @POST("api/promociones")
    suspend fun crearPromocion(@Body promocion: PromocionDto): Response<PromocionDto>

    @PUT("api/promociones/{id}")
    suspend fun actualizarPromocion(@Path("id") id: Int, @Body promocion: PromocionDto): Response<PromocionDto>

    @DELETE("api/promociones/{id}")
    suspend fun eliminarPromocion(@Path("id") id: Int): Response<Unit>

    @POST("api/sync")
    suspend fun sincronizarOperaciones(@Body request: SyncRequestDto): Response<SyncResponseDto>

    @GET("api/pedidos")
    suspend fun getPedidos(): Response<List<PedidoAdminDto>>

    @GET("api/repartidores")
    suspend fun getRepartidores(): Response<List<RepartidorDto>>

    @PUT("api/pedidos/{id}/asignar")
    suspend fun asignarRepartidor(
        @Path("id") id: Int,
        @Body request: AsignarRepartidorRequest
    ): Response<Unit>

    @PUT("api/pedidos/{id}/estado")
    suspend fun cambiarEstadoPedido(
        @Path("id") id: Int,
        @Body request: CambiarEstadoRequest
    ): Response<CambioEstadoResponse>

    // --------------------------------------------------------
    // CAJA
    // --------------------------------------------------------
    @GET("api/caja/cierre")
    suspend fun getCierreCaja(@Query("fecha") fecha: String? = null): Response<CierreCajaDto>

    @GET("api/caja/cierres")
    suspend fun getCierresCaja(): Response<List<CierreRegistroDto>>

    @POST("api/caja/cerrar")
    suspend fun cerrarCaja(@Body request: CerrarCajaRequest): Response<CerrarCajaResponse>

    // --------------------------------------------------------
    // CRÉDITO
    // --------------------------------------------------------
    @GET("api/credito/resumen")
    suspend fun getResumenCredito(): Response<ResumenCreditoDto>

    @POST("api/credito/cuota")
    suspend fun simularCuotaCredito(
        @Body request: SimulacionCuotaRequest
    ): Response<SimulacionCuotaDto>

    @POST("api/credito/solicitudes")
    suspend fun solicitarCredito(@Body request: SolicitudCreditoRequest): Response<SolicitudCreditoDto>

    @POST("api/credito/cuotas/{id}/pagar")
    suspend fun pagarCuotaCredito(
        @Path("id") id: Int
    ): Response<PagoCuotaCreditoDto>

    // --------------------------------------------------------
    // TABLERO
    // --------------------------------------------------------
    @GET("api/analitica/tablero")
    suspend fun getTablero(): Response<TableroDto>

    @GET("api/ml/eta/modelo")
    suspend fun getMetricasEta(): Response<MetricasEtaDto>

    // --------------------------------------------------------
    // PRODUCCIÓN
    // --------------------------------------------------------
    @GET("api/produccion/sugerida")
    suspend fun getProduccion(@Query("fecha") fecha: String): Response<ProduccionDto>

    @POST("api/produccion/preparado")
    suspend fun guardarPreparado(
        @Body request: GuardarPreparadoRequest
    ): Response<GuardarPreparadoResponse>
}
