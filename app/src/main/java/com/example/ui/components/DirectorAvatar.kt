package com.example.ui.components

import android.net.Uri
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Restore
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.PhotoCamera
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.ui.theme.GoldAccent
import com.example.ui.theme.ResponsiveModalDialog
import com.example.ui.theme.SidebarNavyTop

data class DirectorPhotoCopy(
    val dialogTitle: String,
    val dialogSubtitle: String,
    val editPhotoButton: String,
    val choosePhotoButton: String,
    val restoreDefaultButton: String,
    val defaultBadge: String,
    val customBadge: String,
    val editContentDescription: String,
    val closeContentDescription: String
)

fun directorPhotoCopyForLanguage(languageCode: String): DirectorPhotoCopy =
    when (languageCode.uppercase()) {
        "AR" -> DirectorPhotoCopy(
            dialogTitle = "صورة المدير",
            dialogSubtitle = "اختر صورة جديدة من المعرض أو استعد الصورة الافتراضية.",
            editPhotoButton = "تعديل الصورة",
            choosePhotoButton = "اختيار صورة",
            restoreDefaultButton = "استعادة الافتراضية",
            defaultBadge = "الصورة الافتراضية",
            customBadge = "صورة مخصصة",
            editContentDescription = "تعديل صورة المدير",
            closeContentDescription = "إغلاق"
        )
        "EN" -> DirectorPhotoCopy(
            dialogTitle = "Director Photo",
            dialogSubtitle = "Pick a new portrait from your gallery or restore the default photo.",
            editPhotoButton = "Edit photo",
            choosePhotoButton = "Choose a photo",
            restoreDefaultButton = "Restore default",
            defaultBadge = "Default photo",
            customBadge = "Custom photo",
            editContentDescription = "Edit director photo",
            closeContentDescription = "Close"
        )
        else -> DirectorPhotoCopy(
            dialogTitle = "Photo du Directeur",
            dialogSubtitle = "Choisissez une nouvelle photo depuis la galerie ou restaurez le portrait par défaut.",
            editPhotoButton = "Modifier la photo",
            choosePhotoButton = "Choisir une photo",
            restoreDefaultButton = "Photo par défaut",
            defaultBadge = "Photo par défaut",
            customBadge = "Photo personnalisée",
            editContentDescription = "Modifier la photo du directeur",
            closeContentDescription = "Fermer"
        )
    }

/**
 * Circular portrait avatar for the school director.
 * Always renders the bundled default photo immediately on frame 0 and layers
 * the user's custom photo on top when configured.
 */
@Composable
fun DirectorAvatar(
    photoUri: String,
    contentDescription: String,
    size: Dp = 40.dp,
    borderColor: Color = GoldAccent,
    borderWidth: Dp = 1.5.dp,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .size(size)
            .clip(CircleShape)
            .border(borderWidth, borderColor, CircleShape)
            .background(Color(0xFFE2EEFF)),
        contentAlignment = Alignment.Center
    ) {
        Image(
            painter = painterResource(id = R.drawable.director_default_photo),
            contentDescription = contentDescription,
            contentScale = ContentScale.Crop,
            alignment = Alignment.TopCenter,
            modifier = Modifier
                .fillMaxSize()
                .clip(CircleShape)
        )
        if (photoUri.isNotBlank()) {
            LocalUriImage(
                uriString = photoUri,
                contentDescription = contentDescription,
                contentScale = ContentScale.Crop,
                maxDimensionPx = 640,
                modifier = Modifier
                    .fillMaxSize()
                    .clip(CircleShape)
            )
        }
    }
}

/**
 * Zero-permission Photo Picker modal to edit or restore the director's profile photo.
 */
