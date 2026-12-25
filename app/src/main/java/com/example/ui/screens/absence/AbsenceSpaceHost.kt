package com.example.ui.screens.absence

import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.ui.graphics.graphicsLayer
import com.example.ui.motion.FloatingNotificationToast
import com.example.ui.motion.HorizonMotion
import com.example.ui.motion.LocalReducedMotion
import com.example.ui.motion.pressBounceClickable
import com.example.ui.motion.pressScale
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material.icons.rounded.BarChart
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.EventAvailable
import androidx.compose.material.icons.rounded.GridView
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.LightMode
import androidx.compose.material.icons.rounded.Menu
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.Phone
import androidx.compose.material.icons.rounded.PhotoCamera
import androidx.compose.material.icons.rounded.School
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Send
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Sms
import androidx.compose.material.icons.rounded.SwapHoriz
import androidx.compose.material.icons.rounded.Warning
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.Icon
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.absence.AbsenceAnalytics
import com.example.data.local.entity.StudentEntity
import com.example.data.local.entity.absence.SmsStatus
import com.example.data.local.entity.absence.UserRole
import com.example.metrics.PerformanceMetricsTracker
import com.example.ui.components.DirectorAvatar
import com.example.ui.components.DirectorPhotoEditDialog
import com.example.ui.components.directorPhotoCopyForLanguage
import com.example.ui.screens.HubPendingTask
import com.example.ui.screens.HubPendingTasksSheet
import com.example.ui.theme.LocalIsAppDarkTheme
import com.example.ui.viewmodel.AbsenceViewModel
import com.example.vision.FaceRecognitionEngine
import kotlinx.coroutines.launch

enum class AbsenceTab(
    val label: String,
    val icon: ImageVector,
    val testTag: String
) {
    DASHBOARD("Tableau", Icons.Rounded.GridView, "abs_nav_dashboard"),
    ROLL_CALL("Appel", Icons.Rounded.EventAvailable, "abs_nav_rollcall"),
    LATE("Retards", Icons.Outlined.Schedule, "abs_nav_late"),
    STUDENTS("Élèves", Icons.Rounded.Groups, "abs_nav_students"),
    STATS("Stats", Icons.Rounded.BarChart, "abs_nav_stats"),
    SMS("SMS", Icons.Rounded.Sms, "abs_nav_sms"),
    SCHEDULE("Horaires", Icons.Outlined.Schedule, "abs_nav_schedule"),
    SETTINGS("Paramètres", Icons.Rounded.Settings, "abs_nav_settings")
}

