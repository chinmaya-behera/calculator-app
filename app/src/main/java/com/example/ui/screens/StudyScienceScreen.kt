package com.example.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.School
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import kotlin.math.*

private enum class StudyTopic(val title: String, val detail: String) {
    EDUCATION("Education", "Calculate grades, GPA and attendance needed to meet a target."),
    NUMBER("Number Tools", "Simplify fractions and find factors and common multiples."),
    ALGEBRA("Algebra", "Solve linear and quadratic equations for unknown values."),
    GEOMETRY("Geometry", "Find area, perimeter, surface area and volume of shapes."),
    STATISTICS("Statistics", "Summarise data with averages, medians and standard deviation."),
    PROBABILITY("Probability", "Count combinations and find the likelihood of events."),
    PHYSICS("Physics", "Calculate speed, acceleration, force and energy."),
    COMPUTING("Computing", "Convert binary, decimal and hexadecimal values. Compare bits."),
    ADVANCED("Advanced Mathematics", "Work with matrices and complex numbers, and plot functions.")
}

@Composable
fun StudyScienceScreen() {
    var topic by remember { mutableStateOf<StudyTopic?>(null) }
    if (topic == null) {
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp),
            contentPadding = PaddingValues(top = 10.dp, bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            item {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Icon(Icons.Default.School, null, tint = MaterialTheme.colorScheme.primary)
                    Text("Study & Science", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
                }
                Text("Explore study helpers and science calculators.", color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            items(StudyTopic.values().size) { index ->
                val item = StudyTopic.values()[index]
                Surface(
                    modifier = Modifier.fillMaxWidth().clickable { topic = item },
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f)
                ) {
                    Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        Column(Modifier.weight(1f)) {
                            Text(item.title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                            Text(item.detail, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        Icon(Icons.Default.ChevronRight, "Open ${item.title}")
                    }
                }
            }
        }
    } else {
        Column(Modifier.fillMaxSize().padding(horizontal = 16.dp, vertical = 8.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = { topic = null }) { Icon(Icons.Default.ArrowBack, "Back to Study & Science") }
                Text(topic!!.title, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
            }
            Column(Modifier.weight(1f).padding(top = 8.dp).verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                when (topic!!) {
                    StudyTopic.EDUCATION -> EducationTools()
                    StudyTopic.NUMBER -> NumberTools()
                    StudyTopic.ALGEBRA -> AlgebraTools()
                    StudyTopic.GEOMETRY -> GeometryTools()
                    StudyTopic.STATISTICS -> StatisticsTools()
                    StudyTopic.PROBABILITY -> ProbabilityTools()
                    StudyTopic.PHYSICS -> PhysicsTools()
                    StudyTopic.COMPUTING -> ComputingTools()
                    StudyTopic.ADVANCED -> AdvancedMathTools()
                }
            }
        }
    }
}

@Composable
private fun StudyField(label: String, value: String, numeric: Boolean = true, onValueChange: (String) -> Unit) {
    OutlinedTextField(
        value = value,
        onValueChange = { input -> onValueChange(if (numeric) input.filter { it.isDigit() || it == '.' || it == '-' } else input) },
        label = { Text(label) },
        modifier = Modifier.fillMaxWidth(),
        singleLine = true,
        keyboardOptions = KeyboardOptions(keyboardType = if (numeric) KeyboardType.Decimal else KeyboardType.Text)
    )
}

@Composable
private fun StudyResult(title: String, value: String, note: String = "") {
    ElevatedCard(Modifier.fillMaxWidth()) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(5.dp)) {
            Text(title, style = MaterialTheme.typography.labelLarge)
            Text(value, style = MaterialTheme.typography.headlineSmall, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
            if (note.isNotBlank()) Text(note, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

@Composable
private fun StudyChoices(values: List<String>, selected: String, onSelected: (String) -> Unit) {
    Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState())) {
        values.forEach { choice ->
            FilterChip(selected = choice == selected, onClick = { onSelected(choice) }, label = { Text(choice) })
        }
    }
}

@Composable
private fun EducationTools() {
    var mode by remember { mutableStateOf("GPA") }
    var current by remember { mutableStateOf("3.2") }; var credits by remember { mutableStateOf("60") }
    var target by remember { mutableStateOf("3.5") }; var next by remember { mutableStateOf("15") }
    var attended by remember { mutableStateOf("42") }; var held by remember { mutableStateOf("50") }; var goal by remember { mutableStateOf("75") }
    StudyChoices(listOf("GPA", "Attendance"), mode) { mode = it }
    if (mode == "GPA") {
        StudyField("Current GPA", current) { current = it }; StudyField("Credits completed", credits) { credits = it }
        StudyField("Target cumulative GPA", target) { target = it }; StudyField("Credits in next term", next) { next = it }
        val c = credits.toDoubleOrNull() ?: 0.0; val n = next.toDoubleOrNull() ?: 0.0
        val required = if (n > 0) ((target.toDoubleOrNull() ?: 0.0) * (c + n) - (current.toDoubleOrNull() ?: 0.0) * c) / n else 0.0
        StudyResult("GPA needed next term", "%.2f".format(java.util.Locale.US, required), if (required > 4.0) "This target is above a 4.0 scale for the entered credits." else "Assumes the same GPA scale and credit-weighted grade points.")
    } else {
        StudyField("Classes attended", attended) { attended = it }; StudyField("Classes held so far", held) { held = it }; StudyField("Target attendance (%)", goal) { goal = it }
        val a = attended.toDoubleOrNull() ?: 0.0; val h = held.toDoubleOrNull() ?: 0.0; val g = (goal.toDoubleOrNull() ?: 0.0).coerceIn(0.0, 100.0)
        val needed = if (g < 100) ceil(((g / 100 * h - a) / (1 - g / 100)).coerceAtLeast(0.0)) else if (a >= h) 0.0 else Double.POSITIVE_INFINITY
        StudyResult("Classes to attend consecutively", if (needed.isFinite()) "${needed.toInt()}" else "Not reachable", "Current attendance is ${if (h > 0) "%.1f".format(java.util.Locale.US, a / h * 100) else "0.0"}%.")
    }
}

private fun gcd(a: Long, b: Long): Long {
    var x = a.absoluteValue; var y = b.absoluteValue
    while (y != 0L) { val r = x % y; x = y; y = r }
    return if (x == 0L) 1L else x
}

@Composable
private fun NumberTools() {
    var numerator by remember { mutableStateOf("24") }; var denominator by remember { mutableStateOf("36") }; var number by remember { mutableStateOf("36") }; var other by remember { mutableStateOf("48") }
    StudyField("Fraction numerator", numerator) { numerator = it }; StudyField("Fraction denominator", denominator) { denominator = it }
    val n = numerator.toLongOrNull() ?: 0L; val d = denominator.toLongOrNull() ?: 1L; val divisor = gcd(n, d)
    StudyResult("Simplified fraction", if (d == 0L) "Undefined" else "${n / divisor}/${d / divisor}")
    StudyField("First integer", number) { number = it }; StudyField("Second integer", other) { other = it }
    val x = number.toLongOrNull() ?: 0L; val y = other.toLongOrNull() ?: 0L; val g = gcd(x, y)
    val lcm = if (x == 0L || y == 0L) 0L else runCatching { (x / g) * y }.getOrDefault(0L).absoluteValue
    fun factors(value: Long): String = if (value == 0L || value.absoluteValue > 1_000_000) "Enter a non-zero integer below one million in magnitude" else (1L..value.absoluteValue).filter { value.absoluteValue % it == 0L }.joinToString(", ")
    StudyResult("Greatest common factor", "$g", "Least common multiple: $lcm")
    StudyResult("Factors of ${x}", factors(x)); StudyResult("Factors of ${y}", factors(y))
}

@Composable
private fun AlgebraTools() {
    var mode by remember { mutableStateOf("Linear") }; var a by remember { mutableStateOf("2") }; var b by remember { mutableStateOf("4") }; var c by remember { mutableStateOf("10") }
    StudyChoices(listOf("Linear", "Quadratic"), mode) { mode = it }
    if (mode == "Linear") {
        Text("Solve ax + b = c", color = MaterialTheme.colorScheme.onSurfaceVariant)
        StudyField("a", a) { a = it }; StudyField("b", b) { b = it }; StudyField("c", c) { c = it }
        val av = a.toDoubleOrNull() ?: 0.0; val bv = b.toDoubleOrNull() ?: 0.0; val cv = c.toDoubleOrNull() ?: 0.0
        StudyResult("Solution for x", if (av == 0.0) if (bv == cv) "Any value" else "No solution" else "%.6g".format(java.util.Locale.US, (cv - bv) / av))
    } else {
        Text("Solve ax² + bx + c = 0", color = MaterialTheme.colorScheme.onSurfaceVariant)
        StudyField("a", a) { a = it }; StudyField("b", b) { b = it }; StudyField("c", c) { c = it }
        val av = a.toDoubleOrNull() ?: 0.0; val bv = b.toDoubleOrNull() ?: 0.0; val cv = c.toDoubleOrNull() ?: 0.0; val disc = bv * bv - 4 * av * cv
        val roots = when { av == 0.0 -> "a must not be zero"; disc >= 0 -> "${"%.5g".format(java.util.Locale.US, (-bv + sqrt(disc)) / (2 * av))}, ${"%.5g".format(java.util.Locale.US, (-bv - sqrt(disc)) / (2 * av))}"; else -> "${"%.5g".format(java.util.Locale.US, -bv / (2 * av))} ± ${"%.5g".format(java.util.Locale.US, sqrt(-disc) / (2 * av))}i" }
        StudyResult("Roots", roots, "Discriminant = ${"%.5g".format(java.util.Locale.US, disc)}")
    }
}

private data class ShapeInputs(val labels: List<String>, val defaults: List<String>)

private val geometryInputs = linkedMapOf(
    "Square" to ShapeInputs(listOf("Side"), listOf("5")),
    "Rectangle" to ShapeInputs(listOf("Length", "Width"), listOf("8", "5")),
    "Triangle" to ShapeInputs(listOf("Base", "Height", "Side a", "Side c"), listOf("6", "4", "5", "5")),
    "Circle" to ShapeInputs(listOf("Radius"), listOf("5")),
    "Semicircle" to ShapeInputs(listOf("Radius"), listOf("5")),
    "Sector" to ShapeInputs(listOf("Radius", "Angle (degrees)"), listOf("5", "90")),
    "Parallelogram" to ShapeInputs(listOf("Side a", "Base b", "Height on b"), listOf("4", "6", "3")),
    "Rhombus" to ShapeInputs(listOf("Diagonal p", "Diagonal q", "Side a"), listOf("6", "8", "5")),
    "Trapezium" to ShapeInputs(listOf("Parallel side a", "Parallel side b", "Height", "Side c", "Side d"), listOf("4", "10", "4", "5", "5")),
    "Kite" to ShapeInputs(listOf("Diagonal p", "Diagonal q", "Side a", "Side b"), listOf("6", "8", "5", "5")),
    "Regular polygon" to ShapeInputs(listOf("Number of sides", "Side length"), listOf("6", "5")),
    "Ellipse" to ShapeInputs(listOf("Semi-axis a", "Semi-axis b"), listOf("6", "4")),
    "Cube" to ShapeInputs(listOf("Side a"), listOf("5")),
    "Cuboid" to ShapeInputs(listOf("Length", "Width", "Height"), listOf("8", "5", "3")),
    "Cylinder" to ShapeInputs(listOf("Radius", "Height"), listOf("4", "7")),
    "Cone" to ShapeInputs(listOf("Radius", "Height"), listOf("3", "4")),
    "Sphere" to ShapeInputs(listOf("Radius"), listOf("5")),
    "Hemisphere" to ShapeInputs(listOf("Radius"), listOf("5")),
    "Square pyramid" to ShapeInputs(listOf("Base side a", "Height"), listOf("6", "4")),
    "Triangular prism" to ShapeInputs(
        listOf("Triangle side a", "Base b", "Triangle side c", "Height on b", "Prism length"),
        listOf("3", "4", "5", "3", "10")
    )
)

private val solidShapes = listOf(
    "Cube", "Cuboid", "Cylinder", "Cone", "Sphere", "Hemisphere", "Square pyramid", "Triangular prism"
)

@Composable
private fun GeometryTools() {
    var shape by remember { mutableStateOf("Rectangle") }
    val dimension = if (shape in solidShapes) "3D shapes" else "2D shapes"
    StudyChoices(listOf("2D shapes", "3D shapes"), dimension) {
        shape = if (it == "3D shapes") "Cube" else "Rectangle"
    }
    val shapes = if (dimension == "3D shapes") solidShapes else geometryInputs.keys.filterNot { it in solidShapes }
    StudyChoices(shapes, shape) { shape = it }
    val spec = geometryInputs.getValue(shape)
    val entries = remember(shape) { mutableStateListOf(*spec.defaults.toTypedArray()) }
    spec.labels.forEachIndexed { index, label ->
        StudyField(label, entries[index]) { entries[index] = it }
    }
    val values = entries.map { it.toDoubleOrNull() }
    if (values.any { it == null || !it.isFinite() || it <= 0.0 }) {
        StudyResult("Geometry", "Enter positive values")
        return
    }
    val v = values.map { it!! }
    val a = v[0]
    val b = v.getOrElse(1) { 0.0 }
    val c = v.getOrElse(2) { 0.0 }
    val d = v.getOrElse(3) { 0.0 }
    val e = v.getOrElse(4) { 0.0 }
    fun fmt(number: Double) = "%.4f".format(java.util.Locale.US, number)
    if (shape == "Triangular prism" && (a + b <= c || a + c <= b || b + c <= a)) {
        StudyResult("Geometry", "Triangle sides must satisfy the triangle inequality")
        return
    }
    val solid = when (shape) {
        "Cube" -> Triple(a.pow(3), 6 * a * a, "")
        "Cuboid" -> Triple(a * b * c, 2 * (a * b + a * c + b * c), "")
        "Cylinder" -> Triple(PI * a * a * b, 2 * PI * a * (a + b), "")
        "Cone" -> {
            val slant = hypot(a, b)
            Triple(PI * a * a * b / 3, PI * a * (a + slant), "Slant height: ${fmt(slant)}")
        }
        "Sphere" -> Triple(4 * PI * a.pow(3) / 3, 4 * PI * a * a, "")
        "Hemisphere" -> Triple(2 * PI * a.pow(3) / 3, 3 * PI * a * a, "")
        "Square pyramid" -> {
            val slant = hypot(b, a / 2)
            Triple(a * a * b / 3, a * a + 2 * a * slant, "Slant height: ${fmt(slant)}")
        }
        "Triangular prism" -> Triple(b * d * e / 2, b * d + (a + b + c) * e, "")
        else -> null
    }
    if (solid != null) {
        StudyResult("Volume", fmt(solid.first), "Total surface area: ${fmt(solid.second)}")
        if (solid.third.isNotEmpty()) Text(solid.third, color = MaterialTheme.colorScheme.onSurfaceVariant)
        return
    }
    if (shape == "Sector" && b > 360 || shape == "Regular polygon" && (a < 3 || a > 10000 || a % 1.0 != 0.0)) {
        StudyResult("Geometry", if (shape == "Sector") "Angle must be at most 360°" else "Enter a whole number of sides from 3 to 10000")
        return
    }
    val (area, perimeter) = when (shape) {
        "Square" -> a * a to 4 * a
        "Rectangle" -> a * b to 2 * (a + b)
        "Triangle" -> a * b / 2 to a + c + d
        "Circle" -> PI * a * a to 2 * PI * a
        "Semicircle" -> PI * a * a / 2 to PI * a + 2 * a
        "Sector" -> b / 360 * PI * a * a to 2 * a + b / 360 * 2 * PI * a
        "Parallelogram" -> b * c to 2 * (a + b)
        "Rhombus" -> a * b / 2 to 4 * c
        "Trapezium" -> (a + b) * c / 2 to a + b + d + e
        "Kite" -> a * b / 2 to 2 * (c + d)
        "Regular polygon" -> a * b * b / (4 * tan(PI / a)) to a * b
        "Ellipse" -> PI * a * b to PI * (3 * (a + b) - sqrt((3 * a + b) * (a + 3 * b)))
        else -> 0.0 to 0.0
    }
    StudyResult("Area", fmt(area), "${if (shape == "Ellipse") "Approximate perimeter" else "Perimeter"}: ${fmt(perimeter)}")
}

@Composable
private fun StatisticsTools() {
    var input by remember { mutableStateOf("12, 15, 18, 18, 21, 24") }
    StudyField("Data values, separated by commas", input, numeric = false) { input = it }
    val data = input.split(',', ' ', '\n', '\t').mapNotNull { it.trim().toDoubleOrNull() }.sorted()
    if (data.isEmpty()) StudyResult("Summary", "Enter one or more numbers") else {
        val mean = data.average(); val median = if (data.size % 2 == 1) data[data.size / 2] else (data[data.size / 2 - 1] + data[data.size / 2]) / 2
        val sd = sqrt(data.sumOf { (it - mean).pow(2) } / data.size)
        StudyResult("Mean", "%.4f".format(java.util.Locale.US, mean), "${data.size} values")
        StudyResult("Median", "%.4f".format(java.util.Locale.US, median), "Minimum ${data.first()} • Maximum ${data.last()}")
        StudyResult("Population standard deviation", "%.4f".format(java.util.Locale.US, sd))
    }
}

@Composable
private fun ProbabilityTools() {
    var favorable by remember { mutableStateOf("3") }; var total by remember { mutableStateOf("10") }; var nText by remember { mutableStateOf("10") }; var rText by remember { mutableStateOf("3") }
    StudyField("Favorable outcomes", favorable) { favorable = it }; StudyField("Total equally likely outcomes", total) { total = it }
    val fav = favorable.toDoubleOrNull() ?: 0.0; val all = total.toDoubleOrNull() ?: 0.0; val p = if (all > 0) fav / all else 0.0
    StudyResult("Probability", "${"%.2f".format(java.util.Locale.US, p * 100)}%", "P(event) = favorable outcomes ÷ total outcomes${if (fav > all) " • Favorable count exceeds total" else ""}")
    StudyField("Items n", nText) { nText = it }; StudyField("Choose r", rText) { rText = it }
    val n = nText.toIntOrNull() ?: 0; val r = rText.toIntOrNull() ?: 0
    val combinations = if (n in 0..1000 && r in 0..n) (1..min(r, n - r)).fold(1.0) { acc, i -> acc * (n - min(r, n - r) + i) / i } else 0.0
    StudyResult("Combinations nCr", if (n in 0..1000 && r in 0..n) "%.0f".format(java.util.Locale.US, combinations) else "Enter 0 ≤ r ≤ n ≤ 1000")
}

@Composable
private fun PhysicsTools() {
    var mode by remember { mutableStateOf("Speed") }; var first by remember { mutableStateOf("100") }; var second by remember { mutableStateOf("20") }
    StudyChoices(listOf("Speed", "Acceleration", "Force", "Energy"), mode) { mode = it }
    val labels = when (mode) { "Speed" -> listOf("Distance (m)", "Time (s)"); "Acceleration" -> listOf("Change in velocity (m/s)", "Time (s)"); "Force" -> listOf("Mass (kg)", "Acceleration (m/s²)"); else -> listOf("Mass (kg)", "Speed (m/s)") }
    StudyField(labels[0], first) { first = it }; StudyField(labels[1], second) { second = it }
    val a = first.toDoubleOrNull() ?: 0.0; val b = second.toDoubleOrNull() ?: 0.0
    val (result, unit, formula) = when (mode) { "Speed" -> Triple(if (b != 0.0) a / b else 0.0, "m/s", "v = distance ÷ time"); "Acceleration" -> Triple(if (b != 0.0) a / b else 0.0, "m/s²", "a = change in velocity ÷ time"); "Force" -> Triple(a * b, "N", "F = mass × acceleration"); else -> Triple(0.5 * a * b * b, "J", "KE = ½ × mass × speed²") }
    StudyResult(mode, "${"%.5g".format(java.util.Locale.US, result)} $unit", formula)
}

@Composable
private fun ComputingTools() {
    var aText by remember { mutableStateOf("42") }; var bText by remember { mutableStateOf("15") }; var base by remember { mutableStateOf("Decimal") }
    StudyChoices(listOf("Decimal", "Binary", "Hex"), base) { base = it }
    StudyField("First value", aText, numeric = base == "Decimal") { aText = it }
    StudyField("Second value", bText, numeric = base == "Decimal") { bText = it }
    fun parse(value: String): Long? = runCatching { when (base) { "Binary" -> value.trim().removePrefix("0b").toLong(2); "Hex" -> value.trim().removePrefix("0x").toLong(16); else -> value.trim().toLong() } }.getOrNull()
    fun asBase(value: Long, radix: Int, prefix: String = "") = prefix + java.lang.Long.toUnsignedString(value, radix).uppercase()
    val a = parse(aText); val b = parse(bText)
    if (a == null || b == null) StudyResult("Conversion", "Enter valid values for the selected base") else {
        StudyResult("First value", "${a}", "Binary ${asBase(a, 2, "0b")} • Hex ${asBase(a, 16, "0x")}")
        StudyResult("Second value", "${b}", "Binary ${asBase(b, 2, "0b")} • Hex ${asBase(b, 16, "0x")}")
        StudyResult("Bit comparison", "XOR ${asBase(a xor b, 2, "0b")}", "${java.lang.Long.bitCount(a xor b)} differing bits • AND ${asBase(a and b, 2, "0b")}")
    }
}

@Composable
private fun AdvancedMathTools() {
    var mode by remember { mutableStateOf("Matrices") }
    StudyChoices(listOf("Matrices", "Complex", "Plot"), mode) { mode = it }
    when (mode) {
        "Matrices" -> MatrixTool()
        "Complex" -> ComplexTool()
        else -> FunctionPlotTool()
    }
}

@Composable
private fun MatrixTool() {
    var aText by remember { mutableStateOf("1, 2, 3, 4") }; var bText by remember { mutableStateOf("5, 6, 7, 8") }
    StudyField("Matrix A (four row-major values)", aText, numeric = false) { aText = it }
    StudyField("Matrix B (four row-major values)", bText, numeric = false) { bText = it }
    fun matrix(text: String) = text.split(',', ' ', ';').mapNotNull { it.toDoubleOrNull() }.takeIf { it.size == 4 }
    val a = matrix(aText); val b = matrix(bText)
    if (a == null || b == null) StudyResult("2 × 2 matrices", "Enter four values for each matrix") else {
        val detA = a[0] * a[3] - a[1] * a[2]; val detB = b[0] * b[3] - b[1] * b[2]
        val product = listOf(a[0]*b[0]+a[1]*b[2], a[0]*b[1]+a[1]*b[3], a[2]*b[0]+a[3]*b[2], a[2]*b[1]+a[3]*b[3])
        StudyResult("Determinants", "det(A) = ${"%.4g".format(java.util.Locale.US, detA)}", "det(B) = ${"%.4g".format(java.util.Locale.US, detB)}")
        StudyResult("A × B", "[${product[0]}, ${product[1]}]", "[${product[2]}, ${product[3]}]")
    }
}

@Composable
private fun ComplexTool() {
    var ar by remember { mutableStateOf("3") }; var ai by remember { mutableStateOf("2") }; var br by remember { mutableStateOf("1") }; var bi by remember { mutableStateOf("4") }
    StudyField("First real part", ar) { ar = it }; StudyField("First imaginary part", ai) { ai = it }
    StudyField("Second real part", br) { br = it }; StudyField("Second imaginary part", bi) { bi = it }
    val x = ar.toDoubleOrNull() ?: 0.0; val y = ai.toDoubleOrNull() ?: 0.0; val u = br.toDoubleOrNull() ?: 0.0; val v = bi.toDoubleOrNull() ?: 0.0
    StudyResult("Addition", formatComplex(x + u, y + v))
    StudyResult("Multiplication", formatComplex(x * u - y * v, x * v + y * u), "First magnitude ${"%.4f".format(java.util.Locale.US, hypot(x, y))}")
}

private fun formatComplex(real: Double, imaginary: Double) = "${"%.4g".format(java.util.Locale.US, real)} ${if (imaginary < 0) "−" else "+"} ${"%.4g".format(java.util.Locale.US, abs(imaginary))}i"

@Composable
private fun FunctionPlotTool() {
    var function by remember { mutableStateOf("x²") }
    StudyChoices(listOf("x²", "sin(x)", "x"), function) { function = it }
    val points = (0..200).map { i ->
        val x = -5.0 + i * 0.05
        val y = when (function) { "sin(x)" -> sin(x); "x" -> x; else -> x * x }
        x.toFloat() to y.toFloat()
    }
    val axisColor = MaterialTheme.colorScheme.outline
    val curveColor = MaterialTheme.colorScheme.primary
    Canvas(Modifier.fillMaxWidth().height(240.dp).background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f), RoundedCornerShape(14.dp))) {
        val xScale = size.width / 10f; val yScale = size.height / if (function == "x²") 26f else 12f
        val origin = Offset(size.width / 2, size.height / 2)
        drawLine(axisColor, Offset(0f, origin.y), Offset(size.width, origin.y), strokeWidth = 1f)
        drawLine(axisColor, Offset(origin.x, 0f), Offset(origin.x, size.height), strokeWidth = 1f)
        val path = Path()
        points.forEachIndexed { index, (x, y) ->
            val point = Offset(origin.x + x * xScale, origin.y - y * yScale)
            if (index == 0) path.moveTo(point.x, point.y) else path.lineTo(point.x, point.y)
        }
        drawPath(path, curveColor, style = Stroke(width = 3f))
    }
    StudyResult("Function", "y = $function", "Plot range −5 ≤ x ≤ 5")
}
