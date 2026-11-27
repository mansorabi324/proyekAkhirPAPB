package com.example.satuhati.core.common

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.util.Calendar

class PregnancyUtilsTest {

    @Test
    fun calculate_week18_matchesExpectedTrimesterProgressAndRemainingDays() {
        val now = PregnancyUtils.createDateMillis(2026, Calendar.NOVEMBER, 27)
        val startCal = Calendar.getInstance().apply {
            timeInMillis = now
            add(Calendar.DAY_OF_YEAR, -126) // 18 weeks ago
        }

        val info = PregnancyUtils.calculate(
            pregnancyStartDateMillis = startCal.timeInMillis,
            nowMillis = now
        )

        assertEquals(18, info.currentWeek)
        assertEquals(2, info.trimester)
        assertEquals(126, info.daysElapsed)
        assertEquals(154, info.daysRemaining)
        assertEquals(0.45f, info.progress, 0.001f)
    }

    @Test
    fun calculate_trimesterBoundaries_areCorrect() {
        val now = PregnancyUtils.createDateMillis(2026, Calendar.NOVEMBER, 27)

        val startT1 = Calendar.getInstance().apply {
            timeInMillis = now
            add(Calendar.DAY_OF_YEAR, -42) // 6 weeks
        }.timeInMillis
        val infoT1 = PregnancyUtils.calculate(startT1, now)
        assertEquals(6, infoT1.currentWeek)
        assertEquals(1, infoT1.trimester)

        val startT3 = Calendar.getInstance().apply {
            timeInMillis = now
            add(Calendar.DAY_OF_YEAR, -210) // 30 weeks
        }.timeInMillis
        val infoT3 = PregnancyUtils.calculate(startT3, now)
        assertEquals(30, infoT3.currentWeek)
        assertEquals(3, infoT3.trimester)
        assertEquals(70, infoT3.daysRemaining)
    }

    @Test
    fun calculate_todayStartDate_clampsToWeek1AndFullRemainingDays() {
        val now = PregnancyUtils.createDateMillis(2026, Calendar.NOVEMBER, 27)
        val info = PregnancyUtils.calculate(now, now)

        assertEquals(1, info.currentWeek)
        assertEquals(1, info.trimester)
        assertEquals(0, info.daysElapsed)
        assertEquals(280, info.daysRemaining)
        assertTrue(info.dueDateMillis > now)
    }
}
