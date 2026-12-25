package com.example.ui.viewmodel

import android.app.Application
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.absence.AbsenceAnalytics
import com.example.absence.AbsenceDashboardKpis
import com.example.absence.AbsenceExportHelper
import com.example.absence.AtRiskStudentItem
import com.example.absence.ClassCallCardUi
import com.example.absence.LevelSummaryStats
import com.example.absence.SmsSendResult
import com.example.absence.StudentAttendanceSummary
import com.example.absence.TrendDayPoint
import com.example.data.local.AppDatabase
import com.example.data.local.AppSettings
import com.example.data.local.DirectorPhotoStorage
import com.example.data.local.SettingsStore
import com.example.data.local.entity.SchoolClassEntity
import com.example.data.local.entity.StudentEntity
import com.example.data.local.entity.absence.AbsenceJustificationEntity
import com.example.data.local.entity.absence.AbsenceRecordEntity
import com.example.data.local.entity.absence.AppUserEntity
import com.example.data.local.entity.absence.AttendanceCallEntity
import com.example.data.local.entity.absence.AuditLogEntity
import com.example.data.local.entity.absence.LateRecordEntity
import com.example.data.local.entity.absence.LevelEntity
import com.example.data.local.entity.absence.NotificationTemplateEntity
import com.example.data.local.entity.absence.SchoolYearEntity
import com.example.data.local.entity.absence.SessionEntity
import com.example.data.local.entity.absence.SmsNotificationEntity
import com.example.data.local.entity.absence.UserRole
import com.example.absence.SchoolCycle
import com.example.absence.SchoolCycleConfig
import com.example.data.repository.AbsenceRepository
import com.example.data.repository.CanteenRepository
import com.example.ui.components.LocalImageBitmapCache
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.util.Calendar

enum class AbsencePeriodFilter(val label: String) {
    TODAY("Aujourd'hui"),
    WEEK("Cette semaine"),
    MONTH("Ce mois"),
    CUSTOM("Personnalisée");

    fun localizedLabel(isArabic: Boolean): String = localizedLabel(if (isArabic) "AR" else "FR")

    fun localizedLabel(languageCode: String): String = when (languageCode.uppercase()) {
        "AR" -> when (this) {
            TODAY -> "اليوم"
            WEEK -> "هذا الأسبوع"
            MONTH -> "هذا الشهر"
            CUSTOM -> "فترة مخصصة"
        }
        "EN" -> when (this) {
            TODAY -> "Today"
            WEEK -> "This week"
            MONTH -> "This month"
            CUSTOM -> "Custom"
        }
        else -> label
    }
}

class AbsenceViewModel(application: Application) : AndroidViewModel(application) {

    private val database = AppDatabase.getInstance(application)
    private val settingsStore = SettingsStore(application)
    val repository = AbsenceRepository(application, database)
    private val schoolDao = database.schoolDao()

    val settings: StateFlow<AppSettings> = settingsStore.settingsFlow
        .stateIn(viewModelScope, SharingStarted.Eagerly, settingsStore.getFastInitialSettings())

    val classes: StateFlow<List<SchoolClassEntity>> = schoolDao.observeClasses()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val students: StateFlow<List<StudentEntity>> = schoolDao.observeAllStudents()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val levels: StateFlow<List<LevelEntity>> = repository.levels
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val sessions: StateFlow<List<SessionEntity>> = repository.sessions
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val schoolYears: StateFlow<List<SchoolYearEntity>> = repository.schoolYears
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allCalls: StateFlow<List<AttendanceCallEntity>> = repository.allCalls
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allRecords: StateFlow<List<AbsenceRecordEntity>> = repository.allRecords
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allLateRecords: StateFlow<List<LateRecordEntity>> = repository.allLateRecords
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allJustifications: StateFlow<List<AbsenceJustificationEntity>> = repository.allJustifications
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val templates: StateFlow<List<NotificationTemplateEntity>> = repository.templates
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val smsNotifications: StateFlow<List<SmsNotificationEntity>> = repository.smsNotifications
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val users: StateFlow<List<AppUserEntity>> = repository.users
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val auditLogs: StateFlow<List<AuditLogEntity>> = repository.auditLogs
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val _selectedDateKey = MutableStateFlow(AbsenceAnalytics.currentDateKey())
    val selectedDateKey: StateFlow<String> = _selectedDateKey.asStateFlow()

    private val _selectedSessionId = MutableStateFlow<Int?>(null)
    val selectedSessionId: StateFlow<Int?> = _selectedSessionId.asStateFlow()

    private val _periodFilter = MutableStateFlow(AbsencePeriodFilter.TODAY)
    val periodFilter: StateFlow<AbsencePeriodFilter> = _periodFilter.asStateFlow()