@Composable
fun AbsenceSpaceHost(
    viewModel: AbsenceViewModel,
    onSwitchSpace: () -> Unit,
    hubPendingTasks: List<HubPendingTask> = emptyList(),
    initialTabName: String? = null,
    initialRollCallClassName: String? = null,
    onInitialTargetConsumed: () -> Unit = {},
    faceEngine: FaceRecognitionEngine? = null,
    metricsTracker: PerformanceMetricsTracker = remember { PerformanceMetricsTracker() }
) {
    val settings by viewModel.settings.collectAsStateWithLifecycle()
    val classes by viewModel.classes.collectAsStateWithLifecycle()
    val students by viewModel.students.collectAsStateWithLifecycle()
    val levels by viewModel.levels.collectAsStateWithLifecycle()
    val sessions by viewModel.sessions.collectAsStateWithLifecycle()
    val schoolYears by viewModel.schoolYears.collectAsStateWithLifecycle()
    val allCalls by viewModel.allCalls.collectAsStateWithLifecycle()
    val allRecords by viewModel.allRecords.collectAsStateWithLifecycle()
    val allLateRecords by viewModel.allLateRecords.collectAsStateWithLifecycle()
    val allJustifications by viewModel.allJustifications.collectAsStateWithLifecycle()
    val templates by viewModel.templates.collectAsStateWithLifecycle()
    val smsNotifications by viewModel.smsNotifications.collectAsStateWithLifecycle()
    val absStrings = remember(settings.language) {
        absenceStringsForLanguage(settings.language)
    }
    val absExtraStrings = remember(settings.language) {
        absenceExtraStringsForLanguage(settings.language)
    }
    val users by viewModel.users.collectAsStateWithLifecycle()
    val auditLogs by viewModel.auditLogs.collectAsStateWithLifecycle()
    val currentUser by viewModel.currentUser.collectAsStateWithLifecycle()

    val selectedDateKey by viewModel.selectedDateKey.collectAsStateWithLifecycle()
    val selectedSessionId by viewModel.selectedSessionId.collectAsStateWithLifecycle()
    val periodFilter by viewModel.periodFilter.collectAsStateWithLifecycle()
    val levelFilter by viewModel.levelFilter.collectAsStateWithLifecycle()
    val classFilter by viewModel.classFilter.collectAsStateWithLifecycle()
    val snackbarMessage by viewModel.snackbarMessage.collectAsStateWithLifecycle()
    val isSendingSms by viewModel.isSendingSms.collectAsStateWithLifecycle()

    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }
    val drawerState = rememberDrawerState(DrawerValue.Closed)

    var activeTabName by rememberSaveable { mutableStateOf(AbsenceTab.DASHBOARD.name) }
    val activeTab = remember(activeTabName) { AbsenceTab.valueOf(activeTabName) }
    var activeRollCallClassName by rememberSaveable { mutableStateOf<String?>(null) }
    var activeStudentId by rememberSaveable { mutableStateOf<Int?>(null) }
    var showQuickScanDialog by rememberSaveable { mutableStateOf(false) }
    var showDirectorPhotoDialog by rememberSaveable { mutableStateOf(false) }
    var showTasksSheet by rememberSaveable { mutableStateOf(false) }

    val csvExportLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("text/csv")
    ) { uri -> if (uri != null) viewModel.exportCsvToUri(uri) }
    val pdfExportLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/pdf")
    ) { uri -> if (uri != null) viewModel.exportPdfToUri(uri) }

    LaunchedEffect(initialTabName, initialRollCallClassName) {
        if (initialTabName != null || initialRollCallClassName != null) {
            activeStudentId = null
            if (initialTabName != null && runCatching { AbsenceTab.valueOf(initialTabName) }.isSuccess) {
                activeTabName = initialTabName
            }
            if (initialRollCallClassName != null) {
                activeTabName = AbsenceTab.ROLL_CALL.name
                activeRollCallClassName = initialRollCallClassName
            }
            onInitialTargetConsumed()
        }
    }

    LaunchedEffect(snackbarMessage) {
        snackbarMessage?.let { msg ->
            snackbarHostState.showSnackbar(msg)
            viewModel.clearSnackbar()
        }
    }

    BackHandler(enabled = true) {
        when {
            drawerState.isOpen -> scope.launch { drawerState.close() }
            activeStudentId != null -> activeStudentId = null
            activeRollCallClassName != null -> activeRollCallClassName = null
            activeTab != AbsenceTab.DASHBOARD -> activeTabName = AbsenceTab.DASHBOARD.name
            else -> onSwitchSpace()
        }
    }

    val activeSession = remember(sessions, selectedSessionId) {
        sessions.firstOrNull { it.id == selectedSessionId } ?: sessions.firstOrNull { it.isEnabled }
    }
    val dateRange = remember(selectedDateKey, periodFilter) { viewModel.activeDateRange() }
    val kpis = remember(classes, students, allRecords, allCalls, allLateRecords, dateRange, levelFilter, classFilter) {
        viewModel.computeKpisForCurrentScope(classes, students, allRecords, allCalls, allLateRecords, dateRange, levelFilter, classFilter)
    }
    val trendPoints = remember(selectedDateKey, classes, allRecords, allLateRecords, allCalls, levelFilter, classFilter, absStrings.languageCode) {
        viewModel.compute7DayTrend(selectedDateKey, classes, allRecords, allLateRecords, levelFilter, classFilter, absStrings.locale, calls = allCalls)
    }
    val classCards = remember(classes, students, allCalls, allRecords, selectedDateKey, activeSession, currentUser) {
        viewModel.buildClassCardsForSession(classes, students, allCalls, allRecords, selectedDateKey, activeSession, currentUser)
    }
    val levelSummaries = remember(levels, classCards, absStrings.languageCode) {
        viewModel.buildLevelSummaries(levels, classCards, absStrings.languageCode)
    }
    val atRiskStudents = remember(students, allRecords, allLateRecords, absStrings.languageCode) {
        viewModel.computeAtRiskStudents(students, allRecords, allLateRecords, absStrings.languageCode)
    }
    val pendingSmsCount = remember(smsNotifications) {
        smsNotifications.count { it.status == SmsStatus.PENDING || it.status == SmsStatus.SCHEDULED }
    }

    val isDark = LocalIsAppDarkTheme.current
    val absColors = if (isDark) DarkAbsDynamicColors else LightAbsDynamicColors

    val contentBody: @Composable (Modifier) -> Unit = { bodyMod ->
        Box(modifier = bodyMod.background(absColors.bg)) {
            val tabState = activeTab
            val callClsName = activeRollCallClassName
            val stuId = activeStudentId
            run {
                val activeStu = stuId?.let { id -> students.firstOrNull { it.id == id } }
                val activeCls = callClsName?.let { name -> classes.firstOrNull { it.name == name } }

                when {
                    activeStu != null -> {
                        StudentDetailAgendaScreen(
                            student = activeStu,
                            schoolClass = classes.firstOrNull { it.name == activeStu.className },
                            sessions = sessions,
                            allRecords = allRecords,
                            allLateRecords = allLateRecords,
                            allJustifications = allJustifications,
                            onBack = { activeStudentId = null },
                            onUpdateParentContact = { phone, name -> viewModel.updateParentContact(activeStu.id, phone, name) },
                            onJustifyRecord = { rec, reason, docRef -> viewModel.justifyRecord(rec, reason, docRef) }
                        )
                    }
                    activeCls != null && activeSession != null -> {
                        val classStudents = remember(students, activeCls.name) {
                            students.filter { it.className == activeCls.name && it.isActive }.sortedBy { it.displayFullName }
                        }
                        val existingCall = remember(allCalls, activeCls.name, selectedDateKey, activeSession.id) {
                            allCalls.firstOrNull { it.className == activeCls.name && it.dateKey == selectedDateKey && it.sessionId == activeSession.id }
                        }
                        val existingRecords = remember(allRecords, activeCls.name, selectedDateKey, activeSession.id) {
                            allRecords.filter { it.className == activeCls.name && it.dateKey == selectedDateKey && it.sessionId == activeSession.id }
                        }
                        RollCallSessionScreen(
                            schoolClass = activeCls,
                            dateKey = selectedDateKey,
                            session = activeSession,
                            students = classStudents,
                            allStudents = students.filter { it.isActive },
                            settings = settings,
                            faceEngine = faceEngine,
                            metricsTracker = metricsTracker,
                            existingCall = existingCall,
                            existingRecords = existingRecords,
                            onBack = { activeRollCallClassName = null },
                            onOpenStudentDetail = { stu -> activeStudentId = stu.id },
                            onSaveCall = { statusMap, obsMap, validateNow, notes ->
                                viewModel.saveRollCall(
                                    schoolClass = activeCls,
                                    dateKey = selectedDateKey,
                                    session = activeSession,
                                    statusByStudentId = statusMap,
                                    observationByStudentId = obsMap,
                                    studentsInClass = classStudents,
                                    validateNow = validateNow,
                                    notes = notes,
                                    onSaved = { if (validateNow) activeRollCallClassName = null }
                                )
                            }
                        )
                    }
                    tabState == AbsenceTab.DASHBOARD -> {
                    AbsenceDashboardScreen(
                        selectedDateKey = selectedDateKey,
                        periodFilter = periodFilter,
                        dateRange = dateRange,
                        levels = levels,
                        classes = classes,
                        levelFilter = levelFilter,
                        classFilter = classFilter,
                        kpis = kpis,
                        trendPoints = trendPoints,
                        levelSummaries = levelSummaries,
                        classCards = classCards,
                        atRiskStudents = atRiskStudents,
                        onChangePeriod = { viewModel.setPeriodFilter(it) },
                        onChangeLevelFilter = { viewModel.setLevelFilter(it) },
                        onChangeClassFilter = { viewModel.setClassFilter(it) },
                        onPreviousDay = { viewModel.setSelectedDate(AbsenceAnalytics.dateKeyOffsetDays(selectedDateKey, -1)) },
                        onNextDay = { viewModel.setSelectedDate(AbsenceAnalytics.dateKeyOffsetDays(selectedDateKey, 1)) },
                        onToday = { viewModel.setSelectedDate(AbsenceAnalytics.currentDateKey()) },
                        onQuickOpenRollCall = { activeTabName = AbsenceTab.ROLL_CALL.name },
                        onQuickOpenLate = { activeTabName = AbsenceTab.LATE.name },
                        onQuickOpenSms = { activeTabName = AbsenceTab.SMS.name },
                        onQuickOpenStats = { activeTabName = AbsenceTab.STATS.name },
                        onQuickOpenSettings = { activeTabName = AbsenceTab.SETTINGS.name },
                        onQuickOpenStudents = { activeTabName = AbsenceTab.STUDENTS.name },
                        onOpenStudent = { stuId -> activeStudentId = stuId }
                    )
                }
                tabState == AbsenceTab.ROLL_CALL -> {
                    RollCallClassesScreen(
                        selectedDateKey = selectedDateKey,
                        sessions = sessions,
                        selectedSessionId = activeSession?.id,
                        levelSummaries = levelSummaries,
                        classCards = classCards,
                        onPreviousDay = { viewModel.setSelectedDate(AbsenceAnalytics.dateKeyOffsetDays(selectedDateKey, -1)) },
                        onNextDay = { viewModel.setSelectedDate(AbsenceAnalytics.dateKeyOffsetDays(selectedDateKey, 1)) },
                        onToday = { viewModel.setSelectedDate(AbsenceAnalytics.currentDateKey()) },
                        onSelectSession = { viewModel.setSelectedSessionId(it) },
                        onOpenClassRollCall = { cls -> activeRollCallClassName = cls.name },
                        onOpenQuickScan = if (activeSession != null && students.isNotEmpty()) {
                            { showQuickScanDialog = true }
                        } else null
                    )
                }
                tabState == AbsenceTab.LATE -> {
                    LateTrackingScreen(
                        selectedDateKey = selectedDateKey,
                        sessions = sessions,
                        selectedSessionId = activeSession?.id,
                        classes = classes,
                        students = students.filter { it.isActive },
                        allRecords = allRecords,
                        allLateRecords = allLateRecords,
                        toleranceMinutes = settings.lateToleranceMinutes,
                        onDateChange = { viewModel.setSelectedDate(it) },
                        onSessionChange = { viewModel.setSelectedSessionId(it) },
                        onRecordLate = { stu, ses, arrivalMin, obs -> viewModel.recordLateArrival(stu, ses, selectedDateKey, arrivalMin, obs) },
                        onOpenStudent = { stuId -> activeStudentId = stuId }
                    )
                }
                tabState == AbsenceTab.STUDENTS -> {
                    AbsenceStudentsScreen(
                        students = students.filter { it.isActive },
                        classes = classes,
                        levels = levels,
                        allRecords = allRecords,
                        allLateRecords = allLateRecords,
                        selectedDateKey = selectedDateKey,
                        schoolCycleCode = settings.schoolCycle,
                        includePreschool = settings.includePreschool,
                        onOpenStudent = { activeStudentId = it.id },
                        onSaveStudent = { viewModel.saveStudent(it) }
                    )
                }
                tabState == AbsenceTab.STATS -> {
                    AbsenceStatsScreen(
                        currentUser = currentUser,
                        classes = classes,
                        students = students.filter { it.isActive },
                        allRecords = allRecords,
                        allLateRecords = allLateRecords,
                        allCalls = allCalls,
                        levelSummaries = levelSummaries,
                        classCards = classCards,
                        atRiskStudents = atRiskStudents,
                        onExportCsv = { csvExportLauncher.launch("absences_horizon.csv") },
                        onExportPdf = { pdfExportLauncher.launch("rapport_absences_horizon.pdf") },
                        onOpenStudent = { activeStudentId = it }
                    )
                }
                tabState == AbsenceTab.SMS -> {
                    SmsNotificationsScreen(
                        currentUser = currentUser,
                        settings = settings,
                        selectedDateKey = selectedDateKey,
                        smsNotifications = smsNotifications,
                        templates = templates,
                        isSending = isSendingSms,
                        onUpdateSettings = viewModel::updateSettings,
                        onPrepareGroupedSms = viewModel::prepareGroupedDailySms,
                        onSendBatch = viewModel::sendSmsBatch,
                        onRetrySms = viewModel::retrySms,
                        onCancelSms = viewModel::cancelSms,
                        onSaveTemplate = viewModel::saveTemplate,
                        students = students,
                        classes = classes,
                        onSendCustomSms = { selected, body, eventLabel, sendNow, msgLangCode ->
                            viewModel.sendCustomSmsBatch(
                                selectedStudents = selected,
                                messageTemplate = body,
                                eventLabel = eventLabel,
                                sendImmediately = sendNow,
                                dateKey = selectedDateKey,
                                messageLanguageCode = msgLangCode
                            )
                        }
                    )
                }
                tabState == AbsenceTab.SCHEDULE -> {
                    AbsenceScheduleScreen(
                        sessions = sessions,
                        onSaveSession = viewModel::saveSession,
                        onDeleteSession = viewModel::deleteSession,
                        onResetDefaultSchedule = viewModel::resetSessionsToDefault
                    )
                }
                tabState == AbsenceTab.SETTINGS -> {
                    AbsenceSettingsScreen(
                        settings = settings,
                        schoolYears = schoolYears,
                        levels = levels,
                        classes = classes,
                        sessions = sessions,
                        users = users,
                        currentUser = currentUser,
                        auditLogs = auditLogs,
                        onUpdateSettings = viewModel::updateSettings,
                        onSaveSchoolYear = viewModel::saveSchoolYear,
                        onSaveLevel = viewModel::saveLevel,
                        onDeleteLevel = viewModel::deleteLevel,
                        onSaveSession = viewModel::saveSession,
                        onDeleteSession = viewModel::deleteSession,
                        onSaveUser = viewModel::saveUser,
                        onDeleteUser = viewModel::deleteUser,
                        onSwitchUser = { u -> viewModel.updateSettings { it.copy(activeAbsenceUserId = u.id) } },
                        onExportCsv = { csvExportLauncher.launch("absences_horizon.csv") },
                        onExportPdf = { pdfExportLauncher.launch("rapport_absences_horizon.pdf") },
                        onEditDirectorPhoto = { showDirectorPhotoDialog = true },
                        onCreateNewSchoolYear = { newLabel ->
                            viewModel.createAuthorizedSchoolYear(newLabel) { savedLabel ->
                                viewModel.updateSettings { it.copy(schoolYearLabel = savedLabel) }
                            }
                        },
                        onApplySchoolCycle = viewModel::applySchoolCycle
                    )
                }
            }
            }
        }
    }

    androidx.compose.material3.MaterialTheme(
        colorScheme = if (isDark) AbsPurpleDarkColorScheme else AbsPurpleLightColorScheme
    ) {
        CompositionLocalProvider(
            LocalAbsenceStrings provides absStrings,
            LocalAbsenceExtraStrings provides absExtraStrings,
            LocalAbsColors provides absColors,
            LocalLayoutDirection provides absStrings.layoutDirection
        ) {
            BoxWithConstraints(
                modifier = Modifier.fillMaxSize()
            ) {
            val isWide = maxWidth >= 720.dp

            if (isWide) {
                Scaffold(containerColor = absColors.bg, snackbarHost = { SnackbarHost(snackbarHostState) }, contentWindowInsets = WindowInsets(0, 0, 0, 0)) { innerPadding ->
                    Row(modifier = Modifier.fillMaxSize().padding(innerPadding)) {
                        AbsencePurpleSidebar(
                            schoolName = settings.schoolName.ifBlank { absStrings.appTitle },
                            userName = currentUser.displayName,
                            directorName = settings.directorName,
                            userRole = currentUser.role,
                            directorPhotoUri = settings.directorPhotoUri,
                            onEditDirectorPhoto = { showDirectorPhotoDialog = true },
                            activeTab = activeTab,
                            languageCode = absStrings.languageCode,
                            onToggleLanguage = { next -> viewModel.updateSettings { it.copy(language = next) } },
                            onToggleTheme = { useDark -> viewModel.updateSettings { it.copy(themeMode = if (useDark) "SOMBRE" else "CLAIR") } },
                            onSelectTab = {
                                activeStudentId = null
                                activeRollCallClassName = null
                                activeTabName = it.name
                            },
                            onSwitchSpace = onSwitchSpace
                        )
                        Column(modifier = Modifier.weight(1f).fillMaxHeight()) {
                            if (activeStudentId == null && activeRollCallClassName == null) {
                                AbsTopBar(
                                    title = tabTopBarTitle(activeTab, absStrings),
                                    onBack = { if (activeTab != AbsenceTab.DASHBOARD) activeTabName = AbsenceTab.DASHBOARD.name else onSwitchSpace() },
                                    rightIcon = Icons.Rounded.Notifications,
                                    rightContentDescription = absStrings.hubNotificationsDesc,
                                    rightTestTag = "abs_topbar_notifications_btn",
                                    rightBadgeCount = hubPendingTasks.size,
                                    onRightClick = { showTasksSheet = true }
                                )
                            }
                            contentBody(Modifier.weight(1f).fillMaxWidth())
                        }
                    }
                }
        } else {
            val bottomTabs = remember {
                listOf(AbsenceTab.DASHBOARD, AbsenceTab.STUDENTS, AbsenceTab.SMS)
            }
            ModalNavigationDrawer(
                drawerState = drawerState,
                drawerContent = {
                    AbsencePurpleSidebar(
                        schoolName = settings.schoolName.ifBlank { absStrings.appTitle },
                        userName = currentUser.displayName,
                        directorName = settings.directorName,
                        userRole = currentUser.role,
                        directorPhotoUri = settings.directorPhotoUri,
                        onEditDirectorPhoto = {
                            scope.launch { drawerState.close() }
                            showDirectorPhotoDialog = true
                        },
                        activeTab = activeTab,
                        languageCode = absStrings.languageCode,
                        onToggleLanguage = { next -> viewModel.updateSettings { it.copy(language = next) } },
                        onToggleTheme = { useDark -> viewModel.updateSettings { it.copy(themeMode = if (useDark) "SOMBRE" else "CLAIR") } },
                        onSelectTab = {
                            scope.launch { drawerState.close() }
                            activeStudentId = null
                            activeRollCallClassName = null
                            activeTabName = it.name
                        },
                        onSwitchSpace = {
                            scope.launch { drawerState.close() }
                            onSwitchSpace()
                        }
                    )
                }
            ) {
                Scaffold(
                    containerColor = absColors.bg,
                    snackbarHost = { SnackbarHost(snackbarHostState) },
                    contentWindowInsets = WindowInsets(0, 0, 0, 0),
                    topBar = {
                        if (activeStudentId == null && activeRollCallClassName == null) {
                            val isPrimaryTab = activeTab == AbsenceTab.DASHBOARD ||
                                activeTab == AbsenceTab.STUDENTS ||
                                activeTab == AbsenceTab.SMS
                            AbsTopBar(
                                title = tabTopBarTitle(activeTab, absStrings),
                                leftIcon = if (isPrimaryTab) Icons.Rounded.Menu else null,
                                leftContentDescription = if (isPrimaryTab) {
                                    when (absStrings.languageCode.uppercase()) {
                                        "AR" -> "القائمة"
                                        "EN" -> "Menu"
                                        else -> "Menu"
                                    }
                                } else {
                                    when (absStrings.languageCode.uppercase()) {
                                        "AR" -> "رجوع"
                                        "EN" -> "Back"
                                        else -> "Retour"
                                    }
                                },
                                leftTestTag = if (isPrimaryTab) "abs_topbar_menu_btn" else "abs_topbar_back",
                                onBack = {
                                    if (isPrimaryTab) {
                                        scope.launch { drawerState.open() }
                                    } else {
                                        activeTabName = AbsenceTab.DASHBOARD.name
                                    }
                                },
                                rightIcon = Icons.Rounded.Notifications,
                                rightContentDescription = absStrings.hubNotificationsDesc,
                                rightTestTag = "abs_topbar_notifications_btn",
                                rightBadgeCount = hubPendingTasks.size,
                                onRightClick = { showTasksSheet = true }
                            )
                        }
                    },
                    bottomBar = {
                        if (activeStudentId == null && activeRollCallClassName == null && activeTab != AbsenceTab.SETTINGS) {
                            FloatingAbsenceBottomBar(
                                tabs = bottomTabs,
                                activeTab = activeTab,
                                pendingSmsCount = pendingSmsCount,
                                absStrings = absStrings,
                                onSelectTab = { activeTabName = it.name }
                            )
                        }
                    }
                ) { innerPadding ->
                    contentBody(Modifier.fillMaxSize().padding(innerPadding))
                }
            }
        }
        // Floating arrival toast that tucks toward the top-right bell icon
        val latestHubTask = hubPendingTasks.firstOrNull()
        var shownToastIds by rememberSaveable { mutableStateOf(listOf<String>()) }
        var activeToastTask by remember { mutableStateOf<HubPendingTask?>(null) }
        LaunchedEffect(latestHubTask?.id) {
            if (latestHubTask != null && latestHubTask.id !in shownToastIds) {
                activeToastTask = latestHubTask
                shownToastIds = (shownToastIds + latestHubTask.id).takeLast(12)
            }
        }
        activeToastTask?.let { task ->
            FloatingNotificationToast(
                visible = activeToastTask != null && !showTasksSheet,
                title = task.title,
                subtitle = task.subtitle,
                icon = task.icon,
                accentColor = task.iconTint,
                cardColor = absColors.card,
                borderColor = absColors.border,
                textPrimary = absColors.textPrimary,
                textSecondary = absColors.textSecondary,
                isRtl = absStrings.isArabic,
                onTap = {
                    activeToastTask = null
                    showTasksSheet = true
                },
                onDismissFinished = { activeToastTask = null },
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .statusBarsPadding()
                    .padding(top = 60.dp, start = 16.dp, end = 16.dp)
                    .widthIn(max = 520.dp)
            )
        }
    }
    }
            if (showQuickScanDialog && activeSession != null) {
                AbsenceQuickScanDialog(
                    dateKey = selectedDateKey,
                    session = activeSession,
                    students = students.filter { it.isActive },
                    settings = settings,
                    faceEngine = faceEngine,
                    metricsTracker = metricsTracker,
                    onMarkStudent = { stu, targetStatus, methodLabel ->
                        viewModel.recordQuickScanAttendance(
                            student = stu,
                            session = activeSession,
                            dateKey = selectedDateKey,
                            targetStatus = targetStatus,
                            methodLabel = methodLabel
                        )
                    },
                    onDismiss = { showQuickScanDialog = false }
                )
            }
            if (showDirectorPhotoDialog) {
                DirectorPhotoEditDialog(
                    currentPhotoUri = settings.directorPhotoUri,
                    directorName = settings.directorName.ifBlank { currentUser.displayName },
                    languageCode = settings.language,
                    onPickPhotoUri = viewModel::updateDirectorPhotoFromUri,
                    onResetToDefault = viewModel::resetDirectorPhotoToDefault,
                    onDismiss = { showDirectorPhotoDialog = false }
                )
            }
            if (showTasksSheet) {
                HubPendingTasksSheet(
                    pendingTasks = hubPendingTasks,
                    languageCode = settings.language,
                    onDismiss = { showTasksSheet = false }
                )
            }
    }
}

