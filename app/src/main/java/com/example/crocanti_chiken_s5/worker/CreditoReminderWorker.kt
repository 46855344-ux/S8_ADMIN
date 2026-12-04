package com.example.crocanti_chiken_s5.worker

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.example.crocanti_chiken_s5.data.local.session.SessionManager
import com.example.crocanti_chiken_s5.data.remote.RetrofitAdmin
import com.example.crocanti_chiken_s5.data.remote.TokenStore
import com.example.crocanti_chiken_s5.util.NotificationHelper
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * Revisa diariamente el cronograma del crédito y avisa al dueño cuando
 * una cuota vence en exactamente 3 días.
 */
class CreditoReminderWorker(
    appContext: Context,
    params: WorkerParameters
) : CoroutineWorker(appContext, params) {

    override suspend fun doWork(): Result {
        return try {
            val sessionManager = SessionManager(applicationContext)
            val rol = sessionManager.obtenerRol().orEmpty().lowercase()
            val esDueno = rol in setOf("administrador", "admin", "dueno", "dueño")
            if (!esDueno) return Result.success()

            val token = sessionManager.obtenerToken()
            if (token.isNullOrBlank()) return Result.success()
            TokenStore.actualizar(token)

            val response = RetrofitAdmin.apiService.getResumenCredito()
            if (!response.isSuccessful) return Result.retry()

            val cuotas = response.body()?.cronograma?.cuotas.orEmpty()
            val hoy = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())
            val preferences = applicationContext.getSharedPreferences(
                "crocanti_recordatorios_credito",
                Context.MODE_PRIVATE
            )

            cuotas
                .filter { it.estado != "PAGADA" && it.diasParaVencer == 3 }
                .forEach { cuota ->
                    val clave = "cuota_${cuota.id}_$hoy"
                    if (preferences.getBoolean(clave, false)) return@forEach

                    NotificationHelper.mostrar(
                        applicationContext,
                        6000 + cuota.id,
                        "Cuota de crédito próxima a vencer",
                        "La cuota #${cuota.numero} vence en 3 días " +
                            "(${String.format(Locale.getDefault(), "S/ %.2f", cuota.cuota)})."
                    )
                    preferences.edit().putBoolean(clave, true).apply()
                }

            Result.success()
        } catch (_: Exception) {
            Result.retry()
        }
    }
}
