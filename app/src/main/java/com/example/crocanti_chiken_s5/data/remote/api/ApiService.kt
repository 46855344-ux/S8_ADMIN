package com.example.crocanti_chiken_s5.data.remote.api

import com.example.crocanti_chiken_s5.data.remote.dto.LoginRequestDto
import com.example.crocanti_chiken_s5.data.remote.dto.LoginResponseDto
import com.example.crocanti_chiken_s5.data.remote.dto.ProductoDto
import com.example.crocanti_chiken_s5.data.remote.dto.PromocionDto
import com.example.crocanti_chiken_s5.data.remote.dto.SyncRequestDto
import com.example.crocanti_chiken_s5.data.remote.dto.SyncResponseDto
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path

interface ApiService {

    @POST("api/auth/login")
    suspend fun login(@Body request: LoginRequestDto): Response<LoginResponseDto>

    @GET("api/productos")
    suspend fun getProductos(): Response<List<ProductoDto>>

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
}
