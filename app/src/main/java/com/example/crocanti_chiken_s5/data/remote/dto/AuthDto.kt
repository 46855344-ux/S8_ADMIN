package com.example.crocanti_chiken_s5.data.remote.dto

data class LoginRequestDto(
    val correo: String,
    val clave: String
)

data class LoginResponseDto(
    val token: String,
    val id: Int,
    val nombre: String,
    val correo: String,
    val rol: String
)

data class RegisterRequestDto(
    val nombre: String,
    val correo: String,
    val clave: String,
    val rol: String,
    val codigoInvitacion: String? = null
)

data class RegisterResponseDto(
    val token: String,
    val id: Int,
    val nombre: String,
    val correo: String,
    val rol: String
)
