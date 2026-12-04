package com.example.crocanti_chiken_s5.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.crocanti_chiken_s5.data.remote.api.ApiService
import com.example.crocanti_chiken_s5.data.remote.dto.CerrarCajaRequest
import com.example.crocanti_chiken_s5.data.remote.dto.CierreCajaDto
import com.example.crocanti_chiken_s5.data.remote.dto.CierreRegistroDto
import com.example.crocanti_chiken_s5.data.remote.dto.MetricasEtaDto
import com.example.crocanti_chiken_s5.data.remote.dto.ResumenCreditoDto
import com.example.crocanti_chiken_s5.data.remote.dto.SimulacionCuotaDto
import com.example.crocanti_chiken_s5.data.remote.dto.SimulacionCuotaRequest
import com.example.crocanti_chiken_s5.data.remote.dto.SolicitudCreditoRequest
import com.example.crocanti_chiken_s5.data.remote.dto.TableroDto
import kotlinx.coroutines.launch

data class FinanzasUiState(
    val cierre: CierreCajaDto? = null,
    val cierres: List<CierreRegistroDto> = emptyList(),
    val resumenCredito: ResumenCreditoDto? = null,
    val simulacionCredito: SimulacionCuotaDto? = null,
    val tablero: TableroDto? = null,
    val metricasEta: MetricasEtaDto? = null,
    val isLoadingCaja: Boolean = false,
    val isLoadingCredito: Boolean = false,
    val isLoadingSimulacion: Boolean = false,
    val isLoadingTablero: Boolean = false,
    val isLoadingEta: Boolean = false,
    val isSaving: Boolean = false,
    val isPayingCuota: Boolean = false,
    val mensaje: String? = null
)

class FinanzasViewModel(private val apiService: ApiService) : ViewModel() {

    var uiState by mutableStateOf(FinanzasUiState())
        private set

    fun cargarCaja(fecha: String) {
        viewModelScope.launch {
            uiState = uiState.copy(isLoadingCaja = true, mensaje = null)
            try {
                val cierre = apiService.getCierreCaja(fecha)
                val historial = apiService.getCierresCaja()
                uiState = uiState.copy(
                    cierre = cierre.body(),
                    cierres = historial.body().orEmpty(),
                    isLoadingCaja = false
                )
            } catch (e: Exception) {
                uiState = uiState.copy(
                    isLoadingCaja = false,
                    mensaje = "No se pudo cargar la caja: ${e.localizedMessage}"
                )
            }
        }
    }

    fun cerrarCaja(fecha: String, abonosBanco: Double, justificacion: String) {
        viewModelScope.launch {
            uiState = uiState.copy(isSaving = true, mensaje = null)
            try {
                val response = apiService.cerrarCaja(
                    CerrarCajaRequest(
                        fecha = fecha,
                        abonosBanco = abonosBanco,
                        justificacion = justificacion.takeIf { it.isNotBlank() }
                    )
                )
                if (response.isSuccessful) {
                    uiState = uiState.copy(
                        isSaving = false,
                        mensaje = "Caja cerrada correctamente",
                        cierre = uiState.cierre?.copy(cierre = response.body()?.cierre)
                    )
                    cargarCaja(fecha)
                } else {
                    val detalle = response.errorBody()?.string().orEmpty()
                    uiState = uiState.copy(
                        isSaving = false,
                        mensaje = errorDe(detalle, response.code())
                    )
                }
            } catch (e: Exception) {
                uiState = uiState.copy(
                    isSaving = false,
                    mensaje = "Sin conexión: no se pudo cerrar la caja."
                )
            }
        }
    }

    fun cargarCredito() {
        viewModelScope.launch {
            uiState = uiState.copy(isLoadingCredito = true, mensaje = null)
            try {
                val response = apiService.getResumenCredito()
                if (response.isSuccessful) {
                    uiState = uiState.copy(
                        resumenCredito = response.body(),
                        isLoadingCredito = false
                    )
                } else {
                    uiState = uiState.copy(
                        isLoadingCredito = false,
                        mensaje = "No se pudo cargar el crédito (código ${response.code()})"
                    )
                }
            } catch (e: Exception) {
                uiState = uiState.copy(
                    isLoadingCredito = false,
                    mensaje = "Sin conexión: no se pudo cargar el crédito."
                )
            }
        }
    }

