package com.example.ui.screens

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.example.math.*
import kotlin.math.*

@Composable
internal fun ExpandedStatisticsTools() {
    var mode by remember { mutableStateOf("Summary") }
    StudyChoices(listOf("Summary", "Charts", "Grouped data", "Probability", "Regression",
        "Distributions", "Z-scores", "Confidence", "Hypothesis tests"), mode) { mode = it }
    key(mode) {
        when (mode) {
            "Summary" -> DataStatistics()
            "Charts" -> StatisticsCharts()
            "Grouped data" -> GroupedStatistics()
            "Probability" -> CountingStatistics()
            "Regression" -> RegressionStatistics()
            "Distributions" -> DistributionStatistics()
            "Z-scores" -> ZScoreStatistics()
            "Confidence" -> ConfidenceStatistics()
            "Hypothesis tests" -> HypothesisStatistics()
        }
    }
}

@Composable
internal fun StatsInput(label: String, value: String, onChange: (String) -> Unit) {
    OutlinedTextField(value, onChange, label = { Text(label) }, modifier = Modifier.fillMaxWidth(),
        minLines = 3, maxLines = 8)
}

@Composable
private fun DataStatistics() {
    var text by remember { mutableStateOf("12, 15, 18, 18, 21, 24") }
    var frequency by remember { mutableStateOf(false) }
    var importMessage by remember { mutableStateOf("") }
    val context = LocalContext.current
    val launcher = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) {
            runCatching {
                context.contentResolver.openInputStream(uri)?.bufferedReader()?.use { reader ->
                    val buffer = CharArray(200001)
                    var length = 0
                    while (length < buffer.size) {
                        val read = reader.read(buffer, length, buffer.size - length)
                        if (read < 0) break
                        length += read
                    }
                    require(length <= 200000) { "File is too large" }
                    String(buffer, 0, length)
                } ?: error("Could not open file")
            }.fold({ text = it; importMessage = "File imported" }, { importMessage = it.message ?: "Import failed" })
        }
    }
    StudyChoices(listOf("Values", "Frequencies"), if (frequency) "Frequencies" else "Values") {
        val selected = it == "Frequencies"
        if (selected != frequency) {
            frequency = selected
            text = if (frequency) "12, 1\n15, 1\n18, 2\n21, 1\n24, 1" else "12, 15, 18, 18, 21, 24"
            importMessage = ""
        }
    }
    Text(if (frequency) "Enter value, frequency on each line." else "Type or paste numbers separated by commas, spaces or new lines.")
    StatsInput(if (frequency) "Value, frequency" else "Data values", text) { text = it }
    OutlinedButton(onClick = { launcher.launch(arrayOf("text/*", "text/csv", "application/csv")) }) { Text("Import text or CSV") }
    if (importMessage.isNotEmpty()) Text(importMessage)
    runCatching { summarizeStatistics(parseStatisticsData(text, frequency)) }.fold({ s ->
        StudyResult("Mean", statNumber(s.mean), "Sum / count")
        StudyResult("Median", statNumber(s.median))
        StudyResult("Mode", if (s.modes.isEmpty()) "No repeated value" else s.modes.joinToString(", ") { statNumber(it) })
        StudyResult("Summary", "Count " + s.count, "Sum " + statNumber(s.sum) + " · Min " + statNumber(s.min) + " · Max " + statNumber(s.max))
        StudyResult("Range", statNumber(s.max - s.min))
        StudyResult("Quartiles", "Q1 " + statNumber(s.q1) + " · Q3 " + statNumber(s.q3), "IQR " + statNumber(s.iqr) + " · Interpolated quartiles")
        StudyResult("Population spread", "SD " + statNumber(sqrt(s.populationVariance)), "Variance " + statNumber(s.populationVariance) + " · divides by n")
        StudyResult("Sample spread", s.sampleVariance?.let { "SD " + statNumber(sqrt(it)) } ?: "Needs at least 2 values",
            s.sampleVariance?.let { "Variance " + statNumber(it) + " · divides by n − 1" } ?: "")
    }, { StudyResult("Data error", it.message ?: "Invalid data") })
}

@Composable
internal fun statsFields(labels: List<String>, defaults: List<String>): List<Double>? {
    val values = remember { mutableStateListOf(*defaults.toTypedArray()) }
    labels.forEachIndexed { i, label -> StudyField(label, values[i]) { values[i] = it } }
    val parsed = values.map { it.toDoubleOrNull() }
    return if (parsed.any { it == null || !it.isFinite() }) null else parsed.map { it!! }
}

