package com.example.ui.components

import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.unit.LayoutDirection
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class BidiTextInputTest {

    @Test
    fun `empty text falls back to app language direction`() {
        assertNull(firstStrongIsArabic(""))
        assertEquals(TextDirection.Rtl, resolveInputTextDirection("", appIsArabic = true))
        assertEquals(LayoutDirection.Rtl, resolveInputLayoutDirection("", appIsArabic = true))
        assertEquals(TextDirection.Ltr, resolveInputTextDirection("", appIsArabic = false))
        assertEquals(LayoutDirection.Ltr, resolveInputLayoutDirection("", appIsArabic = false))
    }

    @Test
    fun `arabic text forces RTL even when app language is French`() {
        val sample = "السلام عليكم"
        assertTrue(containsArabicText(sample))
        assertEquals(true, firstStrongIsArabic(sample))
        assertEquals(TextDirection.Rtl, resolveInputTextDirection(sample, appIsArabic = false))
        assertEquals(LayoutDirection.Rtl, resolveInputLayoutDirection(sample, appIsArabic = false))
    }

    @Test
    fun `french text forces LTR even when app language is Arabic`() {
        val sample = "École Primaire Horizon"
        assertFalse(containsArabicText(sample))
        assertEquals(false, firstStrongIsArabic(sample))
        assertEquals(TextDirection.Ltr, resolveInputTextDirection(sample, appIsArabic = true))
        assertEquals(LayoutDirection.Ltr, resolveInputLayoutDirection(sample, appIsArabic = true))
    }

    @Test
    fun `neutral prefixes like digits spaces and punctuation do not override arabic direction`() {
        val sample = "  123 - أحمد بن علي"
        assertEquals(true, firstStrongIsArabic(sample))
        assertEquals(TextDirection.Rtl, resolveInputTextDirection(sample, appIsArabic = false))
    }

    @Test
    fun `sms template placeholder tokens are skipped when resolving direction`() {
        assertEquals(true, firstStrongIsArabic("{NOM_ELEVE} غائب اليوم"))
        assertEquals(TextDirection.Rtl, resolveInputTextDirection("{NOM_ELEVE} غائب اليوم", appIsArabic = false))

        assertEquals(false, firstStrongIsArabic("{NOM_ELEVE} est absent"))
        assertEquals(TextDirection.Ltr, resolveInputTextDirection("{NOM_ELEVE} est absent", appIsArabic = true))

        assertNull(firstStrongIsArabic("{NOM_ELEVE} {CLASSE}"))
        assertEquals(TextDirection.Rtl, resolveInputTextDirection("{NOM_ELEVE} {CLASSE}", appIsArabic = true))
        assertEquals(TextDirection.Ltr, resolveInputTextDirection("{NOM_ELEVE} {CLASSE}", appIsArabic = false))
    }

    @Test
    fun `mixed text uses first strong directional character`() {
        assertEquals(TextDirection.Rtl, resolveInputTextDirection("أحمد Benali", appIsArabic = false))
        assertEquals(TextDirection.Ltr, resolveInputTextDirection("Benali أحمد", appIsArabic = true))
    }

    @Test
    fun `digits only fall back to app language direction`() {
        assertNull(firstStrongIsArabic("2026-2027"))
        assertEquals(TextDirection.Rtl, resolveInputTextDirection("2026-2027", appIsArabic = true))
        assertEquals(TextDirection.Ltr, resolveInputTextDirection("2026-2027", appIsArabic = false))
    }
}
