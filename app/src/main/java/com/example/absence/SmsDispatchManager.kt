package com.example.absence

import android.Manifest
import android.app.Activity
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.content.pm.PackageManager
import android.os.Build
import android.telephony.SmsManager
import android.telephony.TelephonyManager
import androidx.core.content.ContextCompat
import androidx.work.CoroutineWorker
import androidx.work.Data
import androidx.work.ExistingWorkPolicy
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import com.example.data.local.AppDatabase
import com.example.data.local.SettingsStore
import com.example.data.local.entity.StudentEntity
import com.example.data.local.entity.absence.AbsenceStatus
import com.example.data.local.entity.absence.SmsEventType
import com.example.data.local.entity.absence.SmsNotificationEntity
import com.example.data.local.entity.absence.SmsStatus
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withTimeoutOrNull
import java.util.concurrent.TimeUnit
import kotlin.coroutines.resume

sealed interface SmsSendResult {
    data object Sent : SmsSendResult
    data class Failed(val reason: String) : SmsSendResult
    data class Cancelled(val reason: String) : SmsSendResult
}

/**
 * Real Android SMS dispatcher backed by SmsManager.
 * NEVER fakes or simulates SMS success: verifies runtime SEND_SMS permission,
 * telephony/SIM readiness, live DB student status before sending, and actual OS sent callback.
 */
class SmsDispatchManager(private val context: Context) {

    fun hasSmsPermission(): Boolean =
        ContextCompat.checkSelfPermission(context, Manifest.permission.SEND_SMS) ==
            PackageManager.PERMISSION_GRANTED

    fun isTelephonyReady(isArabic: Boolean = false): Pair<Boolean, String?> =
        isTelephonyReady(if (isArabic) "AR" else "FR")

    fun isTelephonyReady(languageCode: String): Pair<Boolean, String?> {
        val lang = languageCode.uppercase()
        val tm = context.getSystemService(Context.TELEPHONY_SERVICE) as? TelephonyManager
            ?: return false to when (lang) {
                "AR" -> "خدمة الهاتف غير متوفرة على هذا الجهاز."
                "EN" -> "Telephony service is unavailable on this device."
                else -> "Téléphonie indisponible sur cet appareil."
            }
        return when (tm.simState) {
            TelephonyManager.SIM_STATE_READY -> true to null
            TelephonyManager.SIM_STATE_ABSENT -> false to when (lang) {
                "AR" -> "لم يتم اكتشاف بطاقة SIM."
                "EN" -> "No SIM card detected."
                else -> "Aucune carte SIM détectée."
            }
            TelephonyManager.SIM_STATE_PIN_REQUIRED,
            TelephonyManager.SIM_STATE_PUK_REQUIRED,
            TelephonyManager.SIM_STATE_NETWORK_LOCKED -> false to when (lang) {
                "AR" -> "بطاقة SIM مقفلة."
                "EN" -> "SIM card is locked."
                else -> "Carte SIM verrouillée."
            }
            TelephonyManager.SIM_STATE_UNKNOWN -> {
                // Emulators/tablets may report UNKNOWN; allow SmsManager to return real OS error
                true to null
            }
            else -> false to when (lang) {
                "AR" -> "بطاقة SIM غير جاهزة (الحالة ${tm.simState})."
                "EN" -> "SIM card not ready (state ${tm.simState})."
                else -> "Carte SIM non prête (état ${tm.simState})."
            }
        }
    }

