package com.example.ui.components

import androidx.compose.material3.LocalTextStyle
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.unit.LayoutDirection

private val PLACEHOLDER_TOKEN_REGEX = Regex("""\{[A-Z0-9_]+\}""")

/**
 * Returns true if [codePoint] belongs to the Arabic Unicode blocks or has
 * right-to-left Arabic strong directionality.
 */
internal fun isArabicCodePoint(codePoint: Int): Boolean {
    if (codePoint in 0x0600..0x06FF ||
        codePoint in 0x0750..0x077F ||
        codePoint in 0x0870..0x08FF ||
        codePoint in 0xFB50..0xFDFF ||
        codePoint in 0xFE70..0xFEFF
    ) {
        return true
    }
    val dir = Character.getDirectionality(codePoint)
    return dir == Character.DIRECTIONALITY_RIGHT_TO_LEFT_ARABIC ||
        dir == Character.DIRECTIONALITY_RIGHT_TO_LEFT
}

/**
 * Returns true if [text] contains any Arabic (or RTL strong) character.
 */
internal fun containsArabicText(text: String): Boolean {
    var index = 0
    while (index < text.length) {
        val cp = text.codePointAt(index)
        if (isArabicCodePoint(cp)) return true
        index += Character.charCount(cp)
    }
    return false
}

/**
 * Determines the first strong directional character in [text], ignoring leading
 * whitespace, digits, punctuation, and template placeholders like `{NOM_ELEVE}`.
 *
 * Returns:
 * - `true` when the first strong character is Arabic/RTL
 * - `false` when the first strong character is Latin/LTR
 * - `null` when no strong directional character is present yet
 */
internal fun firstStrongIsArabic(text: String): Boolean? {
    if (text.isEmpty()) return null
    val cleaned = if ('{' in text) {
        text.replace(PLACEHOLDER_TOKEN_REGEX, " ")
    } else {
        text
    }
    var index = 0
    while (index < cleaned.length) {
        val cp = cleaned.codePointAt(index)
        if (isArabicCodePoint(cp)) return true
        when (Character.getDirectionality(cp)) {
            Character.DIRECTIONALITY_LEFT_TO_RIGHT -> return false
            else -> Unit
        }
        index += Character.charCount(cp)
    }
    return null
}

/**
 * Resolves the explicit [LayoutDirection] for an editable text input based on
 * its content first, then falling back to the app language direction when empty
 * or containing only neutral characters (digits, spaces, punctuation).
 */
fun resolveInputLayoutDirection(
    text: String,
    appIsArabic: Boolean
): LayoutDirection {
    val firstStrongArabic = firstStrongIsArabic(text)
    val useRtl = firstStrongArabic ?: appIsArabic
    return if (useRtl) LayoutDirection.Rtl else LayoutDirection.Ltr
}

/**
 * Resolves the explicit [TextDirection] (`Rtl` or `Ltr`, never `Unspecified`)
 * for an editable text input so cursor start position, BiDi caret movement,
 * selection, copy-paste, and deletion behave accurately in both Arabic and
 * French/English modes.
 */
fun resolveInputTextDirection(
    text: String,
    appIsArabic: Boolean
): TextDirection {
    val firstStrongArabic = firstStrongIsArabic(text)
    val useRtl = firstStrongArabic ?: appIsArabic
    return if (useRtl) TextDirection.Rtl else TextDirection.Ltr
}

/**
 * Returns a [TextStyle] for free-text inputs that dynamically switches between
 * [TextDirection.Rtl] (Arabic) and [TextDirection.Ltr] (French/English) with
 * [TextAlign.Start], keeping all typography and color properties intact.
 */
@Composable
fun bidiInputTextStyle(
    text: String,
    baseStyle: TextStyle = LocalTextStyle.current
): TextStyle {
    val appIsArabic = LocalLayoutDirection.current == LayoutDirection.Rtl
    val direction = resolveInputTextDirection(text, appIsArabic)
    return remember(baseStyle, direction) {
        baseStyle.copy(
            textDirection = direction,
            textAlign = TextAlign.Start
        )
    }
}

/**
 * Returns a [TextStyle] locked to [TextDirection.Ltr] and [TextAlign.Start] for
 * codes, PINs, passwords, phone numbers, IDs, and IP addresses so they never
 * invert visually when the app language is Arabic.
 */
@Composable
fun ltrInputTextStyle(
    baseStyle: TextStyle = LocalTextStyle.current
): TextStyle = remember(baseStyle) {
    baseStyle.copy(
        textDirection = TextDirection.Ltr,
        textAlign = TextAlign.Start
    )
}
