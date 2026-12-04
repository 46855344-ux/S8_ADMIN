package com.example.crocanti_chiken_s5.di

import android.content.Context
import com.example.crocanti_chiken_s5.data.local.AppDatabase
import com.example.crocanti_chiken_s5.data.local.session.SessionManager
import com.example.crocanti_chiken_s5.data.remote.RetrofitAdmin
import com.example.crocanti_chiken_s5.data.remote.api.ApiService
import com.example.crocanti_chiken_s5.data.repository.AuthRepository
import com.example.crocanti_chiken_s5.data.repository.ProduccionRepository
import com.example.crocanti_chiken_s5.data.repository.ProductoRepository
import com.example.crocanti_chiken_s5.data.repository.PromocionRepository
import com.example.crocanti_chiken_s5.data.repository.SyncRepository

class AppContainer(private val context: Context) {

    val database: AppDatabase by lazy {
        AppDatabase.getDB(context)
    }

    val sessionManager: SessionManager by lazy {
        SessionManager(context)
    }

    val apiService: ApiService by lazy {
        RetrofitAdmin.apiService
    }

    val syncRepository: SyncRepository by lazy {
        SyncRepository(database, apiService)
    }

    val authRepository: AuthRepository by lazy {
        AuthRepository(database.usuarioDao(), sessionManager, apiService)
    }

    val productoRepository: ProductoRepository by lazy {
        ProductoRepository(database.productoDao(), syncRepository)
    }

    val promocionRepository: PromocionRepository by lazy {
        PromocionRepository(database.promocionDao(), syncRepository)
    }

    val produccionRepository: ProduccionRepository by lazy {
        ProduccionRepository(database.produccionDao(), apiService)
    }
}
