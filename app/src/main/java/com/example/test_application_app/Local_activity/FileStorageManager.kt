package com.example.test_application_app.Local_activity

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import java.io.File
import java.io.FileOutputStream


class FileStorageManager(context: Context) {
    private val internalDir = context.filesDir

    fun saveTextFile(filename: String, content: String): Boolean {
        return try {
            val file = File(internalDir, filename)
            file.writeText(content)
            true
        } catch (e: Exception) {
            false
        }
    }

    fun readTextFile(filename: String): String? {
        return try {
            val file = File(internalDir, filename)
            if (file.exists()) file.readText() else null
        } catch (e: Exception) {
            null
        }
    }

    fun getFileList(): List<String> {
        return internalDir.list()?.toList() ?: emptyList()
    }

    fun deleteFile(filename: String): Boolean {
        return try {
            val file = File(internalDir, filename)
            file.delete()
        } catch (e: Exception) {
            false
        }
    }
}