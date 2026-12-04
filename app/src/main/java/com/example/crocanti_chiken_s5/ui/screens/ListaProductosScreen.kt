package com.example.crocanti_chiken_s5.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Fastfood
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.crocanti_chiken_s5.data.local.entities.Producto
import com.example.crocanti_chiken_s5.ui.components.ConnectivityBanner
import com.example.crocanti_chiken_s5.ui.components.ItemCard
import com.example.crocanti_chiken_s5.ui.components.SkeletonCard
import com.example.crocanti_chiken_s5.ui.components.SyncStatusIndicator
import com.example.crocanti_chiken_s5.viewmodel.ProductoViewModel
import com.example.crocanti_chiken_s5.viewmodel.SyncViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ListaProductosScreen(
    viewModel: ProductoViewModel,
    syncViewModel: SyncViewModel? = null,
    onBackClick: () -> Unit,
    onCrearProducto: () -> Unit,
    onEditarProducto: (Producto) -> Unit,
    onAbrirSync: () -> Unit = {}
) {
    val uiState = viewModel.uiState
    val syncState = syncViewModel?.uiState
    val categorias = listOf("Todos", "Pollo", "Combos", "Bebidas", "Postres", "Adicionales")

    var categoriaSeleccionada by rememberSaveable { mutableStateOf("Todos") }
    var searchQuery by rememberSaveable { mutableStateOf("") }
    var filtroVisibilidad by rememberSaveable { mutableStateOf("Todos") }
    var productoAEliminar by remember { mutableStateOf<Producto?>(null) }

    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(uiState.mensaje) {
        uiState.mensaje?.let { mensaje ->
            snackbarHostState.showSnackbar(
                message = mensaje,
                duration = SnackbarDuration.Short
            )
            viewModel.limpiarMensaje()
        }
    }

    val productosFiltrados = remember(uiState.productos, searchQuery, filtroVisibilidad) {
        val porVisibilidad = when (filtroVisibilidad) {
            "Disponibles" -> uiState.productos.filter { it.disponible }
            "Ocultos" -> uiState.productos.filter { !it.disponible }
            else -> uiState.productos
        }
        if (searchQuery.isBlank()) {
            porVisibilidad
        } else {
            porVisibilidad.filter { producto ->
                producto.nombre.contains(searchQuery, ignoreCase = true) ||
                        producto.descripcion.contains(searchQuery, ignoreCase = true) ||
                        producto.categoria.contains(searchQuery, ignoreCase = true)
            }
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Gestión de Productos", color = MaterialTheme.colorScheme.onPrimary, fontWeight = FontWeight.Bold) },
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
                    IconButton(onClick = onCrearProducto) {
                        Icon(Icons.Default.Add, contentDescription = "Crear producto", tint = MaterialTheme.colorScheme.onPrimary)
                    }
                }
            )
        },
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = onCrearProducto,
                icon = { Icon(Icons.Default.Add, contentDescription = null) },
                text = { Text("Nuevo Producto") },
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
            val minCellSize = if (isExpanded) 220.dp else 160.dp

            Column(modifier = Modifier.fillMaxSize()) {
                syncState?.let { state ->
                    ConnectivityBanner(isConnected = state.isConnected)
                }

                // Campo de Búsqueda
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 8.dp),
                    placeholder = { Text("Buscar producto por nombre o categoría...") },
                    leadingIcon = { Icon(Icons.Default.Search, contentDescription = "Buscar") },
                    trailingIcon = {
                        if (searchQuery.isNotEmpty()) {
                            IconButton(onClick = { searchQuery = "" }) {
                                Icon(Icons.Default.Clear, contentDescription = "Limpiar búsqueda")
                            }
                        }
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = MaterialTheme.colorScheme.surface,
                        unfocusedContainerColor = MaterialTheme.colorScheme.surface
                    )
                )

                // Filtros de categoría por chips
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 4.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(
                        items = categorias,
                        key = { it }
                    ) { cat ->
                        val isSelected = cat == categoriaSeleccionada
                        FilterChip(
                            selected = isSelected,
                            onClick = {
                                categoriaSeleccionada = cat
                                viewModel.filtrarPorCategoria(cat)
                            },
                            label = { Text(cat) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = MaterialTheme.colorScheme.primary,
                                selectedLabelColor = MaterialTheme.colorScheme.onPrimary
                            )
                        )
                    }
                }

                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 2.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    val filtrosVisibilidad = listOf("Todos", "Disponibles", "Ocultos")
                    items(items = filtrosVisibilidad, key = { "vis-$it" }) { filtro ->
                        val cantidad = when (filtro) {
                            "Disponibles" -> uiState.productos.count { it.disponible }
                            "Ocultos" -> uiState.productos.count { !it.disponible }
                            else -> uiState.productos.size
                        }
                        FilterChip(
                            selected = filtroVisibilidad == filtro,
                            onClick = { filtroVisibilidad = filtro },
                            label = { Text("$filtro ($cantidad)", fontSize = 12.sp) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = MaterialTheme.colorScheme.secondary,
                                selectedLabelColor = MaterialTheme.colorScheme.onSecondary
                            )
                        )
                    }
                }

                // Contador de productos
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 4.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "${productosFiltrados.size} de ${uiState.productos.size} producto(s) en Room",
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        fontWeight = FontWeight.Medium
                    )
                }

                // Skeletons de Carga o Lista de Productos
                if (uiState.isLoading) {
                    LazyVerticalGrid(
                        columns = GridCells.Adaptive(minSize = minCellSize),
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp),
                        horizontalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        items(6) {
                            SkeletonCard()
                        }
                    }
                } else if (productosFiltrados.isEmpty()) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(32.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Fastfood,
                                contentDescription = null,
                                modifier = Modifier.size(64.dp),
                                tint = MaterialTheme.colorScheme.outline
                            )
                            Spacer(modifier = Modifier.height(16.dp))
                            Text(
                                text = when {
                                    searchQuery.isNotBlank() -> "No se encontraron productos"
                                    filtroVisibilidad == "Ocultos" -> "No hay productos ocultos"
                                    filtroVisibilidad == "Disponibles" -> "No hay productos disponibles"
                                    else -> "No hay productos descargados"
                                },
                                fontWeight = FontWeight.Bold,
                                fontSize = 18.sp,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = when {
                                    searchQuery.isNotBlank() ->
                                        "Prueba con otro nombre, categoría o cambia el filtro de visibilidad."
                                    filtroVisibilidad == "Ocultos" ->
                                        "Todos los productos del catálogo están visibles para los clientes."
                                    else ->
                                        "Conéctate a internet para sincronizar con el servidor o crea un producto nuevo."
                                },
                                textAlign = TextAlign.Center,
                                fontSize = 13.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                } else {
                    LazyVerticalGrid(
                        columns = GridCells.Adaptive(minSize = minCellSize),
                        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 80.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp),
                        horizontalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        items(
                            items = productosFiltrados,
                            key = { it.id }
                        ) { producto ->
                            ItemCard(
                                producto = producto,
                                onEditar = { onEditarProducto(producto) },
                                onEliminar = { productoAEliminar = producto },
                                onCambiarDisponibilidad = {
                                    viewModel.cambiarDisponibilidad(producto.id, !producto.disponible)
                                }
                            )
                        }
                    }
                }
            }
        }
    }

    // Diálogo de Confirmación para Eliminar
    productoAEliminar?.let { producto ->
        AlertDialog(
            onDismissRequest = { productoAEliminar = null },
            icon = {
                Icon(
                    imageVector = Icons.Default.Warning,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.error,
                    modifier = Modifier.size(32.dp)
                )
            },
            title = {
                Text(
                    text = "¿Eliminar producto?",
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp
                )
            },
            text = {
                Text(
                    text = "¿Estás seguro de que deseas eliminar el producto \"${producto.nombre}\"? Esta acción creará una orden de eliminación en la cola de sincronización.",
                    fontSize = 14.sp
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.eliminarProducto(producto)
                        productoAEliminar = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
                ) {
                    Text("Eliminar")
                }
            },
            dismissButton = {
                OutlinedButton(onClick = { productoAEliminar = null }) {
                    Text("Cancelar")
                }
            },
            shape = RoundedCornerShape(16.dp)
        )
    }
}
