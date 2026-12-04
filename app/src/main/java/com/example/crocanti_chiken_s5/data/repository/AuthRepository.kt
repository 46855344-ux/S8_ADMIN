package com.example.crocanti_chiken_s5.data.repository

import com.example.crocanti_chiken_s5.data.local.dao.UsuarioDao
import com.example.crocanti_chiken_s5.data.local.entities.Usuario
import com.example.crocanti_chiken_s5.data.local.session.SesionUsuario
import com.example.crocanti_chiken_s5.data.local.session.SessionManager
import com.example.crocanti_chiken_s5.data.remote.TokenStore
import com.example.crocanti_chiken_s5.data.remote.api.ApiService
import com.example.crocanti_chiken_s5.data.remote.dto.LoginRequestDto
import com.example.crocanti_chiken_s5.data.remote.dto.RegisterRequestDto
import com.example.crocanti_chiken_s5.util.ClaveUtil
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.withContext

class AuthRepository(
    private val usuarioDao: UsuarioDao,
    private val sessionManager: SessionManager? = null,
    private val apiService: ApiService? = null
) {

    val usuarioCorreoFlow: Flow<String?>? = sessionManager?.usuarioCorreoFlow
    val usuarioRolFlow: Flow<String?>? = sessionManager?.usuarioRolFlow
    val usuarioSesionFlow: Flow<SesionUsuario?>? = sessionManager?.usuarioSesionFlow

    suspend fun registrar(usuario: Usuario, codigoInvitacion: String? = null): Result<Unit> {
        val clavePlana = usuario.clave

        // En Room solo se guarda el hash; el backend recibe la clave una vez.
        val hashLocal = withContext(Dispatchers.Default) { ClaveUtil.hashear(clavePlana) }
        usuarioDao.registrar(usuario.copy(clave = hashLocal))
        val guardado = usuarioDao.obtenerPorCorreo(usuario.correo)

        if (apiService == null) {
            sessionManager?.guardarSesion(usuario.correo, usuario.nombre, usuario.rol, "")
            return Result.success(Unit)
        }

        return try {
            val response = apiService.registrarUsuario(
                RegisterRequestDto(
                    nombre = usuario.nombre,
                    correo = usuario.correo,
                    clave = clavePlana,
                    rol = usuario.rol,
                    codigoInvitacion = codigoInvitacion
                )
            )
            if (!response.isSuccessful) {
                // El alta de staff exige validación remota (código de invitación).
                // Si el servidor la rechaza, no dejamos un usuario local huérfano.
                usuarioDao.eliminarPorCorreo(usuario.correo)
                sessionManager?.cerrarSesion()
                return Result.failure(
                    Exception(
                        when (response.code()) {
                            409 -> "Ya existe una cuenta con ese correo."
                            403 -> "El código de invitación no es válido."
                            else -> "No se pudo registrar la cuenta (código ${response.code()})."
                        }
                    )
                )
            }

            val body = response.body()
            if (body?.id != null && body.id > 0 && guardado != null) {
                usuarioDao.actualizarIdRemoto(guardado.id, body.id)
            }
            sessionManager?.guardarSesion(
                usuario.correo,
                usuario.nombre,
                usuario.rol,
                body?.token.orEmpty()
            )
            Result.success(Unit)
        } catch (_: Exception) {
            // Sin red: el alta local queda guardada y se replica al reconectar.
            sessionManager?.guardarSesion(usuario.correo, usuario.nombre, usuario.rol, "")
            Result.success(Unit)
        }
    }

    /**
     * Login remoto primero. Si no hay red, se valida el hash local de un
     * usuario que ya inició sesión antes en este dispositivo.
     */
    suspend fun login(correo: String, clave: String): Usuario? {
        if (apiService != null) {
            try {
                val response = apiService.login(LoginRequestDto(correo, clave))
                if (response.isSuccessful && response.body() != null) {
                    val body = response.body()!!
                    val local = usuarioDao.obtenerPorCorreo(body.correo)
                    val hashLocal = withContext(Dispatchers.Default) { ClaveUtil.hashear(clave) }
                    val usuarioRemoto = Usuario(
                        id = local?.id ?: 0,
                        nombre = body.nombre,
                        correo = body.correo,
                        clave = hashLocal,
                        rol = body.rol,
                        idRemoto = body.id
                    )
                    usuarioDao.registrar(usuarioRemoto)
                    sessionManager?.guardarSesion(
                        usuarioRemoto.correo,
                        usuarioRemoto.nombre,
                        usuarioRemoto.rol,
                        body.token
                    )
                    return usuarioRemoto
                }
                if (response.code() == 401 || response.code() == 403) {
                    return null
                }
            } catch (_: Exception) {
                // Sin red: se intenta el acceso offline con el hash local.
            }
        }

        var usuarioLocal = usuarioDao.obtenerPorCorreo(correo) ?: return null
        val claveValida = withContext(Dispatchers.Default) {
            ClaveUtil.verificar(clave, usuarioLocal.clave)
        }
        if (!claveValida) return null

        // Usuario creado sin conexión: todavía no existe en Neon. Aprovechamos
        // la clave recién escrita para replicarlo y obtener su token.
        if (usuarioLocal.idRemoto == null && apiService != null) {
            val remoto = registrarEnRemoto(usuarioLocal, null, clave)
            if (remoto.idRemoto != null) {
                usuarioDao.actualizarIdRemoto(usuarioLocal.id, remoto.idRemoto)
                usuarioLocal = usuarioLocal.copy(idRemoto = remoto.idRemoto)
            }
            sessionManager?.guardarSesion(
                usuarioLocal.correo,
                usuarioLocal.nombre,
                usuarioLocal.rol,
                remoto.token?.takeIf { it.isNotBlank() }
                    ?: sessionManager.obtenerToken().orEmpty()
            )
            return usuarioLocal
        }

        // Migración transparente de instalaciones antiguas con texto plano.
        if (!ClaveUtil.esHash(usuarioLocal.clave)) {
            val hashLocal = withContext(Dispatchers.Default) { ClaveUtil.hashear(clave) }
            usuarioLocal = usuarioLocal.copy(clave = hashLocal)
            usuarioDao.registrar(usuarioLocal)
        }

        sessionManager?.guardarSesion(
            usuarioLocal.correo,
            usuarioLocal.nombre,
            usuarioLocal.rol,
            sessionManager.obtenerToken().orEmpty()
        )
        return usuarioLocal
    }

    /**
     * Restaura el JWT persistido sin reenviar contraseñas. Si el token
     * expiró, el usuario debe volver a iniciar sesión.
     */
    suspend fun asegurarToken(): Boolean {
        if (TokenStore.hayToken()) return true
        val guardado = sessionManager?.obtenerToken()?.takeIf { it.isNotBlank() } ?: return false
        TokenStore.actualizar(guardado)
        return true
    }

    private suspend fun registrarEnRemoto(
        usuario: Usuario,
        codigoInvitacion: String?,
        clavePlana: String
    ): RegistroRemoto {
        if (apiService == null) return RegistroRemoto(null, null)
        return try {
            val response = apiService.registrarUsuario(
                RegisterRequestDto(
                    nombre = usuario.nombre,
                    correo = usuario.correo,
                    clave = clavePlana,
                    rol = usuario.rol,
                    codigoInvitacion = codigoInvitacion
                )
            )
            if (response.isSuccessful) {
                val body = response.body()
                RegistroRemoto(
                    body?.id?.takeIf { it > 0 },
                    body?.token?.takeIf { it.isNotBlank() }
                )
            } else {
                RegistroRemoto(null, null)
            }
        } catch (_: Exception) {
            RegistroRemoto(null, null)
        }
    }

    suspend fun cerrarSesion() {
        sessionManager?.cerrarSesion()
    }

    private data class RegistroRemoto(
        val idRemoto: Int?,
        val token: String?
    )
}
