package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Calculate
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Cake
import androidx.compose.material.icons.filled.Percent
import androidx.compose.material.icons.filled.ReceiptLong
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.text.DecimalFormat
import kotlin.math.max

enum class EverydayTool(val title: String, val description: String, val icon: ImageVector) {
    STANDARD("Standard Calculator", "Everyday arithmetic and reusable results", Icons.Default.Calculate),
    SCIENTIFIC("Scientific Calculator", "Powers, roots, logarithms and trigonometry", Icons.Default.Calculate),
    PERCENTAGE("Percentage", "Find percentages, changes and original values", Icons.Default.Percent),
    SHOPPING("Shopping", "Compare unit prices and calculate stacked discounts", Icons.Default.ShoppingCart),
    SPLIT_BILL("Split Bill", "Share a bill, tax and tip between people", Icons.Default.ReceiptLong),
    DATE_TIME("Date & Time", "Age, date differences and date arithmetic", Icons.Default.CalendarMonth),
    COOKING("Cooking", "Scale ingredient quantities for any serving count", Icons.Default.Restaurant)
}

@Composable
fun EverydayHomeScreen(onToolSelected: (EverydayTool) -> Unit) {
    val tools = EverydayTool.values()
    Column(
        modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text("Everyday", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
        Text("Useful calculators for daily decisions.", color = MaterialTheme.colorScheme.onSurfaceVariant)
        tools.forEach { tool ->
            Surface(
                modifier = Modifier.fillMaxWidth().testTag("everyday_${tool.name.lowercase()}")
                    .clickable { onToolSelected(tool) },
                shape = RoundedCornerShape(18.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.65f))
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Surface(shape = RoundedCornerShape(13.dp), color = MaterialTheme.colorScheme.primaryContainer) {
                        Icon(tool.icon, contentDescription = null, tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.padding(11.dp).size(24.dp))
                    }
                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                        Text(tool.title, fontWeight = FontWeight.SemiBold, fontSize = 16.sp)
                        Text(tool.description, style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    Text("›", color = MaterialTheme.colorScheme.primary, fontSize = 26.sp)
                }
            }
        }
        Spacer(Modifier.height(12.dp))
    }
}

@Composable
fun EverydayUtilityScreen(
    initialTool: EverydayTool,
    modifier: Modifier = Modifier
) {
    var selected by remember(initialTool) { mutableStateOf(initialTool) }
    Column(modifier.fillMaxSize().padding(horizontal = 16.dp, vertical = 8.dp)) {
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.fillMaxWidth()) {
            listOf(EverydayTool.PERCENTAGE, EverydayTool.SHOPPING, EverydayTool.COOKING).forEach { tool ->
                FilterChip(
                    selected = selected == tool,
                    onClick = { selected = tool },
                    label = { Text(tool.title, fontSize = 11.sp) },
                    modifier = Modifier.weight(1f)
                )
            }
        }
        Column(
            modifier = Modifier.fillMaxWidth().weight(1f).verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            when (selected) {
                EverydayTool.PERCENTAGE -> PercentageCalculator()
                EverydayTool.SHOPPING -> ShoppingCalculator()
                EverydayTool.COOKING -> CookingCalculator()
                else -> Unit
            }
        }
    }
}

@Composable
private fun PercentageCalculator() {
    var mode by remember { mutableStateOf(0) }
    var first by remember { mutableStateOf("250") }
    var second by remember { mutableStateOf("15") }
    val a = first.toDoubleOrNull()
    val b = second.toDoubleOrNull()
    val result = when (mode) {
        0 -> if (a != null && b != null) a * b / 100.0 else null
        1 -> if (a != null && b != null && a != 0.0) (b - a) / a * 100.0 else null
        else -> if (a != null && b != null && b != 0.0) a / (b / 100.0) else null
    }
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text("Percentage Calculator", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
        SingleChoiceSegmentedButtonRow(Modifier.fillMaxWidth()) {
            listOf("X% of Y", "Change %", "Find original").forEachIndexed { index, label ->
                SegmentedButton(selected = mode == index, onClick = { mode = index },
                    shape = SegmentedButtonDefaults.itemShape(index, 3)) { Text(label, fontSize = 11.sp) }
            }
        }
        UtilityInput(if (mode == 0) "Percentage (%)" else if (mode == 1) "Original value" else "Known amount", first) { first = it }
        UtilityInput(if (mode == 0) "Number" else if (mode == 1) "New value" else "Percentage (%)", second) { second = it }
        ResultPanel("Result", result?.let { if (mode == 1) "${fmt(it)}%" else fmt(it) } ?: "Enter valid values")
        Text(
            when (mode) {
                0 -> "Example: 15% of 250 = 37.50"
                1 -> "Positive means increase; negative means decrease."
                else -> "Calculates the value that corresponds to 100%."
            }, color = MaterialTheme.colorScheme.onSurfaceVariant,
            style = MaterialTheme.typography.bodySmall
        )
    }
}

