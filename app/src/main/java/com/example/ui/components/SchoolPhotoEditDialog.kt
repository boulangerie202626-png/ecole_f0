package com.example.ui.components

import android.net.Uri
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.ui.theme.LocalIsAppDarkTheme
import com.example.ui.theme.ResponsiveModalDialog
import com.example.ui.theme.SidebarNavyTop

data class SchoolPhotoCopy(
    val dialogTitle: String,
    val dialogSubtitle: String,
    val editPhotoButton: String,
    val choosePhotoButton: String,
    val restoreDefaultButton: String,
    val defaultBadge: String,
    val customBadge: String,
    val cardTitle: String,
    val cardSubtitle: String,
    val editContentDescription: String,
    val closeContentDescription: String
)

fun schoolPhotoCopyForLanguage(languageCode: String): SchoolPhotoCopy =
    when (languageCode.uppercase()) {
        "AR" -> SchoolPhotoCopy(
            dialogTitle = "صورة المؤسسة",
            dialogSubtitle = "تظهر هذه الصورة في شاشة اختيار الفضاء وفي العرض التلفزيوني (Casting).",
            editPhotoButton = "تغيير",
            choosePhotoButton = "اختيار صورة",
            restoreDefaultButton = "الصورة الافتراضية",
            defaultBadge = "الصورة الافتراضية",
            customBadge = "صورة مخصصة",
            cardTitle = "صورة المدرسة",
            cardSubtitle = "واجهة الفضاءات والعرض التلفزيوني (Cast)",
            editContentDescription = "تغيير صورة المدرسة",
            closeContentDescription = "إغلاق"
        )
        "EN" -> SchoolPhotoCopy(
            dialogTitle = "School Photo",
            dialogSubtitle = "Displayed on the space selection screen and the TV Casting backdrop.",
            editPhotoButton = "Change",
            choosePhotoButton = "Choose a photo",
            restoreDefaultButton = "Restore default",
            defaultBadge = "Default photo",
            customBadge = "Custom photo",
            cardTitle = "School Photo",
            cardSubtitle = "Space selector & TV Cast backdrop",
            editContentDescription = "Edit school photo",
            closeContentDescription = "Close"
        )
        else -> SchoolPhotoCopy(
            dialogTitle = "Photo de l'école",
            dialogSubtitle = "Affichée dans l'écran de choix d'espace et en arrière-plan du casting TV.",
            editPhotoButton = "Modifier",
            choosePhotoButton = "Choisir une photo",
            restoreDefaultButton = "Photo par défaut",
            defaultBadge = "Photo par défaut",
            customBadge = "Photo personnalisée",
            cardTitle = "Photo de l'école",
            cardSubtitle = "Choix d'espace & casting TV",
            editContentDescription = "Modifier la photo de l'école",
            closeContentDescription = "Fermer"
        )
    }

/**
 * Renders the bundled school campus image immediately on frame 0 and layers
 * the director's custom photo on top when configured.
 */
@Composable
fun SchoolBannerImage(
    photoUri: String,
    contentDescription: String?,
    modifier: Modifier = Modifier,
    contentScale: ContentScale = ContentScale.Crop,
    maxDimensionPx: Int = 1280
) {
    Box(modifier = modifier) {
        Image(
            painter = painterResource(id = R.drawable.img_ecole_accueil_1796324527153),
            contentDescription = contentDescription,
            contentScale = contentScale,
            modifier = Modifier.fillMaxSize()
        )
        if (photoUri.isNotBlank()) {
            LocalUriImage(
                uriString = photoUri,
                contentDescription = contentDescription,
                contentScale = contentScale,
                maxDimensionPx = maxDimensionPx,
                modifier = Modifier.fillMaxSize()
            )
        }
    }
}

/**
 * Zero-permission Photo Picker modal allowing the director to change or restore
 * the school photo shown in the Space Hub and TV/Google Cast screens.
 */
@Composable
fun SchoolPhotoEditDialog(
    currentPhotoUri: String,
    schoolName: String,
    languageCode: String,
    onPickPhotoUri: (Uri) -> Unit,
    onResetToDefault: () -> Unit,
    onDismiss: () -> Unit,
    onLaunchPicker: (() -> Unit)? = null
) {
    val isDark = LocalIsAppDarkTheme.current
    val copy = schoolPhotoCopyForLanguage(languageCode)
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
                .testTag("school_photo_dialog")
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
                        modifier = Modifier.testTag("school_photo_dialog_close")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = copy.closeContentDescription,
                            tint = mutedColor
                        )
                    }
                }

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .aspectRatio(16f / 9f)
                        .clip(RoundedCornerShape(18.dp))
                        .background(if (isDark) Color(0xFF1E293B) else Color(0xFFE2EEFF))
                        .clickable { launchPhotoPicker() }
                        .testTag("school_photo_preview")
                ) {
                    SchoolBannerImage(
                        photoUri = currentPhotoUri,
                        contentDescription = schoolName.ifBlank { copy.dialogTitle },
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                    Surface(
                        shape = CircleShape,
                        color = accentBtn,
                        border = BorderStroke(2.5.dp, surfaceColor),
                        shadowElevation = 4.dp,
                        modifier = Modifier
                            .align(Alignment.BottomEnd)
                            .padding(10.dp)
                            .size(48.dp)
                            .clip(CircleShape)
                            .clickable { launchPhotoPicker() }
                            .testTag("school_photo_camera_badge")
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

                if (schoolName.isNotBlank()) {
                    Text(
                        text = schoolName,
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
                        .testTag("school_photo_pick_button")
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
                            .testTag("school_photo_reset_button")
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
