package com.example.crocanti_chiken_s5.ui.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.example.crocanti_chiken_s5.data.local.entities.Usuario
import com.example.crocanti_chiken_s5.ui.screens.FormProductoScreen
import com.example.crocanti_chiken_s5.ui.screens.FormPromocionScreen
import com.example.crocanti_chiken_s5.ui.screens.HomeScreen
import com.example.crocanti_chiken_s5.ui.screens.ListaProductosScreen
import com.example.crocanti_chiken_s5.ui.screens.ListaPromocionesScreen
import com.example.crocanti_chiken_s5.ui.screens.LoginScreen
import com.example.crocanti_chiken_s5.ui.screens.RegistroScreen
import com.example.crocanti_chiken_s5.ui.screens.SplashScreen
import com.example.crocanti_chiken_s5.ui.screens.SyncScreen
import com.example.crocanti_chiken_s5.viewmodel.AuthViewModel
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
}

@Composable
fun AppNavigation(
    navController: NavHostController,
    authViewModel: AuthViewModel,
    productoViewModel: ProductoViewModel,
    promocionViewModel: PromocionViewModel,
    syncViewModel: SyncViewModel? = null
) {
    var usuarioActual by remember { mutableStateOf<Usuario?>(null) }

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
            usuarioActual?.let { usuario ->
                HomeScreen(
                    usuario = usuario,
                    syncViewModel = syncViewModel,
                    onGestionarProductos = { navController.navigate(Routes.LISTA_PRODUCTOS) },
                    onGestionarPromociones = { navController.navigate(Routes.LISTA_PROMOCIONES) },
                    onAbrirSync = { navController.navigate(Routes.SYNC) },
                    onCerrarSesion = {
                        usuarioActual = null
                        authViewModel.resetState()
                        navController.navigate(Routes.LOGIN) {
                            popUpTo(Routes.HOME) { inclusive = true }
                        }
                    }
                )
            }
        }

        composable(Routes.LISTA_PRODUCTOS) {
            ListaProductosScreen(
                viewModel = productoViewModel,
                syncViewModel = syncViewModel,
                onBackClick = { navController.popBackStack() },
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
                onBackClick = { navController.popBackStack() },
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
    }
}
