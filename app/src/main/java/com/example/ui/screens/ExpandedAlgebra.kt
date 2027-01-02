package com.example.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.*
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.unit.dp
import com.example.math.*
import kotlin.math.*

@Composable
internal fun ExpandedAlgebraTools() {
    var mode by remember { mutableStateOf("Linear") }
    StudyChoices(listOf("Linear", "Quadratic", "Systems", "Evaluate", "Ratios", "Expand",
        "Factor", "Inequalities", "Sequences", "Powers & logs", "Polynomials", "Matrices"), mode) { mode = it }
    key(mode) {
        when (mode) {
            "Linear" -> LinearAlgebraTool()
            "Quadratic" -> QuadraticAlgebraTool()
            "Systems" -> SystemAlgebraTool()
            "Evaluate" -> EvaluateAlgebraTool()
            "Ratios" -> RatioAlgebraTool()
            "Expand", "Factor", "Polynomials" -> PolynomialAlgebraTool(mode)
            "Inequalities" -> InequalityAlgebraTool()
            "Sequences" -> SequenceAlgebraTool()
            "Powers & logs" -> PowerAlgebraTool()
            "Matrices" -> MatrixAlgebraTool()
        }
    }
}

@Composable
private fun algebraFields(labels: List<String>, defaults: List<String>): List<Double>? {
    val fields = remember { mutableStateListOf(*defaults.toTypedArray()) }
    labels.forEachIndexed { i, label -> StudyField(label, fields[i]) { fields[i] = it } }
    val numbers = fields.map { it.toDoubleOrNull() }
    return if (numbers.any { it == null || !it.isFinite() }) null else numbers.map { it!! }
}

@Composable
private fun invalid(message: String = "Enter valid numbers") {
    StudyResult("Input needed", message)
}

@Composable
private fun LinearAlgebraTool() {
    Text("Solve ax + b = c")
    val v = algebraFields(listOf("a", "b", "c"), listOf("2", "4", "10")) ?: return invalid()
    val (a, b, c) = v
    if (a == 0.0) {
        StudyResult("Solution", if (b == c) "All real numbers" else "No solution", "The coefficient of x is zero.")
    } else {
        StudyResult("Step 1", "ax = c - b", "Substitute: " + number(a) + "x = " + number(c - b))
        StudyResult("Step 2 · Divide by a", "x = " + number((c - b) / a))
    }
}

@Composable
private fun QuadraticAlgebraTool() {
    Text("Solve ax² + bx + c = 0")
    val v = algebraFields(listOf("a", "b", "c"), listOf("1", "-5", "6")) ?: return invalid()
    val (a, b, c) = v
    if (a == 0.0) return invalid("For a quadratic, a must be non-zero")
    val d = b * b - 4 * a * c
    if (!d.isFinite()) return invalid("Values are too large")
    StudyResult("Discriminant", number(d), "D = b² - 4ac")
    val roots = if (d >= 0) {
        "x = " + number((-b + sqrt(d)) / (2 * a)) + ", " + number((-b - sqrt(d)) / (2 * a))
    } else {
        "x = " + number(-b / (2 * a)) + " ± " + number(sqrt(-d) / abs(2 * a)) + "i"
    }
    StudyResult("Quadratic formula", roots, "x = (-b ± sqrt(D)) / (2a)")
    val h = -b / (2 * a)
    StudyResult("Vertex", "(" + number(h) + ", " + number(a * h * h + b * h + c) + ")")
}

@Composable
private fun SystemAlgebraTool() {
    var size by remember { mutableIntStateOf(2) }
    StudyChoices(listOf("2 variables", "3 variables"), "$size variables") { size = if (it.startsWith("2")) 2 else 3 }
    key(size) {
        val defaults = if (size == 2) listOf("2, 1, 5", "1, -1, 1")
            else listOf("1, 1, 1, 6", "2, -1, 1, 3", "1, 2, -1, 2")
        val rows = remember { mutableStateListOf(*defaults.toTypedArray()) }
        Text("Enter coefficients followed by the constant. Example: 2, 1, 5 means 2x + y = 5.")
        rows.forEachIndexed { i, value ->
            StudyField("Equation " + (i + 1), value, numeric = false) { rows[i] = it }
        }
        val parsed = rows.map { parseNumbers(it) }
        if (parsed.any { it == null || it.size != size + 1 }) {
            invalid("Enter " + (size + 1) + " numbers per equation")
        } else {
            val solution = solveLinearSystem(parsed.map { it!! })
            val answer = if (solution.values.isEmpty()) solution.status
                else solution.values.mapIndexed { i, x -> "xyz"[i] + " = " + number(x) }.joinToString(", ")
            StudyResult("Solution", answer, solution.status)
            if (solution.steps.isNotEmpty()) StudyResult("Row reduction steps", solution.steps.joinToString("\n"))
        }
    }
}

