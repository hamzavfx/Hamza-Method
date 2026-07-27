package com.hamzamethod.video.storage

import android.content.ContentValues
import android.content.Context
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import java.io.File
import java.io.FileInputStream
import java.io.OutputStream

object MediaStoreSaver {

    const val HAMZA_METHOD_FOLDER = "Movies/Hamza Method"

    /**
     * Saves the processed temp file into public MediaStore Movies/Hamza Method directory.
     * Compatible with Android 10 (API 29) up to Android 15 (API 35).
     */
    fun saveToHamzaMethodGallery(context: Context, sourceFile: File, outputTitle: String): String? {
        val contentResolver = context.contentResolver
        val contentValues = ContentValues().apply {
            put(MediaStore.Video.Media.DISPLAY_NAME, "$outputTitle.mp4")
            put(MediaStore.Video.Media.MIME_TYPE, "video/mp4")
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                put(MediaStore.Video.Media.RELATIVE_PATH, HAMZA_METHOD_FOLDER)
                put(MediaStore.Video.Media.IS_PENDING, 1)
            }
        }

        val collection = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            MediaStore.Video.Media.getContentUri(MediaStore.VOLUME_EXTERNAL_PRIMARY)
        } else {
            MediaStore.Video.Media.EXTERNAL_CONTENT_URI
        }

        val itemUri = contentResolver.insert(collection, contentValues) ?: return null

        try {
            contentResolver.openOutputStream(itemUri)?.use { outStream ->
                FileInputStream(sourceFile).use { inStream ->
                    inStream.copyTo(outStream)
                }
            }

            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                contentValues.clear()
                contentValues.put(MediaStore.Video.Media.IS_PENDING, 0)
                contentResolver.update(itemUri, contentValues, null, null)
            }
            return itemUri.toString()
        } catch (e: Exception) {
            e.printStackTrace()
            contentResolver.delete(itemUri, null, null)
            return null
        }
    }
}