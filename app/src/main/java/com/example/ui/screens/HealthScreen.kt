package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.text.DecimalFormat
import java.text.DecimalFormatSymbols
import java.util.Locale

enum class HealthTab(val title: String) {
    BMI("BMI & Ideal Weight"),
    BMR("BMR & Calories")
}

@Composable
fun HealthScreen(
    modifier: Modifier = Modifier
) {
    var activeTab by remember { mutableStateOf(HealthTab.BMI) }
    val scrollState = rememberScrollState()

    val symbols = DecimalFormatSymbols(Locale.US).apply { groupingSeparator = ',' }
    val df = DecimalFormat("#,##0.0", symbols)

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp, vertical = 6.dp)
    ) {
        // Tab row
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
                HealthTab.values().forEach { tab ->
                    val isSelected = tab == activeTab
                    Surface(
                        modifier = Modifier
                            .weight(1f)
                            .testTag("health_tab_${tab.name.lowercase()}")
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
                HealthTab.BMI -> BmiCalculatorView(df)
                HealthTab.BMR -> BmrCalculatorView(df)
            }
        }
    }
}

@Composable
fun BmiCalculatorView(df: DecimalFormat) {
    var isMetric by remember { mutableStateOf(true) }
    var heightCm by remember { mutableStateOf("175") }
    var weightKg by remember { mutableStateOf("70") }

    var heightFt by remember { mutableStateOf("5") }
    var heightIn by remember { mutableStateOf("9") }
    var weightLbs by remember { mutableStateOf("154") }

    val heightMeters = if (isMetric) {
        (heightCm.toDoubleOrNull() ?: 175.0) / 100.0
    } else {
        val totalInches = (heightFt.toDoubleOrNull() ?: 5.0) * 12.0 + (heightIn.toDoubleOrNull() ?: 9.0)
        totalInches * 0.0254
    }

    val weightInKg = if (isMetric) {
        weightKg.toDoubleOrNull() ?: 70.0
    } else {
        (weightLbs.toDoubleOrNull() ?: 154.0) * 0.453592
    }

    val bmi = if (heightMeters > 0) weightInKg / (heightMeters * heightMeters) else 0.0

    val (categoryText, categoryColor) = when {
        bmi < 18.5 -> "Underweight" to Color(0xFF5E9CD4)
        bmi < 25.0 -> "Normal Weight" to Color(0xFF4DB697)
        bmi < 30.0 -> "Overweight" to Color(0xFFDCA442)
        else -> "Obese" to Color(0xFFE26D5C)
    }

    // Ideal weight range for height (BMI 18.5 to 24.9)
    val minHealthyKg = 18.5 * heightMeters * heightMeters
    val maxHealthyKg = 24.9 * heightMeters * heightMeters

    val minHealthyDisp = if (isMetric) "${df.format(minHealthyKg)} kg" else "${df.format(minHealthyKg * 2.20462)} lbs"
    val maxHealthyDisp = if (isMetric) "${df.format(maxHealthyKg)} kg" else "${df.format(maxHealthyKg * 2.20462)} lbs"

    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
        // Unit system toggle
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            FilterChip(
                selected = isMetric,
                onClick = { isMetric = true },
                label = { Text("Metric (cm, kg)") },
                modifier = Modifier.weight(1f),
                colors = FilterChipDefaults.filterChipColors(
                    selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                    selectedLabelColor = MaterialTheme.colorScheme.primary
                )
            )
            FilterChip(
                selected = !isMetric,
                onClick = { isMetric = false },
                label = { Text("Imperial (ft/in, lbs)") },
                modifier = Modifier.weight(1f),
                colors = FilterChipDefaults.filterChipColors(
                    selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                    selectedLabelColor = MaterialTheme.colorScheme.primary
                )
            )
        }

        if (isMetric) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = heightCm,
                    onValueChange = { heightCm = it.filter { c -> c.isDigit() } },
                    label = { Text("Height (cm)") },
                    singleLine = true,
                    modifier = Modifier.weight(1f).testTag("height_cm_input"),
                    shape = RoundedCornerShape(14.dp)
                )
                OutlinedTextField(
                    value = weightKg,
                    onValueChange = { weightKg = it.filter { c -> c.isDigit() || c == '.' } },
                    label = { Text("Weight (kg)") },
                    singleLine = true,
                    modifier = Modifier.weight(1f).testTag("weight_kg_input"),
                    shape = RoundedCornerShape(14.dp)
                )
            }
        } else {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = heightFt,
                    onValueChange = { heightFt = it.filter { c -> c.isDigit() } },
                    label = { Text("Height (ft)") },
                    singleLine = true,
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(14.dp)
                )
                OutlinedTextField(
                    value = heightIn,
                    onValueChange = { heightIn = it.filter { c -> c.isDigit() } },
                    label = { Text("Inches") },
                    singleLine = true,
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(14.dp)
                )
                OutlinedTextField(
                    value = weightLbs,
                    onValueChange = { weightLbs = it.filter { c -> c.isDigit() || c == '.' } },
                    label = { Text("Weight (lbs)") },
                    singleLine = true,
                    modifier = Modifier.weight(1.2f),
                    shape = RoundedCornerShape(14.dp)
                )
            }
        }

        // Summary Card
        Surface(
            shape = RoundedCornerShape(18.dp),
            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)),
            modifier = Modifier.fillMaxWidth().testTag("bmi_summary_card")
        ) {
            Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Column {
                        Text("Body Mass Index (BMI)", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text(
                            text = df.format(bmi),
                            fontSize = 36.sp,
                            fontWeight = FontWeight.Bold,
                            color = categoryColor
                        )
                    }
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = categoryColor.copy(alpha = 0.15f),
                        border = BorderStroke(1.dp, categoryColor.copy(alpha = 0.5f))
                    ) {
                        Text(
                            text = categoryText,
                            color = categoryColor,
                            fontWeight = FontWeight.Bold,
                            style = MaterialTheme.typography.bodyMedium,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                        )
                    }
                }

                // Spectrum color bar
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(8.dp)
                        .clip(RoundedCornerShape(4.dp))
                ) {
                    Box(modifier = Modifier.weight(1.85f).fillMaxHeight().background(Color(0xFF5E9CD4)))
                    Box(modifier = Modifier.weight(2.49f - 1.85f).fillMaxHeight().background(Color(0xFF4DB697)))
                    Box(modifier = Modifier.weight(2.99f - 2.49f).fillMaxHeight().background(Color(0xFFDCA442)))
                    Box(modifier = Modifier.weight(1.5f).fillMaxHeight().background(Color(0xFFE26D5C)))
                }

                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f))

                Text(
                    text = "Healthy weight range for your height: $minHealthyDisp - $maxHealthyDisp",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
fun BmrCalculatorView(df: DecimalFormat) {
    var isMale by remember { mutableStateOf(true) }
    var age by remember { mutableStateOf("28") }
    var heightCm by remember { mutableStateOf("175") }
    var weightKg by remember { mutableStateOf("70") }
    var activityFactor by remember { mutableStateOf(1.375) } // Light exercise

    val a = age.toDoubleOrNull() ?: 28.0
    val h = heightCm.toDoubleOrNull() ?: 175.0
    val w = weightKg.toDoubleOrNull() ?: 70.0

    // Mifflin-St Jeor formula
    // Male: 10*W + 6.25*H - 5*A + 5
    // Female: 10*W + 6.25*H - 5*A - 161
    val bmr = if (isMale) {
        10.0 * w + 6.25 * h - 5.0 * a + 5.0
    } else {
        10.0 * w + 6.25 * h - 5.0 * a - 161.0
    }

    val dailyCalories = bmr * activityFactor

    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            FilterChip(
                selected = isMale,
                onClick = { isMale = true },
                label = { Text("Male") },
                modifier = Modifier.weight(1f),
                colors = FilterChipDefaults.filterChipColors(
                    selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                    selectedLabelColor = MaterialTheme.colorScheme.primary
                )
            )
            FilterChip(
                selected = !isMale,
                onClick = { isMale = false },
                label = { Text("Female") },
                modifier = Modifier.weight(1f),
                colors = FilterChipDefaults.filterChipColors(
                    selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                    selectedLabelColor = MaterialTheme.colorScheme.primary
                )
            )
        }

        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedTextField(
                value = age,
                onValueChange = { age = it.filter { c -> c.isDigit() } },
                label = { Text("Age (yrs)") },
                singleLine = true,
                modifier = Modifier.weight(1f),
                shape = RoundedCornerShape(14.dp)
            )
            OutlinedTextField(
                value = heightCm,
                onValueChange = { heightCm = it.filter { c -> c.isDigit() } },
                label = { Text("Height (cm)") },
                singleLine = true,
                modifier = Modifier.weight(1f),
                shape = RoundedCornerShape(14.dp)
            )
            OutlinedTextField(
                value = weightKg,
                onValueChange = { weightKg = it.filter { c -> c.isDigit() } },
                label = { Text("Weight (kg)") },
                singleLine = true,
                modifier = Modifier.weight(1f),
                shape = RoundedCornerShape(14.dp)
            )
        }

        Text("Activity Level", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        val activities = listOf(
            "Sedentary (desk job)" to 1.2,
            "Light Exercise (1-3 d/wk)" to 1.375,
            "Moderate Exercise (3-5 d/wk)" to 1.55,
            "Heavy Exercise (6-7 d/wk)" to 1.725
        )

        activities.forEach { (label, factor) ->
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { activityFactor = factor },
                shape = RoundedCornerShape(12.dp),
                color = if (activityFactor == factor) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f),
                border = BorderStroke(1.dp, if (activityFactor == factor) MaterialTheme.colorScheme.primary.copy(alpha = 0.4f) else Color.Transparent)
            ) {
                Text(
                    text = label,
                    style = MaterialTheme.typography.bodyMedium,
                    color = if (activityFactor == factor) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)
                )
            }
        }

        // Summary Card
        Surface(
            shape = RoundedCornerShape(18.dp),
            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)),
            modifier = Modifier.fillMaxWidth().testTag("bmr_summary_card")
        ) {
            Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("Daily Calorie Requirement", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Text("${dailyCalories.toInt()} kcal / day", fontSize = 30.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                Text("Basal Metabolic Rate (BMR): ${bmr.toInt()} kcal / day", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}
