package com.example.ui.screens

import androidx.compose.material3.Text
import androidx.compose.runtime.*
import com.example.math.*
import java.math.BigInteger
import kotlin.math.*

@Composable
internal fun GroupedStatistics() {
    var text by remember { mutableStateOf("0, 10, 3\n10, 20, 7\n20, 30, 5\n30, 40, 2") }
    Text("Enter lower boundary, upper boundary and frequency per line. Classes must be contiguous.")
    StatsInput("Class intervals", text) { text = it }
    runCatching {
        val classes = text.lineSequence().filter { it.isNotBlank() }.map { line ->
            val parts = line.trim().split(Regex("[,\\s]+"))
            require(parts.size == 3) { "Use lower, upper, frequency" }
            val lower = parts[0].toDoubleOrNull()?.takeIf { it.isFinite() } ?: error("Invalid lower boundary")
            val upper = parts[1].toDoubleOrNull()?.takeIf { it.isFinite() } ?: error("Invalid upper boundary")
            val f = parts[2].toIntOrNull()?.takeIf { it in 1..1000000 } ?: error("Use positive integer frequencies")
            GroupClass(lower, upper, f)
        }.take(1001).toList()
        require(classes.size <= 1000) { "Use at most 1,000 classes" }
        groupedStatistics(classes)
    }.fold({ s ->
        StudyResult("Total frequency", s.count.toString())
        StudyResult("Estimated mean", statNumber(s.mean), "Uses class midpoints.")
        StudyResult("Estimated median", statNumber(s.median), "Interpolates within the median class.")
        StudyResult("Estimated mode", s.mode?.let { statNumber(it) } ?: "Not available",
            "Requires equal class widths and a unique modal class.")
    }, { StudyResult("Input error", it.message ?: "Invalid classes") })
}

@Composable
internal fun CountingStatistics() {
    var type by remember { mutableStateOf("Factorial") }
    StudyChoices(listOf("Factorial", "Permutation", "Combination", "Event"), type) { type = it }
    key(type) {
        val labels = when (type) {
            "Factorial" -> listOf("n")
            "Event" -> listOf("Favourable outcomes", "Total equally likely outcomes")
            else -> listOf("n", "r")
        }
        val v = statsFields(labels, if (labels.size == 1) listOf("5") else listOf("10", "3"))
        if (v == null || v.any { it != floor(it) || it !in 0.0..1000.0 }) {
            StudyResult("Input error", "Use whole numbers from 0 to 1000")
        } else {
            val n = v[0].toInt(); val r = v.getOrElse(1) { 0.0 }.toInt()
            fun factorial(k: Int): BigInteger = (2..k).fold(BigInteger.ONE) { acc, i -> acc * i.toBigInteger() }
            when {
                type == "Factorial" -> StudyResult("n!", factorial(n).toString())
                type == "Event" && (r == 0 || n > r) -> StudyResult("Input error", "Total must be positive and at least the favourable count")
                type == "Event" -> StudyResult("Probability", statNumber(n.toDouble() / r), statNumber(100.0 * n / r) + "%")
                r > n -> StudyResult("Input error", "r must not exceed n")
                type == "Permutation" -> StudyResult("nPr", (factorial(n) / factorial(n - r)).toString())
                else -> StudyResult("nCr", (factorial(n) / factorial(r) / factorial(n - r)).toString())
            }
        }
    }
}

@Composable
internal fun DistributionStatistics() {
    var type by remember { mutableStateOf("Binomial") }
    StudyChoices(listOf("Binomial", "Poisson", "Normal"), type) { type = it }
    key(type) {
        val labels = when (type) {
            "Binomial" -> listOf("Trials n", "Success probability p (0–1)", "Successes k")
            "Poisson" -> listOf("Mean rate λ", "Events k")
            else -> listOf("Mean μ", "Standard deviation σ", "Value x")
        }
        val defaults = when (type) {
            "Binomial" -> listOf("10", "0.5", "4")
            "Poisson" -> listOf("3", "2")
            else -> listOf("0", "1", "1")
        }
        val v = statsFields(labels, defaults)
        if (v == null) {
            StudyResult("Input error", "Enter valid numbers")
        } else runCatching {
            when (type) {
                "Binomial" -> {
                    val n = v[0]; val p = v[1]; val k = v[2]
                    require(n == floor(n) && k == floor(k) && n in 0.0..100000.0 && k in 0.0..n && p in 0.0..1.0)
                    val prob = when (p) {
                        0.0 -> if (k == 0.0) 1.0 else 0.0
                        1.0 -> if (k == n) 1.0 else 0.0
                        else -> exp(logChoose(n.toInt(), k.toInt()) + k * ln(p) + (n - k) * ln1p(-p))
                    }
                    "P(X = k)" to prob
                }
                "Poisson" -> {
                    val lambda = v[0]; val k = v[1]
                    require(lambda >= 0 && k == floor(k) && k in 0.0..100000.0)
                    val prob = if (lambda == 0.0) { if (k == 0.0) 1.0 else 0.0 }
                        else exp(k * ln(lambda) - lambda - logGamma(k + 1))
                    "P(X = k)" to prob
                }
                else -> {
                    require(v[1] > 0)
                    val z = (v[2] - v[0]) / v[1]
                    require(z.isFinite())
                    "P(X ≤ x)" to normalCdf(z)
                }
            }
        }.fold({ (label, p) -> StudyResult(label, statNumber(p), "Probability: " + statNumber(100 * p) + "%") },
            { StudyResult("Input error", "Check the distribution parameters") })
    }
}

