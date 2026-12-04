package com.example.crocanti_chiken_s5.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ReceiptLong
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.DeliveryDining
import androidx.compose.material.icons.filled.Kitchen
import androidx.compose.material.icons.filled.LocalShipping
import androidx.compose.material.icons.filled.Payments
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Storefront
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material.icons.filled.WarningAmber
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.crocanti_chiken_s5.data.remote.dto.PedidoAdminDto
import com.example.crocanti_chiken_s5.data.remote.dto.RepartidorDto
import com.example.crocanti_chiken_s5.ui.components.ConnectivityBanner
import com.example.crocanti_chiken_s5.ui.components.SkeletonCard
import com.example.crocanti_chiken_s5.ui.components.SyncStatusIndicator
import com.example.crocanti_chiken_s5.util.AgrupacionSalidas
import com.example.crocanti_chiken_s5.util.EstadoPedido
import com.example.crocanti_chiken_s5.util.TiempoCocina
import com.example.crocanti_chiken_s5.viewmodel.PedidoViewModel
import com.example.crocanti_chiken_s5.viewmodel.SyncViewModel
import kotlinx.coroutines.delay
import java.util.Locale

private val FILTROS = listOf(
    "TODOS" to "Todos",
    "COCINA" to "Cocina",
    "DELIVERY" to "Delivery",
    "LISTOS" to "Listos"
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PedidosScreen(
    viewModel: PedidoViewModel,
    syncViewModel: SyncViewModel? = null,
    onBackClick: () -> Unit,
    onAbrirSync: () -> Unit = {},
    puedeCambiarEstado: Boolean = true,
    puedeAsignar: Boolean = true,
    puedeSincronizar: Boolean = true,
    modoCocina: Boolean = false
) {
    val uiState = viewModel.uiState
    val syncState = syncViewModel?.uiState
    val snackbarHostState = remember { SnackbarHostState() }
    var filtro by remember { mutableStateOf("TODOS") }
    var mostrarAsignacionGrupal by remember { mutableStateOf(false) }

    LaunchedEffect(uiState.mensaje) {
        uiState.mensaje?.let { mensaje ->
            snackbarHostState.showSnackbar(mensaje)
            viewModel.limpiarMensaje()
        }
    }

    val pedidosFiltrados = remember(uiState.pedidos, filtro) {
        uiState.pedidos.filter { pedido ->
            EstadoPedido.coincideFiltro(pedido.estado, pedido.tipoEntrega, filtro)
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = if (modoCocina) "Cocina · Comandas" else "Cocina y repartidores",
                        color = MaterialTheme.colorScheme.onPrimary,
                        fontWeight = FontWeight.Bold
                    )
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.primary),
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Volver",
                            tint = MaterialTheme.colorScheme.onPrimary
                        )
                    }
                },
                actions = {
                    if (puedeSincronizar) {
                        syncState?.let { state ->
                            SyncStatusIndicator(
                                pendientesCount = state.pendientesCount,
                                isSyncing = state.isSyncing,
                                onClick = onAbrirSync,
                                modifier = Modifier.padding(end = 4.dp)
                            )
                        }
                    }
                    IconButton(onClick = {
                        viewModel.cargarPedidos()
                        if (puedeAsignar) viewModel.cargarRepartidores()
                    }) {
                        Icon(
                            imageVector = Icons.Default.Refresh,
                            contentDescription = "Actualizar pedidos",
                            tint = MaterialTheme.colorScheme.onPrimary
                        )
                    }
                }
            )
        },
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(MaterialTheme.colorScheme.background)
        ) {
            syncState?.let { state ->
                ConnectivityBanner(isConnected = state.isConnected)
            }

            if (modoCocina) {
                TableroCocina(
                    pedidos = uiState.pedidos,
                    habilitado = !uiState.isAccionando,
                    onAvanzar = { pedido, estado ->
                        viewModel.cambiarEstado(
                            pedido.id,
                            estado,
                            nota = "Comanda actualizada desde Cocina"
                        )
                    }
                )
            } else {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FILTROS.forEach { (valor, etiqueta) ->
                    FilterChip(
                        selected = filtro == valor,
                        onClick = { filtro = valor },
                        label = { Text(etiqueta) }
                    )
                }
            }

            if (puedeAsignar) {
                val listosSinAsignar = uiState.pedidos.count { pedido ->
                    EstadoPedido.normalizar(pedido.estado) == "LISTO" &&
                        EstadoPedido.esDelivery(pedido.tipoEntrega) &&
                        pedido.repartidorId == null
                }
                val repartidoresDisponibles = uiState.repartidores.count {
                    it.turnoActivo && it.disponible
                }
                OutlinedButton(
                    onClick = { mostrarAsignacionGrupal = true },
                    enabled = listosSinAsignar > 0 &&
                        repartidoresDisponibles > 0 &&
                        !uiState.isAccionando,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.LocalShipping,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = if (listosSinAsignar > 0) {
                            "Agrupar salida · $listosSinAsignar pedido(s) listo(s)"
                        } else {
                            "Agrupar salida"
                        },
                        fontSize = 13.sp
                    )
                }
            }

            when {
                uiState.isLoading -> {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        repeat(4) { SkeletonCard() }
                    }
                }

                pedidosFiltrados.isEmpty() -> {
                    Box(
                        modifier = Modifier.fillMaxSize().padding(32.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ReceiptLong,
                                contentDescription = null,
                                modifier = Modifier.size(64.dp),
                                tint = MaterialTheme.colorScheme.outline
                            )
                            Spacer(modifier = Modifier.height(16.dp))
                            Text(
                                text = "No hay pedidos en este filtro",
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = "Cuando un cliente confirme un pedido aparecerá aquí. Pulsa actualizar para volver a consultar.",
                                textAlign = TextAlign.Center,
                                fontSize = 13.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }

                else -> {
                    LazyColumn(
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        items(items = pedidosFiltrados, key = { it.id }) { pedido ->
                            PedidoCard(
                                pedido = pedido,
                                repartidores = uiState.repartidores,
                                habilitado = !uiState.isAccionando,
                                puedeCambiarEstado = puedeCambiarEstado,
                                puedeAsignar = puedeAsignar,
                                onCambiarEstado = { estado ->
                                    viewModel.cambiarEstado(pedido.id, estado)
                                },
                                onAsignar = { correo ->
                                    viewModel.asignarRepartidor(pedido.id, correo)
                                }
                            )
                        }
                    }
                }
            }
            }
        }
    }

    if (mostrarAsignacionGrupal) {
        DialogoAsignacionGrupal(
            pedidos = uiState.pedidos,
            repartidores = uiState.repartidores,
            onAsignar = { ids, correo ->
                viewModel.asignarSalida(ids, correo)
                mostrarAsignacionGrupal = false
            },
            onCerrar = { mostrarAsignacionGrupal = false }
        )
    }
}

