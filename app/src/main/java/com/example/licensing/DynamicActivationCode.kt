package com.example.licensing

import java.util.Calendar
import java.util.TimeZone

/**
 * Calcule et vérifie les codes d'activation dynamiques basés sur la date et l'heure
 * locales de l'appareil au moment exact de la validation :
 *
 * - Application complète (`FULL`)         : `(hh + mm) * JJ² + MM! + aaaa`
 * - Espace Absences (`ABSENCES_ONLY`)     : `(hh + mm) * JJ² + aaaa`
 * - Espace Cantine (`CANTEEN_ONLY`)       : `(hh + mm) + MM! + aaaa`
 *
 * Accepte soit le résultat direct, soit une expression mathématique valide saisie
 * dans la calculatrice donnant exactement ce résultat.
 * Inclut par défaut une tolérance de 1 minute (minute précédente acceptée).
 */
object DynamicActivationCode {
    const val MILLIS_PER_MINUTE = 60_000L
    const val DEFAULT_PREVIOUS_MINUTE_TOLERANCE = 1

    private val TIER_RESOLUTION_ORDER = listOf(
        LicenseTier.FULL,
        LicenseTier.ABSENCES_ONLY,
        LicenseTier.CANTEEN_ONLY
    )

    fun computeForEpochMs(
        epochMs: Long,
        timeZone: TimeZone = TimeZone.getDefault()
    ): Long = computeForEpochMs(
        epochMs = epochMs,
        tier = LicenseTier.FULL,
        timeZone = timeZone
    )

    fun computeForEpochMs(
        epochMs: Long,
        tier: LicenseTier,
        timeZone: TimeZone = TimeZone.getDefault()
    ): Long {
        val calendar = Calendar.getInstance(timeZone).apply {
            timeInMillis = epochMs
        }
        val hour24 = calendar.get(Calendar.HOUR_OF_DAY).toLong()
        val minute = calendar.get(Calendar.MINUTE).toLong()
        val dayOfMonth = calendar.get(Calendar.DAY_OF_MONTH).toLong()
        val month = calendar.get(Calendar.MONTH) + 1
        val year = calendar.get(Calendar.YEAR).toLong()
        val timeSum = hour24 + minute
        return when (tier) {
            LicenseTier.FULL -> {
                val monthFactorial = CalculatorEvaluator.factorial(month)?.longValueExact()
                    ?: error("Invalid month for factorial: $month")
                (timeSum * (dayOfMonth * dayOfMonth)) + monthFactorial + year
            }
            LicenseTier.ABSENCES_ONLY -> {
                (timeSum * (dayOfMonth * dayOfMonth)) + year
            }
            LicenseTier.CANTEEN_ONLY -> {
                val monthFactorial = CalculatorEvaluator.factorial(month)?.longValueExact()
                    ?: error("Invalid month for factorial: $month")
                timeSum + monthFactorial + year
            }
        }
    }

    fun resolveTier(
        rawInput: String,
        nowEpochMs: Long = System.currentTimeMillis(),
        timeZone: TimeZone = TimeZone.getDefault(),
        previousMinuteTolerance: Int = DEFAULT_PREVIOUS_MINUTE_TOLERANCE
    ): LicenseTier? {
        val enteredResult = CalculatorEvaluator.evaluateToExactLongOrNull(rawInput) ?: return null
        val maxOffset = previousMinuteTolerance.coerceAtLeast(0)
        for (minutesBack in 0..maxOffset) {
            val targetEpochMs = nowEpochMs - (minutesBack * MILLIS_PER_MINUTE)
            for (tier in TIER_RESOLUTION_ORDER) {
                if (enteredResult == computeForEpochMs(targetEpochMs, tier, timeZone)) {
                    return tier
                }
            }
        }
        return null
    }

    fun isValid(
        rawInput: String,
        nowEpochMs: Long = System.currentTimeMillis(),
        timeZone: TimeZone = TimeZone.getDefault(),
        previousMinuteTolerance: Int = DEFAULT_PREVIOUS_MINUTE_TOLERANCE
    ): Boolean = resolveTier(
        rawInput = rawInput,
        nowEpochMs = nowEpochMs,
        timeZone = timeZone,
        previousMinuteTolerance = previousMinuteTolerance
    ) != null
}
