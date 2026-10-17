package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Backspace
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.components.CalcKey
import com.example.ui.components.CalcKeyType
import com.example.ui.theme.AmberAccent
import com.example.viewmodel.CalculatorViewModel

@Composable
fun ScientificScreen(
    viewModel: CalculatorViewModel,
    modifier: Modifier = Modifier
) {
    val expression by viewModel.expression.collectAsState()
    val livePreview by viewModel.livePreview.collectAsState()
    val isDegrees by viewModel.isDegrees.collectAsState()
    val isScientificExpanded by viewModel.isScientificExpanded.collectAsState()
    val isInverse by viewModel.isInverse.collectAsState()
    val memoryValue by viewModel.memoryValue.collectAsState()
    val history by viewModel.history.collectAsState()

    var showHistorySheet by remember { mutableStateOf(false) }

    val exprScrollState = rememberScrollState()

    LaunchedEffect(expression) {
        exprScrollState.animateScrollTo(exprScrollState.maxValue)
    }

    if (showHistorySheet) {
        HistorySheet(
            historyList = history,
            onSelectHistory = { item -> viewModel.reuseHistory(item) },
            onClearHistory = { viewModel.clearHistory() },
            onDismiss = { showHistorySheet = false }
        )
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 14.dp, vertical = 6.dp),
        verticalArrangement = Arrangement.Bottom
    ) {
        // TOP DISPLAY SECTION
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .padding(horizontal = 8.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.Bottom,
            horizontalAlignment = Alignment.End
        ) {
            // Memory indicator
            if (memoryValue != null) {
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.6f),
                    modifier = Modifier.padding(bottom = 6.dp)
                ) {
                    Text(
                        text = "M: ${memoryValue?.let { com.example.math.ExpressionEvaluator.formatResult(it) }}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.secondary,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                        fontSize = 11.sp
                    )
                }
            }

            // Primary expression
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(exprScrollState),
                horizontalArrangement = Arrangement.End,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = if (expression.isEmpty()) "0" else expression,
                    color = if (expression.isEmpty()) MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f) else MaterialTheme.colorScheme.onSurface,
                    fontSize = if (expression.length > 14) 34.sp else 46.sp,
                    fontWeight = FontWeight.Medium,
                    fontFamily = FontFamily.SansSerif,
                    textAlign = TextAlign.End,
                    maxLines = 1,
                    modifier = Modifier.testTag("expression_display")
                )
            }

            Spacer(modifier = Modifier.height(6.dp))

            // Live preview result
            Text(
                text = livePreview?.let { "= $it" } ?: "",
                color = MaterialTheme.colorScheme.primary.copy(alpha = 0.85f),
                fontSize = 24.sp,
                fontWeight = FontWeight.Normal,
                textAlign = TextAlign.End,
                maxLines = 1,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("live_preview_display")
            )
        }

        // TOOLBAR ROW: DEG/RAD, 2nd, fx expander, History
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 4.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Angle unit switch
                FilterChip(
                    selected = true,
                    onClick = { viewModel.toggleAngleUnit() },
                    label = {
                        Text(
                            text = if (isDegrees) "DEG" else "RAD",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = MaterialTheme.colorScheme.surfaceVariant,
                        selectedLabelColor = MaterialTheme.colorScheme.primary
                    ),
                    modifier = Modifier.testTag("angle_unit_chip")
                )

                // Scientific toggle chip
                FilterChip(
                    selected = isScientificExpanded,
                    onClick = { viewModel.toggleScientific() },
                    label = {
                        Text(
                            text = if (isScientificExpanded) "Scientific ▲" else "Scientific ▼",
                            fontSize = 12.sp
                        )
                    },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                        selectedLabelColor = MaterialTheme.colorScheme.primary,
                        containerColor = MaterialTheme.colorScheme.surfaceVariant
                    ),
                    modifier = Modifier.testTag("scientific_toggle_chip")
                )

                // Quick smart parentheses
                FilterChip(
                    selected = false,
                    onClick = { viewModel.onParenthesis() },
                    label = {
                        Text(
                            text = "( )",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    },
                    colors = FilterChipDefaults.filterChipColors(
                        containerColor = MaterialTheme.colorScheme.surfaceVariant,
                        labelColor = MaterialTheme.colorScheme.onSurfaceVariant
                    ),
                    modifier = Modifier.testTag("quick_parenthesis_chip")
                )
            }

            // History button
            IconButton(
                onClick = { showHistorySheet = true },
                modifier = Modifier.testTag("history_button")
            ) {
                Icon(
                    imageVector = Icons.Default.History,
                    contentDescription = "History",
                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        Spacer(modifier = Modifier.height(4.dp))

        // SCIENTIFIC EXPANDED SECTION
        AnimatedVisibility(
            visible = isScientificExpanded,
            enter = expandVertically() + fadeIn(),
            exit = shrinkVertically() + fadeOut()
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 6.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                // Row 1: 2nd, sin, cos, tan, ln
                Row(
                    modifier = Modifier.fillMaxWidth().height(42.dp),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    CalcKey(
                        text = if (isInverse) "1st" else "2nd",
                        onClick = { viewModel.toggleInverse() },
                        type = CalcKeyType.SCIENTIFIC,
                        fontSize = 13.sp,
                        modifier = Modifier.weight(1f)
                    )
                    CalcKey(
                        text = if (isInverse) "sin⁻¹" else "sin",
                        onClick = { viewModel.onFunction(if (isInverse) "asin" else "sin") },
                        type = CalcKeyType.SCIENTIFIC,
                        fontSize = 13.sp,
                        modifier = Modifier.weight(1f)
                    )
                    CalcKey(
                        text = if (isInverse) "cos⁻¹" else "cos",
                        onClick = { viewModel.onFunction(if (isInverse) "acos" else "cos") },
                        type = CalcKeyType.SCIENTIFIC,
                        fontSize = 13.sp,
                        modifier = Modifier.weight(1f)
                    )
                    CalcKey(
                        text = if (isInverse) "tan⁻¹" else "tan",
                        onClick = { viewModel.onFunction(if (isInverse) "atan" else "tan") },
                        type = CalcKeyType.SCIENTIFIC,
                        fontSize = 13.sp,
                        modifier = Modifier.weight(1f)
                    )
                    CalcKey(
                        text = if (isInverse) "eˣ" else "ln",
                        onClick = { viewModel.onFunction(if (isInverse) "eˣ" else "ln") },
                        type = CalcKeyType.SCIENTIFIC,
                        fontSize = 13.sp,
                        modifier = Modifier.weight(1f)
                    )
                }

                // Row 2: log, sqrt, pow, factorial, 1/x
                Row(
                    modifier = Modifier.fillMaxWidth().height(42.dp),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    CalcKey(
                        text = if (isInverse) "10ˣ" else "log",
                        onClick = { viewModel.onFunction(if (isInverse) "10ˣ" else "log") },
                        type = CalcKeyType.SCIENTIFIC,
                        fontSize = 13.sp,
                        modifier = Modifier.weight(1f)
                    )
                    CalcKey(
                        text = if (isInverse) "x²" else "√x",
                        onClick = { viewModel.onFunction(if (isInverse) "x²" else "√x") },
                        type = CalcKeyType.SCIENTIFIC,
                        fontSize = 13.sp,
                        modifier = Modifier.weight(1f)
                    )
                    CalcKey(
                        text = if (isInverse) "x³" else "xʸ",
                        onClick = { viewModel.onFunction(if (isInverse) "x³" else "xʸ") },
                        type = CalcKeyType.SCIENTIFIC,
                        fontSize = 13.sp,
                        modifier = Modifier.weight(1f)
                    )
                    CalcKey(
                        text = "n!",
                        onClick = { viewModel.onFunction("n!") },
                        type = CalcKeyType.SCIENTIFIC,
                        fontSize = 13.sp,
                        modifier = Modifier.weight(1f)
                    )
                    CalcKey(
                        text = "1/x",
                        onClick = { viewModel.onFunction("1/x") },
                        type = CalcKeyType.SCIENTIFIC,
                        fontSize = 13.sp,
                        modifier = Modifier.weight(1f)
                    )
                }

                // Row 3: constants & hyperbolic / memory
                Row(
                    modifier = Modifier.fillMaxWidth().height(42.dp),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    CalcKey(
                        text = "π",
                        onClick = { viewModel.onFunction("π") },
                        type = CalcKeyType.SCIENTIFIC,
                        fontSize = 15.sp,
                        modifier = Modifier.weight(1f)
                    )
                    CalcKey(
                        text = "e",
                        onClick = { viewModel.onFunction("e") },
                        type = CalcKeyType.SCIENTIFIC,
                        fontSize = 15.sp,
                        modifier = Modifier.weight(1f)
                    )
                    CalcKey(
                        text = "MC",
                        onClick = { viewModel.memoryClear() },
                        type = CalcKeyType.SCIENTIFIC,
                        fontSize = 12.sp,
                        modifier = Modifier.weight(1f)
                    )
                    CalcKey(
                        text = "MR",
                        onClick = { viewModel.memoryRecall() },
                        type = CalcKeyType.SCIENTIFIC,
                        fontSize = 12.sp,
                        modifier = Modifier.weight(1f)
                    )
                    CalcKey(
                        text = "M+",
                        onClick = { viewModel.memoryAdd() },
                        type = CalcKeyType.SCIENTIFIC,
                        fontSize = 12.sp,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }

        // PRIMARY KEYPAD (4 columns x 5 rows)
        val buttonHeight = if (isScientificExpanded) 52.dp else 64.dp
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(7.dp)
        ) {
            // Row 1: AC, ⌫, %, ÷
            Row(
                modifier = Modifier.fillMaxWidth().height(buttonHeight),
                horizontalArrangement = Arrangement.spacedBy(7.dp)
            ) {
                CalcKey(
                    text = "AC",
                    onClick = { viewModel.onClear() },
                    type = CalcKeyType.ACTION,
                    fontSize = 20.sp,
                    modifier = Modifier.weight(1f)
                )
                CalcKey(
                    text = "⌫",
                    onClick = { viewModel.onBackspace() },
                    type = CalcKeyType.ACTION,
                    fontSize = 20.sp,
                    modifier = Modifier.weight(1f)
                )
                CalcKey(
                    text = "%",
                    onClick = { viewModel.onPercentage() },
                    type = CalcKeyType.OPERATOR,
                    fontSize = 20.sp,
                    modifier = Modifier.weight(1f)
                )
                CalcKey(
                    text = "÷",
                    onClick = { viewModel.onOperator("÷") },
                    type = CalcKeyType.OPERATOR,
                    fontSize = 24.sp,
                    modifier = Modifier.weight(1f)
                )
            }

            // Row 2: 7, 8, 9, ×
            Row(
                modifier = Modifier.fillMaxWidth().height(buttonHeight),
                horizontalArrangement = Arrangement.spacedBy(7.dp)
            ) {
                CalcKey(
                    text = "7",
                    onClick = { viewModel.onDigit("7") },
                    type = CalcKeyType.NUMBER,
                    modifier = Modifier.weight(1f)
                )
                CalcKey(
                    text = "8",
                    onClick = { viewModel.onDigit("8") },
                    type = CalcKeyType.NUMBER,
                    modifier = Modifier.weight(1f)
                )
                CalcKey(
                    text = "9",
                    onClick = { viewModel.onDigit("9") },
                    type = CalcKeyType.NUMBER,
                    modifier = Modifier.weight(1f)
                )
                CalcKey(
                    text = "×",
                    onClick = { viewModel.onOperator("×") },
                    type = CalcKeyType.OPERATOR,
                    fontSize = 24.sp,
                    modifier = Modifier.weight(1f)
                )
            }

            // Row 3: 4, 5, 6, -
            Row(
                modifier = Modifier.fillMaxWidth().height(buttonHeight),
                horizontalArrangement = Arrangement.spacedBy(7.dp)
            ) {
                CalcKey(
                    text = "4",
                    onClick = { viewModel.onDigit("4") },
                    type = CalcKeyType.NUMBER,
                    modifier = Modifier.weight(1f)
                )
                CalcKey(
                    text = "5",
                    onClick = { viewModel.onDigit("5") },
                    type = CalcKeyType.NUMBER,
                    modifier = Modifier.weight(1f)
                )
                CalcKey(
                    text = "6",
                    onClick = { viewModel.onDigit("6") },
                    type = CalcKeyType.NUMBER,
                    modifier = Modifier.weight(1f)
                )
                CalcKey(
                    text = "-",
                    onClick = { viewModel.onOperator("-") },
                    type = CalcKeyType.OPERATOR,
                    fontSize = 26.sp,
                    modifier = Modifier.weight(1f)
                )
            }

            // Row 4: 1, 2, 3, +
            Row(
                modifier = Modifier.fillMaxWidth().height(buttonHeight),
                horizontalArrangement = Arrangement.spacedBy(7.dp)
            ) {
                CalcKey(
                    text = "1",
                    onClick = { viewModel.onDigit("1") },
                    type = CalcKeyType.NUMBER,
                    modifier = Modifier.weight(1f)
                )
                CalcKey(
                    text = "2",
                    onClick = { viewModel.onDigit("2") },
                    type = CalcKeyType.NUMBER,
                    modifier = Modifier.weight(1f)
                )
                CalcKey(
                    text = "3",
                    onClick = { viewModel.onDigit("3") },
                    type = CalcKeyType.NUMBER,
                    modifier = Modifier.weight(1f)
                )
                CalcKey(
                    text = "+",
                    onClick = { viewModel.onOperator("+") },
                    type = CalcKeyType.OPERATOR,
                    fontSize = 24.sp,
                    modifier = Modifier.weight(1f)
                )
            }

            // Row 5: ±, 0, ., =
            Row(
                modifier = Modifier.fillMaxWidth().height(buttonHeight),
                horizontalArrangement = Arrangement.spacedBy(7.dp)
            ) {
                CalcKey(
                    text = "±",
                    onClick = { viewModel.onToggleSign() },
                    type = CalcKeyType.NUMBER,
                    fontSize = 20.sp,
                    modifier = Modifier.weight(1f)
                )
                CalcKey(
                    text = "0",
                    onClick = { viewModel.onDigit("0") },
                    type = CalcKeyType.NUMBER,
                    modifier = Modifier.weight(1f)
                )
                CalcKey(
                    text = ".",
                    onClick = { viewModel.onDecimal() },
                    type = CalcKeyType.NUMBER,
                    fontSize = 24.sp,
                    modifier = Modifier.weight(1f)
                )
                CalcKey(
                    text = "=",
                    onClick = { viewModel.onEqual() },
                    type = CalcKeyType.EQUALS,
                    fontSize = 26.sp,
                    modifier = Modifier.weight(1f)
                )
            }
        }
        Spacer(modifier = Modifier.height(10.dp))
    }
}
