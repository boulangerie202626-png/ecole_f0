package com.example.ui.components

import android.content.ActivityNotFoundException
import android.content.Context
import android.net.Uri
import android.util.Log
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.platform.LocalContext

class SafeImagePickerHandle internal constructor(
    private val launchAction: () -> Unit
) {
    fun launch() {
        launchAction()
    }
}

/**
 * Zero-permission image picker wrapper that prefers Android's [ActivityResultContracts.PickVisualMedia]
 * and gracefully falls back to [ActivityResultContracts.GetContent] (images MIME type) when the system Photo
 * Picker is unavailable or throws (e.g., on some OEM builds or minimal emulator images).
 *
 * Register this at the screen level (outside ModalBottomSheet / Dialog windows) whenever possible
 * so activity results are reliably delivered across configuration changes and dialog lifecycles.
 */
@Composable
fun rememberSafeImagePicker(
    onImagePicked: (Uri) -> Unit,
    onPickerUnavailable: (() -> Unit)? = null
): SafeImagePickerHandle {
    val context = LocalContext.current
    val currentOnPicked = rememberUpdatedState(onImagePicked)
    val currentOnUnavailable = rememberUpdatedState(onPickerUnavailable)

    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            tryTakeReadPermission(context, uri)
            currentOnPicked.value(uri)
        }
    }

    val getContentLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri ->
        if (uri != null) {
            tryTakeReadPermission(context, uri)
            currentOnPicked.value(uri)
        }
    }

    return remember(context, photoPickerLauncher, getContentLauncher) {
        SafeImagePickerHandle {
            val usePhotoPicker = runCatching {
                ActivityResultContracts.PickVisualMedia.isPhotoPickerAvailable(context)
            }.getOrDefault(false)

            if (usePhotoPicker) {
                try {
                    photoPickerLauncher.launch(
                        PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                    )
                    return@SafeImagePickerHandle
                } catch (e: ActivityNotFoundException) {
                    Log.w("SafeImagePicker", "PickVisualMedia not found, falling back to GetContent", e)
                } catch (e: SecurityException) {
                    Log.w("SafeImagePicker", "PickVisualMedia security error, falling back to GetContent", e)
                } catch (e: IllegalStateException) {
                    Log.w("SafeImagePicker", "PickVisualMedia state error, falling back to GetContent", e)
                }
            }

            try {
                getContentLauncher.launch("image/*")
            } catch (e: Exception) {
                Log.e("SafeImagePicker", "No image picker available on device", e)
                currentOnUnavailable.value?.invoke()
            }
        }
    }
}

private fun tryTakeReadPermission(context: Context, uri: Uri) {
    runCatching {
        context.contentResolver.takePersistableUriPermission(
            uri,
            android.content.Intent.FLAG_GRANT_READ_URI_PERMISSION
        )
    }
}