    suspend fun dispatchOneWithVerification(
        db: AppDatabase,
        sms: SmsNotificationEntity,
        isArabic: Boolean = false,
        languageCode: String = if (isArabic) "AR" else "FR"
    ): SmsSendResult {
        val lang = languageCode.uppercase()
        val absenceDao = db.absenceDao()
        val schoolDao = db.schoolDao()

        // 1. Live re-check of student phone & existence (also recover from any legacy duplicate row)
        val student = schoolDao.getStudentById(sms.studentId)
        var effectivePhone = student?.normalizedParentPhone?.takeIf { StudentEntity.isValidParentPhone(it) }
            ?: StudentEntity.normalizePhoneNumber(sms.parentPhone).takeIf { StudentEntity.isValidParentPhone(it) }
            ?: ""
        if (effectivePhone.isBlank()) {
            val targetNameKey = com.example.data.local.VectorBundleStorage.sortedTokenMatchKey(
                student?.displayFullName ?: sms.studentName
            )
            val targetClassKey = com.example.data.local.VectorBundleStorage.normalizeMatchKey(
                student?.className ?: sms.className
            )
            val targetRef = student?.referenceId.orEmpty()
            if (targetNameKey.isNotBlank() || targetRef.isNotBlank()) {
                val matchWithPhone = schoolDao.getAllStudentsOnce().firstOrNull { candidate ->
                    candidate.hasValidParentPhone && (
                        (targetRef.isNotBlank() && candidate.referenceId == targetRef) ||
                            (com.example.data.local.VectorBundleStorage.sortedTokenMatchKey(candidate.displayFullName) == targetNameKey &&
                                com.example.data.local.VectorBundleStorage.normalizeMatchKey(candidate.className) == targetClassKey)
                        )
                }
                if (matchWithPhone != null) {
                    effectivePhone = matchWithPhone.normalizedParentPhone
                    // Also backfill the student row referenced by this SMS
                    if (student != null && !student.hasValidParentPhone) {
                        absenceDao.updateStudentParentContact(
                            student.id,
                            effectivePhone,
                            student.parentName.ifBlank { matchWithPhone.parentName }
                        )
                    }
                }
            }
        }
        if (!StudentEntity.isValidParentPhone(effectivePhone)) {
            val err = when (lang) {
                "AR" -> "رقم هاتف الولي مفقود أو غير صالح."
                "EN" -> "Guardian phone number is missing or invalid."
                else -> "Numéro de parent manquant ou invalide."
            }
            absenceDao.updateSmsDeliveryState(sms.id, SmsStatus.FAILED, err, null, sms.attempts + 1)
            return SmsSendResult.Failed(err)
        }
        if (effectivePhone != sms.parentPhone) {
            absenceDao.syncParentPhoneForStudentSms(sms.studentId, effectivePhone)
        }

        // 2. Anti-error live status re-verification: cancel if student is now PRESENT or JUSTIFIED!
        val sessionIds = sms.sessionIdsCsv.split(",").mapNotNull { it.trim().toIntOrNull() }
        if (sms.eventType != SmsEventType.LATE && sessionIds.isNotEmpty()) {
            val recordsToday = absenceDao.getRecordsForStudentOnDate(sms.studentId, sms.dateKey)
            val relevant = recordsToday.filter { it.sessionId in sessionIds }
            val stillAbsent = relevant.any { it.status == AbsenceStatus.ABSENT }
            if (relevant.isNotEmpty() && !stillAbsent) {
                val reason = when (lang) {
                    "AR" -> "تم الإلغاء تلقائياً: لم يعد التلميذ غائباً (تم تحديث الحالة)."
                    "EN" -> "Automatically cancelled: student is no longer absent (status updated)."
                    else -> "Annulé automatiquement : l'élève n'est plus absent (statut mis à jour)."
                }
                absenceDao.updateSmsDeliveryState(sms.id, SmsStatus.CANCELLED, reason, null, sms.attempts)
                return SmsSendResult.Cancelled(reason)
            }
        }

        // 3. Check real Android runtime permission
        if (!hasSmsPermission()) {
            val err = when (lang) {
                "AR" -> "إذن إرسال الرسائل SEND_SMS غير ممنوح."
                "EN" -> "SEND_SMS permission is not granted."
                else -> "Permission SEND_SMS non accordée."
            }
            absenceDao.updateSmsDeliveryState(sms.id, SmsStatus.FAILED, err, null, sms.attempts + 1)
            return SmsSendResult.Failed(err)
        }

        // 4. Check real SIM/telephony state
        val (simOk, simErr) = isTelephonyReady(lang)
        if (!simOk) {
            val err = simErr ?: when (lang) {
                "AR" -> "شبكة الهاتف أو شريحة SIM غير متوفرة."
                "EN" -> "Mobile network or SIM unavailable."
                else -> "Réseau mobile/SIM indisponible."
            }
            absenceDao.updateSmsDeliveryState(sms.id, SmsStatus.FAILED, err, null, sms.attempts + 1)
            return SmsSendResult.Failed(err)
        }

        // 5. Real SmsManager send with sentIntent callback
        val sendOutcome = sendRawSms(effectivePhone, sms.messageBody, sms.id, lang)
        return when (sendOutcome) {
            is SmsSendResult.Sent -> {
                absenceDao.updateSmsDeliveryState(
                    id = sms.id,
                    status = SmsStatus.SENT,
                    errorMessage = "",
                    sentAtMillis = System.currentTimeMillis(),
                    attempts = sms.attempts + 1
                )
                SmsSendResult.Sent
            }
            is SmsSendResult.Failed -> {
                absenceDao.updateSmsDeliveryState(
                    id = sms.id,
                    status = SmsStatus.FAILED,
                    errorMessage = sendOutcome.reason,
                    sentAtMillis = null,
                    attempts = sms.attempts + 1
                )
                sendOutcome
            }
            is SmsSendResult.Cancelled -> sendOutcome
        }
    }

