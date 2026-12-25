package com.example.data.local

import android.content.Context
import android.net.Uri
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File

/**
 * Stores the director's custom profile photo inside isolated app-private storage
 * (`filesDir/director_profile`) so student photo purges never remove it.
 */
object DirectorPhotoStorage {
    const val DIRECTORY_NAME = "director_profile"
    private const val MAX_DIMENSION_PX = 640

    suspend fun savePickedPhoto(context: Context, sourceUri: Uri): String? = withContext(Dispatchers.IO) {
        PickedPhotoFileImporter.importAsJpeg(
            context = context,
            sourceUri = sourceUri,
            directoryName = DIRECTORY_NAME,
            filePrefix = "director",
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
}
