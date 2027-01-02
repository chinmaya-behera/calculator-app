package com.example.ui.screens

import android.os.SystemClock
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.math.*
import kotlinx.coroutines.delay
import java.util.Calendar
import java.util.Locale
import java.util.TimeZone
import kotlin.math.*

private val dateTools = linkedMapOf(
    "Dates" to listOf("Age", "Date difference", "Add / subtract", "Day finder", "Working days"),
    "Times" to listOf("Time difference", "Time arithmetic", "Work & pay", "Time zones"),
    "Extras" to listOf("Time converter", "Countdown", "Leap year", "Stopwatch", "Timer")
)

@Composable
fun DateScreen(modifier: Modifier = Modifier) {
    var category by rememberSaveable { mutableStateOf("Dates") }
    var tool by rememberSaveable { mutableStateOf("Age") }
    Column(modifier.fillMaxSize().padding(horizontal = 16.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text("Date & Time", style = MaterialTheme.typography.headlineSmall)
        StudyChoices(dateTools.keys.toList(), category) {
            if (it != category) { category = it; tool = dateTools.getValue(it).first() }
        }
        StudyChoices(dateTools.getValue(category), tool) { tool = it }
        key(tool) {
            Column(Modifier.fillMaxWidth().weight(1f).verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)) {
                when (tool) {
                    "Age" -> AgeTool()
                    "Date difference" -> DateDifferenceTool()
                    "Add / subtract" -> DateArithmeticTool()
                    "Day finder" -> DayFinderTool()
                    "Working days" -> WorkingDaysTool()
                    "Time difference" -> TimeDifferenceTool()
                    "Time arithmetic" -> TimeArithmeticTool()
                    "Work & pay" -> WorkPayTool()
                    "Time zones" -> TimeZoneTool()
                    "Time converter" -> TimeConverterTool()
                    "Countdown" -> CountdownTool()
                    "Leap year" -> LeapYearTool()
                    "Stopwatch" -> StopwatchTool()
                    "Timer" -> TimerTool()
                }
            }
        }
    }
}

@Composable
private fun DateText(label: String, value: String, onChange: (String) -> Unit) {
    OutlinedTextField(value, { if (it.length <= 150) onChange(it) }, label = { Text(label) },
        modifier = Modifier.fillMaxWidth(), singleLine = true)
}

@Composable
private fun CivilInput(label: String, value: String, onChange: (String) -> Unit) {
    DateText(label + " (YYYY-MM-DD)", value) { onChange(it.take(10)) }
    TextButton(onClick = { onChange(CivilDate.today().toString()) }) { Text("Set to today") }
}

@Composable
private fun DateAnswer(calculate: () -> Pair<String, String>) {
    runCatching(calculate).fold(
        { (value, note) -> StudyResult("Result", value, note) },
        { StudyResult("Check input", it.message ?: "Enter valid values") }
    )
}

private fun spanText(s: DateSpan) = s.years.toString() + " years, " + s.months + " months, " + s.days + " days"

@Composable
private fun AgeTool() {
    var birth by rememberSaveable { mutableStateOf("2000-05-15") }
    CivilInput("Date of birth", birth) { birth = it }
    DateAnswer {
        val date = CivilDate.parse(birth); val today = CivilDate.today()
        require(date <= today) { "Birth date cannot be in the future" }
        val span = dateSpan(date, today)
        val birthday = nextBirthday(date, today)
        spanText(span) to ("Total days lived: " + span.totalDays + "\nNext birthday: " + birthday +
            " (" + (birthday.epochDay() - today.epochDay()) + " days)")
    }
    Text("For 29 February births, the next birthday is treated as 28 February in non-leap years.",
        style = MaterialTheme.typography.bodySmall)
}

@Composable
private fun DateDifferenceTool() {
    var start by rememberSaveable { mutableStateOf("2024-01-01") }
    var end by rememberSaveable { mutableStateOf(CivilDate.today().toString()) }
    CivilInput("Start date", start) { start = it }
    CivilInput("End date", end) { end = it }
    DateAnswer {
        val a = CivilDate.parse(start); val b = CivilDate.parse(end)
        val s = if (a <= b) dateSpan(a, b) else dateSpan(b, a)
        (s.totalDays.toString() + " days") to (spanText(s) + "\n" + (s.totalDays / 7) +
            " weeks and " + (s.totalDays % 7) + " days. Absolute difference.")
    }
}