    @Suppress("DEPRECATION")
    private suspend fun sendRawSms(
        phoneNumber: String,
        message: String,
        smsEntityId: Int,
        languageCode: String = "FR"
    ): SmsSendResult {
        val lang = languageCode.uppercase()
        val smsManager = try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                context.getSystemService(SmsManager::class.java)
            } else {
                SmsManager.getDefault()
            }
        } catch (t: Throwable) {
            val detail = t.message ?: when (lang) {
                "AR" -> "خطأ"
                "EN" -> "error"
                else -> "erreur"
            }
            return SmsSendResult.Failed(
                when (lang) {
                    "AR" -> "خدمة SMS غير متوفرة: $detail"
                    "EN" -> "SMS service unavailable: $detail"
                    else -> "Service SMS indisponible : $detail"
                }
            )
        } ?: return SmsSendResult.Failed(
            when (lang) {
                "AR" -> "لم يتم العثور على خدمة SMS في هذا الجهاز."
                "EN" -> "SMS service not found on this device."
                else -> "Service SMS introuvable sur cet appareil."
            }
        )

        val parts = try {
            smsManager.divideMessage(message)
        } catch (t: Throwable) {
            return SmsSendResult.Failed(
                when (lang) {
                    "AR" -> "تعذّر تقسيم الرسالة: ${t.message}"
                    "EN" -> "Unable to split message: ${t.message}"
                    else -> "Impossible de découper le message : ${t.message}"
                }
            )
        }

        val action = "${context.packageName}.ACTION_SMS_SENT_$smsEntityId"
        val sentPendingFlags = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        } else {
            PendingIntent.FLAG_UPDATE_CURRENT
        }

        val result = withTimeoutOrNull(18_000L) {
            suspendCancellableCoroutine<SmsSendResult> { cont ->
                val receiver = object : BroadcastReceiver() {
                    override fun onReceive(ctx: Context?, intent: Intent?) {
                        runCatching { context.unregisterReceiver(this) }
                        if (!cont.isActive) return
                        when (resultCode) {
                            Activity.RESULT_OK -> cont.resume(SmsSendResult.Sent)
                            SmsManager.RESULT_ERROR_NO_SERVICE -> cont.resume(
                                SmsSendResult.Failed(
                                    when (lang) {
                                        "AR" -> "لا توجد تغطية شبكة هاتف."
                                        "EN" -> "No mobile network service."
                                        else -> "Aucun service réseau mobile."
                                    }
                                )
                            )
                            SmsManager.RESULT_ERROR_RADIO_OFF -> cont.resume(
                                SmsSendResult.Failed(
                                    when (lang) {
                                        "AR" -> "شبكة الهاتف متوقفة (وضع الطيران)."
                                        "EN" -> "Mobile radio is off (airplane mode)."
                                        else -> "Radio mobile désactivée (mode avion)."
                                    }
                                )
                            )
                            SmsManager.RESULT_ERROR_NULL_PDU -> cont.resume(
                                SmsSendResult.Failed(
                                    when (lang) {
                                        "AR" -> "خطأ في حزمة PDU للرسالة."
                                        "EN" -> "SMS PDU error."
                                        else -> "Erreur PDU SMS."
                                    }
                                )
                            )
                            SmsManager.RESULT_ERROR_LIMIT_EXCEEDED -> cont.resume(
                                SmsSendResult.Failed(
                                    when (lang) {
                                        "AR" -> "تم تجاوز الحد الأقصى لإرسال SMS."
                                        "EN" -> "SMS sending limit exceeded."
                                        else -> "Limite d'envoi SMS dépassée."
                                    }
                                )
                            )
                            else -> cont.resume(
                                SmsSendResult.Failed(
                                    when (lang) {
                                        "AR" -> "فشل إرسال الرسالة (رمز النظام $resultCode)."
                                        "EN" -> "SMS failed (OS code $resultCode)."
                                        else -> "Échec d'envoi SMS (code OS $resultCode)."
                                    }
                                )
                            )
                        }
                    }
                }

                try {
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                        context.registerReceiver(receiver, IntentFilter(action), Context.RECEIVER_NOT_EXPORTED)
                    } else {
                        ContextCompat.registerReceiver(
                            context,
                            receiver,
                            IntentFilter(action),
                            ContextCompat.RECEIVER_NOT_EXPORTED
                        )
                    }
                    cont.invokeOnCancellation { runCatching { context.unregisterReceiver(receiver) } }

                    val sentIntent = PendingIntent.getBroadcast(
                        context,
                        smsEntityId,
                        Intent(action).setPackage(context.packageName),
                        sentPendingFlags
                    )
                    if (parts.size > 1) {
                        val sentIntents = ArrayList<PendingIntent>(parts.size)
                        repeat(parts.size) { idx ->
                            sentIntents.add(if (idx == parts.lastIndex) sentIntent else sentIntent)
                        }
                        smsManager.sendMultipartTextMessage(phoneNumber, null, parts, sentIntents, null)
                    } else {
                        smsManager.sendTextMessage(phoneNumber, null, message, sentIntent, null)
                    }
                } catch (se: SecurityException) {
                    runCatching { context.unregisterReceiver(receiver) }
                    if (cont.isActive) cont.resume(
                        SmsSendResult.Failed(
                            when (lang) {
                                "AR" -> "تم رفض إذن SMS: ${se.message}"
                                "EN" -> "SMS permission denied: ${se.message}"
                                else -> "Permission SMS refusée : ${se.message}"
                            }
                        )
                    )
                } catch (t: Throwable) {
                    runCatching { context.unregisterReceiver(receiver) }
                    val detail = t.message ?: t.javaClass.simpleName
                    if (cont.isActive) cont.resume(
                        SmsSendResult.Failed(
                            when (lang) {
                                "AR" -> "خطأ أثناء إرسال SMS: $detail"
                                "EN" -> "Error sending SMS: $detail"
                                else -> "Erreur d'envoi SMS : $detail"
                            }
                        )
                    )
                }
            }
        }
        return result ?: SmsSendResult.Failed(
            when (lang) {
                "AR" -> "انتهت مهلة الشبكة (لم يصل تأكيد الإرسال)."
                "EN" -> "Carrier timeout (no send confirmation received)."
                else -> "Délai d'attente opérateur dépassé (aucune confirmation d'envoi)."
            }
        )
    }

    fun scheduleDelayedDispatch(delayMinutes: Int, uniqueWorkKey: String) {
        val safeDelay = delayMinutes.coerceAtLeast(1).toLong()
        val request = OneTimeWorkRequestBuilder<SmsDispatchWorker>()
            .setInitialDelay(safeDelay, TimeUnit.MINUTES)
            .setInputData(Data.Builder().putString(SmsDispatchWorker.KEY_MODE, "DUE_ONLY").build())
            .build()
        WorkManager.getInstance(context).enqueueUniqueWork(
            uniqueWorkKey,
            ExistingWorkPolicy.REPLACE,
            request
        )
    }
}

class SmsDispatchWorker(
    appContext: Context,
    params: WorkerParameters
) : CoroutineWorker(appContext, params) {

    override suspend fun doWork(): Result {
        val db = AppDatabase.getInstance(applicationContext)
        val dao = db.absenceDao()
        val languageCode = SettingsStore(applicationContext).getFastInitialSettings().language
        val dispatcher = SmsDispatchManager(applicationContext)
        val due = dao.getScheduledDueSms(System.currentTimeMillis())
        for (sms in due) {
            dispatcher.dispatchOneWithVerification(db, sms, languageCode = languageCode)
        }
        return Result.success()
    }

    companion object {
        const val KEY_MODE = "sms_worker_mode"
    }
}
