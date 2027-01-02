package com.example.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.unit.dp
import com.example.math.numberToolResult
import org.json.JSONArray
import org.json.JSONObject

private data class NumberForm(val labels: List<String>, val defaults: List<String>)

private val numberForms = linkedMapOf(
    "Number checker" to NumberForm(listOf("Integer"), listOf("153")),
    "Factors & multiples" to NumberForm(listOf("Positive integer", "Number of multiples (1–100)"), listOf("36", "10")),
    "HCF & LCM" to NumberForm(listOf("Integers separated by commas"), listOf("12, 18, 30")),
    "Prime range" to NumberForm(listOf("Minimum", "Maximum"), listOf("1", "100")),
    "Number bases" to NumberForm(listOf("Number", "Input base (2, 8, 10 or 16)"), listOf("42", "10")),
    "Roman numerals" to NumberForm(listOf("Integer or Roman numeral"), listOf("2026")),
    "Fractions" to NumberForm(listOf("Fraction, decimal or percentage"), listOf("3/8")),
    "Number words" to NumberForm(listOf("Integer"), listOf("12345678")),
    "Scientific notation" to NumberForm(listOf("Number"), listOf("0.0000456")),
    "Roots & powers" to NumberForm(listOf("Number", "Degree (1–100)"), listOf("27", "3")),
    "Rounding" to NumberForm(listOf("Number", "Places or significant figures"), listOf("123.456", "2")),
    "Modulo" to NumberForm(listOf("Dividend", "Divisor"), listOf("17", "5")),
    "Random numbers" to NumberForm(listOf("Minimum", "Maximum", "Count (1–1000)"), listOf("1", "100", "5")),
    "Sequences" to NumberForm(listOf("Number of terms (1–200)"), listOf("12"))
)

private data class NumberHistoryEntry(val title: String, val result: String)

@Composable
internal fun ExpandedNumberTools() {
    var selected by remember { mutableStateOf("Number checker") }
    val drafts = remember { mutableStateMapOf<String, List<String>>() }
    val options = remember { mutableStateMapOf<String, String>() }
    val context = LocalContext.current
    val prefs = remember(context) { context.getSharedPreferences("number_tools_history", 0) }
    val history = remember {
        val list = mutableStateListOf<NumberHistoryEntry>()
        runCatching {
            val json = JSONArray(prefs.getString("entries", "[]"))
            for (i in 0 until minOf(json.length(), 30)) {
                val item = json.getJSONObject(i)
                list.add(NumberHistoryEntry(item.getString("title"), item.getString("result")))
            }
        }
        list
    }
    fun saveHistory() {
        val json = JSONArray()
        history.forEach { json.put(JSONObject().put("title", it.title).put("result", it.result)) }
        prefs.edit().putString("entries", json.toString()).apply()
    }
    StudyChoices(numberForms.keys.toList() + "History", selected) { selected = it }
    val clipboard = LocalClipboardManager.current
    if (selected == "History") {
        if (history.isEmpty()) Text("Calculated results will appear here.")
        else {
            OutlinedButton(onClick = { history.clear(); saveHistory() }) { Text("Clear history") }
            history.forEach { entry ->
                NumberOutput(entry.title, entry.result) { clipboard.setText(AnnotatedString(entry.result)) }
            }
        }
    } else key(selected) {
        val form = numberForms.getValue(selected)
        val values = remember(selected) {
            mutableStateListOf(*(drafts[selected] ?: form.defaults).toTypedArray())
        }
        val choices = when (selected) {
            "Rounding" -> listOf("Decimal places", "Significant figures")
            "Random numbers" -> listOf("Allow repeats", "No repeats")
            "Sequences" -> listOf("Fibonacci", "Squares", "Triangular")
            else -> emptyList()
        }
        val option = options[selected] ?: choices.firstOrNull().orEmpty()
        var result by remember(selected) { mutableStateOf("") }
        var error by remember(selected) { mutableStateOf("") }
        if (choices.isNotEmpty()) StudyChoices(choices, option) {
            options[selected] = it
            result = ""; error = ""
        }
        Text(when (selected) {
            "Number checker" -> "Checks integers up to 1 trillion in magnitude."
            "Factors & multiples" -> "Enter a positive integer up to 1 trillion."
            "Prime range" -> "Use a range up to 1 billion, with at most 10,001 values."
            "Roman numerals" -> "Standard Roman numerals from 1 to 3999."
            "Fractions" -> "Examples: 3/8, 0.375 or 37.5%."
            "Number words" -> "Indian and international names for whole numbers up to 18 digits."
            "Roots & powers" -> "The degree gives both the power and the real nth root."
            "Modulo" -> "Quotient and remainder use division toward zero."
            "Sequences" -> "Fibonacci starts at 0, 1. Squares and triangular numbers start at 1."
            else -> "Enter values to preview the result, then save it to history if needed."
        }, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        form.labels.forEachIndexed { i, label ->
            OutlinedTextField(values[i], { value ->
                if (value.length <= 2200) {
                    values[i] = value
                    drafts[selected] = values.toList()
                    result = ""; error = ""
                }
            }, label = { Text(label) }, modifier = Modifier.fillMaxWidth(), singleLine = true)
        }
        val preview = remember(selected, values.toList(), option) {
            if (selected == "Random numbers") null
            else runCatching { numberToolResult(selected, values.toList(), option) }
        }
        Button(onClick = {
            runCatching { preview?.getOrThrow() ?: numberToolResult(selected, values.toList(), option) }.fold({ answer ->
                result = answer; error = ""
                val title = selected + " · " + values.joinToString(", ") +
                    if (option.isNotEmpty()) " · " + option else ""
                history.add(0, NumberHistoryEntry(title, answer))
                while (history.size > 30) history.removeAt(history.lastIndex)
                saveHistory()
            }, { error = it.message ?: "Check your input"; result = "" })
        }) { Text(if (selected == "Random numbers") "Generate" else "Save to history") }
        if (error.isNotEmpty()) Text(error, color = MaterialTheme.colorScheme.error)
        val visibleResult = preview?.getOrNull() ?: result
        if (visibleResult.isNotEmpty()) NumberOutput("Result", visibleResult) { clipboard.setText(AnnotatedString(visibleResult)) }
    }
}

@Composable
private fun NumberOutput(title: String, result: String, onCopy: () -> Unit) {
    ElevatedCard(Modifier.fillMaxWidth()) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(title, style = MaterialTheme.typography.labelLarge)
            Text(result, style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.primary)
            OutlinedButton(onClick = onCopy) { Text("Copy result") }
        }
    }
}
