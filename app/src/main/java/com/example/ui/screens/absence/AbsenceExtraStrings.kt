package com.example.ui.screens.absence

import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import com.example.data.local.entity.absence.UserRole

@Immutable
data class EventSmsPresetStrings(
    val key: String,
    val label: String,
    val body: String
)

@Immutable
data class AbsenceExtraStringsCore(
    val isArabic: Boolean,
    val roleDirector: String,
    val roleSupervisor: String,
    val openDesc: String,
    val editDesc: String,
    val deleteDesc: String,
    val closeDesc: String,
    val clearSearchDesc: String,
    val yesLabel: String,
    val noLabel: String,
    val selectAllShort: String,
    val noneShort: String,
    val allShort: String,
    val searchStudentOrClassPlaceholder: String,
    val searchDirectoryPlaceholder: String,
    val missingPhoneShort: String,
    val missingGuardianPhone: String,
    val todayShort: String,
    val studentsCountFmt: String,
    val sessionPrefix: String,
    val numberPrefix: String,
    val periodToday: String,
    val periodWeek: String,
    val periodMonth: String,
    val periodCustom: String,
    val smsSubTabSendFmt: String,
    val smsSubTabHistory: String,
    val smsSubTabTemplates: String,
    val smsKpiPending: String,
    val smsKpiSent: String,
    val smsKpiFailed: String,
    val smsCustomCardTitle: String,
    val smsCustomCardSubtitle: String,
    val smsSampleStudentName: String,
    val smsSampleFallbackBody: String,
    val smsGenerateGroupedBtn: String,
    val smsQueueTitleFmt: String,
    val smsSeeAllBtn: String,
    val smsModeAutoFmt: String,
    val smsModeGroupedEod: String,
    val smsLanguageLabel: String,
    val smsLanguageSubtitle: String,
    val smsBadgeCustom: String,
    val smsConfirmReadyFmt: String,
    val smsConfirmMissingWarnFmt: String,
    val smsTokenHintHeader: String,
    val smsTokenNameDesc: String,
    val smsTokenClassDesc: String,
    val smsTokenDateDesc: String,
    val smsTokenSessionDesc: String,
    val smsTokenTypeDesc: String,
    val smsTemplateResetToDefault: String,
    val smsHistoryCountLabel: String,
    val smsEventSingle: String,
    val smsEventMulti: String,
    val smsEventFullDay: String,
    val smsEventLate: String,
    val smsEventCustom: String,
    val customSmsTitle: String,
    val customSmsSubtitleFmt: String,
    val customSmsStepStudentsFmt: String,
    val customSmsStepMessage: String,
    val customSmsShownCountFmt: String,
    val customSmsSelectedDesc: String,
    val customSmsMissingBannerFmt: String
)

@Immutable
data class AbsenceExtraStringsRollCall(
    val customSmsPresetTitle: String,
    val customSmsMessageLabel: String,
    val customSmsMessagePlaceholder: String,
    val customSmsPreviewHeaderFmt: String,
    val customSmsExampleLabel: String,
    val customSmsSampleName: String,
    val customSmsNextBtnFmt: String,
    val customSmsQueueBtn: String,
    val customSmsSendBtnFmt: String,
    val customSmsMsgLangLabel: String,
    val customSmsPresets: List<EventSmsPresetStrings>,
    val rcFilterAll: String,
    val rcFilterCompleted: String,
    val rcFilterInProgress: String,
    val rcFilterOverdue: String,
    val rcEmptyClassesHint: String,
    val rcLevelBackFmt: String,
    val rcNoClassMatch: String,
    val rcLegendCompleted: String,
    val rcLegendInProgress: String,
    val rcLegendOverdue: String,
    val rcLegendNotStarted: String,
    val rcClassesProgressFmt: String,
    val rcClassMetaFmt: String,
    val rcSessionTitleFmt: String,
    val rcHomeAbsencesDesc: String,
    val rcMiniStudents: String,
    val rcMiniPresent: String,
    val rcMiniAbsent: String,
    val rcMiniLate: String,
    val rcCancelSelectionDesc: String,
    val rcSelectModeTitle: String,
    val rcOneSelected: String,
    val rcManySelectedFmt: String,
    val rcSelectHintEmpty: String,
    val rcSelectHintPick: String,
    val rcSearchDesc: String,
    val rcCallValidated: String,
    val rcCallInProgress: String,
    val rcMarkAllPresentShort: String,
    val rcMultiSelectBtn: String,
    val rcUnspecifiedShortFmt: String,
    val rcFilterBtn: String,
    val rcSearchStudentPlaceholder: String,
    val rcSessionNoteLabel: String,
    val rcUpdateCallBtn: String,
    val rcValidateCallBtn: String,
    val rcValidateDialogTitleFmt: String,
    val rcValidateDialogSummaryFmt: String,
    val rcValidateUnspecifiedWarnFmt: String,
    val rcConfirmBtn: String,
    val rcDraftBtn: String,
    val rcObservationTitleFmt: String,
    val rcObservationLabel: String,
    val rcBatchApplyOneFmt: String,
    val rcBatchApplyManyFmt: String,
    val rcBatchApplyEmpty: String,
    val rcBatchAppliedOneFmt: String,
    val rcBatchAppliedManyFmt: String,
    val rcCodePresent: String,
    val rcCodeAbsent: String,
    val rcCodeLate: String,
    val rcCodeJustified: String,
    val rcCodeUnspecified: String,
    val rcStudentProfileDesc: String
)

@Immutable
data class AbsenceExtraStringsLateStats(
    val rcAutoPresentHint: String,
    val rcMoreOptionsDesc: String,
    val rcValidateAutoPresentNote: String,
    val lateAddDesc: String,
    val lateStatToday: String,
    val lateStatWeek: String,
    val lateStatMonth: String,
    val lateConvertSectionTitleFmt: String,
    val lateConvertSectionSubtitle: String,
    val lateConvertBtn: String,
    val lateListTitleFmt: String,
    val lateToleranceBadgeFmt: String,
    val lateEmptyTitle: String,
    val lateEmptySubtitle: String,
    val lateRowMetaFmt: String,
    val lateConvertedBadge: String,
    val lateRepeatTitleFmt: String,
    val lateRepeatPillFmt: String,
    val lateDialogTitle: String,
    val lateChangeStudentDesc: String,
    val lateSessionLabel: String,
    val lateArrivalTimeFmt: String,
    val lateHourFmt: String,
    val lateComputedFmt: String,
    val lateWithinToleranceFmt: String,
    val lateMotifLabel: String,
    val statsAccessDeniedTitle: String,
    val statsAccessDeniedBodyFmt: String,
    val statsExportsTitle: String,
    val statsExportsSubtitle: String,
    val statsExportPdfBtn: String,
    val statsExportCsvBtn: String,
    val statsTrendTitle: String,
    val statsLevelCompareTitle: String,
    val statsLevelMetaFmt: String,
    val statsClassRankingTitle: String,
    val statsClassMetaFmt: String,
    val statsAtRiskTitleFmt: String,
    val statsAtRiskEmpty: String,
    val settingsLangTitle: String,
    val settingsLangSubtitle: String,
    val settingsSessionsTitle: String,
    val settingsSessionsSubtitleFmt: String,
    val settingsAddSessionBtn: String,
    val settingsNewSessionLabel: String,
    val settingsSmsTitle: String,
    val settingsSmsSubtitle: String,
    val settingsSmsDelayLabel: String,
    val settingsSmsIncludeLate: String,
    val settingsSmsConfirmBefore: String,
    val settingsClassesTitle: String,
    val settingsClassesSubtitleFmt: String,
    val settingsAddLevelBtn: String,
    val settingsLateTitle: String,
    val settingsLateSubtitleFmt: String,
    val settingsLateToleranceLabel: String,
    val settingsUsersTitle: String,
    val settingsUsersSubtitleFmt: String,
    val settingsUserMetaFmt: String,
    val settingsActivateBtn: String,
    val settingsAddUserBtn: String,
    val settingsExportTitle: String,
    val settingsExportSubtitle: String,
    val settingsAddLevelTitle: String,
    val settingsCodeHint: String
)

@Immutable
data class AbsenceExtraStringsScanSchedule(
    val settingsLabelField: String,
    val settingsAddBtn: String,
    val settingsEditSessionTitle: String,
    val settingsCodeField: String,
    val settingsStartTimeFmt: String,
    val settingsEndTimeFmt: String,
    val settingsMinusOneHour: String,
    val settingsPlusOneHour: String,
    val settingsNewUserTitle: String,
    val settingsDisplayNameField: String,
    val settingsUsernameField: String,
    val settingsCreateBtn: String,
    val settingsMinutesFmt: String,
    val settingsMorningLabel: String,
    val settingsAfternoonLabel: String,
    val scanModeFacial: String,
    val scanModeQr: String,
    val scanModeManual: String,
    val scanQuickBannerTitle: String,
    val scanQuickBannerSubtitle: String,
    val scanQuickDialogTitle: String,
    val scanQuickDialogSubtitleFmt: String,
    val scanMarkAsLabel: String,
    val scanQrHint: String,
    val scanFacialHint: String,
    val scanCameraPermissionTitle: String,
    val scanCameraPermissionBody: String,
    val scanCameraPermissionBtn: String,
    val scanNoCamera: String,
    val scanCameraError: String,
    val scanFlipCameraDesc: String,
    val scanPauseBtn: String,
    val scanResumeBtn: String,
    val scanUnrecognizedQrFmt: String,
    val scanUnrecognizedFace: String,
    val scanWrongClassFmt: String,
    val scanAlreadyMarkedFmt: String,
    val scanMarkedSuccessFmt: String,
    val scanProgressFmt: String,
    val scanRecentTitle: String,
    val scanEmptyRecent: String,
    val scanMethodQr: String,
    val scanMethodFacial: String,
    val scanCloseAndReviewBtn: String,
    val scanRemainingNrFmt: String,
    val scanNoFaceEnrolledHint: String,
    val scheduleTitle: String,
    val scheduleSubtitle: String,
    val scheduleMorningHeader: String,
    val scheduleAfternoonHeader: String,
    val scheduleBlockRangeFmt: String,
    val scheduleEmptyBlock: String,
    val scheduleResetDefaultBtn: String,
    val scheduleResetDialogTitle: String,
    val scheduleResetDialogBody: String,
    val scheduleAddSessionBtn: String,
    val scheduleEditSessionTitle: String,
    val schedulePeriodLabel: String,
    val scheduleStartLabel: String,
    val scheduleEndLabel: String,
    val scheduleInvalidRangeError: String,
    val scheduleDaysLabel: String,
    val scheduleDayShortLabels: List<String>,
    val scheduleSessionCountFmt: String,
    val scheduleNotificationsDesc: String
)

