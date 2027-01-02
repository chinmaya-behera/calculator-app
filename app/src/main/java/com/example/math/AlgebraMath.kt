package com.example.math

import kotlin.math.*

/** Polynomials use coefficients in ascending order. */
class Polynomial private constructor(val coefficients: List<Double>) {
    val degree get() = coefficients.size - 1
    val isZero get() = coefficients.all { abs(it) < EPS }

    operator fun plus(other: Polynomial): Polynomial = of(List(max(coefficients.size, other.coefficients.size)) {
        coefficients.getOrElse(it) { 0.0 } + other.coefficients.getOrElse(it) { 0.0 }
    })
    operator fun unaryMinus() = of(coefficients.map { -it })
    operator fun minus(other: Polynomial) = this + -other
    operator fun times(other: Polynomial): Polynomial {
        require(degree + other.degree <= 30) { "Polynomial degree must be at most 30" }
        val out = MutableList(degree + other.degree + 1) { 0.0 }
        coefficients.forEachIndexed { i, a -> other.coefficients.forEachIndexed { j, b -> out[i + j] += a * b } }
        return of(out)
    }
    fun pow(n: Int): Polynomial {
        require(n in 0..30) { "Use a whole exponent from 0 to 30" }
        var result = constant(1.0)
        repeat(n) { result *= this }
        return result
    }
    fun divide(divisor: Polynomial): Pair<Polynomial, Polynomial> {
        require(!divisor.isZero) { "Division by zero" }
        var remainder = this
        var quotient = constant(0.0)
        while (!remainder.isZero && remainder.degree >= divisor.degree) {
            val shift = remainder.degree - divisor.degree
            val factor = remainder.coefficients.last() / divisor.coefficients.last()
            val term = of(List(shift) { 0.0 } + factor)
            quotient += term
            // Drop the leading term explicitly to avoid floating point cancellation loops.
            val reduced = (remainder - term * divisor).coefficients
            remainder = of(reduced.take(remainder.degree).ifEmpty { listOf(0.0) })
        }
        return quotient to remainder
    }
    fun value(x: Double) = coefficients.asReversed().fold(0.0) { acc, c -> acc * x + c }
    fun derivative() = if (degree == 0) constant(0.0) else of(coefficients.drop(1).mapIndexed { i, c -> c * (i + 1) })
    fun display(): String {
        if (isZero) return "0"
        return coefficients.indices.reversed().filter { abs(coefficients[it]) >= EPS }.joinToString("") { i ->
            val c = coefficients[i]
            val sign = if (c < 0) " - " else " + "
            val magnitude = if (i > 0 && abs(abs(c) - 1) < EPS) "" else number(abs(c))
            val power = when (i) { 0 -> ""; 1 -> "x"; else -> "x^$i" }
            sign + magnitude + power
        }.removePrefix(" + ").replaceFirst(Regex("^ - "), "-")
    }
    /** Find distinct real roots by splitting at derivative roots and bisecting. */
    fun realRoots(): List<Double> {
        if (degree == 0) return emptyList()
        if (degree == 1) return listOf(-coefficients[0] / coefficients[1])
        val bound = 1 + coefficients.dropLast(1).maxOf { abs(it / coefficients.last()) }
        val critical = derivative().realRoots().filter { it > -bound && it < bound }.sorted()
        val points = listOf(-bound) + critical + bound
        val roots = mutableListOf<Double>()
        fun nearZero(x: Double): Boolean {
            val scale = coefficients.asReversed().fold(0.0) { acc, c -> acc * abs(x) + abs(c) }
            return abs(value(x)) <= 1e-10 * max(1.0, scale)
        }
        points.filter { nearZero(it) }.forEach { roots.add(it) }
        for (i in 0 until points.lastIndex) {
            var lo = points[i]; var hi = points[i + 1]
            if (nearZero(lo) || nearZero(hi) || value(lo).sign == value(hi).sign) continue
            repeat(100) {
                val mid = (lo + hi) / 2
                if (value(lo).sign == value(mid).sign) lo = mid else hi = mid
            }
            roots.add((lo + hi) / 2)
        }
        return roots.sorted().fold(mutableListOf()) { acc, x ->
            if (acc.isEmpty() || abs(acc.last() - x) > 1e-6 * max(1.0, abs(x))) acc.add(x)
            acc
        }
    }
    companion object {
        const val EPS = 1e-12
        fun of(values: List<Double>): Polynomial {
            require(values.all { it.isFinite() }) { "Result is outside the supported range" }
            return Polynomial(values.dropLastWhile { abs(it) < EPS }.ifEmpty { listOf(0.0) })
        }
        fun constant(value: Double) = of(listOf(value))
        fun parse(text: String): Polynomial = PolynomialParser(text).parse()
    }
}

