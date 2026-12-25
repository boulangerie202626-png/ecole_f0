package com.example.data.local

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.ImageDecoder
import android.net.Uri
import android.os.Build
import android.util.Log
import java.io.File
import java.io.FileInputStream
import java.io.FileOutputStream
import java.util.UUID

/**
 * Shared single-pass image importer that copies any content/file URI to a temporary cache file
 * once (avoiding one-shot stream failures), decodes via ImageDecoder (API 28+) or BitmapFactory,
 * renders onto an opaque ARGB_8888 bitmap, and saves a verified JPEG into app-private storage.
 */
internal object PickedPhotoFileImporter {
    private const val TAG = "PickedPhotoImporter"

    fun importAsJpeg(
        context: Context,
        sourceUri: Uri,
        directoryName: String,
        filePrefix: String,
        maxDimensionPx: Int,
        jpegQuality: Int = 90
    ): String? {
        val tempFile = copyUriToTempFile(context, sourceUri) ?: run {
            Log.e(TAG, "Unable to read bytes from picked URI: $sourceUri")
            return null
        }

        var decoded: Bitmap? = null
        var normalized: Bitmap? = null
        return try {
            decoded = decodeFromLocalFile(tempFile, maxDimensionPx) ?: run {
                Log.e(TAG, "Unable to decode temp image file (${tempFile.length()} bytes) from $sourceUri")
                return null
            }
            normalized = normalizeOpaqueArgb(decoded)

            val dir = File(context.filesDir, directoryName).apply { mkdirs() }
            val targetFile = File(dir, "${filePrefix}_${UUID.randomUUID()}.jpg")
            val compressed = FileOutputStream(targetFile).use { out ->
                val ok = normalized.compress(Bitmap.CompressFormat.JPEG, jpegQuality, out)
                out.flush()
                ok
            }
            if (!compressed || !targetFile.exists() || targetFile.length() == 0L) {
                Log.e(TAG, "Failed writing JPEG to ${targetFile.absolutePath}")
                targetFile.delete()
                return null
            }
            Uri.fromFile(targetFile).toString()
        } catch (err: Exception) {
            Log.e(TAG, "Error importing picked photo from $sourceUri", err)
            null
        } finally {
            if (normalized != null && normalized !== decoded && !normalized.isRecycled) {
                normalized.recycle()
            }
            if (decoded != null && !decoded.isRecycled) {
                decoded.recycle()
            }
            runCatching { tempFile.delete() }
        }
    }

    private fun copyUriToTempFile(context: Context, uri: Uri): File? {
        val cacheDir = File(context.cacheDir, "picked_photo_tmp").apply { mkdirs() }
        val tempFile = File(cacheDir, "import_${UUID.randomUUID()}.bin")

        // Strategy 1: direct local file path if scheme is file:// or raw path
        val directPath = when (uri.scheme) {
            "file" -> uri.path
            null -> uri.toString().takeIf { it.startsWith("/") }
            else -> null
        }
        if (directPath != null) {
            val src = File(directPath)
            if (src.exists() && src.isFile && src.length() > 0L) {
                val copied = runCatching {
                    src.inputStream().use { input ->
                        FileOutputStream(tempFile).use { output ->
                            input.copyTo(output)
                            output.flush()
                        }
                    }
                    tempFile.exists() && tempFile.length() > 0L
                }.getOrDefault(false)
                if (copied) return tempFile
            }
        }

        // Strategy 2: ContentResolver.openInputStream (single read)
        val fromStream = runCatching {
            val input = context.contentResolver.openInputStream(uri) ?: return@runCatching false
            input.use { stream ->
                FileOutputStream(tempFile).use { output ->
                    stream.copyTo(output)
                    output.flush()
                }
            }
            tempFile.exists() && tempFile.length() > 0L
        }.onFailure { err ->
            Log.w(TAG, "openInputStream failed for $uri", err)
        }.getOrDefault(false)
        if (fromStream) return tempFile

        // Strategy 3: ContentResolver.openFileDescriptor fallback
        val fromPfd = runCatching {
            val pfd = context.contentResolver.openFileDescriptor(uri, "r") ?: return@runCatching false
            pfd.use { descriptor ->
                FileInputStream(descriptor.fileDescriptor).use { input ->
                    FileOutputStream(tempFile).use { output ->
                        input.copyTo(output)
                        output.flush()
                    }
                }
            }
            tempFile.exists() && tempFile.length() > 0L
        }.onFailure { err ->
            Log.e(TAG, "openFileDescriptor failed for $uri", err)
        }.getOrDefault(false)
        if (fromPfd) return tempFile

        runCatching { tempFile.delete() }
        return null
    }

    private fun decodeFromLocalFile(file: File, maxDimensionPx: Int): Bitmap? {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            val fromDecoder = runCatching {
                val source = ImageDecoder.createSource(file)
                ImageDecoder.decodeBitmap(source) { decoder, info, _ ->
                    decoder.allocator = ImageDecoder.ALLOCATOR_SOFTWARE
                    decoder.isMutableRequired = false
                    val width = info.size.width
                    val height = info.size.height
                    if (width > maxDimensionPx || height > maxDimensionPx) {
                        val scale = maxDimensionPx.toFloat() / maxOf(width, height).toFloat()
                        decoder.setTargetSize(
                            (width * scale).toInt().coerceAtLeast(1),
                            (height * scale).toInt().coerceAtLeast(1)
                        )
                    }
                }
            }.onFailure { err ->
                Log.w(TAG, "ImageDecoder.createSource(file) failed, trying BitmapFactory", err)
            }.getOrNull()
            if (fromDecoder != null) return fromDecoder
        }

        return runCatching {
            val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
            BitmapFactory.decodeFile(file.absolutePath, bounds)
            if (bounds.outWidth <= 0 || bounds.outHeight <= 0) return@runCatching null

            var sampleSize = 1
            while (bounds.outWidth / sampleSize > maxDimensionPx * 2 ||
                bounds.outHeight / sampleSize > maxDimensionPx * 2
            ) {
                sampleSize *= 2
            }
            val opts = BitmapFactory.Options().apply {
                inSampleSize = sampleSize
                inPreferredConfig = Bitmap.Config.ARGB_8888
            }
            val decoded = BitmapFactory.decodeFile(file.absolutePath, opts) ?: return@runCatching null
            val maxSide = maxOf(decoded.width, decoded.height)
            if (maxSide > maxDimensionPx) {
                val scale = maxDimensionPx.toFloat() / maxSide.toFloat()
                val scaled = Bitmap.createScaledBitmap(
                    decoded,
                    (decoded.width * scale).toInt().coerceAtLeast(1),
                    (decoded.height * scale).toInt().coerceAtLeast(1),
                    true
                )
                if (scaled !== decoded) decoded.recycle()
                scaled
            } else {
                decoded
            }
        }.onFailure { err ->
            Log.e(TAG, "BitmapFactory.decodeFile failed for ${file.absolutePath}", err)
        }.getOrNull()
    }

    private fun normalizeOpaqueArgb(source: Bitmap): Bitmap {
        if (source.config == Bitmap.Config.ARGB_8888 && !source.hasAlpha()) {
            return source
        }
        val out = Bitmap.createBitmap(
            source.width.coerceAtLeast(1),
            source.height.coerceAtLeast(1),
            Bitmap.Config.ARGB_8888
        )
        val canvas = Canvas(out)
        canvas.drawColor(Color.WHITE)
        canvas.drawBitmap(source, 0f, 0f, null)
        return out
    }
}
