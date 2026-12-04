package com.example.crocanti_chiken_s5.ui.screens

import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.crocanti_chiken_s5.state.AuthUiState
import com.example.crocanti_chiken_s5.ui.components.AppLogo
import com.example.crocanti_chiken_s5.ui.components.InputField
import com.example.crocanti_chiken_s5.viewmodel.AuthViewModel

@OptIn(ExperimentalComposeUiApi::class)
@Composable
fun RegistroScreen(
    viewModel: AuthViewModel,
    onRegistroExitoso: () -> Unit,
    onVolverLogin: () -> Unit
) {
    var nombre by remember { mutableStateOf("") }
    var correo by remember { mutableStateOf("") }
    var clave by remember { mutableStateOf("") }
    var codigoInvitacion by remember { mutableStateOf("") }

    val uiState = viewModel.uiState
    val focusManager = LocalFocusManager.current
    val keyboardController = LocalSoftwareKeyboardController.current

    when (uiState) {
        is AuthUiState.Success -> {
            LaunchedEffect(Unit) { onRegistroExitoso() }
        }
        else -> {}
    }

    val registrar = {
        keyboardController?.hide()
        focusManager.clearFocus()
        viewModel.registrar(nombre, correo, clave, "administrador", codigoInvitacion)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .imePadding()
            .padding(32.dp)
            .pointerInput(Unit) {
                detectTapGestures {
                    keyboardController?.hide()
                    focusManager.clearFocus()
                }
            },
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        AppLogo(size = 100)

        Spacer(modifier = Modifier.height(16.dp))

        Text(
            "Crocanti Chicken",
            fontSize = 22.sp,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary
        )

        Text(
            "Crea una cuenta de administrador con el código de invitación.",
            fontSize = 13.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(top = 4.dp)
        )

        Spacer(modifier = Modifier.height(40.dp))

        Text("Registro Administrador", fontSize = 26.sp, fontWeight = FontWeight.Bold)

        Spacer(modifier = Modifier.height(24.dp))

        InputField(
            value = nombre,
            onValueChange = {
                nombre = it
                if (uiState is AuthUiState.Error) viewModel.resetState()
            },
            label = "Nombre completo",
            modifier = Modifier.fillMaxWidth(),
            enabled = uiState !is AuthUiState.Loading,
            imeAction = ImeAction.Next
        )

        Spacer(modifier = Modifier.height(16.dp))

        InputField(
            value = correo,
            onValueChange = {
                correo = it
                if (uiState is AuthUiState.Error) viewModel.resetState()
            },
            label = "Correo electrónico",
            modifier = Modifier.fillMaxWidth(),
            enabled = uiState !is AuthUiState.Loading,
            keyboardType = KeyboardType.Email,
            imeAction = ImeAction.Next
        )

        Spacer(modifier = Modifier.height(16.dp))

        InputField(
            value = clave,
            onValueChange = {
                clave = it
                if (uiState is AuthUiState.Error) viewModel.resetState()
            },
            label = "Contraseña",
            modifier = Modifier.fillMaxWidth(),
            isPassword = true,
            enabled = uiState !is AuthUiState.Loading,
            imeAction = ImeAction.Next
        )

        Spacer(modifier = Modifier.height(16.dp))

        InputField(
            value = codigoInvitacion,
            onValueChange = {
                codigoInvitacion = it
                if (uiState is AuthUiState.Error) viewModel.resetState()
            },
            label = "Código de invitación de administrador",
            modifier = Modifier.fillMaxWidth(),
            enabled = uiState !is AuthUiState.Loading,
            imeAction = ImeAction.Done
        )

        Spacer(modifier = Modifier.height(6.dp))

        Text(
            text = "Solicita el código al administrador del sistema. Sin él no se puede crear una cuenta administrativa.",
            fontSize = 12.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        Spacer(modifier = Modifier.height(28.dp))

        Button(
            onClick = registrar,
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp),
            shape = RoundedCornerShape(28.dp),
            enabled = uiState !is AuthUiState.Loading &&
                    nombre.isNotBlank() &&
                    correo.isNotBlank() &&
                    clave.length >= 6 &&
                    codigoInvitacion.isNotBlank()
        ) {
            if (uiState is AuthUiState.Loading) {
                CircularProgressIndicator(
                    modifier = Modifier.size(22.dp),
                    color = MaterialTheme.colorScheme.onPrimary,
                    strokeWidth = 2.5.dp
                )
                Spacer(modifier = Modifier.width(10.dp))
                Text("Creando cuenta...", fontSize = 16.sp, fontWeight = FontWeight.Bold)
            } else {
                Text("Registrarme", fontSize = 18.sp, fontWeight = FontWeight.Bold)
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        TextButton(onClick = onVolverLogin, enabled = uiState !is AuthUiState.Loading) {
            Text("Ya tengo cuenta, iniciar sesión", color = MaterialTheme.colorScheme.primary)
        }

        if (uiState is AuthUiState.Error) {
            Spacer(modifier = Modifier.height(16.dp))
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text(
                    text = uiState.message,
                    color = MaterialTheme.colorScheme.onErrorContainer,
                    fontSize = 13.sp,
                    modifier = Modifier.padding(12.dp)
                )
            }
        }

        Spacer(modifier = Modifier.height(50.dp))
    }
}