fun number(x: Double): String = if (abs(x) < 1e-10) "0" else "%.8g".format(java.util.Locale.US, x)

private class PolynomialParser(source: String) {
    private val s = source.lowercase().filterNot { it.isWhitespace() }.replace("\u00b2", "^2").replace("\u00b3", "^3")
    private var pos = 0
    private fun peek() = s.getOrNull(pos)
    private fun take(c: Char): Boolean = if (peek() == c) { pos++; true } else false
    fun parse(): Polynomial {
        require(s.length <= 300) { "Expression is too long" }
        val p = sum()
        require(pos == s.length) { "Unexpected character at position ${pos + 1}" }
        return p
    }
    private fun sum(): Polynomial {
        var p = product()
        while (true) p = when {
            take('+') -> p + product()
            take('-') -> p - product()
            else -> return p
        }
    }
    private fun product(): Polynomial {
        var p = unary()
        while (true) p = when {
            take('*') -> p * unary()
            take('/') -> {
                val (q, r) = p.divide(unary())
                require(r.isZero) { "Use Polynomial division for a remainder" }
                q
            }
            peek() == 'x' || peek() == '(' -> p * unary()
            else -> return p
        }
    }
    private fun unary(): Polynomial = when {
        take('+') -> unary()
        take('-') -> -unary()
        else -> power()
    }
    private fun power(): Polynomial {
        val base = atom()
        if (!take('^')) return base
        val start = pos
        while (peek()?.isDigit() == true) pos++
        val exponent = s.substring(start, pos).toIntOrNull() ?: error("Enter a whole exponent")
        return base.pow(exponent)
    }
    private fun atom(): Polynomial {
        if (take('x')) return Polynomial.of(listOf(0.0, 1.0))
        if (take('(')) {
            val p = sum()
            require(take(')')) { "Missing closing parenthesis" }
            return p
        }
        val start = pos
        while (peek()?.let { it.isDigit() || it == '.' } == true) pos++
        return Polynomial.constant(s.substring(start, pos).toDoubleOrNull() ?: error("Expected a number, x or ("))
    }
}

data class LinearSolution(val status: String, val values: List<Double>, val steps: List<String>)

fun solveLinearSystem(rows: List<List<Double>>): LinearSolution {
    val n = rows.size
    require(n in 2..3 && rows.all { it.size == n + 1 && it.all(Double::isFinite) })
    val m = rows.map { it.toMutableList() }.toMutableList()
    val steps = mutableListOf<String>()
    val pivots = mutableListOf<Int>()
    var row = 0
    for (col in 0 until n) {
        val pivot = (row until n).maxByOrNull { abs(m[it][col]) } ?: break
        if (abs(m[pivot][col]) < Polynomial.EPS) continue
        if (pivot != row) {
            val tmp = m[row]; m[row] = m[pivot]; m[pivot] = tmp
            steps.add("Swap R${row + 1} and R${pivot + 1}")
        }
        val scale = m[row][col]
        for (j in col..n) m[row][j] /= scale
        steps.add("R${row + 1} ÷ ${number(scale)}")
        for (i in 0 until n) if (i != row) {
            val factor = m[i][col]
            if (abs(factor) < Polynomial.EPS) continue
            for (j in col..n) m[i][j] -= factor * m[row][j]
            steps.add("R${i + 1} − ${number(factor)} × R${row + 1}")
        }
        pivots.add(col)
        row++
        if (row == n) break
    }
    if (m.any { r -> r.take(n).all { abs(it) < Polynomial.EPS } && abs(r[n]) >= Polynomial.EPS })
        return LinearSolution("No solution", emptyList(), steps)
    if (pivots.size < n) return LinearSolution("Infinitely many solutions", emptyList(), steps)
    val result = MutableList(n) { 0.0 }
    pivots.forEachIndexed { i, col -> result[col] = m[i][n] }
    return LinearSolution("Unique solution", result, steps)
}

fun determinant(matrix: List<List<Double>>): Double {
    require(matrix.isNotEmpty() && matrix.all { it.size == matrix.size })
    if (matrix.size == 1) return matrix[0][0]
    return matrix[0].indices.sumOf { col ->
        val minor = matrix.drop(1).map { row -> row.filterIndexed { j, _ -> j != col } }
        (if (col % 2 == 0) 1 else -1) * matrix[0][col] * determinant(minor)
    }
}

fun inverse(matrix: List<List<Double>>): List<List<Double>>? {
    val n = matrix.size
    if (abs(determinant(matrix)) < Polynomial.EPS) return null
    return List(n) { i -> List(n) { j ->
        val minor = matrix.filterIndexed { r, _ -> r != j }.map { row -> row.filterIndexed { c, _ -> c != i } }
        (if ((i + j) % 2 == 0) 1 else -1) * determinant(minor) / determinant(matrix)
    } }
}
