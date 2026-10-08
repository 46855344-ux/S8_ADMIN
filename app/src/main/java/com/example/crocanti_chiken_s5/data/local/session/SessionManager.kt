package com.example.crocanti_chiken_s5.data.local.session

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "crocanti_session")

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

    suspend fun guardarSesion(correo: String, nombre: String, rol: String, token: String = "") {
        context.dataStore.edit { preferences ->
            preferences[KEY_CORREO] = correo
            preferences[KEY_NOMBRE] = nombre
            preferences[KEY_ROL] = rol
            preferences[KEY_TOKEN] = token
        }
    }

    suspend fun cerrarSesion() {
        context.dataStore.edit { preferences ->
            preferences.clear()
        }
    }
}