@Composable
private fun FloatingAbsenceBottomBar(
    tabs: List<AbsenceTab>,
    activeTab: AbsenceTab,
    pendingSmsCount: Int,
    absStrings: AbsenceStrings,
    onSelectTab: (AbsenceTab) -> Unit
) {
    val absColors = LocalAbsColors.current
    val isDark = absColors.isDark
    val selectedIndex = tabs.indexOf(activeTab)
    val hasActivePill = selectedIndex >= 0
    val purpleGlow = if (isDark) Color(0xFF7C3AED) else Color(0xFF6D28D9)
    val inactiveInk = if (isDark) Color(0xFFC4BFE0) else Color(0xFF564875)
    val barBg = if (isDark) Color(0xFF1A1830) else Color.White
    val barBgEnd = if (isDark) Color(0xFF141226) else Color(0xFFFAF7FF)
    val barBorder = if (isDark) Color.White.copy(alpha = 0.12f) else Color(0xFFF3EEFF)

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(horizontal = 20.dp, vertical = 12.dp),
        contentAlignment = Alignment.Center
    ) {
        Surface(
            shape = CircleShape,
            color = barBg,
            border = BorderStroke(1.5.dp, barBorder),
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 440.dp)
                .height(74.dp)
                .shadow(
                    elevation = if (isDark) 14.dp else 18.dp,
                    shape = CircleShape,
                    clip = false,
                    ambientColor = purpleGlow.copy(alpha = if (isDark) 0.42f else 0.28f),
                    spotColor = purpleGlow.copy(alpha = if (isDark) 0.46f else 0.34f)
                )
        ) {
            BoxWithConstraints(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            listOf(barBg, barBgEnd)
                        )
                    )
                    .padding(horizontal = 6.dp, vertical = 6.dp)
            ) {
                val tabCount = tabs.size.coerceAtLeast(1)
                val slotWidth = maxWidth / tabCount
                val pillOffset by animateDpAsState(
                    targetValue = slotWidth * selectedIndex.coerceAtLeast(0),
                    animationSpec = spring(
                        dampingRatio = 0.80f,
                        stiffness = Spring.StiffnessMediumLow
                    ),
                    label = "absence_nav_pill_offset"
                )

                // Luminous sliding purple active pill
                if (hasActivePill) {
                    Box(
                        modifier = Modifier
                            .offset(x = pillOffset)
                            .width(slotWidth)
                            .fillMaxHeight()
                            .shadow(
                                elevation = 10.dp,
                                shape = CircleShape,
                                clip = false,
                                ambientColor = purpleGlow.copy(alpha = 0.42f),
                                spotColor = Color(0xFF5B21B6).copy(alpha = 0.52f)
                            )
                            .clip(CircleShape)
                            .background(
                                Brush.verticalGradient(
                                    listOf(
                                        Color(0xFF7D3BF5),
                                        Color(0xFF6321EE),
                                        Color(0xFF5618D9)
                                    )
                                )
                            )
                    ) {
                        // Subtle top glass sheen matching mockup
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .fillMaxHeight(0.46f)
                                .background(
                                    Brush.verticalGradient(
                                        listOf(
                                            Color.White.copy(alpha = 0.20f),
                                            Color.Transparent
                                        )
                                    )
                                )
                        )
                    }
                }

                // Interactive tab items
                Row(
                    modifier = Modifier.fillMaxSize(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    tabs.forEach { tab ->
                        val isSelected = tab == activeTab
                        val label = localizedTabShortLabel(tab, absStrings)
                        val contentColor by animateColorAsState(
                            targetValue = if (isSelected) Color.White else inactiveInk,
                            label = "absence_nav_tint_${tab.name}"
                        )
                        val interactionSource = remember { MutableInteractionSource() }

                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight()
                                .clip(CircleShape)
                                .pressScale(interactionSource, pressedScale = 0.93f)
                                .semantics {
                                    this.selected = isSelected
                                    this.role = Role.Tab
                                }
                                .clickable(
                                    interactionSource = interactionSource,
                                    indication = null,
                                    onClick = { onSelectTab(tab) }
                                )
                                .testTag(tab.testTag),
                            contentAlignment = Alignment.Center
                        ) {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.Center
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    val reducedMotion = LocalReducedMotion.current
                                    val iconScale by animateFloatAsState(
                                        targetValue = if (isSelected && !reducedMotion) 1.08f else 1f,
                                        animationSpec = HorizonMotion.quickSpring(),
                                        label = "bottom_tab_scale_${tab.name}"
                                    )
                                    Icon(
                                        imageVector = tab.icon,
                                        contentDescription = label,
                                        tint = contentColor,
                                        modifier = Modifier
                                            .size(25.dp)
                                            .graphicsLayer {
                                                scaleX = iconScale
                                                scaleY = iconScale
                                            }
                                    )
                                    if (tab == AbsenceTab.SMS) {
                                        androidx.compose.animation.AnimatedVisibility(
                                            visible = pendingSmsCount > 0,
                                            enter = if (reducedMotion) fadeIn(tween(0)) else fadeIn(tween(150)) + scaleIn(initialScale = 0.4f, animationSpec = HorizonMotion.quickSpring()),
                                            exit = if (reducedMotion) fadeOut(tween(0)) else fadeOut(tween(120)) + scaleOut(targetScale = 0.4f),
                                            modifier = Modifier
                                                .align(Alignment.TopEnd)
                                                .offset(x = 8.dp, y = (-5).dp)
                                        ) {
                                            Box(
                                                modifier = Modifier
                                                    .size(18.dp)
                                                    .clip(CircleShape)
                                                    .background(AbsColors.RedSolid)
                                                    .border(1.5.dp, if (isSelected) Color(0xFF6321EE) else barBg, CircleShape),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                AnimatedContent(
                                                    targetState = if (pendingSmsCount > 9) "9+" else "$pendingSmsCount",
                                                    transitionSpec = {
                                                        if (reducedMotion) fadeIn(tween(0)) togetherWith fadeOut(tween(0))
                                                        else (fadeIn(tween(130)) + slideInVertically { -it / 2 }) togetherWith (fadeOut(tween(100)) + slideOutVertically { it / 2 })
                                                    },
                                                    label = "sms_badge_roll"
                                                ) { countLabel ->
                                                    Text(
                                                        text = countLabel,
                                                        color = Color.White,
                                                        fontSize = 9.sp,
                                                        fontWeight = FontWeight.ExtraBold,
                                                        maxLines = 1
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = label,
                                    color = contentColor,
                                    fontSize = 12.5.sp,
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.SemiBold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

private fun localizedTabShortLabel(tab: AbsenceTab, s: AbsenceStrings): String = when (tab) {
    AbsenceTab.DASHBOARD -> when (s.languageCode.uppercase()) {
        "AR" -> "الرئيسية"
        "EN" -> "Home"
        else -> "Tableau"
    }
    AbsenceTab.ROLL_CALL -> when (s.languageCode.uppercase()) {
        "AR" -> "المناداة"
        "EN" -> "Roll Call"
        else -> "Appel"
    }
    AbsenceTab.LATE -> when (s.languageCode.uppercase()) {
        "AR" -> "التأخر"
        "EN" -> "Late"
        else -> "Retards"
    }
    AbsenceTab.STUDENTS -> when (s.languageCode.uppercase()) {
        "AR" -> "التلاميذ"
        "EN" -> "Students"
        else -> "Élèves"
    }
    AbsenceTab.STATS -> when (s.languageCode.uppercase()) {
        "AR" -> "إحصاء"
        "EN" -> "Stats"
        else -> "Stats"
    }
    AbsenceTab.SMS -> "SMS"
    AbsenceTab.SCHEDULE -> when (s.languageCode.uppercase()) {
        "AR" -> "التوقيت"
        "EN" -> "Schedule"
        else -> "Horaires"
    }
    AbsenceTab.SETTINGS -> when (s.languageCode.uppercase()) {
        "AR" -> "إعدادات"
        "EN" -> "Settings"
        else -> "Paramètres"
    }
}

private fun tabTopBarTitle(tab: AbsenceTab, s: AbsenceStrings): String = when (tab) {
    AbsenceTab.DASHBOARD -> s.tabDashboard
    AbsenceTab.ROLL_CALL -> s.tabRollCall
    AbsenceTab.LATE -> s.tabLate
    AbsenceTab.STUDENTS -> s.tabStudents
    AbsenceTab.STATS -> s.tabStats
    AbsenceTab.SMS -> s.tabSms
    AbsenceTab.SCHEDULE -> when (s.languageCode.uppercase()) {
        "AR" -> "التوقيت والحصص"
        "EN" -> "Schedule & Slots"
        else -> "Horaires"
    }
    AbsenceTab.SETTINGS -> s.tabSettings
}

@Composable
private fun AbsencePurpleSidebar(
    schoolName: String,
    userName: String,
    directorName: String = "",
    userRole: String,
    directorPhotoUri: String = "",
    onEditDirectorPhoto: (() -> Unit)? = null,
    activeTab: AbsenceTab,
    languageCode: String,
    onToggleLanguage: (String) -> Unit,
    onToggleTheme: (useDark: Boolean) -> Unit,
    onSelectTab: (AbsenceTab) -> Unit,
    onSwitchSpace: () -> Unit
) {
    val isDark = LocalAbsColors.current.isDark
    val s = LocalAbsenceStrings.current
    val x = LocalAbsenceExtraStrings.current
    val isDirector = userRole == UserRole.DIRECTEUR
    val roleLabel = x.localizedRole(userRole)
    val resolvedDisplayName = remember(isDirector, directorName, userName, roleLabel) {
        val primary = if (isDirector) directorName.trim() else userName.trim()
        val fallback = if (isDirector) userName.trim() else ""
        when {
            primary.isNotBlank() && !primary.equals(roleLabel, ignoreCase = true) -> primary
            fallback.isNotBlank() && !fallback.equals(roleLabel, ignoreCase = true) -> fallback
            else -> ""
        }
    }
    val photoCopy = directorPhotoCopyForLanguage(languageCode)
    val sidebarGradient = if (isDark) {
        listOf(Color(0xFF1A1038), Color(0xFF28165B), Color(0xFF3A1E85))
    } else {
        listOf(AbsColors.PurpleDeep, AbsColors.PurpleDark, AbsColors.PurplePrimary)
    }
    Box(
        modifier = Modifier
            .width(258.dp)
            .fillMaxHeight()
            .background(Brush.verticalGradient(sidebarGradient))
    ) {
        // Subtle translucent royal-violet wave accents
        androidx.compose.foundation.Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            val topWave = androidx.compose.ui.graphics.Path().apply {
                moveTo(0f, 0f)
                lineTo(w, 0f)
                lineTo(w, h * 0.16f)
                cubicTo(w * 0.65f, h * 0.24f, w * 0.35f, h * 0.10f, 0f, h * 0.20f)
                close()
            }
            drawPath(path = topWave, color = Color.White.copy(alpha = 0.08f))
            val bottomWave = androidx.compose.ui.graphics.Path().apply {
                moveTo(0f, h * 0.88f)
                cubicTo(w * 0.35f, h * 0.82f, w * 0.65f, h * 0.96f, w, h * 0.84f)
                lineTo(w, h)
                lineTo(0f, h)
                close()
            }
            drawPath(path = bottomWave, color = Color.White.copy(alpha = 0.07f))
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(horizontal = 14.dp, vertical = 18.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                // Director / User profile card (starts directly at the top of the sidebar)
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = Color.White.copy(alpha = 0.14f),
                    border = BorderStroke(1.dp, Color.White.copy(alpha = 0.22f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(18.dp))
                        .then(
                            if (isDirector && onEditDirectorPhoto != null) {
                                Modifier
                                    .testTag("abs_sidebar_director_profile")
                                    .clickable { onEditDirectorPhoto() }
                            } else Modifier
                        )
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        if (isDirector) {
                            DirectorAvatar(
                                photoUri = directorPhotoUri,
                                contentDescription = resolvedDisplayName.ifBlank { roleLabel },
                                size = 44.dp,
                                borderColor = Color.White,
                                borderWidth = 1.5.dp
                            )
                        } else {
                            Box(
                                modifier = Modifier
                                    .size(44.dp)
                                    .clip(CircleShape)
                                    .background(Color.White),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = resolvedDisplayName.ifBlank { roleLabel }.take(1).uppercase(),
                                    color = AbsColors.PurpleDeep,
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.ExtraBold
                                )
                            }
                        }
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(2.dp)
                        ) {
                            Text(
                                text = roleLabel,
                                color = Color.White,
                                fontSize = 14.5.sp,
                                fontWeight = FontWeight.ExtraBold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            if (resolvedDisplayName.isNotBlank()) {
                                Text(
                                    text = resolvedDisplayName,
                                    color = Color.White.copy(alpha = 0.85f),
                                    fontSize = 11.5.sp,
                                    fontWeight = FontWeight.Medium,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                        if (isDirector && onEditDirectorPhoto != null) {
                            Icon(
                                imageVector = Icons.Rounded.PhotoCamera,
                                contentDescription = photoCopy.editContentDescription,
                                tint = Color.White.copy(alpha = 0.92f),
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                }

                Spacer(Modifier.height(14.dp))

                // All 7 navigation sections in exact original order
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    AbsenceTab.entries.forEach { tab ->
                        val selected = tab == activeTab
                        val label = localizedTabShortLabel(tab, s)
                        val bgColor = if (selected) Color.White else Color.Transparent
                        val iconBoxBg = if (selected) AbsColors.PurpleSoft else Color.White.copy(alpha = 0.14f)
                        val iconTint = if (selected) AbsColors.PurplePrimary else Color.White
                        val textColor = if (selected) AbsColors.PurpleDeep else Color.White
                        val elevationDp = if (selected) 4.dp else 0.dp
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = bgColor,
                            shadowElevation = elevationDp,
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 48.dp)
                                .clip(RoundedCornerShape(16.dp))
                                .clickable { onSelectTab(tab) }
                                .testTag(tab.testTag)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(30.dp)
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(iconBoxBg),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        tab.icon,
                                        contentDescription = label,
                                        tint = iconTint,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                                Spacer(Modifier.width(12.dp))
                                Text(
                                    label,
                                    color = textColor,
                                    fontSize = 14.sp,
                                    fontWeight = if (selected) FontWeight.ExtraBold else FontWeight.SemiBold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.weight(1f)
                                )
                                if (selected) {
                                    Box(
                                        modifier = Modifier
                                            .size(7.dp)
                                            .clip(CircleShape)
                                            .background(AbsColors.PurplePrimary)
                                    )
                                }
                            }
                        }
                    }

                    // School name placed directly after Settings button at the bottom of the menu
                    if (schoolName.isNotBlank()) {
                        Spacer(Modifier.height(6.dp))
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp, vertical = 6.dp)
                                .testTag("abs_sidebar_school_name"),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(28.dp)
                                    .clip(RoundedCornerShape(9.dp))
                                    .background(Color.White.copy(alpha = 0.14f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.School,
                                    contentDescription = schoolName,
                                    tint = Color.White.copy(alpha = 0.90f),
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                            Text(
                                text = schoolName,
                                color = Color.White.copy(alpha = 0.92f),
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }
            }

            Spacer(Modifier.height(10.dp))

            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                // Theme (Light / Dark) segmented toggle
                val lightLabel = when (languageCode.uppercase()) {
                    "AR" -> "فاتح"
                    "EN" -> "Light"
                    else -> "Clair"
                }
                val darkLabel = when (languageCode.uppercase()) {
                    "AR" -> "داكن"
                    "EN" -> "Dark"
                    else -> "Sombre"
                }
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = Color.White.copy(alpha = 0.16f),
                    border = BorderStroke(1.dp, Color.White.copy(alpha = 0.18f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(4.dp),
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        listOf(
                            false to (Icons.Rounded.LightMode to lightLabel),
                            true to (Icons.Rounded.DarkMode to darkLabel)
                        ).forEach { (optionDark, iconAndLabel) ->
                            val active = isDark == optionDark
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = if (active) Color.White else Color.Transparent,
                                shadowElevation = if (active) 2.dp else 0.dp,
                                modifier = Modifier
                                    .weight(1f)
                                    .heightIn(min = 48.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .clickable { onToggleTheme(optionDark) }
                                    .testTag(if (optionDark) "abs_sidebar_theme_dark" else "abs_sidebar_theme_light")
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(5.dp, Alignment.CenterHorizontally)
                                ) {
                                    Icon(
                                        imageVector = iconAndLabel.first,
                                        contentDescription = iconAndLabel.second,
                                        tint = if (active) AbsColors.PurpleDeep else Color.White,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Text(
                                        text = iconAndLabel.second,
                                        color = if (active) AbsColors.PurpleDeep else Color.White,
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }
                    }
                }

                // FR / AR segmented toggle
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = Color.White.copy(alpha = 0.16f),
                    border = BorderStroke(1.dp, Color.White.copy(alpha = 0.18f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(4.dp),
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        listOf("FR" to "FR", "EN" to "EN", "AR" to "عربي").forEach { (code, lbl) ->
                            val active = languageCode.equals(code, ignoreCase = true)
                            val pillBg = if (active) Color.White else Color.Transparent
                            val pillText = if (active) AbsColors.PurpleDeep else Color.White
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = pillBg,
                                shadowElevation = if (active) 2.dp else 0.dp,
                                modifier = Modifier
                                    .weight(1f)
                                    .heightIn(min = 48.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .clickable { onToggleLanguage(code) }
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Text(
                                        text = lbl,
                                        color = pillText,
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.ExtraBold
                                    )
                                }
                            }
                        }
                    }
                }

                // Switch space button
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = Color.White.copy(alpha = 0.18f),
                    border = BorderStroke(1.dp, Color.White.copy(alpha = 0.25f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .pressBounceClickable(pressedScale = 0.96f) { onSwitchSpace() }
                        .testTag("absence_switch_space_btn")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Icon(Icons.Rounded.SwapHoriz, contentDescription = s.switchSpace, tint = Color.White, modifier = Modifier.size(19.dp))
                        Spacer(Modifier.width(8.dp))
                        Text(s.switchSpace, color = Color.White, fontWeight = FontWeight.ExtraBold, fontSize = 13.sp)
                    }
                }
            }
        }
    }
}
