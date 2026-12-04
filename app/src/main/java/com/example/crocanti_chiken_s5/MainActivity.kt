package com.example.crocanti_chiken_s5

import android.os.Bundle
import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import androidx.core.content.ContextCompat
import androidx.lifecycle.lifecycleScope
import androidx.navigation.compose.rememberNavController
import com.example.crocanti_chiken_s5.data.local.SeedData
import com.example.crocanti_chiken_s5.data.remote.TokenStore
import com.example.crocanti_chiken_s5.di.AppContainer
import com.example.crocanti_chiken_s5.ui.navigation.AppNavigation
import com.example.crocanti_chiken_s5.ui.theme.CrocantiTheme
import com.example.crocanti_chiken_s5.util.NotificationHelper
import com.example.crocanti_chiken_s5.viewmodel.AuthViewModel
import com.example.crocanti_chiken_s5.viewmodel.FinanzasViewModel
import com.example.crocanti_chiken_s5.viewmodel.PedidoViewModel
import com.example.crocanti_chiken_s5.viewmodel.ProduccionViewModel
import com.example.crocanti_chiken_s5.viewmodel.ProductoViewModel
import com.example.crocanti_chiken_s5.viewmodel.PromocionViewModel
import com.example.crocanti_chiken_s5.viewmodel.SyncViewModel
import com.example.crocanti_chiken_s5.worker.SyncWorker
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {

    private var syncJob: Job? = null
    private var rolActual: String = ""

    private val appContainer: AppContainer by lazy {
        (application as CrocantiApplication).container
    }

    val authViewModel by lazy {
        AuthViewModel(appContainer.authRepository)
    }

    val productoViewModel by lazy {
        ProductoViewModel(appContainer.productoRepository)
    }

    val promocionViewModel by lazy {
        PromocionViewModel(
            appContainer.promocionRepository,
            appContainer.productoRepository
        )
    }

    val syncViewModel by lazy {
        SyncViewModel(
            appContainer.syncRepository,
            appContainer.authRepository,
            applicationContext
        )
    }

    val pedidoViewModel by lazy {
        PedidoViewModel(appContainer.apiService)
    }

    val finanzasViewModel by lazy {
        FinanzasViewModel(appContainer.apiService)
    }

    val produccionViewModel by lazy {
        ProduccionViewModel(appContainer.produccionRepository)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        SeedData.insertarDatosIniciales(appContainer.database)

        NotificationHelper.crearCanal(this)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            ContextCompat.checkSelfPermission(
                this,
                Manifest.permission.POST_NOTIFICATIONS
            ) != PackageManager.PERMISSION_GRANTED
        ) {
            requestPermissions(arrayOf(Manifest.permission.POST_NOTIFICATIONS), 1004)
        }

        // Variante LAN: Android 17 exige permiso de red local para conectarse
        // a la IP de la PC. En el build loopback (127.0.0.1) no se solicita.
        if (Build.VERSION.SDK_INT >= 37 && BuildConfig.RED_LOCAL &&
            ContextCompat.checkSelfPermission(
                this,
                "android.permission.ACCESS_LOCAL_NETWORK"
            ) != PackageManager.PERMISSION_GRANTED
        ) {
            requestPermissions(
                arrayOf("android.permission.ACCESS_LOCAL_NETWORK"),
                1003
            )
        }

        // Restaura el JWT guardado para que la sincronización funcione
        // aunque la app se haya cerrado y vuelto a abrir.
        lifecycleScope.launch {
            appContainer.sessionManager.usuarioTokenFlow.collect { token ->
                TokenStore.actualizar(token)
                if (!token.isNullOrBlank()) {
                    SyncWorker.enqueueSyncWork(applicationContext)
                }
            }
        }

        lifecycleScope.launch {
            appContainer.sessionManager.usuarioRolFlow.collect { rol ->
                rolActual = rol.orEmpty()
            }
        }

        setContent {
            CrocantiTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    val navController = rememberNavController()

                    AppNavigation(
                        navController = navController,
                        authViewModel = authViewModel,
                        productoViewModel = productoViewModel,
                        promocionViewModel = promocionViewModel,
                        syncViewModel = syncViewModel,
                        pedidoViewModel = pedidoViewModel,
                        finanzasViewModel = finanzasViewModel,
                        produccionViewModel = produccionViewModel
                    )
                }
            }
        }
    }

    override fun onResume() {
        super.onResume()
        iniciarSincronizacionAutomatica()
    }

    override fun onPause() {
        super.onPause()
        syncJob?.cancel()
        syncJob = null
    }

    // Refresco casi en tiempo real mientras la app está visible:
    // sube cambios locales y vuelve a leer catálogo, promociones y pedidos.
    private fun iniciarSincronizacionAutomatica() {
        syncJob?.cancel()
        syncJob = lifecycleScope.launch {
            while (isActive) {
                // Antes de iniciar sesión no hay token: se espera sin
                // golpear la API ni generar errores 401. Si el token se
                // perdió (login offline), se recupera automáticamente.
                val conSesion = TokenStore.hayToken() ||
                    appContainer.authRepository.asegurarToken()
                if (conSesion) {
                    val esDueno = rolActual.lowercase() in
                        setOf("administrador", "admin", "dueno", "dueño")
                    val esCajero = rolActual.equals("cajero", ignoreCase = true)

                    // Solo el dueño modifica catálogo/promociones. Cajero y
                    // cocina igual descargan datos para ver los pedidos.
                    if (esDueno) {
                        appContainer.syncRepository.encolarCatalogoCompleto()
                        appContainer.syncRepository.sincronizarColaPendientes()
                    }
                    appContainer.syncRepository.descargarDatosRemotos()
                    if (!pedidoViewModel.uiState.isLoading) {
                        pedidoViewModel.cargarPedidos()
                    }
                    if (esDueno || esCajero) {
                        pedidoViewModel.cargarRepartidores()
                    }
                }
                delay(INTERVALO_SINCRONIZACION_MS)
            }
        }
    }

    private companion object {
        const val INTERVALO_SINCRONIZACION_MS = 20_000L
    }
}