@Immutable
data class AbsenceExtraStrings(
    val core: AbsenceExtraStringsCore,
    val rollCall: AbsenceExtraStringsRollCall,
    val lateStats: AbsenceExtraStringsLateStats,
    val scanSchedule: AbsenceExtraStringsScanSchedule
) {
    val isArabic: Boolean get() = core.isArabic
    val roleDirector: String get() = core.roleDirector
    val roleSupervisor: String get() = core.roleSupervisor
    val openDesc: String get() = core.openDesc
    val editDesc: String get() = core.editDesc
    val deleteDesc: String get() = core.deleteDesc
    val closeDesc: String get() = core.closeDesc
    val clearSearchDesc: String get() = core.clearSearchDesc
    val yesLabel: String get() = core.yesLabel
    val noLabel: String get() = core.noLabel
    val selectAllShort: String get() = core.selectAllShort
    val noneShort: String get() = core.noneShort
    val allShort: String get() = core.allShort
    val searchStudentOrClassPlaceholder: String get() = core.searchStudentOrClassPlaceholder
    val searchDirectoryPlaceholder: String get() = core.searchDirectoryPlaceholder
    val missingPhoneShort: String get() = core.missingPhoneShort
    val missingGuardianPhone: String get() = core.missingGuardianPhone
    val todayShort: String get() = core.todayShort
    val studentsCountFmt: String get() = core.studentsCountFmt
    val sessionPrefix: String get() = core.sessionPrefix
    val numberPrefix: String get() = core.numberPrefix
    val periodToday: String get() = core.periodToday
    val periodWeek: String get() = core.periodWeek
    val periodMonth: String get() = core.periodMonth
    val periodCustom: String get() = core.periodCustom
    val smsSubTabSendFmt: String get() = core.smsSubTabSendFmt
    val smsSubTabHistory: String get() = core.smsSubTabHistory
    val smsSubTabTemplates: String get() = core.smsSubTabTemplates
    val smsKpiPending: String get() = core.smsKpiPending
    val smsKpiSent: String get() = core.smsKpiSent
    val smsKpiFailed: String get() = core.smsKpiFailed
    val smsCustomCardTitle: String get() = core.smsCustomCardTitle
    val smsCustomCardSubtitle: String get() = core.smsCustomCardSubtitle
    val smsSampleStudentName: String get() = core.smsSampleStudentName
    val smsSampleFallbackBody: String get() = core.smsSampleFallbackBody
    val smsGenerateGroupedBtn: String get() = core.smsGenerateGroupedBtn
    val smsQueueTitleFmt: String get() = core.smsQueueTitleFmt
    val smsSeeAllBtn: String get() = core.smsSeeAllBtn
    val smsModeAutoFmt: String get() = core.smsModeAutoFmt
    val smsModeGroupedEod: String get() = core.smsModeGroupedEod
    val smsLanguageLabel: String get() = core.smsLanguageLabel
    val smsLanguageSubtitle: String get() = core.smsLanguageSubtitle
    val smsBadgeCustom: String get() = core.smsBadgeCustom
    val smsConfirmReadyFmt: String get() = core.smsConfirmReadyFmt
    val smsConfirmMissingWarnFmt: String get() = core.smsConfirmMissingWarnFmt
    val smsTokenHintHeader: String get() = core.smsTokenHintHeader
    val smsTokenNameDesc: String get() = core.smsTokenNameDesc
    val smsTokenClassDesc: String get() = core.smsTokenClassDesc
    val smsTokenDateDesc: String get() = core.smsTokenDateDesc
    val smsTokenSessionDesc: String get() = core.smsTokenSessionDesc
    val smsTokenTypeDesc: String get() = core.smsTokenTypeDesc
    val smsTemplateResetToDefault: String get() = core.smsTemplateResetToDefault
    val smsHistoryCountLabel: String get() = core.smsHistoryCountLabel
    val smsEventSingle: String get() = core.smsEventSingle
    val smsEventMulti: String get() = core.smsEventMulti
    val smsEventFullDay: String get() = core.smsEventFullDay
    val smsEventLate: String get() = core.smsEventLate
    val smsEventCustom: String get() = core.smsEventCustom
    val customSmsTitle: String get() = core.customSmsTitle
    val customSmsSubtitleFmt: String get() = core.customSmsSubtitleFmt
    val customSmsStepStudentsFmt: String get() = core.customSmsStepStudentsFmt
    val customSmsStepMessage: String get() = core.customSmsStepMessage
    val customSmsShownCountFmt: String get() = core.customSmsShownCountFmt
    val customSmsSelectedDesc: String get() = core.customSmsSelectedDesc
    val customSmsMissingBannerFmt: String get() = core.customSmsMissingBannerFmt
    val customSmsPresetTitle: String get() = rollCall.customSmsPresetTitle
    val customSmsMessageLabel: String get() = rollCall.customSmsMessageLabel
    val customSmsMessagePlaceholder: String get() = rollCall.customSmsMessagePlaceholder
    val customSmsPreviewHeaderFmt: String get() = rollCall.customSmsPreviewHeaderFmt
    val customSmsExampleLabel: String get() = rollCall.customSmsExampleLabel
    val customSmsSampleName: String get() = rollCall.customSmsSampleName
    val customSmsNextBtnFmt: String get() = rollCall.customSmsNextBtnFmt
    val customSmsQueueBtn: String get() = rollCall.customSmsQueueBtn
    val customSmsSendBtnFmt: String get() = rollCall.customSmsSendBtnFmt
    val customSmsMsgLangLabel: String get() = rollCall.customSmsMsgLangLabel
    val customSmsPresets: List<EventSmsPresetStrings> get() = rollCall.customSmsPresets
    val rcFilterAll: String get() = rollCall.rcFilterAll
    val rcFilterCompleted: String get() = rollCall.rcFilterCompleted
    val rcFilterInProgress: String get() = rollCall.rcFilterInProgress
    val rcFilterOverdue: String get() = rollCall.rcFilterOverdue
    val rcEmptyClassesHint: String get() = rollCall.rcEmptyClassesHint
    val rcLevelBackFmt: String get() = rollCall.rcLevelBackFmt
    val rcNoClassMatch: String get() = rollCall.rcNoClassMatch
    val rcLegendCompleted: String get() = rollCall.rcLegendCompleted
    val rcLegendInProgress: String get() = rollCall.rcLegendInProgress
    val rcLegendOverdue: String get() = rollCall.rcLegendOverdue
    val rcLegendNotStarted: String get() = rollCall.rcLegendNotStarted
    val rcClassesProgressFmt: String get() = rollCall.rcClassesProgressFmt
    val rcClassMetaFmt: String get() = rollCall.rcClassMetaFmt
    val rcSessionTitleFmt: String get() = rollCall.rcSessionTitleFmt
    val rcHomeAbsencesDesc: String get() = rollCall.rcHomeAbsencesDesc
    val rcMiniStudents: String get() = rollCall.rcMiniStudents
    val rcMiniPresent: String get() = rollCall.rcMiniPresent
    val rcMiniAbsent: String get() = rollCall.rcMiniAbsent
    val rcMiniLate: String get() = rollCall.rcMiniLate
    val rcCancelSelectionDesc: String get() = rollCall.rcCancelSelectionDesc
    val rcSelectModeTitle: String get() = rollCall.rcSelectModeTitle
    val rcOneSelected: String get() = rollCall.rcOneSelected
    val rcManySelectedFmt: String get() = rollCall.rcManySelectedFmt
    val rcSelectHintEmpty: String get() = rollCall.rcSelectHintEmpty
    val rcSelectHintPick: String get() = rollCall.rcSelectHintPick
    val rcSearchDesc: String get() = rollCall.rcSearchDesc
    val rcCallValidated: String get() = rollCall.rcCallValidated
    val rcCallInProgress: String get() = rollCall.rcCallInProgress
    val rcMarkAllPresentShort: String get() = rollCall.rcMarkAllPresentShort
    val rcMultiSelectBtn: String get() = rollCall.rcMultiSelectBtn
    val rcUnspecifiedShortFmt: String get() = rollCall.rcUnspecifiedShortFmt
    val rcFilterBtn: String get() = rollCall.rcFilterBtn
    val rcSearchStudentPlaceholder: String get() = rollCall.rcSearchStudentPlaceholder
    val rcSessionNoteLabel: String get() = rollCall.rcSessionNoteLabel
    val rcUpdateCallBtn: String get() = rollCall.rcUpdateCallBtn
    val rcValidateCallBtn: String get() = rollCall.rcValidateCallBtn
    val rcValidateDialogTitleFmt: String get() = rollCall.rcValidateDialogTitleFmt
    val rcValidateDialogSummaryFmt: String get() = rollCall.rcValidateDialogSummaryFmt
    val rcValidateUnspecifiedWarnFmt: String get() = rollCall.rcValidateUnspecifiedWarnFmt
    val rcConfirmBtn: String get() = rollCall.rcConfirmBtn
    val rcDraftBtn: String get() = rollCall.rcDraftBtn
    val rcObservationTitleFmt: String get() = rollCall.rcObservationTitleFmt
    val rcObservationLabel: String get() = rollCall.rcObservationLabel
    val rcBatchApplyOneFmt: String get() = rollCall.rcBatchApplyOneFmt
    val rcBatchApplyManyFmt: String get() = rollCall.rcBatchApplyManyFmt
    val rcBatchApplyEmpty: String get() = rollCall.rcBatchApplyEmpty
    val rcBatchAppliedOneFmt: String get() = rollCall.rcBatchAppliedOneFmt
    val rcBatchAppliedManyFmt: String get() = rollCall.rcBatchAppliedManyFmt
    val rcCodePresent: String get() = rollCall.rcCodePresent
    val rcCodeAbsent: String get() = rollCall.rcCodeAbsent
    val rcCodeLate: String get() = rollCall.rcCodeLate
    val rcCodeJustified: String get() = rollCall.rcCodeJustified
    val rcCodeUnspecified: String get() = rollCall.rcCodeUnspecified
    val rcStudentProfileDesc: String get() = rollCall.rcStudentProfileDesc
    val rcAutoPresentHint: String get() = lateStats.rcAutoPresentHint
    val rcMoreOptionsDesc: String get() = lateStats.rcMoreOptionsDesc
    val rcValidateAutoPresentNote: String get() = lateStats.rcValidateAutoPresentNote
    val lateAddDesc: String get() = lateStats.lateAddDesc
    val lateStatToday: String get() = lateStats.lateStatToday
    val lateStatWeek: String get() = lateStats.lateStatWeek
    val lateStatMonth: String get() = lateStats.lateStatMonth
    val lateConvertSectionTitleFmt: String get() = lateStats.lateConvertSectionTitleFmt
    val lateConvertSectionSubtitle: String get() = lateStats.lateConvertSectionSubtitle
    val lateConvertBtn: String get() = lateStats.lateConvertBtn
    val lateListTitleFmt: String get() = lateStats.lateListTitleFmt
    val lateToleranceBadgeFmt: String get() = lateStats.lateToleranceBadgeFmt
    val lateEmptyTitle: String get() = lateStats.lateEmptyTitle
    val lateEmptySubtitle: String get() = lateStats.lateEmptySubtitle
    val lateRowMetaFmt: String get() = lateStats.lateRowMetaFmt
    val lateConvertedBadge: String get() = lateStats.lateConvertedBadge
    val lateRepeatTitleFmt: String get() = lateStats.lateRepeatTitleFmt
    val lateRepeatPillFmt: String get() = lateStats.lateRepeatPillFmt
    val lateDialogTitle: String get() = lateStats.lateDialogTitle
    val lateChangeStudentDesc: String get() = lateStats.lateChangeStudentDesc
    val lateSessionLabel: String get() = lateStats.lateSessionLabel
    val lateArrivalTimeFmt: String get() = lateStats.lateArrivalTimeFmt
    val lateHourFmt: String get() = lateStats.lateHourFmt
    val lateComputedFmt: String get() = lateStats.lateComputedFmt
    val lateWithinToleranceFmt: String get() = lateStats.lateWithinToleranceFmt
    val lateMotifLabel: String get() = lateStats.lateMotifLabel
    val statsAccessDeniedTitle: String get() = lateStats.statsAccessDeniedTitle
    val statsAccessDeniedBodyFmt: String get() = lateStats.statsAccessDeniedBodyFmt
    val statsExportsTitle: String get() = lateStats.statsExportsTitle
    val statsExportsSubtitle: String get() = lateStats.statsExportsSubtitle
    val statsExportPdfBtn: String get() = lateStats.statsExportPdfBtn
    val statsExportCsvBtn: String get() = lateStats.statsExportCsvBtn
    val statsTrendTitle: String get() = lateStats.statsTrendTitle
    val statsLevelCompareTitle: String get() = lateStats.statsLevelCompareTitle
    val statsLevelMetaFmt: String get() = lateStats.statsLevelMetaFmt
    val statsClassRankingTitle: String get() = lateStats.statsClassRankingTitle
    val statsClassMetaFmt: String get() = lateStats.statsClassMetaFmt
    val statsAtRiskTitleFmt: String get() = lateStats.statsAtRiskTitleFmt
    val statsAtRiskEmpty: String get() = lateStats.statsAtRiskEmpty
    val settingsLangTitle: String get() = lateStats.settingsLangTitle
    val settingsLangSubtitle: String get() = lateStats.settingsLangSubtitle
    val settingsSessionsTitle: String get() = lateStats.settingsSessionsTitle
    val settingsSessionsSubtitleFmt: String get() = lateStats.settingsSessionsSubtitleFmt
    val settingsAddSessionBtn: String get() = lateStats.settingsAddSessionBtn
    val settingsNewSessionLabel: String get() = lateStats.settingsNewSessionLabel
    val settingsSmsTitle: String get() = lateStats.settingsSmsTitle
    val settingsSmsSubtitle: String get() = lateStats.settingsSmsSubtitle
    val settingsSmsDelayLabel: String get() = lateStats.settingsSmsDelayLabel
    val settingsSmsIncludeLate: String get() = lateStats.settingsSmsIncludeLate
    val settingsSmsConfirmBefore: String get() = lateStats.settingsSmsConfirmBefore
    val settingsClassesTitle: String get() = lateStats.settingsClassesTitle
    val settingsClassesSubtitleFmt: String get() = lateStats.settingsClassesSubtitleFmt
    val settingsAddLevelBtn: String get() = lateStats.settingsAddLevelBtn
    val settingsLateTitle: String get() = lateStats.settingsLateTitle
    val settingsLateSubtitleFmt: String get() = lateStats.settingsLateSubtitleFmt
    val settingsLateToleranceLabel: String get() = lateStats.settingsLateToleranceLabel
    val settingsUsersTitle: String get() = lateStats.settingsUsersTitle
    val settingsUsersSubtitleFmt: String get() = lateStats.settingsUsersSubtitleFmt
    val settingsUserMetaFmt: String get() = lateStats.settingsUserMetaFmt
    val settingsActivateBtn: String get() = lateStats.settingsActivateBtn
    val settingsAddUserBtn: String get() = lateStats.settingsAddUserBtn
    val settingsExportTitle: String get() = lateStats.settingsExportTitle
    val settingsExportSubtitle: String get() = lateStats.settingsExportSubtitle
    val settingsAddLevelTitle: String get() = lateStats.settingsAddLevelTitle
    val settingsCodeHint: String get() = lateStats.settingsCodeHint
    val settingsLabelField: String get() = scanSchedule.settingsLabelField
    val settingsAddBtn: String get() = scanSchedule.settingsAddBtn
    val settingsEditSessionTitle: String get() = scanSchedule.settingsEditSessionTitle
    val settingsCodeField: String get() = scanSchedule.settingsCodeField
    val settingsStartTimeFmt: String get() = scanSchedule.settingsStartTimeFmt
    val settingsEndTimeFmt: String get() = scanSchedule.settingsEndTimeFmt
    val settingsMinusOneHour: String get() = scanSchedule.settingsMinusOneHour
    val settingsPlusOneHour: String get() = scanSchedule.settingsPlusOneHour
    val settingsNewUserTitle: String get() = scanSchedule.settingsNewUserTitle
    val settingsDisplayNameField: String get() = scanSchedule.settingsDisplayNameField
    val settingsUsernameField: String get() = scanSchedule.settingsUsernameField
    val settingsCreateBtn: String get() = scanSchedule.settingsCreateBtn
    val settingsMinutesFmt: String get() = scanSchedule.settingsMinutesFmt
    val settingsMorningLabel: String get() = scanSchedule.settingsMorningLabel
    val settingsAfternoonLabel: String get() = scanSchedule.settingsAfternoonLabel
    val scanModeFacial: String get() = scanSchedule.scanModeFacial
    val scanModeQr: String get() = scanSchedule.scanModeQr
    val scanModeManual: String get() = scanSchedule.scanModeManual
    val scanQuickBannerTitle: String get() = scanSchedule.scanQuickBannerTitle
    val scanQuickBannerSubtitle: String get() = scanSchedule.scanQuickBannerSubtitle
    val scanQuickDialogTitle: String get() = scanSchedule.scanQuickDialogTitle
    val scanQuickDialogSubtitleFmt: String get() = scanSchedule.scanQuickDialogSubtitleFmt
    val scanMarkAsLabel: String get() = scanSchedule.scanMarkAsLabel
    val scanQrHint: String get() = scanSchedule.scanQrHint
    val scanFacialHint: String get() = scanSchedule.scanFacialHint
    val scanCameraPermissionTitle: String get() = scanSchedule.scanCameraPermissionTitle
    val scanCameraPermissionBody: String get() = scanSchedule.scanCameraPermissionBody
    val scanCameraPermissionBtn: String get() = scanSchedule.scanCameraPermissionBtn
    val scanNoCamera: String get() = scanSchedule.scanNoCamera
    val scanCameraError: String get() = scanSchedule.scanCameraError
    val scanFlipCameraDesc: String get() = scanSchedule.scanFlipCameraDesc
    val scanPauseBtn: String get() = scanSchedule.scanPauseBtn
    val scanResumeBtn: String get() = scanSchedule.scanResumeBtn
    val scanUnrecognizedQrFmt: String get() = scanSchedule.scanUnrecognizedQrFmt
    val scanUnrecognizedFace: String get() = scanSchedule.scanUnrecognizedFace
    val scanWrongClassFmt: String get() = scanSchedule.scanWrongClassFmt
    val scanAlreadyMarkedFmt: String get() = scanSchedule.scanAlreadyMarkedFmt
    val scanMarkedSuccessFmt: String get() = scanSchedule.scanMarkedSuccessFmt
    val scanProgressFmt: String get() = scanSchedule.scanProgressFmt
    val scanRecentTitle: String get() = scanSchedule.scanRecentTitle
    val scanEmptyRecent: String get() = scanSchedule.scanEmptyRecent
    val scanMethodQr: String get() = scanSchedule.scanMethodQr
    val scanMethodFacial: String get() = scanSchedule.scanMethodFacial
    val scanCloseAndReviewBtn: String get() = scanSchedule.scanCloseAndReviewBtn
    val scanRemainingNrFmt: String get() = scanSchedule.scanRemainingNrFmt
    val scanNoFaceEnrolledHint: String get() = scanSchedule.scanNoFaceEnrolledHint
    val scheduleTitle: String get() = scanSchedule.scheduleTitle
    val scheduleSubtitle: String get() = scanSchedule.scheduleSubtitle
    val scheduleMorningHeader: String get() = scanSchedule.scheduleMorningHeader
    val scheduleAfternoonHeader: String get() = scanSchedule.scheduleAfternoonHeader
    val scheduleBlockRangeFmt: String get() = scanSchedule.scheduleBlockRangeFmt
    val scheduleEmptyBlock: String get() = scanSchedule.scheduleEmptyBlock
    val scheduleResetDefaultBtn: String get() = scanSchedule.scheduleResetDefaultBtn
    val scheduleResetDialogTitle: String get() = scanSchedule.scheduleResetDialogTitle
    val scheduleResetDialogBody: String get() = scanSchedule.scheduleResetDialogBody
    val scheduleAddSessionBtn: String get() = scanSchedule.scheduleAddSessionBtn
    val scheduleEditSessionTitle: String get() = scanSchedule.scheduleEditSessionTitle
    val schedulePeriodLabel: String get() = scanSchedule.schedulePeriodLabel
    val scheduleStartLabel: String get() = scanSchedule.scheduleStartLabel
    val scheduleEndLabel: String get() = scanSchedule.scheduleEndLabel
    val scheduleInvalidRangeError: String get() = scanSchedule.scheduleInvalidRangeError
    val scheduleDaysLabel: String get() = scanSchedule.scheduleDaysLabel
    val scheduleDayShortLabels: List<String> get() = scanSchedule.scheduleDayShortLabels
    val scheduleSessionCountFmt: String get() = scanSchedule.scheduleSessionCountFmt
    val scheduleNotificationsDesc: String get() = scanSchedule.scheduleNotificationsDesc

    fun localizedRole(role: String): String =
        if (role == UserRole.DIRECTEUR) roleDirector else roleSupervisor

    fun eventTypeLabel(eventType: String): String = when (eventType) {
        "SINGLE_SESSION" -> smsEventSingle
        "MULTI_SESSION" -> smsEventMulti
        "FULL_DAY" -> smsEventFullDay
        "LATE" -> smsEventLate
        "CUSTOM" -> smsEventCustom
        else -> eventType
    }
}

