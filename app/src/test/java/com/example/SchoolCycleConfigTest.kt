package com.example

import com.example.absence.AbsenceAnalytics
import com.example.absence.SchoolCycle
import com.example.absence.SchoolCycleConfig
import com.example.data.local.entity.SchoolClassEntity
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class SchoolCycleConfigTest {

    @Test
    fun `extractLevelCode parses compact and separated Algerian class names`() {
        assertEquals("2AM", SchoolCycleConfig.extractLevelCode("2AM4"))
        assertEquals("3AM", SchoolCycleConfig.extractLevelCode("3AM1"))
        assertEquals("4AM", SchoolCycleConfig.extractLevelCode("4AM2"))
        assertEquals("1AM", SchoolCycleConfig.extractLevelCode("1AM 3"))
        assertEquals("2AM", SchoolCycleConfig.extractLevelCode("2AM-4"))
        assertEquals("5AP", SchoolCycleConfig.extractLevelCode("5AP2"))
        assertEquals("1AP", SchoolCycleConfig.extractLevelCode("1AP 1"))
        assertEquals("1AS", SchoolCycleConfig.extractLevelCode("1AS1"))
        assertEquals("3AS", SchoolCycleConfig.extractLevelCode("3AS 4"))
        assertEquals("2AM", SchoolCycleConfig.extractLevelCode("Groupe 2AM4"))
    }

    @Test
    fun `extractLevelCode parses preschool and Arabic labels`() {
        assertEquals("PS", SchoolCycleConfig.extractLevelCode("PS"))
        assertEquals("PS", SchoolCycleConfig.extractLevelCode("PS1"))
        assertEquals("PS", SchoolCycleConfig.extractLevelCode("Préscolaire"))
        assertEquals("PS", SchoolCycleConfig.extractLevelCode("تحضيري"))
        assertEquals("2AM", SchoolCycleConfig.extractLevelCode("السنة الثانية متوسط"))
        assertEquals("4AP", SchoolCycleConfig.extractLevelCode("السنة الرابعة ابتدائي"))
        assertEquals("3AS", SchoolCycleConfig.extractLevelCode("السنة الثالثة ثانوي"))
    }

    @Test
    fun `levelsForCycle returns exact fixed level counts`() {
        val primaire5 = SchoolCycleConfig.levelsForCycle(SchoolCycle.PRIMAIRE, includePreschool = false)
        assertEquals(listOf("1AP", "2AP", "3AP", "4AP", "5AP"), primaire5.map { it.code })

        val primaire6 = SchoolCycleConfig.levelsForCycle(SchoolCycle.PRIMAIRE, includePreschool = true)
        assertEquals(listOf("PS", "1AP", "2AP", "3AP", "4AP", "5AP"), primaire6.map { it.code })

        val cem = SchoolCycleConfig.levelsForCycle(SchoolCycle.CEM, includePreschool = false)
        assertEquals(listOf("1AM", "2AM", "3AM", "4AM"), cem.map { it.code })

        val lycee = SchoolCycleConfig.levelsForCycle(SchoolCycle.LYCEE, includePreschool = false)
        assertEquals(listOf("1AS", "2AS", "3AS"), lycee.map { it.code })
    }

    @Test
    fun `resolveLevelCode normalizes legacy class where level equals group name`() {
        val legacy2am4 = SchoolClassEntity(id = 1, name = "2AM4", level = "2AM4", teacherName = "", colorHex = 0L)
        assertEquals("2AM", AbsenceAnalytics.resolveLevelCode(legacy2am4))

        val legacy3am1 = SchoolClassEntity(id = 2, name = "3AM1", level = "3AM1", teacherName = "", colorHex = 0L)
        assertEquals("3AM", AbsenceAnalytics.resolveLevelCode(legacy3am1))

        val legacy4am2 = SchoolClassEntity(id = 3, name = "4AM2", level = "", teacherName = "", colorHex = 0L)
        assertEquals("4AM", AbsenceAnalytics.resolveLevelCode(legacy4am2))
    }

    @Test
    fun `detectCycleFromNames infers cycle and preschool accurately`() {
        assertEquals(
            SchoolCycle.PRIMAIRE to true,
            SchoolCycleConfig.detectCycleFromNames(listOf("PS1", "1AP1", "5AP2"))
        )
        assertEquals(
            SchoolCycle.CEM to false,
            SchoolCycleConfig.detectCycleFromNames(listOf("1AM1", "2AM4", "3AM1", "4AM2"))
        )
        assertEquals(
            SchoolCycle.LYCEE to false,
            SchoolCycleConfig.detectCycleFromNames(listOf("1AS1", "2AS3", "3AS2"))
        )
        assertNull(SchoolCycleConfig.detectCycleFromNames(emptyList()))
    }
}
