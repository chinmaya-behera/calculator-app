package com.example.math

import java.util.Calendar
import java.util.Date
import java.util.GregorianCalendar
import java.util.Locale
import java.util.TimeZone
import kotlin.math.abs

private const val DAY_MS = 86_400_000L
private val utc = TimeZone.getTimeZone("UTC")

data class CivilDate(val year: Int, val month: Int, val day: Int) : Comparable<CivilDate> {
    init {
        require(year in 1..9999 && month in 1..12 && day in 1..31) { "Enter a valid date" }
        calendarFor(year, month, day, utc).timeInMillis
    }
    fun calendar(): GregorianCalendar = calendarFor(year, month, day, utc)
    fun epochDay(): Long = Math.floorDiv(calendar().timeInMillis, DAY_MS)
    override fun compareTo(other: CivilDate) = epochDay().compareTo(other.epochDay())
    override fun toString(): String = String.format(Locale.US, "%04d-%02d-%02d", year, month, day)
    fun plus(field: Int, amount: Int): CivilDate {
        val c = calendar()
        c.add(field, amount)
        require(c.get(Calendar.ERA) == GregorianCalendar.AD && c.get(Calendar.YEAR) in 1..9999) { "Date is outside the supported range" }
        return from(c)
    }
    fun weekday(): Int = calendar().get(Calendar.DAY_OF_WEEK)
    fun weekdayName(): String = java.text.DateFormatSymbols(Locale.getDefault()).weekdays[weekday()]

    companion object {
        fun parse(text: String): CivilDate {
            val m = Regex("""(\d{4})-(\d{2})-(\d{2})""").matchEntire(text.trim())
                ?: error("Use YYYY-MM-DD")
            return try { CivilDate(m.groupValues[1].toInt(), m.groupValues[2].toInt(), m.groupValues[3].toInt()) }
            catch (e: IllegalArgumentException) { throw IllegalArgumentException("Enter a valid date", e) }
        }
        fun from(c: Calendar) = CivilDate(c.get(Calendar.YEAR), c.get(Calendar.MONTH) + 1, c.get(Calendar.DAY_OF_MONTH))
        fun today() = from(Calendar.getInstance())
    }
}

private fun calendarFor(year: Int, month: Int, day: Int, zone: TimeZone): GregorianCalendar =
    GregorianCalendar(zone, Locale.US).apply {
        gregorianChange = Date(Long.MIN_VALUE)
        isLenient = false
        clear()
        set(year, month - 1, day, 0, 0, 0)
        set(Calendar.MILLISECOND, 0)
    }

data class DateSpan(val years: Int, val months: Int, val days: Long, val totalDays: Long)
fun dateSpan(start: CivilDate, end: CivilDate): DateSpan {
    require(start <= end) { "End date must be on or after start date" }
    var years = end.year - start.year
    if (start.plus(Calendar.YEAR, years) > end) years--
    val yearAnchor = start.plus(Calendar.YEAR, years)
    var months = (end.year - yearAnchor.year) * 12 + end.month - yearAnchor.month
    if (yearAnchor.plus(Calendar.MONTH, months) > end) months--
    val anchor = yearAnchor.plus(Calendar.MONTH, months)
    return DateSpan(years, months, end.epochDay() - anchor.epochDay(), end.epochDay() - start.epochDay())
}

fun nextBirthday(birth: CivilDate, today: CivilDate): CivilDate {
    require(birth <= today) { "Birth date cannot be in the future" }
    var years = today.year - birth.year
    var next = birth.plus(Calendar.YEAR, years)
    if (next < today) { years++; next = birth.plus(Calendar.YEAR, years) }
    return next
}

fun workingDays(start: CivilDate, end: CivilDate, holidays: Set<CivilDate>): Long {
    require(start <= end) { "End date must be on or after start date" }
    val count = end.epochDay() - start.epochDay() + 1
    val weeks = count / 7
    var result = weeks * 5
    for (i in 0 until (count % 7).toInt()) {
        val weekday = start.plus(Calendar.DAY_OF_MONTH, i).weekday()
        if (weekday != Calendar.SATURDAY && weekday != Calendar.SUNDAY) result++
    }
    // The remaining days start after the complete weeks, at the same weekday as start.
    result -= holidays.count { it in start..end && it.weekday() != Calendar.SATURDAY && it.weekday() != Calendar.SUNDAY }
    return result
}

fun parseClock(text: String): Long {
    val m = Regex("""(\d{1,2}):(\d{2})(?::(\d{2}))?""").matchEntire(text.trim())
        ?: error("Use HH:mm or HH:mm:ss (24-hour time)")
    val h = m.groupValues[1].toInt(); val min = m.groupValues[2].toInt()
    val sec = m.groupValues[3].ifEmpty { "0" }.toInt()
    require(h in 0..23 && min in 0..59 && sec in 0..59) { "Enter a valid time" }
    return h * 3600L + min * 60 + sec
}

fun parseDuration(text: String): Long {
    val m = Regex("""(\d{1,6}):(\d{2})(?::(\d{2}))?""").matchEntire(text.trim())
        ?: error("Use hours:mm or hours:mm:ss")
    val h = m.groupValues[1].toLong(); val min = m.groupValues[2].toLong()
    val sec = m.groupValues[3].ifEmpty { "0" }.toLong()
    require(min < 60 && sec < 60) { "Minutes and seconds must be below 60" }
    return h * 3600 + min * 60 + sec
}

fun formatDuration(seconds: Long): String {
    val n = abs(seconds)
    return (if (seconds < 0) "-" else "") + String.format(Locale.US, "%02d:%02d:%02d", n / 3600, n / 60 % 60, n % 60)
}

fun clockDifference(start: Long, end: Long): Long = (end - start + 86400) % 86400

fun zonedInstant(date: CivilDate, clock: Long, zoneId: String): Long {
    require(clock in 0..86399 && (zoneId == TimeZone.getDefault().id || zoneId in TimeZone.getAvailableIDs())) { "Invalid time zone or time" }
    val zone = if (zoneId == TimeZone.getDefault().id) TimeZone.getDefault() else TimeZone.getTimeZone(zoneId)
    val c = calendarFor(date.year, date.month, date.day, zone)
    c.set(Calendar.HOUR_OF_DAY, (clock / 3600).toInt())
    c.set(Calendar.MINUTE, (clock / 60 % 60).toInt())
    c.set(Calendar.SECOND, (clock % 60).toInt())
    return try { c.timeInMillis } catch (e: IllegalArgumentException) {
        throw IllegalArgumentException("This local time does not exist due to a clock change", e)
    }
}

fun formatInZone(instant: Long, zoneId: String): String {
    val format = java.text.SimpleDateFormat("yyyy-MM-dd EEE HH:mm:ss z", Locale.getDefault())
    format.timeZone = TimeZone.getTimeZone(zoneId)
    return format.format(Date(instant))
}
