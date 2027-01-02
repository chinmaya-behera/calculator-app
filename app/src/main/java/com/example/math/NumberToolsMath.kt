package com.example.math

import java.math.BigDecimal
import java.math.BigInteger
import java.math.MathContext
import java.math.RoundingMode
import kotlin.math.*

private val ZERO = BigInteger.ZERO
private val ONE = BigInteger.ONE
private val TEN = BigInteger.TEN

private fun integer(text: String): BigInteger {
    val s = text.trim()
    require(s.length <= 101) { "Use at most 100 digits" }
    return s.toBigIntegerOrNull() ?: error("Enter a whole number")
}

private fun boundedLong(text: String, low: Long, high: Long): Long {
    val n = integer(text)
    require(n >= low.toBigInteger() && n <= high.toBigInteger()) { "Enter a whole number from " + low + " to " + high }
    return n.toLong()
}

private fun decimal(text: String): BigDecimal {
    require(text.length <= 120) { "Number is too long" }
    val n = text.trim().toBigDecimalOrNull() ?: error("Enter a decimal number")
    require(n.precision() <= 100 && abs(n.scale().toLong()) <= 1000) { "Number is outside the supported range" }
    return n
}

fun numberPrimeFactors(value: Long): List<Pair<Long, Int>> {
    require(value in 1..1_000_000_000_000L) { "Use a positive integer up to 1 trillion" }
    var n = value
    val factors = mutableListOf<Pair<Long, Int>>()
    var p = 2L
    while (p <= n / p) {
        var power = 0
        while (n % p == 0L) { n /= p; power++ }
        if (power > 0) factors.add(p to power)
        p = if (p == 2L) 3L else p + 2
    }
    if (n > 1) factors.add(n to 1)
    return factors
}

