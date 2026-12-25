package com.example.data.local

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File

/**
 * Stores the school's custom banner photo inside isolated app-private storage
 * (`filesDir/school_profile`) so student photo purges never remove it.
 *
 * Used for both the Space Hub hero header and the TV / Google Cast campus backdrop.
 */
object SchoolPhotoStorage {
    const val DIRECTORY_NAME = "school_profile"
    private const val MAX_DIMENSION_PX = 1600

    suspend fun savePickedPhoto(context: Context, sourceUri: Uri): String? = withContext(Dispatchers.IO) {
        PickedPhotoFileImporter.importAsJpeg(
            context = context,
            sourceUri = sourceUri,
            directoryName = DIRECTORY_NAME,
            filePrefix = "school",
            maxDimensionPx = MAX_DIMENSION_PX
        )
    }

    fun deletePhotoIfManaged(context: Context, photoUri: String?) {
        if (photoUri.isNullOrBlank()) return
        runCatching {
            val dir = File(context.filesDir, DIRECTORY_NAME).canonicalFile
            val path = if (photoUri.startsWith("file:")) {
                Uri.parse(photoUri).path
            } else {
                photoUri
            } ?: return@runCatching
            val target = File(path).canonicalFile
            if (target.path.startsWith(dir.path + File.separator) && target.exists()) {
                target.delete()
            }
        }
    }

    /**
     * Decodes a persisted school photo URI into a Bitmap (or null if missing/unreadable).
     */
    fun decodeStoredPhoto(rawUri: String?, maxDimensionPx: Int = MAX_DIMENSION_PX): Bitmap? {
        val trimmed = rawUri?.trim().orEmpty()
        if (trimmed.isEmpty()) return null
        return runCatching {
            val path = if (trimmed.startsWith("file:")) Uri.parse(trimmed).path else trimmed
            val file = path?.let(::File)?.takeIf { it.exists() && it.isFile } ?: return@runCatching null

            val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
            BitmapFactory.decodeFile(file.absolutePath, bounds)
            if (bounds.outWidth <= 0 || bounds.outHeight <= 0) return@runCatching null

            var sampleSize = 1
            while (bounds.outWidth / sampleSize > maxDimensionPx * 2 || bounds.outHeight / sampleSize > maxDimensionPx * 2) {
                sampleSize *= 2
            }
            val opts = BitmapFactory.Options().apply {
                inSampleSize = sampleSize
                inPreferredConfig = Bitmap.Config.ARGB_8888
            }
            BitmapFactory.decodeFile(file.absolutePath, opts)
        }.getOrNull()
    }
}
