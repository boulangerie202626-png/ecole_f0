package com.example.ui.screens.absence

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.ui.graphics.graphicsLayer
import com.example.ui.motion.HorizonMotion
import com.example.ui.motion.LocalReducedMotion
import com.example.ui.motion.pressBounceClickable
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.MoreVert
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import com.example.ui.components.bidiInputTextStyle
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.absence.AbsenceAnalytics
import com.example.data.local.AppSettings
import com.example.data.local.entity.SchoolClassEntity
import com.example.data.local.entity.StudentEntity
import com.example.data.local.entity.absence.AbsenceRecordEntity
import com.example.data.local.entity.absence.AbsenceStatus
import com.example.data.local.entity.absence.AttendanceCallEntity
import com.example.data.local.entity.absence.CallState
import com.example.data.local.entity.absence.SessionEntity
import com.example.metrics.PerformanceMetricsTracker
import com.example.ui.components.CheckInInputMode
import com.example.ui.components.StudentAvatar
import com.example.vision.FaceRecognitionEngine
import kotlinx.coroutines.launch

@Composable
fun RollCallSessionScreen(
    schoolClass: SchoolClassEntity,
    dateKey: String,
    session: SessionEntity,
    students: List<StudentEntity>,
    allStudents: List<StudentEntity> = students,
    settings: AppSettings = AppSettings(),
    faceEngine: FaceRecognitionEngine? = null,
    metricsTracker: PerformanceMetricsTracker = remember { PerformanceMetricsTracker() },
    existingCall: AttendanceCallEntity?,
    existingRecords: List<AbsenceRecordEntity>,
    onBack: () -> Unit,
    onOpenStudentDetail: (StudentEntity) -> Unit,
    onSaveCall: (
        statusByStudentId: Map<Int, String>,
        observationByStudentId: Map<Int, String>,
        validateNow: Boolean,
        notes: String
    ) -> Unit
) {
    val s = LocalAbsenceStrings.current
    val x = LocalAbsenceExtraStrings.current
    val c = LocalAbsColors.current
    val existingRecMap = remember(existingRecords) { existingRecords.associateBy { it.studentId } }
    val statusMap = remember(schoolClass.name, dateKey, session.id, existingRecords) {
        mutableStateMapOf<Int, String>().apply {
            students.forEach { stu ->
                val savedStatus = existingRecMap[stu.id]?.status
                put(
                    stu.id,
                    if (savedStatus.isNullOrBlank()) {
                        AbsenceStatus.UNSPECIFIED
                    } else {
                        savedStatus
                    }
                )
            }
        }
    }
    val obsMap = remember(schoolClass.name, dateKey, session.id, existingRecords) {
        mutableStateMapOf<Int, String>().apply {
            students.forEach { stu ->
                put(stu.id, existingRecMap[stu.id]?.observation.orEmpty())
            }
        }
    }
    var searchQuery by remember { mutableStateOf("") }
    var showSearch by remember { mutableStateOf(false) }
    var expandedStudentId by remember { mutableStateOf<Int?>(null) }
    var callNotes by remember(existingCall?.id) { mutableStateOf(existingCall?.notes.orEmpty()) }
    var showValidateDialog by remember { mutableStateOf(false) }
    var obsDialogStudent by remember { mutableStateOf<StudentEntity?>(null) }

    // Multi-select batch assignment state
    var isSelectionMode by remember(schoolClass.name, dateKey, session.id) { mutableStateOf(false) }
    var selectedIds by remember(schoolClass.name, dateKey, session.id) { mutableStateOf(emptySet<Int>()) }
    // Check-in input mode: Faciale / Code QR / Manuel
    var inputMode by rememberSaveable(schoolClass.name, dateKey, session.id) {
        mutableStateOf(CheckInInputMode.MANUAL)
    }
    var scanTargetStatus by rememberSaveable(schoolClass.name, dateKey, session.id) {
        mutableStateOf(AbsenceStatus.PRESENT)
    }
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    val haptics = LocalHapticFeedback.current

    fun exitSelectionMode() {
        isSelectionMode = false
        selectedIds = emptySet()
    }

    fun toggleStudentSelection(studentId: Int) {
        selectedIds = if (studentId in selectedIds) selectedIds - studentId else selectedIds + studentId
    }

    fun applyBatchStatus(newStatus: String, label: String) {
        val targets = selectedIds
        if (targets.isEmpty()) return
        targets.forEach { id -> statusMap[id] = newStatus }
        haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
        val count = targets.size
        exitSelectionMode()
        scope.launch {
            snackbarHostState.currentSnackbarData?.dismiss()
            snackbarHostState.showSnackbar(
                message = if (count > 1) String.format(s.locale, x.rcBatchAppliedManyFmt, count, label)
                else String.format(s.locale, x.rcBatchAppliedOneFmt, label),
                duration = SnackbarDuration.Short
            )
        }
    }

    BackHandler(enabled = isSelectionMode) {
        exitSelectionMode()
    }

    val filteredStudents = remember(students, searchQuery) {
        if (searchQuery.isBlank()) students.sortedBy { it.displayFullName }
        else students.filter {
            it.displayFullName.contains(searchQuery, ignoreCase = true) ||
                it.referenceId.contains(searchQuery, ignoreCase = true)
        }.sortedBy { it.displayFullName }
    }

    val visibleStudentIds = remember(filteredStudents) { filteredStudents.map { it.id }.toSet() }
    val allVisibleSelected = visibleStudentIds.isNotEmpty() && visibleStudentIds.all { it in selectedIds }

    val presentCount = students.count { statusMap[it.id] == AbsenceStatus.PRESENT }
    val absentCount = students.count { statusMap[it.id] == AbsenceStatus.ABSENT }
    val lateCount = students.count { statusMap[it.id] == AbsenceStatus.LATE }
    val unspecifiedCount = students.count { (statusMap[it.id] ?: AbsenceStatus.UNSPECIFIED) == AbsenceStatus.UNSPECIFIED }
    val isValidated = existingCall?.status == CallState.COMPLETED

    val declareRestPresentLabel = when (s.languageCode.uppercase()) {
        "AR" -> "إعلان البقية حاضرين ($unspecifiedCount)"
        "EN" -> "Mark rest present ($unspecifiedCount)"
        else -> "Déclarer le reste présents ($unspecifiedCount)"
    }
    val declareHintText = when (s.languageCode.uppercase()) {
        "AR" -> "اضغط على التلميذ لتحديده غائباً أو متأخراً، ثم اضغط إعلان البقية حاضرين."
        "EN" -> "Tap a student to mark Absent or Late, then tap Mark rest present."
        else -> "Touchez un élève pour le marquer Absent ou en Retard, puis déclarez le reste présent."
    }

    fun declareRestPresent() {
        var changed = 0
        students.forEach { stu ->
            val current = statusMap[stu.id] ?: AbsenceStatus.UNSPECIFIED
            if (current == AbsenceStatus.UNSPECIFIED) {
                statusMap[stu.id] = AbsenceStatus.PRESENT
                changed++
            }
        }
        if (changed > 0) {
            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
            scope.launch {
                snackbarHostState.currentSnackbarData?.dismiss()
                snackbarHostState.showSnackbar(
                    message = when (s.languageCode.uppercase()) {
                        "AR" -> "تم تسجيل $changed تلميذ كحاضر"
                        "EN" -> "$changed student(s) marked present"
                        else -> "$changed élève(s) déclaré(s) présent(s)"
                    },
                    duration = SnackbarDuration.Short
                )
            }
        }
    }

    fun buildResolvedStatusMap(fillRemainingAsPresent: Boolean = false): Map<Int, String> = buildMap {
        students.forEach { stu ->
            val raw = statusMap[stu.id]
            val resolved = when {
                !raw.isNullOrBlank() && raw != AbsenceStatus.UNSPECIFIED -> raw
                fillRemainingAsPresent -> AbsenceStatus.PRESENT
                else -> AbsenceStatus.UNSPECIFIED
            }
            put(stu.id, resolved)
        }
    }

    Box(modifier = Modifier.fillMaxSize().background(c.bg)) {
        Column(modifier = Modifier.fillMaxSize()) {
            // Royal Purple Top Bar matching screenshot
            AbsTopBar(
                title = String.format(s.locale, x.rcSessionTitleFmt, schoolClass.name),
                onBack = onBack,
                rightIcon = Icons.Rounded.Home,
                rightContentDescription = x.rcHomeAbsencesDesc,
                onRightClick = onBack
            )

            // Summary strip with 4 mini tinted badges
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = c.card,
                border = BorderStroke(1.dp, c.border),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 10.dp)
            ) {
                Column(
                    modifier = Modifier.padding(10.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Icon(Icons.Rounded.Groups, contentDescription = null, tint = c.purpleText, modifier = Modifier.size(22.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        RollCallMiniBadge("${students.size}", x.rcMiniStudents, c.blueSoft, c.textPrimary, Modifier.weight(1f))
                        RollCallMiniBadge("$presentCount", x.rcMiniPresent, c.greenSoft, c.greenText, Modifier.weight(1f))
                        RollCallMiniBadge("$absentCount", x.rcMiniAbsent, c.redSoft, c.redText, Modifier.weight(1f))
                        RollCallMiniBadge("$lateCount", x.rcMiniLate, c.orangeSoft, c.orangeText, Modifier.weight(1f))
                    }
                }
            }

            // 3-mode attendance selector: Faciale / Code QR / Manuel
            AbsenceModeSelectorBar(
                selectedMode = inputMode,
                onModeSelected = { next ->
                    inputMode = next
                    if (next != CheckInInputMode.MANUAL) {
                        exitSelectionMode()
                        expandedStudentId = null
                    }
                },
                modifier = Modifier.padding(start = 12.dp, end = 12.dp, bottom = 8.dp)
            )

            // Live QR / Facial Scanner body when not in Manual mode
            if (inputMode != CheckInInputMode.MANUAL) {
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = 12.dp, vertical = 4.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    AbsenceScannerPanel(
                        mode = inputMode,
                        candidateStudents = students,
                        allStudents = allStudents,
                        targetStatus = scanTargetStatus,
                        onTargetStatusChange = { scanTargetStatus = it },
                        settings = settings,
                        faceEngine = faceEngine,
                        metricsTracker = metricsTracker,
                        restrictedClassName = schoolClass.name,
                        currentStatusProvider = { id -> statusMap[id] ?: AbsenceStatus.UNSPECIFIED },
                        onStudentMarked = { stu, statusCode, methodLabel ->
                            statusMap[stu.id] = statusCode
                            if (obsMap[stu.id].isNullOrBlank()) {
                                obsMap[stu.id] = if (s.isArabic) "مسح $methodLabel" else "Scan $methodLabel"
                            }
                        }
                    )

                    // Quick progress & switch back to manual review
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = c.surfaceSubtle,
                        border = BorderStroke(1.dp, c.border),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = String.format(s.locale, x.scanProgressFmt, students.size - unspecifiedCount, students.size),
                                fontSize = 12.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = c.purpleText
                            )
                            Text(
                                text = String.format(s.locale, x.scanRemainingNrFmt, unspecifiedCount),
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = c.textSecondary
                            )
                        }
                    }

                    TextButton(
                        onClick = { inputMode = CheckInInputMode.MANUAL },
                        modifier = Modifier
                            .align(Alignment.CenterHorizontally)
                            .heightIn(min = 48.dp)
                    ) {
                        Text(
                            text = x.scanCloseAndReviewBtn,
                            fontWeight = FontWeight.ExtraBold,
                            color = c.purpleText
                        )
                    }
                    Spacer(Modifier.size(8.dp))
                }
            } else {
            // Status Banner or Active Multi-Select Header
            if (isSelectionMode) {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = AbsColors.PurplePrimary,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp)
                        .testTag("multi_select_header_bar")
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 6.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        IconButton(
                            onClick = { exitSelectionMode() },
                            modifier = Modifier.testTag("cancel_multi_select_button")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Close,
                                contentDescription = x.rcCancelSelectionDesc,
                                tint = Color.White
                            )
                        }
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier.weight(1f)
                        ) {
                            Text(
                                text = when (selectedIds.size) {
                                    0 -> x.rcSelectModeTitle
                                    1 -> x.rcOneSelected
                                    else -> String.format(s.locale, x.rcManySelectedFmt, selectedIds.size)
                                },
                                color = Color.White,
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 14.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = if (selectedIds.isEmpty()) x.rcSelectHintEmpty else x.rcSelectHintPick,
                                color = Color.White.copy(alpha = 0.85f),
                                fontSize = 11.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        TextButton(
                            onClick = {
                                selectedIds = if (allVisibleSelected) {
                                    selectedIds - visibleStudentIds
                                } else {
                                    selectedIds + visibleStudentIds
                                }
                            },
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .testTag("select_all_toggle_button")
                        ) {
                            Text(
                                text = if (allVisibleSelected) x.noneShort else x.allShort,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = Color.White
                            )
                        }
                    }
                }
            } else {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = if (isValidated) c.blueSoft else c.greenSoft,
                    border = BorderStroke(1.dp, (if (isValidated) AbsColors.BluePrimary else AbsColors.GreenSolid).copy(alpha = 0.30f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        IconButton(onClick = { showSearch = !showSearch }) {
                            Icon(Icons.Rounded.Search, contentDescription = x.rcSearchDesc, tint = c.greenText, modifier = Modifier.size(20.dp))
                        }
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier.weight(1f)
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                Icon(
                                    imageVector = if (isValidated) Icons.Rounded.CheckCircle else Icons.Outlined.Schedule,
                                    contentDescription = null,
                                    tint = if (isValidated) c.blueText else c.greenText,
                                    modifier = Modifier.size(16.dp)
                                )
                                Text(
                                    text = if (isValidated) x.rcCallValidated else x.rcCallInProgress,
                                    color = if (isValidated) c.blueText else c.greenText,
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 13.sp
                                )
                            }
                            Text(
                                text = "${s.formatDateKey(dateKey)} • ${session.code} (${session.timeRangeFormatted})",
                                fontSize = 10.sp,
                                color = c.textSecondary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        TextButton(
                            onClick = {
                                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                students.forEach { stu -> statusMap[stu.id] = AbsenceStatus.PRESENT }
                            },
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .testTag("mark_all_present_button")
                        ) {
                            Text(x.rcMarkAllPresentShort, fontSize = 12.sp, fontWeight = FontWeight.ExtraBold, color = c.greenText)
                        }
                    }
                }
            }

            // Clear guidance banner: tap students to mark Absent/Late, then declare the rest present
            AnimatedVisibility(visible = !isSelectionMode && students.isNotEmpty() && unspecifiedCount > 0) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = c.purpleSoft.copy(alpha = if (c.isDark) 0.78f else 0.65f),
                    border = BorderStroke(1.dp, AbsColors.PurplePrimary.copy(alpha = 0.28f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 12.dp, end = 12.dp, top = 8.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(22.dp)
                                .clip(CircleShape)
                                .background(AbsColors.PurplePrimary),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Check,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(14.dp)
                            )
                        }
                        Text(
                            text = declareHintText,
                            fontSize = 11.5.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = c.purpleText,
                            lineHeight = 15.sp,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }

            // Quick multi-select controls strip
            AnimatedVisibility(visible = !isSelectionMode && students.isNotEmpty()) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 12.dp, end = 12.dp, top = 8.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = c.purpleSoft,
                        border = BorderStroke(1.dp, AbsColors.PurplePrimary.copy(alpha = 0.32f)),
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .testTag("toggle_multi_select_button")
                            .clickable(role = Role.Button) {
                                expandedStudentId = null
                                isSelectionMode = true
                            }
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.CheckCircle,
                                contentDescription = null,
                                tint = c.purpleText,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(Modifier.width(6.dp))
                            Text(
                                text = x.rcMultiSelectBtn,
                                color = c.purpleText,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }

                    if (unspecifiedCount > 0) {
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = c.card,
                            border = BorderStroke(1.dp, c.border),
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .testTag("select_unspecified_button")
                                .clickable(role = Role.Button) {
                                    expandedStudentId = null
                                    selectedIds = students
                                        .filter { (statusMap[it.id] ?: AbsenceStatus.UNSPECIFIED) == AbsenceStatus.UNSPECIFIED }
                                        .map { it.id }
                                        .toSet()
                                    isSelectionMode = true
                                }
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(8.dp)
                                        .clip(CircleShape)
                                        .background(AbsColors.GraySolid)
                                )
                                Text(
                                    text = String.format(s.locale, x.rcUnspecifiedShortFmt, unspecifiedCount),
                                    color = c.grayText,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1
                                )
                            }
                        }
                    }
                }
            }

            // Show search toggle chip in selection mode too when search isn't visible
            if (isSelectionMode && !showSearch) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 12.dp, end = 12.dp, top = 6.dp),
                    horizontalArrangement = Arrangement.End
                ) {
                    TextButton(
                        onClick = { showSearch = true },
                        modifier = Modifier.heightIn(min = 48.dp)
                    ) {
                        Icon(Icons.Rounded.Search, contentDescription = null, tint = c.purpleText, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text(x.rcFilterBtn, color = c.purpleText, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                    }
                }
            }

            AnimatedVisibility(visible = showSearch) {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    placeholder = { Text(x.rcSearchStudentPlaceholder) },
                    leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
                    trailingIcon = {
                        if (searchQuery.isNotEmpty() || isSelectionMode) {
                            IconButton(
                                onClick = {
                                    if (searchQuery.isNotEmpty()) searchQuery = "" else showSearch = false
                                }
                            ) {
                                Icon(Icons.Rounded.Close, contentDescription = x.clearSearchDesc)
                            }
                        }
                    },
                    textStyle = bidiInputTextStyle(searchQuery),
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 6.dp)
                )
            }

            // Student list matching screenshot
            LazyColumn(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(filteredStudents, key = { it.id }) { stu ->
                    val currentStatus = statusMap[stu.id] ?: AbsenceStatus.UNSPECIFIED
                    val obs = obsMap[stu.id].orEmpty()
                    val isExpanded = !isSelectionMode && expandedStudentId == stu.id
                    val isSelected = stu.id in selectedIds
                    RollCallCleanRow(
                        student = stu,
                        status = currentStatus,
                        observation = obs,
                        expanded = isExpanded,
                        selectionMode = isSelectionMode,
                        selected = isSelected,
                        onToggleSelect = { toggleStudentSelection(stu.id) },
                        onEnterSelection = {
                            haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                            expandedStudentId = null
                            isSelectionMode = true
                            selectedIds = selectedIds + stu.id
                        },
                        onQuickToggleAbsent = {
                            val next = when (currentStatus) {
                                AbsenceStatus.UNSPECIFIED -> AbsenceStatus.ABSENT
                                AbsenceStatus.ABSENT -> AbsenceStatus.LATE
                                AbsenceStatus.LATE -> AbsenceStatus.UNSPECIFIED
                                else -> AbsenceStatus.ABSENT
                            }
                            statusMap[stu.id] = next
                            expandedStudentId = null
                            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        },
                        onToggleExpand = {
                            expandedStudentId = if (isExpanded) null else stu.id
                        },
                        onSelectStatus = { newStatus ->
                            statusMap[stu.id] = newStatus
                            expandedStudentId = null
                            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        },
                        onOpenProfile = { onOpenStudentDetail(stu) },
                        onOpenObservation = { obsDialogStudent = stu }
                    )
                }

                item {
                    OutlinedTextField(
                        value = callNotes,
                        onValueChange = { callNotes = it },
                        label = { Text(x.rcSessionNoteLabel) },
                        textStyle = bidiInputTextStyle(callNotes),
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 6.dp)
                    )
                }
            }
            }

            // Sticky bottom bar: either Batch Status Assignment or Validate Call
            Surface(
                color = c.bottomBarBg,
                shadowElevation = if (c.isDark) 4.dp else 8.dp,
                border = if (c.isDark) BorderStroke(1.dp, c.border) else null,
                modifier = Modifier.fillMaxWidth()
            ) {
                if (isSelectionMode) {
                    BatchStatusActionBar(
                        selectedCount = selectedIds.size,
                        onApplyStatus = { code, label -> applyBatchStatus(code, label) }
                    )
                } else {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .navigationBarsPadding()
                            .padding(horizontal = 14.dp, vertical = 10.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        AnimatedVisibility(visible = unspecifiedCount > 0) {
                            Button(
                                onClick = { declareRestPresent() },
                                shape = RoundedCornerShape(16.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = AbsColors.GreenSolid),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(min = 50.dp)
                                    .testTag("declare_rest_present_button")
                            ) {
                                Icon(Icons.Rounded.CheckCircle, contentDescription = null, tint = Color.White, modifier = Modifier.size(20.dp))
                                Spacer(Modifier.width(8.dp))
                                Text(
                                    text = declareRestPresentLabel,
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = Color.White,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                        Button(
                            onClick = { showValidateDialog = true },
                            shape = RoundedCornerShape(16.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = AbsColors.PurplePrimary),
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 52.dp)
                                .testTag("validate_roll_call_button")
                        ) {
                            Icon(Icons.Rounded.Check, contentDescription = null, tint = Color.White)
                            Spacer(Modifier.width(8.dp))
                            Text(
                                text = if (isValidated) x.rcUpdateCallBtn else x.rcValidateCallBtn,
                                fontSize = 16.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = Color.White
                            )
                        }
                    }
                }
            }
        }

        // Floating snackbar positioned above sticky bottom bar
        SnackbarHost(
            hostState = snackbarHostState,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .navigationBarsPadding()
                .padding(bottom = 86.dp, start = 16.dp, end = 16.dp)
        ) { data ->
            Snackbar(
                snackbarData = data,
                containerColor = AbsColors.PurpleDeep,
                contentColor = Color.White,
                shape = RoundedCornerShape(14.dp)
            )
        }
    }

    if (showValidateDialog) {
        AlertDialog(
            onDismissRequest = { showValidateDialog = false },
            title = { Text(String.format(s.locale, x.rcValidateDialogTitleFmt, schoolClass.name), fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(String.format(s.locale, x.rcValidateDialogSummaryFmt, presentCount, absentCount, lateCount))
                    if (unspecifiedCount > 0) {
                        Text(
                            text = when (s.languageCode.uppercase()) {
                                "AR" -> "$unspecifiedCount تلميذ لم يتم تحديد حالتهم بعد. سيتم إعلانهم حاضرين عند التأكيد."
                                "EN" -> "$unspecifiedCount student(s) are not marked yet. Confirming will mark them present."
                                else -> "$unspecifiedCount élève(s) non marqué(s). Confirmer les déclarera présents."
                            },
                            color = c.greenText,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        showValidateDialog = false
                        onSaveCall(
                            buildResolvedStatusMap(fillRemainingAsPresent = true),
                            obsMap.toMap(),
                            true,
                            callNotes
                        )
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = AbsColors.PurplePrimary)
                ) {
                    Text(
                        if (unspecifiedCount > 0) {
                            when (s.languageCode.uppercase()) {
                                "AR" -> "إعلان البقية حاضرين وتأكيد"
                                "EN" -> "Mark rest present & save"
                                else -> "Déclarer présents & valider"
                            }
                        } else {
                            x.rcConfirmBtn
                        }
                    )
                }
            },
            dismissButton = {
                TextButton(onClick = {
                    showValidateDialog = false
                    onSaveCall(
                        buildResolvedStatusMap(fillRemainingAsPresent = false),
                        obsMap.toMap(),
                        false,
                        callNotes
                    )
                }) { Text(x.rcDraftBtn) }
            }
        )
    }

    obsDialogStudent?.let { stu ->
        var draftObs by remember(stu.id) { mutableStateOf(obsMap[stu.id].orEmpty()) }
        AlertDialog(
            onDismissRequest = { obsDialogStudent = null },
            title = { Text(String.format(s.locale, x.rcObservationTitleFmt, stu.displayFullName)) },
            text = {
                OutlinedTextField(
                    value = draftObs,
                    onValueChange = { draftObs = it },
                    label = { Text(x.rcObservationLabel) },
                    textStyle = bidiInputTextStyle(draftObs),
                    modifier = Modifier.fillMaxWidth()
                )
            },
            confirmButton = {
                Button(onClick = {
                    obsMap[stu.id] = draftObs.trim()
                    obsDialogStudent = null
                }) { Text(s.save) }
            },
            dismissButton = { TextButton(onClick = { obsDialogStudent = null }) { Text(s.cancel) } }
        )
    }
}

