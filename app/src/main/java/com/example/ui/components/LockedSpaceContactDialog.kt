package com.example.ui.components

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Key
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Phone
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.licensing.ActivationOutcome
import com.example.licensing.AimedCodeConstants
import com.example.licensing.LicenseTier
import com.example.ui.theme.LocalIsAppDarkTheme

enum class LockedSpaceKind {
    CANTEEN,
    ABSENCES
}

@Composable
fun LockedSpaceContactDialog(
    spaceKind: LockedSpaceKind,
    activeTier: LicenseTier,
    languageCode: String,
    onActivateUpgradeCode: ((String) -> ActivationOutcome)? = null,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val isDark = LocalIsAppDarkTheme.current
    val lang = languageCode.uppercase()
    val isArabic = lang == "AR"
    val layoutDirection = if (isArabic) LayoutDirection.Rtl else LayoutDirection.Ltr

    val dialogSurface = if (isDark) Color(0xFF141D2F) else Color.White
    val dialogBorder = if (isDark) Color.White.copy(alpha = 0.10f) else HorizonBluePalette.DividerLight
    val titleColor = if (isDark) Color(0xFFF8FAFC) else HorizonBluePalette.DeepNavy
    val bodyColor = if (isDark) Color(0xFFCBD5E1) else HorizonBluePalette.SlateSubtitle
    val mutedColor = if (isDark) Color(0xFF94A3B8) else HorizonBluePalette.MutedLabel
    val planBadgeBg = if (isDark) Color(0xFF1E293B) else Color(0xFFF1F5F9)
    val planBadgeBorder = if (isDark) Color.White.copy(alpha = 0.12f) else Color(0xFFE2E8F0)
    val planBadgeText = if (isDark) Color(0xFFCBD5E1) else Color(0xFF475569)
    val devCardBg = if (isDark) Color(0xFF1B2942) else Color(0xFFF4F8FF)
    val devCardBorder = if (isDark) Color(0xFF2D4369) else HorizonBluePalette.SkyMist
    val devPhoneColor = if (isDark) Color(0xFF60A5FA) else HorizonBluePalette.RoyalBlueDeep
    val copyIdleBg = if (isDark) Color(0xFF24344D) else Color.White
    val copyDoneBg = if (isDark) Color(0xFF103223) else Color(0xFFDCFCE7)
    val copyDoneText = if (isDark) Color(0xFF4ADE80) else Color(0xFF15803D)
    val upgradeAccent = if (isDark) Color(0xFF60A5FA) else HorizonBluePalette.RoyalBlueDeep

    var copied by remember { mutableStateOf(false) }
    var showUpgradeInput by remember { mutableStateOf(false) }
    var codeText by remember { mutableStateOf("") }
    var codeError by remember { mutableStateOf<String?>(null) }

    val spaceName = when (spaceKind) {
        LockedSpaceKind.CANTEEN -> when (lang) {
            "AR" -> "فضاء المطعم"
            "EN" -> "Canteen Space"
            else -> "Espace Cantine"
        }
        LockedSpaceKind.ABSENCES -> when (lang) {
            "AR" -> "فضاء الغيابات"
            "EN" -> "Absences Space"
            else -> "Espace Absences"
        }
    }

    val title = when (lang) {
        "AR" -> "$spaceName مقفول"
        "EN" -> "$spaceName Locked"
        else -> "$spaceName verrouillé"
    }

    val currentPlanLabel = when (activeTier) {
        LicenseTier.ABSENCES_ONLY -> when (lang) {
            "AR" -> "الباقة الحالية: الغيابات فقط"
            "EN" -> "Current plan: Absences only"
            else -> "Offre actuelle : Absences uniquement"
        }
        LicenseTier.CANTEEN_ONLY -> when (lang) {
            "AR" -> "الباقة الحالية: المطعم فقط"
            "EN" -> "Current plan: Canteen only"
            else -> "Offre actuelle : Cantine uniquement"
        }
        LicenseTier.FULL -> when (lang) {
            "AR" -> "الباقة الحالية: النسخة الكاملة"
            "EN" -> "Current plan: Full app"
            else -> "Offre actuelle : Application complète"
        }
    }

    val bodyText = when (lang) {
        "AR" -> "هذا الفضاء غير متضمن في باقة التفعيل الحالية. يرجى الاتصال بالمطور لترقية اشتراكك والحصول على رمز فتح $spaceName أو النسخة الكاملة."
        "EN" -> "This space is not included in your current activation plan. Contact the developer to upgrade and unlock $spaceName or the full app."
        else -> "Cet espace n'est pas inclus dans votre offre actuelle. Contactez le développeur pour débloquer $spaceName ou passer à l'application complète."
    }

    val callLabel = when (lang) {
        "AR" -> "الاتصال بالمطور"
        "EN" -> "Call developer"
        else -> "Appeler le développeur"
    }

    val copyLabel = when (lang) {
        "AR" -> if (copied) "تم النسخ" else "نسخ الرقم"
        "EN" -> if (copied) "Copied" else "Copy number"
        else -> if (copied) "Copié !" else "Copier le numéro"
    }

    val devRole = when (lang) {
        "AR" -> "المطور والترخيص الرسمي"
        "EN" -> "Developer & licensing"
        else -> "Développeur • Licences"
    }

    val upgradeToggleText = when (lang) {
        "AR" -> "هل لديك رمز تفعيل للترقية؟"
        "EN" -> "Already have an upgrade code?"
        else -> "Vous avez un code d'activation ?"
    }

    val codePlaceholder = when (lang) {
        "AR" -> "أدخل رمز التفعيل الجديد"
        "EN" -> "Enter new activation code"
        else -> "Entrez le nouveau code"
    }

    val activateBtnLabel = when (lang) {
        "AR" -> "تفعيل"
        "EN" -> "Activate"
        else -> "Activer"
    }

    val invalidCodeError = when (lang) {
        "AR" -> "الرمز غير صالح أو منتهي الصلاحية"
        "EN" -> "Invalid or expired activation code"
        else -> "Code invalide ou expiré"
    }

    val closeLabel = when (lang) {
        "AR" -> "إغلاق"
        "EN" -> "Close"
        else -> "Fermer"
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        CompositionLocalProvider(LocalLayoutDirection provides layoutDirection) {
            Surface(
                shape = RoundedCornerShape(28.dp),
                color = dialogSurface,
                shadowElevation = 12.dp,
                border = BorderStroke(1.dp, dialogBorder),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
                    .testTag("locked_space_dialog")
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 18.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    // Top close row + centered padlock emblem
                    Box(modifier = Modifier.fillMaxWidth()) {
                        Box(
                            modifier = Modifier
                                .size(64.dp)
                                .align(Alignment.Center)
                                .clip(CircleShape)
                                .background(
                                    Brush.linearGradient(
                                        colors = listOf(Color(0xFF94A3B8), Color(0xFF475569))
                                    )
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Lock,
                                contentDescription = title,
                                tint = Color.White,
                                modifier = Modifier.size(30.dp)
                            )
                        }
                        IconButton(
                            onClick = onDismiss,
                            modifier = Modifier
                                .align(Alignment.TopEnd)
                                .size(48.dp)
                                .testTag("locked_space_close_icon")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Close,
                                contentDescription = closeLabel,
                                tint = mutedColor
                            )
                        }
                    }

                    Text(
                        text = title,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = titleColor,
                        textAlign = TextAlign.Center
                    )

                    Surface(
                        shape = RoundedCornerShape(50),
                        color = planBadgeBg,
                        border = BorderStroke(1.dp, planBadgeBorder)
                    ) {
                        Text(
                            text = currentPlanLabel,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = planBadgeText,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp)
                        )
                    }

                    Text(
                        text = bodyText,
                        fontSize = 13.5.sp,
                        lineHeight = 20.sp,
                        color = bodyColor,
                        textAlign = TextAlign.Center
                    )

                    // Developer contact card
                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = devCardBg,
                        border = BorderStroke(1.dp, devCardBorder),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(44.dp)
                                    .clip(CircleShape)
                                    .background(HorizonBluePalette.RoyalBlueMid.copy(alpha = if (isDark) 0.25f else 0.12f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Person,
                                    contentDescription = AimedCodeConstants.DEVELOPER_NAME,
                                    tint = devPhoneColor,
                                    modifier = Modifier.size(24.dp)
                                )
                            }
                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(2.dp)
                            ) {
                                Text(
                                    text = AimedCodeConstants.DEVELOPER_NAME,
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = titleColor
                                )
                                Text(
                                    text = devRole,
                                    fontSize = 11.5.sp,
                                    color = mutedColor
                                )
                                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                                    Text(
                                        text = AimedCodeConstants.DEVELOPER_PHONE,
                                        fontSize = 14.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = devPhoneColor,
                                        style = androidx.compose.ui.text.TextStyle(
                                            textDirection = androidx.compose.ui.text.style.TextDirection.Ltr
                                        )
                                    )
                                }
                            }
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = if (copied) copyDoneBg else copyIdleBg,
                                border = BorderStroke(
                                    1.dp,
                                    if (copied) copyDoneText.copy(alpha = 0.5f) else dialogBorder
                                ),
                                modifier = Modifier
                                    .heightIn(min = 48.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .clickable {
                                        val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
                                        clipboard?.setPrimaryClip(
                                            ClipData.newPlainText(
                                                AimedCodeConstants.DEVELOPER_NAME,
                                                AimedCodeConstants.DEVELOPER_PHONE
                                            )
                                        )
                                        copied = true
                                    }
                                    .testTag("locked_space_copy_phone_button")
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    if (copied) {
                                        Icon(
                                            imageVector = Icons.Rounded.Check,
                                            contentDescription = copyLabel,
                                            tint = copyDoneText,
                                            modifier = Modifier.size(16.dp)
                                        )
                                    }
                                    Text(
                                        text = copyLabel,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = if (copied) copyDoneText else titleColor
                                    )
                                }
                            }
                        }
                    }

                    // Primary dial button
                    Button(
                        onClick = {
                            runCatching {
                                val dialIntent = Intent(
                                    Intent.ACTION_DIAL,
                                    Uri.parse("tel:${AimedCodeConstants.DEVELOPER_PHONE}")
                                )
                                context.startActivity(dialIntent)
                            }
                        },
                        shape = RoundedCornerShape(16.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = HorizonBluePalette.RoyalBlueMid,
                            contentColor = Color.White
                        ),
                        contentPadding = PaddingValues(vertical = 12.dp, horizontal = 16.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 50.dp)
                            .testTag("locked_space_call_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Phone,
                            contentDescription = null,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = callLabel,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    // Optional inline upgrade activation code input
                    if (onActivateUpgradeCode != null) {
                        TextButton(
                            onClick = {
                                showUpgradeInput = !showUpgradeInput
                                codeError = null
                            },
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .testTag("locked_space_upgrade_toggle")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Key,
                                contentDescription = null,
                                tint = upgradeAccent,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = upgradeToggleText,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = upgradeAccent
                            )
                        }

                        AnimatedVisibility(visible = showUpgradeInput) {
                            Column(
                                modifier = Modifier.fillMaxWidth(),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    OutlinedTextField(
                                        value = codeText,
                                        onValueChange = {
                                            codeText = it
                                            codeError = null
                                        },
                                        placeholder = {
                                            Text(
                                                text = codePlaceholder,
                                                fontSize = 13.sp,
                                                color = mutedColor
                                            )
                                        },
                                        textStyle = ltrInputTextStyle(),
                                        singleLine = true,
                                        isError = codeError != null,
                                        shape = RoundedCornerShape(14.dp),
                                        colors = OutlinedTextFieldDefaults.colors(
                                            focusedBorderColor = HorizonBluePalette.RoyalBlueBright,
                                            unfocusedBorderColor = dialogBorder,
                                            focusedTextColor = titleColor,
                                            unfocusedTextColor = titleColor,
                                            focusedContainerColor = if (isDark) Color(0xFF1E293B) else Color.White,
                                            unfocusedContainerColor = if (isDark) Color(0xFF1E293B) else Color.White,
                                            cursorColor = HorizonBluePalette.RoyalBlueBright
                                        ),
                                        modifier = Modifier
                                            .weight(1f)
                                            .testTag("locked_space_upgrade_input")
                                    )
                                    Button(
                                        onClick = {
                                            when (onActivateUpgradeCode(codeText.trim())) {
                                                is ActivationOutcome.Success -> {
                                                    codeText = ""
                                                    codeError = null
                                                    showUpgradeInput = false
                                                    onDismiss()
                                                }
                                                is ActivationOutcome.Failure -> {
                                                    codeError = invalidCodeError
                                                }
                                            }
                                        },
                                        enabled = codeText.isNotBlank(),
                                        shape = RoundedCornerShape(14.dp),
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = HorizonBluePalette.GreenCheck,
                                            contentColor = Color.White
                                        ),
                                        modifier = Modifier
                                            .height(52.dp)
                                            .testTag("locked_space_upgrade_submit")
                                    ) {
                                        Text(
                                            text = activateBtnLabel,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }
                                if (codeError != null) {
                                    Text(
                                        text = codeError.orEmpty(),
                                        color = if (isDark) Color(0xFFFCA5A5) else Color(0xFFDC2626),
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Medium
                                    )
                                }
                            }
                        }
                    }

                    TextButton(
                        onClick = onDismiss,
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                            .testTag("locked_space_close_button")
                    ) {
                        Text(
                            text = closeLabel,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = mutedColor
                        )
                    }
                }
            }
        }
    }
}
