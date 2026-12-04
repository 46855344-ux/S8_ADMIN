package com.example.crocanti_chiken_s5.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.crocanti_chiken_s5.data.local.entities.Usuario
import com.example.crocanti_chiken_s5.data.repository.AuthRepository
import com.example.crocanti_chiken_s5.state.AuthUiState
import kotlinx.coroutines.launch

class AuthViewModel(private val repository: AuthRepository) : ViewModel() {

    /** Sesión persistida para restaurar el usuario actual tras recrear la actividad. */
    val usuarioSesionFlow = repository.usuarioSesionFlow

    var uiState by mutableStateOf<AuthUiState>(AuthUiState.Idle)
        private set

    fun registrar(
        nombre: String,
        correo: String,
        clave: String,
        rol: String,
        codigoInvitacion: String? = null
    ) {
        if (clave.length < 6) {
            uiState = AuthUiState.Error("La contraseña debe tener mínimo 6 caracteres")
            return
        }
        if (correo.isBlank() || nombre.isBlank()) {
            uiState = AuthUiState.Error("Todos los campos son obligatorios")
            return
        }

        viewModelScope.launch {
            uiState = AuthUiState.Loading
            val resultado = repository.registrar(
                Usuario(nombre = nombre, correo = correo, clave = clave, rol = rol),
                codigoInvitacion
            )
            uiState = if (resultado.isSuccess) {
                AuthUiState.Success(Usuario(0, nombre, correo, "", rol))
            } else {
                AuthUiState.Error(
                    resultado.exceptionOrNull()?.message ?: "No se pudo crear la cuenta."
                )
            }
        }
    }

    fun login(correo: String, clave: String) {
        if (clave.length < 6) {
            uiState = AuthUiState.Error("La contraseña debe tener mínimo 6 caracteres")
            return
        }
        if (correo.isBlank()) {
            uiState = AuthUiState.Error("El correo no puede estar vacío")
            return
        }

        viewModelScope.launch {
            uiState = AuthUiState.Loading
            val usuario = repository.login(correo, clave)
            uiState = if (usuario != null) {
                AuthUiState.Success(usuario)
            } else {
                AuthUiState.Error("Credenciales incorrectas")
            }
        }
    }

    fun resetState() {
        uiState = AuthUiState.Idle
    }

    fun cerrarSesion() {
        viewModelScope.launch {
            repository.cerrarSesion()
            uiState = AuthUiState.Idle
        }
    }
}
