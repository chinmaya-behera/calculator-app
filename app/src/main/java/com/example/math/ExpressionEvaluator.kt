package com.example.math

import java.math.BigDecimal
import java.math.RoundingMode
import java.text.DecimalFormat
import java.text.DecimalFormatSymbols
import java.util.Locale
import kotlin.math.*

object ExpressionEvaluator {

    val PHI: Double = (1.0 + sqrt(5.0)) / 2.0

    /**
     * Evaluates a mathematical expression string.
     * @param expression The mathematical expression (e.g. "3 × sin(30) + 4^2")
     * @param isDegrees Whether trigonometric functions should treat angles as degrees
     * @return Result containing evaluated Double or an exception
     */
    fun evaluate(expression: String, isDegrees: Boolean = true): Result<Double> {
        val sanitized = sanitize(expression)
        if (sanitized.isBlank()) return Result.failure(IllegalArgumentException("Empty expression"))

        return try {
            val tokens = tokenize(sanitized)
            val rpn = shuntingYard(tokens)
            val result = evaluateRpn(rpn, isDegrees)
            if (result.isNaN() || result.isInfinite()) {
                Result.failure(ArithmeticException("Math Error"))
            } else {
                Result.success(result)
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    /**
     * Attempts a live evaluation of partially typed expressions.
     * Returns null if incomplete or invalid.
     */
    fun evaluatePreview(expression: String, isDegrees: Boolean = true): Double? {
        val trimmed = expression.trim()
        if (trimmed.isEmpty()) return null

        // Try raw first
        evaluate(trimmed, isDegrees).getOrNull()?.let { return it }

        // Strip trailing operators/open brackets that are common during typing
        val clean = trimmed
            .replace(Regex("[+\\-×*÷/^%!(]+$"), "")
            .trim()
        if (clean.isEmpty() || clean == trimmed) return null

        return evaluate(clean, isDegrees).getOrNull()
    }

    /**
     * Formats a Double for display: handles scientific notation,
     * strips unwanted trailing zeros, rounds floating point inaccuracies.
     */
    fun formatResult(value: Double): String {
        if (value.isNaN()) return "Error"
        if (value.isInfinite()) return if (value > 0) "Infinity" else "-Infinity"

        // Round near-zero floating noise (e.g. sin(180) -> 0.0)
        val rounded = if (abs(value) < 1e-12) 0.0 else value

        // Very large or very small numbers
        if (abs(rounded) >= 1e12 || (abs(rounded) > 0 && abs(rounded) < 1e-7)) {
            val symbols = DecimalFormatSymbols(Locale.US)
            val format = DecimalFormat("0.######E0", symbols)
            return format.format(rounded).replace("E", " × 10^")
        }

        // Clean integer representation
        if (rounded == rounded.toLong().toDouble() && abs(rounded) < 1e14) {
            val symbols = DecimalFormatSymbols(Locale.US).apply { groupingSeparator = ',' }
            val df = DecimalFormat("#,##0", symbols)
            return df.format(rounded.toLong())
        }

        // Standard decimal with grouping and max 9 decimal places
        val bd = BigDecimal(rounded).setScale(9, RoundingMode.HALF_UP).stripTrailingZeros()
        val plain = bd.toPlainString()

        // Apply comma separators to integer part
        val parts = plain.split(".")
        val intPart = parts[0].toLongOrNull()?.let {
            val symbols = DecimalFormatSymbols(Locale.US).apply { groupingSeparator = ',' }
            DecimalFormat("#,##0", symbols).format(it)
        } ?: parts[0]

        return if (parts.size > 1) "$intPart.${parts[1]}" else intPart
    }

    private fun sanitize(expr: String): String {
        var s = expr
            .replace("×", "*")
            .replace("÷", "/")
            .replace("π", "PI")
            .replace("φ", "PHI")
            .replace("√", "sqrt")
            .replace("³√", "cbrt")
            .replace("mod", "%")
            .trim()

        // Insert implicit multiplication: e.g. 2(3) -> 2*(3), ) ( -> )*(, 2PI -> 2*PI, 3sqrt(4) -> 3*sqrt(4)
        s = s.replace(Regex("(\\d)\\s*\\("), "$1*(")
        s = s.replace(Regex("\\)\\s*\\("), ")*(")
        s = s.replace(Regex("\\)\\s*(\\d)"), ")*$1")
        s = s.replace(Regex("(\\d)\\s*(PI|PHI|e|sqrt|cbrt|sin|cos|tan|asin|acos|atan|sinh|cosh|tanh|ln|log)"), "$1*$2")
        s = s.replace(Regex("(PI|PHI|e)\\s*(\\d)"), "$1*$2")
        s = s.replace(Regex("(PI|PHI|e)\\s*\\("), "$1*(")

        // Auto-close missing parentheses at the end if user pressed =
        val openCount = s.count { it == '(' }
        val closeCount = s.count { it == ')' }
        if (openCount > closeCount) {
            s += ")".repeat(openCount - closeCount)
        }
        return s
    }

    private fun tokenize(expr: String): List<String> {
        val tokens = mutableListOf<String>()
        var i = 0
        val n = expr.length

        while (i < n) {
            val c = expr[i]
            when {
                c.isWhitespace() -> i++

                c.isDigit() || c == '.' -> {
                    val sb = StringBuilder()
                    while (i < n && (expr[i].isDigit() || expr[i] == '.')) {
                        sb.append(expr[i])
                        i++
                    }
                    tokens.add(sb.toString())
                }

                c.isLetter() -> {
                    val sb = StringBuilder()
                    while (i < n && (expr[i].isLetter() || expr[i].isDigit())) {
                        sb.append(expr[i])
                        i++
                    }
                    tokens.add(sb.toString())
                }

                // Check for unary minus vs binary minus
                c == '-' -> {
                    val prev = tokens.lastOrNull()
                    val isUnary = prev == null || prev == "(" || prev in listOf("+", "-", "*", "/", "^", "%", "mod")
                    if (isUnary) {
                        tokens.add("neg")
                    } else {
                        tokens.add("-")
                    }
                    i++
                }

                c in "+*/^%!()" -> {
                    tokens.add(c.toString())
                    i++
                }

                else -> {
                    i++ // skip unknown
                }
            }
        }
        return tokens
    }

    private fun precedence(op: String): Int = when (op) {
        "+", "-" -> 1
        "*", "/", "%", "mod" -> 2
        "^" -> 3
        "neg" -> 4
        else -> 0
    }

    private fun isRightAssociative(op: String): Boolean = op == "^" || op == "neg"

    private fun isFunction(token: String): Boolean = token in listOf(
        "sin", "cos", "tan", "asin", "acos", "atan",
        "sinh", "cosh", "tanh", "asinh", "acosh", "atanh",
        "ln", "log", "log2", "sqrt", "cbrt", "abs", "fact"
    )

    private fun shuntingYard(tokens: List<String>): List<String> {
        val output = mutableListOf<String>()
        val stack = ArrayDeque<String>()

        for (token in tokens) {
            when {
                token.toDoubleOrNull() != null || token in listOf("PI", "PHI", "e") -> {
                    output.add(token)
                }

                isFunction(token) -> {
                    stack.addLast(token)
                }

                token == "(" -> {
                    stack.addLast(token)
                }

                token == ")" -> {
                    while (stack.isNotEmpty() && stack.last() != "(") {
                        output.add(stack.removeLast())
                    }
                    if (stack.isNotEmpty() && stack.last() == "(") {
                        stack.removeLast()
                    }
                    if (stack.isNotEmpty() && isFunction(stack.last())) {
                        output.add(stack.removeLast())
                    }
                }

                token == "!" -> {
                    output.add("fact")
                }

                else -> {
                    // Operator
                    val p1 = precedence(token)
                    while (stack.isNotEmpty() && stack.last() != "(") {
                        val top = stack.last()
                        val p2 = precedence(top)
                        if ((!isRightAssociative(token) && p1 <= p2) || (isRightAssociative(token) && p1 < p2)) {
                            output.add(stack.removeLast())
                        } else {
                            break
                        }
                    }
                    stack.addLast(token)
                }
            }
        }

        while (stack.isNotEmpty()) {
            val top = stack.removeLast()
            if (top != "(" && top != ")") {
                output.add(top)
            }
        }

        return output
    }

    private fun evaluateRpn(rpn: List<String>, isDegrees: Boolean): Double {
        val stack = ArrayDeque<Double>()

        for (token in rpn) {
            when (token) {
                "PI" -> stack.addLast(Math.PI)
                "PHI" -> stack.addLast(PHI)
                "e" -> stack.addLast(Math.E)

                "neg" -> {
                    val a = stack.removeLastOrNull() ?: throw IllegalArgumentException("Missing operand")
                    stack.addLast(-a)
                }

                "+", "-", "*", "/", "^", "%", "mod" -> {
                    val b = stack.removeLastOrNull() ?: throw IllegalArgumentException("Missing operand")
                    val a = stack.removeLastOrNull() ?: throw IllegalArgumentException("Missing operand")
                    val res = when (token) {
                        "+" -> a + b
                        "-" -> a - b
                        "*" -> a * b
                        "/" -> if (b == 0.0) throw ArithmeticException("Division by zero") else a / b
                        "^" -> a.pow(b)
                        "%", "mod" -> a % b
                        else -> 0.0
                    }
                    stack.addLast(res)
                }

                "sin" -> {
                    val a = stack.removeLastOrNull() ?: throw IllegalArgumentException("Missing operand")
                    val rad = if (isDegrees) Math.toRadians(a) else a
                    stack.addLast(if (isDegrees && (a % 180.0 == 0.0)) 0.0 else sin(rad))
                }

                "cos" -> {
                    val a = stack.removeLastOrNull() ?: throw IllegalArgumentException("Missing operand")
                    val rad = if (isDegrees) Math.toRadians(a) else a
                    stack.addLast(if (isDegrees && (abs(a % 360.0) == 90.0 || abs(a % 360.0) == 270.0)) 0.0 else cos(rad))
                }

                "tan" -> {
                    val a = stack.removeLastOrNull() ?: throw IllegalArgumentException("Missing operand")
                    if (isDegrees && (abs(a % 180.0) == 90.0)) throw ArithmeticException("Undefined tan")
                    val rad = if (isDegrees) Math.toRadians(a) else a
                    stack.addLast(tan(rad))
                }

                "asin" -> {
                    val a = stack.removeLastOrNull() ?: throw IllegalArgumentException("Missing operand")
                    val rad = asin(a)
                    stack.addLast(if (isDegrees) Math.toDegrees(rad) else rad)
                }

                "acos" -> {
                    val a = stack.removeLastOrNull() ?: throw IllegalArgumentException("Missing operand")
                    val rad = acos(a)
                    stack.addLast(if (isDegrees) Math.toDegrees(rad) else rad)
                }

                "atan" -> {
                    val a = stack.removeLastOrNull() ?: throw IllegalArgumentException("Missing operand")
                    val rad = atan(a)
                    stack.addLast(if (isDegrees) Math.toDegrees(rad) else rad)
                }

                "sinh" -> {
                    val a = stack.removeLastOrNull() ?: throw IllegalArgumentException("Missing operand")
                    stack.addLast(sinh(a))
                }

                "cosh" -> {
                    val a = stack.removeLastOrNull() ?: throw IllegalArgumentException("Missing operand")
                    stack.addLast(cosh(a))
                }

                "tanh" -> {
                    val a = stack.removeLastOrNull() ?: throw IllegalArgumentException("Missing operand")
                    stack.addLast(tanh(a))
                }

                "asinh" -> {
                    val a = stack.removeLastOrNull() ?: throw IllegalArgumentException("Missing operand")
                    stack.addLast(asinh(a))
                }

                "acosh" -> {
                    val a = stack.removeLastOrNull() ?: throw IllegalArgumentException("Missing operand")
                    stack.addLast(acosh(a))
                }

                "atanh" -> {
                    val a = stack.removeLastOrNull() ?: throw IllegalArgumentException("Missing operand")
                    stack.addLast(atanh(a))
                }

                "sqrt" -> {
                    val a = stack.removeLastOrNull() ?: throw IllegalArgumentException("Missing operand")
                    if (a < 0) throw ArithmeticException("Square root of negative number")
                    stack.addLast(sqrt(a))
                }

                "cbrt" -> {
                    val a = stack.removeLastOrNull() ?: throw IllegalArgumentException("Missing operand")
                    stack.addLast(cbrt(a))
                }

                "ln" -> {
                    val a = stack.removeLastOrNull() ?: throw IllegalArgumentException("Missing operand")
                    if (a <= 0) throw ArithmeticException("Log of non-positive number")
                    stack.addLast(ln(a))
                }

                "log" -> {
                    val a = stack.removeLastOrNull() ?: throw IllegalArgumentException("Missing operand")
                    if (a <= 0) throw ArithmeticException("Log of non-positive number")
                    stack.addLast(log10(a))
                }

                "log2" -> {
                    val a = stack.removeLastOrNull() ?: throw IllegalArgumentException("Missing operand")
                    if (a <= 0) throw ArithmeticException("Log of non-positive number")
                    stack.addLast(log2(a))
                }

                "abs" -> {
                    val a = stack.removeLastOrNull() ?: throw IllegalArgumentException("Missing operand")
                    stack.addLast(abs(a))
                }

                "fact" -> {
                    val a = stack.removeLastOrNull() ?: throw IllegalArgumentException("Missing operand")
                    val intVal = a.toLong()
                    if (a < 0 || intVal.toDouble() != a || intVal > 170) {
                        throw ArithmeticException("Invalid factorial input")
                    }
                    var f = 1.0
                    for (k in 2..intVal) f *= k
                    stack.addLast(f)
                }

                else -> {
                    val num = token.toDoubleOrNull() ?: throw IllegalArgumentException("Unknown token: $token")
                    stack.addLast(num)
                }
            }
        }

        return stack.singleOrNull() ?: throw IllegalArgumentException("Invalid syntax")
    }

    private fun asinh(x: Double): Double = ln(x + sqrt(x * x + 1.0))
    private fun acosh(x: Double): Double = ln(x + sqrt(x * x - 1.0))
    private fun atanh(x: Double): Double = 0.5 * ln((1.0 + x) / (1.0 - x))

    /**
     * Permutations nPr = n! / (n - r)!
     */
    fun nPr(n: Long, r: Long): Long {
        if (n < 0 || r < 0 || r > n) return 0
        var res = 1L
        for (i in 0 until r) {
            res *= (n - i)
        }
        return res
    }

    /**
     * Combinations nCr = n! / (r! * (n - r)!)
     */
    fun nCr(n: Long, r: Long): Long {
        if (n < 0 || r < 0 || r > n) return 0
        val k = if (r > n - r) n - r else r
        var res = 1L
        for (i in 1..k) {
            res = res * (n - i + 1) / i
        }
        return res
    }
}
