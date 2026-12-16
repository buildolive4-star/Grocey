package com.example.data.remote

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.util.Base64
import com.example.BuildConfig
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.FormBody
import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONObject
import java.io.ByteArrayOutputStream
import java.util.concurrent.TimeUnit

object ImgBbUploader {

    private val client: OkHttpClient by lazy {
        OkHttpClient.Builder()
            .connectTimeout(25, TimeUnit.SECONDS)
            .readTimeout(35, TimeUnit.SECONDS)
            .writeTimeout(35, TimeUnit.SECONDS)
            .build()
    }

    fun isConfigured(): Boolean {
        val key = BuildConfig.IMGBB_API_KEY.trim()
        return key.isNotEmpty() && key != "MY_IMGBB_API_KEY"
    }

    suspend fun uploadProductImage(
        context: Context,
        imageUri: Uri
    ): Result<String> = withContext(Dispatchers.IO) {
        val apiKey = BuildConfig.IMGBB_API_KEY.trim()
        if (apiKey.isEmpty() || apiKey == "MY_IMGBB_API_KEY") {
            return@withContext Result.failure(
                IllegalStateException("IMGBB_API_KEY is not configured. Add it in Secrets and rebuild Admin APK.")
            )
        }

        try {
            val bytes = readAndCompressImage(context, imageUri)
                ?: return@withContext Result.failure(IllegalArgumentException("Could not read selected image."))

            val encoded = Base64.encodeToString(bytes, Base64.NO_WRAP)
            val formBody = FormBody.Builder()
                .add("key", apiKey)
                .add("image", encoded)
                .build()

            val request = Request.Builder()
                .url("https://api.imgbb.com/1/upload")
                .post(formBody)
                .build()

            client.newCall(request).execute().use { response ->
                val bodyStr = response.body?.string().orEmpty()
                if (!response.isSuccessful) {
                    return@withContext Result.failure(
                        IllegalStateException("ImgBB upload failed (HTTP ${response.code}).")
                    )
                }
                val json = JSONObject(bodyStr)
                if (!json.optBoolean("success", false)) {
                    val errMsg = json.optJSONObject("error")?.optString("message")
                        ?: "ImgBB rejected the image."
                    return@withContext Result.failure(IllegalStateException(errMsg))
                }
                val dataObj = json.getJSONObject("data")
                val url = dataObj.optString("display_url").ifBlank { dataObj.optString("url") }
                if (url.isBlank()) {
                    return@withContext Result.failure(IllegalStateException("ImgBB did not return an image URL."))
                }
                Result.success(url)
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    private fun readAndCompressImage(context: Context, uri: Uri): ByteArray? {
        val original = context.contentResolver.openInputStream(uri)?.use { stream ->
            BitmapFactory.decodeStream(stream)
        } ?: return null

        val maxSide = 1024
        val width = original.width
        val height = original.height
        val scaled = if (width > maxSide || height > maxSide) {
            val scale = maxSide.toFloat() / maxOf(width, height).toFloat()
            val newW = (width * scale).toInt().coerceAtLeast(1)
            val newH = (height * scale).toInt().coerceAtLeast(1)
            Bitmap.createScaledBitmap(original, newW, newH, true).also {
                if (it != original) original.recycle()
            }
        } else {
            original
        }

        val out = ByteArrayOutputStream()
        scaled.compress(Bitmap.CompressFormat.JPEG, 82, out)
        scaled.recycle()
        return out.toByteArray()
    }
}
