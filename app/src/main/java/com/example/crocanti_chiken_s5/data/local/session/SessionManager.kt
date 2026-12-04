package com.example.crocanti_chiken_s5.data.local.session

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.crocanti_chiken_s5.data.remote.TokenStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "crocanti_session")

data class SesionUsuario(
    val nombre: String,
    val correo: String,
    val rol: String
)

class SessionManager(private val context: Context) {

    companion object {
        private val KEY_CORREO = stringPreferencesKey("user_correo")
        private val KEY_NOMBRE = stringPreferencesKey("user_nombre")
        private val KEY_ROL = stringPreferencesKey("user_rol")
        private val KEY_TOKEN = stringPreferencesKey("user_token")
    }

    val usuarioCorreoFlow: Flow<String?> = context.dataStore.data.map { preferences ->
        preferences[KEY_CORREO]
    }

    val usuarioRolFlow: Flow<String?> = context.dataStore.data.map { preferences ->
        preferences[KEY_ROL]
    }

    val usuarioTokenFlow: Flow<String?> = context.dataStore.data.map { preferences ->
        preferences[KEY_TOKEN]
    }

    /**
     * Sesión completa persistida. Se usa para reconstruir el usuario actual
     * cuando Android recrea la actividad (rotación, cambio de ventana o
     * muerte del proceso). Sin esto, la pantalla HOME se queda sin contenido
     * y se ve en blanco al volver desde una pantalla secundaria.
     */
    val usuarioSesionFlow: Flow<SesionUsuario?> = context.dataStore.data.map { preferences ->
        val correo = preferences[KEY_CORREO]
        val rol = preferences[KEY_ROL]
        if (correo.isNullOrBlank() || rol.isNullOrBlank()) {
            null
        } else {
            SesionUsuario(
                nombre = preferences[KEY_NOMBRE]?.takeIf { it.isNotBlank() } ?: correo,
                correo = correo,
                rol = rol
            )
        }
    }

    suspend fun obtenerCorreo(): String? = usuarioCorreoFlow.first()

    suspend fun obtenerRol(): String? = usuarioRolFlow.first()

    suspend fun obtenerToken(): String? =
        usuarioTokenFlow.first()?.takeIf { it.isNotBlank() }

    suspend fun guardarSesion(correo: String, nombre: String, rol: String, token: String = "") {
        context.dataStore.edit { preferences ->
            preferences[KEY_CORREO] = correo
            preferences[KEY_NOMBRE] = nombre
            preferences[KEY_ROL] = rol
            preferences[KEY_TOKEN] = token
        }
        TokenStore.actualizar(token)
    }

    suspend fun cerrarSesion() {
        context.dataStore.edit { preferences ->
            preferences.clear()
        }
        TokenStore.limpiar()
    }
}