    fun simularCuotaCredito(monto: Double, plazoMeses: Int) {
        if (monto <= 0) {
            uiState = uiState.copy(mensaje = "El monto debe ser mayor a 0")
            return
        }
        if (plazoMeses <= 0) {
            uiState = uiState.copy(mensaje = "Selecciona un plazo válido")
            return
        }
        viewModelScope.launch {
            uiState = uiState.copy(isLoadingSimulacion = true, mensaje = null)
            try {
                val response = apiService.simularCuotaCredito(
                    SimulacionCuotaRequest(monto = monto, plazoMeses = plazoMeses)
                )
                if (response.isSuccessful && response.body() != null) {
                    uiState = uiState.copy(
                        simulacionCredito = response.body(),
                        isLoadingSimulacion = false
                    )
                } else {
                    uiState = uiState.copy(
                        isLoadingSimulacion = false,
                        mensaje = "No se pudo simular la cuota (código ${response.code()})"
                    )
                }
            } catch (e: Exception) {
                uiState = uiState.copy(
                    isLoadingSimulacion = false,
                    mensaje = "Sin conexión: no se pudo simular la cuota."
                )
            }
        }
    }

    fun solicitarCredito(
        monto: Double,
        plazoMeses: Int,
        autorizaCompartir: Boolean,
        finalidad: String = "Segunda freidora"
    ) {
        if (monto <= 0) {
            uiState = uiState.copy(mensaje = "El monto debe ser mayor a 0")
            return
        }
        if (plazoMeses <= 0) {
            uiState = uiState.copy(mensaje = "Selecciona un plazo válido")
            return
        }
        if (!autorizaCompartir) {
            uiState = uiState.copy(
                mensaje = "Debes autorizar expresamente compartir el resumen de ventas"
            )
            return
        }
        viewModelScope.launch {
            uiState = uiState.copy(isSaving = true, mensaje = null)
            try {
                val response = apiService.solicitarCredito(
                    SolicitudCreditoRequest(
                        montoSolicitado = monto,
                        plazoMeses = plazoMeses,
                        autorizaCompartir = true,
                        finalidad = finalidad
                    )
                )
                if (response.isSuccessful) {
                    uiState = uiState.copy(
                        isSaving = false,
                        mensaje = "Solicitud enviada al comité del banco"
                    )
                    cargarCredito()
                } else {
                    val detalle = response.errorBody()?.string().orEmpty()
                    uiState = uiState.copy(
                        isSaving = false,
                        mensaje = errorDe(detalle, response.code())
                    )
                }
            } catch (e: Exception) {
                uiState = uiState.copy(
                    isSaving = false,
                    mensaje = "Sin conexión: no se pudo enviar la solicitud."
                )
            }
        }
    }

    fun pagarCuotaCredito(cuotaId: Int) {
        if (cuotaId <= 0) return
        viewModelScope.launch {
            uiState = uiState.copy(isPayingCuota = true, mensaje = null)
            try {
                val response = apiService.pagarCuotaCredito(cuotaId)
                if (response.isSuccessful) {
                    val banco = response.body()?.banco ?: "Banco Andino"
                    uiState = uiState.copy(
                        isPayingCuota = false,
                        mensaje = "Pago confirmado por $banco"
                    )
                    cargarCredito()
                } else {
                    val detalle = response.errorBody()?.string().orEmpty()
                    uiState = uiState.copy(
                        isPayingCuota = false,
                        mensaje = errorDe(detalle, response.code())
                    )
                }
            } catch (e: Exception) {
                uiState = uiState.copy(
                    isPayingCuota = false,
                    mensaje = "Sin conexión: no se pudo pagar la cuota."
                )
            }
        }
    }

    fun cargarTablero() {
        viewModelScope.launch {
            uiState = uiState.copy(isLoadingTablero = true, mensaje = null)
            try {
                val response = apiService.getTablero()
                if (response.isSuccessful) {
                    uiState = uiState.copy(
                        tablero = response.body(),
                        isLoadingTablero = false
                    )
                } else {
                    uiState = uiState.copy(
                        isLoadingTablero = false,
                        mensaje = "No se pudo cargar el tablero (código ${response.code()})"
                    )
                }
            } catch (e: Exception) {
                uiState = uiState.copy(
                    isLoadingTablero = false,
                    mensaje = "Sin conexión: no se pudo cargar el tablero."
                )
            }
        }
    }

    fun cargarModeloEta() {
        viewModelScope.launch {
            uiState = uiState.copy(isLoadingEta = true)
            try {
                val response = apiService.getMetricasEta()
                if (response.isSuccessful) {
                    uiState = uiState.copy(
                        metricasEta = response.body(),
                        isLoadingEta = false
                    )
                } else {
                    uiState = uiState.copy(isLoadingEta = false)
                }
            } catch (_: Exception) {
                uiState = uiState.copy(isLoadingEta = false)
            }
        }
    }

    fun limpiarMensaje() {
        uiState = uiState.copy(mensaje = null)
    }

    private fun errorDe(cuerpo: String?, codigo: Int): String {
        if (!cuerpo.isNullOrBlank()) {
            try {
                val mensaje = org.json.JSONObject(cuerpo).optString("error")
                if (mensaje.isNotBlank()) return mensaje
            } catch (_: Exception) {
                // El cuerpo no era JSON: se usa el mensaje genérico.
            }
        }
        return "No se pudo completar la operación (código $codigo)"
    }
}