@Composable
private fun DialogoAsignacionGrupal(
    pedidos: List<PedidoAdminDto>,
    repartidores: List<RepartidorDto>,
    onAsignar: (List<Int>, String) -> Unit,
    onCerrar: () -> Unit
) {
    val candidatos = remember(pedidos) {
        pedidos.filter { pedido ->
            EstadoPedido.normalizar(pedido.estado) == "LISTO" &&
                EstadoPedido.esDelivery(pedido.tipoEntrega) &&
                pedido.repartidorId == null
        }
    }
    var seleccionados by remember { mutableStateOf<List<Int>>(emptyList()) }
    var correoRepartidor by remember { mutableStateOf<String?>(null) }

    val pedidosSeleccionados = candidatos.filter { it.id in seleccionados }
    val disponibles = repartidores.filter { it.turnoActivo && it.disponible }
    val repartidorElegido = disponibles.firstOrNull { it.correo == correoRepartidor }
    val puedeConfirmar = seleccionados.isNotEmpty() &&
        repartidorElegido != null &&
        AgrupacionSalidas.hayCapacidad(repartidorElegido.pedidosActivos, seleccionados.size)

    fun distanciaMaximaASeleccionados(pedido: PedidoAdminDto): Double? {
        if (pedidosSeleccionados.isEmpty()) return null
        val lat = pedido.latitudEntrega ?: return null
        val lng = pedido.longitudEntrega ?: return null
        var maxima = 0.0
        for (seleccionado in pedidosSeleccionados) {
            val latSeleccionada = seleccionado.latitudEntrega ?: return null
            val lngSeleccionada = seleccionado.longitudEntrega ?: return null
            val distancia = AgrupacionSalidas.distanciaKm(
                latSeleccionada,
                lngSeleccionada,
                lat,
                lng
            )
            if (distancia > maxima) maxima = distancia
        }
        return maxima
    }

    fun motivoNoSeleccion(pedido: PedidoAdminDto): String? {
        if (pedido.id in seleccionados) return null
        if (seleccionados.size >= AgrupacionSalidas.MAX_PEDIDOS) {
            return "Máximo 3 pedidos por salida"
        }
        if (pedidosSeleccionados.isEmpty()) return null

        val referencia = pedidosSeleccionados.first()
        if (referencia.tiendaId != null && pedido.tiendaId != null &&
            referencia.tiendaId != pedido.tiendaId
        ) {
            return "Es de otra tienda"
        }

        val distancia = distanciaMaximaASeleccionados(pedido)
            ?: return "Sin coordenadas para agrupar"
        if (distancia > AgrupacionSalidas.RADIO_KM) {
            return "A ${AgrupacionSalidas.textoDistancia(distancia)} de otra parada (máx. 2 km)"
        }
        return null
    }

    fun alternar(pedido: PedidoAdminDto) {
        val nuevos = if (pedido.id in seleccionados) {
            seleccionados - pedido.id
        } else {
            if (motivoNoSeleccion(pedido) != null) return
            (seleccionados + pedido.id).take(AgrupacionSalidas.MAX_PEDIDOS)
        }
        seleccionados = nuevos

        val repartidor = repartidorElegido ?: return
        if (!AgrupacionSalidas.hayCapacidad(repartidor.pedidosActivos, nuevos.size)) {
            correoRepartidor = null
        }
    }

    AlertDialog(
        onDismissRequest = onCerrar,
        title = {
            Column {
                Text("Agrupar salida", fontWeight = FontWeight.Bold)
                Text(
                    text = "${seleccionados.size}/${AgrupacionSalidas.MAX_PEDIDOS} pedidos seleccionados",
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        },
        text = {
            Column(
                modifier = Modifier
                    .heightIn(max = 460.dp)
                    .verticalScroll(rememberScrollState())
            ) {
                Text(
                    text = "Elige hasta 3 pedidos listos de la misma tienda que estén " +
                        "a 2 km o menos entre sí. Luego selecciona al repartidor.",
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(10.dp))

                Text(
                    text = "Pedidos listos sin asignar",
                    fontWeight = FontWeight.Bold,
                    fontSize = 13.sp
                )
                Spacer(modifier = Modifier.height(6.dp))

                if (candidatos.isEmpty()) {
                    Text(
                        text = "No hay pedidos listos de delivery pendientes de asignación.",
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                } else {
                    candidatos.forEach { pedido ->
                        val seleccionado = pedido.id in seleccionados
                        val motivo = motivoNoSeleccion(pedido)
                        val distancia = distanciaMaximaASeleccionados(pedido)
                        val habilitado = seleccionado || motivo == null

                        Card(
                            onClick = { if (habilitado) alternar(pedido) },
                            enabled = habilitado,
                            modifier = Modifier.fillMaxWidth().padding(vertical = 3.dp),
                            shape = RoundedCornerShape(10.dp),
                            colors = CardDefaults.cardColors(
                                containerColor = if (seleccionado) {
                                    MaterialTheme.colorScheme.primaryContainer
                                } else {
                                    MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f)
                                }
                            )
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Checkbox(
                                    checked = seleccionado,
                                    onCheckedChange = { if (habilitado) alternar(pedido) },
                                    enabled = habilitado
                                )
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = pedido.numeroOrden.ifBlank { "Pedido #${pedido.id}" },
                                        fontWeight = FontWeight.SemiBold,
                                        fontSize = 13.sp
                                    )
                                    Text(
                                        text = pedido.direccionEntrega.ifBlank {
                                            "Sin dirección registrada"
                                        },
                                        fontSize = 11.sp,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 2
                                    )
                                    val detalleDistancia = when {
                                        seleccionado && pedidosSeleccionados.size > 1 &&
                                            distancia != null ->
                                            "Seleccionado · máx. " +
                                                "${AgrupacionSalidas.textoDistancia(distancia)} entre paradas"
                                        seleccionado -> "Seleccionado"
                                        motivo != null -> motivo
                                        distancia != null ->
                                            "A ${AgrupacionSalidas.textoDistancia(distancia)} " +
                                                "de la parada más lejana"
                                        else -> "Disponible"
                                    }
                                    Text(
                                        text = detalleDistancia,
                                        fontSize = 11.sp,
                                        color = if (habilitado) {
                                            MaterialTheme.colorScheme.primary
                                        } else {
                                            MaterialTheme.colorScheme.error
                                        }
                                    )
                                }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))
                HorizontalDivider()
                Spacer(modifier = Modifier.height(10.dp))

                Text(
                    text = "Repartidores disponibles",
                    fontWeight = FontWeight.Bold,
                    fontSize = 13.sp
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "La cantidad indica los pedidos que ya lleva en este turno.",
                    fontSize = 11.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(6.dp))

                if (disponibles.isEmpty()) {
                    Text(
                        text = "No hay repartidores con turno activo y disponibles.",
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.error
                    )
                } else {
                    disponibles.forEach { repartidor ->
                        val pedidosNuevos = seleccionados.size.coerceAtLeast(1)
                        val tieneCapacidad = AgrupacionSalidas.hayCapacidad(
                            repartidor.pedidosActivos,
                            pedidosNuevos
                        )
                        val elegido = correoRepartidor == repartidor.correo

                        Card(
                            onClick = {
                                if (tieneCapacidad) correoRepartidor = repartidor.correo
                            },
                            enabled = tieneCapacidad,
                            modifier = Modifier.fillMaxWidth().padding(vertical = 3.dp),
                            shape = RoundedCornerShape(10.dp),
                            colors = CardDefaults.cardColors(
                                containerColor = if (elegido) {
                                    MaterialTheme.colorScheme.primaryContainer
                                } else {
                                    MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f)
                                }
                            )
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                RadioButton(
                                    selected = elegido,
                                    onClick = {
                                        if (tieneCapacidad) {
                                            correoRepartidor = repartidor.correo
                                        }
                                    },
                                    enabled = tieneCapacidad
                                )
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = repartidor.nombre.ifBlank { repartidor.correo },
                                        fontWeight = FontWeight.SemiBold,
                                        fontSize = 13.sp
                                    )
                                    Text(
                                        text = "${repartidor.pedidosActivos} pedido(s) " +
                                            "· capacidad libre: ${
                                                (AgrupacionSalidas.MAX_PEDIDOS -
                                                    repartidor.pedidosActivos).coerceAtLeast(0)
                                            }",
                                        fontSize = 11.sp,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    if (!tieneCapacidad) {
                                        Text(
                                            text = "Sin capacidad para esta salida",
                                            fontSize = 11.sp,
                                            color = MaterialTheme.colorScheme.error
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                if (seleccionados.isNotEmpty() && repartidorElegido == null) {
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "Selecciona un repartidor para confirmar.",
                        fontSize = 11.sp,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val correo = correoRepartidor
                    if (correo != null && seleccionados.isNotEmpty()) {
                        onAsignar(seleccionados, correo)
                    }
                },
                enabled = puedeConfirmar
            ) {
                Text(
                    if (seleccionados.size == 1) {
                        "Asignar 1 pedido"
                    } else {
                        "Asignar salida (${seleccionados.size})"
                    }
                )
            }
        },
        dismissButton = {
            TextButton(onClick = onCerrar) {
                Text("Cancelar")
            }
        }
    )
}

@Composable
private fun TableroCocina(
    pedidos: List<PedidoAdminDto>,
    habilitado: Boolean,
    onAvanzar: (PedidoAdminDto, String) -> Unit
) {
    var ahora by remember { mutableStateOf(System.currentTimeMillis()) }

    // El reloj local actualiza la alerta de 20 minutos sin depender de la red.
    LaunchedEffect(Unit) {
        while (true) {
            delay(15_000)
            ahora = System.currentTimeMillis()
        }
    }

    val agrupados = remember(pedidos, ahora) {
        pedidos
            .filter { EstadoPedido.columnaCocina(it.estado) != null }
            .sortedWith(
                compareBy {
                    TiempoCocina.parsearTimestamp(
                        it.enCocinaDesde ?: it.creadoEn ?: it.fecha
                    ) ?: Long.MAX_VALUE
                }
            )
            .groupBy { EstadoPedido.columnaCocina(it.estado).orEmpty() }
    }

    val enCocina = agrupados["EN_COCINA"].orEmpty()
    val demoradas = enCocina.count {
        TiempoCocina.estaDemorado(
            it.estado,
            it.enCocinaDesde ?: it.creadoEn ?: it.fecha,
            ahora
        )
    }

    Column(modifier = Modifier.fillMaxSize()) {
        if (demoradas > 0) {
            Surface(
                color = MaterialTheme.colorScheme.errorContainer,
                modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 8.dp),
                shape = RoundedCornerShape(12.dp)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.WarningAmber,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onErrorContainer,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = if (demoradas == 1) {
                            "1 comanda lleva más de 20 minutos en cocina"
                        } else {
                            "$demoradas comandas llevan más de 20 minutos en cocina"
                        },
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onErrorContainer
                    )
                }
            }
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .horizontalScroll(rememberScrollState())
                .padding(horizontal = 12.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            COLUMNAS_COCINA.forEach { columna ->
                ColumnaCocina(
                    columna = columna,
                    pedidos = agrupados[columna.clave].orEmpty(),
                    habilitado = habilitado,
                    ahora = ahora,
                    onAvanzar = onAvanzar,
                    modifier = Modifier
                        .width(300.dp)
                        .fillMaxHeight()
                )
            }
        }

        Text(
            text = "Toca una comanda para pasarla al siguiente estado.",
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 6.dp),
            fontSize = 11.sp,
            textAlign = TextAlign.Center,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

private data class ColumnaCocina(
    val clave: String,
    val titulo: String,
    val descripcion: String,
    val icono: ImageVector
)

private val COLUMNAS_COCINA = listOf(
    ColumnaCocina(
        clave = "RECIBIDO",
        titulo = "Recibido",
        descripcion = "Comandas nuevas",
        icono = Icons.AutoMirrored.Filled.ReceiptLong
    ),
    ColumnaCocina(
        clave = "EN_COCINA",
        titulo = "En cocina",
        descripcion = "En preparación",
        icono = Icons.Default.Kitchen
    ),
    ColumnaCocina(
        clave = "LISTO",
        titulo = "Listo",
        descripcion = "Para entregar",
        icono = Icons.Default.CheckCircle
    )
)

@Composable
private fun ColumnaCocina(
    columna: ColumnaCocina,
    pedidos: List<PedidoAdminDto>,
    habilitado: Boolean,
    ahora: Long,
    onAvanzar: (PedidoAdminDto, String) -> Unit,
    modifier: Modifier = Modifier
) {
    val colorCabecera = when (columna.clave) {
        "RECIBIDO" -> MaterialTheme.colorScheme.secondaryContainer
        "EN_COCINA" -> MaterialTheme.colorScheme.tertiaryContainer
        else -> MaterialTheme.colorScheme.primaryContainer
    }
    val colorIcono = when (columna.clave) {
        "RECIBIDO" -> MaterialTheme.colorScheme.onSecondaryContainer
        "EN_COCINA" -> MaterialTheme.colorScheme.onTertiaryContainer
        else -> MaterialTheme.colorScheme.onPrimaryContainer
    }

    Column(modifier = modifier) {
        Surface(
            shape = RoundedCornerShape(14.dp),
            color = colorCabecera,
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = columna.icono,
                    contentDescription = null,
                    tint = colorIcono,
                    modifier = Modifier.size(22.dp)
                )
                Spacer(modifier = Modifier.width(10.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = columna.titulo,
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp,
                        color = colorIcono
                    )
                    Text(
                        text = columna.descripcion,
                        fontSize = 11.sp,
                        color = colorIcono.copy(alpha = 0.8f)
                    )
                }
                Surface(
                    shape = RoundedCornerShape(50),
                    color = colorIcono.copy(alpha = 0.15f)
                ) {
                    Text(
                        text = pedidos.size.toString(),
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.sp,
                        color = colorIcono
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        if (pedidos.isEmpty()) {
            Box(
                modifier = Modifier.fillMaxWidth().weight(1f),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "Sin comandas",
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        } else {
            LazyColumn(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(10.dp),
                contentPadding = PaddingValues(bottom = 8.dp)
            ) {
                items(items = pedidos, key = { it.id }) { pedido ->
                    ComandaCocinaCard(
                        pedido = pedido,
                        habilitado = habilitado,
                        ahora = ahora,
                        onAvanzar = onAvanzar
                    )
                }
            }
        }
    }
}

@Composable
private fun ComandaCocinaCard(
    pedido: PedidoAdminDto,
    habilitado: Boolean,
    ahora: Long,
    onAvanzar: (PedidoAdminDto, String) -> Unit
) {
    val columna = EstadoPedido.columnaCocina(pedido.estado)
    val siguiente = EstadoPedido.siguienteEstadoCocina(pedido.estado)
    val demorado = TiempoCocina.estaDemorado(
        pedido.estado,
        pedido.enCocinaDesde ?: pedido.creadoEn ?: pedido.fecha,
        ahora
    )
    val minutos = TiempoCocina.minutosEnCocina(
        pedido.enCocinaDesde,
        pedido.creadoEn,
        pedido.fecha,
        ahora
    )
    val esDelivery = EstadoPedido.esDelivery(pedido.tipoEntrega)
    val instruccion = when (siguiente) {
        "EN_COCINA" -> "Toca para enviar a cocina"
        "LISTO" -> "Toca para marcar Listo"
        else -> "Listo para entregar"
    }
    val etiquetaTiempo = when (columna) {
        "RECIBIDO" -> "Esperando: ${TiempoCocina.textoEspera(minutos)}"
        "EN_COCINA" -> "En cocina: ${TiempoCocina.textoEspera(minutos)}"
        else -> "Listo"
    }

    Card(
        onClick = { siguiente?.let { onAvanzar(pedido, it) } },
        enabled = habilitado && siguiente != null,
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (demorado) {
                MaterialTheme.colorScheme.errorContainer
            } else {
                MaterialTheme.colorScheme.surface
            }
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        border = if (demorado) {
            BorderStroke(2.dp, MaterialTheme.colorScheme.error)
        } else {
            null
        }
    ) {
        Column(modifier = Modifier.fillMaxWidth().padding(12.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = pedido.numeroOrden.ifBlank { "Pedido #${pedido.id}" },
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp,
                    modifier = Modifier.weight(1f)
                )
                if (demorado) {
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = MaterialTheme.colorScheme.error
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Default.WarningAmber,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onError,
                                modifier = Modifier.size(12.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "+20 min",
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onError
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(3.dp))

            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = if (esDelivery) {
                        Icons.Default.DeliveryDining
                    } else {
                        Icons.Default.Storefront
                    },
                    contentDescription = null,
                    modifier = Modifier.size(14.dp),
                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = if (esDelivery) "Delivery" else "Recojo",
                    fontSize = 11.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Hora: ${horaComanda(pedido)}",
                    fontSize = 11.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = etiquetaTiempo,
                    fontSize = 11.sp,
                    color = if (demorado) {
                        MaterialTheme.colorScheme.error
                    } else {
                        MaterialTheme.colorScheme.onSurfaceVariant
                    },
                    fontWeight = if (demorado) FontWeight.Bold else FontWeight.Normal
                )
            }

            if (pedido.detalles.isNotEmpty()) {
                Spacer(modifier = Modifier.height(8.dp))
                pedido.detalles.forEach { detalle ->
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(vertical = 1.dp),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "${detalle.cantidad} x ${detalle.nombreProducto.ifBlank {
                                "Producto ${detalle.productoId}"
                            }}",
                            fontSize = 12.sp,
                            modifier = Modifier.weight(1f)
                        )
                        Text(
                            text = formatearMoneda(detalle.subtotal),
                            fontSize = 11.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = if (demorado) {
                        Icons.Default.Timer
                    } else {
                        Icons.Default.CheckCircle
                    },
                    contentDescription = null,
                    modifier = Modifier.size(14.dp),
                    tint = if (demorado) {
                        MaterialTheme.colorScheme.error
                    } else {
                        MaterialTheme.colorScheme.primary
                    }
                )
                Spacer(modifier = Modifier.width(5.dp))
                Text(
                    text = if (demorado) {
                        "Demorado: ${TiempoCocina.textoEspera(minutos)} en cocina"
                    } else {
                        instruccion
                    },
                    fontSize = 11.sp,
                    fontWeight = if (demorado) FontWeight.Bold else FontWeight.Medium,
                    color = if (demorado) {
                        MaterialTheme.colorScheme.error
                    } else {
                        MaterialTheme.colorScheme.primary
                    }
                )
            }
        }
    }
}

@Composable
private fun PedidoCard(
    pedido: PedidoAdminDto,
    repartidores: List<RepartidorDto>,
    habilitado: Boolean,
    puedeCambiarEstado: Boolean,
    puedeAsignar: Boolean,
    onCambiarEstado: (String) -> Unit,
    onAsignar: (String) -> Unit
) {
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(3.dp)
    ) {
        Column(modifier = Modifier.fillMaxWidth().padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ReceiptLong,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(28.dp)
                )
                Spacer(modifier = Modifier.width(10.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = pedido.numeroOrden.ifBlank { "Pedido #${pedido.id}" },
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp
                    )
                    Text(
                        text = pedido.fecha.ifBlank { "Fecha no registrada" },
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                EstadoChip(estado = pedido.estado)
            }

            Spacer(modifier = Modifier.height(12.dp))
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
            Spacer(modifier = Modifier.height(12.dp))

            DatoPedido(
                icon = Icons.Default.Person,
                texto = pedido.clienteNombre
                    ?: pedido.clienteCorreo
                    ?: "Cliente no identificado"
            )
            DatoPedido(
                icon = Icons.Default.Storefront,
                texto = pedido.tiendaNombre ?: pedido.tienda.ifBlank { "Tienda no registrada" }
            )
            DatoPedido(
                icon = Icons.Default.Payments,
                texto = "${pedido.tipoPago.ifBlank { "Efectivo" }} · Total: ${formatearMoneda(pedido.total)}"
            )
            if (pedido.tipoEntrega.equals("DELIVERY", ignoreCase = true)) {
                DatoPedido(
                    icon = Icons.Default.DeliveryDining,
                    texto = "Delivery: ${pedido.direccionEntrega.ifBlank { "Sin dirección" }}"
                )
                if (pedido.telefonoEntrega.isNotBlank()) {
                    DatoPedido(
                        icon = Icons.Default.CalendarMonth,
                        texto = "Teléfono: ${pedido.telefonoEntrega}"
                    )
                }
            } else {
                DatoPedido(
                    icon = Icons.Default.Storefront,
                    texto = "Recojo en tienda"
                )
            }
            if (!pedido.repartidorNombre.isNullOrBlank()) {
                DatoPedido(
                    icon = Icons.Default.DeliveryDining,
                    texto = "Repartidor: ${pedido.repartidorNombre}"
                )
            }
            if (!pedido.pagoEstado.isNullOrBlank()) {
                DatoPedido(
                    icon = Icons.Default.Payments,
                    texto = "Pago: ${pedido.pagoEstado}"
                )
            }

            if (pedido.detalles.isNotEmpty()) {
                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text = "Detalle del pedido",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
                Spacer(modifier = Modifier.height(4.dp))
                pedido.detalles.forEach { detalle ->
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(vertical = 2.dp),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "${detalle.cantidad} x ${detalle.nombreProducto.ifBlank { "Producto ${detalle.productoId}" }}",
                            fontSize = 12.sp,
                            modifier = Modifier.weight(1f)
                        )
                        Text(
                            text = formatearMoneda(detalle.subtotal),
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                val esDelivery = EstadoPedido.esDelivery(pedido.tipoEntrega)
                val accion = EstadoPedido.etiquetaAccion(pedido.estado, esDelivery)
                if (puedeCambiarEstado && accion != null) {
                    AccionPedido(
                        texto = accion,
                        habilitado = habilitado,
                        onClick = {
                            EstadoPedido.siguienteEstado(pedido.estado)?.let(onCambiarEstado)
                        }
                    )
                } else if (puedeAsignar && EstadoPedido.estaListo(pedido.estado) && esDelivery) {
                    Text(
                        text = "Asignar repartidor:",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.align(Alignment.CenterVertically)
                    )
                }
            }

            if (puedeAsignar && EstadoPedido.estaListo(pedido.estado) && EstadoPedido.esDelivery(pedido.tipoEntrega)) {
                Spacer(modifier = Modifier.height(8.dp))
                val repartidoresDisponibles = repartidores.filter {
                    it.turnoActivo && it.disponible &&
                        AgrupacionSalidas.hayCapacidad(it.pedidosActivos, 1)
                }
                if (repartidoresDisponibles.isEmpty()) {
                    Text(
                        text = "No hay repartidores disponibles con capacidad. Activa un turno " +
                            "o espera a que liberen una salida.",
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.error
                    )
                } else {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        repartidoresDisponibles.forEach { repartidor ->
                            AssistChip(
                                onClick = { onAsignar(repartidor.correo) },
                                enabled = habilitado,
                                label = {
                                    Text(
                                        "${repartidor.nombre} · ${repartidor.pedidosActivos} pedido(s)"
                                    )
                                },
                                leadingIcon = {
                                    Icon(
                                        Icons.Default.DeliveryDining,
                                        contentDescription = null,
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun AccionPedido(
    texto: String,
    habilitado: Boolean,
    onClick: () -> Unit
) {
    Button(
        onClick = onClick,
        enabled = habilitado,
        shape = RoundedCornerShape(12.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Text(texto, fontSize = 13.sp)
    }
}

@Composable
private fun DatoPedido(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    texto: String
) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 3.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            modifier = Modifier.size(16.dp),
            tint = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(modifier = Modifier.width(8.dp))
        Text(
            text = texto,
            fontSize = 13.sp,
            color = MaterialTheme.colorScheme.onSurface
        )
    }
}

@Composable
private fun EstadoChip(estado: String) {
    val normalizado = estado.uppercase(Locale.getDefault())
    val colorFondo = when (normalizado) {
        "ENTREGADO", "ENTREGADO_PAGADO", "COMPLETADO" -> MaterialTheme.colorScheme.primaryContainer
        "CANCELADO", "ANULADO", "NO_ENTREGADO" -> MaterialTheme.colorScheme.errorContainer
        "EN_COCINA", "LISTO" -> MaterialTheme.colorScheme.tertiaryContainer
        else -> MaterialTheme.colorScheme.secondaryContainer
    }
    val colorTexto = when (normalizado) {
        "ENTREGADO", "ENTREGADO_PAGADO", "COMPLETADO" -> MaterialTheme.colorScheme.onPrimaryContainer
        "CANCELADO", "ANULADO", "NO_ENTREGADO" -> MaterialTheme.colorScheme.onErrorContainer
        "EN_COCINA", "LISTO" -> MaterialTheme.colorScheme.onTertiaryContainer
        else -> MaterialTheme.colorScheme.onSecondaryContainer
    }

    Surface(shape = RoundedCornerShape(8.dp), color = colorFondo) {
        Text(
            text = estado.ifBlank { "PENDIENTE" },
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            color = colorTexto
        )
    }
}

private fun formatearMoneda(valor: Double): String =
    String.format(Locale.getDefault(), "S/ %.2f", valor)

private fun horaComanda(pedido: PedidoAdminDto): String {
    val fecha = pedido.fecha.trim()
    if (fecha.length >= 16 && fecha.contains(" ")) {
        return fecha.substringAfter(" ").take(5)
    }
    val iso = pedido.creadoEn.orEmpty()
    if (iso.length >= 16 && iso.contains("T")) {
        return iso.substringAfter("T").take(5)
    }
    return "--:--"
}
