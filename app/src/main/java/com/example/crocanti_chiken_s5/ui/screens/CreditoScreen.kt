package com.example.crocanti_chiken_s5.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AccountBalance
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.CreditCard
import androidx.compose.material.icons.filled.Payments
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.WarningAmber
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.crocanti_chiken_s5.data.remote.dto.CronogramaCreditoDto
import com.example.crocanti_chiken_s5.data.remote.dto.CuotaCreditoDto
import com.example.crocanti_chiken_s5.data.remote.dto.SimulacionCuotaDto
import com.example.crocanti_chiken_s5.data.remote.dto.SolicitudCreditoDto
import com.example.crocanti_chiken_s5.data.remote.dto.VentaMesCreditoDto
import com.example.crocanti_chiken_s5.viewmodel.FinanzasViewModel
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.abs

private fun monedaCredito(valor: Double): String =
    String.format(Locale.getDefault(), "S/ %.2f", valor)

private fun fechaCredito(valor: String?): String {
    if (valor.isNullOrBlank()) return ""
    return valor.replace("T", " ").substringBefore(".").take(16)
}

private fun fechaVencimientoCredito(iso: String): String {
    return try {
        val date = SimpleDateFormat("yyyy-MM-dd", Locale.US).parse(iso)
        SimpleDateFormat("dd/MM/yyyy", Locale.getDefault()).format(date ?: Date())
    } catch (_: Exception) {
        iso
    }
}

