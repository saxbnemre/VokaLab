package com.vokalab.app.util

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.util.Base64
import java.io.ByteArrayOutputStream
import kotlin.math.max
import kotlin.math.roundToInt

object ImageCompressionUtil {
    private const val DATA_URI_PREFIX = "data:image/jpeg;base64,"
    private const val MAX_DIMENSION_PX = 640
    private const val JPEG_QUALITY = 75

    fun uriToCompressedDataUri(context: Context, uri: Uri): Result<String> = runCatching {
        val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        context.contentResolver.openInputStream(uri)?.use { stream ->
            BitmapFactory.decodeStream(stream, null, bounds)
        } ?: error("Seçilen görsel açılamadı.")

        require(bounds.outWidth > 0 && bounds.outHeight > 0) {
            "Geçerli bir görsel okunamadı."
        }

        val sampleSize = calculateInSampleSize(bounds.outWidth, bounds.outHeight, MAX_DIMENSION_PX)
        val decodeOptions = BitmapFactory.Options().apply { inSampleSize = sampleSize }

        val decoded = context.contentResolver.openInputStream(uri)?.use { stream ->
            BitmapFactory.decodeStream(stream, null, decodeOptions)
        } ?: error("Görsel çözümlenemedi.")

        val scaled = scaleDownIfNeeded(decoded, MAX_DIMENSION_PX)
        val output = ByteArrayOutputStream()
        scaled.compress(Bitmap.CompressFormat.JPEG, JPEG_QUALITY, output)

        if (scaled !== decoded) {
            scaled.recycle()
        }
        decoded.recycle()

        val encoded = Base64.encodeToString(output.toByteArray(), Base64.NO_WRAP)
        "$DATA_URI_PREFIX$encoded"
    }

    fun decodeDataUriToBytes(source: String): ByteArray? {
        if (!source.startsWith("data:image")) return null
        val commaIndex = source.indexOf(',')
        if (commaIndex == -1) return null
        val base64Part = source.substring(commaIndex + 1)
        return runCatching { Base64.decode(base64Part, Base64.DEFAULT) }.getOrNull()
    }

    private fun calculateInSampleSize(width: Int, height: Int, maxDim: Int): Int {
        var sample = 1
        var currentMax = max(width, height)
        while (currentMax / 2 >= maxDim) {
            sample *= 2
            currentMax /= 2
        }
        return sample
    }

    private fun scaleDownIfNeeded(bitmap: Bitmap, maxDim: Int): Bitmap {
        val largest = max(bitmap.width, bitmap.height)
        if (largest <= maxDim) return bitmap
        val ratio = maxDim.toFloat() / largest.toFloat()
        val targetWidth = (bitmap.width * ratio).roundToInt().coerceAtLeast(1)
        val targetHeight = (bitmap.height * ratio).roundToInt().coerceAtLeast(1)
        return Bitmap.createScaledBitmap(bitmap, targetWidth, targetHeight, true)
    }
}
