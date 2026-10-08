package com.example.crocanti_chiken_s5.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.LocalOffer
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.crocanti_chiken_s5.data.local.entities.Producto
import com.example.crocanti_chiken_s5.data.local.entities.Promocion
import com.example.crocanti_chiken_s5.ui.components.ConnectivityBanner
import com.example.crocanti_chiken_s5.ui.components.SkeletonCard
import com.example.crocanti_chiken_s5.ui.components.SyncStatusIndicator
import com.example.crocanti_chiken_s5.viewmodel.PromocionViewModel
import com.example.crocanti_chiken_s5.viewmodel.SyncViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ListaPromocionesScreen(
    viewModel: PromocionViewModel,
    syncViewModel: SyncViewModel? = null,
    onBackClick: () -> Unit,
    onCrearPromocion: () -> Unit,
    onAbrirSync: () -> Unit = {}
) {
    val uiState = viewModel.uiState
    val syncState = syncViewModel?.uiState
    var promocionAEliminar by remember { mutableStateOf<Promocion?>(null) }
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(uiState.mensaje) {
        uiState.mensaje?.let { msg ->
            snackbarHostState.showSnackbar(msg)
            viewModel.limpiarMensaje()
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Gestión de Promociones", color = MaterialTheme.colorScheme.onPrimary, fontWeight = FontWeight.Bold) },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.primary),
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Volver", tint = MaterialTheme.colorScheme.onPrimary)
                    }
                },
                actions = {
                    syncState?.let { state ->
                        SyncStatusIndicator(
                            pendientesCount = state.pendientesCount,
                            isSyncing = state.isSyncing,
                            onClick = onAbrirSync,
                            modifier = Modifier.padding(end = 4.dp)
                        )
                    }
                    IconButton(onClick = onCrearPromocion) {
                        Icon(Icons.Default.Add, contentDescription = "Crear", tint = MaterialTheme.colorScheme.onPrimary)
                    }
                }
            )
        },
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = onCrearPromocion,
                icon = { Icon(Icons.Default.Add, contentDescription = null) },
                text = { Text("Nueva Promoción") },
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary,
                shape = RoundedCornerShape(16.dp)
            )
        },
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) }
    ) { innerPadding ->
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(MaterialTheme.colorScheme.background)
        ) {
            val isExpanded = maxWidth >= 600.dp
            val minCellSize = if (isExpanded) 300.dp else 260.dp

            Column(modifier = Modifier.fillMaxSize()) {
                syncState?.let { state ->
                    ConnectivityBanner(isConnected = state.isConnected)
                }

                if (uiState.isLoading) {
                    LazyVerticalGrid(
                        columns = GridCells.Adaptive(minSize = minCellSize),
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp),
                        horizontalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        items(4) {
                            SkeletonCard()
                        }
                    }
                } else if (uiState.promociones.isEmpty()) {
                    Box(modifier = Modifier.fillMaxSize().padding(32.dp), contentAlignment = Alignment.Center) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(
                                imageVector = Icons.Default.LocalOffer,
                                contentDescription = null,
                                modifier = Modifier.size(64.dp),
                                tint = MaterialTheme.colorScheme.outline
                            )
                            Spacer(modifier = Modifier.height(16.dp))
                            Text(
                                text = "No hay promociones registradas.",
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = "Conéctate para sincronizar ofertas o crea una promoción nueva.",
                                textAlign = TextAlign.Center,
                                fontSize = 13.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                } else {
                    LazyVerticalGrid(
                        columns = GridCells.Adaptive(minSize = minCellSize),
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp),
                        horizontalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        items(
                            items = uiState.promociones,
                            key = { it.id }
                        ) { promocion ->
                            val producto = uiState.productos.find { it.id == promocion.productoId }
                            PromocionCard(
                                promocion = promocion,
                                producto = producto,
                                onCambiarEstado = { viewModel.cambiarEstadoPromocion(promocion.id, !promocion.activa) },
                                onEliminar = { promocionAEliminar = promocion }
                            )
                        }
                    }
                }
            }
        }
    }

    // Diálogo de Confirmación para Eliminar Promoción
    promocionAEliminar?.let { promocion ->
        val prodNombre = uiState.productos.find { it.id == promocion.productoId }?.nombre ?: "Producto"
        AlertDialog(
            onDismissRequest = { promocionAEliminar = null },
            icon = {
                Icon(
                    imageVector = Icons.Default.Warning,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.error,
                    modifier = Modifier.size(32.dp)
                )
            },
            title = {
                Text(text = "¿Eliminar promoción?", fontWeight = FontWeight.Bold, fontSize = 18.sp)
            },
            text = {
                Text(text = "¿Estás seguro de eliminar la promoción de ${promocion.descuentoPorcentaje}% para \"$prodNombre\"? Esta acción se registrará en la cola de sincronización.", fontSize = 14.sp)
            },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.eliminarPromocion(promocion)
                        promocionAEliminar = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
                ) {
                    Text("Eliminar")
                }
            },
            dismissButton = {
                OutlinedButton(onClick = { promocionAEliminar = null }) {
                    Text("Cancelar")
                }
            },
            shape = RoundedCornerShape(16.dp)
        )
    }
}

@Composable
fun PromocionCard(
    promocion: Promocion,
    producto: Producto?,
    onCambiarEstado: () -> Unit,
    onEliminar: () -> Unit
) {
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(3.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(producto?.imagenEmoji ?: "🏷️", fontSize = 32.sp)
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = producto?.nombre ?: "Producto no encontrado",
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp
                    )
                    Text(
                        text = "${"%.0f".format(promocion.descuentoPorcentaje)}% de descuento",
                        color = MaterialTheme.colorScheme.tertiary,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 14.sp
                    )
                }

                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = if (promocion.activa) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant
                ) {
                    Text(
                        text = if (promocion.activa) "Activa" else "Inactiva",
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (promocion.activa) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
            Spacer(modifier = Modifier.height(10.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedButton(
                    onClick = onCambiarEstado,
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text(if (promocion.activa) "Desactivar" else "Activar", fontSize = 12.sp)
                }

                Spacer(modifier = Modifier.width(8.dp))

                IconButton(
                    onClick = onEliminar,
                    modifier = Modifier.size(40.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Delete,
                        contentDescription = "Eliminar promoción",
                        tint = MaterialTheme.colorScheme.error
                    )
                }
            }
        }
    }
}