val FrenchAbsenceExtraStrings = AbsenceExtraStrings(
    core = AbsenceExtraStringsCore(
        isArabic = false,
        roleDirector = "Directeur",
        roleSupervisor = "Surveillant",
        openDesc = "Ouvrir",
        editDesc = "Modifier",
        deleteDesc = "Supprimer",
        closeDesc = "Fermer",
        clearSearchDesc = "Effacer la recherche",
        yesLabel = "Oui",
        noLabel = "Non",
        selectAllShort = "Tout sél.",
        noneShort = "Aucun",
        allShort = "Tout",
        searchStudentOrClassPlaceholder = "Rechercher un élève ou une classe...",
        searchDirectoryPlaceholder = "Rechercher un élève, classe ou matricule...",
        missingPhoneShort = "Tél. parent manquant",
        missingGuardianPhone = "Numéro tuteur manquant",
        todayShort = "Auj.",
        studentsCountFmt = "%d élève(s)",
        sessionPrefix = "Séance",
        numberPrefix = "N°",
        periodToday = "Aujourd'hui",
        periodWeek = "Cette semaine",
        periodMonth = "Ce mois",
        periodCustom = "Personnalisée",
        smsSubTabSendFmt = "Envoi (%d)",
        smsSubTabHistory = "Historique",
        smsSubTabTemplates = "Modèles",
        smsKpiPending = "En attente",
        smsKpiSent = "Envoyés",
        smsKpiFailed = "Échoués",
        smsCustomCardTitle = "Envoyer un SMS personnalisé",
        smsCustomCardSubtitle = "Sélectionnez des élèves pour un événement, réunion ou convocation.",
        smsSampleStudentName = "Amrani Yacine",
        smsSampleFallbackBody = "Chers parents, votre enfant a été signalé absent.",
        smsGenerateGroupedBtn = "Générer les SMS groupés du jour",
        smsQueueTitleFmt = "File d'attente (%d)",
        smsSeeAllBtn = "Tout voir",
        smsModeAutoFmt = "Auto (%dm)",
        smsModeGroupedEod = "Groupé fin journée",
        smsLanguageLabel = "Langue des SMS",
        smsLanguageSubtitle = "Appliquée aux modèles par défaut et aux nouveaux messages.",
        smsBadgeCustom = "Perso",
        smsConfirmReadyFmt = "%d SMS prêt(s) à envoyer via SmsManager.",
        smsConfirmMissingWarnFmt = "⚠ %d numéro(s) manquant(s) ou invalide(s).",
        smsTokenHintHeader = "Variables disponibles (appuyer pour insérer) :",
        smsTokenNameDesc = "Nom de l'élève",
        smsTokenClassDesc = "Classe",
        smsTokenDateDesc = "Date",
        smsTokenSessionDesc = "Séance",
        smsTokenTypeDesc = "Type d'absence",
        smsTemplateResetToDefault = "Modèle par défaut",
        smsHistoryCountLabel = "Historique",
        smsEventSingle = "1 séance",
        smsEventMulti = "Plusieurs séances",
        smsEventFullDay = "Journée",
        smsEventLate = "Retard",
        smsEventCustom = "Perso",
        customSmsTitle = "SMS personnalisé",
        customSmsSubtitleFmt = "%d élève(s) sélectionné(s) • %d n° valide(s)",
        customSmsStepStudentsFmt = "1. Élèves (%d)",
        customSmsStepMessage = "2. Message",
        customSmsShownCountFmt = "%d élève(s) affiché(s)",
        customSmsSelectedDesc = "Sélectionné",
        customSmsMissingBannerFmt = "%d élève(s) sélectionné(s) n'ont pas de numéro de tuteur valide."
    ),
    rollCall = AbsenceExtraStringsRollCall(
        customSmsPresetTitle = "Modèle rapide d'événement",
        customSmsMessageLabel = "Texte du message",
        customSmsMessagePlaceholder = "Rédigez votre message personnalisé...",
        customSmsPreviewHeaderFmt = "Aperçu (%s)",
        customSmsExampleLabel = "exemple",
        customSmsSampleName = "Nom de l'élève",
        customSmsNextBtnFmt = "Rédiger le message (%d)",
        customSmsQueueBtn = "Mettre en file",
        customSmsSendBtnFmt = "Envoyer (%d)",
        customSmsMsgLangLabel = "Langue du message",
        customSmsPresets = listOf(
        EventSmsPresetStrings(
            key = "meeting",
            label = "Réunion parents",
            body = "Chers parents de {NOM_ELEVE} ({CLASSE}), vous êtes conviés à une réunion d'information le {DATE}. Votre présence est souhaitée. L'administration."
        ),
        EventSmsPresetStrings(
            key = "event",
            label = "Événement / Sortie",
            body = "Chers parents de {NOM_ELEVE} ({CLASSE}), une sortie scolaire est prévue le {DATE}. Merci de contacter l'administration pour confirmation."
        ),
        EventSmsPresetStrings(
            key = "summons",
            label = "Convocation",
            body = "Chers parents de {NOM_ELEVE} ({CLASSE}), merci de vous présenter à l'administration concernant votre enfant dès le {DATE}."
        ),
        EventSmsPresetStrings(
            key = "reminder",
            label = "Rappel",
            body = "Information importante concernant {NOM_ELEVE} ({CLASSE}) en date du {DATE}. Merci de vérifier le cahier de liaison."
        ),
        EventSmsPresetStrings(
            key = "free",
            label = "Message libre",
            body = ""
        )
    ),
        rcFilterAll = "Tous",
        rcFilterCompleted = "Terminées",
        rcFilterInProgress = "En cours",
        rcFilterOverdue = "En attente",
        rcEmptyClassesHint = "Aucune classe trouvée. Les classes importées depuis l'espace Cantine apparaîtront automatiquement ici.",
        rcLevelBackFmt = "Niveau %s — %d classe(s)",
        rcNoClassMatch = "Aucune classe ne correspond à ce filtre.",
        rcLegendCompleted = "Terminé",
        rcLegendInProgress = "En cours",
        rcLegendOverdue = "Non effectué",
        rcLegendNotStarted = "Non attendu",
        rcClassesProgressFmt = "%d / %d classes",
        rcClassMetaFmt = "%d él. • P:%d A:%d R:%d",
        rcSessionTitleFmt = "Classe : %s",
        rcHomeAbsencesDesc = "Accueil Absences",
        rcMiniStudents = "Élèves",
        rcMiniPresent = "Présents",
        rcMiniAbsent = "Absents",
        rcMiniLate = "Retard",
        rcCancelSelectionDesc = "Annuler la sélection",
        rcSelectModeTitle = "Mode sélection",
        rcOneSelected = "1 élève sélectionné",
        rcManySelectedFmt = "%d élèves sélectionnés",
        rcSelectHintEmpty = "Touchez les élèves à modifier",
        rcSelectHintPick = "Choisissez un statut ci-dessous",
        rcSearchDesc = "Rechercher",
        rcCallValidated = "Appel validé",
        rcCallInProgress = "Appel en cours",
        rcMarkAllPresentShort = "Tous P",
        rcMultiSelectBtn = "Sélection multiple",
        rcUnspecifiedShortFmt = "NR (%d)",
        rcFilterBtn = "Filtrer",
        rcSearchStudentPlaceholder = "Rechercher un élève...",
        rcSessionNoteLabel = "Note de séance (optionnel)",
        rcUpdateCallBtn = "Mettre à jour l'appel",
        rcValidateCallBtn = "Valider l'appel",
        rcValidateDialogTitleFmt = "Valider l'appel — %s",
        rcValidateDialogSummaryFmt = "Présents : %d • Absents : %d • Retards : %d",
        rcValidateUnspecifiedWarnFmt = "⚠ %d élève(s) sont encore 'Non renseigné'. Ils ne seront PAS comptés comme absents.",
        rcConfirmBtn = "Confirmer",
        rcDraftBtn = "Brouillon",
        rcObservationTitleFmt = "Observation — %s",
        rcObservationLabel = "Observation",
        rcBatchApplyOneFmt = "Appliquer à %d élève :",
        rcBatchApplyManyFmt = "Appliquer à %d élèves :",
        rcBatchApplyEmpty = "Sélectionnez des élèves pour leur attribuer un statut",
        rcBatchAppliedOneFmt = "1 élève marqué : %s",
        rcBatchAppliedManyFmt = "%d élèves marqués : %s",
        rcCodePresent = "P",
        rcCodeAbsent = "A",
        rcCodeLate = "R",
        rcCodeJustified = "J",
        rcCodeUnspecified = "NR",
        rcStudentProfileDesc = "Fiche élève"
    ),
    lateStats = AbsenceExtraStringsLateStats(
        rcAutoPresentHint = "Touchez les élèves absents — les autres sont présents automatiquement.",
        rcMoreOptionsDesc = "Retard, justifié ou note",
        rcValidateAutoPresentNote = "Les élèves non sélectionnés sont enregistrés automatiquement comme présents.",
        lateAddDesc = "Enregistrer un retard",
        lateStatToday = "Aujourd'hui",
        lateStatWeek = "7 jours",
        lateStatMonth = "Ce mois",
        lateConvertSectionTitleFmt = "Absents à convertir en retard (%d)",
        lateConvertSectionSubtitle = "Met à jour l'appel et annule automatiquement le SMS d'absence en attente.",
        lateConvertBtn = "Convertir",
        lateListTitleFmt = "Retards du %s (%d)",
        lateToleranceBadgeFmt = "Tolérance %d min",
        lateEmptyTitle = "Aucun retard enregistré ce jour",
        lateEmptySubtitle = "Appuyez sur + pour ajouter un retard ou convertir une absence.",
        lateRowMetaFmt = "%s • Séance %s • Arrivée %s",
        lateConvertedBadge = "Converti depuis une absence",
        lateRepeatTitleFmt = "Retards répétés ce mois (%d)",
        lateRepeatPillFmt = "%d retards • %d min",
        lateDialogTitle = "Enregistrer un retard",
        lateChangeStudentDesc = "Changer d'élève",
        lateSessionLabel = "Séance",
        lateArrivalTimeFmt = "Heure d'arrivée (début %s)",
        lateHourFmt = "%02dh",
        lateComputedFmt = "Retard calculé : %d min (tolérance %d min)",
        lateWithinToleranceFmt = "Dans la tolérance (%d min) : 0 min de retard",
        lateMotifLabel = "Motif / observation (optionnel)",
        statsAccessDeniedTitle = "Accès réservé au Directeur",
        statsAccessDeniedBodyFmt = "Votre compte (%s) n'a pas la permission de consulter les statistiques avancées et exports.",
        statsExportsTitle = "Exports Direction",
        statsExportsSubtitle = "Exportez les absences, retards et synthèses par niveau sans aucune permission de stockage.",
        statsExportPdfBtn = "Rapport PDF",
        statsExportCsvBtn = "Export CSV",
        statsTrendTitle = "Évolution des absences (7 derniers jours)",
        statsLevelCompareTitle = "Comparaison par niveau",
        statsLevelMetaFmt = "%d classes • %d absents • %d retards",
        statsClassRankingTitle = "Classement des classes (taux de présence)",
        statsClassMetaFmt = "%d non just. • %d just. • %d retards",
        statsAtRiskTitleFmt = "Élèves à surveiller (%d)",
        statsAtRiskEmpty = "Aucun élève en alerte pour le moment (seuil : 3 absences ou 3 retards ou taux < 80%).",
        settingsLangTitle = "Langue / اللغة",
        settingsLangSubtitle = "Français (LTR) ou العربية (RTL)",
        settingsSessionsTitle = "Séances & Horaires",
        settingsSessionsSubtitleFmt = "Configurer les séances (%d actives)",
        settingsAddSessionBtn = "Ajouter une séance",
        settingsNewSessionLabel = "Nouvelle séance",
        settingsSmsTitle = "Notifications SMS",
        settingsSmsSubtitle = "Mode, délai et modèles",
        settingsSmsDelayLabel = "Délai auto SMS",
        settingsSmsIncludeLate = "Inclure les retards",
        settingsSmsConfirmBefore = "Confirmer avant envoi",
        settingsClassesTitle = "Gestion des Classes",
        settingsClassesSubtitleFmt = "Niveaux et classes (%d partagées)",
        settingsAddLevelBtn = "Ajouter un niveau",
        settingsLateTitle = "Règles de Retard",
        settingsLateSubtitleFmt = "Tolérance et gestion (%d min)",
        settingsLateToleranceLabel = "Tolérance avant retard",
        settingsUsersTitle = "Utilisateurs",
        settingsUsersSubtitleFmt = "Droits et permissions (%s)",
        settingsUserMetaFmt = "%s • Stats : %s",
        settingsActivateBtn = "Activer",
        settingsAddUserBtn = "Ajouter un utilisateur",
        settingsExportTitle = "Sauvegarde & Export",
        settingsExportSubtitle = "Exporter vos données (CSV / PDF)",
        settingsAddLevelTitle = "Ajouter un niveau",
        settingsCodeHint = "Code (ex: 4AM)"
    ),
    scanSchedule = AbsenceExtraStringsScanSchedule(
        settingsLabelField = "Libellé",
        settingsAddBtn = "Ajouter",
        settingsEditSessionTitle = "Configurer la séance",
        settingsCodeField = "Code",
        settingsStartTimeFmt = "Début : %02d:00",
        settingsEndTimeFmt = "Fin : %02d:00",
        settingsMinusOneHour = "−1h",
        settingsPlusOneHour = "+1h",
        settingsNewUserTitle = "Nouvel utilisateur",
        settingsDisplayNameField = "Nom affiché",
        settingsUsernameField = "Identifiant",
        settingsCreateBtn = "Créer",
        settingsMinutesFmt = "%d min",
        settingsMorningLabel = "Matin",
        settingsAfternoonLabel = "Après-midi",
        scanModeFacial = "Faciale",
        scanModeQr = "Code QR",
        scanModeManual = "Manuel",
        scanQuickBannerTitle = "Pointage rapide (Faciale / Code QR)",
        scanQuickBannerSubtitle = "Scannez un élève de n'importe quelle classe pour l'enregistrer instantanément.",
        scanQuickDialogTitle = "Pointage rapide",
        scanQuickDialogSubtitleFmt = "Séance %s • %s",
        scanMarkAsLabel = "Marquer comme :",
        scanQrHint = "Présentez le code QR portant l'ID de l'élève",
        scanFacialHint = "Placez le visage de l'élève dans le cadre",
        scanCameraPermissionTitle = "Accès caméra requis",
        scanCameraPermissionBody = "Autorisez la caméra pour pointer par reconnaissance faciale ou par code QR.",
        scanCameraPermissionBtn = "Autoriser la caméra",
        scanNoCamera = "Aucune caméra détectée sur cet appareil.",
        scanCameraError = "Impossible de démarrer la caméra.",
        scanFlipCameraDesc = "Changer de caméra",
        scanPauseBtn = "Pause",
        scanResumeBtn = "Reprendre",
        scanUnrecognizedQrFmt = "Code QR non reconnu : %s",
        scanUnrecognizedFace = "Visage non reconnu — vérifiez l'enrôlement ou utilisez le code QR.",
        scanWrongClassFmt = "%s appartient à la classe %s (non %s).",
        scanAlreadyMarkedFmt = "%s déjà marqué : %s",
        scanMarkedSuccessFmt = "%s marqué %s (%s)",
        scanProgressFmt = "%d / %d pointés",
        scanRecentTitle = "Derniers pointages",
        scanEmptyRecent = "En attente du premier scan…",
        scanMethodQr = "QR",
        scanMethodFacial = "Faciale",
        scanCloseAndReviewBtn = "Voir la liste / Valider",
        scanRemainingNrFmt = "%d restant(s)",
        scanNoFaceEnrolledHint = "Aucun visage enregistré pour cette classe. Utilisez le Code QR ou le mode Manuel.",
        scheduleTitle = "Horaires & Créneaux",
        scheduleSubtitle = "Personnalisez les plages du matin et de l'après-midi.",
        scheduleMorningHeader = "Matin",
        scheduleAfternoonHeader = "Après-midi",
        scheduleBlockRangeFmt = "%s – %s • %d séance(s)",
        scheduleEmptyBlock = "Aucune séance configurée pour cette période.",
        scheduleResetDefaultBtn = "Défaut (08h–12h / 13h30–17h30)",
        scheduleResetDialogTitle = "Réinitialiser les horaires ?",
        scheduleResetDialogBody = "Le planning sera restauré sur Matin 08:00–12:00 (M1–M4) et Après-midi 13:30–17:30 (A1–A4).",
        scheduleAddSessionBtn = "Ajouter une séance",
        scheduleEditSessionTitle = "Modifier la séance",
        schedulePeriodLabel = "Période",
        scheduleStartLabel = "Début",
        scheduleEndLabel = "Fin",
        scheduleInvalidRangeError = "L'heure de fin doit être après l'heure de début.",
        scheduleDaysLabel = "Jours actifs",
        scheduleDayShortLabels = listOf("Dim", "Lun", "Mar", "Mer", "Jeu", "Ven", "Sam"),
        scheduleSessionCountFmt = "%d séance(s) active(s)",
        scheduleNotificationsDesc = "Notifications SMS"
    )
)

