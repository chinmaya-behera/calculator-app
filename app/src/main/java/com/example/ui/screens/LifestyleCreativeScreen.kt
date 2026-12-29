package com.example.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import java.util.Locale
import kotlin.math.roundToInt

private enum class LifestyleTool(val title: String, val description: String) {
    FITNESS("Fitness", "Calculate workout volume, pace and estimated lifting strength."),
    SPORTS("Sports", "Plan race splits and calculate team points and win rates."),
    MEASUREMENTS("Personal Measurements", "Calculate body mass index and waist-to-height ratio.")
}

@Composable
fun LifestyleCreativeScreen() {
    var selected by remember { mutableStateOf<LifestyleTool?>(null) }
    if (selected == null) {
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp),
            contentPadding = PaddingValues(top = 10.dp, bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            item {
                Text("Lifestyle & Creative", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
                Text("Helpful calculators for fitness, sports and personal measurements.", color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            items(LifestyleTool.values().size) { index ->
                val tool = LifestyleTool.values()[index]
                Surface(
                    modifier = Modifier.fillMaxWidth().clickable { selected = tool },
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f)
                ) {
                    Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        Column(Modifier.weight(1f)) {
                            Text(tool.title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                            Text(tool.description, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        Icon(Icons.Default.ChevronRight, "Open ${tool.title}")
                    }
                }
            }
        }
    } else {
        Column(Modifier.fillMaxSize().padding(horizontal = 16.dp, vertical = 8.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = { selected = null }) { Icon(Icons.Default.ArrowBack, "Back to Lifestyle & Creative") }
                Text(selected!!.title, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
            }
            Column(Modifier.weight(1f).padding(top = 8.dp).verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                when (selected!!) {
                    LifestyleTool.FITNESS -> FitnessTools()
                    LifestyleTool.SPORTS -> SportsTools()
                    LifestyleTool.MEASUREMENTS -> MeasurementTools()
                }
            }
        }
    }
}

@Composable
private fun LifestyleField(label: String, value: String, wholeNumber: Boolean = false, onValueChange: (String) -> Unit) {
    OutlinedTextField(
        value = value,
        onValueChange = { input -> onValueChange(input.filter { it.isDigit() || (!wholeNumber && (it == '.' || it == '-')) }) },
        label = { Text(label) },
        modifier = Modifier.fillMaxWidth(),
        singleLine = true,
        keyboardOptions = KeyboardOptions(keyboardType = if (wholeNumber) KeyboardType.Number else KeyboardType.Decimal)
    )
}

@Composable
private fun LifestyleChoices(items: List<String>, selected: String, onSelected: (String) -> Unit) {
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        items.forEach { item -> FilterChip(selected == item, { onSelected(item) }, label = { Text(item) }) }
    }
}

@Composable
private fun LifestyleResult(title: String, value: String, detail: String = "") {
    ElevatedCard(Modifier.fillMaxWidth()) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(5.dp)) {
            Text(title, style = MaterialTheme.typography.labelLarge)
            Text(value, style = MaterialTheme.typography.headlineSmall, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
            if (detail.isNotBlank()) Text(detail, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

@Composable
private fun FitnessTools() {
    var mode by remember { mutableStateOf("Workout Volume") }
    var weight by remember { mutableStateOf("60") }; var reps by remember { mutableStateOf("10") }; var sets by remember { mutableStateOf("4") }
    var distance by remember { mutableStateOf("5") }; var minutes by remember { mutableStateOf("30") }
    LifestyleChoices(listOf("Workout Volume", "Pace", "Lift Strength"), mode) { mode = it }
    when (mode) {
        "Workout Volume" -> {
            LifestyleField("Weight per repetition (kg)", weight) { weight = it }
            LifestyleField("Repetitions per set", reps, wholeNumber = true) { reps = it }
            LifestyleField("Number of sets", sets, wholeNumber = true) { sets = it }
            val volume = (weight.toDoubleOrNull() ?: 0.0) * (reps.toIntOrNull() ?: 0) * (sets.toIntOrNull() ?: 0)
            LifestyleResult("Workout volume", "${"%.1f".format(Locale.US, volume)} kg", "Total load across the entered sets and repetitions.")
        }
        "Pace" -> {
            LifestyleField("Distance (km)", distance) { distance = it }; LifestyleField("Time (minutes)", minutes) { minutes = it }
            val km = distance.toDoubleOrNull() ?: 0.0; val time = minutes.toDoubleOrNull() ?: 0.0
            val pace = if (km > 0) time / km else 0.0
            LifestyleResult("Average pace", if (km > 0) "${(pace * 60).roundToInt() / 60}:${"%02d".format(Locale.US, (pace * 60).roundToInt() % 60)} min/km" else "Enter a distance", "Average speed ${if (time > 0) "%.2f".format(Locale.US, km / (time / 60)) else "0.00"} km/h.")
        }
        else -> {
            LifestyleField("Weight lifted (kg)", weight) { weight = it }; LifestyleField("Repetitions completed", reps, wholeNumber = true) { reps = it }
            val load = weight.toDoubleOrNull() ?: 0.0; val count = reps.toIntOrNull() ?: 0
            LifestyleResult("Estimated one-rep maximum", "${"%.1f".format(Locale.US, load * (1 + count / 30.0))} kg", "Epley estimate based on the entered load and repetitions. It is an estimate, not a tested lift.")
        }
    }
}

@Composable
private fun SportsTools() {
    var mode by remember { mutableStateOf("Race Splits") }
    LifestyleChoices(listOf("Race Splits", "Team Points"), mode) { mode = it }
    if (mode == "Race Splits") {
        var distance by remember { mutableStateOf("10") }; var duration by remember { mutableStateOf("50") }; var splits by remember { mutableStateOf("5") }
        LifestyleField("Race distance (km)", distance) { distance = it }; LifestyleField("Target time (minutes)", duration) { duration = it }
        LifestyleField("Number of equal splits", splits, wholeNumber = true) { splits = it }
        val km = distance.toDoubleOrNull() ?: 0.0; val time = duration.toDoubleOrNull() ?: 0.0; val count = splits.toIntOrNull() ?: 0
        val splitKm = if (count > 0) km / count else 0.0; val splitMinutes = if (count > 0) time / count else 0.0
        LifestyleResult("Each split", if (count > 0) "${"%.2f".format(Locale.US, splitKm)} km" else "Enter a split count", "Target ${"%d:%02d".format(Locale.US, splitMinutes.toInt(), (splitMinutes * 60).roundToInt() % 60)} per split • Overall pace ${if (km > 0) "%.2f".format(Locale.US, time / km) else "0.00"} min/km.")
    } else {
        var wins by remember { mutableStateOf("8") }; var draws by remember { mutableStateOf("2") }; var losses by remember { mutableStateOf("3") }
        LifestyleField("Wins", wins, wholeNumber = true) { wins = it }; LifestyleField("Draws", draws, wholeNumber = true) { draws = it }; LifestyleField("Losses", losses, wholeNumber = true) { losses = it }
        val w = (wins.toIntOrNull() ?: 0).coerceAtLeast(0); val d = (draws.toIntOrNull() ?: 0).coerceAtLeast(0); val l = (losses.toIntOrNull() ?: 0).coerceAtLeast(0); val games = w + d + l
        LifestyleResult("Team points", "${w * 3 + d}", "Based on 3 points per win and 1 per draw.")
        LifestyleResult("Win rate", "${if (games > 0) "%.1f".format(Locale.US, 100.0 * w / games) else "0.0"}%", "$games games total.")
    }
}

@Composable
private fun MeasurementTools() {
    var weight by remember { mutableStateOf("70") }; var height by remember { mutableStateOf("170") }; var waist by remember { mutableStateOf("80") }
    LifestyleField("Weight (kg)", weight) { weight = it }; LifestyleField("Height (cm)", height) { height = it }; LifestyleField("Waist circumference (cm)", waist) { waist = it }
    val kg = weight.toDoubleOrNull() ?: 0.0; val cm = height.toDoubleOrNull() ?: 0.0; val waistCm = waist.toDoubleOrNull() ?: 0.0
    val bmi = if (cm > 0) kg / (cm / 100).let { it * it } else 0.0
    val category = when { bmi <= 0 -> "Enter valid measurements"; bmi < 18.5 -> "Below the standard adult range"; bmi < 25 -> "Within the standard adult range"; bmi < 30 -> "Above the standard adult range"; else -> "High BMI range" }
    val ratio = if (cm > 0) waistCm / cm else 0.0
    LifestyleResult("Body mass index", if (bmi > 0) "${"%.1f".format(Locale.US, bmi)} kg/m²" else "Enter a valid height", category)
    LifestyleResult("Waist-to-height ratio", if (cm > 0) "${"%.2f".format(Locale.US, ratio)}" else "Enter a valid height", "Waist circumference ÷ height. This is a general screening measure.")
    Text("These measurements are estimates and do not diagnose a health condition.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
}
