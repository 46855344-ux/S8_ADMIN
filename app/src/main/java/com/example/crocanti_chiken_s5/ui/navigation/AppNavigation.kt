package com.example.crocanti_chiken_s5.ui.navigation

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.example.crocanti_chiken_s5.data.local.entities.Usuario
import com.example.crocanti_chiken_s5.ui.screens.FormProductoScreen
import com.example.crocanti_chiken_s5.ui.screens.FormPromocionScreen
import com.example.crocanti_chiken_s5.ui.screens.AnaliticaScreen
import com.example.crocanti_chiken_s5.ui.screens.CajaScreen
import com.example.crocanti_chiken_s5.ui.screens.CreditoScreen
import com.example.crocanti_chiken_s5.ui.screens.HomeScreen
import com.example.crocanti_chiken_s5.ui.screens.ListaProductosScreen
import com.example.crocanti_chiken_s5.ui.screens.ListaPromocionesScreen
import com.example.crocanti_chiken_s5.ui.screens.LoginScreen
import com.example.crocanti_chiken_s5.ui.screens.PedidosScreen
import com.example.crocanti_chiken_s5.ui.screens.ProduccionScreen
import com.example.crocanti_chiken_s5.ui.screens.RegistroScreen
import com.example.crocanti_chiken_s5.ui.screens.SplashScreen
import com.example.crocanti_chiken_s5.ui.screens.SyncScreen
import com.example.crocanti_chiken_s5.viewmodel.AuthViewModel
import com.example.crocanti_chiken_s5.viewmodel.FinanzasViewModel
import com.example.crocanti_chiken_s5.viewmodel.PedidoViewModel
import com.example.crocanti_chiken_s5.viewmodel.ProduccionViewModel
import com.example.crocanti_chiken_s5.viewmodel.ProductoViewModel
import com.example.crocanti_chiken_s5.viewmodel.PromocionViewModel
import com.example.crocanti_chiken_s5.viewmodel.SyncViewModel

object Routes {
    const val SPLASH = "splash"
    const val LOGIN = "login"
    const val REGISTRO = "registro"
    const val HOME = "home"
    const val LISTA_PRODUCTOS = "lista_productos"
    const val FORM_PRODUCTO = "form_producto/{productoId}"
    const val LISTA_PROMOCIONES = "lista_promociones"
    const val FORM_PROMOCION = "form_promocion"
    const val SYNC = "sync"
    const val PEDIDOS = "pedidos"
    const val CAJA = "caja"
    const val CREDITO = "credito"
    const val ANALITICA = "analitica"
    const val PRODUCCION = "produccion"
}

