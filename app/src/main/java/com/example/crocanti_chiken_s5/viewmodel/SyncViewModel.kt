package com.example.crocanti_chiken_s5.viewmodel

import android.content.Context
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.crocanti_chiken_s5.data.local.entities.OperacionPendienteEntity
import com.example.crocanti_chiken_s5.data.local.entities.SyncMetadataEntity
import com.example.crocanti_chiken_s5.data.repository.AuthRepository
import com.example.crocanti_chiken_s5.data.repository.SyncRepository
import com.example.crocanti_chiken_s5.util.ConnectivityObserver
import com.example.crocanti_chiken_s5.util.NetworkConnectivityObserver
import com.example.crocanti_chiken_s5.worker.SyncWorker
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

data class SyncUiState(
    val pendientesCount: Int = 0,
    val operacionesPendientes: List<OperacionPendienteEntity> = emptyList(),
    val metadata: List<SyncMetadataEntity> = emptyList(),
    val isConnected: Boolean = true,
    val isSyncing: Boolean = false,
    val mensaje: String? = null
)

class SyncViewModel(
    private val syncRepository: SyncRepository,
    private val authRepository: AuthRepository,
    context: Context
) : ViewModel() {

    var uiState by mutableStateOf(SyncUiState())
        private set

    private val connectivityObserver: ConnectivityObserver = NetworkConnectivityObserver(context)

    init {
        observarRed()
        observarPendientes()
        observarMetadata()
    }

    private fun observarRed() {
        viewModelScope.launch {
            connectivityObserver.observe().collectLatest { status ->
                val connected = status == ConnectivityObserver.Status.Available
                uiState = uiState.copy(isConnected = connected)
            }
        }
    }

    private fun observarPendientes() {
        viewModelScope.launch {
            syncRepository.totalPendientesFlow.collectLatest { count ->
                uiState = uiState.copy(pendientesCount = count)
            }
        }
        viewModelScope.launch {
            syncRepository.operacionesPendientesFlow.collectLatest { lista ->
                uiState = uiState.copy(operacionesPendientes = lista)
            }
        }
    }

    private fun observarMetadata() {
        viewModelScope.launch {
            syncRepository.syncMetadataFlow.collectLatest { metadata ->
                uiState = uiState.copy(metadata = metadata)
            }
        }
    }

    fun sincronizarAhora(context: Context) {
        if (!uiState.isConnected) {
            uiState = uiState.copy(mensaje = "No hay conexión a internet para sincronizar.")
            return
        }

        uiState = uiState.copy(isSyncing = true, mensaje = "Iniciando sincronización...")
        viewModelScope.launch {
            if (!authRepository.asegurarToken()) {
                uiState = uiState.copy(
                    isSyncing = false,
                    mensaje = "No se pudo renovar la sesión. Verifica la conexión e inicia sesión."
                )
                return@launch
            }

            SyncWorker.enqueueSyncWork(context)
            val encolados = syncRepository.encolarCatalogoCompleto()
            val exitoCola = syncRepository.sincronizarColaPendientes()
            val exitoDescarga = syncRepository.descargarDatosRemotos()

            uiState = if (exitoCola && exitoDescarga) {
                uiState.copy(
                    isSyncing = false,
                    mensaje = "Sincronización completada. Productos enviados: $encolados."
                )
            } else {
                uiState.copy(isSyncing = false, mensaje = "Error o sincronización parcial en segundo plano.")
            }
        }
    }

    fun limpiarMensaje() {
        uiState = uiState.copy(mensaje = null)
    }
}