@Composable
private fun RollCallMiniBadge(
    value: String,
    label: String,
    bgColor: Color,
    fgColor: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = bgColor,
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(vertical = 6.dp, horizontal = 4.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(value, fontSize = 15.sp, fontWeight = FontWeight.ExtraBold, color = fgColor)
            Text(label, fontSize = 9.sp, fontWeight = FontWeight.SemiBold, color = fgColor, maxLines = 1)
        }
    }
}

@Composable
private fun BatchStatusActionBar(
    selectedCount: Int,
    onApplyStatus: (code: String, label: String) -> Unit
) {
    val s = LocalAbsenceStrings.current
    val x = LocalAbsenceExtraStrings.current
    val c = LocalAbsColors.current
    val enabled = selectedCount > 0
    val actions = remember(s, x) {
        listOf(
            Tuple4(AbsenceStatus.PRESENT, x.rcCodePresent, s.statusPresent, AbsColors.GreenSolid),
            Tuple4(AbsenceStatus.ABSENT, x.rcCodeAbsent, s.statusAbsent, AbsColors.RedSolid),
            Tuple4(AbsenceStatus.LATE, x.rcCodeLate, s.statusLate, AbsColors.OrangeSolid),
            Tuple4(AbsenceStatus.JUSTIFIED, x.rcCodeJustified, s.statusJustified, AbsColors.BluePrimary),
            Tuple4(AbsenceStatus.UNSPECIFIED, x.rcCodeUnspecified, x.rcCodeUnspecified, AbsColors.GraySolid)
        )
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(horizontal = 12.dp, vertical = 10.dp)
            .testTag("batch_status_bar"),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text(
            text = when {
                !enabled -> x.rcBatchApplyEmpty
                selectedCount == 1 -> String.format(s.locale, x.rcBatchApplyOneFmt, 1)
                else -> String.format(s.locale, x.rcBatchApplyManyFmt, selectedCount)
            },
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold,
            color = if (enabled) c.purpleText else c.textSecondary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            actions.forEach { (code, shortCode, fullLabel, color) ->
                val bgColor = if (enabled) color else color.copy(alpha = 0.22f)
                val fgColor = if (enabled) Color.White else color.copy(alpha = 0.7f)
                val testTag = when (code) {
                    AbsenceStatus.PRESENT -> "batch_status_present"
                    AbsenceStatus.ABSENT -> "batch_status_absent"
                    AbsenceStatus.LATE -> "batch_status_late"
                    AbsenceStatus.JUSTIFIED -> "batch_status_justified"
                    else -> "batch_status_unspecified"
                }
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = bgColor,
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 52.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .testTag(testTag)
                        .clickable(enabled = enabled, role = Role.Button) {
                            onApplyStatus(code, fullLabel)
                        }
                ) {
                    Column(
                        modifier = Modifier.padding(horizontal = 2.dp, vertical = 6.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Text(
                            text = shortCode,
                            color = fgColor,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 14.sp,
                            maxLines = 1
                        )
                        Text(
                            text = fullLabel,
                            color = fgColor.copy(alpha = if (enabled) 0.92f else 0.7f),
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 9.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun RollCallCleanRow(
    student: StudentEntity,
    status: String,
    observation: String,
    expanded: Boolean,
    selectionMode: Boolean,
    selected: Boolean,
    onToggleSelect: () -> Unit,
    onEnterSelection: () -> Unit,
    onQuickToggleAbsent: () -> Unit,
    onToggleExpand: () -> Unit,
    onSelectStatus: (String) -> Unit,
    onOpenProfile: () -> Unit,
    onOpenObservation: () -> Unit,
    modifier: Modifier = Modifier
) {
    val s = LocalAbsenceStrings.current
    val x = LocalAbsenceExtraStrings.current
    val c = LocalAbsColors.current
    val isAbsent = status == AbsenceStatus.ABSENT
    val isLate = status == AbsenceStatus.LATE
    val isUnspecified = status == AbsenceStatus.UNSPECIFIED
    val unmarkedLabel = when (s.languageCode.uppercase()) {
        "AR" -> "غير محدد"
        "EN" -> "Unmarked"
        else -> "Non défini"
    }
    val (bg, fg, icon, shortText) = when (status) {
        AbsenceStatus.ABSENT -> Tuple4(AbsColors.RedSolid, Color.White, Icons.Rounded.Close, s.statusAbsent)
        AbsenceStatus.LATE -> Tuple4(c.orangeSoft, c.orangeText, Icons.Outlined.Schedule, s.statusLate)
        AbsenceStatus.JUSTIFIED -> Tuple4(c.blueSoft, c.blueText, Icons.Rounded.CheckCircle, s.statusJustified)
        AbsenceStatus.PRESENT -> Tuple4(c.greenSoft, c.greenText, Icons.Rounded.CheckCircle, s.statusPresent)
        else -> Tuple4(c.graySoft, c.grayText, null, unmarkedLabel)
    }

    val cardBg = when {
        selectionMode && selected -> c.purpleSoft.copy(alpha = if (c.isDark) 0.72f else 0.55f)
        !selectionMode && isAbsent -> c.redSoft.copy(alpha = if (c.isDark) 0.78f else 0.45f)
        !selectionMode && isLate -> c.orangeSoft.copy(alpha = if (c.isDark) 0.70f else 0.40f)
        else -> c.card
    }
    val borderColor = when {
        selectionMode && selected -> AbsColors.PurplePrimary
        !selectionMode && isAbsent -> AbsColors.RedSolid.copy(alpha = 0.7f)
        !selectionMode && isLate -> AbsColors.OrangeSolid.copy(alpha = 0.65f)
        else -> c.border
    }

    val circleFill = when {
        selectionMode -> if (selected) AbsColors.PurplePrimary else c.cardElevated
        status == AbsenceStatus.ABSENT -> AbsColors.RedSolid
        status == AbsenceStatus.LATE -> AbsColors.OrangeSolid
        status == AbsenceStatus.JUSTIFIED -> AbsColors.BluePrimary
        status == AbsenceStatus.PRESENT -> c.greenSoft
        else -> c.cardElevated
    }
    val circleBorder = when {
        selectionMode -> if (selected) AbsColors.PurplePrimary else AbsColors.PurpleLight
        status == AbsenceStatus.ABSENT -> AbsColors.RedSolid
        status == AbsenceStatus.LATE -> AbsColors.OrangeSolid
        status == AbsenceStatus.JUSTIFIED -> AbsColors.BluePrimary
        status == AbsenceStatus.PRESENT -> AbsColors.GreenSolid.copy(alpha = 0.65f)
        else -> AbsColors.GraySolid.copy(alpha = 0.65f)
    }
    val circleScale = 1f

    Surface(
        shape = RoundedCornerShape(16.dp),
        color = cardBg,
        shadowElevation = if ((isAbsent || isLate) && !selectionMode) 2.dp else 1.dp,
        border = BorderStroke(
            if ((selectionMode && selected) || (!selectionMode && (isAbsent || isLate))) 1.5.dp else 1.dp,
            borderColor
        ),
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .testTag("student_row_${student.id}")
            .combinedClickable(
                onClick = {
                    if (selectionMode) onToggleSelect() else onQuickToggleAbsent()
                },
                onLongClick = {
                    if (!selectionMode) onEnterSelection() else onToggleSelect()
                }
            )
    ) {
        Column(modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(26.dp)
                        .graphicsLayer {
                            scaleX = circleScale
                            scaleY = circleScale
                        }
                        .clip(CircleShape)
                        .background(circleFill)
                        .border(width = 1.8.dp, color = circleBorder, shape = CircleShape)
                        .testTag(if (selectionMode) "select_checkbox_${student.id}" else "absence_toggle_${student.id}"),
                    contentAlignment = Alignment.Center
                ) {
                    when {
                        selectionMode && selected -> Icon(
                            imageVector = Icons.Rounded.Check,
                            contentDescription = x.customSmsSelectedDesc,
                            tint = Color.White,
                            modifier = Modifier.size(16.dp)
                        )
                        selectionMode -> Unit
                        status == AbsenceStatus.ABSENT -> Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = s.statusAbsent,
                            tint = Color.White,
                            modifier = Modifier.size(16.dp)
                        )
                        status == AbsenceStatus.LATE -> Icon(
                            imageVector = Icons.Outlined.Schedule,
                            contentDescription = s.statusLate,
                            tint = Color.White,
                            modifier = Modifier.size(15.dp)
                        )
                        status == AbsenceStatus.JUSTIFIED -> Icon(
                            imageVector = Icons.Rounded.Check,
                            contentDescription = s.statusJustified,
                            tint = Color.White,
                            modifier = Modifier.size(16.dp)
                        )
                        status == AbsenceStatus.PRESENT -> Icon(
                            imageVector = Icons.Rounded.Check,
                            contentDescription = s.statusPresent,
                            tint = c.greenText,
                            modifier = Modifier.size(16.dp)
                        )
                        else -> Unit
                    }
                }
                Box(
                    modifier = if (selectionMode) Modifier else Modifier.clickable(onClick = onOpenProfile)
                ) {
                    StudentAvatar(student = student, size = 42.dp)
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = student.displayFullName,
                        fontSize = 14.sp,
                        fontWeight = if (isAbsent) FontWeight.ExtraBold else FontWeight.Bold,
                        color = if (isAbsent) c.redText else c.textPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    if (observation.isNotBlank()) {
                        Text(
                            text = observation,
                            fontSize = 11.sp,
                            color = c.textSecondary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
                Surface(
                    shape = RoundedCornerShape(50),
                    color = bg,
                    modifier = Modifier
                        .heightIn(min = 38.dp)
                        .clip(RoundedCornerShape(50))
                        .testTag("status_pill_${student.id}")
                        .let {
                            if (selectionMode) it else it.clickable(onClick = onQuickToggleAbsent)
                        }
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        if (icon != null) {
                            Icon(icon, contentDescription = null, tint = fg, modifier = Modifier.size(14.dp))
                        }
                        Text(shortText, color = fg, fontWeight = FontWeight.Bold, fontSize = 11.sp, maxLines = 1)
                    }
                }
                if (!selectionMode) {
                    IconButton(
                        onClick = onToggleExpand,
                        modifier = Modifier.testTag("expand_options_${student.id}")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.MoreVert,
                            contentDescription = x.rcMoreOptionsDesc,
                            tint = if (expanded) c.purpleText else c.textSecondary,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }

            AnimatedVisibility(visible = expanded && !selectionMode) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 8.dp),
                    horizontalArrangement = Arrangement.spacedBy(5.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    listOf(
                        Triple(AbsenceStatus.PRESENT, x.rcCodePresent, AbsColors.GreenSolid),
                        Triple(AbsenceStatus.ABSENT, x.rcCodeAbsent, AbsColors.RedSolid),
                        Triple(AbsenceStatus.LATE, x.rcCodeLate, AbsColors.OrangeSolid),
                        Triple(AbsenceStatus.JUSTIFIED, x.rcCodeJustified, AbsColors.BluePrimary)
                    ).forEach { (code, lbl, color) ->
                        val active = status == code
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = if (active) color else color.copy(alpha = if (c.isDark) 0.22f else 0.14f),
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 48.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .clickable { onSelectStatus(code) }
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(lbl, color = if (active) Color.White else color, fontWeight = FontWeight.ExtraBold, fontSize = 12.sp)
                            }
                        }
                    }
                    IconButton(onClick = onOpenObservation) {
                        Icon(Icons.Rounded.Edit, contentDescription = x.rcObservationLabel, tint = c.purpleText)
                    }
                    IconButton(onClick = onOpenProfile) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                            contentDescription = x.rcStudentProfileDesc,
                            tint = c.textSecondary
                        )
                    }
                }
            }
        }
    }
}

private data class Tuple4<A, B, C, D>(val a: A, val b: B, val c: C, val d: D)
