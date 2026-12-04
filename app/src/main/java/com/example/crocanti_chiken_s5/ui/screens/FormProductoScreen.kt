package com.example.crocanti_chiken_s5.ui.screens

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Fastfood
import androidx.compose.material.icons.filled.PhotoCamera
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.SubcomposeAsyncImage
import coil.request.ImageRequest
import com.example.crocanti_chiken_s5.data.local.entities.Producto
import com.example.crocanti_chiken_s5.ui.components.InputField
import com.example.crocanti_chiken_s5.util.ImageUtils
import com.example.crocanti_chiken_s5.viewmodel.ProductoViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FormProductoScreen(
    viewModel: ProductoViewModel,
    productoEditar: Producto?,
    onBackClick: () -> Unit
) {
    val context = LocalContext.current
    val focusManager = LocalFocusManager.current
    val keyboardController = LocalSoftwareKeyboardController.current

    var nombre by rememberSaveable { mutableStateOf(productoEditar?.nombre ?: "") }
    var categoria by rememberSaveable { mutableStateOf(productoEditar?.categoria ?: "Pollo") }
    var precioText by rememberSaveable { mutableStateOf(productoEditar?.precio?.toString() ?: "") }
    var descripcion by rememberSaveable { mutableStateOf(productoEditar?.descripcion ?: "") }
    var imagenEmoji by rememberSaveable { mutableStateOf(productoEditar?.imagenEmoji ?: "🍗") }
    var imagenUrl by rememberSaveable { mutableStateOf(productoEditar?.imagenUrl) }
    var disponible by rememberSaveable { mutableStateOf(productoEditar?.disponible ?: true) }
    var enPromocion by rememberSaveable { mutableStateOf(productoEditar?.enPromocion ?: false) }

    val uiState = viewModel.uiState
    val categorias = listOf("Pollo", "Combos", "Bebidas", "Postres", "Adicionales")

    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri: Uri? ->
        uri?.let {
            ImageUtils.guardarImagenInterna(context, it)?.let { pathInterno ->
                imagenUrl = pathInterno
            }
        }
    }

    val guardar = {
        keyboardController?.hide()
        focusManager.clearFocus()
        val precio = precioText.toDoubleOrNull() ?: 0.0
        viewModel.guardarProducto(
            id = productoEditar?.id ?: 0,
            nombre = nombre,
            categoria = categoria,
            precio = precio,
            descripcion = descripcion,
            imagenEmoji = imagenEmoji,
            imagenUrl = imagenUrl,
            disponible = disponible,
            enPromocion = enPromocion
        )
    }

    LaunchedEffect(Unit) {
        // Al entrar al formulario se limpian mensajes de una edición anterior.
        viewModel.limpiarMensaje()
    }

    LaunchedEffect(uiState.guardadoExitoso) {
        if (uiState.guardadoExitoso) {
            onBackClick()
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = if (productoEditar != null) "Editar Producto" else "Nuevo Producto",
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
                }
            )
        }
    ) { innerPadding ->
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            val isExpanded = maxWidth >= 600.dp

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .imePadding()
                    .padding(20.dp)
                    .pointerInput(Unit) {
                        detectTapGestures {
                            keyboardController?.hide()
                            focusManager.clearFocus()
                        }
                    }
            ) {
                if (isExpanded) {
                    // Diseño Responsivo 2 Columnas para Pantallas Pantallas Grandes/Tablets
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(24.dp)
                    ) {
                        // Panel Izquierdo: Previsualización de Imagen
                        Column(modifier = Modifier.weight(1f)) {
                            ImagenPreviewCard(
                                imagenUrl = imagenUrl,
                                imagenEmoji = imagenEmoji,
                                onSeleccionarImagen = {
                                    photoPickerLauncher.launch(
                                        PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                    )
                                },
                                onQuitarImagen = { imagenUrl = null }
                            )

                            Spacer(modifier = Modifier.height(16.dp))

                            InputField(
                                value = imagenEmoji,
                                onValueChange = { imagenEmoji = it },
                                label = "Emoji alternativo (ej: 🍗)",
                                modifier = Modifier.fillMaxWidth(),
                                imeAction = ImeAction.Next
                            )
                        }

                        // Panel Derecho: Campos de Texto y Opciones
                        Column(modifier = Modifier.weight(1f)) {
                            CamposFormularioProducto(
                                nombre = nombre,
                                onNombreChange = { nombre = it },
                                categoria = categoria,
                                onCategoriaChange = { categoria = it },
                                categorias = categorias,
                                precioText = precioText,
                                onPrecioChange = { precioText = it },
                                descripcion = descripcion,
                                onDescripcionChange = { descripcion = it },
                                disponible = disponible,
                                onDisponibleChange = { disponible = it },
                                enPromocion = enPromocion,
                                onEnPromocionChange = { enPromocion = it }
                            )
                        }
                    }
                } else {
                    // Diseño 1 Columna para Teléfonos Compactos
                    ImagenPreviewCard(
                        imagenUrl = imagenUrl,
                        imagenEmoji = imagenEmoji,
                        onSeleccionarImagen = {
                            photoPickerLauncher.launch(
                                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                            )
                        },
                        onQuitarImagen = { imagenUrl = null }
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    CamposFormularioProducto(
                        nombre = nombre,
                        onNombreChange = { nombre = it },
                        categoria = categoria,
                        onCategoriaChange = { categoria = it },
                        categorias = categorias,
                        precioText = precioText,
                        onPrecioChange = { precioText = it },
                        descripcion = descripcion,
                        onDescripcionChange = { descripcion = it },
                        disponible = disponible,
                        onDisponibleChange = { disponible = it },
                        enPromocion = enPromocion,
                        onEnPromocionChange = { enPromocion = it }
                    )

                    Spacer(modifier = Modifier.height(14.dp))

                    InputField(
                        value = imagenEmoji,
                        onValueChange = { imagenEmoji = it },
                        label = "Emoji alternativo (ej: 🍗)",
                        modifier = Modifier.fillMaxWidth(),
                        imeAction = ImeAction.Done
                    )
                }

                // Mensaje de error
                uiState.mensaje?.let { mensaje ->
                    Text(
                        text = mensaje,
                        color = MaterialTheme.colorScheme.error,
                        modifier = Modifier.padding(vertical = 8.dp),
                        fontSize = 13.sp
                    )
                }

                Spacer(modifier = Modifier.height(24.dp))

                Button(
                    onClick = guardar,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp),
                    shape = RoundedCornerShape(28.dp),
                    enabled = nombre.isNotBlank() &&
                        precioText.isNotBlank() &&
                        (precioText.toDoubleOrNull() ?: 0.0) > 0
                ) {
                    Text(
                        text = if (productoEditar != null) "Guardar Cambios" else "Crear Producto",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}

@Composable
private fun ImagenPreviewCard(
    imagenUrl: String?,
    imagenEmoji: String,
    onSeleccionarImagen: () -> Unit,
    onQuitarImagen: () -> Unit
) {
    val context = LocalContext.current
    Text(
        text = "Imagen del producto:",
        fontWeight = FontWeight.Bold,
        fontSize = 14.sp,
        color = MaterialTheme.colorScheme.onSurface
    )
    Spacer(modifier = Modifier.height(8.dp))

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .height(180.dp),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
    ) {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            if (!imagenUrl.isNullOrBlank()) {
                SubcomposeAsyncImage(
                    model = ImageRequest.Builder(context)
                        .data(imagenUrl)
                        .crossfade(true)
                        .build(),
                    contentDescription = "Previsualización",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize(),
                    loading = {
                        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            CircularProgressIndicator(modifier = Modifier.size(24.dp))
                        }
                    },
                    error = {
                        Text(imagenEmoji, fontSize = 54.sp)
                    }
                )
            } else {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    if (imagenEmoji.isNotBlank()) {
                        Text(imagenEmoji, fontSize = 54.sp)
                    } else {
                        Icon(
                            imageVector = Icons.Default.Fastfood,
                            contentDescription = null,
                            modifier = Modifier.size(48.dp),
                            tint = MaterialTheme.colorScheme.outline
                        )
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "Sin imagen personalizada",
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Row(
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(12.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Surface(
                    onClick = onSeleccionarImagen,
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary,
                    shadowElevation = 4.dp
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.PhotoCamera,
                            contentDescription = "Seleccionar imagen",
                            modifier = Modifier.size(16.dp)
                        )
                        Text("Cambiar", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }
                }

                if (!imagenUrl.isNullOrBlank()) {
                    Surface(
                        onClick = onQuitarImagen,
                        shape = CircleShape,
                        color = MaterialTheme.colorScheme.error,
                        contentColor = MaterialTheme.colorScheme.onError,
                        shadowElevation = 4.dp
                    ) {
                        Box(
                            modifier = Modifier.padding(8.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Delete,
                                contentDescription = "Quitar imagen",
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun CamposFormularioProducto(
    nombre: String,
    onNombreChange: (String) -> Unit,
    categoria: String,
    onCategoriaChange: (String) -> Unit,
    categorias: List<String>,
    precioText: String,
    onPrecioChange: (String) -> Unit,
    descripcion: String,
    onDescripcionChange: (String) -> Unit,
    disponible: Boolean,
    onDisponibleChange: (Boolean) -> Unit,
    enPromocion: Boolean,
    onEnPromocionChange: (Boolean) -> Unit
) {
    Column {
        InputField(
            value = nombre,
            onValueChange = onNombreChange,
            label = "Nombre del producto",
            modifier = Modifier.fillMaxWidth(),
            imeAction = ImeAction.Next
        )

        Spacer(modifier = Modifier.height(14.dp))

        Text("Categoría:", fontWeight = FontWeight.Bold, fontSize = 14.sp)
        Spacer(modifier = Modifier.height(6.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            categorias.forEach { cat ->
                FilterChip(
                    selected = categoria == cat,
                    onClick = { onCategoriaChange(cat) },
                    label = { Text(cat, fontSize = 12.sp) }
                )
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        InputField(
            value = precioText,
            onValueChange = { onPrecioChange(it.filter { c -> c.isDigit() || c == '.' }) },
            label = "Precio (S/)",
            modifier = Modifier.fillMaxWidth(),
            keyboardType = KeyboardType.Decimal,
            imeAction = ImeAction.Next
        )

        Text(
            text = "Ingresa un precio mayor a 0 para poder guardar.",
            fontSize = 11.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(start = 4.dp, top = 4.dp)
        )

        Spacer(modifier = Modifier.height(14.dp))

        InputField(
            value = descripcion,
            onValueChange = onDescripcionChange,
            label = "Descripción",
            modifier = Modifier.fillMaxWidth(),
            imeAction = ImeAction.Next
        )

        Spacer(modifier = Modifier.height(16.dp))

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
        ) {
            Column(modifier = Modifier.padding(12.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Disponible", fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
                        Text(
                            "Define si los clientes pueden ver y pedir el producto",
                            fontSize = 11.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Switch(checked = disponible, onCheckedChange = onDisponibleChange)
                }

                HorizontalDivider(
                    modifier = Modifier.padding(vertical = 8.dp),
                    color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("En promoción", fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
                        Text(
                            "Muestra un distintivo especial de promoción",
                            fontSize = 11.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Switch(checked = enPromocion, onCheckedChange = onEnPromocionChange)
                }
            }
        }
    }
}
