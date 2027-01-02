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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

data class ConvertFeature(val title: String, val description: String, val icon: androidx.compose.ui.graphics.vector.ImageVector)

@Composable
fun ConvertHomeScreen(
    onBasic: () -> Unit,
    onScientific: () -> Unit,
    onCurrency: () -> Unit,
    onDigital: () -> Unit,
    onNumberFormat: () -> Unit
) {
    val features = listOf(
        ConvertFeature("Basic Units", "Length, area, volume, weight and temperature", Icons.Default.Straighten),
        ConvertFeature("Scientific Units", "Pressure, force, energy and power", Icons.Default.Science),
        ConvertFeature("Currency", "Convert money using the selected exchange rate", Icons.Default.CurrencyExchange),
        ConvertFeature("Digital Units", "File sizes and data rates, including Mbps to MB/s", Icons.Default.Storage),
        ConvertFeature("Number Formatting", "Switch between lakh/crore and million/billion", Icons.Default.Numbers)
    )
    val actions = listOf(onBasic, onScientific, onCurrency, onDigital, onNumberFormat)
    LazyColumn(
        modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp).testTag("convert_list"),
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
