package com.example.crocanti_chiken_s5.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Storefront
import androidx.compose.material.icons.filled.WarningAmber
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.crocanti_chiken_s5.data.remote.dto.ComparacionDiaDto
import com.example.crocanti_chiken_s5.data.remote.dto.ResumenDiaDto
import com.example.crocanti_chiken_s5.data.remote.dto.TableroDto
import com.example.crocanti_chiken_s5.data.remote.dto.VentaFranjaDto
import com.example.crocanti_chiken_s5.viewmodel.FinanzasViewModel
import java.text.SimpleDateFormat
import java.util.Locale

private fun monedaTablero(valor: Double): String =
    String.format(Locale.getDefault(), "S/ %.2f", valor)

private fun etiquetaDiaTablero(iso: String): String {
    if (iso.isBlank()) return ""
    return try {
        val date = SimpleDateFormat("yyyy-MM-dd", Locale.US).parse(iso)
        SimpleDateFormat("EEE dd/MM", Locale.getDefault()).format(date ?: java.util.Date())
    } catch (_: Exception) {
        iso.takeLast(5)
    }
}

private fun tiempoMedioTexto(minutos: Double): String {
    if (minutos <= 0.0) return "Sin datos"
    return String.format(Locale.getDefault(), "%.1f min", minutos)
}

