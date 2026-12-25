package com.example.ui.components

import android.content.Intent
import android.net.Uri
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.Key
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Phone
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material.icons.rounded.Warning
import androidx.compose.material3.AlertDialog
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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.absence.SchoolYearManager
import com.example.data.local.entity.absence.SchoolYearEntity
import com.example.licensing.AimedCodeConstants
import com.example.ui.theme.LocalIsAppDarkTheme

private data class NewSchoolYearCopy(
    val title: String,
    val noticeTitle: String,
    val noticeBody: String,
    val callDeveloperLabel: String,
    val newYearLabel: String,
    val authCodeLabel: String,
    val authCodePlaceholder: String,
    val showCodeDesc: String,
    val hideCodeDesc: String,
    val historyTitle: String,
    val activeBadge: String,
    val archivedBadge: String,
    val confirmBtn: String,
    val cancelBtn: String,
    val errInvalidYear: String,
    val errAlreadyActive: String,
    val errCodeRequired: String,
    val errCodeInvalid: String
)

private fun copyFor(lang: String): NewSchoolYearCopy = when (lang.uppercase()) {
    "AR" -> NewSchoolYearCopy(
        title = "إنشاء سنة دراسية جديدة",
        noticeTitle = "موافقة المطور مطلوبة",
        noticeBody = "يتم الاحتفاظ بسجل السنوات الدراسية السابقة بالكامل دون حذف. لإنشاء سنة دراسية جديدة، يرجى التواصل مع المطور لإعادة تفعيل الاشتراك والحصول على رمز الترخيص.",
        callDeveloperLabel = "الاتصال بالمطور",
        newYearLabel = "السنة الدراسية الجديدة (مثال: 2027-2028)",
        authCodeLabel = "رمز ترخيص المطور",
        authCodePlaceholder = "أدخل رمز إعادة التفعيل",
        showCodeDesc = "إظهار الرمز",
        hideCodeDesc = "إخفاء الرمز",
        historyTitle = "سجل السنوات الدراسية",
        activeBadge = "نشطة",
        archivedBadge = "مؤرشفة",
        confirmBtn = "تفعيل السنة الجديدة",
        cancelBtn = "إلغاء",
        errInvalidYear = "صيغة غير صحيحة. مثال متوقع: 2027-2028",
        errAlreadyActive = "هذه السنة الدراسية مفعّلة حالياً.",
        errCodeRequired = "يرجى إدخال رمز ترخيص المطور.",
        errCodeInvalid = "رمز التفعيل غير صحيح أو منتهي الصلاحية. يرجى التواصل مع المطور."
    )
    "EN" -> NewSchoolYearCopy(
        title = "New School Year",
        noticeTitle = "Developer Authorization Required",
        noticeBody = "All previous school year records are safely preserved for history. To create a new school year, please contact the developer to reactivate your plan and obtain an authorization code.",
        callDeveloperLabel = "Call developer",
        newYearLabel = "New school year (e.g. 2027-2028)",
        authCodeLabel = "Developer authorization code",
        authCodePlaceholder = "Enter reactivation code",
        showCodeDesc = "Show code",
        hideCodeDesc = "Hide code",
        historyTitle = "School year history",
        activeBadge = "Active",
        archivedBadge = "Archived",
        confirmBtn = "Activate New Year",
        cancelBtn = "Cancel",
        errInvalidYear = "Invalid format. Expected example: 2027-2028",
        errAlreadyActive = "This school year is already active.",
        errCodeRequired = "Please enter the developer authorization code.",
        errCodeInvalid = "Invalid or expired authorization code. Please contact the developer."
    )
    else -> NewSchoolYearCopy(
        title = "Nouvelle année scolaire",
        noticeTitle = "Autorisation du développeur requise",
        noticeBody = "La trace et l'historique des années précédentes sont intégralement conservés. Pour créer une nouvelle année scolaire, contactez le développeur afin de réactiver votre tarif et obtenir un code d'autorisation.",
        callDeveloperLabel = "Contacter le développeur",
        newYearLabel = "Nouvelle année scolaire (ex. 2027-2028)",
        authCodeLabel = "Code d'autorisation développeur",
        authCodePlaceholder = "Saisir le code de réactivation",
        showCodeDesc = "Afficher le code",
        hideCodeDesc = "Masquer le code",
        historyTitle = "Historique des années scolaires",
        activeBadge = "Active",
        archivedBadge = "Archivée",
        confirmBtn = "Activer l'année",
        cancelBtn = "Annuler",
        errInvalidYear = "Format invalide. Exemple attendu : 2027-2028",
        errAlreadyActive = "Cette année scolaire est déjà active.",
        errCodeRequired = "Veuillez saisir le code d'autorisation du développeur.",
        errCodeInvalid = "Code invalide ou expiré. Veuillez contacter le développeur."
    )
}

