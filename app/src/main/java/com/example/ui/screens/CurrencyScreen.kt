package com.example.ui.screens

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.CurrencyItem
import com.example.ui.components.CalcKey
import com.example.ui.components.CalcKeyType
import com.example.viewmodel.CurrencyViewModel
import java.text.DecimalFormat
import java.text.DecimalFormatSymbols
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CurrencyScreen(
    viewModel: CurrencyViewModel,
    modifier: Modifier = Modifier
) {
    val currencies by viewModel.currencies.collectAsState()
    val fromCurr by viewModel.fromCurrency.collectAsState()
    val toCurr by viewModel.toCurrency.collectAsState()
    val inputAmount by viewModel.inputAmount.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()
    val lastUpdated by viewModel.lastUpdated.collectAsState()

    var currencyPickerTarget by remember { mutableStateOf<String?>(null) } // "from" or "to"
    var isSwappedRotated by remember { mutableStateOf(false) }
    val rotation by animateFloatAsState(targetValue = if (isSwappedRotated) 180f else 0f, label = "swapRot")

    val convertedValue = viewModel.calculateConverted(inputAmount, fromCurr, toCurr)
    val exchangeRate = if (fromCurr.rateToUsd > 0) toCurr.rateToUsd / fromCurr.rateToUsd else 0.0

    val symbols = DecimalFormatSymbols(Locale.US).apply { groupingSeparator = ',' }
    val df = DecimalFormat("#,##0.00", symbols)
    val dfInt = DecimalFormat("#,##0", symbols)

    fun formatMoney(v: Double): String {
        return if (v >= 1000 && v == v.toLong().toDouble()) dfInt.format(v) else df.format(v)
    }

    // Currency selection sheet
    if (currencyPickerTarget != null) {
        var query by remember { mutableStateOf("") }
        val filtered = remember(query, currencies) {
            if (query.isBlank()) currencies
            else currencies.filter {
                it.code.contains(query, ignoreCase = true) || it.name.contains(query, ignoreCase = true)
            }
        }

        ModalBottomSheet(
            onDismissRequest = { currencyPickerTarget = null },
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = false),
            containerColor = MaterialTheme.colorScheme.surface
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
                    .padding(bottom = 32.dp)
            ) {
                Text(
                    text = if (currencyPickerTarget == "from") "Select Source Currency" else "Select Target Currency",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.padding(bottom = 12.dp)
                )

                OutlinedTextField(
                    value = query,
                    onValueChange = { query = it },
                    placeholder = { Text("Search currency or country...") },
                    leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("currency_search_input"),
                    shape = RoundedCornerShape(14.dp)
                )

                Spacer(modifier = Modifier.height(12.dp))

                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 420.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    items(filtered, key = { it.code }) { item ->
                        val isCurrSelected = if (currencyPickerTarget == "from") item.code == fromCurr.code else item.code == toCurr.code
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("select_currency_${item.code}")
                                .clickable {
                                    if (currencyPickerTarget == "from") viewModel.setFromCurrency(item)
                                    else viewModel.setToCurrency(item)
                                    currencyPickerTarget = null
                                },
                            shape = RoundedCornerShape(12.dp),
                            color = if (isCurrSelected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f)
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 14.dp, vertical = 12.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    Text(text = item.flagEmoji, fontSize = 26.sp)
                                    Column {
                                        Text(
                                            text = item.code,
                                            fontWeight = FontWeight.Bold,
                                            style = MaterialTheme.typography.bodyLarge,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                        Text(
                                            text = item.name,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                                Text(
                                    text = item.symbol,
                                    fontWeight = FontWeight.Medium,
                                    color = MaterialTheme.colorScheme.primary,
                                    fontSize = 16.sp
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp, vertical = 6.dp),
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Column {
            // Header status & refresh
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Sync,
                        contentDescription = "Sync",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = lastUpdated,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                IconButton(
                    onClick = { viewModel.fetchLiveExchangeRates() },
                    modifier = Modifier.size(36.dp).testTag("refresh_rates_btn")
                ) {
                    if (isLoading) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(18.dp),
                            strokeWidth = 2.dp,
                            color = MaterialTheme.colorScheme.primary
                        )
                    } else {
                        Icon(
                            imageVector = Icons.Default.Refresh,
                            contentDescription = "Refresh live rates",
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(6.dp))

            // FROM CURRENCY CARD
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("from_currency_card")
                    .clickable { currencyPickerTarget = "from" },
                shape = RoundedCornerShape(18.dp),
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text(text = fromCurr.flagEmoji, fontSize = 28.sp)
                        Column {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Text(
                                    text = fromCurr.code,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 18.sp,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Icon(
                                    imageVector = Icons.Default.ArrowDropDown,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                            Text(
                                text = fromCurr.name,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }

                    Column(horizontalAlignment = Alignment.End) {
                        Text(
                            text = if (inputAmount.isEmpty()) "0" else inputAmount,
                            fontSize = 24.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.primary,
                            textAlign = TextAlign.End,
                            modifier = Modifier.testTag("currency_input_display")
                        )
                        Text(
                            text = fromCurr.symbol,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            // SWAP BUTTON
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp),
                contentAlignment = Alignment.Center
            ) {
                Surface(
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.primaryContainer,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.3f)),
                    modifier = Modifier
                        .size(42.dp)
                        .testTag("swap_currencies_btn")
                        .clickable {
                            isSwappedRotated = !isSwappedRotated
                            viewModel.swapCurrencies()
                        }
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Default.SwapVert,
                            contentDescription = "Swap Currencies",
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier
                                .size(22.dp)
                                .rotate(rotation)
                        )
                    }
                }
            }

            // TO CURRENCY CARD
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("to_currency_card")
                    .clickable { currencyPickerTarget = "to" },
                shape = RoundedCornerShape(18.dp),
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text(text = toCurr.flagEmoji, fontSize = 28.sp)
                        Column {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Text(
                                    text = toCurr.code,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 18.sp,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Icon(
                                    imageVector = Icons.Default.ArrowDropDown,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                            Text(
                                text = toCurr.name,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }

                    Column(horizontalAlignment = Alignment.End) {
                        Text(
                            text = formatMoney(convertedValue),
                            fontSize = 24.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface,
                            textAlign = TextAlign.End,
                            modifier = Modifier.testTag("currency_result_display")
                        )
                        Text(
                            text = "1 ${fromCurr.code} = ${df.format(exchangeRate)} ${toCurr.code}",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.8f)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // POPULAR CONVERSIONS PREVIEW
            Text(
                text = "Multi-Currency Overview",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp)
            )

            LazyRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(viewModel.getTopTargetPreviews()) { (target, value) ->
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.3f)),
                        modifier = Modifier.clickable { viewModel.setToCurrency(target) }
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(text = target.flagEmoji, fontSize = 16.sp)
                            Column {
                                Text(
                                    text = target.code,
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = "${target.symbol} ${formatMoney(value)}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.primary,
                                    fontWeight = FontWeight.Medium
                                )
                            }
                        }
                    }
                }
            }
        }

        // DEDICATED NUMERIC KEYPAD FOR CURRENCY
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 8.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            val keyHeight = 48.dp
            Row(
                modifier = Modifier.fillMaxWidth().height(keyHeight),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                CalcKey(text = "1", onClick = { viewModel.onAmountChanged(inputAmount + "1") }, modifier = Modifier.weight(1f))
                CalcKey(text = "2", onClick = { viewModel.onAmountChanged(inputAmount + "2") }, modifier = Modifier.weight(1f))
                CalcKey(text = "3", onClick = { viewModel.onAmountChanged(inputAmount + "3") }, modifier = Modifier.weight(1f))
                CalcKey(
                    text = "AC",
                    onClick = { viewModel.onAmountChanged("") },
                    type = CalcKeyType.ACTION,
                    fontSize = 18.sp,
                    modifier = Modifier.weight(1f)
                )
            }
            Row(
                modifier = Modifier.fillMaxWidth().height(keyHeight),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                CalcKey(text = "4", onClick = { viewModel.onAmountChanged(inputAmount + "4") }, modifier = Modifier.weight(1f))
                CalcKey(text = "5", onClick = { viewModel.onAmountChanged(inputAmount + "5") }, modifier = Modifier.weight(1f))
                CalcKey(text = "6", onClick = { viewModel.onAmountChanged(inputAmount + "6") }, modifier = Modifier.weight(1f))
                CalcKey(
                    text = "⌫",
                    onClick = {
                        if (inputAmount.isNotEmpty()) viewModel.onAmountChanged(inputAmount.dropLast(1))
                    },
                    type = CalcKeyType.ACTION,
                    fontSize = 18.sp,
                    modifier = Modifier.weight(1f)
                )
            }
            Row(
                modifier = Modifier.fillMaxWidth().height(keyHeight),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                CalcKey(text = "7", onClick = { viewModel.onAmountChanged(inputAmount + "7") }, modifier = Modifier.weight(1f))
                CalcKey(text = "8", onClick = { viewModel.onAmountChanged(inputAmount + "8") }, modifier = Modifier.weight(1f))
                CalcKey(text = "9", onClick = { viewModel.onAmountChanged(inputAmount + "9") }, modifier = Modifier.weight(1f))
                CalcKey(
                    text = "00",
                    onClick = { if (inputAmount.isNotEmpty()) viewModel.onAmountChanged(inputAmount + "00") },
                    modifier = Modifier.weight(1f)
                )
            }
            Row(
                modifier = Modifier.fillMaxWidth().height(keyHeight),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                CalcKey(
                    text = ".",
                    onClick = {
                        if (!inputAmount.contains(".")) viewModel.onAmountChanged(if (inputAmount.isEmpty()) "0." else "$inputAmount.")
                    },
                    fontSize = 22.sp,
                    modifier = Modifier.weight(1f)
                )
                CalcKey(text = "0", onClick = { viewModel.onAmountChanged(inputAmount + "0") }, modifier = Modifier.weight(1f))
                CalcKey(
                    text = "+100",
                    onClick = {
                        val curr = inputAmount.toDoubleOrNull() ?: 0.0
                        viewModel.onAmountChanged((curr + 100).toInt().toString())
                    },
                    type = CalcKeyType.OPERATOR,
                    fontSize = 15.sp,
                    modifier = Modifier.weight(1f)
                )
                CalcKey(
                    text = "+1000",
                    onClick = {
                        val curr = inputAmount.toDoubleOrNull() ?: 0.0
                        viewModel.onAmountChanged((curr + 1000).toInt().toString())
                    },
                    type = CalcKeyType.OPERATOR,
                    fontSize = 15.sp,
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}
