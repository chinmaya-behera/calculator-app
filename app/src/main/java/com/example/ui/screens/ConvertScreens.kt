package com.example.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.model.UnitCategory

data class ConvertFeature(val title: String, val description: String, val icon: androidx.compose.ui.graphics.vector.ImageVector)

@Composable
fun ConvertHomeScreen(
    onBasic: () -> Unit,
    onScientific: () -> Unit,
    onCurrency: () -> Unit,
    onRegional: () -> Unit,
    onDigital: () -> Unit,
    onNumberFormat: () -> Unit
) {
    val features = listOf(
        ConvertFeature("Basic Units", "Length, area, volume, weight and temperature", Icons.Default.Straighten),
        ConvertFeature("Scientific Units", "Pressure, force, energy and power", Icons.Default.Science),
        ConvertFeature("Currency", "Convert money using the selected exchange rate", Icons.Default.CurrencyExchange),
        ConvertFeature("Regional Units", "Land and gold measures used in regional markets", Icons.Default.Landscape),
        ConvertFeature("Digital Units", "File sizes and data rates, including Mbps to MB/s", Icons.Default.Storage),
        ConvertFeature("Number Formatting", "Switch between lakh/crore and million/billion", Icons.Default.Numbers)
    )
    val actions = listOf(onBasic, onScientific, onCurrency, onRegional, onDigital, onNumberFormat)
    LazyColumn(
        modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp),
        contentPadding = PaddingValues(top = 12.dp, bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            Text("Convert", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
            Text("Choose what you want to convert.", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Spacer(Modifier.height(6.dp))
        }
        items(features.indices.toList()) { index ->
            val feature = features[index]
            Surface(
                modifier = Modifier.fillMaxWidth().clickable { actions[index]() },
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f)
            ) {
                Row(Modifier.fillMaxWidth().padding(16.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                    Icon(feature.icon, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(28.dp))
                    Column(Modifier.weight(1f)) {
                        Text(feature.title, fontWeight = FontWeight.SemiBold, style = MaterialTheme.typography.titleMedium)
                        Text(feature.description, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    Icon(Icons.Default.ChevronRight, contentDescription = "Open")
                }
            }
        }
    }
}

@Composable
fun RegionalUnitsScreen() {
    var category by remember { mutableStateOf("Land") }
    var amount by remember { mutableStateOf("1") }
    val land = category == "Land"
    val options = if (land) listOf("Acre", "Hectare", "Square foot", "Guntha", "Decimal") else listOf("Gram", "Tola", "Pavan (8 g)")
    var from by remember { mutableStateOf(options[0]) }
    var to by remember { mutableStateOf(options.getOrNull(1) ?: options[0]) }
    LaunchedEffect(category) { from = options[0]; to = options.getOrNull(1) ?: options[0] }
    fun baseFactor(unit: String): Double = when (unit) {
        "Acre" -> 4046.8564224
        "Hectare" -> 10000.0
        "Square foot" -> 0.09290304
        "Guntha" -> 101.17141056
        "Decimal" -> 40.468564224
        "Gram" -> 1.0
        "Tola" -> 11.6638038
        "Pavan (8 g)" -> 8.0
        else -> 1.0
    }
    val result = (amount.toDoubleOrNull() ?: 0.0) * baseFactor(from) / baseFactor(to)
    Column(Modifier.fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
        Text("Regional Units", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
        Text("Common land and gold measures. Confirm local definitions before using for legal or market transactions.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        SingleChoiceSegmentedButtonRow(Modifier.fillMaxWidth()) {
            listOf("Land", "Gold").forEachIndexed { index, value ->
                SegmentedButton(selected = category == value, onClick = { category = value }, shape = SegmentedButtonDefaults.itemShape(index, 2)) { Text(value) }
            }
        }
        OutlinedTextField(amount, { amount = it }, label = { Text("Amount") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
        UnitDropdown("From: $from", options, { from = it })
        UnitDropdown("To: $to", options, { to = it })
        Text("Result: %.6f %s".format(java.util.Locale.US, result, to), style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.primary)
    }
}

@Composable
private fun UnitDropdown(label: String, options: List<String>, onSelected: (String) -> Unit) {
    var expanded by remember { mutableStateOf(false) }
    Box {
        OutlinedButton(onClick = { expanded = true }, modifier = Modifier.fillMaxWidth()) { Text(label); Spacer(Modifier.weight(1f)); Icon(Icons.Default.ArrowDropDown, null) }
        DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
            options.forEach { option -> DropdownMenuItem(text = { Text(option) }, onClick = { onSelected(option); expanded = false }) }
        }
    }
}

@Composable
fun NumberFormattingScreen() {
    var input by remember { mutableStateOf("12345678") }
    var indian by remember { mutableStateOf(true) }
    val value = input.toLongOrNull()
    val formatted = value?.let {
        if (indian) java.text.NumberFormat.getInstance(java.util.Locale("en", "IN")).format(it)
        else java.text.NumberFormat.getInstance(java.util.Locale.US).format(it)
    } ?: "Enter a valid whole number"
    val words = value?.let { n ->
        if (indian) {
            val crore = n / 10_000_000
            val lakh = (n % 10_000_000) / 100_000
            listOfNotNull(if (crore > 0) "$crore crore" else null, if (lakh > 0) "$lakh lakh" else null).joinToString(" ") .ifBlank { formatted }
        } else {
            val million = n / 1_000_000
            val thousand = (n % 1_000_000) / 1_000
            listOfNotNull(if (million > 0) "$million million" else null, if (thousand > 0) "$thousand thousand" else null).joinToString(" ").ifBlank { formatted }
        }
    } ?: ""
    Column(Modifier.fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
        Text("Number Formatting", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
        OutlinedTextField(input, { input = it.filter(Char::isDigit) }, label = { Text("Enter a whole number") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
        SingleChoiceSegmentedButtonRow(Modifier.fillMaxWidth()) {
            SegmentedButton(selected = indian, onClick = { indian = true }, shape = SegmentedButtonDefaults.itemShape(0, 2)) { Text("Lakh / Crore") }
            SegmentedButton(selected = !indian, onClick = { indian = false }, shape = SegmentedButtonDefaults.itemShape(1, 2)) { Text("Million / Billion") }
        }
        Text("Formatted number", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(formatted, style = MaterialTheme.typography.headlineMedium, color = MaterialTheme.colorScheme.primary)
        Text(words, style = MaterialTheme.typography.titleMedium)
    }
}
