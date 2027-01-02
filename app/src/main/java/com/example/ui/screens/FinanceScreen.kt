package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.text.DecimalFormat
import java.text.DecimalFormatSymbols
import java.util.Locale
import kotlin.math.pow

enum class FinanceTab(val title: String) {
    LOAN("Loan & EMI"),
    TIP("Tip & Split"),
    DISCOUNT("Discount"),
    INVESTMENT("Investment")
}

@Composable
fun FinanceScreen(
    modifier: Modifier = Modifier,
    initialTab: FinanceTab = FinanceTab.LOAN,
    availableTabs: List<FinanceTab> = FinanceTab.values().toList()
) {
    var activeTab by remember(initialTab) { mutableStateOf(initialTab) }
    val scrollState = rememberScrollState()

    val symbols = DecimalFormatSymbols(Locale.US).apply { groupingSeparator = ',' }
    val df = DecimalFormat("#,##0.00", symbols)

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp, vertical = 6.dp)
    ) {
        // Segmented Tab Row
        Surface(
            shape = RoundedCornerShape(16.dp),
            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(4.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                availableTabs.forEach { tab ->
                    val isSelected = tab == activeTab
                    Surface(
                        modifier = Modifier
                            .weight(1f)
                            .testTag("finance_tab_${tab.name.lowercase()}")
                            .clickable { activeTab = tab },
                        shape = RoundedCornerShape(12.dp),
                        color = if (isSelected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.0f)
                    ) {
                        Text(
                            text = tab.title,
                            fontSize = 12.sp,
                            fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal,
                            color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.padding(vertical = 8.dp)
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .verticalScroll(scrollState),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            when (activeTab) {
                FinanceTab.LOAN -> LoanCalculatorView(df)
                FinanceTab.TIP -> TipCalculatorView(df)
                FinanceTab.DISCOUNT -> DiscountCalculatorView(df)
                FinanceTab.INVESTMENT -> InvestmentCalculatorView(df)
            }
        }
    }
}

@Composable
fun LoanCalculatorView(df: DecimalFormat) {
    var principal by remember { mutableStateOf("250000") }
    var interestRate by remember { mutableStateOf("6.5") }
    var termYears by remember { mutableStateOf("30") }

    val p = principal.toDoubleOrNull() ?: 0.0
    val r = (interestRate.toDoubleOrNull() ?: 0.0) / 100.0 / 12.0
    val n = (termYears.toDoubleOrNull() ?: 0.0) * 12.0

    val emi = if (p > 0 && r > 0 && n > 0) {
        p * r * (1.0 + r).pow(n) / ((1.0 + r).pow(n) - 1.0)
    } else 0.0

    val totalPayment = if (emi > 0) emi * n else 0.0
    val totalInterest = if (totalPayment > p) totalPayment - p else 0.0
    val principalRatio = if (totalPayment > 0) (p / totalPayment).toFloat() else 0.5f

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        OutlinedTextField(
            value = principal,
            onValueChange = { principal = it.filter { c -> c.isDigit() || c == '.' } },
            label = { Text("Loan Amount ($)") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth().testTag("loan_amount_input"),
            shape = RoundedCornerShape(14.dp)
        )

        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            OutlinedTextField(
                value = interestRate,
                onValueChange = { interestRate = it.filter { c -> c.isDigit() || c == '.' } },
                label = { Text("Annual Rate (%)") },
                singleLine = true,
                modifier = Modifier.weight(1f).testTag("loan_rate_input"),
                shape = RoundedCornerShape(14.dp)
            )
            OutlinedTextField(
                value = termYears,
                onValueChange = { termYears = it.filter { c -> c.isDigit() } },
                label = { Text("Term (Years)") },
                singleLine = true,
                modifier = Modifier.weight(1f).testTag("loan_term_input"),
                shape = RoundedCornerShape(14.dp)
            )
        }

        // Summary Card
        Surface(
            shape = RoundedCornerShape(18.dp),
            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)),
            modifier = Modifier.fillMaxWidth().testTag("loan_summary_card")
        ) {
            Column(
                modifier = Modifier.padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text("Monthly Payment (EMI)", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Text(
                    text = "$ ${df.format(emi)}",
                    fontSize = 32.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )

                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f))

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Column {
                        Text("Total Interest", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text("$ ${df.format(totalInterest)}", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.onSurface)
                    }
                    Column(horizontalAlignment = Alignment.End) {
                        Text("Total Payment", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text("$ ${df.format(totalPayment)}", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.onSurface)
                    }
                }

                // Visual Principal vs Interest Progress Bar
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(10.dp)
                            .clip(RoundedCornerShape(5.dp))
                    ) {
                        Box(
                            modifier = Modifier
                                .weight(principalRatio.coerceIn(0.01f, 0.99f))
                                .fillMaxHeight()
                                .background(MaterialTheme.colorScheme.primary)
                        )
                        Box(
                            modifier = Modifier
                                .weight((1f - principalRatio).coerceIn(0.01f, 0.99f))
                                .fillMaxHeight()
                                .background(MaterialTheme.colorScheme.secondary)
                        )
                    }
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("Principal (${(principalRatio * 100).toInt()}%)", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                        Text("Interest (${((1f - principalRatio) * 100).toInt()}%)", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.secondary)
                    }
                }
            }
        }
    }
}