/**
 * Dialog requiring developer authorization code to create and activate a new school year
 * while keeping all previous years preserved as history/trace.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun NewSchoolYearAuthDialog(
    currentActiveYear: String,
    existingYears: List<SchoolYearEntity>,
    languageCode: String,
    accentColor: Color = HorizonBluePalette.RoyalBlueMid,
    onAuthorizedCreate: (newYearLabel: String) -> Unit,
    onDismiss: () -> Unit
) {
    val isDark = LocalIsAppDarkTheme.current
    val copy = remember(languageCode) { copyFor(languageCode) }
    val context = LocalContext.current
    val suggestedNext = remember(currentActiveYear) {
        SchoolYearManager.nextSchoolYearLabel(currentActiveYear)
    }

    var newYearInput by remember { mutableStateOf(suggestedNext) }
    var authCodeInput by remember { mutableStateOf("") }
    var showCode by remember { mutableStateOf(false) }
    var errorMsg by remember { mutableStateOf<String?>(null) }

    val dialogBg = if (isDark) Color(0xFF141D2F) else Color.White
    val titleColor = if (isDark) Color(0xFFF8FAFC) else HorizonBluePalette.DeepNavy
    val mutedColor = if (isDark) Color(0xFF94A3B8) else HorizonBluePalette.SlateSubtitle
    val noticeBg = if (isDark) Color(0xFF2E2210) else Color(0xFFFFF8E6)
    val noticeBorder = if (isDark) Color(0xFFF59E0B).copy(alpha = 0.55f) else Color(0xFFFCD34D)
    val noticeTitleColor = if (isDark) Color(0xFFFCD34D) else Color(0xFF92400E)
    val noticeBodyColor = if (isDark) Color(0xFFFDE68A) else Color(0xFF78350F)
    val noticeIconTint = if (isDark) Color(0xFFFBBF24) else Color(0xFFB45309)
    val dialCardBg = if (isDark) Color(0xFF1E293B) else Color.White
    val fieldColors = OutlinedTextFieldDefaults.colors(
        focusedBorderColor = accentColor,
        unfocusedBorderColor = if (isDark) Color.White.copy(alpha = 0.16f) else Color(0xFFCBD5E1),
        focusedLabelColor = accentColor,
        unfocusedLabelColor = mutedColor,
        focusedTextColor = titleColor,
        unfocusedTextColor = titleColor,
        focusedPlaceholderColor = mutedColor.copy(alpha = 0.75f),
        unfocusedPlaceholderColor = mutedColor.copy(alpha = 0.75f),
        focusedContainerColor = if (isDark) Color(0xFF0F172A) else Color.Transparent,
        unfocusedContainerColor = if (isDark) Color(0xFF0F172A) else Color.Transparent,
        cursorColor = accentColor
    )

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = dialogBg,
        title = {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(38.dp)
                        .clip(CircleShape)
                        .background(accentColor.copy(alpha = if (isDark) 0.22f else 0.14f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.CalendarMonth,
                        contentDescription = null,
                        tint = accentColor,
                        modifier = Modifier.size(20.dp)
                    )
                }
                Text(
                    text = copy.title,
                    fontSize = 17.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = titleColor,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Developer contact & preservation notice
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = noticeBg,
                    border = BorderStroke(1.dp, noticeBorder)
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.Top,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Lock,
                                contentDescription = null,
                                tint = noticeIconTint,
                                modifier = Modifier
                                    .padding(top = 2.dp)
                                    .size(18.dp)
                            )
                            Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                Text(
                                    text = copy.noticeTitle,
                                    fontSize = 12.5.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = noticeTitleColor
                                )
                                Text(
                                    text = copy.noticeBody,
                                    fontSize = 11.5.sp,
                                    lineHeight = 16.sp,
                                    color = noticeBodyColor
                                )
                            }
                        }

                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = dialCardBg,
                            border = BorderStroke(1.dp, Color(0xFFF59E0B).copy(alpha = 0.55f)),
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 48.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .testTag("new_school_year_call_developer_button")
                                .clickable {
                                    val dialIntent = Intent(
                                        Intent.ACTION_DIAL,
                                        Uri.parse("tel:${AimedCodeConstants.DEVELOPER_PHONE}")
                                    )
                                    runCatching { context.startActivity(dialIntent) }
                                }
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 12.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Phone,
                                    contentDescription = copy.callDeveloperLabel,
                                    tint = noticeIconTint,
                                    modifier = Modifier.size(18.dp)
                                )
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = copy.callDeveloperLabel,
                                        fontSize = 11.5.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = noticeTitleColor,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = "${AimedCodeConstants.DEVELOPER_NAME} • \u2066${AimedCodeConstants.DEVELOPER_PHONE}\u2069",
                                        fontSize = 11.sp,
                                        color = noticeBodyColor,
                                        style = androidx.compose.ui.text.TextStyle(
                                            textDirection = androidx.compose.ui.text.style.TextDirection.Ltr
                                        ),
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }
                    }
                }

                // New school year input
                OutlinedTextField(
                    value = newYearInput,
                    onValueChange = {
                        newYearInput = it
                        errorMsg = null
                    },
                    label = { Text(copy.newYearLabel, fontSize = 12.sp) },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Rounded.CalendarMonth,
                            contentDescription = null,
                            tint = accentColor
                        )
                    },
                    colors = fieldColors,
                    textStyle = ltrInputTextStyle(),
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("new_school_year_input")
                )

                // Secret developer reactivation code input
                OutlinedTextField(
                    value = authCodeInput,
                    onValueChange = {
                        authCodeInput = it
                        errorMsg = null
                    },
                    label = { Text(copy.authCodeLabel, fontSize = 12.sp) },
                    placeholder = { Text(copy.authCodePlaceholder, fontSize = 13.sp) },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Rounded.Key,
                            contentDescription = null,
                            tint = accentColor
                        )
                    },
                    trailingIcon = {
                        IconButton(onClick = { showCode = !showCode }) {
                            Icon(
                                imageVector = if (showCode) Icons.Rounded.VisibilityOff else Icons.Rounded.Visibility,
                                contentDescription = if (showCode) copy.hideCodeDesc else copy.showCodeDesc,
                                tint = mutedColor
                            )
                        }
                    },
                    visualTransformation = if (showCode) VisualTransformation.None else PasswordVisualTransformation(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                    colors = fieldColors,
                    textStyle = ltrInputTextStyle(),
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("new_school_year_auth_code_input")
                )

                // Existing school years history trace
                if (existingYears.isNotEmpty()) {
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.History,
                                contentDescription = null,
                                tint = mutedColor,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = copy.historyTitle,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = mutedColor
                            )
                        }
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            existingYears.forEach { yr ->
                                val badgeBg = when {
                                    yr.isActive && isDark -> Color(0xFF103223)
                                    yr.isActive -> Color(0xFFDCFCE7)
                                    isDark -> Color(0xFF243044)
                                    else -> Color(0xFFF1F5F9)
                                }
                                val badgeFg = when {
                                    yr.isActive && isDark -> Color(0xFF6EE7B7)
                                    yr.isActive -> Color(0xFF15803D)
                                    isDark -> Color(0xFFCBD5E1)
                                    else -> Color(0xFF475569)
                                }
                                val badgeBorder = when {
                                    yr.isActive && isDark -> Color(0xFF34D399).copy(alpha = 0.45f)
                                    yr.isActive -> Color(0xFF86EFAC)
                                    isDark -> Color.White.copy(alpha = 0.12f)
                                    else -> Color(0xFFE2E8F0)
                                }
                                Surface(
                                    shape = RoundedCornerShape(50),
                                    color = badgeBg,
                                    border = BorderStroke(1.dp, badgeBorder)
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        if (yr.isActive) {
                                            Icon(
                                                imageVector = Icons.Rounded.CheckCircle,
                                                contentDescription = null,
                                                tint = badgeFg,
                                                modifier = Modifier.size(13.dp)
                                            )
                                        }
                                        Text(
                                            text = "${yr.label} • ${if (yr.isActive) copy.activeBadge else copy.archivedBadge}",
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.SemiBold,
                                            color = badgeFg
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                // Inline error banner
                AnimatedVisibility(visible = errorMsg != null) {
                    errorMsg?.let { err ->
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = if (isDark) Color(0xFF3B1A1E) else Color(0xFFFEF2F2),
                            border = BorderStroke(
                                1.dp,
                                if (isDark) Color(0xFFF87171).copy(alpha = 0.5f) else Color(0xFFFECACA)
                            ),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Warning,
                                    contentDescription = null,
                                    tint = if (isDark) Color(0xFFF87171) else Color(0xFFDC2626),
                                    modifier = Modifier.size(16.dp)
                                )
                                Text(
                                    text = err,
                                    fontSize = 11.5.sp,
                                    color = if (isDark) Color(0xFFFCA5A5) else Color(0xFFB91C1C),
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val normalized = SchoolYearManager.normalizeLabel(newYearInput)
                    when {
                        !SchoolYearManager.isValidLabel(normalized) -> {
                            errorMsg = copy.errInvalidYear
                        }
                        normalized.equals(SchoolYearManager.normalizeLabel(currentActiveYear), ignoreCase = true) -> {
                            errorMsg = copy.errAlreadyActive
                        }
                        authCodeInput.isBlank() -> {
                            errorMsg = copy.errCodeRequired
                        }
                        !SchoolYearManager.verifyDeveloperReactivationCode(authCodeInput) -> {
                            errorMsg = copy.errCodeInvalid
                        }
                        else -> {
                            errorMsg = null
                            onAuthorizedCreate(normalized)
                        }
                    }
                },
                colors = ButtonDefaults.buttonColors(
                    containerColor = accentColor,
                    contentColor = if (isDark) Color(0xFF0B1120) else Color.White
                ),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .testTag("new_school_year_confirm_button")
            ) {
                Text(copy.confirmBtn, fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(
                onClick = onDismiss,
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .testTag("new_school_year_cancel_button")
            ) {
                Text(copy.cancelBtn, color = mutedColor)
            }
        }
    )
}