private fun parseNumbers(text: String): List<Double>? {
    val tokens = text.trim().split(Regex("[,\\s]+")).filter { it.isNotEmpty() }
    if (tokens.isEmpty()) return null
    val values = tokens.map { it.toDoubleOrNull() }
    return if (values.any { it == null || !it.isFinite() }) null else values.map { it!! }
}

@Composable
private fun EvaluateAlgebraTool() {
    var expression by remember { mutableStateOf("2*x + y^2") }
    var assignments by remember { mutableStateOf("x=3, y=2") }
    StudyField("Expression", expression, numeric = false) { expression = it }
    StudyField("Variable values", assignments, numeric = false) { assignments = it }
    val result = runCatching {
        val variables = assignments.split(',').filter { it.isNotBlank() }.associate { entry ->
            val parts = entry.split('=')
            require(parts.size == 2 && parts[0].trim().matches(Regex("[a-zA-Z]"))) { "Use x=3, y=2" }
            val value = parts[1].trim().toDoubleOrNull()?.takeIf { it.isFinite() } ?: error("Invalid variable value")
            parts[0].trim() to value
        }
        require(expression.matches(Regex("[0-9a-zA-Z+*/^().\\-\\s]+"))) { "Use numbers, variables and arithmetic operators" }
        val substituted = Regex("[a-zA-Z]+").replace(expression) { match ->
            val value = variables[match.value] ?: error("Unknown variable " + match.value)
            "(" + value.toString() + ")"
        }
        ExpressionEvaluator.evaluate(substituted).getOrThrow()
    }
    result.fold({ StudyResult("Value", number(it)) }, { invalid(it.message ?: "Invalid expression") })
}

@Composable
private fun RatioAlgebraTool() {
    var mode by remember { mutableStateOf("Ratio") }
    StudyChoices(listOf("Ratio", "Percentage", "Proportion"), mode) { mode = it }
    key(mode) {
        when (mode) {
            "Ratio" -> {
                val v = algebraFields(listOf("First value", "Second value"), listOf("12", "18")) ?: return@key invalid()
                val (a, b) = v
                if (a < 0 || b < 0 || a + b == 0.0) return@key invalid("Use non-negative values, not both zero")
                if (a == a.toLong().toDouble() && b == b.toLong().toDouble() && a < 1e15 && b < 1e15) {
                    var x = a.toLong(); var y = b.toLong()
                    while (y != 0L) { val r = x % y; x = y; y = r }
                    StudyResult("Simplified ratio", (a.toLong() / x).toString() + " : " + (b.toLong() / x))
                } else StudyResult("Ratio", number(a) + " : " + number(b), if (b != 0.0) "First / second = " + number(a / b) else "Second value is zero")
            }
            "Percentage" -> {
                val v = algebraFields(listOf("Percentage", "Amount"), listOf("15", "200")) ?: return@key invalid()
                StudyResult("Percentage of amount", number(v[0] * v[1] / 100))
            }
            else -> {
                val v = algebraFields(listOf("a", "b", "c"), listOf("2", "3", "4")) ?: return@key invalid()
                if (v[0] == 0.0 || v[1] == 0.0 || v[2] == 0.0) return@key invalid("Use non-zero values for a, b and c")
                StudyResult("a / b = c / x", "x = " + number(v[1] * v[2] / v[0]), "Cross multiply: ax = bc")
            }
        }
    }
}

