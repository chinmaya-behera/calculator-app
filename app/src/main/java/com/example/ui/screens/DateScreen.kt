package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import java.util.concurrent.TimeUnit

enum class DateTab(val title: String) {
    AGE("Age"),
    DIFFERENCE("Date Diff"),
    ADD_SUB("Add / Subtract")
}

@Composable
fun DateScreen(
    modifier: Modifier = Modifier
) {
    var activeTab by remember { mutableStateOf(DateTab.AGE) }
    val scrollState = rememberScrollState()

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp, vertical = 6.dp)
    ) {
        // Tab selector
        Surface(
            shape = RoundedCornerShape(16.dp),
            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(4.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                DateTab.values().forEach { tab ->
                    val isSelected = tab == activeTab
                    Surface(
                        modifier = Modifier
                            .weight(1f)
                            .testTag("date_tab_${tab.name.lowercase()}")
                            .clickable { activeTab = tab },
                        shape = RoundedCornerShape(12.dp),
                        color = if (isSelected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.0f)
                    ) {
                        Text(
                            text = tab.title,
                            fontSize = 12.sp,
                            fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal,
                            color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.padding(vertical = 8.dp)
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .verticalScroll(scrollState),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            when (activeTab) {
                DateTab.AGE -> AgeCalculatorView()
                DateTab.DIFFERENCE -> DateDiffCalculatorView()
                DateTab.ADD_SUB -> DateAddSubtractView()
            }
        }
    }
}

@Composable
fun AgeCalculatorView() {
    var birthYear by remember { mutableStateOf("2000") }
    var birthMonth by remember { mutableStateOf("5") }
    var birthDay by remember { mutableStateOf("15") }

    val calNow = Calendar.getInstance()
    val y = birthYear.toIntOrNull() ?: 2000
    val m = (birthMonth.toIntOrNull() ?: 1).coerceIn(1, 12)
    val d = (birthDay.toIntOrNull() ?: 1).coerceIn(1, 31)

    val calBirth = Calendar.getInstance().apply {
        set(Calendar.YEAR, y)
        set(Calendar.MONTH, m - 1)
        set(Calendar.DAY_OF_MONTH, d)
        set(Calendar.HOUR_OF_DAY, 0)
        set(Calendar.MINUTE, 0)
        set(Calendar.SECOND, 0)
    }

    var ageYears = calNow.get(Calendar.YEAR) - calBirth.get(Calendar.YEAR)
    var ageMonths = calNow.get(Calendar.MONTH) - calBirth.get(Calendar.MONTH)
    var ageDays = calNow.get(Calendar.DAY_OF_MONTH) - calBirth.get(Calendar.DAY_OF_MONTH)

    if (ageDays < 0) {
        ageMonths--
        val prevMonth = Calendar.getInstance().apply {
            time = calNow.time
            add(Calendar.MONTH, -1)
        }
        ageDays += prevMonth.getActualMaximum(Calendar.DAY_OF_MONTH)
    }
    if (ageMonths < 0) {
        ageYears--
        ageMonths += 12
    }

    val totalDays = TimeUnit.MILLISECONDS.toDays(
        kotlin.math.max(0, calNow.timeInMillis - calBirth.timeInMillis)
    )

    // Next Birthday calculation
    val nextBday = Calendar.getInstance().apply {
        set(Calendar.YEAR, calNow.get(Calendar.YEAR))
        set(Calendar.MONTH, m - 1)
        set(Calendar.DAY_OF_MONTH, d)
        if (before(calNow)) {
            add(Calendar.YEAR, 1)
        }
    }
    val daysUntilNextBday = TimeUnit.MILLISECONDS.toDays(nextBday.timeInMillis - calNow.timeInMillis)

    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
        Text("Enter Date of Birth", style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.onSurface)

        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedTextField(
                value = birthDay,
                onValueChange = { birthDay = it.filter { c -> c.isDigit() }.take(2) },
                label = { Text("Day") },
                singleLine = true,
                modifier = Modifier.weight(1f).testTag("birth_day_input"),
                shape = RoundedCornerShape(14.dp)
            )
            OutlinedTextField(
                value = birthMonth,
                onValueChange = { birthMonth = it.filter { c -> c.isDigit() }.take(2) },
                label = { Text("Month") },
                singleLine = true,
                modifier = Modifier.weight(1f).testTag("birth_month_input"),
                shape = RoundedCornerShape(14.dp)
            )
            OutlinedTextField(
                value = birthYear,
                onValueChange = { birthYear = it.filter { c -> c.isDigit() }.take(4) },
                label = { Text("Year") },
                singleLine = true,
                modifier = Modifier.weight(1.5f).testTag("birth_year_input"),
                shape = RoundedCornerShape(14.dp)
            )
        }

        // Summary Card
        Surface(
            shape = RoundedCornerShape(18.dp),
            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)),
            modifier = Modifier.fillMaxWidth().testTag("age_summary_card")
        ) {
            Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text("Exact Age", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Text(
                    text = "$ageYears Years, $ageMonths Months, $ageDays Days",
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )

                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f))

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Column {
                        Text("Total Lived", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text("$totalDays Days", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.onSurface)
                    }
                    Column(horizontalAlignment = Alignment.End) {
                        Text("Next Birthday", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text("In $daysUntilNextBday Days", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.tertiary)
                    }
                }
            }
        }
    }
}

