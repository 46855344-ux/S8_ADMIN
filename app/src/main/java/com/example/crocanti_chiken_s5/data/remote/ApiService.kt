package com.example.crocanti_chiken_s5.data.remote

import com.example.crocanti_chiken_s5.data.remote.dto.ProductoDto
import com.example.crocanti_chiken_s5.data.remote.dto.PromocionDto
import com.example.crocanti_chiken_s5.data.remote.dto.SyncRequestDto
import com.example.crocanti_chiken_s5.data.remote.dto.SyncResponseDto
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST

interface ApiService {

    @GET("api/productos")
    suspend fun getProductos(): Response<List<ProductoDto>>

    @GET("api/promociones")
    suspend fun getPromociones(): Response<List<PromocionDto>>

    @POST("api/sync")
    suspend fun sincronizarOperaciones(@Body request: SyncRequestDto): Response<SyncResponseDto>
}