private fun readPairs(text: String): List<Pair<Double, Double>> {
    val pairs = text.lineSequence().filter { it.isNotBlank() }.map { line ->
        val parts = line.trim().split(Regex("[,\\s]+"))
        require(parts.size == 2) { "Use two numbers per line" }
        val a = parts[0].toDoubleOrNull(); val b = parts[1].toDoubleOrNull()
        require(a != null && b != null && a.isFinite() && b.isFinite()) { "Enter valid numbers" }
        a to b
    }.take(10001).toList()
    require(pairs.isNotEmpty() && pairs.size <= 10000) { "Enter 1 to 10,000 pairs" }
    return pairs
}

@Composable
private fun RegressionStatistics() {
    var text by remember { mutableStateOf("1, 2\n2, 4\n3, 5\n4, 8") }
    Text("Enter x, y pairs, one per line.")
    StatsInput("Paired data", text) { text = it }
    runCatching {
        val pairs = readPairs(text)
        pairs to linearRegression(pairs.map { it.first }, pairs.map { it.second })
    }.fold({ (pairs, r) ->
        StudyResult("Pearson correlation", r.correlation?.let { statNumber(it) } ?: "Undefined", "Both variables must vary for correlation.")
        StudyResult("Line of best fit", "y = " + statNumber(r.slope) + "x " + (if (r.intercept < 0) "-" else "+") + " " + statNumber(abs(r.intercept)))
        StatsPlot("Scatter", pairs.map { it.second }, pairs)
    }, { StudyResult("Data error", it.message ?: "Invalid data") })
}

@Composable
private fun StatisticsCharts() {
    var chart by remember { mutableStateOf("Bar") }
    var text by remember { mutableStateOf("4, 7, 5, 9, 6, 8") }
    val drafts = remember { mutableStateMapOf<String, String>() }
    StudyChoices(listOf("Bar", "Pie", "Line", "Histogram", "Box plot", "Scatter"), chart) {
        if (it != chart) {
            drafts[chart] = text
            chart = it
            text = drafts[it] ?: if (it == "Scatter") "1, 2\n2, 4\n3, 5\n4, 8" else "4, 7, 5, 9, 6, 8"
        }
    }
    Text(if (chart == "Scatter") "Enter x, y pairs on separate lines." else "Enter numbers separated by commas or spaces.")
    StatsInput("Chart data", text) { text = it }
    runCatching {
        if (chart == "Scatter") {
            val pairs = readPairs(text)
            pairs.map { it.second } to pairs
        } else {
            val values = parseStatisticsData(text, false)
            require(chart != "Pie" || (values.all { it >= 0 } && values.sum() > 0)) { "Pie values must be non-negative with a positive sum" }
            values to emptyList<Pair<Double, Double>>()
        }
    }.fold({ (values, pairs) -> StatsPlot(chart, values, pairs) }, { StudyResult("Data error", it.message ?: "Invalid data") })
}