fun numberToolResult(tool: String, inputs: List<String>, option: String = ""): String {
    fun input(i: Int) = inputs.getOrNull(i)?.trim() ?: error("Missing input")
    return when (tool) {
        "Number checker" -> {
            val n = boundedLong(input(0), -1_000_000_000_000L, 1_000_000_000_000L)
            val magnitude = abs(n)
            val factors = if (magnitude > 0) numberPrimeFactors(magnitude) else emptyList()
            val prime = n >= 2 && factors.size == 1 && factors[0].second == 1
            val divisorSum = if (n > 0) factors.fold(1.0) { acc, (p, e) ->
                acc * ((p.toDouble().pow(e + 1) - 1) / (p - 1))
            } else 0.0
            val digits = magnitude.toString()
            val armstrong = n >= 0 && digits.sumOf { it.digitToInt().toDouble().pow(digits.length) } == n.toDouble()
            listOf(
                if (n % 2 == 0L) "Even" else "Odd",
                "Prime: " + if (prime) "Yes" else "No",
                "Perfect: " + if (n > 1 && abs(divisorSum - 2.0 * n) < 0.5) "Yes" else "No",
                "Palindrome: " + if (n >= 0 && digits == digits.reversed()) "Yes" else "No",
                "Armstrong: " + if (armstrong) "Yes" else "No"
            ).joinToString("\n")
        }
        "Factors & multiples" -> {
            val n = boundedLong(input(0), 1, 1_000_000_000_000L)
            val count = boundedLong(input(1), 1, 100).toInt()
            val primes = numberPrimeFactors(n)
            var factors = listOf(1L)
            primes.forEach { (p, e) ->
                val previous = factors
                var power = 1L
                val next = mutableListOf<Long>()
                repeat(e + 1) {
                    previous.forEach { next.add(it * power) }
                    power *= p
                }
                factors = next
            }
            "Factors (" + factors.size + "): " + factors.sorted().joinToString(", ") +
                "\nPrime factorisation: " + (if (primes.isEmpty()) "1" else primes.joinToString(" × ") { (p, e) ->
                    if (e == 1) p.toString() else p.toString() + "^" + e
                }) + "\nMultiples: " + (1..count).joinToString(", ") { (n * it).toString() }
        }
        "HCF & LCM" -> {
            val numbers = input(0).split(Regex("[,;\\s]+")).filter { it.isNotEmpty() }.map { integer(it).abs() }
            require(numbers.size in 2..20) { "Enter 2 to 20 integers" }
            val hcf = numbers.reduce { a, b -> a.gcd(b) }
            val lcm = numbers.reduce { a, b -> if (a == ZERO || b == ZERO) ZERO else a / a.gcd(b) * b }
            "HCF: " + hcf + "\nLCM: " + lcm
        }
        "Prime range" -> {
            val low = boundedLong(input(0), 0, 1_000_000_000)
            val high = boundedLong(input(1), low, minOf(1_000_000_000L, low + 10000))
            val marked = BooleanArray((high - low + 1).toInt())
            val limit = sqrt(high.toDouble()).toInt()
            val composite = BooleanArray(limit + 1)
            for (p in 2..limit) {
                if (composite[p]) continue
                if (p.toLong() * p <= limit) {
                    var multiple = p * p
                    while (multiple <= limit) { composite[multiple] = true; multiple += p }
                }
                var multiple = maxOf(p.toLong() * p, ((low + p - 1) / p) * p)
                while (multiple <= high) { marked[(multiple - low).toInt()] = true; multiple += p }
            }
            val primes = (low..high).filter { it >= 2 && !marked[(it - low).toInt()] }
            "Primes (" + primes.size + "): " + primes.joinToString(", ").ifEmpty { "None" }
        }
        "Number bases" -> {
            val base = input(1).toIntOrNull()?.takeIf { it in listOf(2, 8, 10, 16) } ?: error("Use base 2, 8, 10 or 16")
            val s = input(0)
            require(s.length <= 256) { "Use at most 256 characters" }
            val n = s.toBigIntegerOrNull(base) ?: error("Invalid digits for base " + base)
            listOf(2, 8, 10, 16).joinToString("\n") { b -> "Base " + b + ": " + n.toString(b).uppercase() }
        }
        "Roman numerals" -> {
            val s = input(0).uppercase()
            val n = s.toIntOrNull() ?: romanToNumber(s)
            require(n in 1..3999) { "Use a Roman numeral or integer from 1 to 3999" }
            n.toString() + " = " + numberToRoman(n)
        }
        "Fractions" -> {
            val s = input(0)
            val (a, b) = if (s.contains('/')) {
                val parts = s.split('/')
                require(parts.size == 2) { "Use numerator/denominator" }
                integer(parts[0]) to integer(parts[1])
            } else {
                val percent = s.endsWith("%")
                val d = decimal(if (percent) s.dropLast(1) else s)
                require(abs(d.scale().toLong()) <= 100) { "Use at most 100 decimal places" }
                val numerator = d.unscaledValue() * TEN.pow(maxOf(0, -d.scale()))
                numerator to (TEN.pow(maxOf(0, d.scale())) * if (percent) BigInteger.valueOf(100) else ONE)
            }
            require(b != ZERO) { "Denominator cannot be zero" }
            val gcd = a.gcd(b)
            val sign = if (b.signum() < 0) -ONE else ONE
            val top = a / gcd * sign; val bottom = b / gcd * sign
            val d = BigDecimal(top).divide(BigDecimal(bottom), MathContext.DECIMAL64)
            "Fraction: " + top + "/" + bottom + "\nDecimal: " + d.stripTrailingZeros().toPlainString() +
                "\nPercent: " + d.multiply(BigDecimal(100)).stripTrailingZeros().toPlainString() + "%"
        }
        "Number words" -> {
            val n = boundedLong(input(0), -999_999_999_999_999_999L, 999_999_999_999_999_999L)
            "Indian: " + words(n, true) + "\nInternational: " + words(n, false)
        }
        "Scientific notation" -> {
            val n = decimal(input(0)).stripTrailingZeros()
            val exponent = if (n.signum() == 0) 0 else n.precision() - n.scale() - 1
            val mantissa = n.movePointLeft(exponent).stripTrailingZeros().toPlainString()
            mantissa + " × 10^" + exponent + "\nDecimal: " + n.toPlainString()
        }
        "Roots & powers" -> {
            val n = decimal(input(0)).toDouble()
            val degree = boundedLong(input(1), 1, 100).toInt()
            require(n.isFinite()) { "Value is too large" }
            val power = n.pow(degree)
            val root = if (n < 0 && degree % 2 == 0) "No real root" else
                (if (n < 0) -(-n).pow(1.0 / degree) else n.pow(1.0 / degree)).toString()
            "Power: " + (if (power.isFinite()) power.toString() else "Outside supported range") +
                "\nRoot: " + root
        }
        "Rounding" -> {
            val n = decimal(input(0))
            val places = boundedLong(input(1), if (option == "Significant figures") 1 else 0, 100).toInt()
            val rounded = if (option == "Significant figures") n.round(MathContext(places, RoundingMode.HALF_UP))
                else n.setScale(places, RoundingMode.HALF_UP)
            "Rounded: " + rounded.toPlainString()
        }
        "Modulo" -> {
            val a = integer(input(0)); val b = integer(input(1))
            require(b != ZERO) { "Divisor cannot be zero" }
            val (q, r) = a.divideAndRemainder(b)
            "Quotient: " + q + "\nRemainder: " + r + "\nDivision truncates toward zero."
        }
        "Random numbers" -> {
            val low = integer(input(0)); val high = integer(input(1))
            val count = boundedLong(input(2), 1, 1000).toInt()
            val range = high - low + ONE
            require(range > ZERO) { "Maximum must be at least minimum" }
            require(option != "No repeats" || range >= count.toBigInteger()) { "Range is too small for unique values" }
            val selected = mutableListOf<BigInteger>()
            val seen = mutableSetOf<BigInteger>()
            val random = java.util.Random()
            while (selected.size < count) {
                var x: BigInteger
                do { x = BigInteger(range.bitLength(), random) } while (x >= range)
                if (option != "No repeats" || seen.add(x)) selected.add(x + low)
            }
            selected.joinToString(", ")
        }
        "Sequences" -> {
            val count = boundedLong(input(0), 1, 200).toInt()
            var a = ZERO; var b = ONE
            (1..count).joinToString(", ") { i ->
                when (option) {
                    "Squares" -> (i * i).toString()
                    "Triangular" -> (i * (i + 1) / 2).toString()
                    else -> { val current = a; val next = a + b; a = b; b = next; current.toString() }
                }
            }
        }
        else -> error("Unknown tool")
    }
}

