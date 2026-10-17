package com.example.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.math.ExpressionEvaluator
import com.example.model.HistoryItem
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class CalculatorViewModel : ViewModel() {

    private val _expression = MutableStateFlow("")
    val expression: StateFlow<String> = _expression.asStateFlow()

    private val _livePreview = MutableStateFlow<String?>(null)
    val livePreview: StateFlow<String?> = _livePreview.asStateFlow()

    private val _isDegrees = MutableStateFlow(true)
    val isDegrees: StateFlow<Boolean> = _isDegrees.asStateFlow()

    private val _isScientificExpanded = MutableStateFlow(false)
    val isScientificExpanded: StateFlow<Boolean> = _isScientificExpanded.asStateFlow()

    private val _isInverse = MutableStateFlow(false)
    val isInverse: StateFlow<Boolean> = _isInverse.asStateFlow()

    private val _memoryValue = MutableStateFlow<Double?>(null)
    val memoryValue: StateFlow<Double?> = _memoryValue.asStateFlow()

    private val _history = MutableStateFlow<List<HistoryItem>>(emptyList())
    val history: StateFlow<List<HistoryItem>> = _history.asStateFlow()

    private val _lastResult = MutableStateFlow<Double?>(null)

    fun onDigit(d: String) {
        val current = _expression.value
        // If an operator was previously calculated, start new or append
        _expression.value = current + d
        updateLivePreview()
    }

    fun onOperator(op: String) {
        val current = _expression.value
        if (current.isEmpty()) {
            if (op == "-") {
                _expression.value = "-"
            } else if (_lastResult.value != null) {
                _expression.value = ExpressionEvaluator.formatResult(_lastResult.value!!) + " $op "
            }
            updateLivePreview()
            return
        }

        val trimmed = current.trim()
        if (trimmed.endsWith("+") || trimmed.endsWith("-") || trimmed.endsWith("×") || trimmed.endsWith("÷") || trimmed.endsWith("^")) {
            // Replace last operator
            _expression.value = trimmed.dropLast(1).trim() + " $op "
        } else {
            _expression.value = "$trimmed $op "
        }
        updateLivePreview()
    }

    fun onDecimal() {
        val current = _expression.value
        val lastToken = current.split(" ", "+", "-", "×", "÷", "(", ")").lastOrNull() ?: ""
        if (!lastToken.contains(".")) {
            _expression.value = if (current.isEmpty() || current.endsWith(" ")) {
                current + "0."
            } else {
                current + "."
            }
            updateLivePreview()
        }
    }

    fun onParenthesis() {
        val current = _expression.value
        val openCount = current.count { it == '(' }
        val closeCount = current.count { it == ')' }

        // If open > close and last char is a digit, constant, or ), close it
        val trimmed = current.trim()
        val canClose = openCount > closeCount && (
            trimmed.isNotEmpty() && (
                trimmed.last().isDigit() ||
                trimmed.last() == ')' ||
                trimmed.endsWith("π") ||
                trimmed.endsWith("e") ||
                trimmed.endsWith("φ")
            )
        )

        _expression.value = if (canClose) {
            "$current)"
        } else {
            if (current.isNotEmpty() && (current.last().isDigit() || current.last() == ')')) {
                "$current × ("
            } else {
                "$current("
            }
        }
        updateLivePreview()
    }

    fun onFunction(func: String) {
        val current = _expression.value
        val prefix = if (current.isNotEmpty() && (current.last().isDigit() || current.last() == ')')) " × " else ""
        when (func) {
            "x²" -> _expression.value = "$current^2"
            "x³" -> _expression.value = "$current^3"
            "xʸ" -> _expression.value = "$current^"
            "√x", "√" -> _expression.value = "$current$prefix√("
            "³√x", "³√" -> _expression.value = "$current$prefix³√("
            "10ˣ" -> _expression.value = "$current$prefix(10^"
            "eˣ" -> _expression.value = "$current$prefix(e^"
            "2ˣ" -> _expression.value = "$current$prefix(2^"
            "1/x" -> _expression.value = "$current$prefix(1/("
            "n!" -> _expression.value = "$current!"
            "abs" -> _expression.value = "$current${prefix}abs("
            "π" -> _expression.value = "$current${prefix}π"
            "e" -> _expression.value = "$current${prefix}e"
            "φ" -> _expression.value = "$current${prefix}φ"
            else -> {
                // Trigonometric / logarithmic functions: func + "("
                _expression.value = "$current$prefix$func("
            }
        }
        updateLivePreview()
    }

    fun onPercentage() {
        val current = _expression.value
        if (current.isNotEmpty()) {
            _expression.value = "$current%"
            updateLivePreview()
        }
    }

    fun onToggleSign() {
        val current = _expression.value.trim()
        if (current.isEmpty()) return

        // If simple number
        val num = current.toDoubleOrNull()
        if (num != null) {
            val negated = -num
            _expression.value = ExpressionEvaluator.formatResult(negated)
            updateLivePreview()
            return
        }

        // Wrap or toggle negation on expression
        if (current.startsWith("-(") && current.endsWith(")")) {
            _expression.value = current.substring(2, current.length - 1)
        } else {
            _expression.value = "-($current)"
        }
        updateLivePreview()
    }

    fun onBackspace() {
        val current = _expression.value
        if (current.isNotEmpty()) {
            // Trim space if trailing
            _expression.value = if (current.endsWith(" ")) {
                current.dropLast(2)
            } else {
                current.dropLast(1)
            }
            updateLivePreview()
        }
    }

    fun onClear() {
        _expression.value = ""
        _livePreview.value = null
    }

    fun onEqual() {
        val expr = _expression.value.trim()
        if (expr.isEmpty()) return

        val result = ExpressionEvaluator.evaluate(expr, _isDegrees.value)
        result.onSuccess { res ->
            val formatted = ExpressionEvaluator.formatResult(res)
            _lastResult.value = res

            // Add to history
            val item = HistoryItem(
                expression = expr,
                result = formatted,
                numericResult = res
            )
            _history.value = listOf(item) + _history.value

            _expression.value = formatted
            _livePreview.value = null
        }.onFailure {
            _livePreview.value = "Error"
        }
    }

    private fun updateLivePreview() {
        val expr = _expression.value.trim()
        if (expr.isEmpty()) {
            _livePreview.value = null
            return
        }
        val preview = ExpressionEvaluator.evaluatePreview(expr, _isDegrees.value)
        _livePreview.value = preview?.let { ExpressionEvaluator.formatResult(it) }
    }

    fun toggleAngleUnit() {
        _isDegrees.value = !_isDegrees.value
        updateLivePreview()
    }

    fun toggleScientific() {
        _isScientificExpanded.value = !_isScientificExpanded.value
    }

    fun toggleInverse() {
        _isInverse.value = !_isInverse.value
    }

    // Memory operations
    fun memoryClear() {
        _memoryValue.value = null
    }

    fun memoryRecall() {
        _memoryValue.value?.let { mem ->
            val formatted = ExpressionEvaluator.formatResult(mem)
            _expression.value = _expression.value + formatted
            updateLivePreview()
        }
    }

    fun memoryAdd() {
        val currentRes = _lastResult.value ?: ExpressionEvaluator.evaluatePreview(_expression.value, _isDegrees.value)
        if (currentRes != null) {
            _memoryValue.value = (_memoryValue.value ?: 0.0) + currentRes
        }
    }

    fun memorySubtract() {
        val currentRes = _lastResult.value ?: ExpressionEvaluator.evaluatePreview(_expression.value, _isDegrees.value)
        if (currentRes != null) {
            _memoryValue.value = (_memoryValue.value ?: 0.0) - currentRes
        }
    }

    fun memoryStore() {
        val currentRes = _lastResult.value ?: ExpressionEvaluator.evaluatePreview(_expression.value, _isDegrees.value)
        if (currentRes != null) {
            _memoryValue.value = currentRes
        }
    }

    fun reuseHistory(item: HistoryItem) {
        _expression.value = item.result
        _lastResult.value = item.numericResult
        updateLivePreview()
    }

    fun clearHistory() {
        _history.value = emptyList()
    }
}
