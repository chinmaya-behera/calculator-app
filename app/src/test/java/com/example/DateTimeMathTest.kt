package com.example

import com.example.math.*
import java.util.Calendar
import org.junit.Assert.*
import org.junit.Test

class DateTimeMathTest {
    @Test fun datesHandleLeapYearsAndMonthEnds() {
        val leap = CivilDate.parse("2024-02-29")
        assertEquals("2025-02-28", leap.plus(Calendar.YEAR, 1).toString())
        assertEquals("2025-02-28", nextBirthday(leap, CivilDate.parse("2025-02-01")).toString())
        assertEquals(2L, dateSpan(CivilDate.parse("2024-02-28"), CivilDate.parse("2024-03-01")).totalDays)
        assertEquals("Monday", CivilDate.parse("2024-01-01").weekdayName())
    }

    @Test fun workingDaysExcludeHolidaysAndWeekends() {
        val start = CivilDate.parse("2024-01-01")
        val end = CivilDate.parse("2024-01-14")
        assertEquals(9L, workingDays(start, end, setOf(CivilDate.parse("2024-01-02"), CivilDate.parse("2024-01-06"))))
    }

    @Test fun clockAndZoneCalculations() {
        assertEquals(7200L, clockDifference(parseClock("23:00"), parseClock("01:00")))
        assertEquals("26:30:00", formatDuration(parseDuration("26:30")))
        val instant = zonedInstant(CivilDate.parse("2024-01-01"), parseClock("12:00"), "UTC")
        assertTrue(formatInZone(instant, "Asia/Kolkata").contains("17:30:00"))
    }
}
