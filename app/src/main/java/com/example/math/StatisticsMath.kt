package com.example.math

import kotlin.math.*

fun statNumber(value: Double): String {
    if (!value.isFinite()) return "Outside supported range"
    if (value != 0.0 && (abs(value) < 1e-6 || abs(value) >= 1e9))
        return "%.6e".format(java.util.Locale.US, value)
    return number(value)
}

data class StatisticsSummary(
    val count: Int, val sum: Double, val mean: Double, val median: Double,
    val modes: List<Double>, val min: Double, val max: Double,
    val q1: Double, val q3: Double, val populationVariance: Double, val sampleVariance: Double?
) {
    val iqr get() = q3 - q1
}

/** Quartiles use linear interpolation at (n - 1)p (inclusive quantiles). */
fun quantile(sorted: List<Double>, p: Double): Double {
    require(sorted.isNotEmpty() && p in 0.0..1.0)
    val index = (sorted.size - 1) * p
    val lo = floor(index).toInt()
    val hi = ceil(index).toInt()
    return sorted[lo] + (sorted[hi] - sorted[lo]) * (index - lo)
}

fun summarizeStatistics(data: List<Double>): StatisticsSummary {
    require(data.isNotEmpty() && data.all(Double::isFinite))
    val sorted = data.sorted()
    val mean = sorted.average()
    val ss = sorted.sumOf { (it - mean).pow(2) }
    require(mean.isFinite() && ss.isFinite() && sorted.sum().isFinite()) { "Values are too large" }
    val counts = sorted.groupingBy { it }.eachCount()
    val highest = counts.values.maxOrNull() ?: 0
    val modes = if (highest <= 1) emptyList() else counts.filterValues { it == highest }.keys.toList()
    return StatisticsSummary(sorted.size, sorted.sum(), mean, quantile(sorted, 0.5), modes,
        sorted.first(), sorted.last(), quantile(sorted, 0.25), quantile(sorted, 0.75),
        ss / sorted.size, if (sorted.size > 1) ss / (sorted.size - 1) else null)
}

fun parseStatisticsData(text: String, frequencies: Boolean): List<Double> {
    val result = mutableListOf<Double>()
    val clean = text.removePrefix("\uFEFF").trim()
    val lines = clean.lines().filter { it.isNotBlank() }.toMutableList()
    if (lines.isNotEmpty()) {
        val header = lines.first().trim().lowercase().replace(" ", "")
        if ((frequencies && header in setOf("value,frequency", "value;frequency", "value\tfrequency")) ||
            (!frequencies && header in setOf("value", "values", "data"))) lines.removeAt(0)
    }
    fun value(s: String) = s.trim().toDoubleOrNull()?.takeIf { it.isFinite() }
        ?: error("Invalid number: " + s.take(24))
    if (frequencies) {
        lines.forEach { line ->
            val parts = line.trim().split(Regex("[,;\\s]+"))
            require(parts.size == 2) { "Use one value, frequency pair per line" }
            val v = value(parts[0])
            val f = parts[1].toIntOrNull()?.takeIf { it > 0 } ?: error("Frequencies must be positive integers")
            require(f <= 10000 - result.size) { "Use at most 10,000 observations" }
            repeat(f) { result.add(v) }
        }
    } else {
        lines.joinToString("\n").split(Regex("[,;\\s]+")).filter { it.isNotBlank() }.forEach {
            require(result.size < 10000) { "Use at most 10,000 observations" }
            result.add(value(it))
        }
    }
    require(result.isNotEmpty()) { "Enter at least one observation" }
    require((result.maxOrNull()!! - result.minOrNull()!!).isFinite()) { "Data range is too large" }
    return result
}

data class HistogramBin(val lower: Double, val upper: Double, val count: Int)