@Composable
private fun InequalityAlgebraTool() {
    var relation by remember { mutableStateOf("<") }
    Text("Solve ax + b " + relation + " c")
    StudyChoices(listOf("<", "≤", ">", "≥"), relation) { relation = it }
    val v = algebraFields(listOf("a", "b", "c"), listOf("2", "1", "7")) ?: return invalid()
    val (a, b, c) = v
    if (a == 0.0) {
        val trueForAll = when (relation) { "<" -> b < c; "≤" -> b <= c; ">" -> b > c; else -> b >= c }
        StudyResult("Solution", if (trueForAll) "All real numbers" else "No solution")
        return
    }
    val op = if (a > 0) relation else when (relation) { "<" -> ">"; "≤" -> "≥"; ">" -> "<"; else -> "≤" }
    val bound = (c - b) / a
    StudyResult("Solution", "x " + op + " " + number(bound),
        "Subtract b, then divide by a." + if (a < 0) " Reverse the inequality when dividing by a negative." else "")
    val color = MaterialTheme.colorScheme.primary
    val axis = MaterialTheme.colorScheme.outline
    val left = op == "<" || op == "≤"
    val closed = op == "≤" || op == "≥"
    Canvas(Modifier.fillMaxWidth().height(50.dp)) {
        val y = size.height / 2
        val mid = size.width / 2
        drawLine(axis, Offset(8f, y), Offset(size.width - 8f, y), 2.dp.toPx())
        drawLine(color, Offset(mid, y), Offset(if (left) 8f else size.width - 8f, y), 4.dp.toPx())
        drawCircle(color, 7.dp.toPx(), Offset(mid, y))
        if (!closed) drawCircle(androidx.compose.ui.graphics.Color.White, 4.dp.toPx(), Offset(mid, y))
    }
    Text("Number line boundary: " + number(bound) + if (closed) " (included)" else " (excluded)")
}

@Composable
private fun SequenceAlgebraTool() {
    var type by remember { mutableStateOf("Arithmetic") }
    StudyChoices(listOf("Arithmetic", "Geometric"), type) { type = it }
    val v = algebraFields(listOf("First term", if (type == "Arithmetic") "Common difference" else "Common ratio", "Term number n"),
        listOf("2", "3", "5")) ?: return invalid()
    val (a, d, n) = v
    if (n != floor(n) || n !in 1.0..1000.0) return invalid("Use a whole n from 1 to 1000")
    val term = if (type == "Arithmetic") a + (n - 1) * d else a * d.pow(n - 1)
    val sum = if (type == "Arithmetic") n * (2 * a + (n - 1) * d) / 2
        else if (d == 1.0) a * n else a * (1 - d.pow(n)) / (1 - d)
    if (!term.isFinite() || !sum.isFinite()) return invalid("Result is outside the supported range")
    StudyResult("Term n", number(term), if (type == "Arithmetic") "a + (n - 1)d" else "a × r^(n - 1)")
    StudyResult("Sum of first n terms", number(sum))
}

@Composable
private fun PowerAlgebraTool() {
    var type by remember { mutableStateOf("Power") }
    StudyChoices(listOf("Power", "Logarithm", "Solve exponential"), type) { type = it }
    val v = algebraFields(listOf("Base", if (type == "Power") "Exponent" else "Value"), listOf("2", if (type == "Power") "3" else "8"))
        ?: return invalid()
    val (base, value) = v
    if (type != "Power" && (base <= 0 || base == 1.0 || value <= 0))
        return invalid("Logarithms require base > 0, base ≠ 1 and value > 0")
    val result = if (type == "Power") base.pow(value) else ln(value) / ln(base)
    if (!result.isFinite()) return invalid("No finite real result")
    StudyResult(if (type == "Solve exponential") "x in base^x = value" else "Result", number(result),
        if (type == "Power") "base^exponent" else "log(value) / log(base)")
}