@Composable
fun TipCalculatorView(df: DecimalFormat) {
    var billAmount by remember { mutableStateOf("85.00") }
    var selectedTipPercent by remember { mutableStateOf(18) }
    var splitCount by remember { mutableStateOf(2) }
    var roundUp by remember { mutableStateOf(false) }

    val bill = billAmount.toDoubleOrNull() ?: 0.0
    val rawTip = bill * (selectedTipPercent / 100.0)
    val rawTotal = bill + rawTip
    val finalTotal = if (roundUp) kotlin.math.ceil(rawTotal) else rawTotal
    val finalTip = finalTotal - bill
    val perPerson = if (splitCount > 0) finalTotal / splitCount else finalTotal
    val perPersonTip = if (splitCount > 0) finalTip / splitCount else finalTip

    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
        OutlinedTextField(
            value = billAmount,
            onValueChange = { billAmount = it.filter { c -> c.isDigit() || c == '.' } },
            label = { Text("Bill Amount ($)") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth().testTag("tip_bill_input"),
            shape = RoundedCornerShape(14.dp)
        )

        // Tip Percentage Chips
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text("Tip Percentage", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf(10, 15, 18, 20, 25).forEach { pct ->
                    val isSelected = pct == selectedTipPercent
                    FilterChip(
                        selected = isSelected,
                        onClick = { selectedTipPercent = pct },
                        label = { Text("$pct%") },
                        modifier = Modifier.weight(1f).testTag("tip_pct_$pct"),
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                            selectedLabelColor = MaterialTheme.colorScheme.primary
                        )
                    )
                }
            }
        }

        // Split Between
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text("Split Between", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.onSurface)
                Text("$splitCount people", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }

            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilledTonalIconButton(
                    onClick = { if (splitCount > 1) splitCount-- },
                    modifier = Modifier.size(38.dp).testTag("split_minus_btn")
                ) {
                    Icon(Icons.Default.Remove, contentDescription = "Decrease")
                }
                Text("$splitCount", fontSize = 18.sp, fontWeight = FontWeight.Bold, modifier = Modifier.widthIn(min = 28.dp), textAlign = TextAlign.Center)
                FilledTonalIconButton(
                    onClick = { if (splitCount < 50) splitCount++ },
                    modifier = Modifier.size(38.dp).testTag("split_plus_btn")
                ) {
                    Icon(Icons.Default.Add, contentDescription = "Increase")
                }
            }
        }

        // Round up toggle
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("Round Up Total", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurface)
            Switch(
                checked = roundUp,
                onCheckedChange = { roundUp = it },
                modifier = Modifier.testTag("round_up_switch")
            )
        }

        // Results Card
        Surface(
            shape = RoundedCornerShape(18.dp),
            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)),
            modifier = Modifier.fillMaxWidth().testTag("tip_result_card")
        ) {
            Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Column {
                        Text("Per Person", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text("$ ${df.format(perPerson)}", fontSize = 28.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                    }
                    Column(horizontalAlignment = Alignment.End) {
                        Text("Per Person Tip", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text("$ ${df.format(perPersonTip)}", fontSize = 18.sp, fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.onSurface)
                    }
                }

                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f))

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("Total Tip: $ ${df.format(finalTip)}", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text("Total Bill: $ ${df.format(finalTotal)}", style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
                }
            }
        }
    }
}

