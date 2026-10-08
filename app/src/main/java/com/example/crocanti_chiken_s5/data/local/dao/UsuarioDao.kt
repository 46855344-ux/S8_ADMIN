package com.example.crocanti_chiken_s5.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import com.example.crocanti_chiken_s5.data.local.entities.Usuario

@Dao
interface UsuarioDao {
    @Insert
    suspend fun registrar(usuario: Usuario)

    @Query("SELECT * FROM usuarios WHERE correo=:correo AND clave=:clave LIMIT 1")
    suspend fun login(correo: String, clave: String): Usuario?
}
