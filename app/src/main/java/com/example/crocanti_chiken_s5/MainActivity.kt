package com.example.crocanti_chiken_s5

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import androidx.navigation.compose.rememberNavController
import com.example.crocanti_chiken_s5.data.local.SeedData
import com.example.crocanti_chiken_s5.di.AppContainer
import com.example.crocanti_chiken_s5.ui.navigation.AppNavigation
import com.example.crocanti_chiken_s5.ui.theme.CrocantiTheme
import com.example.crocanti_chiken_s5.viewmodel.AuthViewModel
import com.example.crocanti_chiken_s5.viewmodel.ProductoViewModel
import com.example.crocanti_chiken_s5.viewmodel.PromocionViewModel
import com.example.crocanti_chiken_s5.viewmodel.SyncViewModel

class MainActivity : ComponentActivity() {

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
        SyncViewModel(appContainer.syncRepository, applicationContext)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        SeedData.insertarDatosIniciales(appContainer.database)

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
                        syncViewModel = syncViewModel
                    )
                }
            }
        }
    }
}
