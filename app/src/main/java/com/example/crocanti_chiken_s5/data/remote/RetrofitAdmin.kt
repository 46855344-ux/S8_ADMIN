package com.example.crocanti_chiken_s5.data.remote

import com.example.crocanti_chiken_s5.BuildConfig
import com.example.crocanti_chiken_s5.BuildConfig.BASE_URL
import com.example.crocanti_chiken_s5.data.remote.api.ApiService
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit

object RetrofitAdmin {

    // 🌐 CONFIGURACIÓN DEL SERVIDOR (Rol Servidor / Backend API):
    // Android 17 (targetSdk 37) bloquea las IP de red local (10.0.2.2, 192.168.x.x)
    // si la app no tiene el permiso ACCESS_LOCAL_NETWORK.
    // Emulador o celular por USB: ejecuta `adb reverse tcp:3000 tcp:3000`
    // y usa 127.0.0.1 (loopback no está bloqueado por esa restricción).
    // Backend desplegado: URL HTTPS del servicio
    // La URL se define en build.gradle.kts y se puede cambiar con -PbaseUrl.
    //private val BASE_URL = BuildConfig.BASE_URL
    private val BASE_URL = "https://crocanti-ml-eta-pbi-api-backend.onrender.com/"
    private val loggingInterceptor = HttpLoggingInterceptor().apply {
        level = HttpLoggingInterceptor.Level.BODY
    }

    // Adjunta el JWT de la sesión a todas las peticiones.
    private val okHttpClient = OkHttpClient.Builder()
        .addInterceptor { chain ->
            val constructor = chain.request().newBuilder()
            TokenStore.token?.let { token ->
                constructor.header("Authorization", "Bearer $token")
            }
            chain.proceed(constructor.build())
        }
        .addInterceptor(loggingInterceptor)
        .connectTimeout(15, TimeUnit.SECONDS)
        .readTimeout(15, TimeUnit.SECONDS)
        .writeTimeout(15, TimeUnit.SECONDS)
        .build()

    val apiService: ApiService by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .client(okHttpClient)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(ApiService::class.java)
    }
}