fun histogramBins(values: List<Double>): List<HistogramBin> {
    require(values.isNotEmpty() && values.all(Double::isFinite))
    val low = values.minOrNull()!!
    val high = values.maxOrNull()!!
    if (low == high) return listOf(HistogramBin(low, high, values.size))
    val range = high - low
    require(range.isFinite()) { "Data range is too large" }
    val n = ceil(sqrt(values.size.toDouble())).toInt().coerceIn(1, 30)
    val counts = IntArray(n)
    values.forEach { counts[(((it - low) / range) * n).toInt().coerceIn(0, n - 1)]++ }
    return List(n) { i -> HistogramBin(low + range * (i.toDouble() / n),
        if (i == n - 1) high else low + range * ((i + 1.0) / n), counts[i]) }
}

data class Regression(val slope: Double, val intercept: Double, val correlation: Double?)
fun linearRegression(x: List<Double>, y: List<Double>): Regression {
    require(x.size == y.size && x.size >= 2)
    val mx = x.average(); val my = y.average()
    val xx = x.sumOf { (it - mx).pow(2) }
    val yy = y.sumOf { (it - my).pow(2) }
    val xy = x.indices.sumOf { (x[it] - mx) * (y[it] - my) }
    require(xx > 0 && xx.isFinite() && yy.isFinite() && xy.isFinite()) { "X must vary and values must be within range" }
    val slope = xy / xx
    return Regression(slope, my - slope * mx, if (yy > 0) (xy / sqrt(xx) / sqrt(yy)).coerceIn(-1.0, 1.0) else null)
}

data class GroupClass(val lower: Double, val upper: Double, val frequency: Int)
data class GroupSummary(val mean: Double, val median: Double, val mode: Double?, val count: Int)
fun groupedStatistics(classes: List<GroupClass>): GroupSummary {
    require(classes.isNotEmpty() && classes.all { it.upper > it.lower && it.frequency > 0 })
    val sorted = classes.sortedBy { it.lower }
    require(sorted.zipWithNext().all { (a, b) -> abs(a.upper - b.lower) < 1e-8 }) { "Classes must be contiguous" }
    val n = sorted.sumOf { it.frequency }
    require(n > 0 && n <= 10000000)
    val mean = sorted.sumOf { (it.lower + it.upper) / 2 * it.frequency } / n
    var cumulative = 0
    var median = 0.0
    for (c in sorted) {
        if (cumulative + c.frequency >= n / 2.0) {
            median = c.lower + (n / 2.0 - cumulative) / c.frequency * (c.upper - c.lower)
            break
        }
        cumulative += c.frequency
    }
    val width = sorted.first().upper - sorted.first().lower
    val equalWidths = sorted.all { abs(it.upper - it.lower - width) < 1e-8 }
    val index = sorted.indices.maxByOrNull { sorted[it].frequency }!!
    val tied = sorted.count { it.frequency == sorted[index].frequency } != 1
    val f = sorted[index].frequency.toDouble()
    val prev = sorted.getOrNull(index - 1)?.frequency?.toDouble() ?: 0.0
    val next = sorted.getOrNull(index + 1)?.frequency?.toDouble() ?: 0.0
    val mode = if (!equalWidths || tied || 2 * f - prev - next == 0.0) null
        else sorted[index].lower + (f - prev) / (2 * f - prev - next) * width
    return GroupSummary(mean, median, mode, n)
}

// Lanczos log-gamma and continued fractions provide distribution probabilities.
fun logGamma(z: Double): Double {
    require(z > 0 && z.isFinite())
    val p = doubleArrayOf(676.5203681218851, -1259.1392167224028, 771.3234287776531,
        -176.6150291621406, 12.507343278686905, -0.13857109526572012,
        9.984369578019572e-6, 1.5056327351493116e-7)
    if (z < 0.5) return ln(PI) - ln(sin(PI * z)) - logGamma(1 - z)
    val x0 = z - 1
    var x = 0.9999999999998099
    p.forEachIndexed { i, v -> x += v / (x0 + i + 1) }
    val t = x0 + 7.5
    return 0.5 * ln(2 * PI) + (x0 + 0.5) * ln(t) - t + ln(x)
}

