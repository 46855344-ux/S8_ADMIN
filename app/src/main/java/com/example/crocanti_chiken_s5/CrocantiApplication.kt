package com.example.crocanti_chiken_s5

import android.app.Application
import androidx.work.Constraints
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.NetworkType
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import com.example.crocanti_chiken_s5.di.AppContainer
import com.example.crocanti_chiken_s5.worker.CreditoReminderWorker
import com.example.crocanti_chiken_s5.worker.SyncWorker
import java.util.concurrent.TimeUnit

class CrocantiApplication : Application() {

    lateinit var container: AppContainer

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)
        programarSincronizacion()
        programarRecordatorioCredito()
    }

    /**
     * Deja la cola offline trabajando aunque el usuario no abra el centro de
     * sincronización: WorkManager reintenta cada 15 minutos con red.
     */
    private fun programarSincronizacion() {
        try {
            val constraints = Constraints.Builder()
                .setRequiredNetworkType(NetworkType.CONNECTED)
                .build()

            val request = PeriodicWorkRequestBuilder<SyncWorker>(
                15,
                TimeUnit.MINUTES
            )
                .setConstraints(constraints)
                .build()

            WorkManager.getInstance(this).enqueueUniquePeriodicWork(
                "CrocantiAdminSync",
                ExistingPeriodicWorkPolicy.KEEP,
                request
            )
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    private fun programarRecordatorioCredito() {
        try {
            val constraints = Constraints.Builder()
                .setRequiredNetworkType(NetworkType.CONNECTED)
                .build()

            val request = PeriodicWorkRequestBuilder<CreditoReminderWorker>(
                1,
                TimeUnit.DAYS
            )
                .setConstraints(constraints)
                .build()

            WorkManager.getInstance(this).enqueueUniquePeriodicWork(
                "CrocantiCreditoReminder",
                ExistingPeriodicWorkPolicy.KEEP,
                request
            )
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }
}
