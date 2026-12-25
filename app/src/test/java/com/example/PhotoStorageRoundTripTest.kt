package com.example

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Color
import android.net.Uri
import androidx.test.core.app.ApplicationProvider
import com.example.data.local.AppSettings
import com.example.data.local.DirectorPhotoStorage
import com.example.data.local.SchoolPhotoStorage
import com.example.data.local.SettingsStore
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import java.io.File
import java.io.FileOutputStream

@RunWith(RobolectricTestRunner::class)
class PhotoStorageRoundTripTest {

    @Test
    fun directorAndSchoolPhotos_saveAndPersistCleanly() = runBlocking {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val srcFile = File(context.cacheDir, "sample_avatar.png")
        val bmp = Bitmap.createBitmap(120, 90, Bitmap.Config.ARGB_8888)
        bmp.eraseColor(Color.argb(180, 30, 120, 220))
        FileOutputStream(srcFile).use { out ->
            assertTrue(bmp.compress(Bitmap.CompressFormat.PNG, 100, out))
        }
        bmp.recycle()

        val sourceUri = Uri.fromFile(srcFile)
        val savedDirectorUri = DirectorPhotoStorage.savePickedPhoto(context, sourceUri)
        val savedSchoolUri = SchoolPhotoStorage.savePickedPhoto(context, sourceUri)

        assertNotNull("Director photo URI should not be null", savedDirectorUri)
        assertNotNull("School photo URI should not be null", savedSchoolUri)

        val directorFile = File(Uri.parse(savedDirectorUri).path!!)
        val schoolFile = File(Uri.parse(savedSchoolUri).path!!)
        assertTrue("Director JPEG must exist and be non-empty", directorFile.exists() && directorFile.length() > 0L)
        assertTrue("School JPEG must exist and be non-empty", schoolFile.exists() && schoolFile.length() > 0L)

        assertNotNull(BitmapFactory.decodeFile(directorFile.absolutePath))
        assertNotNull(SchoolPhotoStorage.decodeStoredPhoto(savedSchoolUri))

        val store = SettingsStore(context)
        val updated = AppSettings(
            directorPhotoUri = savedDirectorUri!!,
            schoolPhotoUri = savedSchoolUri!!
        )
        store.saveSettings(updated)

        val readBack = store.settingsFlow.first()
        assertEquals(savedDirectorUri, readBack.directorPhotoUri)
        assertEquals(savedSchoolUri, readBack.schoolPhotoUri)
        assertEquals(savedDirectorUri, store.getFastInitialSettings().directorPhotoUri)
        assertEquals(savedSchoolUri, store.getFastInitialSettings().schoolPhotoUri)
    }
}