val ArabicAbsenceExtraStrings = AbsenceExtraStrings(
    core = AbsenceExtraStringsCore(
        isArabic = true,
        roleDirector = "مدير",
        roleSupervisor = "مراقب عام",
        openDesc = "فتح",
        editDesc = "تعديل",
        deleteDesc = "حذف",
        closeDesc = "إغلاق",
        clearSearchDesc = "مسح البحث",
        yesLabel = "نعم",
        noLabel = "لا",
        selectAllShort = "تحديد الكل",
        noneShort = "لا شيء",
        allShort = "الكل",
        searchStudentOrClassPlaceholder = "ابحث عن تلميذ أو قسم...",
        searchDirectoryPlaceholder = "ابحث بالاسم أو القسم أو رقم التسجيل...",
        missingPhoneShort = "هاتف الولي غير مسجل",
        missingGuardianPhone = "رقم هاتف الولي مفقود",
        todayShort = "اليوم",
        studentsCountFmt = "%d تلميذ",
        sessionPrefix = "الحصة",
        numberPrefix = "الرقم",
        periodToday = "اليوم",
        periodWeek = "هذا الأسبوع",
        periodMonth = "هذا الشهر",
        periodCustom = "فترة مخصصة",
        smsSubTabSendFmt = "الإرسال (%d)",
        smsSubTabHistory = "السجل",
        smsSubTabTemplates = "النماذج",
        smsKpiPending = "قيد الانتظار",
        smsKpiSent = "مرسلة",
        smsKpiFailed = "فاشلة",
        smsCustomCardTitle = "إرسال رسالة SMS مخصصة",
        smsCustomCardSubtitle = "اختر التلاميذ لإرسال دعوة اجتماع أو نشاط أو استدعاء أو إشعار.",
        smsSampleStudentName = "عمراني ياسين",
        smsSampleFallbackBody = "ولي الأمر المحترم، نعلمكم بأن التلميذ(ة) قد سُجّل غائباً اليوم.",
        smsGenerateGroupedBtn = "إنشاء رسائل SMS المجمّعة لليوم",
        smsQueueTitleFmt = "قائمة الانتظار (%d)",
        smsSeeAllBtn = "عرض الكل",
        smsModeAutoFmt = "تلقائي (%d د)",
        smsModeGroupedEod = "مجمّع نهاية اليوم",
        smsLanguageLabel = "لغة رسائل SMS",
        smsLanguageSubtitle = "تُطبّق على النماذج الافتراضية والرسائل الجديدة.",
        smsBadgeCustom = "مخصّص",
        smsConfirmReadyFmt = "%d رسالة جاهزة للإرسال الفعلي عبر شريحة SIM.",
        smsConfirmMissingWarnFmt = "⚠ %d رقم هاتف مفقود أو غير صالح.",
        smsTokenHintHeader = "المتغيرات المتاحة (اضغط للإدراج):",
        smsTokenNameDesc = "اسم التلميذ",
        smsTokenClassDesc = "القسم",
        smsTokenDateDesc = "التاريخ",
        smsTokenSessionDesc = "الحصة",
        smsTokenTypeDesc = "نوع الغياب",
        smsTemplateResetToDefault = "النموذج الافتراضي",
        smsHistoryCountLabel = "السجل",
        smsEventSingle = "حصة واحدة",
        smsEventMulti = "عدة حصص",
        smsEventFullDay = "يوم كامل",
        smsEventLate = "تأخر",
        smsEventCustom = "مخصّص",
        customSmsTitle = "رسالة SMS مخصصة",
        customSmsSubtitleFmt = "%d تلميذ محدد • %d رقم صالح",
        customSmsStepStudentsFmt = "1. التلاميذ (%d)",
        customSmsStepMessage = "2. الرسالة",
        customSmsShownCountFmt = "%d تلميذ معروض",
        customSmsSelectedDesc = "محدد",
        customSmsMissingBannerFmt = "%d تلميذ(تلاميذ) محددون لا يملكون رقم هاتف صالحاً للولي."
    ),
    rollCall = AbsenceExtraStringsRollCall(
        customSmsPresetTitle = "نموذج سريع للمناسبة",
        customSmsMessageLabel = "نص الرسالة",
        customSmsMessagePlaceholder = "اكتب رسالتك المخصصة هنا...",
        customSmsPreviewHeaderFmt = "معاينة (%s)",
        customSmsExampleLabel = "مثال",
        customSmsSampleName = "اسم التلميذ",
        customSmsNextBtnFmt = "كتابة الرسالة (%d)",
        customSmsQueueBtn = "إضافة للطابور",
        customSmsSendBtnFmt = "إرسال (%d)",
        customSmsMsgLangLabel = "لغة الرسالة",
        customSmsPresets = listOf(
        EventSmsPresetStrings(
            key = "meeting",
            label = "اجتماع أولياء الأمور",
            body = "السيد(ة) ولي أمر التلميذ(ة) {NOM_ELEVE} ({CLASSE})، ندعوكم لحضور اجتماع أولياء الأمور يوم {DATE}. حضوركم يهمنا، إدارة المتوسطة."
        ),
        EventSmsPresetStrings(
            key = "event",
            label = "نشاط / خرجة مدرسية",
            body = "السيد(ة) ولي أمر التلميذ(ة) {NOM_ELEVE} ({CLASSE})، نحيطكم علماً بتنظيم نشاط/خرجة مدرسية يوم {DATE}. يرجى التواصل مع الإدارة للتأكيد."
        ),
        EventSmsPresetStrings(
            key = "summons",
            label = "استدعاء ولي الأمر",
            body = "السيد(ة) ولي أمر التلميذ(ة) {NOM_ELEVE} ({CLASSE})، يرجى الحضور إلى إدارة المتوسطة لأمر يخص ابنكم/ابنتكم ابتداءً من يوم {DATE}."
        ),
        EventSmsPresetStrings(
            key = "reminder",
            label = "تذكير هام",
            body = "تنبيه هام بخصوص التلميذ(ة) {NOM_ELEVE} ({CLASSE}) بتاريخ {DATE}. يرجى الاطلاع على دفتر المراسلة."
        ),
        EventSmsPresetStrings(
            key = "free",
            label = "رسالة حرة",
            body = ""
        )
    ),
        rcFilterAll = "الكل",
        rcFilterCompleted = "منجزة",
        rcFilterInProgress = "جارية",
        rcFilterOverdue = "متأخرة",
        rcEmptyClassesHint = "لا توجد أقسام. الأقسام المسجلة في فضاء المطعم ستظهر هنا تلقائياً.",
        rcLevelBackFmt = "المستوى %s — %d قسم",
        rcNoClassMatch = "لا يوجد أي قسم يطابق هذا الفلتر.",
        rcLegendCompleted = "منجزة",
        rcLegendInProgress = "جارية",
        rcLegendOverdue = "لم تُنجز",
        rcLegendNotStarted = "لم يحن وقتها",
        rcClassesProgressFmt = "%d / %d قسم",
        rcClassMetaFmt = "%d تلميذ • ح:%d غ:%d ت:%d",
        rcSessionTitleFmt = "القسم: %s",
        rcHomeAbsencesDesc = "رئيسية الغيابات",
        rcMiniStudents = "التلاميذ",
        rcMiniPresent = "حاضرون",
        rcMiniAbsent = "غائبون",
        rcMiniLate = "تأخر",
        rcCancelSelectionDesc = "إلغاء التحديد",
        rcSelectModeTitle = "وضع التحديد",
        rcOneSelected = "تلميذ واحد محدد",
        rcManySelectedFmt = "%d تلاميذ محددين",
        rcSelectHintEmpty = "اضغط على التلاميذ لتعديل حالتهم",
        rcSelectHintPick = "اختر الحالة من الأسفل",
        rcSearchDesc = "بحث",
        rcCallValidated = "تم تأكيد المناداة",
        rcCallInProgress = "المناداة جارية",
        rcMarkAllPresentShort = "الكل حاضر",
        rcMultiSelectBtn = "تحديد متعدد",
        rcUnspecifiedShortFmt = "غ.م (%d)",
        rcFilterBtn = "تصفية",
        rcSearchStudentPlaceholder = "ابحث عن تلميذ...",
        rcSessionNoteLabel = "ملاحظة الحصة (اختياري)",
        rcUpdateCallBtn = "تحديث المناداة",
        rcValidateCallBtn = "تأكيد المناداة",
        rcValidateDialogTitleFmt = "تأكيد المناداة — %s",
        rcValidateDialogSummaryFmt = "حاضرون: %d • غائبون: %d • متأخرون: %d",
        rcValidateUnspecifiedWarnFmt = "⚠ يوجد %d تلميذ بحالة 'غير مسجل'. لن يُحتسبوا كغائبين.",
        rcConfirmBtn = "تأكيد",
        rcDraftBtn = "حفظ كمسودة",
        rcObservationTitleFmt = "ملاحظة — %s",
        rcObservationLabel = "الملاحظة",
        rcBatchApplyOneFmt = "تطبيق على تلميذ واحد:",
        rcBatchApplyManyFmt = "تطبيق على %d تلاميذ:",
        rcBatchApplyEmpty = "حدد تلاميذ لتعيين حالتهم دفعة واحدة",
        rcBatchAppliedOneFmt = "تم تعيين تلميذ واحد: %s",
        rcBatchAppliedManyFmt = "تم تعيين %d تلاميذ: %s",
        rcCodePresent = "ح",
        rcCodeAbsent = "غ",
        rcCodeLate = "ت",
        rcCodeJustified = "م",
        rcCodeUnspecified = "غ.م",
        rcStudentProfileDesc = "بطاقة التلميذ"
    ),
    lateStats = AbsenceExtraStringsLateStats(
        rcAutoPresentHint = "اضغط على التلاميذ الغائبين — الباقون حاضرون تلقائياً.",
        rcMoreOptionsDesc = "تأخر أو مبرر أو ملاحظة",
        rcValidateAutoPresentNote = "جميع التلاميذ غير المحددين يُسجّلون تلقائياً كحاضرين.",
        lateAddDesc = "تسجيل تأخر",
        lateStatToday = "اليوم",
        lateStatWeek = "7 أيام",
        lateStatMonth = "هذا الشهر",
        lateConvertSectionTitleFmt = "غائبون لتحويلهم إلى متأخرين (%d)",
        lateConvertSectionSubtitle = "يحدّث المناداة ويلغي تلقائياً رسالة الغياب قيد الانتظار.",
        lateConvertBtn = "تحويل",
        lateListTitleFmt = "تأخرات يوم %s (%d)",
        lateToleranceBadgeFmt = "الهامش %d د",
        lateEmptyTitle = "لا توجد تأخرات مسجلة هذا اليوم",
        lateEmptySubtitle = "اضغط على + لتسجيل تأخر أو تحويل غياب.",
        lateRowMetaFmt = "%s • الحصة %s • الوصول %s",
        lateConvertedBadge = "محوّل من غياب",
        lateRepeatTitleFmt = "تأخرات متكررة هذا الشهر (%d)",
        lateRepeatPillFmt = "%d تأخرات • %d د",
        lateDialogTitle = "تسجيل تأخر",
        lateChangeStudentDesc = "تغيير التلميذ",
        lateSessionLabel = "الحصة",
        lateArrivalTimeFmt = "وقت الوصول (البداية %s)",
        lateHourFmt = "%02d سا",
        lateComputedFmt = "مدة التأخر المحسوبة: %d د (الهامش %d د)",
        lateWithinToleranceFmt = "ضمن فترة السماح (%d د): 0 د تأخر",
        lateMotifLabel = "السبب / ملاحظة (اختياري)",
        statsAccessDeniedTitle = "الدخول مخصص للمدير فقط",
        statsAccessDeniedBodyFmt = "حسابكم (%s) لا يملك صلاحية عرض الإحصائيات المتقدمة والتقارير.",
        statsExportsTitle = "تقارير الإدارة",
        statsExportsSubtitle = "صدّر الغيابات والتأخرات والملخصات حسب المستوى بدون أي صلاحية تخزين.",
        statsExportPdfBtn = "تقرير PDF",
        statsExportCsvBtn = "ملف CSV",
        statsTrendTitle = "تطور الغيابات (آخر 7 أيام)",
        statsLevelCompareTitle = "مقارنة حسب المستوى",
        statsLevelMetaFmt = "%d قسم • %d غياب • %d تأخر",
        statsClassRankingTitle = "ترتيب الأقسام (نسبة الحضور)",
        statsClassMetaFmt = "%d غير مبرر • %d مبرر • %d تأخر",
        statsAtRiskTitleFmt = "تلاميذ للمتابعة (%d)",
        statsAtRiskEmpty = "لا يوجد تلاميذ في قائمة التنبيه حالياً (العتبة: 3 غيابات أو 3 تأخرات أو نسبة < 80%).",
        settingsLangTitle = "اللغة / Langue",
        settingsLangSubtitle = "العربية (RTL) أو Français (LTR)",
        settingsSessionsTitle = "الحصص والمواقيت",
        settingsSessionsSubtitleFmt = "إعداد الحصص (%d نشطة)",
        settingsAddSessionBtn = "إضافة حصة",
        settingsNewSessionLabel = "حصة جديدة",
        settingsSmsTitle = "إشعارات SMS",
        settingsSmsSubtitle = "الوضع والمهلة والنماذج",
        settingsSmsDelayLabel = "مهلة الإرسال التلقائي",
        settingsSmsIncludeLate = "تضمين التأخرات",
        settingsSmsConfirmBefore = "تأكيد قبل الإرسال",
        settingsClassesTitle = "إدارة الأقسام والمستويات",
        settingsClassesSubtitleFmt = "المستويات والأقسام (%d مشتركة)",
        settingsAddLevelBtn = "إضافة مستوى",
        settingsLateTitle = "قواعد التأخر",
        settingsLateSubtitleFmt = "هامش السماح (%d د)",
        settingsLateToleranceLabel = "هامش السماح قبل التأخر",
        settingsUsersTitle = "المستخدمون",
        settingsUsersSubtitleFmt = "الحسابات والصلاحيات (%s)",
        settingsUserMetaFmt = "%s • إحصاء: %s",
        settingsActivateBtn = "تفعيل",
        settingsAddUserBtn = "إضافة مستخدم",
        settingsExportTitle = "النسخ الاحتياطي والتصدير",
        settingsExportSubtitle = "تصدير البيانات (CSV / PDF)",
        settingsAddLevelTitle = "إضافة مستوى",
        settingsCodeHint = "الرمز (مثال: 4AM)"
    ),
    scanSchedule = AbsenceExtraStringsScanSchedule(
        settingsLabelField = "التسمية",
        settingsAddBtn = "إضافة",
        settingsEditSessionTitle = "إعداد الحصة",
        settingsCodeField = "الرمز",
        settingsStartTimeFmt = "البداية: %02d:00",
        settingsEndTimeFmt = "النهاية: %02d:00",
        settingsMinusOneHour = "−1سا",
        settingsPlusOneHour = "+1سا",
        settingsNewUserTitle = "مستخدم جديد",
        settingsDisplayNameField = "الاسم الظاهر",
        settingsUsernameField = "اسم الدخول",
        settingsCreateBtn = "إنشاء",
        settingsMinutesFmt = "%d د",
        settingsMorningLabel = "صباحاً",
        settingsAfternoonLabel = "مساءً",
        scanModeFacial = "الوجه",
        scanModeQr = "رمز QR",
        scanModeManual = "يدوي",
        scanQuickBannerTitle = "تسجيل سريع (الوجه / رمز QR)",
        scanQuickBannerSubtitle = "امسح بطاقة أو وجه أي تلميذ لتسجيل حضوره فوراً في قسمه.",
        scanQuickDialogTitle = "التسجيل السريع",
        scanQuickDialogSubtitleFmt = "الحصة %s • %s",
        scanMarkAsLabel = "تسجيل كـ:",
        scanQrHint = "اعرض رمز QR الذي يحمل معرّف التلميذ",
        scanFacialHint = "ضع وجه التلميذ داخل الإطار",
        scanCameraPermissionTitle = "يلزم إذن الكاميرا",
        scanCameraPermissionBody = "اسمح باستخدام الكاميرا للتسجيل عبر التعرف على الوجه أو رمز QR.",
        scanCameraPermissionBtn = "السماح بالكاميرا",
        scanNoCamera = "لم يتم اكتشاف أي كاميرا على هذا الجهاز.",
        scanCameraError = "تعذر تشغيل الكاميرا.",
        scanFlipCameraDesc = "تبديل الكاميرا",
        scanPauseBtn = "إيقاف مؤقت",
        scanResumeBtn = "متابعة",
        scanUnrecognizedQrFmt = "رمز QR غير معروف: %s",
        scanUnrecognizedFace = "الوجه غير معروف — تحقق من التسجيل أو استخدم رمز QR.",
        scanWrongClassFmt = "%s ينتمي إلى قسم %s (وليس %s).",
        scanAlreadyMarkedFmt = "%s مسجّل مسبقاً: %s",
        scanMarkedSuccessFmt = "تم تسجيل %s (%s) عبر %s",
        scanProgressFmt = "%d / %d مسجّلين",
        scanRecentTitle = "آخر التسجيلات",
        scanEmptyRecent = "في انتظار أول عملية مسح…",
        scanMethodQr = "QR",
        scanMethodFacial = "الوجه",
        scanCloseAndReviewBtn = "عرض القائمة / تأكيد",
        scanRemainingNrFmt = "%d متبقٍ",
        scanNoFaceEnrolledHint = "لا توجد بصمات وجه مسجّلة لهذا القسم. استخدم رمز QR أو الوضع اليدوي.",
        scheduleTitle = "التوقيت والحصص",
        scheduleSubtitle = "خصّص مواقيت الفترة الصباحية والمسائية بسهولة.",
        scheduleMorningHeader = "صباحاً",
        scheduleAfternoonHeader = "مساءً",
        scheduleBlockRangeFmt = "%s – %s • %d حصة",
        scheduleEmptyBlock = "لا توجد حصص مبرمجة في هذه الفترة.",
        scheduleResetDefaultBtn = "الافتراضي (08:00–12:00 / 13:30–17:30)",
        scheduleResetDialogTitle = "استرجاع التوقيت الافتراضي؟",
        scheduleResetDialogBody = "سيتم ضبط البرنامج على صباحاً 08:00–12:00 (M1–M4) ومساءً 13:30–17:30 (A1–A4).",
        scheduleAddSessionBtn = "إضافة حصة",
        scheduleEditSessionTitle = "تعديل الحصة",
        schedulePeriodLabel = "الفترة",
        scheduleStartLabel = "البداية",
        scheduleEndLabel = "النهاية",
        scheduleInvalidRangeError = "يجب أن يكون وقت النهاية بعد وقت البداية.",
        scheduleDaysLabel = "أيام الدراسة النشطة",
        scheduleDayShortLabels = listOf("أحد", "إثن", "ثلا", "أرب", "خمي", "جمع", "سبت"),
        scheduleSessionCountFmt = "%d حصة نشطة",
        scheduleNotificationsDesc = "إشعارات SMS"
    )
)