@Composable
private fun ShoppingCalculator() {
    var priceA by remember { mutableStateOf("120") }
    var quantityA by remember { mutableStateOf("1") }
    var priceB by remember { mutableStateOf("210") }
    var quantityB by remember { mutableStateOf("2") }
    var price by remember { mutableStateOf("1000") }
    var discountOne by remember { mutableStateOf("20") }
    var discountTwo by remember { mutableStateOf("10") }
    var tax by remember { mutableStateOf("5") }
    val a = priceA.toDoubleOrNull()
    val qa = quantityA.toDoubleOrNull()
    val b = priceB.toDoubleOrNull()
    val qb = quantityB.toDoubleOrNull()
    val unitA = if (a != null && qa != null && qa > 0) a / qa else null
    val unitB = if (b != null && qb != null && qb > 0) b / qb else null
    val original = price.toDoubleOrNull()
    val d1 = discountOne.toDoubleOrNull()
    val d2 = discountTwo.toDoubleOrNull()
    val taxPct = tax.toDoubleOrNull()
    val valid = original != null && d1 != null && d2 != null && taxPct != null &&
        d1 in 0.0..100.0 && d2 in 0.0..100.0 && taxPct >= 0
    val discounted = if (valid) original!! * (1 - d1!! / 100) * (1 - d2!! / 100) else null
    val final = discounted?.let { it * (1 + taxPct!! / 100) }
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text("Shopping Calculator", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
        Text("Compare unit prices", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Column(Modifier.weight(1f)) {
                UtilityInput("Pack A price (₹)", priceA) { priceA = it }
                UtilityInput("Quantity", quantityA) { quantityA = it }
                ResultPanel("A per unit", unitA?.let { "₹${fmt(it)}" } ?: "—")
            }
            Column(Modifier.weight(1f)) {
                UtilityInput("Pack B price (₹)", priceB) { priceB = it }
                UtilityInput("Quantity", quantityB) { quantityB = it }
                ResultPanel("B per unit", unitB?.let { "₹${fmt(it)}" } ?: "—")
            }
        }
        if (unitA != null && unitB != null) {
            Text(if (unitA < unitB) "Pack A is better value." else if (unitB < unitA) "Pack B is better value." else "Both have the same unit price.",
                color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.SemiBold)
        }
        HorizontalDivider()
        Text("Multiple discounts + tax", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
        UtilityInput("Original price (₹)", price) { price = it }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Column(Modifier.weight(1f)) { UtilityInput("Discount 1 (%)", discountOne) { discountOne = it } }
            Column(Modifier.weight(1f)) { UtilityInput("Discount 2 (%)", discountTwo) { discountTwo = it } }
            Column(Modifier.weight(1f)) { UtilityInput("Tax (%)", tax) { tax = it } }
        }
        ResultPanel("Final price", final?.let { "₹${fmt(it)}" } ?: "Check inputs (discounts 0–100%)")
        if (valid && original != null && discounted != null) {
            Text("Total savings before tax: ₹${fmt(original - discounted)}",
                color = MaterialTheme.colorScheme.onSurfaceVariant, style = MaterialTheme.typography.bodySmall)
        }
    }
}

@Composable
private fun CookingCalculator() {
    var servings by remember { mutableStateOf("4") }
    var targetServings by remember { mutableStateOf("6") }
    var ingredient by remember { mutableStateOf("2") }
    var ingredientName by remember { mutableStateOf("Flour (cups)") }
    val base = servings.toDoubleOrNull()
    val target = targetServings.toDoubleOrNull()
    val amount = ingredient.toDoubleOrNull()
    val scaled = if (base != null && target != null && amount != null && base > 0 && target > 0 && amount >= 0)
        amount * target / base else null
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text("Cooking Calculator", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
        Text("Scale a recipe", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
        UtilityInput("Original servings", servings) { servings = it }
        UtilityInput("Desired servings", targetServings) { targetServings = it }
        UtilityInput("Ingredient name and unit", ingredientName, numeric = false) { ingredientName = it }
        UtilityInput("Original ingredient quantity", ingredient) { ingredient = it }
        ResultPanel("Scaled quantity", scaled?.let { "${fmt(it)} $ingredientName" } ?: "Enter positive servings and a valid quantity")
        Text("Formula: original quantity × desired servings ÷ original servings.",
            color = MaterialTheme.colorScheme.onSurfaceVariant, style = MaterialTheme.typography.bodySmall)
        OutlinedButton(onClick = { servings = "4"; targetServings = "6"; ingredient = "2"; ingredientName = "Flour (cups)" }) {
            Text("Reset example")
        }
    }
}

@Composable
private fun UtilityInput(label: String, value: String, numeric: Boolean = true, onValueChange: (String) -> Unit) {
    OutlinedTextField(
        value = value, onValueChange = { input -> onValueChange(if (numeric) input.filter { it.isDigit() || it == '.' } else input) },
        label = { Text(label) }, singleLine = true, modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(13.dp)
    )
}

@Composable
private fun ResultPanel(label: String, value: String) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.55f),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
    ) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(label, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Text(value, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary)
        }
    }
}

private fun fmt(value: Double): String = DecimalFormat("#,##0.####").format(value)
