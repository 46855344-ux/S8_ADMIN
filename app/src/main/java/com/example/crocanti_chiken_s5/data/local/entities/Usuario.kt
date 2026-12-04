package com.example.crocanti_chiken_s5.data.local.entities

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "usuarios")
data class Usuario(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val nombre: String,
    val correo: String,
    // Hash PBKDF2 de la contraseña local. Nunca se guarda la clave en claro.
    val clave: String,
    val rol: String,  // "administrador"
    val idRemoto: Int? = null
)