private val romanValues = listOf(1000 to "M", 900 to "CM", 500 to "D", 400 to "CD", 100 to "C",
    90 to "XC", 50 to "L", 40 to "XL", 10 to "X", 9 to "IX", 5 to "V", 4 to "IV", 1 to "I")

private fun numberToRoman(value: Int): String {
    var n = value
    return buildString {
        romanValues.forEach { (v, s) -> while (n >= v) { append(s); n -= v } }
    }
}

private fun romanToNumber(s: String): Int {
    require(s.isNotEmpty() && s.length <= 20) { "Invalid Roman numeral" }
    var pos = 0; var n = 0
    while (pos < s.length) {
        val match = romanValues.firstOrNull { s.startsWith(it.second, pos) } ?: error("Invalid Roman numeral")
        n += match.first; pos += match.second.length
    }
    require(n in 1..3999 && numberToRoman(n) == s) { "Use standard Roman numeral notation" }
    return n
}

private val smallWords = listOf("zero", "one", "two", "three", "four", "five", "six", "seven", "eight",
    "nine", "ten", "eleven", "twelve", "thirteen", "fourteen", "fifteen", "sixteen", "seventeen", "eighteen", "nineteen")
private val tensWords = listOf("", "", "twenty", "thirty", "forty", "fifty", "sixty", "seventy", "eighty", "ninety")
private fun underThousand(n: Int): String {
    if (n < 20) return smallWords[n]
    if (n < 100) return tensWords[n / 10] + if (n % 10 == 0) "" else "-" + smallWords[n % 10]
    return smallWords[n / 100] + " hundred" + if (n % 100 == 0) "" else " " + underThousand(n % 100)
}

private fun words(value: Long, indian: Boolean): String {
    if (value == 0L) return "zero"
    var n = abs(value)
    val scales = if (indian) listOf(100000000000000000L to "shankh", 1000000000000000L to "padma",
        10000000000000L to "neel", 100000000000L to "kharab", 1000000000L to "arab", 10000000L to "crore",
        100000L to "lakh", 1000L to "thousand")
        else listOf(1000000000000000L to "quadrillion", 1000000000000L to "trillion",
            1000000000L to "billion", 1000000L to "million", 1000L to "thousand")
    val parts = mutableListOf<String>()
    scales.forEach { (scale, label) ->
        if (n >= scale) { parts.add(underThousand((n / scale).toInt()) + " " + label); n %= scale }
    }
    if (n > 0) parts.add(underThousand(n.toInt()))
    return (if (value < 0) "minus " else "") + parts.joinToString(" ")
}
