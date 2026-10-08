package com.example.crocanti_chiken_s5.util

import android.content.Context
import android.net.Uri
import java.io.File
import java.io.FileOutputStream
import java.io.InputStream
import java.util.UUID

object ImageUtils {
    /**
     * Copia una imagen desde una URI temporal (ej. Galería / Photo Picker)
     * al almacenamiento interno privado de la aplicación para persistencia permanente.
     */
    fun guardarImagenInterna(context: Context, uri: Uri): String? {
        return try {
            val contentResolver = context.contentResolver
            val inputStream: InputStream? = contentResolver.openInputStream(uri)
            if (inputStream == null) return null

            val directory = File(context.filesDir, "imagenes_productos")
            if (!directory.exists()) {
                directory.mkdirs()
            }

            val fileName = "prod_${UUID.randomUUID()}.jpg"
            val file = File(directory, fileName)

            FileOutputStream(file).use { outputStream ->
                inputStream.copyTo(outputStream)
            }
            inputStream.close()

            file.absolutePath
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }
}