@Composable
private fun StatsPlot(type: String, values: List<Double>, pairs: List<Pair<Double, Double>> = emptyList()) {
    if (values.isEmpty()) return
    val primary = MaterialTheme.colorScheme.primary
    val secondary = MaterialTheme.colorScheme.secondary
    val tertiary = MaterialTheme.colorScheme.tertiary
    val outline = MaterialTheme.colorScheme.outline
    val palette = listOf(primary, secondary, tertiary)
    val lo = min(0.0, values.minOrNull()!!)
    val hi = max(0.0, values.maxOrNull()!!)
    val span = (hi - lo).takeIf { it > 0 } ?: 1.0
    val sorted = values.sorted()
    val summary = if (type == "Box plot") summarizeStatistics(values) else null
    val bins = if (type == "Histogram") histogramBins(values) else emptyList()
    Canvas(Modifier.fillMaxWidth().height(220.dp)) {
        val pad = 20.dp.toPx()
        val w = (size.width - 2 * pad).coerceAtLeast(1f)
        val h = (size.height - 2 * pad).coerceAtLeast(1f)
        fun py(v: Double) = pad + h * (1 - (v - lo) / span).toFloat()
        fun px(i: Int, count: Int) = pad + w * ((i + 0.5) / count).toFloat()
        when (type) {
            "Pie" -> {
                val diameter = min(w, h)
                val origin = Offset((size.width - diameter) / 2, (size.height - diameter) / 2)
                var angle = -90f
                val total = values.sum()
                values.forEachIndexed { i, v ->
                    val sweep = (v / total * 360).toFloat()
                    drawArc(palette[i % palette.size], angle, sweep, true, origin, Size(diameter, diameter))
                    angle += sweep
                }
            }
            "Box plot" -> {
                val s = summary!!
                val minV = sorted.first(); val maxV = sorted.last()
                val range = (maxV - minV).takeIf { it > 0 } ?: 1.0
                fun bx(v: Double) = pad + w * ((v - minV) / range).toFloat()
                val mid = size.height / 2
                val low = sorted.firstOrNull { it >= s.q1 - 1.5 * s.iqr } ?: minV
                val high = sorted.lastOrNull { it <= s.q3 + 1.5 * s.iqr } ?: maxV
                drawLine(outline, Offset(bx(low), mid), Offset(bx(high), mid), 2.dp.toPx())
                for (v in listOf(low, high)) drawLine(outline, Offset(bx(v), mid - 12.dp.toPx()), Offset(bx(v), mid + 12.dp.toPx()), 2.dp.toPx())
                drawRect(primary, Offset(bx(s.q1), mid - 28.dp.toPx()), Size(max(1f, bx(s.q3) - bx(s.q1)), 56.dp.toPx()), style = Stroke(3.dp.toPx()))
                drawLine(primary, Offset(bx(s.median), mid - 28.dp.toPx()), Offset(bx(s.median), mid + 28.dp.toPx()), 3.dp.toPx())
                sorted.filter { it < low || it > high }.forEach { drawCircle(tertiary, 4.dp.toPx(), Offset(bx(it), mid)) }
            }
            "Scatter" -> {
                val xs = pairs.map { it.first }
                val minX = xs.minOrNull() ?: 0.0
                val range = ((xs.maxOrNull() ?: 0.0) - minX).takeIf { it > 0 } ?: 1.0
                drawLine(outline, Offset(pad, pad), Offset(pad, pad + h), 1.dp.toPx())
                drawLine(outline, Offset(pad, pad + h), Offset(pad + w, pad + h), 1.dp.toPx())
                pairs.forEach { (x, y) -> drawCircle(primary, 4.dp.toPx(), Offset(pad + w * ((x - minX) / range).toFloat(), py(y))) }
            }
            "Histogram" -> {
                val highest = bins.maxOf { it.count }.coerceAtLeast(1)
                bins.forEachIndexed { i, bin ->
                    val barH = h * bin.count / highest
                    drawRect(primary, Offset(pad + w * i / bins.size, pad + h - barH), Size((w / bins.size - 1f).coerceAtLeast(1f), barH))
                }
            }
            else -> {
                drawLine(outline, Offset(pad, py(0.0)), Offset(pad + w, py(0.0)), 1.dp.toPx())
                values.forEachIndexed { i, v ->
                    if (type == "Line") {
                        if (i > 0) drawLine(primary, Offset(px(i - 1, values.size), py(values[i - 1])), Offset(px(i, values.size), py(v)), 2.dp.toPx())
                        drawCircle(primary, 4.dp.toPx(), Offset(px(i, values.size), py(v)))
                    } else {
                        val y = min(py(v), py(0.0))
                        drawRect(primary, Offset(px(i, values.size) - w / values.size * 0.35f, y),
                            Size(w / values.size * 0.7f, abs(py(v) - py(0.0))))
                    }
                }
            }
        }
    }
    Text(when (type) {
        "Histogram" -> "Equal-width bins across the data range. Height shows frequency."
        "Box plot" -> "Box: Q1 to Q3 · centre: median · whiskers: within 1.5 × IQR · dots: outliers"
        "Scatter" -> "Horizontal axis: x · vertical axis: y"
        "Pie" -> "Slices show each value's share of the total."
        else -> "Values shown in input order."
    }, style = MaterialTheme.typography.bodySmall)
    if (type == "Scatter" && pairs.isNotEmpty()) {
        Text("x: " + statNumber(pairs.minOf { it.first }) + " to " + statNumber(pairs.maxOf { it.first }) +
            " · y: " + statNumber(values.minOrNull()!!) + " to " + statNumber(values.maxOrNull()!!))
    } else if (type == "Histogram") {
        bins.forEachIndexed { i, bin ->
            Text("Bin " + (i + 1) + " · " + statNumber(bin.lower) + " to " + statNumber(bin.upper) +
                " · Frequency " + bin.count + if (i == bins.lastIndex) " (upper inclusive)" else " (upper exclusive)")
        }
    } else if (type == "Pie") {
        values.take(30).forEachIndexed { index, value ->
            Text("Item " + (index + 1) + " · " + statNumber(value) + " · " + statNumber(100 * value / values.sum()) + "%")
        }
        if (values.size > 30) Text("Showing the first 30 items.")
    } else {
        Text("Data range: " + statNumber(values.minOrNull()!!) + " to " + statNumber(values.maxOrNull()!!))
    }
    if (summary != null) StudyResult("Five-number summary", listOf(summary.min, summary.q1, summary.median, summary.q3, summary.max).joinToString(" · ") { statNumber(it) })
}
