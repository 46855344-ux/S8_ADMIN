package com.example.crocanti_chiken_s5.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.CloudSync
import androidx.compose.material.icons.filled.Fastfood
import androidx.compose.material.icons.filled.LocalOffer
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.crocanti_chiken_s5.data.local.entities.Usuario
import com.example.crocanti_chiken_s5.ui.components.AppLogo
import com.example.crocanti_chiken_s5.ui.components.ConnectivityBanner
import com.example.crocanti_chiken_s5.ui.components.SyncStatusIndicator
import com.example.crocanti_chiken_s5.viewmodel.SyncViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    usuario: Usuario,
    syncViewModel: SyncViewModel? = null,
    onGestionarProductos: () -> Unit,
    onGestionarPromociones: () -> Unit,
    onAbrirSync: () -> Unit = {},
    onCerrarSesion: () -> Unit
) {
    val syncUiState = syncViewModel?.uiState

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Crocanti Admin", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onPrimary) },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.primary),
                actions = {
                    syncUiState?.let { state ->
                        SyncStatusIndicator(
                            pendientesCount = state.pendientesCount,
                            isSyncing = state.isSyncing,
                            onClick = onAbrirSync,
                            modifier = Modifier.padding(end = 8.dp)
                        )
                    }
                }
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(MaterialTheme.colorScheme.background)
        ) {
            syncUiState?.let { state ->
                ConnectivityBanner(isConnected = state.isConnected)
            }

            BoxWithConstraints(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(20.dp)
            ) {
                val isExpanded = maxWidth >= 600.dp

                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Spacer(modifier = Modifier.height(12.dp))

                    AppLogo(size = if (isExpanded) 110 else 90)

                    Spacer(modifier = Modifier.height(12.dp))

                    Text(
                        text = "Bienvenido, ${usuario.nombre}",
                        fontSize = if (isExpanded) 24.sp else 20.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )

                    Text(
                        text = "Rol: ${usuario.rol} — Panel de Gestión",
                        fontSize = 13.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    Spacer(modifier = Modifier.height(28.dp))

                    if (isExpanded) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(16.dp)
                        ) {
                            HomeActionCard(
                                title = "Gestionar Productos",
                                subtitle = "Crear, editar, ocultar y eliminar productos del catálogo",
                                icon = Icons.Default.Fastfood,
                                onClick = onGestionarProductos,
                                modifier = Modifier.weight(1f)
                            )
                            HomeActionCard(
                                title = "Gestionar Promociones",
                                subtitle = "Crear descuentos y promociones especiales para productos",
                                icon = Icons.Default.LocalOffer,
                                onClick = onGestionarPromociones,
                                modifier = Modifier.weight(1f)
                            )
                            HomeActionCard(
                                title = "Sincronización Offline",
                                subtitle = "Ver cola de cambios pendientes y estado con la nube",
                                icon = Icons.Default.CloudSync,
                                onClick = onAbrirSync,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    } else {
                        Column(
                            verticalArrangement = Arrangement.spacedBy(14.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            HomeActionCard(
                                title = "Gestionar Productos",
                                subtitle = "Ver catálogo, precios y modificar visibilidad",
                                icon = Icons.Default.Fastfood,
                                onClick = onGestionarProductos,
                                modifier = Modifier.fillMaxWidth()
                            )
                            HomeActionCard(
                                title = "Gestionar Promociones",
                                subtitle = "Crear y activar ofertas especiales",
                                icon = Icons.Default.LocalOffer,
                                onClick = onGestionarPromociones,
                                modifier = Modifier.fillMaxWidth()
                            )
                            HomeActionCard(
                                title = "Sincronización de Datos",
                                subtitle = "Cola de pendientes y estado de red",
                                icon = Icons.Default.CloudSync,
                                onClick = onAbrirSync,
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(36.dp))

                    OutlinedButton(
                        onClick = onCerrarSesion,
                        modifier = Modifier
                            .fillMaxWidth(if (isExpanded) 0.4f else 1f)
                            .height(48.dp),
                        shape = RoundedCornerShape(24.dp),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.tertiary)
                    ) {
                        Icon(Icons.AutoMirrored.Filled.Logout, contentDescription = null)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Cerrar Sesión", fontWeight = FontWeight.Bold)
                    }

                    Spacer(modifier = Modifier.height(20.dp))
                }
            }
        }
    }
}

@Composable
private fun HomeActionCard(
    title: String,
    subtitle: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        onClick = onClick,
        modifier = modifier,
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = MaterialTheme.colorScheme.primaryContainer,
                modifier = Modifier.size(48.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onPrimaryContainer,
                        modifier = Modifier.size(24.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.width(14.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = subtitle,
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    lineHeight = 16.sp
                )
            }
        }
    }
}