@Composable
fun AppNavigation(
    navController: NavHostController,
    authViewModel: AuthViewModel,
    productoViewModel: ProductoViewModel,
    promocionViewModel: PromocionViewModel,
    syncViewModel: SyncViewModel? = null,
    pedidoViewModel: PedidoViewModel,
    finanzasViewModel: FinanzasViewModel,
    produccionViewModel: ProduccionViewModel
) {
    var usuarioActual by remember { mutableStateOf<Usuario?>(null) }
    var sesionRestaurada by remember { mutableStateOf(false) }

    // Android puede recrear la actividad (rotación, cambio de ventana o muerte
    // del proceso). El usuario en memoria se perdería y HOME quedaría vacío.
    // La sesión persistida en DataStore se vuelve a cargar aquí.
    LaunchedEffect(authViewModel) {
        val flujo = authViewModel.usuarioSesionFlow
        if (flujo == null) {
            sesionRestaurada = true
        } else {
            flujo.collect { sesion ->
                usuarioActual = sesion?.let {
                    Usuario(
                        id = 0,
                        nombre = it.nombre,
                        correo = it.correo,
                        clave = "",
                        rol = it.rol
                    )
                }
                sesionRestaurada = true
            }
        }
    }

    // Vuelve a HOME sin dejar el NavHost vacío. Si HOME ya no está en la
    // pila (por ejemplo, tras restaurar CAJA como única pantalla), se navega
    // a HOME de nuevo en lugar de mostrar una pantalla en blanco.
    val volverAlHome: () -> Unit = {
        val volvio = navController.popBackStack(Routes.HOME, inclusive = false)
        if (!volvio) {
            navController.navigate(Routes.HOME) {
                popUpTo(navController.graph.id) { inclusive = true }
                launchSingleTop = true
            }
        }
    }

    NavHost(navController = navController, startDestination = Routes.SPLASH) {
        composable(Routes.SPLASH) {
            SplashScreen {
                navController.navigate(Routes.LOGIN) {
                    popUpTo(Routes.SPLASH) { inclusive = true }
                }
            }
        }

        composable(Routes.LOGIN) {
            LoginScreen(
                viewModel = authViewModel,
                onLoginSuccess = { usuario ->
                    usuarioActual = usuario
                    sesionRestaurada = true
                    navController.navigate(Routes.HOME) {
                        popUpTo(Routes.LOGIN) { inclusive = true }
                    }
                },
                onIrRegistro = {
                    navController.navigate(Routes.REGISTRO)
                }
            )
        }

        composable(Routes.REGISTRO) {
            RegistroScreen(
                viewModel = authViewModel,
                onRegistroExitoso = {
                    navController.navigate(Routes.LOGIN) {
                        popUpTo(Routes.REGISTRO) { inclusive = true }
                    }
                },
                onVolverLogin = {
                    navController.popBackStack()
                }
            )
        }

        composable(Routes.HOME) {
            val usuario = usuarioActual
            when {
                !sesionRestaurada -> {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator()
                    }
                }

                usuario == null -> {
                    // No hay sesión persistida: en lugar de dejar HOME vacío,
                    // se regresa al login.
                    LaunchedEffect(Unit) {
                        navController.navigate(Routes.LOGIN) {
                            popUpTo(Routes.HOME) { inclusive = true }
                        }
                    }
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator()
                    }
                }

                else -> {
                    HomeScreen(
                        usuario = usuario,
                        syncViewModel = syncViewModel,
                        onGestionarProductos = { navController.navigate(Routes.LISTA_PRODUCTOS) },
                        onGestionarPromociones = { navController.navigate(Routes.LISTA_PROMOCIONES) },
                        onVerPedidos = { navController.navigate(Routes.PEDIDOS) },
                        onAbrirSync = { navController.navigate(Routes.SYNC) },
                        onAbrirCaja = { navController.navigate(Routes.CAJA) },
                        onAbrirCredito = { navController.navigate(Routes.CREDITO) },
                        onAbrirAnalitica = { navController.navigate(Routes.ANALITICA) },
                        onAbrirProduccion = { navController.navigate(Routes.PRODUCCION) },
                        onCerrarSesion = {
                            usuarioActual = null
                            authViewModel.cerrarSesion()
                            navController.navigate(Routes.LOGIN) {
                                popUpTo(Routes.HOME) { inclusive = true }
                            }
                        }
                    )
                }
            }
        }

        composable(Routes.LISTA_PRODUCTOS) {
            ListaProductosScreen(
                viewModel = productoViewModel,
                syncViewModel = syncViewModel,
                onBackClick = volverAlHome,
                onCrearProducto = {
                    navController.navigate("form_producto/0")
                },
                onEditarProducto = { producto ->
                    navController.navigate("form_producto/${producto.id}")
                },
                onAbrirSync = { navController.navigate(Routes.SYNC) }
            )
        }

        composable(
            route = Routes.FORM_PRODUCTO,
            arguments = listOf(navArgument("productoId") { type = NavType.IntType })
        ) { backStackEntry ->
            val productoId = backStackEntry.arguments?.getInt("productoId") ?: 0
            val productoEditar = if (productoId > 0) {
                productoViewModel.uiState.productos.find { it.id == productoId }
            } else null

            FormProductoScreen(
                viewModel = productoViewModel,
                productoEditar = productoEditar,
                onBackClick = { navController.popBackStack() }
            )
        }

        composable(Routes.LISTA_PROMOCIONES) {
            ListaPromocionesScreen(
                viewModel = promocionViewModel,
                syncViewModel = syncViewModel,
                onBackClick = volverAlHome,
                onCrearPromocion = { navController.navigate(Routes.FORM_PROMOCION) },
                onAbrirSync = { navController.navigate(Routes.SYNC) }
            )
        }

        composable(Routes.FORM_PROMOCION) {
            FormPromocionScreen(
                viewModel = promocionViewModel,
                onBackClick = { navController.popBackStack() }
            )
        }

        composable(Routes.SYNC) {
            syncViewModel?.let { vm ->
                SyncScreen(
                    viewModel = vm,
                    onBackClick = { navController.popBackStack() }
                )
            }
        }

        composable(Routes.PEDIDOS) {
            val rolActual = usuarioActual?.rol.orEmpty().lowercase()
            val esDueno = rolActual in setOf("administrador", "admin", "dueno", "dueño")
            val esCajero = rolActual == "cajero"
            val esCocina = rolActual == "cocina" || rolActual == "cocinero"

            PedidosScreen(
                viewModel = pedidoViewModel,
                syncViewModel = syncViewModel,
                onBackClick = volverAlHome,
                onAbrirSync = { navController.navigate(Routes.SYNC) },
                puedeCambiarEstado = esDueno || esCocina,
                puedeAsignar = esDueno || esCajero,
                puedeSincronizar = esDueno,
                modoCocina = esCocina
            )
        }

        composable(Routes.CAJA) {
            CajaScreen(
                viewModel = finanzasViewModel,
                onBackClick = volverAlHome
            )
        }

        composable(Routes.CREDITO) {
            val rolActual = usuarioActual?.rol.orEmpty().lowercase()
            val esDueno = rolActual in setOf("administrador", "admin", "dueno", "dueño")
            if (esDueno) {
                CreditoScreen(
                    viewModel = finanzasViewModel,
                    onBackClick = volverAlHome
                )
            } else {
                LaunchedEffect(Unit) {
                    navController.navigate(Routes.HOME) {
                        popUpTo(navController.graph.id) { inclusive = true }
                        launchSingleTop = true
                    }
                }
                Box(
                    modifier = androidx.compose.ui.Modifier.fillMaxSize(),
                    contentAlignment = androidx.compose.ui.Alignment.Center
                ) {
                    CircularProgressIndicator()
                }
            }
        }

        composable(Routes.ANALITICA) {
            val rolActual = usuarioActual?.rol.orEmpty().lowercase()
            val esDueno = rolActual in setOf("administrador", "admin", "dueno", "dueño")
            if (esDueno) {
                AnaliticaScreen(
                    viewModel = finanzasViewModel,
                    onBackClick = volverAlHome
                )
            } else {
                LaunchedEffect(Unit) {
                    navController.navigate(Routes.HOME) {
                        popUpTo(navController.graph.id) { inclusive = true }
                        launchSingleTop = true
                    }
                }
                Box(
                    modifier = androidx.compose.ui.Modifier.fillMaxSize(),
                    contentAlignment = androidx.compose.ui.Alignment.Center
                ) {
                    CircularProgressIndicator()
                }
            }
        }

        composable(Routes.PRODUCCION) {
            ProduccionScreen(
                viewModel = produccionViewModel,
                onBackClick = volverAlHome
            )
        }
    }
}