private fun variacionTexto(pct: Double): String {
    val signo = if (pct >= 0) "+" else ""
    return String.format(Locale.getDefault(), "%s%.1f %%", signo, pct)
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AnaliticaScreen(
    viewModel: FinanzasViewModel,
    onBackClick: () -> Unit
) {
    val uiState = viewModel.uiState

    LaunchedEffect(Unit) {
        viewModel.cargarTablero()
        viewModel.cargarModeloEta()
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        "Tablero del negocio",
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
                    IconButton(onClick = {
                        viewModel.cargarTablero()
                        viewModel.cargarModeloEta()
                    }) {
                        Icon(
                            Icons.Default.Refresh,
                            contentDescription = "Actualizar tablero",
                            tint = MaterialTheme.colorScheme.onPrimary
                        )
                    }
                }
            )
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(MaterialTheme.colorScheme.background),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            if (uiState.isLoadingTablero) {
                item {
                    LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
                }
            }

            val tablero = uiState.tablero
            val hoy = tablero?.hoy ?: ResumenDiaDto()
            val comparacion = tablero?.comparacion ?: ComparacionDiaDto()
            val pronostico = tablero?.pronostico

            item {
                Column {
                    Text(
                        "Hoy · ${etiquetaDiaTablero(tablero?.fecha.orEmpty())}",
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp
                    )
                    Text(
                        "Comparado con ${etiquetaDiaTablero(comparacion.fecha)}",
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    MetricaCard(
                        titulo = "Ventas de hoy",
                        valor = monedaTablero(hoy.ventas),
                        modifier = Modifier.weight(1f)
                    )
                    MetricaCard(
                        titulo = "Pedidos de hoy",
                        valor = "${hoy.pedidos}",
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    MetricaCard(
                        titulo = "Ticket promedio",
                        valor = monedaTablero(hoy.ticketPromedio),
                        modifier = Modifier.weight(1f)
                    )
                    MetricaCard(
                        titulo = "Tiempo medio entrega",
                        valor = tiempoMedioTexto(hoy.tiempoMedioEntregaMin),
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    MetricaCard(
                        titulo = "Merma registrada",
                        valor = "${hoy.mermaUnidades} u.",
                        modifier = Modifier.weight(1f)
                    )
                    MetricaCard(
                        titulo = "Pagos digitales",
                        valor = "${"%.1f".format(hoy.pagosDigitalesPct)} %",
                        modifier = Modifier.weight(1f)
                    )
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
                                Icons.Default.Storefront,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Column {
                                Text(
                                    "Mismo día de la semana anterior",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 16.sp
                                )
                                Text(
                                    etiquetaDiaTablero(comparacion.fecha),
                                    fontSize = 11.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(10.dp))
                        FilaComparacion(
                            etiqueta = "Ventas",
                            actual = monedaTablero(hoy.ventas),
                            anterior = monedaTablero(comparacion.ventas),
                            variacion = if (comparacion.ventas > 0) {
                                comparacion.variacionVentasPct
                            } else {
                                null
                            }
                        )
                        FilaComparacion(
                            etiqueta = "Pedidos",
                            actual = "${hoy.pedidos}",
                            anterior = "${comparacion.pedidos}",
                            variacion = if (comparacion.pedidos > 0) {
                                comparacion.variacionPedidosPct
                            } else {
                                null
                            }
                        )
                        FilaComparacion(
                            etiqueta = "Ticket promedio",
                            actual = monedaTablero(hoy.ticketPromedio),
                            anterior = monedaTablero(comparacion.ticketPromedio),
                            variacion = if (comparacion.ticketPromedio > 0) {
                                comparacion.variacionTicketPct
                            } else {
                                null
                            }
                        )
                        FilaComparacion(
                            etiqueta = "Tiempo medio",
                            actual = tiempoMedioTexto(hoy.tiempoMedioEntregaMin),
                            anterior = tiempoMedioTexto(comparacion.tiempoMedioEntregaMin)
                        )
                        FilaComparacion(
                            etiqueta = "Merma",
                            actual = "${hoy.mermaUnidades} u.",
                            anterior = "${comparacion.mermaUnidades} u."
                        )
                        if (pronostico != null) {
                            Spacer(modifier = Modifier.height(6.dp))
                            HorizontalDivider()
                            Spacer(modifier = Modifier.height(6.dp))
                            FilaComparacion(
                                etiqueta = "Ventas vs pronóstico",
                                actual = monedaTablero(hoy.ventas),
                                anterior = monedaTablero(pronostico.ventas),
                                variacion = if (pronostico.ventas > 0) {
                                    pronostico.variacionVentasPct
                                } else {
                                    null
                                },
                                etiquetaAnterior = "Pronóstico"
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
                                Icons.Default.BarChart,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                "Ventas por franja horaria",
                                fontWeight = FontWeight.Bold,
                                fontSize = 16.sp
                            )
                        }
                        Spacer(modifier = Modifier.height(14.dp))
                        GraficoFranjas(tablero?.ventasPorFranja.orEmpty())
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
                        Text(
                            "Productos más vendidos hoy",
                            fontWeight = FontWeight.Bold,
                            fontSize = 16.sp
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        val top = tablero?.topProductos.orEmpty()
                        if (top.isEmpty()) {
                            Text(
                                "Aún no hay ventas entregadas hoy.",
                                fontSize = 13.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        } else {
                            top.forEachIndexed { index, producto ->
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 5.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Surface(
                                        shape = RoundedCornerShape(6.dp),
                                        color = MaterialTheme.colorScheme.primaryContainer
                                    ) {
                                        Text(
                                            "${index + 1}",
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(producto.nombre, fontSize = 13.sp)
                                        Text(
                                            monedaTablero(producto.ventas),
                                            fontSize = 10.sp,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                    Text(
                                        "${producto.unidades} u.",
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                }
                            }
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
                                Icons.Default.BarChart,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                "Ventas de los últimos 7 días",
                                fontWeight = FontWeight.Bold,
                                fontSize = 16.sp
                            )
                        }
                        Spacer(modifier = Modifier.height(16.dp))
                        GraficoSemana(tablero)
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
                        Text(
                            "Pedidos por estado",
                            fontWeight = FontWeight.Bold,
                            fontSize = 16.sp
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        val estados = tablero?.pedidosPorEstado.orEmpty()
                        if (estados.isEmpty()) {
                            Text(
                                "Sin pedidos registrados.",
                                fontSize = 13.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        } else {
                            estados.forEach { estado ->
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 4.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(estado.estado, fontSize = 13.sp)
                                    Text(
                                        "${estado.cantidad}",
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }
                    }
                }
            }

            item {
                MetricaEtaCard(
                    metricas = uiState.metricasEta,
                    cargando = uiState.isLoadingEta
                )
            }

            item {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        Icons.Default.WarningAmber,
                        contentDescription = null,
                        modifier = Modifier.size(14.dp),
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        "Datos calculados con pedidos entregados. La merma proviene del registro de producción.",
                        fontSize = 11.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}

@Composable
private fun FilaComparacion(
    etiqueta: String,
    actual: String,
    anterior: String,
    variacion: Double? = null,
    etiquetaAnterior: String = "Antes"
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(etiqueta, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
            Text(
                "$etiquetaAnterior: $anterior",
                fontSize = 10.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        Column(horizontalAlignment = Alignment.End) {
            Text(
                actual,
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold
            )
            if (variacion != null) {
                Text(
                    variacionTexto(variacion),
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    color = if (variacion >= 0) {
                        MaterialTheme.colorScheme.primary
                    } else {
                        MaterialTheme.colorScheme.error
                    }
                )
            }
        }
    }
}

@Composable
private fun GraficoFranjas(franjas: List<VentaFranjaDto>) {
    if (franjas.isEmpty()) {
        Text(
            "Sin ventas para graficar.",
            fontSize = 13.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        return
    }

    val maximo = maxOf(1.0, franjas.maxOfOrNull { it.ventas } ?: 0.0)
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.Bottom
    ) {
        franjas.forEach { franja ->
            Column(
                modifier = Modifier.width(58.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Bottom
            ) {
                Text(
                    "%.0f".format(franja.ventas),
                    fontSize = 9.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(3.dp))
                val altura = (100f * (franja.ventas / maximo)).dp
                Box(
                    modifier = Modifier
                        .width(26.dp)
                        .height(if (altura.value < 4f) 4.dp else altura)
                        .background(
                            color = if (franja.ventas > 0) {
                                MaterialTheme.colorScheme.primary
                            } else {
                                MaterialTheme.colorScheme.outlineVariant
                            },
                            shape = RoundedCornerShape(topStart = 6.dp, topEnd = 6.dp)
                        )
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    franja.label.substringBefore(" - "),
                    fontSize = 9.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    "${franja.pedidos} ped.",
                    fontSize = 8.sp,
                    color = MaterialTheme.colorScheme.outline
                )
            }
        }
    }
}

@Composable
private fun MetricaEtaCard(
    metricas: com.example.crocanti_chiken_s5.data.remote.dto.MetricasEtaDto?,
    cargando: Boolean
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    Icons.Default.Schedule,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary
                )
                Spacer(modifier = Modifier.width(8.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        "Modelo predictivo de ETA",
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp
                    )
                    if (metricas != null) {
                        Text(
                            "${metricas.version} · ${metricas.dataset}",
                            fontSize = 11.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            if (cargando && metricas == null) {
                Spacer(modifier = Modifier.height(10.dp))
                LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
            } else if (metricas == null) {
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    "Métricas no disponibles. Verifica el backend.",
                    fontSize = 13.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            } else {
                Spacer(modifier = Modifier.height(12.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    MetricaCard(
                        titulo = "MAE modelo",
                        valor = "${"%.2f".format(metricas.metricas.maeModelo)} min",
                        modifier = Modifier.weight(1f)
                    )
                    MetricaCard(
                        titulo = "MAE anterior",
                        valor = "${"%.2f".format(metricas.metricas.maeHeuristico)} min",
                        modifier = Modifier.weight(1f)
                    )
                }
                Spacer(modifier = Modifier.height(10.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    MetricaCard(
                        titulo = "Mejora",
                        valor = "${"%.1f".format(metricas.metricas.mejoraMaePorcentaje)} %",
                        modifier = Modifier.weight(1f)
                    )
                    MetricaCard(
                        titulo = "R²",
                        valor = "%.3f".format(metricas.metricas.r2Modelo),
                        modifier = Modifier.weight(1f)
                    )
                }
                if (metricas.nota.isNotBlank()) {
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        metricas.nota,
                        fontSize = 11.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}

@Composable
private fun MetricaCard(
    titulo: String,
    valor: String,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Text(
                titulo,
                fontSize = 11.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                valor,
                fontSize = 18.sp,
                fontWeight = FontWeight.ExtraBold,
                color = MaterialTheme.colorScheme.primary
            )
        }
    }
}

@Composable
private fun GraficoSemana(tablero: TableroDto?) {
    val dias = tablero?.ventasPorDia.orEmpty()
    if (dias.isEmpty()) {
        Text(
            "Sin ventas para graficar.",
            fontSize = 13.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        return
    }

    val maximo = maxOf(1.0, dias.maxOfOrNull { it.total } ?: 0.0)
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(170.dp),
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalAlignment = Alignment.Bottom
    ) {
        dias.forEach { dia ->
            Column(
                modifier = Modifier.weight(1f),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Bottom
            ) {
                Text(
                    String.format(Locale.getDefault(), "%.0f", dia.total),
                    fontSize = 9.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(3.dp))
                val altura = (110f * (dia.total / maximo)).dp
                Box(
                    modifier = Modifier
                        .width(28.dp)
                        .height(if (altura.value < 4f) 4.dp else altura)
                        .background(
                            color = if (dia.total > 0) {
                                MaterialTheme.colorScheme.primary
                            } else {
                                MaterialTheme.colorScheme.outlineVariant
                            },
                            shape = RoundedCornerShape(topStart = 6.dp, topEnd = 6.dp)
                        )
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    etiquetaDiaTablero(dia.fecha),
                    fontSize = 9.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}