private fun etiquetaEstadoCredito(estado: String): String {
    return when (estado.uppercase(Locale.getDefault())) {
        "ENVIADO" -> "Enviado"
        "EN_EVALUACION" -> "En evaluación"
        "APROBADO" -> "Aprobado"
        "CONDICIONADO" -> "Condicionado"
        "RECHAZADO" -> "Rechazado"
        "DESEMBOLSADO" -> "Desembolsado"
        else -> estado.ifBlank { "Enviado" }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CreditoScreen(
    viewModel: FinanzasViewModel,
    onBackClick: () -> Unit
) {
    val uiState = viewModel.uiState
    val snackbarHostState = remember { SnackbarHostState() }
    var monto by remember { mutableStateOf("") }
    var plazoMeses by remember { mutableStateOf(12) }
    var finalidad by remember { mutableStateOf("Segunda freidora") }
    var autoriza by remember { mutableStateOf(false) }
    var cuotaPorPagar by remember { mutableStateOf<CuotaCreditoDto?>(null) }

    LaunchedEffect(Unit) {
        viewModel.cargarCredito()
    }

    LaunchedEffect(uiState.mensaje) {
        uiState.mensaje?.let {
            snackbarHostState.showSnackbar(it)
            viewModel.limpiarMensaje()
        }
    }

    val resumen = uiState.resumenCredito
    val simulacion = uiState.simulacionCredito
    val cronograma = resumen?.cronograma
    val montoNumero = monto.replace(",", ".").toDoubleOrNull() ?: 0.0
    val simulacionValida = simulacion != null &&
        simulacion.plazoMeses == plazoMeses &&
        abs(simulacion.monto - montoNumero) <= 0.009
    val plazos = resumen?.plazosDisponibles?.takeIf { it.isNotEmpty() }
        ?: listOf(3, 6, 9, 12, 18, 24, 36)
    val recordatorio = cronograma?.cuotas
        ?.firstOrNull { it.estado != "PAGADA" && it.diasParaVencer in 0..3 }
    val solicitudes = resumen?.solicitudes.orEmpty()

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        "Mi Crédito",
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
                    IconButton(onClick = { viewModel.cargarCredito() }) {
                        Icon(
                            Icons.Default.Refresh,
                            contentDescription = "Actualizar crédito",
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
                ResumenCompartidoCard(
                    resumen = resumen,
                    cargando = uiState.isLoadingCredito
                )
            }

            item {
                SolicitudCreditoCard(
                    monto = monto,
                    onMontoChange = { monto = it },
                    plazos = plazos,
                    plazoMeses = plazoMeses,
                    onPlazoChange = {
                        plazoMeses = it
                        autoriza = false
                    },
                    finalidad = finalidad,
                    onFinalidadChange = { finalidad = it },
                    simulacion = simulacion,
                    simulacionValida = simulacionValida,
                    cargandoSimulacion = uiState.isLoadingSimulacion,
                    guardando = uiState.isSaving,
                    autoriza = autoriza,
                    onAutorizaChange = { autoriza = it },
                    onSimular = {
                        viewModel.simularCuotaCredito(montoNumero, plazoMeses)
                    },
                    onEnviar = {
                        viewModel.solicitarCredito(
                            montoNumero,
                            plazoMeses,
                            autoriza,
                            finalidad
                        )
                    }
                )
            }

            recordatorio?.let { cuota ->
                item {
                    Surface(
                        color = MaterialTheme.colorScheme.tertiaryContainer,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Default.WarningAmber,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onTertiaryContainer
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Column {
                                Text(
                                    text = "Recordatorio de pago",
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onTertiaryContainer
                                )
                                Text(
                                    text = "La cuota #${cuota.numero} vence " +
                                        "${fechaVencimientoCredito(cuota.fechaVencimiento)} " +
                                        "(${cuota.diasParaVencer} día(s)).",
                                    fontSize = 12.sp,
                                    color = MaterialTheme.colorScheme.onTertiaryContainer
                                )
                            }
                        }
                    }
                }
            }

            if (cronograma != null) {
                item {
                    CronogramaCard(
                        cronograma = cronograma,
                        pagando = uiState.isPayingCuota,
                        onPagar = { cuota -> cuotaPorPagar = cuota }
                    )
                }
            } else {
                item {
                    Surface(
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = "El cronograma aparecerá cuando el comité apruebe tu crédito.",
                            modifier = Modifier.padding(14.dp),
                            fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            item {
                Text(
                    text = "Mis solicitudes",
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp,
                    modifier = Modifier.padding(top = 4.dp)
                )
                Text(
                    text = "La decisión la registra el comité del Banco Andino en su web.",
                    fontSize = 11.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            if (solicitudes.isEmpty()) {
                item {
                    Text(
                        text = "Todavía no has solicitado crédito.",
                        fontSize = 13.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            } else {
                items(solicitudes, key = { it.id }) { solicitud ->
                    SolicitudCreditoCard(solicitud)
                }
            }
        }
    }

    cuotaPorPagar?.let { cuota ->
        AlertDialog(
            onDismissRequest = {
                if (!uiState.isPayingCuota) cuotaPorPagar = null
            },
            icon = {
                Icon(
                    Icons.Default.Payments,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary
                )
            },
            title = { Text("Pagar cuota #${cuota.numero}") },
            text = {
                Column {
                    Text(
                        "Monto: ${monedaCredito(cuota.cuota)}",
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        "Vence: ${fechaVencimientoCredito(cuota.fechaVencimiento)}",
                        fontSize = 12.sp
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        "El pago se registrará desde la cuenta del negocio y la cuota " +
                            "solo pasará a PAGADA cuando el Banco Andino confirme el abono.",
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        val cuota = cuotaPorPagar ?: return@TextButton
                        cuotaPorPagar = null
                        viewModel.pagarCuotaCredito(cuota.id)
                    },
                    enabled = !uiState.isPayingCuota
                ) {
                    Text("Confirmar pago")
                }
            },
            dismissButton = {
                TextButton(
                    onClick = { cuotaPorPagar = null },
                    enabled = !uiState.isPayingCuota
                ) {
                    Text("Cancelar")
                }
            }
        )
    }
}

@Composable
private fun ResumenCompartidoCard(
    resumen: com.example.crocanti_chiken_s5.data.remote.dto.ResumenCreditoDto?,
    cargando: Boolean
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    Icons.Default.AccountBalance,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    "Resumen que se compartirá con el banco",
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp
                )
            }
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = "Solo ventas agregadas por mes y número de comprobantes. " +
                    "Nunca se envían nombres, correos, teléfonos ni direcciones de clientes.",
                fontSize = 12.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(modifier = Modifier.height(10.dp))

            if (cargando) {
                LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
            } else {
                val meses = resumen?.ventasPorMes.orEmpty()
                if (meses.isEmpty()) {
                    Text(
                        "Aún no hay ventas entregadas para mostrar.",
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                } else {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(vertical = 3.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            "Mes",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.weight(1f)
                        )
                        Text(
                            "Ventas",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.weight(1f)
                        )
                        Text(
                            "Comprob.",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    meses.forEach { mes -> FilaMesCredito(mes) }
                }
                Spacer(modifier = Modifier.height(8.dp))
                HorizontalDivider()
                Spacer(modifier = Modifier.height(6.dp))
                FilaCredito(
                    "Comprobantes totales",
                    "${resumen?.comprobantesTotal ?: 0}"
                )
                FilaCredito(
                    "Ventas últimos 30 días",
                    monedaCredito(resumen?.ventasUltimoMes ?: 0.0)
                )
                FilaCredito(
                    "Ticket promedio",
                    monedaCredito(resumen?.ticketPromedio ?: 0.0)
                )
                FilaCredito(
                    "Tasa anual simulada",
                    "${"%.2f".format(resumen?.tasaAnual ?: 18.0)} %"
                )
            }
        }
    }
}

@Composable
private fun FilaMesCredito(mes: VentaMesCreditoDto) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 3.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(mes.etiqueta, fontSize = 12.sp, modifier = Modifier.weight(1f))
        Text(
            monedaCredito(mes.ventas),
            fontSize = 12.sp,
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier.weight(1f)
        )
        Text(
            "${mes.comprobantes}",
            fontSize = 12.sp,
            fontWeight = FontWeight.SemiBold
        )
    }
}

@Composable
private fun SolicitudCreditoCard(
    monto: String,
    onMontoChange: (String) -> Unit,
    plazos: List<Int>,
    plazoMeses: Int,
    onPlazoChange: (Int) -> Unit,
    finalidad: String,
    onFinalidadChange: (String) -> Unit,
    simulacion: SimulacionCuotaDto?,
    simulacionValida: Boolean,
    cargandoSimulacion: Boolean,
    guardando: Boolean,
    autoriza: Boolean,
    onAutorizaChange: (Boolean) -> Unit,
    onSimular: () -> Unit,
    onEnviar: () -> Unit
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
                    Icons.Default.CreditCard,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    "Solicitar crédito",
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp
                )
            }
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                "Simula la cuota con el monto y plazo que necesitas.",
                fontSize = 12.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(modifier = Modifier.height(12.dp))

            OutlinedTextField(
                value = monto,
                onValueChange = onMontoChange,
                label = { Text("Monto solicitado (S/)") },
                singleLine = true,
                keyboardOptions = androidx.compose.foundation.text.KeyboardOptions(
                    keyboardType = KeyboardType.Decimal
                ),
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(8.dp))
            OutlinedTextField(
                value = finalidad,
                onValueChange = onFinalidadChange,
                label = { Text("Finalidad del crédito") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(10.dp))
            Text("Plazo en meses", fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
            Spacer(modifier = Modifier.height(6.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                plazos.forEach { plazo ->
                    FilterChip(
                        selected = plazoMeses == plazo,
                        onClick = { onPlazoChange(plazo) },
                        label = { Text("$plazo") }
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))
            OutlinedButton(
                onClick = onSimular,
                enabled = !cargandoSimulacion && monto.isNotBlank(),
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp)
            ) {
                if (cargandoSimulacion) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(18.dp),
                        strokeWidth = 2.dp
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                }
                Text("Simular cuota")
            }

            if (simulacion != null) {
                Spacer(modifier = Modifier.height(10.dp))
                Surface(
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        FilaCredito(
                            "Cuota mensual",
                            monedaCredito(simulacion.cuotaMensual)
                        )
                        FilaCredito(
                            "Total de intereses",
                            monedaCredito(simulacion.totalIntereses)
                        )
                        FilaCredito(
                            "Total a pagar",
                            monedaCredito(simulacion.totalPagar)
                        )
                        if (!simulacionValida) {
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                "Cambiaste el monto o el plazo. Vuelve a simular antes de enviar.",
                                fontSize = 11.sp,
                                color = MaterialTheme.colorScheme.error
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))
            Row(verticalAlignment = Alignment.Top) {
                Checkbox(
                    checked = autoriza,
                    onCheckedChange = onAutorizaChange
                )
                Text(
                    text = "Autorizo expresamente compartir el resumen agregado de ventas " +
                        "con Banco Andino para evaluar este crédito.",
                    fontSize = 12.sp,
                    modifier = Modifier.padding(top = 12.dp)
                )
            }

            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = when {
                    simulacion == null -> "Primero simula la cuota para continuar."
                    !simulacionValida -> "Vuelve a simular con el monto y plazo actuales."
                    !autoriza -> "Marca la autorización para enviar la solicitud."
                    else -> "Todo listo para enviar la solicitud al comité."
                },
                fontSize = 11.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Spacer(modifier = Modifier.height(10.dp))
            Button(
                onClick = onEnviar,
                enabled = !guardando && autoriza && simulacionValida,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp),
                shape = RoundedCornerShape(24.dp)
            ) {
                if (guardando) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(20.dp),
                        strokeWidth = 2.dp,
                        color = MaterialTheme.colorScheme.onPrimary
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                }
                Text("Enviar solicitud al banco", fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
private fun CronogramaCard(
    cronograma: CronogramaCreditoDto,
    pagando: Boolean,
    onPagar: (CuotaCreditoDto) -> Unit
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
                    Icons.Default.CalendarMonth,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    "Cronograma de pagos",
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp
                )
            }
            Text(
                "${monedaCredito(cronograma.monto)} · ${cronograma.plazoMeses} meses · " +
                    "cuota ${monedaCredito(cronograma.cuotaMensual)}",
                fontSize = 12.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(modifier = Modifier.height(10.dp))

            cronograma.cuotas.forEach { cuota ->
                CuotaCreditoFila(
                    cuota = cuota,
                    pagando = pagando,
                    onPagar = { onPagar(cuota) }
                )
            }

            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = "El estado de cada cuota se actualiza cuando el banco confirma el pago.",
                fontSize = 11.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun CuotaCreditoFila(
    cuota: CuotaCreditoDto,
    pagando: Boolean,
    onPagar: () -> Unit
) {
    val pagada = cuota.estado == "PAGADA"
    val vencida = cuota.estado == "VENCIDA"
    Surface(
        color = when {
            pagada -> MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f)
            vencida -> MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.5f)
            else -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f)
        },
        shape = RoundedCornerShape(10.dp),
        modifier = Modifier.fillMaxWidth().padding(vertical = 3.dp)
    ) {
        Column(modifier = Modifier.padding(10.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    "Cuota #${cuota.numero}",
                    fontWeight = FontWeight.Bold,
                    fontSize = 13.sp,
                    modifier = Modifier.weight(1f)
                )
                EstadoCuotaChip(cuota.estado)
            }
            Text(
                "Vence: ${fechaVencimientoCredito(cuota.fechaVencimiento)}" +
                    when {
                        pagada -> ""
                        cuota.diasParaVencer < 0 -> " · vencida"
                        cuota.diasParaVencer == 0 -> " · vence hoy"
                        else -> " · vence en ${cuota.diasParaVencer} día(s)"
                    },
                fontSize = 11.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(modifier = Modifier.height(4.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Text("Capital ${monedaCredito(cuota.capital)}", fontSize = 11.sp)
                Text("Interés ${monedaCredito(cuota.interes)}", fontSize = 11.sp)
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    "Cuota ${monedaCredito(cuota.cuota)} · Saldo ${monedaCredito(cuota.saldo)}",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.weight(1f)
                )
                if (!pagada) {
                    TextButton(
                        onClick = onPagar,
                        enabled = !pagando
                    ) {
                        Icon(
                            Icons.Default.Payments,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Pagar")
                    }
                }
            }
            if (pagada && !cuota.nroOperacionBanco.isNullOrBlank()) {
                Text(
                    "Operación banco: ${cuota.nroOperacionBanco}",
                    fontSize = 10.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
private fun EstadoCuotaChip(estado: String) {
    val fondo = when (estado) {
        "PAGADA" -> MaterialTheme.colorScheme.primary
        "VENCIDA" -> MaterialTheme.colorScheme.error
        else -> MaterialTheme.colorScheme.tertiary
    }
    val texto = when (estado) {
        "PAGADA" -> MaterialTheme.colorScheme.onPrimary
        "VENCIDA" -> MaterialTheme.colorScheme.onError
        else -> MaterialTheme.colorScheme.onTertiary
    }
    Surface(shape = RoundedCornerShape(50), color = fondo) {
        Text(
            text = estado,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
            fontSize = 9.sp,
            fontWeight = FontWeight.Bold,
            color = texto
        )
    }
}

@Composable
private fun FilaCredito(etiqueta: String, valor: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 3.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(etiqueta, fontSize = 13.sp)
        Text(valor, fontSize = 13.sp, fontWeight = FontWeight.Bold)
    }
}

@Composable
private fun SolicitudCreditoCard(solicitud: SolicitudCreditoDto) {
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
                Text(
                    monedaCredito(solicitud.montoSolicitado),
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp
                )
                EstadoCreditoChip(solicitud.estado)
            }
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                "Plazo: ${solicitud.plazoMeses} meses · Cuota: " +
                    monedaCredito(solicitud.cuotaMensual),
                fontSize = 12.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            if (solicitud.finalidad.isNotBlank()) {
                Text(
                    "Finalidad: ${solicitud.finalidad}",
                    fontSize = 11.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            if (!solicitud.creadoEn.isNullOrBlank()) {
                Text(
                    "Enviada: ${fechaCredito(solicitud.creadoEn)}",
                    fontSize = 11.sp,
                    color = MaterialTheme.colorScheme.outline
                )
            }
            if (!solicitud.observacion.isNullOrBlank()) {
                Text(
                    "Observación: ${solicitud.observacion}",
                    fontSize = 11.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            if (solicitud.estado == "APROBADO" || solicitud.estado == "DESEMBOLSADO") {
                Spacer(modifier = Modifier.height(4.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        Icons.Default.CheckCircle,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(14.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        "Crédito activo: revisa tu cronograma arriba.",
                        fontSize = 11.sp,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }
        }
    }
}

@Composable
private fun EstadoCreditoChip(estado: String) {
    val color = when (estado) {
        "APROBADO", "DESEMBOLSADO" -> MaterialTheme.colorScheme.primaryContainer
        "RECHAZADO" -> MaterialTheme.colorScheme.errorContainer
        "CONDICIONADO" -> MaterialTheme.colorScheme.tertiaryContainer
        else -> MaterialTheme.colorScheme.secondaryContainer
    }
    Surface(shape = RoundedCornerShape(8.dp), color = color) {
        Text(
            etiquetaEstadoCredito(estado),
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
            fontSize = 10.sp,
            fontWeight = FontWeight.Bold
        )
    }
}
