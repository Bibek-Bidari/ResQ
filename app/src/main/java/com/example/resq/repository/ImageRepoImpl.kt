package com.example.resq.repository

import android.content.Context
import android.database.Cursor
import android.net.Uri
import android.os.Handler
import android.os.Looper
import android.provider.OpenableColumns
import com.cloudinary.Cloudinary
import com.cloudinary.utils.ObjectUtils
import java.io.InputStream
import java.util.concurrent.Executors

class ImageRepoImpl : ImageRepo {
    private val cloudinary = Cloudinary(
        mapOf(
            "cloud_name" to "kdalm1vo",
            "api_key" to "241514449481262",
            "api_secret" to "iPuEZoEsRHaECYIt5Prvyh-hs7s"
        )
    )

    override fun uploadImage(context: Context, imageUri: Uri, callback: (String?) -> Unit) {
        val executor = Executors.newSingleThreadExecutor()
        executor.execute {
            try {
                val inputStream: InputStream? = context.contentResolver.openInputStream(imageUri)
                if (inputStream == null) {
                    Handler(Looper.getMainLooper()).post { callback(null) }
                    return@execute
                }
                val rawName = getFileNameFromUri(context, imageUri)?.substringBeforeLast(".")
                    ?.replace(Regex("[^A-Za-z0-9_-]"), "_")
                    ?.takeIf { it.isNotBlank() }
                    ?: "resq_evidence"
                val uniquePublicId = "${rawName}_${System.currentTimeMillis()}"

                val response = inputStream.use { stream ->
                    cloudinary.uploader().upload(
                        stream,
                        ObjectUtils.asMap(
                            "folder", "resq_incidents",
                            "public_id", uniquePublicId,
                            "resource_type", "image"
                        )
                    )
                }

                var imageUrl = (response["secure_url"] ?: response["url"]) as String?
                imageUrl = imageUrl?.replace("http://", "https://")

                Handler(Looper.getMainLooper()).post {
                    callback(imageUrl)
                }
            } catch (e: Exception) {
                e.printStackTrace()
                Handler(Looper.getMainLooper()).post {
                    callback(null)
                }
            }
        }
    }

    override fun getFileNameFromUri(context: Context, imageUri: Uri): String? {
        var fileName: String? = null
        val cursor: Cursor? = context.contentResolver.query(imageUri, null, null, null, null)
        cursor?.use {
            if (it.moveToFirst()) {
                val nameIndex = it.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                if (nameIndex != -1) {
                    fileName = it.getString(nameIndex)
                }
            }
        }
        return fileName
    }
}