    private val _customStartDateKey = MutableStateFlow(AbsenceAnalytics.dateKeyOffsetDays(AbsenceAnalytics.currentDateKey(), -6))
    val customStartDateKey: StateFlow<String> = _customStartDateKey.asStateFlow()

    private val _customEndDateKey = MutableStateFlow(AbsenceAnalytics.currentDateKey())
    val customEndDateKey: StateFlow<String> = _customEndDateKey.asStateFlow()

    private val _levelFilter = MutableStateFlow<String?>(null)
    val levelFilter: StateFlow<String?> = _levelFilter.asStateFlow()

    private val _classFilter = MutableStateFlow<String?>(null)
    val classFilter: StateFlow<String?> = _classFilter.asStateFlow()

    private val _snackbarMessage = MutableStateFlow<String?>(null)
    val snackbarMessage: StateFlow<String?> = _snackbarMessage.asStateFlow()

    private val _isSendingSms = MutableStateFlow(false)
    val isSendingSms: StateFlow<Boolean> = _isSendingSms.asStateFlow()

    val currentUser: StateFlow<AppUserEntity> = combine(users, settings) { userList, cfg ->
        userList.firstOrNull { it.id == cfg.activeAbsenceUserId && it.isActive }
            ?: userList.firstOrNull { it.role == UserRole.DIRECTEUR }
            ?: AppUserEntity.defaultUsers().first()
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), AppUserEntity.defaultUsers().first())

    init {
        viewModelScope.launch {
            val setupCompleted = settingsStore.getFastInitialSettings().schoolSetupCompleted
            repository.ensureDefaultsSeeded(seedSchoolYear = setupCompleted)
            val allSessions = database.absenceDao().getSessionsOnce()
            val nowMin = AbsenceAnalytics.minutesFromMidnight()
            val current = allSessions.firstOrNull { it.isEnabled && nowMin in it.startMinutes..it.endMinutes }
                ?: allSessions.firstOrNull { it.isEnabled }
            if (_selectedSessionId.value == null && current != null) {
                _selectedSessionId.value = current.id
            }
        }
        viewModelScope.launch {
            classes.collect {
                if (it.isNotEmpty()) {
                    val cur = settingsStore.getFastInitialSettings()
                    repository.syncLevelsFromExistingClasses(
                        fallbackCycle = com.example.absence.SchoolCycle.fromCode(cur.schoolCycle),
                        includePreschool = cur.includePreschool,
                        language = cur.language
                    )
                }
            }
        }
    }

    fun setSelectedDate(dateKey: String) {
        _selectedDateKey.value = dateKey
    }

    fun setSelectedSessionId(sessionId: Int) {
        _selectedSessionId.value = sessionId
    }

    fun setPeriodFilter(filter: AbsencePeriodFilter) {
        _periodFilter.value = filter
    }

    fun setCustomDateRange(startDateKey: String, endDateKey: String) {
        _customStartDateKey.value = minOf(startDateKey, endDateKey)
        _customEndDateKey.value = maxOf(startDateKey, endDateKey)
    }

    fun setLevelFilter(levelCode: String?) {
        _levelFilter.value = levelCode
        if (levelCode != null && _classFilter.value != null) {
            val match = classes.value.firstOrNull { it.name == _classFilter.value }
            if (match != null && AbsenceAnalytics.resolveLevelCode(match) != levelCode) {
                _classFilter.value = null
            }
        }
    }

    fun setClassFilter(className: String?) {
        _classFilter.value = className
    }

    fun clearSnackbar() {
        _snackbarMessage.value = null
    }

    fun showMessage(msg: String) {
        _snackbarMessage.value = msg
    }

    fun activeDateRange(): Pair<String, String> {
        val today = _selectedDateKey.value
        return when (_periodFilter.value) {
            AbsencePeriodFilter.TODAY -> today to today
            AbsencePeriodFilter.WEEK -> AbsenceAnalytics.dateKeyOffsetDays(today, -6) to today
            AbsencePeriodFilter.MONTH -> {
                val cal = Calendar.getInstance()
                val yearMonth = today.take(7)
                val start = "$yearMonth-01"
                start to today.ifBlank { AbsenceAnalytics.currentDateKey(cal) }
            }
            AbsencePeriodFilter.CUSTOM -> _customStartDateKey.value to _customEndDateKey.value
        }
    }

    fun computeKpisForCurrentScope(
        allClasses: List<SchoolClassEntity>,
        allStudents: List<StudentEntity>,
        records: List<AbsenceRecordEntity>,
        calls: List<AttendanceCallEntity>,
        lates: List<LateRecordEntity>,
        dateRange: Pair<String, String>,
        lvlFilter: String?,
        clsFilter: String?
    ): AbsenceDashboardKpis {
        val scopedClasses = allClasses.filter { cls ->
            (lvlFilter == null || AbsenceAnalytics.resolveLevelCode(cls) == lvlFilter) &&
                (clsFilter == null || cls.name == clsFilter)
        }
        val scopedClassNames = scopedClasses.map { it.name }.toSet()
        val scopedStudents = allStudents.filter { it.className in scopedClassNames }
        val scopedRecords = records.filter {
            it.dateKey in dateRange.first..dateRange.second && it.className in scopedClassNames
        }
        val scopedCalls = calls.filter {
            it.dateKey in dateRange.first..dateRange.second && it.className in scopedClassNames
        }
        val scopedLates = lates.filter {
            it.dateKey in dateRange.first..dateRange.second && it.className in scopedClassNames
        }
        return AbsenceAnalytics.computeDashboardKpis(
            totalStudentsInScope = scopedStudents.size,
            totalClassesInScope = scopedClasses.size,
            recordsInRange = scopedRecords,
            callsInRange = scopedCalls,
            lateRecordsInRange = scopedLates
        )
    }

    private fun lang(): String = settings.value.language.uppercase()

    private fun currentLocale(languageCode: String = lang()): java.util.Locale = when (languageCode.uppercase()) {
        "AR" -> java.util.Locale("ar", "DZ")
        "EN" -> java.util.Locale.ENGLISH
        else -> java.util.Locale.FRANCE
    }

    fun compute7DayTrend(
        endDateKey: String,
        allClasses: List<SchoolClassEntity>,
        records: List<AbsenceRecordEntity>,
        lates: List<LateRecordEntity>,
        lvlFilter: String?,
        clsFilter: String?,
        locale: java.util.Locale = currentLocale(),
        calls: List<AttendanceCallEntity>? = null
    ): List<TrendDayPoint> {
        val scopedNames = allClasses.filter { cls ->
            (lvlFilter == null || AbsenceAnalytics.resolveLevelCode(cls) == lvlFilter) &&
                (clsFilter == null || cls.name == clsFilter)
        }.map { it.name }.toSet()
        val keys = AbsenceAnalytics.computeLastNDaysKeys(endDateKey, 7)
        return AbsenceAnalytics.computeTrend(
            dateKeys = keys,
            records = records.filter { it.className in scopedNames },
            lateRecords = lates.filter { it.className in scopedNames },
            locale = locale,
            calls = calls?.filter { it.className in scopedNames }
        )
    }

    fun buildClassCardsForSession(
        allClasses: List<SchoolClassEntity>,
        allStudents: List<StudentEntity>,
        calls: List<AttendanceCallEntity>,
        records: List<AbsenceRecordEntity>,
        dateKey: String,
        session: SessionEntity?,
        user: AppUserEntity
    ): List<ClassCallCardUi> {
        val accessible = allClasses.filter { user.canAccessClass(it.name) }
        val sId = session?.id ?: -1
        return AbsenceAnalytics.buildClassCallCards(
            classes = accessible,
            students = allStudents,
            callsForDateSession = calls.filter { it.dateKey == dateKey && it.sessionId == sId },
            recordsForDateSession = records.filter { it.dateKey == dateKey && it.sessionId == sId },
            session = session,
            selectedDateKey = dateKey,
            todayDateKey = AbsenceAnalytics.currentDateKey(),
            nowMinutesFromMidnight = AbsenceAnalytics.minutesFromMidnight()
        )
    }

    fun buildLevelSummaries(
        allLevels: List<LevelEntity>,
        classCards: List<ClassCallCardUi>,
        language: String = lang()
    ): List<LevelSummaryStats> = AbsenceAnalytics.buildLevelSummaries(allLevels, classCards, language)

    fun computeStudentSummary(
        student: StudentEntity,
        records: List<AbsenceRecordEntity>,
        lates: List<LateRecordEntity>
    ): StudentAttendanceSummary = AbsenceAnalytics.computeStudentSummary(student, records, lates)

    fun computeAtRiskStudents(
        allStudents: List<StudentEntity>,
        records: List<AbsenceRecordEntity>,
        lates: List<LateRecordEntity>,
        languageCode: String = lang()
    ): List<AtRiskStudentItem> = AbsenceAnalytics.findAtRiskStudents(allStudents, records, lates, languageCode = languageCode)

    fun saveRollCall(
        schoolClass: SchoolClassEntity,
        dateKey: String,
        session: SessionEntity,
        statusByStudentId: Map<Int, String>,
        observationByStudentId: Map<Int, String>,
        studentsInClass: List<StudentEntity>,
        validateNow: Boolean,
        notes: String,
        onSaved: () -> Unit = {}
    ) {
        viewModelScope.launch {
            repository.saveRollCall(
                schoolClass = schoolClass,
                dateKey = dateKey,
                session = session,
                statusByStudentId = statusByStudentId,
                observationByStudentId = observationByStudentId,
                students = studentsInClass,
                validateNow = validateNow,
                notes = notes,
                currentUser = currentUser.value,
                settings = settings.value
            )
            val l = lang()
            _snackbarMessage.value = if (validateNow) {
                when (l) {
                    "AR" -> "تم تأكيد المناداة لقسم ${schoolClass.name} (${session.code})."
                    "EN" -> "Roll call confirmed for ${schoolClass.name} (${session.code})."
                    else -> "Appel validé pour ${schoolClass.name} (${session.code})."
                }
            } else {
                when (l) {
                    "AR" -> "تم حفظ المسودة لقسم ${schoolClass.name}."
                    "EN" -> "Draft saved for ${schoolClass.name}."
                    else -> "Brouillon enregistré pour ${schoolClass.name}."
                }
            }
            onSaved()
        }
    }

    fun recordQuickScanAttendance(
        student: StudentEntity,
        session: SessionEntity,
        dateKey: String,
        targetStatus: String,
        methodLabel: String
    ) {
        viewModelScope.launch {
            val l = lang()
            val cls = classes.value.firstOrNull { it.name == student.className }
            val roster = students.value.filter { it.className == student.className && it.isActive }
            repository.recordSingleStudentScan(
                student = student,
                schoolClass = cls,
                classStudents = roster,
                dateKey = dateKey,
                session = session,
                targetStatus = targetStatus,
                methodLabel = methodLabel,
                currentUser = currentUser.value,
                languageCode = l
            )
        }
    }

    fun recordLateArrival(
        student: StudentEntity,
        session: SessionEntity,
        dateKey: String,
        arrivalMinutes: Int,
        observation: String,
        onDone: () -> Unit = {}
    ) {
        viewModelScope.launch {
            val l = lang()
            val late = repository.recordLateArrival(
                student = student,
                session = session,
                dateKey = dateKey,
                arrivalMinutes = arrivalMinutes,
                observation = observation,
                toleranceMinutes = settings.value.lateToleranceMinutes,
                currentUser = currentUser.value,
                languageCode = l
            )
            _snackbarMessage.value = if (late.convertedFromAbsent) {
                when (l) {
                    "AR" -> "تم تحويل ${student.displayFullName} من غائب إلى متأخر (+${late.minutesLate} د)."
                    "EN" -> "${student.displayFullName} changed from Absent → Late (+${late.minutesLate} min)."
                    else -> "${student.displayFullName} converti d'Absent → Retard (+${late.minutesLate} min)."
                }
            } else {
                when (l) {
                    "AR" -> "تم تسجيل التأخر: ${student.displayFullName} (+${late.minutesLate} د)."
                    "EN" -> "Late arrival logged: ${student.displayFullName} (+${late.minutesLate} min)."
                    else -> "Retard enregistré : ${student.displayFullName} (+${late.minutesLate} min)."
                }
            }
            onDone()
        }
    }

    fun justifyRecord(record: AbsenceRecordEntity, reason: String, documentRef: String) {
        viewModelScope.launch {
            val l = lang()
            repository.justifyAbsenceRecord(record, reason, documentRef, currentUser.value, languageCode = l)
            _snackbarMessage.value = when (l) {
                "AR" -> "تم تبرير غياب ${record.studentName}."
                "EN" -> "Absence excused for ${record.studentName}."
                else -> "Absence justifiée pour ${record.studentName}."
            }
        }
    }

    fun updateParentContact(studentId: Int, phone: String, name: String) {
        viewModelScope.launch {
            repository.updateStudentParentContact(studentId, phone, name, currentUser.value)
            _snackbarMessage.value = when (lang()) {
                "AR" -> "تم تحديث رقم هاتف الولي."
                "EN" -> "Guardian contact updated."
                else -> "Contact parent mis à jour."
            }
        }
    }

    fun saveStudent(student: StudentEntity, onSaved: ((Long) -> Unit)? = null) {
        viewModelScope.launch {
            val l = lang()
            val curSettings = settingsStore.getFastInitialSettings()
            val cycle = SchoolCycle.fromCode(curSettings.schoolCycle)
            val isNew = student.id == 0
            val cleanedClass = student.className.trim().ifEmpty {
                classes.value.firstOrNull()?.name.orEmpty().ifEmpty {
                    SchoolCycleConfig.levelsForCycle(cycle, curSettings.includePreschool)
                        .firstOrNull()?.let { "${it.code}1" } ?: "1AM1"
                }
            }
            val cleanedFirst = student.firstName.trim()
            val cleanedLast = student.lastName.trim()
            val cleanedFull = StudentEntity.composeFullName(cleanedFirst, cleanedLast, student.fullName)
            val gender = if (student.gender.equals("M", ignoreCase = true)) "M" else "F"
            val previous = if (isNew) null else schoolDao.getStudentById(student.id)
            val existingIds = students.value.filter { it.id != student.id }.map { it.referenceId }.toSet()
            val resolvedUid = StudentEntity.normalizeReferenceId(student.studentUid)
                .ifBlank { previous?.studentUid?.takeIf { it.isNotBlank() } ?: "" }
                .ifBlank {
                    StudentEntity.generateNumericReferenceId(
                        gender = gender,
                        existingIds = existingIds,
                        seedIndex = students.value.size + 1
                    )
                }
            val resolvedBadge = student.badgeCode.trim()
                .ifBlank { previous?.badgeCode?.takeIf { it.isNotBlank() } ?: "" }
                .ifBlank { resolvedUid }
            val normalizedPhone = if (student.parentPhone.isBlank()) "" else StudentEntity.normalizePhoneNumber(student.parentPhone)
            val avatarPalette = listOf(
                0xFF5E4CE6L, 0xFF7C3AEDL, 0xFF2563EBL,
                0xFF0D9488L, 0xFFD97706L, 0xFFDB2777L
            )
            val entityToSave = if (previous != null) {
                previous.copy(
                    studentUid = resolvedUid,
                    firstName = cleanedFirst,
                    lastName = cleanedLast,
                    fullName = cleanedFull,
                    className = cleanedClass,
                    gender = gender,
                    badgeCode = resolvedBadge,
                    parentPhone = normalizedPhone,
                    parentName = student.parentName.trim()
                )
            } else {
                StudentEntity(
                    id = 0,
                    studentUid = resolvedUid,
                    firstName = cleanedFirst,
                    lastName = cleanedLast,
                    fullName = cleanedFull,
                    className = cleanedClass,
                    gender = gender,
                    isActive = true,
                    avatarColorHex = avatarPalette[students.value.size % avatarPalette.size],
                    badgeCode = resolvedBadge,
                    parentPhone = normalizedPhone,
                    parentName = student.parentName.trim()
                )
            }

            // Ensure class entity exists when adding/editing into a new class name
            val classExists = classes.value.any { it.name.equals(cleanedClass, ignoreCase = true) }
            if (!classExists) {
                val lvlCode = SchoolCycleConfig.extractLevelCode(cleanedClass, cycle)
                schoolDao.insertClass(
                    SchoolClassEntity(
                        name = cleanedClass,
                        level = lvlCode,
                        teacherName = "",
                        colorHex = 0xFF5E4CE6L
                    )
                )
                repository.syncLevelsFromExistingClasses(
                    fallbackCycle = cycle,
                    includePreschool = curSettings.includePreschool,
                    language = curSettings.language
                )
            }

            val savedId = CanteenRepository(getApplication(), database, settingsStore)
                .upsertStudent(entityToSave)

            database.absenceDao().insertAuditLog(
                AuditLogEntity(
                    userId = currentUser.value.id,
                    userName = currentUser.value.displayName,
                    action = if (isNew) "CREATE_STUDENT" else "UPDATE_STUDENT",
                    entityType = "STUDENT",
                    entityId = savedId.toInt(),
                    newValue = "$cleanedFull ($cleanedClass)"
                )
            )

            _snackbarMessage.value = if (isNew) {
                when (l) {
                    "AR" -> "تمت إضافة التلميذ $cleanedFull."
                    "EN" -> "Student $cleanedFull added."
                    else -> "Élève $cleanedFull ajouté."
                }
            } else {
                when (l) {
                    "AR" -> "تم تحديث بيانات $cleanedFull."
                    "EN" -> "Student $cleanedFull updated."
                    else -> "Élève $cleanedFull mis à jour."
                }
            }
            onSaved?.invoke(savedId)
        }
    }

    fun prepareGroupedDailySms(dateKey: String) {
        viewModelScope.launch {
            val l = lang()
            val created = repository.prepareGroupedDailySmsForDate(dateKey, students.value, currentUser.value, languageCode = l)
            _snackbarMessage.value = if (created > 0) {
                when (l) {
                    "AR" -> "تمت إضافة $created رسالة مجمّعة إلى قائمة الانتظار."
                    "EN" -> "$created grouped SMS added to the queue."
                    else -> "$created SMS groupé(s) ajouté(s) à la file d'attente."
                }
            } else {
                when (l) {
                    "AR" -> "لا توجد رسائل مجمّعة جديدة لإنشائها لهذا التاريخ."
                    "EN" -> "No new grouped SMS to generate for this date."
                    else -> "Aucun nouveau SMS groupé à générer pour cette date."
                }
            }
        }
    }

    fun sendSmsBatch(items: List<SmsNotificationEntity>) {
        if (items.isEmpty() || _isSendingSms.value) return
        viewModelScope.launch {
            val l = lang()
            _isSendingSms.value = true
            val outcome = repository.sendSelectedSms(items, currentUser.value, languageCode = l)
            _isSendingSms.value = false
            val errSuffix = if (!outcome.lastError.isNullOrBlank()) " (${outcome.lastError})" else ""
            _snackbarMessage.value = when (l) {
                "AR" -> "SMS: ${outcome.sentCount} مرسلة، ${outcome.failedCount} فاشلة، ${outcome.cancelledCount} ملغاة$errSuffix."
                "EN" -> "SMS: ${outcome.sentCount} sent, ${outcome.failedCount} failed, ${outcome.cancelledCount} cancelled$errSuffix."
                else -> "SMS : ${outcome.sentCount} envoyé(s), ${outcome.failedCount} échec(s), ${outcome.cancelledCount} annulé(s)$errSuffix."
            }
        }
    }

    fun retrySms(sms: SmsNotificationEntity) {
        viewModelScope.launch {
            val l = lang()
            _isSendingSms.value = true
            val res = repository.retrySms(sms, currentUser.value, languageCode = l)
            _isSendingSms.value = false
            _snackbarMessage.value = when (res) {
                is SmsSendResult.Sent -> when (l) {
                    "AR" -> "تم إرسال الرسالة إلى ${sms.studentName}."
                    "EN" -> "SMS sent to ${sms.studentName}."
                    else -> "SMS envoyé à ${sms.studentName}."
                }
                is SmsSendResult.Failed -> when (l) {
                    "AR" -> "فشل الإرسال: ${res.reason}"
                    "EN" -> "Send failed: ${res.reason}"
                    else -> "Échec d'envoi : ${res.reason}"
                }
                is SmsSendResult.Cancelled -> res.reason
            }
        }
    }

    fun cancelSms(sms: SmsNotificationEntity) {
        viewModelScope.launch {
            val l = lang()
            repository.cancelSms(sms, currentUser.value, languageCode = l)
            _snackbarMessage.value = when (l) {
                "AR" -> "تم إلغاء الرسالة."
                "EN" -> "SMS cancelled."
                else -> "SMS annulé."
            }
        }
    }

    fun sendCustomSmsBatch(
        selectedStudents: List<StudentEntity>,
        messageTemplate: String,
        eventLabel: String,
        sendImmediately: Boolean,
        dateKey: String = _selectedDateKey.value,
        messageLanguageCode: String = lang()
    ) {
        if (selectedStudents.isEmpty() || messageTemplate.isBlank() || _isSendingSms.value) return
        viewModelScope.launch {
            val l = messageLanguageCode.uppercase()
            if (sendImmediately) _isSendingSms.value = true
            val (createdCount, outcome) = repository.queueAndSendCustomSms(
                students = selectedStudents,
                messageTemplate = messageTemplate,
                dateKey = dateKey,
                eventLabel = eventLabel,
                sendImmediately = sendImmediately,
                currentUser = currentUser.value,
                languageCode = l
            )
            if (sendImmediately) _isSendingSms.value = false
            val uiLang = lang()
            _snackbarMessage.value = if (outcome != null) {
                val errSuffix = if (!outcome.lastError.isNullOrBlank()) " (${outcome.lastError})" else ""
                when (uiLang) {
                    "AR" -> "رسالة مخصصة: ${outcome.sentCount} مرسلة، ${outcome.failedCount} فاشلة$errSuffix."
                    "EN" -> "Custom SMS: ${outcome.sentCount} sent, ${outcome.failedCount} failed$errSuffix."
                    else -> "SMS personnalisé : ${outcome.sentCount} envoyé(s), ${outcome.failedCount} échec(s)$errSuffix."
                }
            } else {
                when (uiLang) {
                    "AR" -> "تمت إضافة $createdCount رسالة مخصصة إلى قائمة الانتظار."
                    "EN" -> "$createdCount custom SMS added to the queue."
                    else -> "$createdCount SMS personnalisé(s) ajouté(s) à la file d'attente."
                }
            }
        }
    }

    fun updateSettings(transform: (AppSettings) -> AppSettings) {
        viewModelScope.launch {
            settingsStore.saveSettings(transform(settings.value))
        }
    }

    fun updateDirectorPhotoFromUri(sourceUri: Uri) {
        viewModelScope.launch {
            val savedUri = DirectorPhotoStorage.savePickedPhoto(getApplication(), sourceUri)
            val current = runCatching { settingsStore.settingsFlow.first() }.getOrDefault(settings.value)
            if (savedUri == null) {
                _snackbarMessage.value = when (lang()) {
                    "AR" -> "تعذر حفظ الصورة المختارة."
                    "EN" -> "Unable to save the selected photo."
                    else -> "Impossible d'enregistrer la photo sélectionnée."
                }
                return@launch
            }
            val previousUri = current.directorPhotoUri
            settingsStore.saveSettings(current.copy(directorPhotoUri = savedUri))
            if (previousUri.isNotBlank() && previousUri != savedUri) {
                LocalImageBitmapCache.removeByUri(previousUri)
                DirectorPhotoStorage.deletePhotoIfManaged(getApplication(), previousUri)
            }
            _snackbarMessage.value = when (lang()) {
                "AR" -> "تم تحديث صورة المدير."
                "EN" -> "Director profile photo updated."
                else -> "Photo de profil du directeur mise à jour."
            }
        }
    }

    fun resetDirectorPhotoToDefault() {
        viewModelScope.launch {
            val current = runCatching { settingsStore.settingsFlow.first() }.getOrDefault(settings.value)
            val previousUri = current.directorPhotoUri
            if (previousUri.isNotBlank()) {
                settingsStore.saveSettings(current.copy(directorPhotoUri = ""))
                LocalImageBitmapCache.removeByUri(previousUri)
                DirectorPhotoStorage.deletePhotoIfManaged(getApplication(), previousUri)
            }
            _snackbarMessage.value = when (lang()) {
                "AR" -> "تمت استعادة صورة المدير الافتراضية."
                "EN" -> "Default director photo restored."
                else -> "Photo par défaut du directeur restaurée."
            }
        }
    }

    fun saveSession(session: SessionEntity) {
        viewModelScope.launch {
            repository.upsertSession(session)
            _snackbarMessage.value = when (lang()) {
                "AR" -> "تم حفظ الحصة ${session.code}."
                "EN" -> "Slot ${session.code} saved."
                else -> "Séance ${session.code} enregistrée."
            }
        }
    }

    fun deleteSession(session: SessionEntity) {
        viewModelScope.launch {
            repository.deleteSession(session)
            _snackbarMessage.value = when (lang()) {
                "AR" -> "تم حذف الحصة."
                "EN" -> "Slot deleted."
                else -> "Séance supprimée."
            }
        }
    }

    fun resetSessionsToDefault() {
        viewModelScope.launch {
            repository.resetSessionsToDefault()
            _snackbarMessage.value = when (lang()) {
                "AR" -> "تم استرجاع التوقيت الافتراضي (08:00–12:00 / 13:30–17:30)."
                "EN" -> "Default schedule restored (08:00–12:00 / 13:30–17:30)."
                else -> "Horaires par défaut appliqués (08:00–12:00 / 13:30–17:30)."
            }
        }
    }

    fun saveLevel(level: LevelEntity) {
        viewModelScope.launch {
            repository.upsertLevel(level)
            _snackbarMessage.value = when (lang()) {
                "AR" -> "تم حفظ المستوى ${level.code}."
                "EN" -> "Level ${level.code} saved."
                else -> "Niveau ${level.code} enregistré."
            }
        }
    }

    fun deleteLevel(level: LevelEntity) {
        viewModelScope.launch {
            repository.deleteLevel(level)
            _snackbarMessage.value = when (lang()) {
                "AR" -> "تم حذف المستوى."
                "EN" -> "Level deleted."
                else -> "Niveau supprimé."
            }
        }
    }

    fun applySchoolCycle(cycle: com.example.absence.SchoolCycle, includePreschool: Boolean) {
        viewModelScope.launch {
            val resolvedInclude = includePreschool && cycle == com.example.absence.SchoolCycle.PRIMAIRE
            val cur = settings.value
            settingsStore.saveSettings(
                cur.copy(
                    schoolCycle = cycle.code,
                    includePreschool = resolvedInclude
                )
            )
            repository.syncFixedLevelsForCycle(
                cycle = cycle,
                includePreschool = resolvedInclude,
                language = cur.language
            )
            val count = cycle.levelCount(resolvedInclude)
            _snackbarMessage.value = when (lang()) {
                "AR" -> "تم تحديث الطور إلى ${cycle.label("AR")} ($count مستويات)."
                "EN" -> "School cycle updated to ${cycle.label("EN")} ($count levels)."
                else -> "Cycle mis à jour : ${cycle.label(cur.language)} ($count niveaux)."
            }
        }
    }

    fun saveSchoolYear(year: SchoolYearEntity) {
        viewModelScope.launch {
            repository.upsertSchoolYear(year)
            _snackbarMessage.value = when (lang()) {
                "AR" -> "تم حفظ السنة الدراسية ${year.label}."
                "EN" -> "School year ${year.label} saved."
                else -> "Année scolaire ${year.label} enregistrée."
            }
        }
    }

    fun createAuthorizedSchoolYear(rawLabel: String, onDone: (String) -> Unit = {}) {
        viewModelScope.launch {
            val created = repository.createOrActivateSchoolYear(rawLabel)
            _snackbarMessage.value = when (lang()) {
                "AR" -> "تم تفعيل السنة الدراسية ${created.label} مع الاحتفاظ بسجل السنوات السابقة."
                "EN" -> "School year ${created.label} activated (previous history preserved)."
                else -> "Année scolaire ${created.label} activée (historique précédent conservé)."
            }
            onDone(created.label)
        }
    }

    fun saveTemplate(template: NotificationTemplateEntity) {
        viewModelScope.launch {
            repository.upsertTemplate(template)
            _snackbarMessage.value = when (lang()) {
                "AR" -> "تم تحديث نموذج الرسالة."
                "EN" -> "SMS template updated."
                else -> "Modèle SMS mis à jour."
            }
        }
    }

    fun saveUser(user: AppUserEntity) {
        viewModelScope.launch {
            repository.upsertUser(user)
            _snackbarMessage.value = when (lang()) {
                "AR" -> "تم حفظ المستخدم ${user.displayName}."
                "EN" -> "User ${user.displayName} saved."
                else -> "Utilisateur ${user.displayName} enregistré."
            }
        }
    }

    fun deleteUser(user: AppUserEntity) {
        viewModelScope.launch {
            val l = lang()
            if (user.id == 1) {
                _snackbarMessage.value = when (l) {
                    "AR" -> "لا يمكن حذف حساب المدير الرئيسي."
                    "EN" -> "Cannot delete the main Director account."
                    else -> "Impossible de supprimer le compte Directeur principal."
                }
                return@launch
            }
            repository.deleteUser(user)
            _snackbarMessage.value = when (l) {
                "AR" -> "تم حذف المستخدم."
                "EN" -> "User deleted."
                else -> "Utilisateur supprimé."
            }
        }
    }

    fun exportCsvToUri(uri: Uri) {
        viewModelScope.launch {
            val l = lang()
            val csv = AbsenceExportHelper.buildAbsencesCsv(allRecords.value, allLateRecords.value)
            val ok = AbsenceExportHelper.writeCsvToUri(getApplication(), uri, csv)
            _snackbarMessage.value = if (ok) {
                when (l) {
                    "AR" -> "تم حفظ ملف CSV بنجاح."
                    "EN" -> "CSV export saved."
                    else -> "Export CSV enregistré."
                }
            } else {
                when (l) {
                    "AR" -> "فشل تصدير ملف CSV."
                    "EN" -> "CSV export failed."
                    else -> "Échec de l'export CSV."
                }
            }
        }
    }

    fun exportPdfToUri(uri: Uri) {
        viewModelScope.launch {
            val l = lang()
            val range = activeDateRange()
            val kpis = computeKpisForCurrentScope(
                allClasses = classes.value,
                allStudents = students.value,
                records = allRecords.value,
                calls = allCalls.value,
                lates = allLateRecords.value,
                dateRange = range,
                lvlFilter = _levelFilter.value,
                clsFilter = _classFilter.value
            )
            val currentSession = sessions.value.firstOrNull { it.id == _selectedSessionId.value }
            val classCards = buildClassCardsForSession(
                allClasses = classes.value,
                allStudents = students.value,
                calls = allCalls.value,
                records = allRecords.value,
                dateKey = _selectedDateKey.value,
                session = currentSession,
                user = currentUser.value
            )
            val levelSummaries = buildLevelSummaries(levels.value, classCards)
            val atRisk = computeAtRiskStudents(students.value, allRecords.value, allLateRecords.value, languageCode = l)
            val locale = currentLocale(l)
            val ok = AbsenceExportHelper.writeSummaryPdfToUri(
                context = getApplication(),
                uri = uri,
                schoolName = settings.value.schoolName,
                periodLabel = "${AbsenceAnalytics.formatDate(range.first, locale)} – ${AbsenceAnalytics.formatDate(range.second, locale)}",
                kpis = kpis,
                levelSummaries = levelSummaries,
                atRisk = atRisk
            )
            _snackbarMessage.value = if (ok) {
                when (l) {
                    "AR" -> "تم تصدير تقرير PDF بنجاح."
                    "EN" -> "PDF report exported."
                    else -> "Rapport PDF exporté."
                }
            } else {
                when (l) {
                    "AR" -> "فشل تصدير تقرير PDF."
                    "EN" -> "PDF export failed."
                    else -> "Échec de l'export PDF."
                }
            }
        }
    }
}