val EnglishAbsenceExtraStrings = AbsenceExtraStrings(
    core = AbsenceExtraStringsCore(
        isArabic = false,
        roleDirector = "Principal",
        roleSupervisor = "Supervisor",
        openDesc = "Open",
        editDesc = "Edit",
        deleteDesc = "Delete",
        closeDesc = "Close",
        clearSearchDesc = "Clear search",
        yesLabel = "Yes",
        noLabel = "No",
        selectAllShort = "Select all",
        noneShort = "None",
        allShort = "All",
        searchStudentOrClassPlaceholder = "Search student or class...",
        searchDirectoryPlaceholder = "Search student, class, or ID...",
        missingPhoneShort = "Missing guardian phone",
        missingGuardianPhone = "Missing guardian number",
        todayShort = "Today",
        studentsCountFmt = "%d student(s)",
        sessionPrefix = "Session",
        numberPrefix = "#",
        periodToday = "Today",
        periodWeek = "This week",
        periodMonth = "This month",
        periodCustom = "Custom",
        smsSubTabSendFmt = "Send (%d)",
        smsSubTabHistory = "History",
        smsSubTabTemplates = "Templates",
        smsKpiPending = "Pending",
        smsKpiSent = "Sent",
        smsKpiFailed = "Failed",
        smsCustomCardTitle = "Send custom SMS",
        smsCustomCardSubtitle = "Select students for an event, meeting, or notice.",
        smsSampleStudentName = "Yacine Amrani",
        smsSampleFallbackBody = "Dear parents, your child was marked absent.",
        smsGenerateGroupedBtn = "Generate daily grouped SMS",
        smsQueueTitleFmt = "Queue (%d)",
        smsSeeAllBtn = "View all",
        smsModeAutoFmt = "Auto (%dm)",
        smsModeGroupedEod = "Grouped end of day",
        smsLanguageLabel = "SMS language",
        smsLanguageSubtitle = "Applied to default templates and new messages.",
        smsBadgeCustom = "Custom",
        smsConfirmReadyFmt = "%d SMS ready to send via SmsManager.",
        smsConfirmMissingWarnFmt = "⚠ %d missing or invalid phone number(s).",
        smsTokenHintHeader = "Available variables (tap to insert):",
        smsTokenNameDesc = "Student name",
        smsTokenClassDesc = "Class",
        smsTokenDateDesc = "Date",
        smsTokenSessionDesc = "Session",
        smsTokenTypeDesc = "Absence type",
        smsTemplateResetToDefault = "Default template",
        smsHistoryCountLabel = "History",
        smsEventSingle = "1 session",
        smsEventMulti = "Multiple sessions",
        smsEventFullDay = "Full day",
        smsEventLate = "Late",
        smsEventCustom = "Custom",
        customSmsTitle = "Custom SMS",
        customSmsSubtitleFmt = "%d student(s) selected • %d valid number(s)",
        customSmsStepStudentsFmt = "1. Students (%d)",
        customSmsStepMessage = "2. Message",
        customSmsShownCountFmt = "%d student(s) shown",
        customSmsSelectedDesc = "Selected",
        customSmsMissingBannerFmt = "%d selected student(s) do not have a valid guardian phone number."
    ),
    rollCall = AbsenceExtraStringsRollCall(
        customSmsPresetTitle = "Quick event template",
        customSmsMessageLabel = "Message text",
        customSmsMessagePlaceholder = "Write your custom message...",
        customSmsPreviewHeaderFmt = "Preview (%s)",
        customSmsExampleLabel = "example",
        customSmsSampleName = "Student name",
        customSmsNextBtnFmt = "Write message (%d)",
        customSmsQueueBtn = "Add to queue",
        customSmsSendBtnFmt = "Send (%d)",
        customSmsMsgLangLabel = "Message language",
        customSmsPresets = listOf(
            EventSmsPresetStrings(
                key = "meeting",
                label = "Parent meeting",
                body = "Dear parents of {NOM_ELEVE} ({CLASSE}), you are invited to a parent meeting on {DATE}. Your attendance is appreciated. School Administration."
            ),
            EventSmsPresetStrings(
                key = "event",
                label = "Event / Trip",
                body = "Dear parents of {NOM_ELEVE} ({CLASSE}), a school trip is scheduled for {DATE}. Please contact the administration to confirm."
            ),
            EventSmsPresetStrings(
                key = "summons",
                label = "Summons",
                body = "Dear parents of {NOM_ELEVE} ({CLASSE}), please visit the school administration regarding your child on {DATE}."
            ),
            EventSmsPresetStrings(
                key = "reminder",
                label = "Reminder",
                body = "Important notice regarding {NOM_ELEVE} ({CLASSE}) dated {DATE}. Please check the school notebook."
            ),
            EventSmsPresetStrings(
                key = "free",
                label = "Custom message",
                body = ""
            )
        ),
        rcFilterAll = "All",
        rcFilterCompleted = "Completed",
        rcFilterInProgress = "In progress",
        rcFilterOverdue = "Pending",
        rcEmptyClassesHint = "No classes found. Classes imported from the Canteen space will appear automatically here.",
        rcLevelBackFmt = "Level %s — %d class(es)",
        rcNoClassMatch = "No class matches this filter.",
        rcLegendCompleted = "Completed",
        rcLegendInProgress = "In progress",
        rcLegendOverdue = "Not done",
        rcLegendNotStarted = "Not started",
        rcClassesProgressFmt = "%d / %d classes",
        rcClassMetaFmt = "%d st. • P:%d A:%d L:%d",
        rcSessionTitleFmt = "Class: %s",
        rcHomeAbsencesDesc = "Absences Home",
        rcMiniStudents = "Students",
        rcMiniPresent = "Present",
        rcMiniAbsent = "Absent",
        rcMiniLate = "Late",
        rcCancelSelectionDesc = "Cancel selection",
        rcSelectModeTitle = "Selection mode",
        rcOneSelected = "1 student selected",
        rcManySelectedFmt = "%d students selected",
        rcSelectHintEmpty = "Tap students to update",
        rcSelectHintPick = "Choose a status below",
        rcSearchDesc = "Search",
        rcCallValidated = "Roll call validated",
        rcCallInProgress = "Roll call in progress",
        rcMarkAllPresentShort = "All P",
        rcMultiSelectBtn = "Multi-select",
        rcUnspecifiedShortFmt = "UM (%d)",
        rcFilterBtn = "Filter",
        rcSearchStudentPlaceholder = "Search student...",
        rcSessionNoteLabel = "Session note (optional)",
        rcUpdateCallBtn = "Update roll call",
        rcValidateCallBtn = "Validate roll call",
        rcValidateDialogTitleFmt = "Validate roll call — %s",
        rcValidateDialogSummaryFmt = "Present: %d • Absent: %d • Late: %d",
        rcValidateUnspecifiedWarnFmt = "⚠ %d student(s) are still unmarked. They will NOT be counted as absent.",
        rcConfirmBtn = "Confirm",
        rcDraftBtn = "Draft",
        rcObservationTitleFmt = "Observation — %s",
        rcObservationLabel = "Observation",
        rcBatchApplyOneFmt = "Apply to %d student:",
        rcBatchApplyManyFmt = "Apply to %d students:",
        rcBatchApplyEmpty = "Select students to assign a status",
        rcBatchAppliedOneFmt = "1 student marked: %s",
        rcBatchAppliedManyFmt = "%d students marked: %s",
        rcCodePresent = "P",
        rcCodeAbsent = "A",
        rcCodeLate = "L",
        rcCodeJustified = "E",
        rcCodeUnspecified = "UM",
        rcStudentProfileDesc = "Student profile"
    ),
    lateStats = AbsenceExtraStringsLateStats(
        rcAutoPresentHint = "Tap absent students — all others are marked present automatically.",
        rcMoreOptionsDesc = "Late, excused, or note",
        rcValidateAutoPresentNote = "Unselected students are automatically recorded as present.",
        lateAddDesc = "Log late arrival",
        lateStatToday = "Today",
        lateStatWeek = "7 days",
        lateStatMonth = "This month",
        lateConvertSectionTitleFmt = "Absences to convert to late (%d)",
        lateConvertSectionSubtitle = "Updates roll call and automatically cancels any pending absence SMS.",
        lateConvertBtn = "Convert",
        lateListTitleFmt = "Late arrivals on %s (%d)",
        lateToleranceBadgeFmt = "%d min grace",
        lateEmptyTitle = "No late arrivals recorded today",
        lateEmptySubtitle = "Tap + to add a late arrival or convert an absence.",
        lateRowMetaFmt = "%s • Session %s • Arrived %s",
        lateConvertedBadge = "Converted from absence",
        lateRepeatTitleFmt = "Repeated late arrivals this month (%d)",
        lateRepeatPillFmt = "%d late • %d min",
        lateDialogTitle = "Log late arrival",
        lateChangeStudentDesc = "Change student",
        lateSessionLabel = "Session",
        lateArrivalTimeFmt = "Arrival time (start %s)",
        lateHourFmt = "%02dh",
        lateComputedFmt = "Computed delay: %d min (grace %d min)",
        lateWithinToleranceFmt = "Within grace period (%d min): 0 min late",
        lateMotifLabel = "Reason / note (optional)",
        statsAccessDeniedTitle = "Principal access only",
        statsAccessDeniedBodyFmt = "Your account (%s) does not have permission to view advanced statistics and exports.",
        statsExportsTitle = "Leadership Exports",
        statsExportsSubtitle = "Export absences, late arrivals, and level summaries without storage permissions.",
        statsExportPdfBtn = "PDF Report",
        statsExportCsvBtn = "CSV Export",
        statsTrendTitle = "Absences trend (last 7 days)",
        statsLevelCompareTitle = "Comparison by level",
        statsLevelMetaFmt = "%d classes • %d absent • %d late",
        statsClassRankingTitle = "Class ranking (attendance rate)",
        statsClassMetaFmt = "%d unexcused • %d excused • %d late",
        statsAtRiskTitleFmt = "Students to monitor (%d)",
        statsAtRiskEmpty = "No students flagged right now (threshold: 3 absences, 3 late arrivals, or rate < 80%).",
        settingsLangTitle = "Language / اللغة",
        settingsLangSubtitle = "Français, English (LTR) or العربية (RTL)",
        settingsSessionsTitle = "Sessions & Schedule",
        settingsSessionsSubtitleFmt = "Configure sessions (%d active)",
        settingsAddSessionBtn = "Add session",
        settingsNewSessionLabel = "New session",
        settingsSmsTitle = "SMS Alerts",
        settingsSmsSubtitle = "Mode, delay, and templates",
        settingsSmsDelayLabel = "Auto SMS delay",
        settingsSmsIncludeLate = "Include late arrivals",
        settingsSmsConfirmBefore = "Confirm before sending",
        settingsClassesTitle = "Class Management",
        settingsClassesSubtitleFmt = "Levels and classes (%d shared)",
        settingsAddLevelBtn = "Add level",
        settingsLateTitle = "Late Arrival Rules",
        settingsLateSubtitleFmt = "Grace period and rules (%d min)",
        settingsLateToleranceLabel = "Grace period before late",
        settingsUsersTitle = "Users",
        settingsUsersSubtitleFmt = "Roles and permissions (%s)",
        settingsUserMetaFmt = "%s • Stats: %s",
        settingsActivateBtn = "Activate",
        settingsAddUserBtn = "Add user",
        settingsExportTitle = "Backup & Export",
        settingsExportSubtitle = "Export your data (CSV / PDF)",
        settingsAddLevelTitle = "Add level",
        settingsCodeHint = "Code (e.g. 4AM)"
    ),
    scanSchedule = AbsenceExtraStringsScanSchedule(
        settingsLabelField = "Label",
        settingsAddBtn = "Add",
        settingsEditSessionTitle = "Configure session",
        settingsCodeField = "Code",
        settingsStartTimeFmt = "Start: %02d:00",
        settingsEndTimeFmt = "End: %02d:00",
        settingsMinusOneHour = "−1h",
        settingsPlusOneHour = "+1h",
        settingsNewUserTitle = "New user",
        settingsDisplayNameField = "Display name",
        settingsUsernameField = "Username",
        settingsCreateBtn = "Create",
        settingsMinutesFmt = "%d min",
        settingsMorningLabel = "Morning",
        settingsAfternoonLabel = "Afternoon",
        scanModeFacial = "Face",
        scanModeQr = "QR Code",
        scanModeManual = "Manual",
        scanQuickBannerTitle = "Quick scan (Face / QR Code)",
        scanQuickBannerSubtitle = "Scan a student from any class to mark them instantly.",
        scanQuickDialogTitle = "Quick scan",
        scanQuickDialogSubtitleFmt = "Session %s • %s",
        scanMarkAsLabel = "Mark as:",
        scanQrHint = "Show the QR code with the student ID",
        scanFacialHint = "Place the student's face inside the frame",
        scanCameraPermissionTitle = "Camera access required",
        scanCameraPermissionBody = "Allow camera access to check in using facial recognition or QR code.",
        scanCameraPermissionBtn = "Allow camera",
        scanNoCamera = "No camera detected on this device.",
        scanCameraError = "Unable to start camera.",
        scanFlipCameraDesc = "Switch camera",
        scanPauseBtn = "Pause",
        scanResumeBtn = "Resume",
        scanUnrecognizedQrFmt = "Unrecognized QR code: %s",
        scanUnrecognizedFace = "Face not recognized — check enrollment or use QR code.",
        scanWrongClassFmt = "%s belongs to class %s (not %s).",
        scanAlreadyMarkedFmt = "%s already marked: %s",
        scanMarkedSuccessFmt = "%s marked %s (%s)",
        scanProgressFmt = "%d / %d checked",
        scanRecentTitle = "Recent scans",
        scanEmptyRecent = "Waiting for first scan…",
        scanMethodQr = "QR",
        scanMethodFacial = "Face",
        scanCloseAndReviewBtn = "View list / Validate",
        scanRemainingNrFmt = "%d remaining",
        scanNoFaceEnrolledHint = "No faces enrolled for this class. Use QR Code or Manual mode.",
        scheduleTitle = "Schedule & Time Slots",
        scheduleSubtitle = "Customize morning and afternoon session slots.",
        scheduleMorningHeader = "Morning",
        scheduleAfternoonHeader = "Afternoon",
        scheduleBlockRangeFmt = "%s – %s • %d session(s)",
        scheduleEmptyBlock = "No sessions configured for this period.",
        scheduleResetDefaultBtn = "Default (08:00–12:00 / 13:30–17:30)",
        scheduleResetDialogTitle = "Reset schedule?",
        scheduleResetDialogBody = "Schedule will be reset to Morning 08:00–12:00 (M1–M4) and Afternoon 13:30–17:30 (A1–A4).",
        scheduleAddSessionBtn = "Add session",
        scheduleEditSessionTitle = "Edit session",
        schedulePeriodLabel = "Period",
        scheduleStartLabel = "Start",
        scheduleEndLabel = "End",
        scheduleInvalidRangeError = "End time must be after start time.",
        scheduleDaysLabel = "Active days",
        scheduleDayShortLabels = listOf("Sun", "Mon", "Tue", "Wed", "Thu", "Fri", "Sat"),
        scheduleSessionCountFmt = "%d active session(s)",
        scheduleNotificationsDesc = "SMS alerts"
    )
)

fun absenceExtraStringsForLanguage(languageCode: String): AbsenceExtraStrings = when (languageCode.uppercase()) {
    "AR" -> ArabicAbsenceExtraStrings
    "EN" -> EnglishAbsenceExtraStrings
    else -> FrenchAbsenceExtraStrings
}

val LocalAbsenceExtraStrings = staticCompositionLocalOf { FrenchAbsenceExtraStrings }
