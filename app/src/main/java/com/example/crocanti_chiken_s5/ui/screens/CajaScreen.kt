package com.example.crocanti_chiken_s5.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AccountBalance
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.PointOfSale
import androidx.compose.material.icons.filled.QrCode2
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.WarningAmber
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.crocanti_chiken_s5.data.remote.dto.AbonoSinPedidoDto
import com.example.crocanti_chiken_s5.data.remote.dto.CierreRegistroDto
import com.example.crocanti_chiken_s5.data.remote.dto.PedidoSinAbonoDto
import com.example.crocanti_chiken_s5.viewmodel.FinanzasViewModel
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

private fun fechaIso(diasAtras: Int = 0): String {
    val cal = Calendar.getInstance()
    cal.add(Calendar.DAY_OF_YEAR, -diasAtras)
    return SimpleDateFormat("yyyy-MM-dd", Locale.US).format(cal.time)
}

private fun etiquetaDia(iso: String): String {
    return try {
        val date = SimpleDateFormat("yyyy-MM-dd", Locale.US).parse(iso)
        SimpleDateFormat("dd/MM", Locale.getDefault()).format(date ?: Date())
    } catch (_: Exception) {
        iso.takeLast(5)
    }
}

private fun moneda(valor: Double): String =
    String.format(Locale.getDefault(), "S/ %.2f", valor)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CajaScreen(
    viewModel: FinanzasViewModel,
    onBackClick: () -> Unit
) {
    val uiState = viewModel.uiState
    val snackbarHostState = remember { SnackbarHostState() }
    var fecha by remember { mutableStateOf(fechaIso()) }
    var justificacion by remember { mutableStateOf("") }

    LaunchedEffect(fecha) {
        justificacion = ""
        viewModel.cargarCaja(fecha)
    }

    LaunchedEffect(uiState.cierre?.fecha, uiState.cierre?.cierre?.id) {
        val guardada = uiState.cierre?.cierre?.justificacion.orEmpty()
        if (guardada.isNotBlank() && justificacion.isBlank()) {
            justificacion = guardada
        }
    }

    LaunchedEffect(uiState.mensaje) {
        uiState.mensaje?.let {
            snackbarHostState.showSnackbar(it)
            viewModel.limpiarMensaje()
        }
    }

    val cierre = uiState.cierre
    val requiereJustificacion = cierre?.requiereJustificacion == true
    val diferencias = cierre?.cantidadDiferencias ?: 0

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        "Cierre de Caja",
                        color = MaterialTheme.colorScheme.onPrimary,
                        fontWeight = FontWeight.Bold
                    )
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primary
                ),
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(
                            Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Volver",
                            tint = MaterialTheme.colorScheme.onPrimary
                        )
                    }
                },
                actions = {
                    IconButton(onClick = { viewModel.cargarCaja(fecha) }) {
                        Icon(
                            Icons.Default.Refresh,
                            contentDescription = "Actualizar caja",
                            tint = MaterialTheme.colorScheme.onPrimary
                        )
                    }
                }
            )
        },
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(MaterialTheme.colorScheme.background),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                Text(
                    "Selecciona el día",
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp
                )
                Spacer(modifier = Modifier.height(8.dp))
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items((0..6).map { fechaIso(it) }) { dia ->
                        FilterChip(
                            selected = fecha == dia,
                            onClick = { fecha = dia },
                            label = {
                                Text(
                                    if (dia == fechaIso()) "Hoy ${etiquetaDia(dia)}"
                                    else etiquetaDia(dia)
                                )
                            }
                        )
                    }
                }
            }

            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                Icons.Default.PointOfSale,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                "Resumen del $fecha",
                                fontWeight = FontWeight.Bold,
                                fontSize = 16.sp
                            )
                        }
                        Spacer(modifier = Modifier.height(12.dp))

                        if (uiState.isLoadingCaja) {
                            LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
                        } else {
                            FilaDato("Pedidos del día", "${cierre?.pedidos ?: 0}")
                            FilaDato("Ventas totales", moneda(cierre?.totalVentas ?: 0.0))
                            FilaDato("Entregado", moneda(cierre?.totalEntregado ?: 0.0))

                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                "Ventas por medio de pago",
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp
                            )
                            FilaDato("QR (recojo)", moneda(cierre?.totalQrRecojo ?: 0.0))
                            FilaDato(
                                "Contraentrega con QR (delivery)",
                                moneda(cierre?.totalQrContraentrega ?: 0.0)
                            )
                            FilaDato("Efectivo", moneda(cierre?.totalEfectivo ?: 0.0))
                            FilaDato(
                                "Total cobrado por QR",
                                moneda(cierre?.totalQr ?: 0.0),
                                destacado = true
                            )

                            HorizontalDivider(
                                modifier = Modifier.padding(vertical = 8.dp),
                                color = MaterialTheme.colorScheme.outlineVariant
                            )
                            FilaDato(
                                "Abonos confirmados por Banco Andino",
                                moneda(cierre?.totalAbonos ?: 0.0)
                            )
                            FilaDato(
                                "Diferencia QR − abonos",
                                moneda(cierre?.diferencia ?: 0.0),
                                destacado = true,
                                color = if ((cierre?.diferencia ?: 0.0) != 0.0) {
                                    MaterialTheme.colorScheme.error
                                } else {
                                    MaterialTheme.colorScheme.primary
                                }
                            )
                        }
                    }
                }
            }

            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.AccountBalance,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                "Conciliación con el banco",
                                fontWeight = FontWeight.Bold,
                                fontSize = 16.sp
                            )
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Se comparan los pedidos QR entregados con los abonos " +
                                "confirmados por el núcleo del Banco Andino.",
                            fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )

                        Spacer(modifier = Modifier.height(12.dp))

                        if (requiereJustificacion) {
                            Surface(
                                color = MaterialTheme.colorScheme.errorContainer,
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier.padding(12.dp),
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
                                        text = "$diferencias diferencia(s) por revisar. " +
                                            "Debes justificarlas para confirmar el cierre.",
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onErrorContainer
                                    )
                                }
                            }

                            val pedidosSinAbono = cierre?.pedidosSinAbono.orEmpty()
                            if (pedidosSinAbono.isNotEmpty()) {
                                Spacer(modifier = Modifier.height(12.dp))
                                Text(
                                    text = "Pedidos pagados sin abono (${pedidosSinAbono.size})",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 13.sp,
                                    color = MaterialTheme.colorScheme.error
                                )
                                Text(
                                    text = "Total: ${moneda(cierre?.totalPedidosSinAbono ?: 0.0)}",
                                    fontSize = 12.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Spacer(modifier = Modifier.height(6.dp))
                                pedidosSinAbono.forEach { pedido ->
                                    DiferenciaPedidoItem(pedido)
                                }
                            }

                            val abonosSinPedido = cierre?.abonosSinPedido.orEmpty()
                            if (abonosSinPedido.isNotEmpty()) {
                                Spacer(modifier = Modifier.height(12.dp))
                                Text(
                                    text = "Abonos sin pedido (${abonosSinPedido.size})",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 13.sp,
                                    color = MaterialTheme.colorScheme.error
                                )
                                Text(
                                    text = "Total: ${moneda(cierre?.totalAbonosSinPedido ?: 0.0)}",
                                    fontSize = 12.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Spacer(modifier = Modifier.height(6.dp))
                                abonosSinPedido.forEach { abono ->
                                    DiferenciaAbonoItem(abono)
                                }
                            }

                            if (pedidosSinAbono.isEmpty() && abonosSinPedido.isEmpty()) {
                                Spacer(modifier = Modifier.height(8.dp))
                                Text(
                                    text = "La diferencia neta es de ${moneda(cierre?.diferencia ?: 0.0)}.",
                                    fontSize = 12.sp,
                                    color = MaterialTheme.colorScheme.error
                                )
                            }
                        } else {
                            Surface(
                                color = MaterialTheme.colorScheme.primaryContainer,
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier.padding(12.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.CheckCircle,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.onPrimaryContainer
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = "Sin diferencias: la caja está conciliada con el banco.",
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = MaterialTheme.colorScheme.onPrimaryContainer
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(14.dp))
                        OutlinedTextField(
                            value = justificacion,
                            onValueChange = { justificacion = it },
                            label = {
                                Text(
                                    if (requiereJustificacion) {
                                        "Justificación obligatoria de las diferencias"
                                    } else {
                                        "Observación del cierre (opcional)"
                                    }
                                )
                            },
                            minLines = 2,
                            modifier = Modifier.fillMaxWidth()
                        )
                        if (requiereJustificacion && justificacion.isBlank()) {
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "Escribe la justificación para habilitar el cierre.",
                                fontSize = 11.sp,
                                color = MaterialTheme.colorScheme.error
                            )
                        }

                        Spacer(modifier = Modifier.height(14.dp))
                        Button(
                            onClick = {
                                viewModel.cerrarCaja(
                                    fecha,
                                    cierre?.totalAbonos ?: 0.0,
                                    justificacion
                                )
                            },
                            enabled = !uiState.isSaving &&
                                !uiState.isLoadingCaja &&
                                cierre != null &&
                                (!requiereJustificacion || justificacion.isNotBlank()),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(50.dp),
                            shape = RoundedCornerShape(24.dp)
                        ) {
                            if (uiState.isSaving) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(20.dp),
                                    strokeWidth = 2.dp,
                                    color = MaterialTheme.colorScheme.onPrimary
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                            }
                            Text(
                                text = if (requiereJustificacion && justificacion.isNotBlank()) {
                                    "Cerrar caja con justificación"
                                } else {
                                    "Cerrar caja del día"
                                },
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }

            item {
                Text(
                    "Historial de cierres",
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp,
                    modifier = Modifier.padding(top = 4.dp)
                )
            }

            if (uiState.cierres.isEmpty()) {
                item {
                    Text(
                        "Aún no hay cierres registrados.",
                        fontSize = 13.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            } else {
                items(uiState.cierres, key = { it.id }) { cierre ->
                    CierreCard(cierre)
                }
            }
        }
    }
}

@Composable
private fun DiferenciaPedidoItem(pedido: PedidoSinAbonoDto) {
    Surface(
        color = MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.45f),
        shape = RoundedCornerShape(10.dp),
        modifier = Modifier.fillMaxWidth().padding(vertical = 3.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.Default.QrCode2,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.error,
                modifier = Modifier.size(18.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = pedido.numeroOrden.ifBlank { "Pedido #${pedido.pedidoId}" },
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 12.sp
                )
                Text(
                    text = pedido.motivo,
                    fontSize = 11.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                if (pedido.referencia != null) {
                    Text(
                        text = "Referencia: ${pedido.referencia}",
                        fontSize = 10.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            Text(
                text = moneda(pedido.total),
                fontWeight = FontWeight.Bold,
                fontSize = 12.sp,
                color = MaterialTheme.colorScheme.error
            )
        }
    }
}

@Composable
private fun DiferenciaAbonoItem(abono: AbonoSinPedidoDto) {
    Surface(
        color = MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.45f),
        shape = RoundedCornerShape(10.dp),
        modifier = Modifier.fillMaxWidth().padding(vertical = 3.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.Default.AccountBalance,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.error,
                modifier = Modifier.size(18.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = abono.numeroOrden ?: "Sin pedido asociado",
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 12.sp
                )
                Text(
                    text = abono.motivo,
                    fontSize = 11.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = "Referencia: ${abono.referencia}",
                    fontSize = 10.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Text(
                text = moneda(abono.monto),
                fontWeight = FontWeight.Bold,
                fontSize = 12.sp,
                color = MaterialTheme.colorScheme.error
            )
        }
    }
}

@Composable
private fun FilaDato(
    etiqueta: String,
    valor: String,
    destacado: Boolean = false,
    color: Color? = null
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 3.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(etiqueta, fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(
            valor,
            fontSize = if (destacado) 15.sp else 13.sp,
            fontWeight = if (destacado) FontWeight.ExtraBold else FontWeight.SemiBold,
            color = color ?: if (destacado) {
                MaterialTheme.colorScheme.primary
            } else {
                MaterialTheme.colorScheme.onSurface
            }
        )
    }
}

@Composable
private fun CierreCard(cierre: CierreRegistroDto) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        Icons.Default.CheckCircle,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(cierre.fecha, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                }
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = MaterialTheme.colorScheme.primaryContainer
                ) {
                    Text(
                        cierre.estado,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                    )
                }
            }
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                "QR ${moneda(cierre.totalQr)} · Efectivo ${moneda(cierre.totalEfectivo)} " +
                    "· Abonos ${moneda(cierre.totalAbonos)}",
                fontSize = 12.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                "Diferencia: ${moneda(cierre.diferencia)}",
                fontSize = 12.sp,
                fontWeight = FontWeight.SemiBold
            )
            if (!cierre.justificacion.isNullOrBlank()) {
                Text(
                    "Justificación: ${cierre.justificacion}",
                    fontSize = 11.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}
