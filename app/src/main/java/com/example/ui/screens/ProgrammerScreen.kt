package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.components.CalcKey
import com.example.ui.components.CalcKeyType

enum class NumBase(val radix: Int, val title: String) {
    HEX(16, "HEX"),
    DEC(10, "DEC"),
    OCT(8, "OCT"),
    BIN(2, "BIN")
}

enum class WordSize(val bits: Int, val title: String, val mask: Long) {
    QWORD(64, "QWORD", -1L),
    DWORD(32, "DWORD", 0xFFFFFFFFL),
    WORD(16, "WORD", 0xFFFFL),
    BYTE(8, "BYTE", 0xFFL)
}

@Composable
fun ProgrammerScreen(
    modifier: Modifier = Modifier
) {
    var activeBase by remember { mutableStateOf(NumBase.DEC) }
    var wordSize by remember { mutableStateOf(WordSize.QWORD) }
    var currentValue by remember { mutableStateOf(0L) }
    var pendingOp by remember { mutableStateOf<String?>(null) }
    var storedValue by remember { mutableStateOf<Long?>(null) }
    var enteringNewNumber by remember { mutableStateOf(false) }

    fun maskValue(v: Long): Long {
        return when (wordSize) {
            WordSize.QWORD -> v
            WordSize.DWORD -> v and 0xFFFFFFFFL
            WordSize.WORD -> v and 0xFFFFL
            WordSize.BYTE -> v and 0xFFL
        }
    }

    val maskedCurrent = maskValue(currentValue)

    val hexStr = java.lang.Long.toHexString(maskedCurrent).uppercase()
    val decStr = maskedCurrent.toString()
    val octStr = java.lang.Long.toOctalString(maskedCurrent)
    val binStr = java.lang.Long.toBinaryString(maskedCurrent)

    fun onDigit(d: String) {
        val currentStr = when (activeBase) {
            NumBase.HEX -> hexStr
            NumBase.DEC -> decStr
            NumBase.OCT -> octStr
            NumBase.BIN -> binStr
        }

        val newStr = if (enteringNewNumber || currentStr == "0") d else currentStr + d
        try {
            val parsed = when (activeBase) {
                NumBase.HEX -> java.lang.Long.parseUnsignedLong(newStr, 16)
                NumBase.DEC -> java.lang.Long.parseLong(newStr, 10)
                NumBase.OCT -> java.lang.Long.parseUnsignedLong(newStr, 8)
                NumBase.BIN -> java.lang.Long.parseUnsignedLong(newStr, 2)
            }
            currentValue = maskValue(parsed)
            enteringNewNumber = false
        } catch (_: Exception) {}
    }

    fun onOp(op: String) {
        if (op == "NOT") {
            currentValue = maskValue(currentValue.inv())
            return
        }
        storedValue = currentValue
        pendingOp = op
        enteringNewNumber = true
    }

    fun onEquals() {
        val st = storedValue
        val op = pendingOp
        if (st != null && op != null) {
            val result = when (op) {
                "AND" -> st and currentValue
                "OR" -> st or currentValue
                "XOR" -> st xor currentValue
                "LSH" -> st shl (currentValue.toInt() and 0x3F)
                "RSH" -> st ushr (currentValue.toInt() and 0x3F)
                "+" -> st + currentValue
                "-" -> st - currentValue
                "×" -> st * currentValue
                "÷" -> if (currentValue != 0L) st / currentValue else 0L
                else -> currentValue
            }
            currentValue = maskValue(result)
            storedValue = null
            pendingOp = null
            enteringNewNumber = true
        }
    }

    fun onClear() {
        currentValue = 0L
        storedValue = null
        pendingOp = null
        enteringNewNumber = false
    }

    fun onBackspace() {
        val currentStr = when (activeBase) {
            NumBase.HEX -> hexStr
            NumBase.DEC -> decStr
            NumBase.OCT -> octStr
            NumBase.BIN -> binStr
        }
        val newStr = if (currentStr.length > 1) currentStr.dropLast(1) else "0"
        try {
            val parsed = java.lang.Long.parseUnsignedLong(newStr, activeBase.radix)
            currentValue = maskValue(parsed)
        } catch (_: Exception) {
            currentValue = 0L
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 14.dp, vertical = 6.dp),
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Column {
            // Word size selector
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                WordSize.values().forEach { ws ->
                    val isSelected = ws == wordSize
                    FilterChip(
                        selected = isSelected,
                        onClick = {
                            wordSize = ws
                            currentValue = maskValue(currentValue)
                        },
                        label = { Text(ws.title, fontSize = 11.sp) },
                        modifier = Modifier.weight(1f).testTag("word_size_${ws.title.lowercase()}"),
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                            selectedLabelColor = MaterialTheme.colorScheme.primary
                        )
                    )
                }
            }

            Spacer(modifier = Modifier.height(6.dp))

            // Radix rows display
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    listOf(
                        NumBase.HEX to hexStr,
                        NumBase.DEC to decStr,
                        NumBase.OCT to octStr,
                        NumBase.BIN to binStr
                    ).forEach { (base, valStr) ->
                        val isSelected = base == activeBase
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("select_base_${base.title.lowercase()}")
                                .clickable { activeBase = base },
                            shape = RoundedCornerShape(8.dp),
                            color = if (isSelected) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f) else Color.Transparent
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 8.dp, vertical = 4.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = base.title,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Text(
                                    text = valStr,
                                    fontSize = if (base == NumBase.BIN && valStr.length > 20) 11.sp else 14.sp,
                                    fontFamily = FontFamily.Monospace,
                                    fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal,
                                    color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface,
                                    maxLines = 1,
                                    textAlign = TextAlign.End
                                )
                            }
                        }
                    }
                }
            }

            // Bitwise operations bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                listOf("AND", "OR", "XOR", "NOT", "LSH", "RSH").forEach { op ->
                    Surface(
                        modifier = Modifier
                            .weight(1f)
                            .testTag("op_${op.lowercase()}")
                            .clickable { onOp(op) },
                        shape = RoundedCornerShape(8.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f)
                    ) {
                        Text(
                            text = op,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Medium,
                            color = MaterialTheme.colorScheme.secondary,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.padding(vertical = 6.dp)
                        )
                    }
                }
            }
        }

        // PROGRAMMER KEYPAD
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 6.dp),
            verticalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            val keyHeight = 44.dp
            val isHex = activeBase == NumBase.HEX
            val isOct = activeBase == NumBase.OCT || activeBase == NumBase.DEC || isHex
            val isBin = activeBase == NumBase.BIN

            // Row 1: A, B, C, D, AC
            Row(modifier = Modifier.fillMaxWidth().height(keyHeight), horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                CalcKey(text = "A", onClick = { if (isHex) onDigit("A") }, type = if (isHex) CalcKeyType.SCIENTIFIC else CalcKeyType.NUMBER, modifier = Modifier.weight(1f))
                CalcKey(text = "B", onClick = { if (isHex) onDigit("B") }, type = if (isHex) CalcKeyType.SCIENTIFIC else CalcKeyType.NUMBER, modifier = Modifier.weight(1f))
                CalcKey(text = "C", onClick = { if (isHex) onDigit("C") }, type = if (isHex) CalcKeyType.SCIENTIFIC else CalcKeyType.NUMBER, modifier = Modifier.weight(1f))
                CalcKey(text = "D", onClick = { if (isHex) onDigit("D") }, type = if (isHex) CalcKeyType.SCIENTIFIC else CalcKeyType.NUMBER, modifier = Modifier.weight(1f))
                CalcKey(text = "AC", onClick = { onClear() }, type = CalcKeyType.ACTION, fontSize = 16.sp, modifier = Modifier.weight(1f))
            }

            // Row 2: E, F, 7, 8, ÷
            Row(modifier = Modifier.fillMaxWidth().height(keyHeight), horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                CalcKey(text = "E", onClick = { if (isHex) onDigit("E") }, type = if (isHex) CalcKeyType.SCIENTIFIC else CalcKeyType.NUMBER, modifier = Modifier.weight(1f))
                CalcKey(text = "F", onClick = { if (isHex) onDigit("F") }, type = if (isHex) CalcKeyType.SCIENTIFIC else CalcKeyType.NUMBER, modifier = Modifier.weight(1f))
                CalcKey(text = "7", onClick = { if (!isBin) onDigit("7") }, modifier = Modifier.weight(1f))
                CalcKey(text = "8", onClick = { if (!isBin && activeBase != NumBase.OCT) onDigit("8") }, modifier = Modifier.weight(1f))
                CalcKey(text = "÷", onClick = { onOp("÷") }, type = CalcKeyType.OPERATOR, fontSize = 20.sp, modifier = Modifier.weight(1f))
            }

            // Row 3: 4, 5, 6, 9, ×
            Row(modifier = Modifier.fillMaxWidth().height(keyHeight), horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                CalcKey(text = "4", onClick = { if (!isBin) onDigit("4") }, modifier = Modifier.weight(1f))
                CalcKey(text = "5", onClick = { if (!isBin) onDigit("5") }, modifier = Modifier.weight(1f))
                CalcKey(text = "6", onClick = { if (!isBin) onDigit("6") }, modifier = Modifier.weight(1f))
                CalcKey(text = "9", onClick = { if (!isBin && activeBase != NumBase.OCT) onDigit("9") }, modifier = Modifier.weight(1f))
                CalcKey(text = "×", onClick = { onOp("×") }, type = CalcKeyType.OPERATOR, fontSize = 20.sp, modifier = Modifier.weight(1f))
            }

            // Row 4: 1, 2, 3, -, ⌫
            Row(modifier = Modifier.fillMaxWidth().height(keyHeight), horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                CalcKey(text = "1", onClick = { onDigit("1") }, modifier = Modifier.weight(1f))
                CalcKey(text = "2", onClick = { if (!isBin) onDigit("2") }, modifier = Modifier.weight(1f))
                CalcKey(text = "3", onClick = { if (!isBin) onDigit("3") }, modifier = Modifier.weight(1f))
                CalcKey(text = "-", onClick = { onOp("-") }, type = CalcKeyType.OPERATOR, fontSize = 22.sp, modifier = Modifier.weight(1f))
                CalcKey(text = "⌫", onClick = { onBackspace() }, type = CalcKeyType.ACTION, fontSize = 18.sp, modifier = Modifier.weight(1f))
            }

            // Row 5: 0, 00, +, =
            Row(modifier = Modifier.fillMaxWidth().height(keyHeight), horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                CalcKey(text = "0", onClick = { onDigit("0") }, modifier = Modifier.weight(1.5f))
                CalcKey(text = "00", onClick = { onDigit("0"); onDigit("0") }, modifier = Modifier.weight(1f))
                CalcKey(text = "+", onClick = { onOp("+") }, type = CalcKeyType.OPERATOR, fontSize = 20.sp, modifier = Modifier.weight(1f))
                CalcKey(text = "=", onClick = { onEquals() }, type = CalcKeyType.EQUALS, fontSize = 22.sp, modifier = Modifier.weight(1.5f))
            }
        }
    }
}
