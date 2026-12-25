package com.example.ui.screens.absence

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import com.example.ui.motion.BreathingEmptyStateIcon
import com.example.ui.motion.HorizonMotion
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material.icons.rounded.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.FloatingActionButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.LayoutDirection
import com.example.ui.components.bidiInputTextStyle
import com.example.ui.components.resolveInputLayoutDirection
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.absence.AbsenceAnalytics
import com.example.absence.SchoolCycle
import com.example.absence.SchoolCycleConfig
import com.example.data.local.entity.SchoolClassEntity
import com.example.data.local.entity.StudentEntity
import com.example.data.local.entity.absence.AbsenceRecordEntity
import com.example.data.local.entity.absence.AbsenceStatus
import com.example.data.local.entity.absence.LateRecordEntity
import com.example.data.local.entity.absence.LevelEntity
import com.example.ui.components.StudentAvatar

private enum class ParentPhoneFilter { ALL, WITH_PHONE, MISSING_PHONE }

private val AmberDot = Color(0xFFF59E0B)
private val AmberSoftBg = Color(0xFFFFF8E6)
private val AmberDarkText = Color(0xFFB45309)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AbsenceStudentsScreen(
    students: List<StudentEntity>,
    classes: List<SchoolClassEntity>,
    levels: List<LevelEntity>,
    allRecords: List<AbsenceRecordEntity>,
    allLateRecords: List<LateRecordEntity>,
    selectedDateKey: String,
    schoolCycleCode: String = SchoolCycle.CEM.code,
    includePreschool: Boolean = false,
    onOpenStudent: (StudentEntity) -> Unit,
    onSaveStudent: ((StudentEntity) -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val s = LocalAbsenceStrings.current
    val c = LocalAbsColors.current
    val lang = s.languageCode.uppercase()
    val currentCycle = remember(schoolCycleCode) { SchoolCycle.fromCode(schoolCycleCode) }

    var query by remember { mutableStateOf("") }
    var selectedStatus by remember { mutableStateOf<String?>(null) }
    var selectedClass by remember { mutableStateOf<String?>(null) }
    var selectedLevel by remember { mutableStateOf<String?>(null) }
    var phoneFilter by remember { mutableStateOf(ParentPhoneFilter.ALL) }

    var showFilterSheet by remember { mutableStateOf(false) }
    var showEditorSheet by remember { mutableStateOf(false) }
    var editingStudent by remember { mutableStateOf<StudentEntity?>(null) }

    // Map className -> canonical levelCode (e.g. "2AM4" -> "2AM", "3AM1" -> "3AM")
    val classLevelMap = remember(classes, currentCycle) {
        classes.associate { it.name to AbsenceAnalytics.resolveLevelCode(it, currentCycle) }
    }

    // Canonical study levels (years): fixed cycle levels first, then any normalized level from classes/students.
    // Never leaks raw class/group names like "2AM4" or "3AM1" into the level filter.
    val availableLevels = remember(levels, classes, students, currentCycle, includePreschool) {
        val fromClasses = classes.map { AbsenceAnalytics.resolveLevelCode(it, currentCycle) }
        val fromStudents = students.map { SchoolCycleConfig.extractLevelCode(it.className, currentCycle) }
        val importedLevels = (fromClasses + fromStudents).filter { it.isNotBlank() }.distinct()
        val sourceLevels = if (importedLevels.isNotEmpty()) {
            importedLevels
        } else {
            val fromCycle = SchoolCycleConfig.levelsForCycle(
                cycle = currentCycle,
                includePreschool = includePreschool && currentCycle == SchoolCycle.PRIMAIRE
            ).map { it.code }
            val fromEntities = levels
                .sortedBy { it.displayOrder }
                .map { SchoolCycleConfig.extractLevelCode(it.code, currentCycle) }
            fromCycle + fromEntities
        }
        sourceLevels
            .filter { it.isNotBlank() }
            .distinct()
            .sortedWith(compareBy({ SchoolCycleConfig.levelSortOrder(it) }, { it }))
    }

    val availableClasses = remember(classes, students, selectedLevel, classLevelMap, currentCycle) {
        val allNames = (classes.map { it.name } + students.map { it.className })
            .filter { it.isNotBlank() }
            .distinct()
            .sortedWith(
                compareBy(
                    { SchoolCycleConfig.levelSortOrder(classLevelMap[it] ?: SchoolCycleConfig.extractLevelCode(it, currentCycle)) },
                    { classLevelMap[it] ?: SchoolCycleConfig.extractLevelCode(it, currentCycle) },
                    { com.example.data.local.PdfRosterParser.naturalClassOrderKey(it) }
                )
            )
        if (selectedLevel == null) {
            allNames
        } else {
            allNames.filter { name ->
                val resolved = classLevelMap[name]
                    ?: SchoolCycleConfig.extractLevelCode(name, currentCycle)
                resolved.equals(selectedLevel, ignoreCase = true)
            }
        }
    }

    // Live daily status per student for selectedDateKey.
    // Priority: ABSENT > LATE > JUSTIFIED > PRESENT > UNSPECIFIED.
    // Uncalled students remain UNSPECIFIED so they are never falsely shown as Présent.
    val statusByStudentId = remember(allRecords, allLateRecords, selectedDateKey) {
        val map = mutableMapOf<Int, String>()
        fun priority(status: String): Int = when (status) {
            AbsenceStatus.ABSENT -> 4
            AbsenceStatus.LATE -> 3
            AbsenceStatus.JUSTIFIED -> 2
            AbsenceStatus.PRESENT -> 1
            else -> 0
        }
        allRecords.forEach { rec ->
            if (rec.dateKey == selectedDateKey) {
                val prev = map[rec.studentId] ?: AbsenceStatus.UNSPECIFIED
                if (priority(rec.status) > priority(prev)) {
                    map[rec.studentId] = rec.status
                }
            }
        }
        allLateRecords.forEach { late ->
            if (late.dateKey == selectedDateKey) {
                val prev = map[late.studentId] ?: AbsenceStatus.UNSPECIFIED
                if (priority(AbsenceStatus.LATE) > priority(prev)) {
                    map[late.studentId] = AbsenceStatus.LATE
                }
            }
        }
        map
    }

    val hasActiveFilters = selectedStatus != null ||
        selectedClass != null ||
        selectedLevel != null ||
        phoneFilter != ParentPhoneFilter.ALL

    val filteredStudents = remember(
        students,
        query,
        selectedStatus,
        selectedClass,
        selectedLevel,
        phoneFilter,
        statusByStudentId,
        classLevelMap
    ) {
        val q = query.trim()
        students.filter { stu ->
            val stuStatus = statusByStudentId[stu.id] ?: AbsenceStatus.UNSPECIFIED
            val matchesQuery = q.isEmpty() ||
                stu.displayFullName.contains(q, ignoreCase = true) ||
                stu.className.contains(q, ignoreCase = true) ||
                stu.referenceId.contains(q, ignoreCase = true) ||
                stu.normalizedParentPhone.contains(q, ignoreCase = true)

            val matchesStatus = selectedStatus == null || stuStatus == selectedStatus

            val matchesClass = selectedClass == null ||
                stu.className.equals(selectedClass, ignoreCase = true)

            val matchesLevel = selectedLevel == null || run {
                val lvl = classLevelMap[stu.className]
                    ?: SchoolCycleConfig.extractLevelCode(stu.className, currentCycle)
                lvl.equals(selectedLevel, ignoreCase = true)
            }

            val matchesPhone = when (phoneFilter) {
                ParentPhoneFilter.ALL -> true
                ParentPhoneFilter.WITH_PHONE -> stu.hasValidParentPhone
                ParentPhoneFilter.MISSING_PHONE -> !stu.hasValidParentPhone
            }

            matchesQuery && matchesStatus && matchesClass && matchesLevel && matchesPhone
        }
    }

    val resetAllFilters: () -> Unit = {
        selectedStatus = null
        selectedClass = null
        selectedLevel = null
        phoneFilter = ParentPhoneFilter.ALL
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(c.bg)
    ) {
    Column(
        modifier = Modifier.fillMaxSize()
    ) {
        // 1. Top Search Pill + Circular Filter Tune Button
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 16.dp, end = 16.dp, top = 14.dp, bottom = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Surface(
                modifier = Modifier
                    .weight(1f)
                    .height(52.dp)
                    .shadow(
                        elevation = if (c.isDark) 0.dp else 6.dp,
                        shape = RoundedCornerShape(50),
                        ambientColor = AbsColors.PurplePrimary.copy(alpha = 0.08f),
                        spotColor = AbsColors.PurplePrimary.copy(alpha = 0.12f)
                    ),
                shape = RoundedCornerShape(50),
                color = c.card,
                border = BorderStroke(1.dp, c.border)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(start = 16.dp, end = 4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Search,
                        contentDescription = null,
                        tint = c.purpleText,
                        modifier = Modifier.size(22.dp)
                    )
                    Spacer(Modifier.width(10.dp))
                    val searchLayoutDir = resolveInputLayoutDirection(
                        text = query,
                        appIsArabic = LocalLayoutDirection.current == LayoutDirection.Rtl
                    )
                    val searchTextStyle = bidiInputTextStyle(
                        text = query,
                        baseStyle = TextStyle(
                            color = c.textPrimary,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Medium
                        )
                    )
                    CompositionLocalProvider(LocalLayoutDirection provides searchLayoutDir) {
                        Box(
                            modifier = Modifier.weight(1f),
                            contentAlignment = Alignment.CenterStart
                        ) {
                            if (query.isEmpty()) {
                                Text(
                                    text = when (lang) {
                                        "AR" -> "بحث..."
                                        "EN" -> "Search..."
                                        else -> "Rechercher..."
                                    },
                                    color = c.textSecondary,
                                    fontSize = 15.sp,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            BasicTextField(
                                value = query,
                                onValueChange = { query = it },
                                singleLine = true,
                                textStyle = searchTextStyle,
                                cursorBrush = SolidColor(c.purpleText),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("students_search_input")
                            )
                        }
                    }
                    if (query.isNotEmpty()) {
                        IconButton(
                            onClick = { query = "" },
                            modifier = Modifier.testTag("students_search_clear")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Close,
                                contentDescription = when (lang) {
                                    "AR" -> "مسح"
                                    "EN" -> "Clear"
                                    else -> "Effacer"
                                },
                                tint = c.textSecondary,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    } else {
                        Spacer(Modifier.width(12.dp))
                    }
                }
            }

            // Circular filter tune button with active dot badge
            Box(contentAlignment = Alignment.Center) {
                Surface(
                    shape = CircleShape,
                    color = if (hasActiveFilters) c.purpleSoft else c.purpleTint,
                    border = if (hasActiveFilters) {
                        BorderStroke(1.dp, AbsColors.PurpleLight.copy(alpha = 0.7f))
                    } else {
                        BorderStroke(1.dp, c.border)
                    },
                    modifier = Modifier
                        .size(50.dp)
                        .clip(CircleShape)
                        .clickable(
                            role = Role.Button,
                            onClick = { showFilterSheet = true }
                        )
                        .testTag("students_filter_button")
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Rounded.Tune,
                            contentDescription = when (lang) {
                                "AR" -> "تصفية"
                                "EN" -> "Filters"
                                else -> "Filtres"
                            },
                            tint = c.purpleText,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                }
                if (hasActiveFilters) {
                    Box(
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .offset(x = (-1).dp, y = 1.dp)
                            .size(12.dp)
                            .clip(CircleShape)
                            .background(AbsColors.PurpleBright)
                            .border(1.5.dp, c.bg, CircleShape)
                    )
                }
            }
        }

        // 2. Result Count Subtitle
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 18.dp, end = 18.dp, top = 6.dp, bottom = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            val countText = when (lang) {
                "AR" -> "تم العثور على ${filteredStudents.size} تلميذ"
                "EN" -> {
                    val noun = if (filteredStudents.size == 1) "student found" else "students found"
                    "${filteredStudents.size} $noun"
                }
                else -> {
                    val noun = if (filteredStudents.size <= 1) "élève trouvé" else "élèves trouvés"
                    "${filteredStudents.size} $noun"
                }
            }
            Text(
                text = countText,
                fontSize = 13.sp,
                color = c.textSecondary,
                fontWeight = FontWeight.Normal,
                modifier = Modifier.testTag("students_result_count")
            )
            if (hasActiveFilters || query.isNotBlank()) {
                Text(
                    text = when (lang) {
                        "AR" -> "إعادة ضبط"
                        "EN" -> "Reset"
                        else -> "Réinitialiser"
                    },
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = c.purpleText,
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .clickable {
                            query = ""
                            resetAllFilters()
                        }
                        .padding(horizontal = 6.dp, vertical = 2.dp)
                        .testTag("students_reset_filters")
                )
            }
        }

        // 5. Student Cards List
        if (filteredStudents.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 24.dp),
                contentAlignment = Alignment.Center
            ) {
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = c.card,
                    border = BorderStroke(1.dp, c.border),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(horizontal = 24.dp, vertical = 28.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        BreathingEmptyStateIcon(
                            icon = Icons.Rounded.Search,
                            tint = c.purpleText,
                            containerColor = c.purpleTint,
                            containerSize = 56.dp,
                            iconSize = 26.dp,
                            contentDescription = null
                        )
                        Text(
                            text = when (lang) {
                                "AR" -> "لا يوجد تلاميذ مطابقون"
                                "EN" -> "No matching students"
                                else -> "Aucun élève trouvé"
                            },
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            color = c.textPrimary
                        )
                        Text(
                            text = when (lang) {
                                "AR" -> "جرّب تعديل البحث أو إزالة بعض الفلاتر."
                                "EN" -> "Try adjusting your search or resetting the filters."
                                else -> "Essayez de modifier votre recherche ou de réinitialiser les filtres."
                            },
                            fontSize = 13.sp,
                            color = c.textSecondary
                        )
                        if (hasActiveFilters || query.isNotBlank()) {
                            Spacer(Modifier.height(4.dp))
                            OutlinedButton(
                                onClick = {
                                    query = ""
                                    resetAllFilters()
                                },
                                border = BorderStroke(1.dp, c.purpleText),
                                modifier = Modifier.heightIn(min = 48.dp)
                            ) {
                                Text(
                                    text = when (lang) {
                                        "AR" -> "إعادة ضبط الفلاتر"
                                        "EN" -> "Reset filters"
                                        else -> "Réinitialiser les filtres"
                                    },
                                    color = c.purpleText,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                        }
                        if (onSaveStudent != null) {
                            Spacer(Modifier.height(4.dp))
                            Button(
                                onClick = {
                                    editingStudent = null
                                    showEditorSheet = true
                                },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = AbsColors.PurplePrimary,
                                    contentColor = Color.White
                                ),
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier
                                    .heightIn(min = 48.dp)
                                    .testTag("abs_empty_add_student_btn")
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Add,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(Modifier.width(8.dp))
                                Text(
                                    text = when (lang) {
                                        "AR" -> "إضافة تلميذ"
                                        "EN" -> "Add student"
                                        else -> "Ajouter un élève"
                                    },
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(
                    start = 16.dp,
                    end = 16.dp,
                    top = 2.dp,
                    bottom = if (onSaveStudent != null) 92.dp else 18.dp
                ),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(filteredStudents, key = { it.id }) { stu ->
                    val liveStatus = statusByStudentId[stu.id] ?: AbsenceStatus.UNSPECIFIED
                    val resolvedLevel = classLevelMap[stu.className]
                        ?: SchoolCycleConfig.extractLevelCode(stu.className, currentCycle)
                    AbsenceStudentDirectoryCard(
                        student = stu,
                        levelCode = resolvedLevel,
                        status = liveStatus,
                        languageCode = lang,
                        onClick = { onOpenStudent(stu) },
                        onEdit = if (onSaveStudent != null) {
                            {
                                editingStudent = stu
                                showEditorSheet = true
                            }
                        } else null
                    )
                }
            }
        }
    }

    if (onSaveStudent != null) {
        FloatingActionButton(
            onClick = {
                editingStudent = null
                showEditorSheet = true
            },
            containerColor = AbsColors.PurplePrimary,
            contentColor = Color.White,
            shape = RoundedCornerShape(18.dp),
            elevation = FloatingActionButtonDefaults.elevation(defaultElevation = 4.dp),
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(end = 18.dp, bottom = 18.dp)
                .testTag("abs_add_student_fab")
        ) {
            Icon(
                imageVector = Icons.Rounded.Add,
                contentDescription = when (lang) {
                    "AR" -> "إضافة تلميذ"
                    "EN" -> "Add student"
                    else -> "Ajouter un élève"
                },
                modifier = Modifier.size(24.dp)
            )
        }
    }
    }

    if (showFilterSheet) {
        val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        ModalBottomSheet(
            onDismissRequest = { showFilterSheet = false },
            sheetState = sheetState,
            containerColor = c.card
        ) {
            StudentsAdvancedFilterSheet(
                languageCode = lang,
                availableLevels = availableLevels,
                availableClasses = availableClasses,
                classLevelMap = classLevelMap,
                selectedStatus = selectedStatus,
                selectedLevel = selectedLevel,
                selectedClass = selectedClass,
                phoneFilter = phoneFilter,
                resultCount = filteredStudents.size,
                onSelectStatus = { selectedStatus = it },
                onSelectLevel = { lvl ->
                    selectedLevel = lvl
                    if (lvl != null && selectedClass != null) {
                        val clsLvl = classLevelMap[selectedClass]
                            ?: SchoolCycleConfig.extractLevelCode(selectedClass.orEmpty(), currentCycle)
                        if (!clsLvl.equals(lvl, ignoreCase = true)) {
                            selectedClass = null
                        }
                    }
                },
                onSelectClass = { selectedClass = it },
                onSelectPhoneFilter = { phoneFilter = it },
                onReset = resetAllFilters,
                onClose = { showFilterSheet = false }
            )
        }
    }

    if (showEditorSheet && onSaveStudent != null) {
        AbsenceStudentEditorSheet(
            existingStudent = editingStudent,
            availableClasses = availableClasses,
            schoolCycle = currentCycle,
            languageCode = lang,
            defaultClassName = selectedClass,
            onDismiss = {
                showEditorSheet = false
                editingStudent = null
            },
            onSave = { updated ->
                onSaveStudent(updated)
                showEditorSheet = false
                editingStudent = null
            }
        )
    }
}

@Composable
private fun CompactFilterPill(
    label: String,
    isSelected: Boolean,
    onClick: () -> Unit,
    testTag: String,
    leadingCheck: Boolean = false,
    dotColor: Color? = null,
    selectedContainer: Color = LocalAbsColors.current.purpleSoft,
    selectedBorder: Color = AbsColors.PurpleLight,
    selectedContent: Color = LocalAbsColors.current.purpleText
) {
    val c = LocalAbsColors.current
    val bgColor = if (isSelected) selectedContainer else c.cardElevated
    val borderColor = if (isSelected) selectedBorder else c.border
    val textColor = if (isSelected) selectedContent else c.textPrimary

    Box(
        modifier = Modifier
            .minimumInteractiveComponentSize()
            .clickable(role = Role.Button, onClick = onClick)
            .testTag(testTag),
        contentAlignment = Alignment.Center
    ) {
        Surface(
            shape = RoundedCornerShape(50),
            color = bgColor,
            border = BorderStroke(1.dp, borderColor),
            modifier = Modifier.height(36.dp)
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 13.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                if (leadingCheck) {
                    Icon(
                        imageVector = Icons.Rounded.Check,
                        contentDescription = null,
                        tint = textColor,
                        modifier = Modifier.size(16.dp)
                    )
                } else if (dotColor != null) {
                    Box(
                        modifier = Modifier
                            .size(8.dp)
                            .clip(CircleShape)
                            .background(dotColor)
                    )
                }
                Text(
                    text = label,
                    fontSize = 13.sp,
                    fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Medium,
                    color = textColor,
                    maxLines = 1
                )
            }
        }
    }
}

@Composable
private fun AbsenceStudentDirectoryCard(
    student: StudentEntity,
    levelCode: String,
    status: String,
    languageCode: String,
    onClick: () -> Unit,
    onEdit: (() -> Unit)? = null
) {
    val c = LocalAbsColors.current
    val lang = languageCode.uppercase()
    val (dotColor, statusLabel, labelColor) = remember(status, lang, c) {
        when (status) {
            AbsenceStatus.PRESENT -> Triple(
                AbsColors.GreenSolid,
                when (lang) {
                    "AR" -> "حاضر"
                    "EN" -> "Present"
                    else -> "Présent"
                },
                c.textPrimary
            )
            AbsenceStatus.ABSENT -> Triple(
                AbsColors.RedSolid,
                when (lang) {
                    "AR" -> "غائب"
                    "EN" -> "Absent"
                    else -> "Absent"
                },
                c.textPrimary
            )
            AbsenceStatus.LATE -> Triple(
                AmberDot,
                when (lang) {
                    "AR" -> "متأخر"
                    "EN" -> "Late"
                    else -> "Retard"
                },
                c.textPrimary
            )
            AbsenceStatus.JUSTIFIED -> Triple(
                AbsColors.BluePrimary,
                when (lang) {
                    "AR" -> "مبرر"
                    "EN" -> "Excused"
                    else -> "Justifié"
                },
                c.blueText
            )
            else -> Triple(
                AbsColors.GraySolid,
                when (lang) {
                    "AR" -> "لم ينادَ"
                    "EN" -> "Not called"
                    else -> "Non appelé"
                },
                c.textSecondary
            )
        }
    }

    Surface(
        shape = RoundedCornerShape(18.dp),
        color = c.card,
        border = BorderStroke(1.dp, c.border),
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .testTag("student_card_${student.id}")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            StudentAvatar(
                student = student,
                size = 48.dp,
                borderColor = c.purpleSoft,
                borderWidth = 1.5.dp
            )

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(5.dp)
            ) {
                Text(
                    text = student.displayFullName,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    color = c.textPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    if (levelCode.isNotBlank() && !levelCode.equals(student.className, ignoreCase = true)) {
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = c.purpleTint
                        ) {
                            Text(
                                text = levelCode,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = c.purpleText,
                                maxLines = 1,
                                modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp)
                            )
                        }
                    }
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = c.surfaceSubtle
                    ) {
                        Text(
                            text = student.className,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Medium,
                            color = c.textSecondary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                        )
                    }
                    if (!student.hasValidParentPhone) {
                        Icon(
                            imageVector = Icons.Rounded.Warning,
                            contentDescription = when (lang) {
                                "AR" -> "رقم الولي مفقود"
                                "EN" -> "Guardian phone missing"
                                else -> "Téléphone parent manquant"
                            },
                            tint = c.orangeText,
                            modifier = Modifier.size(14.dp)
                        )
                    }
                }
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(8.dp)
                            .clip(CircleShape)
                            .background(dotColor)
                    )
                    Text(
                        text = statusLabel,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Medium,
                        color = labelColor,
                        maxLines = 1
                    )
                }
                if (onEdit != null) {
                    IconButton(
                        onClick = onEdit,
                        modifier = Modifier.testTag("student_edit_btn_${student.id}")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Edit,
                            contentDescription = when (lang) {
                                "AR" -> "تعديل التلميذ"
                                "EN" -> "Edit student"
                                else -> "Modifier l'élève"
                            },
                            tint = c.purpleText,
                            modifier = Modifier.size(19.dp)
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun StudentsAdvancedFilterSheet(
    languageCode: String,
    availableLevels: List<String>,
    availableClasses: List<String>,
    classLevelMap: Map<String, String>,
    selectedStatus: String?,
    selectedLevel: String?,
    selectedClass: String?,
    phoneFilter: ParentPhoneFilter,
    resultCount: Int,
    onSelectStatus: (String?) -> Unit,
    onSelectLevel: (String?) -> Unit,
    onSelectClass: (String?) -> Unit,
    onSelectPhoneFilter: (ParentPhoneFilter) -> Unit,
    onReset: () -> Unit,
    onClose: () -> Unit
) {
    val c = LocalAbsColors.current
    val lang = languageCode.uppercase()
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp)
            .padding(bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = when (lang) {
                    "AR" -> "تصفية التلاميذ"
                    "EN" -> "Filter students"
                    else -> "Filtrer les élèves"
                },
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = c.textPrimary
            )
            IconButton(onClick = onClose) {
                Icon(
                    Icons.Rounded.Close,
                    contentDescription = when (lang) {
                        "AR" -> "إغلاق"
                        "EN" -> "Close"
                        else -> "Fermer"
                    },
                    tint = c.textSecondary
                )
            }
        }

        // Status section
        SheetSectionTitle(
            when (lang) {
                "AR" -> "الحالة اليومية"
                "EN" -> "Daily status"
                else -> "Statut du jour"
            }
        )
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            CompactFilterPill(
                label = when (lang) {
                    "AR" -> "الكل"
                    "EN" -> "All"
                    else -> "Tous"
                },
                isSelected = selectedStatus == null,
                leadingCheck = selectedStatus == null,
                onClick = { onSelectStatus(null) },
                testTag = "sheet_status_all"
            )
            CompactFilterPill(
                label = when (lang) {
                    "AR" -> "حاضرون"
                    "EN" -> "Present"
                    else -> "Présents"
                },
                dotColor = AbsColors.GreenSolid,
                isSelected = selectedStatus == AbsenceStatus.PRESENT,
                selectedContainer = c.greenSoft,
                selectedBorder = AbsColors.GreenSolid,
                selectedContent = c.greenText,
                onClick = { onSelectStatus(AbsenceStatus.PRESENT) },
                testTag = "sheet_status_present"
            )
            CompactFilterPill(
                label = when (lang) {
                    "AR" -> "غائبون"
                    "EN" -> "Absent"
                    else -> "Absents"
                },
                dotColor = AbsColors.RedSolid,
                isSelected = selectedStatus == AbsenceStatus.ABSENT,
                selectedContainer = c.redSoft,
                selectedBorder = AbsColors.RedSolid,
                selectedContent = c.redText,
                onClick = { onSelectStatus(AbsenceStatus.ABSENT) },
                testTag = "sheet_status_absent"
            )
            CompactFilterPill(
                label = when (lang) {
                    "AR" -> "متأخرون"
                    "EN" -> "Late"
                    else -> "Retards"
                },
                dotColor = AmberDot,
                isSelected = selectedStatus == AbsenceStatus.LATE,
                selectedContainer = c.orangeSoft,
                selectedBorder = AmberDot,
                selectedContent = if (c.isDark) c.orangeText else AmberDarkText,
                onClick = { onSelectStatus(AbsenceStatus.LATE) },
                testTag = "sheet_status_late"
            )
            CompactFilterPill(
                label = when (lang) {
                    "AR" -> "مبررون"
                    "EN" -> "Excused"
                    else -> "Justifiés"
                },
                dotColor = AbsColors.BluePrimary,
                isSelected = selectedStatus == AbsenceStatus.JUSTIFIED,
                selectedContainer = c.blueSoft,
                selectedBorder = AbsColors.BluePrimary,
                selectedContent = c.blueText,
                onClick = { onSelectStatus(AbsenceStatus.JUSTIFIED) },
                testTag = "sheet_status_justified"
            )
            CompactFilterPill(
                label = when (lang) {
                    "AR" -> "لم ينادَ"
                    "EN" -> "Not called"
                    else -> "Non appelés"
                },
                dotColor = AbsColors.GraySolid,
                isSelected = selectedStatus == AbsenceStatus.UNSPECIFIED,
                selectedContainer = c.graySoft,
                selectedBorder = AbsColors.GraySolid,
                selectedContent = c.grayText,
                onClick = { onSelectStatus(AbsenceStatus.UNSPECIFIED) },
                testTag = "sheet_status_unspecified"
            )
        }

        // Level section (year of study: 1AM, 2AM, 3AM, 4AM / 1AP..5AP / 1AS..3AS)
        if (availableLevels.isNotEmpty()) {
            SheetSectionTitle(
                when (lang) {
                    "AR" -> "المستوى (السنة الدراسية)"
                    "EN" -> "Level (grade year)"
                    else -> "Niveau (année d'étude)"
                }
            )
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                CompactFilterPill(
                    label = when (lang) {
                        "AR" -> "الكل"
                        "EN" -> "All"
                        else -> "Tous"
                    },
                    isSelected = selectedLevel == null,
                    onClick = { onSelectLevel(null) },
                    testTag = "sheet_level_all"
                )
                availableLevels.forEach { lvl ->
                    CompactFilterPill(
                        label = lvl,
                        isSelected = selectedLevel == lvl,
                        onClick = { onSelectLevel(if (selectedLevel == lvl) null else lvl) },
                        testTag = "sheet_level_$lvl"
                    )
                }
            }
        }

        // Class section (group/section: e.g. 2AM4, 3AM1, 4AM2)
        if (availableClasses.isNotEmpty()) {
            SheetSectionTitle(
                when (lang) {
                    "AR" -> "القسم / الفوج (مثال: 2AM4)"
                    "EN" -> "Class / group (e.g. 2AM4)"
                    else -> "Classe / groupe (ex. 2AM4)"
                }
            )
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                CompactFilterPill(
                    label = when (lang) {
                        "AR" -> "الكل"
                        "EN" -> "All"
                        else -> "Toutes"
                    },
                    isSelected = selectedClass == null,
                    onClick = { onSelectClass(null) },
                    testTag = "sheet_class_all"
                )
                availableClasses.forEach { clsName ->
                    val belongsToSelectedLevel = selectedLevel == null ||
                        (classLevelMap[clsName] ?: SchoolCycleConfig.extractLevelCode(clsName))
                            .equals(selectedLevel, ignoreCase = true)
                    if (belongsToSelectedLevel) {
                        CompactFilterPill(
                            label = clsName,
                            isSelected = selectedClass == clsName,
                            onClick = { onSelectClass(if (selectedClass == clsName) null else clsName) },
                            testTag = "sheet_class_$clsName"
                        )
                    }
                }
            }
        }

        // Parent Phone section
        SheetSectionTitle(
            when (lang) {
                "AR" -> "هاتف الولي"
                "EN" -> "Guardian phone"
                else -> "Téléphone parent"
            }
        )
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            CompactFilterPill(
                label = when (lang) {
                    "AR" -> "الكل"
                    "EN" -> "All"
                    else -> "Tous"
                },
                isSelected = phoneFilter == ParentPhoneFilter.ALL,
                onClick = { onSelectPhoneFilter(ParentPhoneFilter.ALL) },
                testTag = "sheet_phone_all"
            )
            CompactFilterPill(
                label = when (lang) {
                    "AR" -> "متوفر"
                    "EN" -> "Provided"
                    else -> "Renseigné"
                },
                dotColor = AbsColors.GreenSolid,
                isSelected = phoneFilter == ParentPhoneFilter.WITH_PHONE,
                selectedContainer = c.greenSoft,
                selectedBorder = AbsColors.GreenSolid,
                selectedContent = c.greenText,
                onClick = { onSelectPhoneFilter(ParentPhoneFilter.WITH_PHONE) },
                testTag = "sheet_phone_with"
            )
            CompactFilterPill(
                label = when (lang) {
                    "AR" -> "مفقود"
                    "EN" -> "Missing"
                    else -> "Manquant"
                },
                dotColor = c.orangeText,
                isSelected = phoneFilter == ParentPhoneFilter.MISSING_PHONE,
                selectedContainer = c.orangeSoft,
                selectedBorder = AbsColors.OrangeSolid,
                selectedContent = c.orangeText,
                onClick = { onSelectPhoneFilter(ParentPhoneFilter.MISSING_PHONE) },
                testTag = "sheet_phone_missing"
            )
        }

        HorizontalDivider(color = c.border)

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            OutlinedButton(
                onClick = onReset,
                border = BorderStroke(1.dp, c.border),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .weight(1f)
                    .heightIn(min = 48.dp)
                    .testTag("sheet_filter_reset")
            ) {
                Text(
                    text = when (lang) {
                        "AR" -> "إعادة ضبط"
                        "EN" -> "Reset"
                        else -> "Réinitialiser"
                    },
                    color = c.textPrimary,
                    fontWeight = FontWeight.SemiBold
                )
            }
            Button(
                onClick = onClose,
                colors = ButtonDefaults.buttonColors(
                    containerColor = AbsColors.PurplePrimary,
                    contentColor = Color.White
                ),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .weight(1.3f)
                    .heightIn(min = 48.dp)
                    .testTag("sheet_filter_apply")
            ) {
                Text(
                    text = when (lang) {
                        "AR" -> "تطبيق ($resultCount)"
                        "EN" -> "Apply ($resultCount)"
                        else -> "Appliquer ($resultCount)"
                    },
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

@Composable
private fun SheetSectionTitle(title: String) {
    Text(
        text = title,
        fontSize = 13.sp,
        fontWeight = FontWeight.Bold,
        color = LocalAbsColors.current.textSecondary
    )
}