@Composable
private fun DateArithmeticTool() {
    var date by rememberSaveable { mutableStateOf(CivilDate.today().toString()) }
    var amount by rememberSaveable { mutableStateOf("90") }
    var operation by rememberSaveable { mutableStateOf("Add") }
    var unit by rememberSaveable { mutableStateOf("Days") }
    CivilInput("Base date", date) { date = it }
    StudyChoices(listOf("Add", "Subtract"), operation) { operation = it }
    StudyChoices(listOf("Days", "Weeks", "Months", "Years"), unit) { unit = it }
    DateText("Amount", amount) { amount = it }
    DateAnswer {
        val n = amount.toIntOrNull()?.takeIf { it in 0..100000 } ?: error("Use a whole number from 0 to 100000")
        val field = when (unit) {
            "Weeks" -> Calendar.WEEK_OF_YEAR
            "Months" -> Calendar.MONTH
            "Years" -> Calendar.YEAR
            else -> Calendar.DAY_OF_MONTH
        }
        val result = CivilDate.parse(date).plus(field, if (operation == "Add") n else -n)
        result.toString() to result.weekdayName()
    }
}

@Composable
private fun DayFinderTool() {
    var date by rememberSaveable { mutableStateOf(CivilDate.today().toString()) }
    CivilInput("Date", date) { date = it }
    DateAnswer {
        val d = CivilDate.parse(date)
        d.weekdayName() to d.toString()
    }
}

@Composable
private fun WorkingDaysTool() {
    var start by rememberSaveable { mutableStateOf(CivilDate.today().toString()) }
    var end by rememberSaveable { mutableStateOf(CivilDate.today().plus(Calendar.DAY_OF_MONTH, 30).toString()) }
    var holidays by rememberSaveable { mutableStateOf("") }
    CivilInput("Start date", start) { start = it }
    CivilInput("End date", end) { end = it }
    DateText("Holidays (YYYY-MM-DD, separated by commas)", holidays) { holidays = it }
    DateAnswer {
        val days = holidays.split(',', ';', ' ').filter { it.isNotBlank() }.map { CivilDate.parse(it) }.toSet()
        val count = workingDays(CivilDate.parse(start), CivilDate.parse(end), days)
        count.toString() + " working days" to "Includes both dates. Saturdays, Sundays and listed holidays are excluded."
    }
}

@Composable
private fun TimeDifferenceTool() {
    var start by rememberSaveable { mutableStateOf("09:00") }
    var end by rememberSaveable { mutableStateOf("17:30") }
    DateText("Start time (HH:mm:ss)", start) { start = it }
    DateText("End time (HH:mm:ss)", end) { end = it }
    DateAnswer {
        val a = parseClock(start); val b = parseClock(end); val diff = clockDifference(a, b)
        formatDuration(diff) to (if (b < a) "Ends the next day. Duration in hours: " + number(diff / 3600.0)
            else "Duration in hours: " + number(diff / 3600.0))
    }
}

@Composable
private fun TimeArithmeticTool() {
    var first by rememberSaveable { mutableStateOf("02:30:00") }
    var second by rememberSaveable { mutableStateOf("01:15:00") }
    var op by rememberSaveable { mutableStateOf("Add") }
    DateText("First duration (hours:mm:ss)", first) { first = it }
    StudyChoices(listOf("Add", "Subtract"), op) { op = it }
    DateText("Second duration (hours:mm:ss)", second) { second = it }
    DateAnswer {
        val a = parseDuration(first); val b = parseDuration(second)
        val total = if (op == "Add") a + b else a - b
        formatDuration(total) to (total.toString() + " seconds")
    }
}