fun gammaQ(a: Double, x: Double): Double {
    require(a > 0 && x >= 0 && a.isFinite() && x.isFinite())
    if (x == 0.0) return 1.0
    val scale = exp(-x + a * ln(x) - logGamma(a))
    if (x < a + 1) {
        var term = 1 / a
        var sum = term
        for (i in 1..10000) {
            term *= x / (a + i)
            sum += term
            if (abs(term) < abs(sum) * 1e-14) break
        }
        return (1 - sum * scale).coerceIn(0.0, 1.0)
    }
    val tiny = 1e-300
    var b = x + 1 - a
    var c = 1 / tiny
    var d = 1 / b
    var h = d
    for (i in 1..10000) {
        val an = -i.toDouble() * (i - a)
        b += 2
        d = an * d + b
        if (abs(d) < tiny) d = tiny
        c = b + an / c
        if (abs(c) < tiny) c = tiny
        d = 1 / d
        val delta = d * c
        h *= delta
        if (abs(delta - 1) < 1e-14) break
    }
    return (scale * h).coerceIn(0.0, 1.0)
}

fun normalCdf(z: Double): Double {
    if (z == 0.0) return 0.5
    val tail = 0.5 * gammaQ(0.5, z * z / 2)
    return if (z < 0) tail else 1 - tail
}

private fun betaFraction(a: Double, b: Double, x: Double): Double {
    val tiny = 1e-300
    var c = 1.0
    var d = 1 - (a + b) * x / (a + 1)
    if (abs(d) < tiny) d = tiny
    d = 1 / d
    var h = d
    for (m in 1..10000) {
        val m2 = 2 * m
        var aa = m * (b - m) * x / ((a + m2 - 1) * (a + m2))
        d = 1 + aa * d
        if (abs(d) < tiny) d = tiny
        c = 1 + aa / c
        if (abs(c) < tiny) c = tiny
        d = 1 / d
        h *= d * c
        aa = -(a + m) * (a + b + m) * x / ((a + m2) * (a + m2 + 1))
        d = 1 + aa * d
        if (abs(d) < tiny) d = tiny
        c = 1 + aa / c
        if (abs(c) < tiny) c = tiny
        d = 1 / d
        val delta = d * c
        h *= delta
        if (abs(delta - 1) < 1e-14) break
    }
    return h
}

fun regularizedBeta(x: Double, a: Double, b: Double): Double {
    require(x in 0.0..1.0 && a > 0 && b > 0)
    if (x == 0.0 || x == 1.0) return x
    val scale = exp(logGamma(a + b) - logGamma(a) - logGamma(b) + a * ln(x) + b * ln1p(-x))
    return (if (x < (a + 1) / (a + b + 2)) scale * betaFraction(a, b, x) / a
        else 1 - scale * betaFraction(b, a, 1 - x) / b).coerceIn(0.0, 1.0)
}

fun tTwoSidedP(t: Double, df: Double): Double {
    require(df > 0 && t.isFinite())
    return regularizedBeta(df / (df + t * t), df / 2, 0.5)
}

fun tCritical(confidence: Double, df: Double): Double {
    require(confidence in 0.0..0.9999 && confidence > 0 && df > 0)
    val target = 1 - confidence
    var lo = 0.0
    var hi = 1.0
    while (tTwoSidedP(hi, df) > target && hi < 1e8) hi *= 2
    repeat(80) {
        val mid = (lo + hi) / 2
        if (tTwoSidedP(mid, df) > target) lo = mid else hi = mid
    }
    return (lo + hi) / 2
}

fun normalCritical(confidence: Double): Double {
    require(confidence > 0 && confidence < 1)
    var lo = 0.0; var hi = 10.0
    repeat(80) {
        val mid = (lo + hi) / 2
        if (2 * (1 - normalCdf(mid)) > 1 - confidence) lo = mid else hi = mid
    }
    return (lo + hi) / 2
}

fun logChoose(n: Int, k: Int): Double {
    require(n >= 0 && k in 0..n)
    return logGamma(n + 1.0) - logGamma(k + 1.0) - logGamma(n - k + 1.0)
}
