package com.example.crocanti_chiken_s5.worker

import android.content.Context
import androidx.work.Constraints
import androidx.work.CoroutineWorker
import androidx.work.ExistingWorkPolicy
import androidx.work.NetworkType
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import com.example.crocanti_chiken_s5.data.local.AppDatabase
import com.example.crocanti_chiken_s5.data.local.session.SessionManager
import com.example.crocanti_chiken_s5.data.remote.RetrofitAdmin
import com.example.crocanti_chiken_s5.data.repository.SyncRepository

class SyncWorker(
    appContext: Context,
    workerParams: WorkerParameters
) : CoroutineWorker(appContext, workerParams) {

    override suspend fun doWork(): Result {
        return try {
            val database = AppDatabase.getDB(applicationContext)
            val apiService = RetrofitAdmin.apiService
            val syncRepository = SyncRepository(database, apiService)
            val sessionManager = SessionManager(applicationContext)
            val rol = sessionManager.obtenerRol().orEmpty().lowercase()
            val esDueno = rol in setOf("administrador", "admin", "dueno", "dueño")

            // Solo el dueño modifica el catálogo. Cajero y cocina descargan
            // datos, pero no deben enviar operaciones de productos.
            if (esDueno) {
                syncRepository.encolarCatalogoCompleto()
                syncRepository.sincronizarColaPendientes()
            }
            syncRepository.descargarDatosRemotos()

            // Retornamos success para evitar bucles infinitos de reintentos por parte de WorkManager
            Result.success()
        } catch (e: Exception) {
            e.printStackTrace()
            Result.retry()
        }
    }

    companion object {
        private const val WORK_NAME = "SyncWorker_Crocanti"

        fun enqueueSyncWork(context: Context) {
            val constraints = Constraints.Builder()
                .setRequiredNetworkType(NetworkType.CONNECTED)
                .build()

            val syncRequest = OneTimeWorkRequestBuilder<SyncWorker>()
                .setConstraints(constraints)
                .build()

            WorkManager.getInstance(context).enqueueUniqueWork(
                WORK_NAME,
                ExistingWorkPolicy.REPLACE,
                syncRequest
            )
        }
    }
}
