package com.example.ui.components

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.util.Log
import android.util.LruCache
import androidx.compose.foundation.Image
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.InputStream

object LocalImageBitmapCache {
    private val lru = LruCache<String, ImageBitmap>(48)

    private fun key(uriString: String, maxDimensionPx: Int): String = "$uriString@$maxDimensionPx"

    fun get(uriString: String, maxDimensionPx: Int): ImageBitmap? {
        if (uriString.isBlank()) return null
        return lru.get(key(uriString, maxDimensionPx))
    }

    fun put(uriString: String, maxDimensionPx: Int, bitmap: ImageBitmap) {
        if (uriString.isBlank()) return
        lru.put(key(uriString, maxDimensionPx), bitmap)
    }

    fun putBitmap(uriString: String, maxDimensionPx: Int, bitmap: Bitmap) {
        if (uriString.isBlank() || bitmap.isRecycled) return
        lru.put(key(uriString, maxDimensionPx), bitmap.asImageBitmap())
    }

    fun removeByUri(uriString: String) {
        if (uriString.isBlank()) return
        val prefix = "$uriString@"
        lru.snapshot().keys
            .filter { it.startsWith(prefix) }
            .forEach { lru.remove(it) }
    }
}

@Composable
fun LocalUriImage(
    uriString: String,
    contentDescription: String?,
    modifier: Modifier = Modifier,
    contentScale: ContentScale = ContentScale.Crop,
    maxDimensionPx: Int = 512
) {
    val context = LocalContext.current
    val imageBitmap by produceState<ImageBitmap?>(
        initialValue = LocalImageBitmapCache.get(uriString, maxDimensionPx),
        key1 = uriString,
        key2 = maxDimensionPx
    ) {
        val hit = LocalImageBitmapCache.get(uriString, maxDimensionPx)
        if (hit != null) {
            value = hit
            return@produceState
        }
        value = null
        val loaded = withContext(Dispatchers.IO) {
            decodeUriBitmap(context.applicationContext, uriString, maxDimensionPx)
                ?.asImageBitmap()
        }
        if (loaded != null) {
            LocalImageBitmapCache.put(uriString, maxDimensionPx, loaded)
            value = loaded
        } else {
            Log.w("LocalUriImage", "Failed to decode bitmap for uri=$uriString")
        }
    }

    imageBitmap?.let { bmp ->
        Image(
            bitmap = bmp,
            contentDescription = contentDescription,
            contentScale = contentScale,
            modifier = modifier
        )
    }
}

private fun decodeUriBitmap(
    context: Context,
    rawUri: String,
    maxDimensionPx: Int
): Bitmap? {
    val trimmed = rawUri.trim()
    if (trimmed.isEmpty()) return null

    // Fast path for local files (no stream reset / scheme quirks)
    val localFile: File? = when {
        trimmed.startsWith("/") -> File(trimmed)
        trimmed.startsWith("file:") -> Uri.parse(trimmed).path?.let(::File)
        !trimmed.contains("://") -> File(trimmed)
        else -> null
    }
    if (localFile != null) {
        if (!localFile.exists() || !localFile.isFile || localFile.length() == 0L) {
            Log.w("LocalUriImage", "Local image file missing or empty: ${localFile.absolutePath}")
            return null
        }
        return runCatching {
            val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
            BitmapFactory.decodeFile(localFile.absolutePath, bounds)
            if (bounds.outWidth <= 0 || bounds.outHeight <= 0) return@runCatching null

            var sample = 1
            while (bounds.outWidth / sample > maxDimensionPx || bounds.outHeight / sample > maxDimensionPx) {
                sample *= 2
            }
            val opts = BitmapFactory.Options().apply {
                inSampleSize = sample
                inPreferredConfig = Bitmap.Config.ARGB_8888
            }
            BitmapFactory.decodeFile(localFile.absolutePath, opts)
        }.onFailure { err ->
            Log.e("LocalUriImage", "decodeFile failed for ${localFile.absolutePath}", err)
        }.getOrNull()
    }

    return runCatching {
        val parsed = Uri.parse(trimmed)
        fun openStream(): InputStream? = context.contentResolver.openInputStream(parsed)

        val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        openStream()?.use { BitmapFactory.decodeStream(it, null, bounds) } ?: return null
        if (bounds.outWidth <= 0 || bounds.outHeight <= 0) return null

        var sample = 1
        while (bounds.outWidth / sample > maxDimensionPx || bounds.outHeight / sample > maxDimensionPx) {
            sample *= 2
        }
        val opts = BitmapFactory.Options().apply {
            inSampleSize = sample
            inPreferredConfig = Bitmap.Config.ARGB_8888
        }
        openStream()?.use { BitmapFactory.decodeStream(it, null, opts) }
    }.onFailure { err ->
        Log.e("LocalUriImage", "decodeUriBitmap failed for $trimmed", err)
    }.getOrNull()
}