@Composable
private fun PolynomialAlgebraTool(mode: String) {
    var first by remember { mutableStateOf(if (mode == "Expand") "(x+2)(x-3)" else "x^2-5x+6") }
    var second by remember { mutableStateOf("x-2") }
    var operation by remember { mutableStateOf("Add") }
    Text("Use x, +, -, *, /, parentheses and non-negative integer powers (^).")
    StudyField(if (mode == "Polynomials") "Polynomial A" else "Expression in x", first, numeric = false) { first = it }
    if (mode == "Polynomials") {
        StudyChoices(listOf("Add", "Subtract", "Multiply", "Divide", "Roots"), operation) { operation = it }
        if (operation != "Roots") StudyField("Polynomial B", second, numeric = false) { second = it }
    }
    val result = runCatching {
        val a = Polynomial.parse(first)
        if (mode == "Expand") StudyOutput("Expanded form", a.display())
        else if (mode == "Factor") {
            require(!a.isZero) { "The zero polynomial has no unique factorisation" }
            var residual = a
            val factors = mutableListOf<String>()
            for (root in a.realRoots()) {
                val divisor = Polynomial.of(listOf(-root, 1.0))
                while (residual.degree > 0) {
                    val (q, r) = residual.divide(divisor)
                    if (abs(r.coefficients[0]) > 1e-7 * max(1.0, residual.coefficients.maxOf { abs(it) })) break
                    factors.add("(x " + (if (root >= 0) "- " else "+ ") + number(abs(root)) + ")")
                    residual = q
                }
            }
            val prefix = if (residual.degree == 0 && abs(residual.coefficients[0] - 1) < 1e-9 && factors.isNotEmpty()) ""
                else if (residual.degree == 0) number(residual.coefficients[0]) else "(" + residual.display() + ")"
            StudyOutput("Real factor form", prefix + factors.joinToString(""), "Roots and factors may be approximate.")
        } else if (operation == "Roots") {
            StudyOutput("Distinct real roots", if (a.isZero) "All real numbers" else a.realRoots().joinToString(", ") { number(it) }.ifEmpty { "No real roots found" },
                "Numerical real-root approximation, up to degree 30.")
        } else {
            val b = Polynomial.parse(second)
            when (operation) {
                "Add" -> StudyOutput("A + B", (a + b).display())
                "Subtract" -> StudyOutput("A - B", (a - b).display())
                "Multiply" -> StudyOutput("A × B", (a * b).display())
                else -> {
                    val (q, r) = a.divide(b)
                    StudyOutput("Quotient", q.display(), "Remainder: " + r.display())
                }
            }
        }
    }
    result.fold({ StudyResult(it.title, it.value, it.note) }, { invalid(it.message ?: "Invalid polynomial") })
}

private data class StudyOutput(val title: String, val value: String, val note: String = "")

@Composable
private fun MatrixAlgebraTool() {
    var size by remember { mutableIntStateOf(2) }
    var operation by remember { mutableStateOf("Add") }
    StudyChoices(listOf("2 × 2", "3 × 3"), "$size × $size") { size = if (it.startsWith("2")) 2 else 3 }
    StudyChoices(listOf("Add", "Multiply", "Determinant", "Inverse"), operation) { operation = it }
    key(size) {
        val defaultA = if (size == 2) "1, 2; 3, 4" else "1, 0, 0; 0, 1, 0; 0, 0, 1"
        val defaultB = if (size == 2) "5, 6; 7, 8" else "2, 0, 0; 0, 2, 0; 0, 0, 2"
        var aText by remember { mutableStateOf(defaultA) }
        var bText by remember { mutableStateOf(defaultB) }
        Text("Separate values with commas and rows with semicolons.")
        StudyField("Matrix A", aText, numeric = false) { aText = it }
        if (operation == "Add" || operation == "Multiply") StudyField("Matrix B", bText, numeric = false) { bText = it }
        fun parse(text: String): List<List<Double>>? {
            val rows = text.split(';').map { parseNumbers(it) }
            return if (rows.size == size && rows.all { it != null && it.size == size }) rows.map { it!! } else null
        }
        fun display(m: List<List<Double>>) = m.joinToString("\n") { row -> row.joinToString(", ", "[", "]") { number(it) } }
        val a = parse(aText)
        val b = parse(bText)
        if (a == null || ((operation == "Add" || operation == "Multiply") && b == null)) {
            invalid("Enter a valid " + size + " × " + size + " matrix")
        } else {
            when (operation) {
                "Determinant" -> StudyResult("det(A)", number(determinant(a)))
                "Inverse" -> {
                    val inv = inverse(a)
                    if (inv == null) StudyResult("Inverse", "No inverse", "The matrix is singular.")
                    else StudyResult("A inverse", display(inv))
                }
                "Add" -> StudyResult("A + B", display(List(size) { i -> List(size) { j -> a[i][j] + b!![i][j] } }))
                else -> StudyResult("A × B", display(List(size) { i -> List(size) { j -> (0 until size).sumOf { k -> a[i][k] * b!![k][j] } } }))
            }
        }
    }
}
