package com.example.crocanti_chiken_s5.data.local.dao

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Upsert
import com.example.crocanti_chiken_s5.data.local.entities.Usuario

@Dao
interface UsuarioDao {
    @Upsert
    suspend fun registrar(usuario: Usuario)

    @Query("SELECT * FROM usuarios WHERE lower(correo) = lower(:correo) LIMIT 1")
    suspend fun obtenerPorCorreo(correo: String): Usuario?

    @Query("UPDATE usuarios SET idRemoto = :idRemoto WHERE id = :id")
    suspend fun actualizarIdRemoto(id: Int, idRemoto: Int)

    @Query("DELETE FROM usuarios WHERE lower(correo) = lower(:correo)")
    suspend fun eliminarPorCorreo(correo: String)
}