@Composable
fun DateDiffCalculatorView() {
    var startDay by remember { mutableStateOf("1") }
    var startMonth by remember { mutableStateOf("1") }
    var startYear by remember { mutableStateOf("2024") }

    var endDay by remember { mutableStateOf("31") }
    var endMonth by remember { mutableStateOf("12") }
    var endYear by remember { mutableStateOf("2024") }

    val calStart = Calendar.getInstance().apply {
        set(startYear.toIntOrNull() ?: 2024, (startMonth.toIntOrNull() ?: 1) - 1, startDay.toIntOrNull() ?: 1, 0, 0, 0)
    }
    val calEnd = Calendar.getInstance().apply {
        set(endYear.toIntOrNull() ?: 2024, (endMonth.toIntOrNull() ?: 1) - 1, endDay.toIntOrNull() ?: 1, 0, 0, 0)
    }

    val diffMs = kotlin.math.abs(calEnd.timeInMillis - calStart.timeInMillis)
    val diffDays = TimeUnit.MILLISECONDS.toDays(diffMs)
    val diffWeeks = diffDays / 7
    val remainingDays = diffDays % 7

    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
        Text("Start Date (D / M / Y)", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedTextField(value = startDay, onValueChange = { startDay = it.take(2) }, label = { Text("Day") }, modifier = Modifier.weight(1f), shape = RoundedCornerShape(14.dp))
            OutlinedTextField(value = startMonth, onValueChange = { startMonth = it.take(2) }, label = { Text("Month") }, modifier = Modifier.weight(1f), shape = RoundedCornerShape(14.dp))
            OutlinedTextField(value = startYear, onValueChange = { startYear = it.take(4) }, label = { Text("Year") }, modifier = Modifier.weight(1.5f), shape = RoundedCornerShape(14.dp))
        }

        Text("End Date (D / M / Y)", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedTextField(value = endDay, onValueChange = { endDay = it.take(2) }, label = { Text("Day") }, modifier = Modifier.weight(1f), shape = RoundedCornerShape(14.dp))
            OutlinedTextField(value = endMonth, onValueChange = { endMonth = it.take(2) }, label = { Text("Month") }, modifier = Modifier.weight(1f), shape = RoundedCornerShape(14.dp))
            OutlinedTextField(value = endYear, onValueChange = { endYear = it.take(4) }, label = { Text("Year") }, modifier = Modifier.weight(1.5f), shape = RoundedCornerShape(14.dp))
        }

        Surface(
            shape = RoundedCornerShape(18.dp),
            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)),
            modifier = Modifier.fillMaxWidth().testTag("date_diff_card")
        ) {
            Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("Difference", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Text("$diffDays Total Days", fontSize = 28.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                Text("$diffWeeks Weeks and $remainingDays Days", style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.onSurface)
            }
        }
    }
}

@Composable
fun DateAddSubtractView() {
    var isAdd by remember { mutableStateOf(true) }
    var daysCount by remember { mutableStateOf("30") }

    val cal = Calendar.getInstance()
    val count = daysCount.toIntOrNull() ?: 0
    val targetCal = Calendar.getInstance().apply {
        time = cal.time
        add(Calendar.DAY_OF_YEAR, if (isAdd) count else -count)
    }

    val sdf = SimpleDateFormat("EEEE, MMMM d, yyyy", Locale.getDefault())

    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            FilterChip(
                selected = isAdd,
                onClick = { isAdd = true },
                label = { Text("Add Days (+)") },
                modifier = Modifier.weight(1f),
                colors = FilterChipDefaults.filterChipColors(
                    selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                    selectedLabelColor = MaterialTheme.colorScheme.primary
                )
            )
            FilterChip(
                selected = !isAdd,
                onClick = { isAdd = false },
                label = { Text("Subtract Days (-)") },
                modifier = Modifier.weight(1f),
                colors = FilterChipDefaults.filterChipColors(
                    selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                    selectedLabelColor = MaterialTheme.colorScheme.primary
                )
            )
        }

        OutlinedTextField(
            value = daysCount,
            onValueChange = { daysCount = it.filter { c -> c.isDigit() } },
            label = { Text("Number of Days") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth().testTag("add_sub_days_input"),
            shape = RoundedCornerShape(14.dp)
        )

        Surface(
            shape = RoundedCornerShape(18.dp),
            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)),
            modifier = Modifier.fillMaxWidth().testTag("add_sub_result_card")
        ) {
            Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = if (isAdd) "Date in $count Days" else "Date $count Days Ago",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = sdf.format(targetCal.time),
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
            }
        }
    }
}
