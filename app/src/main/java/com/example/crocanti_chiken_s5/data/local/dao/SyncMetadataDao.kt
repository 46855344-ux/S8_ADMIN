package com.example.crocanti_chiken_s5.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.crocanti_chiken_s5.data.local.entities.SyncMetadataEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface SyncMetadataDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun guardar(metadata: SyncMetadataEntity)

    @Query("SELECT * FROM sync_metadata WHERE tabla = :tabla LIMIT 1")
    suspend fun obtenerPorTabla(tabla: String): SyncMetadataEntity?

    @Query("SELECT * FROM sync_metadata")
    fun obtenerTodasFlow(): Flow<List<SyncMetadataEntity>>

    @Query("UPDATE sync_metadata SET ultimaSyncTimestamp = :timestamp, estadoSyncGlobal = :estado WHERE tabla = :tabla")
    suspend fun actualizarSyncTimestamp(tabla: String, timestamp: Long, estado: String)
}
