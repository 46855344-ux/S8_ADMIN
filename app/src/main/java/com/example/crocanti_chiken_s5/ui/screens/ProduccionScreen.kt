package com.example.crocanti_chiken_s5.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Kitchen
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.crocanti_chiken_s5.data.remote.dto.FranjaProduccionDto
import com.example.crocanti_chiken_s5.viewmodel.ProduccionViewModel
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

private fun fechaProdIso(diasAdelante: Int = 0): String {
    val cal = Calendar.getInstance()
    cal.add(Calendar.DAY_OF_YEAR, diasAdelante)
    return SimpleDateFormat("yyyy-MM-dd", Locale.US).format(cal.time)
}

private fun etiquetaProdDia(iso: String): String {
    return try {
        val date = SimpleDateFormat("yyyy-MM-dd", Locale.US).parse(iso)
        SimpleDateFormat("EEE dd/MM", Locale.getDefault()).format(date ?: Date())
    } catch (_: Exception) {
        iso.takeLast(5)
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProduccionScreen(
    viewModel: ProduccionViewModel,
    onBackClick: () -> Unit
) {
    val uiState = viewModel.uiState
    val snackbarHostState = remember { SnackbarHostState() }
    var fecha by remember { mutableStateOf(fechaProdIso()) }

    LaunchedEffect(fecha) {
        viewModel.cargar(fecha)
    }

    LaunchedEffect(uiState.mensaje) {
        uiState.mensaje?.let {
            snackbarHostState.showSnackbar(it)
            viewModel.limpiarMensaje()
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        "Producción sugerida",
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
                    IconButton(onClick = { viewModel.cargar(fecha) }) {
                        Icon(
                            Icons.Default.Refresh,
                            contentDescription = "Actualizar producción",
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
                    "Selecciona el día de producción",
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp
                )
                Spacer(modifier = Modifier.height(8.dp))
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items((0..6).map { fechaProdIso(it) }) { dia ->
                        FilterChip(
                            selected = fecha == dia,
                            onClick = { fecha = dia },
                            label = {
                                Text(
                                    when (dia) {
                                        fechaProdIso(0) -> "Hoy ${etiquetaProdDia(dia)}"
                                        fechaProdIso(1) -> "Mañana ${etiquetaProdDia(dia)}"
                                        else -> etiquetaProdDia(dia)
                                    }
                                )
                            }
                        )
                    }
                }
            }

            item {
                val produccion = uiState.produccion
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                Icons.Default.Kitchen,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Próximas 3 franjas · ${produccion?.diaSemana ?: ""}",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 16.sp
                                )
                                Text(
                                    text = "$fecha · Modelo ${produccion?.modelo ?: "ML-01"}",
                                    fontSize = 11.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(12.dp))

                        if (uiState.offline) {
                            Surface(
                                color = MaterialTheme.colorScheme.secondaryContainer,
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Text(
                                    text = "Sin conexión: mostrando la última producción " +
                                        "guardada. Los cambios se enviarán al recuperar la red.",
                                    modifier = Modifier.padding(12.dp),
                                    fontSize = 11.sp,
                                    color = MaterialTheme.colorScheme.onSecondaryContainer
                                )
                            }
                            Spacer(modifier = Modifier.height(8.dp))
                        }

                        if (uiState.isLoading) {
                            LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
                        } else if (produccion?.sinMasFranjasHoy == true) {
                            Surface(
                                color = MaterialTheme.colorScheme.tertiaryContainer,
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Text(
                                    text = "Ya no quedan franjas de producción hoy. " +
                                        "Selecciona mañana para planificar.",
                                    modifier = Modifier.padding(12.dp),
                                    fontSize = 12.sp,
                                    color = MaterialTheme.colorScheme.onTertiaryContainer
                                )
                            }
                        } else {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                MiniMetrica(
                                    "Esperado",
                                    "${produccion?.totalEsperado ?: 0}"
                                )
                                MiniMetrica(
                                    "Rango",
                                    "${produccion?.totalMinimo ?: 0}–${produccion?.totalMaximo ?: 0}"
                                )
                                MiniMetrica(
                                    "Preparado",
                                    "${produccion?.totalPreparado ?: 0}"
                                )
                                MiniMetrica(
                                    "Merma",
                                    "${produccion?.totalSobrante ?: 0}"
                                )
                            }
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = "Vendido en las franjas mostradas: " +
                                    "${produccion?.totalVendido ?: 0} pollos/combo.",
                                fontSize = 11.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }

            item {
                Text(
                    "Sugerencia por franja",
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp
                )
                Text(
                    "ML-01 combina las ventas del mismo día de la semana con mayor " +
                        "peso para las semanas recientes. El rango es la banda esperada " +
                        "de demanda.",
                    fontSize = 11.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            val franjas = uiState.produccion?.franjas.orEmpty()
            if (franjas.isEmpty() && !uiState.isLoading) {
                item {
                    Text(
                        text = if (uiState.produccion?.sinMasFranjasHoy == true) {
                            "No hay más franjas para hoy."
                        } else {
                            "Sin franjas para mostrar."
                        },
                        fontSize = 13.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            } else {
                items(franjas, key = { it.franja }) { franja ->
                    FranjaProduccionCard(
                        franja = franja,
                        isSaving = uiState.isSaving,
                        onGuardar = { preparado, sobrante ->
                            viewModel.guardarPreparado(
                                fecha,
                                franja.franja,
                                preparado,
                                sobrante
                            )
                        }
                    )
                }
            }

            item {
                Text(
                    "Registra cuántos preparaste y cuántos sobraron. La merma se " +
                        "calcula con el sobrante real, no solo con la diferencia de ventas.",
                    fontSize = 11.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(bottom = 8.dp)
                )
            }
        }
    }
}

@Composable
private fun MiniMetrica(titulo: String, valor: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            valor,
            fontSize = 18.sp,
            fontWeight = FontWeight.ExtraBold,
            color = MaterialTheme.colorScheme.primary
        )
        Text(titulo, fontSize = 10.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

@Composable
private fun FranjaProduccionCard(
    franja: FranjaProduccionDto,
    isSaving: Boolean,
    onGuardar: (Int, Int) -> Unit
) {
    var preparadoTexto by remember(franja.franja, franja.preparado) {
        mutableStateOf(franja.preparado.toString())
    }
    var sobranteTexto by remember(franja.franja, franja.sobrante) {
        mutableStateOf(franja.sobrante.toString())
    }

    val preparado = preparadoTexto.toIntOrNull()
    val sobrante = sobranteTexto.toIntOrNull()
    val valido = preparado != null && sobrante != null &&
        preparado >= 0 && sobrante >= 0 && sobrante <= preparado

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    franja.label.ifBlank { franja.franja },
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp
                )
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = MaterialTheme.colorScheme.secondaryContainer
                ) {
                    Text(
                        "ML-01",
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = MaterialTheme.colorScheme.primaryContainer,
                    modifier = Modifier.weight(1f)
                ) {
                    Column(modifier = Modifier.padding(10.dp)) {
                        Text(
                            "Esperado",
                            fontSize = 10.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            "${franja.esperado} pollos",
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp
                        )
                    }
                }
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = MaterialTheme.colorScheme.tertiaryContainer,
                    modifier = Modifier.weight(1f)
                ) {
                    Column(modifier = Modifier.padding(10.dp)) {
                        Text(
                            "Rango esperado",
                            fontSize = 10.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            "${franja.minimo}–${franja.maximo}",
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(6.dp))
            Text(
                "Confianza: ${franja.confianzaPct}% · ${franja.muestras} semana(s) de historial" +
                    if (franja.respaldo) " · promedio general" else "",
                fontSize = 10.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Spacer(modifier = Modifier.height(10.dp))
            FilaFranja("Vendido", "${franja.vendido}")
            FilaFranja("Sobrante registrado", "${franja.sobrante}", destacado = true)

            Spacer(modifier = Modifier.height(10.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedTextField(
                    value = preparadoTexto,
                    onValueChange = { nuevo ->
                        if (nuevo.isEmpty() || nuevo.all { it.isDigit() }) {
                            preparadoTexto = nuevo
                        }
                    },
                    label = { Text("Preparé") },
                    singleLine = true,
                    keyboardOptions = androidx.compose.foundation.text.KeyboardOptions(
                        keyboardType = KeyboardType.Number
                    ),
                    modifier = Modifier.weight(1f)
                )
                OutlinedTextField(
                    value = sobranteTexto,
                    onValueChange = { nuevo ->
                        if (nuevo.isEmpty() || nuevo.all { it.isDigit() }) {
                            sobranteTexto = nuevo
                        }
                    },
                    label = { Text("Sobró / merma") },
                    singleLine = true,
                    keyboardOptions = androidx.compose.foundation.text.KeyboardOptions(
                        keyboardType = KeyboardType.Number
                    ),
                    modifier = Modifier.weight(1f)
                )
            }

            if (!valido) {
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    "El sobrante debe ser un número entre 0 y lo preparado.",
                    fontSize = 11.sp,
                    color = MaterialTheme.colorScheme.error
                )
            }

            Spacer(modifier = Modifier.height(8.dp))
            Button(
                onClick = {
                    if (preparado != null && sobrante != null) {
                        onGuardar(preparado, sobrante)
                    }
                },
                enabled = valido && !isSaving,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(44.dp),
                shape = RoundedCornerShape(22.dp)
            ) {
                Text(
                    "Guardar preparado y merma",
                    fontWeight = FontWeight.Bold,
                    fontSize = 13.sp
                )
            }
        }
    }
}

@Composable
private fun FilaFranja(etiqueta: String, valor: String, destacado: Boolean = false) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 2.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(etiqueta, fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(
            valor,
            fontSize = if (destacado) 14.sp else 12.sp,
            fontWeight = if (destacado) FontWeight.Bold else FontWeight.Normal,
            color = if (destacado) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface
        )
    }
}