@Composable
fun DiscountCalculatorView(df: DecimalFormat) {
    var price by remember { mutableStateOf("120.00") }
    var discountPercent by remember { mutableStateOf("25") }
    var taxPercent by remember { mutableStateOf("8.5") }

    val orig = price.toDoubleOrNull() ?: 0.0
    val discPct = (discountPercent.toDoubleOrNull() ?: 0.0) / 100.0
    val taxPct = (taxPercent.toDoubleOrNull() ?: 0.0) / 100.0

    val savings = orig * discPct
    val discountedPrice = orig - savings
    val taxAmount = discountedPrice * taxPct
    val finalPrice = discountedPrice + taxAmount

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        OutlinedTextField(
            value = price,
            onValueChange = { price = it.filter { c -> c.isDigit() || c == '.' } },
            label = { Text("Original Price ($)") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth().testTag("discount_price_input"),
            shape = RoundedCornerShape(14.dp)
        )

        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            OutlinedTextField(
                value = discountPercent,
                onValueChange = { discountPercent = it.filter { c -> c.isDigit() || c == '.' } },
                label = { Text("Discount (%)") },
                singleLine = true,
                modifier = Modifier.weight(1f).testTag("discount_pct_input"),
                shape = RoundedCornerShape(14.dp)
            )
            OutlinedTextField(
                value = taxPercent,
                onValueChange = { taxPercent = it.filter { c -> c.isDigit() || c == '.' } },
                label = { Text("Sales Tax (%)") },
                singleLine = true,
                modifier = Modifier.weight(1f).testTag("discount_tax_input"),
                shape = RoundedCornerShape(14.dp)
            )
        }

        // Result Card
        Surface(
            shape = RoundedCornerShape(18.dp),
            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)),
            modifier = Modifier.fillMaxWidth().testTag("discount_result_card")
        ) {
            Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text("Final Price", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Text("$ ${df.format(finalPrice)}", fontSize = 32.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)

                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f))

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Column {
                        Text("You Save", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text("$ ${df.format(savings)}", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.tertiary)
                    }
                    Column(horizontalAlignment = Alignment.End) {
                        Text("Tax Amount", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text("$ ${df.format(taxAmount)}", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.onSurface)
                    }
                }
            }
        }
    }
}

@Composable
fun InvestmentCalculatorView(df: DecimalFormat) {
    var initialDeposit by remember { mutableStateOf("10000") }
    var monthlyContribution by remember { mutableStateOf("500") }
    var annualRate by remember { mutableStateOf("8.0") }
    var years by remember { mutableStateOf("10") }

    val p = initialDeposit.toDoubleOrNull() ?: 0.0
    val pmt = monthlyContribution.toDoubleOrNull() ?: 0.0
    val r = (annualRate.toDoubleOrNull() ?: 0.0) / 100.0 / 12.0
    val totalMonths = (years.toIntOrNull() ?: 0) * 12

    // Future value formula: P*(1+r)^n + PMT * [((1+r)^n - 1) / r]
    val fvPrincipal = if (r > 0) p * (1.0 + r).pow(totalMonths.toDouble()) else p
    val fvPmt = if (r > 0 && totalMonths > 0) pmt * (((1.0 + r).pow(totalMonths.toDouble()) - 1.0) / r) else pmt * totalMonths
    val futureValue = fvPrincipal + fvPmt
    val totalInvested = p + (pmt * totalMonths)
    val totalInterest = futureValue - totalInvested

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            OutlinedTextField(
                value = initialDeposit,
                onValueChange = { initialDeposit = it.filter { c -> c.isDigit() } },
                label = { Text("Initial Deposit ($)") },
                singleLine = true,
                modifier = Modifier.weight(1f).testTag("invest_initial_input"),
                shape = RoundedCornerShape(14.dp)
            )
            OutlinedTextField(
                value = monthlyContribution,
                onValueChange = { monthlyContribution = it.filter { c -> c.isDigit() } },
                label = { Text("Monthly ($)") },
                singleLine = true,
                modifier = Modifier.weight(1f).testTag("invest_monthly_input"),
                shape = RoundedCornerShape(14.dp)
            )
        }

        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            OutlinedTextField(
                value = annualRate,
                onValueChange = { annualRate = it.filter { c -> c.isDigit() || c == '.' } },
                label = { Text("Annual Rate (%)") },
                singleLine = true,
                modifier = Modifier.weight(1f).testTag("invest_rate_input"),
                shape = RoundedCornerShape(14.dp)
            )
            OutlinedTextField(
                value = years,
                onValueChange = { years = it.filter { c -> c.isDigit() } },
                label = { Text("Years") },
                singleLine = true,
                modifier = Modifier.weight(1f).testTag("invest_years_input"),
                shape = RoundedCornerShape(14.dp)
            )
        }

        // Summary Card
        Surface(
            shape = RoundedCornerShape(18.dp),
            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)),
            modifier = Modifier.fillMaxWidth().testTag("invest_summary_card")
        ) {
            Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text("Future Investment Value", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Text("$ ${df.format(futureValue)}", fontSize = 32.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)

                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f))

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Column {
                        Text("Total Deposited", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text("$ ${df.format(totalInvested)}", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.onSurface)
                    }
                    Column(horizontalAlignment = Alignment.End) {
                        Text("Interest Earned", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text("$ ${df.format(totalInterest)}", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.tertiary)
                    }
                }
            }
        }
    }
}
