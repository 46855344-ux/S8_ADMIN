package com.example.crocanti_chiken_s5.data.repository

import com.example.crocanti_chiken_s5.data.local.dao.UsuarioDao
import com.example.crocanti_chiken_s5.data.local.entities.Usuario
import com.example.crocanti_chiken_s5.data.local.session.SessionManager
import com.example.crocanti_chiken_s5.data.remote.api.ApiService
import com.example.crocanti_chiken_s5.data.remote.dto.LoginRequestDto
import kotlinx.coroutines.flow.Flow

class AuthRepository(
    private val usuarioDao: UsuarioDao,
    private val sessionManager: SessionManager? = null,
    private val apiService: ApiService? = null
) {

    val usuarioCorreoFlow: Flow<String?>? = sessionManager?.usuarioCorreoFlow
    val usuarioRolFlow: Flow<String?>? = sessionManager?.usuarioRolFlow

    suspend fun registrar(usuario: Usuario) {
        usuarioDao.registrar(usuario)
        sessionManager?.guardarSesion(usuario.correo, usuario.nombre, usuario.rol)
    }

    suspend fun login(correo: String, clave: String): Usuario? {
        // Intentar autenticación remota primero si apiService está disponible
        if (apiService != null) {
            try {
                val response = apiService.login(LoginRequestDto(correo, clave))
                if (response.isSuccessful && response.body() != null) {
                    val body = response.body()!!
                    val usuarioRemoto = Usuario(
                        id = body.id,
                        nombre = body.nombre,
                        correo = body.correo,
                        clave = clave,
                        rol = body.rol
                    )
                    usuarioDao.registrar(usuarioRemoto)
                    sessionManager?.guardarSesion(usuarioRemoto.correo, usuarioRemoto.nombre, usuarioRemoto.rol)
                    return usuarioRemoto
                }
            } catch (_: Exception) {
                // Si falla red, fallback a login local en Room
            }
        }

        val usuarioLocal = usuarioDao.login(correo, clave)
        if (usuarioLocal != null) {
            sessionManager?.guardarSesion(usuarioLocal.correo, usuarioLocal.nombre, usuarioLocal.rol)
        }
        return usuarioLocal
    }

    suspend fun cerrarSesion() {
        sessionManager?.cerrarSesion()
    }
}