@Composable
fun DirectorPhotoEditDialog(
    currentPhotoUri: String,
    directorName: String,
    languageCode: String,
    onPickPhotoUri: (Uri) -> Unit,
    onResetToDefault: () -> Unit,
    onDismiss: () -> Unit,
    onLaunchPicker: (() -> Unit)? = null
) {
    val isDark = com.example.ui.theme.LocalIsAppDarkTheme.current
    val copy = directorPhotoCopyForLanguage(languageCode)
    val isCustomPhoto = currentPhotoUri.isNotBlank()
    val fallbackPicker = rememberSafeImagePicker(
        onImagePicked = onPickPhotoUri
    )
    val launchPhotoPicker: () -> Unit = onLaunchPicker ?: fallbackPicker::launch

    val surfaceColor = if (isDark) Color(0xFF141D2F) else Color.White
    val borderColor = if (isDark) Color.White.copy(alpha = 0.12f) else Color(0xFFE3ECFA)
    val titleColor = if (isDark) Color(0xFFF8FAFC) else SidebarNavyTop
    val nameColor = if (isDark) Color(0xFFE2E8F0) else HorizonBluePalette.DeepNavy
    val mutedColor = if (isDark) Color(0xFF94A3B8) else Color(0xFF64748B)
    val accentBtn = if (isDark) Color(0xFF2563EB) else HorizonBluePalette.RoyalBlueMid
    val badgeBg = when {
        isCustomPhoto && isDark -> Color(0xFF173654)
        isCustomPhoto -> Color(0xFFE0F2FE)
        isDark -> Color(0xFF243044)
        else -> Color(0xFFF1F5F9)
    }
    val badgeFg = when {
        isCustomPhoto && isDark -> Color(0xFF7DD3FC)
        isCustomPhoto -> HorizonBluePalette.RoyalBlueDeep
        isDark -> Color(0xFFCBD5E1)
        else -> Color(0xFF475569)
    }

    ResponsiveModalDialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(28.dp),
            color = surfaceColor,
            shadowElevation = if (isDark) 0.dp else 12.dp,
            border = BorderStroke(1.dp, borderColor),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("director_photo_dialog")
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 18.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = copy.dialogTitle,
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.ExtraBold,
                        color = titleColor,
                        modifier = Modifier.weight(1f),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier.testTag("director_photo_dialog_close")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = copy.closeContentDescription,
                            tint = mutedColor
                        )
                    }
                }

                Box(
                    modifier = Modifier.size(144.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Box(
                        modifier = Modifier
                            .size(134.dp)
                            .shadow(
                                if (isDark) 0.dp else 10.dp,
                                CircleShape,
                                ambientColor = SidebarNavyTop.copy(alpha = 0.28f)
                            )
                            .clip(CircleShape)
                            .background(if (isDark) Color(0xFF1E293B) else Color.White)
                            .padding(4.dp)
                            .clickable { launchPhotoPicker() }
                            .testTag("director_photo_preview"),
                        contentAlignment = Alignment.Center
                    ) {
                        DirectorAvatar(
                            photoUri = currentPhotoUri,
                            contentDescription = directorName.ifBlank { copy.dialogTitle },
                            size = 126.dp,
                            borderColor = if (isDark) Color(0xFF60A5FA).copy(alpha = 0.45f) else HorizonBluePalette.RoyalBlueMid.copy(alpha = 0.28f),
                            borderWidth = 2.dp
                        )
                    }
                    Surface(
                        shape = CircleShape,
                        color = accentBtn,
                        border = BorderStroke(2.5.dp, surfaceColor),
                        shadowElevation = 4.dp,
                        modifier = Modifier
                            .align(Alignment.BottomEnd)
                            .size(48.dp)
                            .clip(CircleShape)
                            .clickable { launchPhotoPicker() }
                            .testTag("director_photo_camera_badge")
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Rounded.PhotoCamera,
                                contentDescription = copy.editContentDescription,
                                tint = Color.White,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                    }
                }

                if (directorName.isNotBlank()) {
                    Text(
                        text = directorName,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        color = nameColor,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Surface(
                    shape = RoundedCornerShape(50),
                    color = badgeBg
                ) {
                    Text(
                        text = if (isCustomPhoto) copy.customBadge else copy.defaultBadge,
                        fontSize = 11.5.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = badgeFg,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp)
                    )
                }

                Text(
                    text = copy.dialogSubtitle,
                    fontSize = 12.5.sp,
                    color = mutedColor,
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(2.dp))

                Button(
                    onClick = launchPhotoPicker,
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = accentBtn,
                        contentColor = Color.White
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                        .testTag("director_photo_pick_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.PhotoCamera,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = copy.choosePhotoButton,
                        fontWeight = FontWeight.Bold
                    )
                }

                if (isCustomPhoto) {
                    OutlinedButton(
                        onClick = onResetToDefault,
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(
                            1.dp,
                            if (isDark) Color.White.copy(alpha = 0.22f) else Color(0xFFCBD5E1)
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                            .testTag("director_photo_reset_button")
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Restore,
                            contentDescription = null,
                            tint = if (isDark) Color(0xFFCBD5E1) else Color(0xFF475569),
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = copy.restoreDefaultButton,
                            fontWeight = FontWeight.SemiBold,
                            color = if (isDark) Color(0xFFE2E8F0) else Color(0xFF334155)
                        )
                    }
                }
            }
        }
    }
}