@Composable
internal fun ZScoreStatistics() {
    val v = statsFields(listOf("Observation x", "Mean μ", "Standard deviation σ"), listOf("75", "60", "10"))
    if (v == null || v[2] <= 0) {
        StudyResult("Input error", "Standard deviation must be positive")
    } else {
        val z = (v[0] - v[1]) / v[2]
        if (!z.isFinite() || abs(z) > 1e150) StudyResult("Input error", "Values are outside the supported range")
        else {
            StudyResult("Z-score", statNumber(z), "z = (x − μ) / σ")
            StudyResult("Normal percentile", statNumber(100 * normalCdf(z)) + "%", "Assumes a normal distribution.")
        }
    }
}

@Composable
internal fun ConfidenceStatistics() {
    var type by remember { mutableStateOf("t interval") }
    StudyChoices(listOf("t interval", "z interval"), type) { type = it }
    val v = statsFields(listOf("Sample mean", if (type == "t interval") "Sample SD" else "Known population SD",
        "Sample size n", "Confidence (%)"), listOf("50", "10", "25", "95"))
    if (v == null || v[1] < 0 || v[2] != floor(v[2]) || v[2] < (if (type == "t interval") 2 else 1) ||
        v[2] > 10000000 || v[3] !in 0.01..99.99) {
        StudyResult("Input error", "Check SD, sample size and confidence level")
    } else {
        val critical = if (type == "t interval") tCritical(v[3] / 100, v[2] - 1) else normalCritical(v[3] / 100)
        val margin = critical * v[1] / sqrt(v[2])
        StudyResult("Confidence interval", "[" + statNumber(v[0] - margin) + ", " + statNumber(v[0] + margin) + "]",
            "For a population mean under the selected model.")
        StudyResult("Margin of error", statNumber(margin), "Critical value " + statNumber(critical))
    }
}

@Composable
internal fun HypothesisStatistics() {
    var type by remember { mutableStateOf("One-sample t") }
    StudyChoices(listOf("One-sample t", "One-sample z", "Chi-square"), type) { type = it }
    key(type) {
        if (type == "Chi-square") ChiSquareStatistics() else {
            val v = statsFields(listOf("Sample mean", "Hypothesised mean", if (type == "One-sample t") "Sample SD" else "Known population SD",
                "Sample size", "Significance α (%)"), listOf("52", "50", "10", "25", "5"))
            if (v == null || v[2] <= 0 || v[3] != floor(v[3]) || v[3] !in 2.0..10000000.0 || v[4] !in 0.01..99.99) {
                StudyResult("Input error", "Check SD, sample size and significance level")
            } else {
                val statistic = (v[0] - v[1]) / (v[2] / sqrt(v[3]))
                if (!statistic.isFinite() || abs(statistic) > 1e150) StudyResult("Input error", "Values are outside the supported range")
                else {
                    val p = if (type == "One-sample t") tTwoSidedP(statistic, v[3] - 1)
                        else gammaQ(0.5, statistic * statistic / 2)
                    StudyResult("Test statistic", statNumber(statistic), if (type == "One-sample t") "df = " + statNumber(v[3] - 1) else "Two-sided z-test")
                    TestDecision(p, v[4] / 100)
                }
            }
        }
    }
}

@Composable
private fun ChiSquareStatistics() {
    var text by remember { mutableStateOf("18, 20\n25, 20\n17, 20") }
    var alpha by remember { mutableStateOf("5") }
    Text("Goodness of fit. Enter observed, expected counts per line. Totals must match.")
    StatsInput("Observed, expected", text) { text = it }
    StudyField("Significance α (%)", alpha) { alpha = it }
    runCatching {
        val pairs = text.lineSequence().filter { it.isNotBlank() }.map { line ->
            val parts = line.trim().split(Regex("[,\\s]+"))
            require(parts.size == 2)
            val o = parts[0].toDoubleOrNull() ?: error("Invalid count")
            val e = parts[1].toDoubleOrNull() ?: error("Invalid count")
            require(o.isFinite() && e.isFinite() && o >= 0 && e > 0)
            o to e
        }.take(1001).toList()
        require(pairs.size in 2..1000) { "Enter 2 to 1000 categories" }
        val total = pairs.sumOf { it.second }
        require(abs(pairs.sumOf { it.first } - total) < 1e-7 * max(1.0, total)) { "Observed and expected totals must match" }
        val a = alpha.toDoubleOrNull()?.takeIf { it in 0.01..99.99 } ?: error("Invalid significance level")
        val chi = pairs.sumOf { (o, e) -> (o - e).pow(2) / e }
        require(chi.isFinite())
        Triple(chi, pairs.size - 1, a / 100)
    }.fold({ (chi, df, a) ->
        StudyResult("Chi-square statistic", statNumber(chi), "df = " + df + " (no estimated parameters)")
        TestDecision(gammaQ(df / 2.0, chi / 2), a)
    }, { StudyResult("Input error", it.message ?: "Check the counts") })
}

@Composable
private fun TestDecision(p: Double, alpha: Double) {
    StudyResult("P-value", statNumber(p), "Compare with α = " + statNumber(alpha))
    StudyResult("Decision", if (p < alpha) "Reject H₀" else "Fail to reject H₀",
        "The test assumes the conditions for the selected model hold.")
}
