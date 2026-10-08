package com.example.crocanti_chiken_s5.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.example.crocanti_chiken_s5.data.local.dao.OperacionPendienteDao
import com.example.crocanti_chiken_s5.data.local.dao.ProductoDao
import com.example.crocanti_chiken_s5.data.local.dao.PromocionDao
import com.example.crocanti_chiken_s5.data.local.dao.SyncMetadataDao
import com.example.crocanti_chiken_s5.data.local.dao.UsuarioDao
import com.example.crocanti_chiken_s5.data.local.entities.OperacionPendienteEntity
import com.example.crocanti_chiken_s5.data.local.entities.Producto
import com.example.crocanti_chiken_s5.data.local.entities.Promocion
import com.example.crocanti_chiken_s5.data.local.entities.SyncMetadataEntity
import com.example.crocanti_chiken_s5.data.local.entities.Usuario

@Database(
    entities = [
        Usuario::class,
        Producto::class,
        Promocion::class,
        OperacionPendienteEntity::class,
        SyncMetadataEntity::class
    ],
    version = 3,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun usuarioDao(): UsuarioDao
    abstract fun productoDao(): ProductoDao
    abstract fun promocionDao(): PromocionDao
    abstract fun operacionPendienteDao(): OperacionPendienteDao
    abstract fun syncMetadataDao(): SyncMetadataDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getDB(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "crocanti_admin_db"
                )
                    .fallbackToDestructiveMigration(true)
                    .build()
                INSTANCE = instance
                instance
            }
        }
    }
}