@Composable
private fun WorkPayTool() {
    var start by rememberSaveable { mutableStateOf("09:00") }
    var end by rememberSaveable { mutableStateOf("17:30") }
    var breaks by rememberSaveable { mutableStateOf("30") }
    var rate by rememberSaveable { mutableStateOf("200") }
    DateText("Shift start (HH:mm:ss)", start) { start = it }
    DateText("Shift end (HH:mm:ss)", end) { end = it }
    DateText("Break minutes", breaks) { breaks = it }
    DateText("Hourly rate", rate) { rate = it }
    DateAnswer {
        val a = parseClock(start); val b = parseClock(end)
        val pause = breaks.toLongOrNull()?.takeIf { it in 0..1440 } ?: error("Enter valid break minutes")
        val hourly = rate.toDoubleOrNull()?.takeIf { it.isFinite() && it >= 0 } ?: error("Enter a valid rate")
        val seconds = clockDifference(a, b) - pause * 60
        require(seconds >= 0) { "Break cannot exceed shift length" }
        ("Pay: " + number(seconds / 3600.0 * hourly)) to
            ("Paid time: " + formatDuration(seconds) + if (b < a) " (overnight shift)" else "")
    }
}

private val cities = listOf(
    "New Delhi / Kolkata" to "Asia/Kolkata", "London" to "Europe/London", "New York" to "America/New_York",
    "Los Angeles" to "America/Los_Angeles", "Chicago" to "America/Chicago", "Toronto" to "America/Toronto",
    "Paris" to "Europe/Paris", "Berlin" to "Europe/Berlin", "Dubai" to "Asia/Dubai",
    "Singapore" to "Asia/Singapore", "Tokyo" to "Asia/Tokyo", "Hong Kong" to "Asia/Hong_Kong",
    "Sydney" to "Australia/Sydney", "Auckland" to "Pacific/Auckland", "Johannesburg" to "Africa/Johannesburg",
    "UTC" to "UTC"
)

@Composable
private fun CityPicker(label: String, selected: String, onSelect: (String) -> Unit) {
    var open by remember { mutableStateOf(false) }
    Column {
        Text(label, style = MaterialTheme.typography.labelLarge)
        Box {
            OutlinedButton(onClick = { open = true }) { Text(cities.first { it.second == selected }.first) }
            DropdownMenu(expanded = open, onDismissRequest = { open = false }) {
                cities.forEach { (name, id) ->
                    DropdownMenuItem(text = { Text(name) }, onClick = { onSelect(id); open = false })
                }
            }
        }
    }
}

@Composable
private fun TimeZoneTool() {
    var date by rememberSaveable { mutableStateOf(CivilDate.today().toString()) }
    var time by rememberSaveable { mutableStateOf("09:00") }
    var from by rememberSaveable { mutableStateOf("Asia/Kolkata") }
    var to by rememberSaveable { mutableStateOf("Europe/London") }
    CityPicker("From city", from) { from = it }
    CityPicker("To city", to) { to = it }
    CivilInput("Source date", date) { date = it }
    DateText("Source time (HH:mm:ss)", time) { time = it }
    DateAnswer {
        val instant = zonedInstant(CivilDate.parse(date), parseClock(time), from)
        formatInZone(instant, to) to ("Source: " + formatInZone(instant, from) +
            "\nDaylight-saving rules use the selected date. Repeated local times use the standard-time offset.")
    }
}

@Composable
private fun TimeConverterTool() {
    val units = linkedMapOf("Seconds" to 1.0, "Minutes" to 60.0, "Hours" to 3600.0, "Days" to 86400.0, "Weeks" to 604800.0)
    var input by rememberSaveable { mutableStateOf("1") }
    var from by rememberSaveable { mutableStateOf("Hours") }
    var to by rememberSaveable { mutableStateOf("Minutes") }
    DateText("Amount", input) { input = it }
    Text("From"); StudyChoices(units.keys.toList(), from) { from = it }
    Text("To"); StudyChoices(units.keys.toList(), to) { to = it }
    DateAnswer {
        val n = input.toDoubleOrNull()?.takeIf { it.isFinite() } ?: error("Enter a valid amount")
        val result = n * units.getValue(from) / units.getValue(to)
        require(result.isFinite()) { "Amount is too large" }
        number(result) to to
    }
    Text("Days and weeks use fixed 24-hour days.", style = MaterialTheme.typography.bodySmall)
}

