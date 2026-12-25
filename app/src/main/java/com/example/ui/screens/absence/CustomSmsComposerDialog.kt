package com.example.ui.screens.absence

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Phone
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Send
import androidx.compose.material.icons.rounded.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import com.example.ui.components.bidiInputTextStyle
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.absence.AbsenceAnalytics
import com.example.data.local.entity.SchoolClassEntity
import com.example.data.local.entity.StudentEntity

private data class EventSmsPreset(
    val label: String,
    val body: String
)

private val DefaultEventPresets = listOf(
    EventSmsPreset(
        label = "Réunion parents",
        body = "Chers parents de {NOM_ELEVE} ({CLASSE}), vous êtes conviés à une réunion d'information le {DATE}. Votre présence est souhaitée. L'administration."
    ),
    EventSmsPreset(
        label = "Événement / Sortie",
        body = "Chers parents de {NOM_ELEVE} ({CLASSE}), une sortie scolaire est prévue le {DATE}. Merci de contacter l'administration pour confirmation."
    ),
    EventSmsPreset(
        label = "Convocation",
        body = "Chers parents de {NOM_ELEVE} ({CLASSE}), merci de vous présenter à l'administration concernant votre enfant dès le {DATE}."
    ),
    EventSmsPreset(
        label = "Rappel",
        body = "Information importante concernant {NOM_ELEVE} ({CLASSE}) en date du {DATE}. Merci de vérifier le cahier de liaison."
    ),
    EventSmsPreset(
        label = "Message libre",
        body = ""
    )
)

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun CustomSmsComposerDialog(
    students: List<StudentEntity>,
    classes: List<SchoolClassEntity>,
    selectedDateKey: String,
    canSendSms: Boolean,
    isSending: Boolean,
    onDismiss: () -> Unit,
    onSubmit: (selectedStudents: List<StudentEntity>, messageTemplate: String, eventLabel: String, sendImmediately: Boolean, messageLanguageCode: String) -> Unit
) {
    val s = LocalAbsenceStrings.current
    val x = LocalAbsenceExtraStrings.current
    val c = LocalAbsColors.current

    var messageLangCode by remember(s.languageCode) { mutableStateOf(s.languageCode.uppercase()) }
    val msgX = remember(messageLangCode) {
        absenceExtraStringsForLanguage(messageLangCode)
    }
    val msgLocale = remember(messageLangCode) {
        when (messageLangCode) {
            "AR" -> java.util.Locale("ar", "DZ")
            "EN" -> java.util.Locale.ENGLISH
            else -> java.util.Locale.FRANCE
        }
    }

    var step by remember { mutableIntStateOf(0) } // 0 = Destinataires, 1 = Message
    var classFilter by remember { mutableStateOf<String?>(null) }
    var searchQuery by remember { mutableStateOf("") }
    var selectedIds by remember { mutableStateOf(setOf<Int>()) }
    var selectedPresetKey by remember { mutableStateOf(msgX.customSmsPresets.first().key) }
    var messageBody by remember { mutableStateOf(msgX.customSmsPresets.first().body) }

    val activePreset = remember(msgX, selectedPresetKey) {
        msgX.customSmsPresets.firstOrNull { it.key == selectedPresetKey } ?: msgX.customSmsPresets.first()
    }

    val sortedStudents = remember(students) {
        students.filter { it.isActive }.sortedBy { "${it.className}|${it.displayFullName}" }
    }
    val filteredStudents = remember(sortedStudents, classFilter, searchQuery) {
        sortedStudents.filter { stu ->
            val matchClass = classFilter == null || stu.className == classFilter
            val matchQuery = searchQuery.isBlank() ||
                stu.displayFullName.contains(searchQuery, ignoreCase = true) ||
                stu.className.contains(searchQuery, ignoreCase = true) ||
                stu.referenceId.contains(searchQuery, ignoreCase = true)
            matchClass && matchQuery
        }
    }
    val selectedStudents = remember(sortedStudents, selectedIds) {
        sortedStudents.filter { it.id in selectedIds }
    }
    val validPhoneCount = remember(selectedStudents) {
        selectedStudents.count { it.hasValidParentPhone }
    }
    val missingPhoneCount = selectedStudents.size - validPhoneCount

    val previewText = remember(messageBody, selectedStudents, selectedDateKey, messageLangCode) {
        val sample = selectedStudents.firstOrNull()
        val sampleName = sample?.displayFullName ?: msgX.customSmsSampleName
        val sampleClass = sample?.className ?: "1AM 1"
        messageBody.trim()
            .replace("{NOM_ELEVE}", sampleName)
            .replace("{CLASSE}", sampleClass)
            .replace("{DATE}", AbsenceAnalytics.formatDate(selectedDateKey, msgLocale))
    }

    val chipColors = FilterChipDefaults.filterChipColors(
        selectedContainerColor = AbsColors.PurplePrimary,
        selectedLabelColor = Color.White,
        containerColor = c.card,
        labelColor = c.textPrimary
    )
    val textFieldColors = OutlinedTextFieldDefaults.colors(
        focusedBorderColor = AbsColors.PurplePrimary,
        unfocusedBorderColor = c.border,
        focusedContainerColor = c.card,
        unfocusedContainerColor = c.card,
        focusedTextColor = c.textPrimary,
        unfocusedTextColor = c.textPrimary,
        focusedPlaceholderColor = c.textSecondary,
        unfocusedPlaceholderColor = c.textSecondary,
        cursorColor = AbsColors.PurplePrimary
    )

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            color = c.bg,
            modifier = Modifier.fillMaxSize()
        ) {
            Column(modifier = Modifier.fillMaxSize()) {
                // Purple header
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(AbsColors.HeaderGradient)
                        .statusBarsPadding()
                        .padding(horizontal = 8.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(onClick = onDismiss, modifier = Modifier.testTag("custom_sms_close_btn")) {
                        Icon(Icons.Rounded.Close, contentDescription = x.closeDesc, tint = Color.White)
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = x.customSmsTitle,
                            color = Color.White,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.ExtraBold
                        )
                        Text(
                            text = String.format(s.locale, x.customSmsSubtitleFmt, selectedStudents.size, validPhoneCount),
                            color = Color.White.copy(alpha = 0.85f),
                            fontSize = 11.sp
                        )
                    }
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = Color.White.copy(alpha = 0.2f),
                        modifier = Modifier.padding(end = 8.dp)
                    ) {
                        Text(
                            text = "${selectedStudents.size}",
                            color = Color.White,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 13.sp,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        )
                    }
                }

                // Step switcher
                Surface(
                    color = c.card,
                    border = BorderStroke(1.dp, c.border),
                    shape = RoundedCornerShape(50),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 12.dp)
                ) {
                    Row(modifier = Modifier.padding(4.dp), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        listOf(
                            0 to String.format(s.locale, x.customSmsStepStudentsFmt, selectedStudents.size),
                            1 to x.customSmsStepMessage
                        ).forEach { (idx, lbl) ->
                            val active = step == idx
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = if (active) AbsColors.PurplePrimary else Color.Transparent,
                                modifier = Modifier
                                    .weight(1f)
                                    .heightIn(min = 44.dp)
                                    .clip(RoundedCornerShape(50))
                                    .clickable { step = idx }
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Text(
                                        text = lbl,
                                        color = if (active) Color.White else c.textSecondary,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 13.sp
                                    )
                                }
                            }
                        }
                    }
                }

                if (step == 0) {
                    // Student selector
                    Column(modifier = Modifier.weight(1f).fillMaxWidth()) {
                        OutlinedTextField(
                            value = searchQuery,
                            onValueChange = { searchQuery = it },
                            placeholder = { Text(x.searchStudentOrClassPlaceholder, fontSize = 13.sp) },
                            leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null, tint = c.purpleText) },
                            textStyle = bidiInputTextStyle(searchQuery),
                            singleLine = true,
                            shape = RoundedCornerShape(16.dp),
                            colors = textFieldColors,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp)
                                .testTag("custom_sms_search_field")
                        )

                        Spacer(Modifier.height(8.dp))

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState())
                                .padding(horizontal = 14.dp),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            FilterChip(
                                selected = classFilter == null,
                                onClick = { classFilter = null },
                                label = { Text(s.allClasses, fontSize = 12.sp) },
                                shape = RoundedCornerShape(50),
                                colors = chipColors,
                                modifier = Modifier.heightIn(min = 48.dp)
                            )
                            classes.forEach { cls ->
                                val active = classFilter == cls.name
                                FilterChip(
                                    selected = active,
                                    onClick = { classFilter = if (active) null else cls.name },
                                    label = { Text(cls.name, fontSize = 12.sp) },
                                    shape = RoundedCornerShape(50),
                                    colors = chipColors,
                                    modifier = Modifier.heightIn(min = 48.dp)
                                )
                            }
                        }

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 2.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = String.format(s.locale, x.customSmsShownCountFmt, filteredStudents.size),
                                fontSize = 12.sp,
                                color = c.textSecondary,
                                fontWeight = FontWeight.SemiBold
                            )
                            Row {
                                TextButton(
                                    onClick = {
                                        selectedIds = selectedIds + filteredStudents.map { it.id }
                                    },
                                    modifier = Modifier.heightIn(min = 48.dp)
                                ) {
                                    Text(x.selectAllShort, fontWeight = FontWeight.Bold, color = c.purpleText)
                                }
                                TextButton(
                                    onClick = {
                                        selectedIds = selectedIds - filteredStudents.map { it.id }.toSet()
                                    },
                                    modifier = Modifier.heightIn(min = 48.dp)
                                ) {
                                    Text(x.noneShort, color = c.textSecondary)
                                }
                            }
                        }

                        LazyColumn(
                            modifier = Modifier.weight(1f).fillMaxWidth(),
                            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            items(filteredStudents, key = { it.id }) { stu ->
                                val isChecked = stu.id in selectedIds
                                Surface(
                                    shape = RoundedCornerShape(16.dp),
                                    color = if (isChecked) c.purpleSoft else c.card,
                                    border = BorderStroke(
                                        width = if (isChecked) 1.5.dp else 1.dp,
                                        color = if (isChecked) AbsColors.PurplePrimary else c.border
                                    ),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(16.dp))
                                        .clickable {
                                            selectedIds = if (isChecked) selectedIds - stu.id else selectedIds + stu.id
                                        }
                                        .testTag("custom_sms_student_${stu.id}")
                                ) {
                                    Row(
                                        modifier = Modifier.padding(12.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(28.dp)
                                                .clip(CircleShape)
                                                .background(
                                                    if (isChecked) AbsColors.PurplePrimary else c.surfaceSubtle
                                                ),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            if (isChecked) {
                                                Icon(
                                                    Icons.Rounded.Check,
                                                    contentDescription = x.customSmsSelectedDesc,
                                                    tint = Color.White,
                                                    modifier = Modifier.size(16.dp)
                                                )
                                            }
                                        }
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = stu.displayFullName,
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 14.sp,
                                                color = c.textPrimary,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                            Text(
                                                text = "${stu.className} • ${if (stu.hasValidParentPhone) stu.normalizedParentPhone else x.missingGuardianPhone}",
                                                fontSize = 11.sp,
                                                color = if (stu.hasValidParentPhone) c.textSecondary else c.redText
                                            )
                                        }
                                        Icon(
                                            imageVector = if (stu.hasValidParentPhone) Icons.Rounded.Phone else Icons.Rounded.Warning,
                                            contentDescription = null,
                                            tint = if (stu.hasValidParentPhone) AbsColors.GreenSolid else c.redText,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                } else {
                    // Message composer
                    LazyColumn(
                        modifier = Modifier.weight(1f).fillMaxWidth(),
                        contentPadding = PaddingValues(14.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        if (missingPhoneCount > 0) {
                            item {
                                Surface(
                                    shape = RoundedCornerShape(14.dp),
                                    color = c.redSoft,
                                    border = BorderStroke(1.dp, c.redText.copy(alpha = 0.25f)),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Row(
                                        modifier = Modifier.padding(12.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Icon(Icons.Rounded.Warning, contentDescription = null, tint = c.redText, modifier = Modifier.size(18.dp))
                                        Text(
                                            text = String.format(s.locale, x.customSmsMissingBannerFmt, missingPhoneCount),
                                            fontSize = 12.sp,
                                            color = c.redText,
                                            fontWeight = FontWeight.SemiBold
                                        )
                                    }
                                }
                            }
                        }

                        // Compact Message Language Selector (FR / العربية)
                        item {
                            Surface(
                                shape = RoundedCornerShape(16.dp),
                                color = c.card,
                                border = BorderStroke(1.dp, c.border),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(
                                        text = x.customSmsMsgLangLabel,
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = c.textPrimary
                                    )
                                    Surface(
                                        shape = RoundedCornerShape(50),
                                        color = c.surfaceSubtle
                                    ) {
                                        Row(modifier = Modifier.padding(3.dp)) {
                                            listOf("FR" to "FR", "EN" to "EN", "AR" to "العربية").forEach { (code, lbl) ->
                                                val sel = messageLangCode == code
                                                Surface(
                                                    shape = RoundedCornerShape(50),
                                                    color = if (sel) AbsColors.PurplePrimary else Color.Transparent,
                                                    modifier = Modifier
                                                        .heightIn(min = 48.dp)
                                                        .clip(RoundedCornerShape(50))
                                                        .clickable {
                                                            if (messageLangCode != code) {
                                                                val oldPreset = msgX.customSmsPresets.firstOrNull { it.key == selectedPresetKey }
                                                                val wasDefault = oldPreset != null && messageBody.trim() == oldPreset.body.trim()
                                                                messageLangCode = code
                                                                val nextX = absenceExtraStringsForLanguage(code)
                                                                if (wasDefault || messageBody.isBlank()) {
                                                                    val nextPreset = nextX.customSmsPresets.firstOrNull { it.key == selectedPresetKey }
                                                                    if (nextPreset != null) messageBody = nextPreset.body
                                                                }
                                                            }
                                                        }
                                                        .testTag("custom_sms_lang_${code.lowercase()}")
                                                ) {
                                                    Box(
                                                        contentAlignment = Alignment.Center,
                                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)
                                                    ) {
                                                        Text(
                                                            text = lbl,
                                                            fontSize = 12.sp,
                                                            fontWeight = FontWeight.Bold,
                                                            color = if (sel) Color.White else c.textSecondary
                                                        )
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        item {
                            Text(
                                x.customSmsPresetTitle,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = c.textPrimary
                            )
                            Spacer(Modifier.height(6.dp))
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                msgX.customSmsPresets.forEach { preset ->
                                    val active = selectedPresetKey == preset.key
                                    FilterChip(
                                        selected = active,
                                        onClick = {
                                            selectedPresetKey = preset.key
                                            if (preset.body.isNotEmpty()) {
                                                messageBody = preset.body
                                            }
                                        },
                                        label = { Text(preset.label, fontSize = 12.sp) },
                                        shape = RoundedCornerShape(50),
                                        colors = chipColors,
                                        modifier = Modifier.heightIn(min = 48.dp)
                                    )
                                }
                            }
                        }

                        item {
                            Text(
                                x.customSmsMessageLabel,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = c.textPrimary
                            )
                            Spacer(Modifier.height(6.dp))
                            OutlinedTextField(
                                value = messageBody,
                                onValueChange = { messageBody = it },
                                placeholder = { Text(msgX.customSmsMessagePlaceholder) },
                                textStyle = bidiInputTextStyle(messageBody),
                                minLines = 4,
                                maxLines = 7,
                                shape = RoundedCornerShape(16.dp),
                                colors = textFieldColors,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("custom_sms_message_field")
                            )
                            Spacer(Modifier.height(6.dp))
                            Text(
                                text = x.smsTokenHintHeader,
                                fontSize = 11.sp,
                                color = c.textSecondary
                            )
                            Spacer(Modifier.height(4.dp))
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                listOf(
                                    "{NOM_ELEVE}" to x.smsTokenNameDesc,
                                    "{CLASSE}" to x.smsTokenClassDesc,
                                    "{DATE}" to x.smsTokenDateDesc
                                ).forEach { (token, desc) ->
                                    Surface(
                                        shape = RoundedCornerShape(50),
                                        color = c.purpleSoft,
                                        modifier = Modifier
                                            .heightIn(min = 40.dp)
                                            .clip(RoundedCornerShape(50))
                                            .clickable {
                                                messageBody = if (messageBody.isBlank()) token else "$messageBody $token"
                                            }
                                    ) {
                                        Box(
                                            contentAlignment = Alignment.Center,
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                        ) {
                                            Text(
                                                text = "+ $desc",
                                                fontSize = 11.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = c.purpleText
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        if (previewText.isNotBlank()) {
                            item {
                                Surface(
                                    shape = RoundedCornerShape(18.dp),
                                    color = c.surfaceSubtle,
                                    border = BorderStroke(1.dp, c.border),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Column(
                                        modifier = Modifier.padding(14.dp),
                                        verticalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        Text(
                                            text = String.format(
                                                s.locale,
                                                x.customSmsPreviewHeaderFmt,
                                                selectedStudents.firstOrNull()?.displayFullName ?: x.customSmsExampleLabel
                                            ),
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = c.purpleText
                                        )
                                        Text(
                                            text = previewText,
                                            fontSize = 13.sp,
                                            lineHeight = 19.sp,
                                            color = c.textPrimary
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                // Bottom action bar
                Surface(
                    color = c.card,
                    shadowElevation = 8.dp,
                    border = BorderStroke(1.dp, c.border),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .navigationBarsPadding()
                            .padding(horizontal = 14.dp, vertical = 12.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        if (step == 0) {
                            Button(
                                onClick = { step = 1 },
                                enabled = selectedStudents.isNotEmpty(),
                                shape = RoundedCornerShape(14.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = AbsColors.PurplePrimary),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(min = 50.dp)
                                    .testTag("custom_sms_next_btn")
                            ) {
                                Text(
                                    text = String.format(s.locale, x.customSmsNextBtnFmt, selectedStudents.size),
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 14.sp
                                )
                            }
                        } else {
                            OutlinedButton(
                                onClick = {
                                    onSubmit(selectedStudents, messageBody, activePreset.label, false, messageLangCode)
                                },
                                enabled = selectedStudents.isNotEmpty() && messageBody.isNotBlank() && !isSending,
                                shape = RoundedCornerShape(14.dp),
                                border = BorderStroke(1.dp, c.purpleText.copy(alpha = 0.5f)),
                                colors = ButtonDefaults.outlinedButtonColors(contentColor = c.purpleText),
                                modifier = Modifier
                                    .weight(1f)
                                    .heightIn(min = 50.dp)
                                    .testTag("custom_sms_queue_btn")
                            ) {
                                Text(x.customSmsQueueBtn, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                            }
                            Button(
                                onClick = {
                                    onSubmit(selectedStudents, messageBody, activePreset.label, true, messageLangCode)
                                },
                                enabled = canSendSms && selectedStudents.isNotEmpty() && messageBody.isNotBlank() && !isSending,
                                shape = RoundedCornerShape(14.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = AbsColors.PurplePrimary),
                                modifier = Modifier
                                    .weight(1.2f)
                                    .heightIn(min = 50.dp)
                                    .testTag("custom_sms_send_btn")
                            ) {
                                Icon(Icons.Rounded.Send, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(6.dp))
                                Text(String.format(s.locale, x.customSmsSendBtnFmt, selectedStudents.size), fontWeight = FontWeight.ExtraBold, fontSize = 13.sp)
                            }
                        }
                    }
                }
            }
        }
    }
}
