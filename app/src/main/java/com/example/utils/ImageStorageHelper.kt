package com.example.utils

import android.content.Context
import android.graphics.Bitmap
import android.net.Uri
import java.io.File
import java.io.FileOutputStream
import java.io.InputStream

object ImageStorageHelper {

    /**
     * Sauvegarde un Bitmap (provenant de la caméra) dans le stockage interne de l'application
     * et retourne un URI persistant sous forme de chaîne de caractères.
     */
    fun saveBitmapToInternalStorage(context: Context, bitmap: Bitmap, prefix: String = "photo"): String? {
        return try {
            val directory = File(context.filesDir, "dogdate_media").apply {
                if (!exists()) mkdirs()
            }
            val fileName = "${prefix}_${System.currentTimeMillis()}_${(1000..9999).random()}.jpg"
            val file = File(directory, fileName)
            FileOutputStream(file).use { out ->
                bitmap.compress(Bitmap.CompressFormat.JPEG, 90, out)
            }
            Uri.fromFile(file).toString()
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }

    /**
     * Copie un Uri de la galerie (Photo Picker) vers le stockage local de l'application
     * afin de garantir une persistance permanente sans perte de permissions de sécurité.
     */
    fun copyUriToInternalStorage(context: Context, sourceUri: Uri, prefix: String = "gallery"): String? {
        return try {
            val directory = File(context.filesDir, "dogdate_media").apply {
                if (!exists()) mkdirs()
            }
            val fileName = "${prefix}_${System.currentTimeMillis()}_${(1000..9999).random()}.jpg"
            val file = File(directory, fileName)

            context.contentResolver.openInputStream(sourceUri)?.use { input: InputStream ->
                FileOutputStream(file).use { output ->
                    input.copyTo(output)
                }
            }
            Uri.fromFile(file).toString()
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }
}