@Composable
private fun LeapYearTool() {
    var year by rememberSaveable { mutableStateOf(CivilDate.today().year.toString()) }
    DateText("Year", year) { year = it }
    DateAnswer {
        val y = year.toIntOrNull()?.takeIf { it in 1..9999 } ?: error("Enter a year from 1 to 9999")
        val leap = y % 4 == 0 && (y % 100 != 0 || y % 400 == 0)
        (if (leap) "Leap year" else "Not a leap year") to (if (leap) "366 days" else "365 days")
    }
}

@Composable
private fun CountdownTool() {
    var date by rememberSaveable { mutableStateOf(CivilDate.today().plus(Calendar.DAY_OF_MONTH, 7).toString()) }
    var time by rememberSaveable { mutableStateOf("12:00") }
    var now by remember { mutableLongStateOf(System.currentTimeMillis()) }
    LaunchedEffect(Unit) { while (true) { now = System.currentTimeMillis(); delay(1000) } }
    CivilInput("Deadline date", date) { date = it }
    DateText("Deadline time (HH:mm:ss, device time)", time) { time = it }
    DateAnswer {
        val target = zonedInstant(CivilDate.parse(date), parseClock(time), TimeZone.getDefault().id)
        val seconds = ((target - now) / 1000).coerceAtLeast(0)
        (if (target <= now) "Deadline reached" else (seconds / 86400).toString() + " days " +
            formatDuration(seconds % 86400)) to "Updates while this screen is open."
    }
}

@Composable
private fun StopwatchTool() = ClockTool(timer = false)

@Composable
private fun TimerTool() = ClockTool(timer = true)

@Composable
private fun ClockTool(timer: Boolean) {
    var duration by rememberSaveable { mutableStateOf("00:05:00") }
    var running by rememberSaveable { mutableStateOf(false) }
    var elapsed by rememberSaveable { mutableLongStateOf(0L) }
    var anchor by rememberSaveable { mutableLongStateOf(0L) }
    val laps = remember { mutableStateListOf<String>() }
    val durationResult = runCatching { parseDuration(duration) * 1000 }
    val limit = if (timer) durationResult.getOrNull() ?: 0L else Long.MAX_VALUE
    LaunchedEffect(running, anchor) {
        while (running) {
            elapsed = (SystemClock.elapsedRealtime() - anchor).coerceAtLeast(0).coerceAtMost(limit)
            if (timer && elapsed >= limit) { running = false; break }
            delay(50)
        }
    }
    if (timer) {
        OutlinedTextField(duration, { duration = it.take(12); elapsed = 0; laps.clear() },
            label = { Text("Duration (hours:mm:ss)") }, enabled = !running,
            singleLine = true, modifier = Modifier.fillMaxWidth())
        if (durationResult.isFailure) Text("Enter a valid duration.", color = MaterialTheme.colorScheme.error)
    }
    val shown = if (timer) (limit - elapsed).coerceAtLeast(0) else elapsed
    val seconds = if (timer) (shown + 999) / 1000 else shown / 1000
    StudyResult(if (timer) "Time remaining" else "Elapsed time",
        formatDuration(seconds) + if (timer) "" else "." + ((shown % 1000) / 10).toString().padStart(2, '0'),
        if (timer && limit > 0 && elapsed >= limit) "Timer finished" else if (running) "Running" else "Paused")
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        Button(enabled = running || !timer || limit > 0, onClick = {
            if (running) {
                elapsed = (SystemClock.elapsedRealtime() - anchor).coerceAtLeast(0).coerceAtMost(limit)
                running = false
            } else {
                if (timer && elapsed >= limit) elapsed = 0
                anchor = SystemClock.elapsedRealtime() - elapsed
                running = true
            }
        }) { Text(if (running) "Pause" else if (elapsed > 0) "Resume" else "Start") }
        OutlinedButton(onClick = { running = false; elapsed = 0; laps.clear() }) { Text("Reset") }
        if (!timer) OutlinedButton(enabled = running, onClick = {
            if (laps.size < 50) laps.add(formatDuration(elapsed / 1000) + "." + ((elapsed % 1000) / 10).toString().padStart(2, '0'))
        }) { Text("Lap") }
    }
    laps.forEachIndexed { index, lap -> Text("Lap " + (index + 1) + " · " + lap) }
    Text("Runs while this tool is open. No background alarm is scheduled.", style = MaterialTheme.typography.bodySmall)
}
