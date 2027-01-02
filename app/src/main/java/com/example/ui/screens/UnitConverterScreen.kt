package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.SwapVert
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.UnitCategory
import com.example.model.UnitDefinition
import com.example.model.UnitRegistry
import com.example.ui.components.CalcKey
import com.example.ui.components.CalcKeyType
import java.text.DecimalFormat
import java.text.DecimalFormatSymbols
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun UnitConverterScreen(
    modifier: Modifier = Modifier,
    initialCategory: UnitCategory = UnitCategory.LENGTH
) {
    var selectedCategory by remember { mutableStateOf(initialCategory) }
    val unitsForCategory = remember(selectedCategory) { UnitRegistry.categories[selectedCategory] ?: emptyList() }

    var fromUnit by remember(selectedCategory) { mutableStateOf(unitsForCategory.firstOrNull() ?: UnitDefinition("m", "Meter", "m")) }
    var toUnit by remember(selectedCategory) { mutableStateOf(unitsForCategory.getOrNull(1) ?: fromUnit) }

    var inputAmount by remember { mutableStateOf("1") }
    var unitPickerTarget by remember { mutableStateOf<String?>(null) } // "from" or "to"

    val doubleValue = inputAmount.toDoubleOrNull() ?: 0.0
    val convertedValue = UnitRegistry.convert(selectedCategory, fromUnit, toUnit, doubleValue)

    val symbols = DecimalFormatSymbols(Locale.US).apply { groupingSeparator = ',' }
    val df = DecimalFormat("#,##0.######", symbols)

    // Unit Picker Bottom Sheet
    if (unitPickerTarget != null) {
        ModalBottomSheet(
            onDismissRequest = { unitPickerTarget = null },
            sheetState = rememberModalBottomSheetState(),
            containerColor = MaterialTheme.colorScheme.surface
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
                    .padding(bottom = 32.dp)
            ) {
                Text(
                    text = "Select Unit",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.padding(bottom = 12.dp)
                )

                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 380.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    items(unitsForCategory, key = { it.id }) { unit ->
                        val isSelected = if (unitPickerTarget == "from") unit.id == fromUnit.id else unit.id == toUnit.id
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("select_unit_${unit.id}")
                                .clickable {
                                    if (unitPickerTarget == "from") fromUnit = unit else toUnit = unit
                                    unitPickerTarget = null
                                },
                            shape = RoundedCornerShape(12.dp),
                            color = if (isSelected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f)
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 16.dp, vertical = 12.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = unit.name,
                                    style = MaterialTheme.typography.bodyLarge,
                                    fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = unit.symbol,
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.primary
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
            .padding(horizontal = 16.dp, vertical = 4.dp),
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Column {
            // Category Scrollable Chips
            val catScrollState = rememberScrollState()
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(catScrollState)
                    .padding(vertical = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                UnitCategory.values().forEach { cat ->
                    val isSelected = cat == selectedCategory
                    FilterChip(
                        selected = isSelected,
                        onClick = { selectedCategory = cat },
                        label = { Text(cat.displayName, fontSize = 12.sp) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                            selectedLabelColor = MaterialTheme.colorScheme.primary,
                            containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f),
                            labelColor = MaterialTheme.colorScheme.onSurfaceVariant
                        ),
                        modifier = Modifier.testTag("unit_category_${cat.name.lowercase()}")
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // FROM UNIT CARD
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("from_unit_card")
                    .clickable { unitPickerTarget = "from" },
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
                    Column {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(
                                text = fromUnit.name,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 16.sp,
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
                            text = fromUnit.symbol,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }

                    Text(
                        text = if (inputAmount.isEmpty()) "0" else inputAmount,
                        fontSize = 24.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurface,
                        textAlign = TextAlign.End,
                        modifier = Modifier.testTag("unit_input_display")
                    )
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
                        .size(40.dp)
                        .testTag("swap_units_btn")
                        .clickable {
                            val temp = fromUnit
                            fromUnit = toUnit
                            toUnit = temp
                        }
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Default.SwapVert,
                            contentDescription = "Swap Units",
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }

            // TO UNIT CARD
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("to_unit_card")
                    .clickable { unitPickerTarget = "to" },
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
                    Column {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(
                                text = toUnit.name,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 16.sp,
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
                            text = toUnit.symbol,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }

                    Text(
                        text = df.format(convertedValue),
                        fontSize = 24.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary,
                        textAlign = TextAlign.End,
                        modifier = Modifier.testTag("unit_result_display")
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Conversion Formula Hint
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f),
                modifier = Modifier.fillMaxWidth()
            ) {
                val ratio = UnitRegistry.convert(selectedCategory, fromUnit, toUnit, 1.0)
                Text(
                    text = "Formula: 1 ${fromUnit.symbol} = ${df.format(ratio)} ${toUnit.symbol}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
                )
            }
        }

        // TACTILE NUMERIC KEYPAD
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
                CalcKey(text = "1", onClick = { inputAmount += "1" }, modifier = Modifier.weight(1f))
                CalcKey(text = "2", onClick = { inputAmount += "2" }, modifier = Modifier.weight(1f))
                CalcKey(text = "3", onClick = { inputAmount += "3" }, modifier = Modifier.weight(1f))
                CalcKey(
                    text = "AC",
                    onClick = { inputAmount = "" },
                    type = CalcKeyType.ACTION,
                    fontSize = 18.sp,
                    modifier = Modifier.weight(1f)
                )
            }
            Row(
                modifier = Modifier.fillMaxWidth().height(keyHeight),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                CalcKey(text = "4", onClick = { inputAmount += "4" }, modifier = Modifier.weight(1f))
                CalcKey(text = "5", onClick = { inputAmount += "5" }, modifier = Modifier.weight(1f))
                CalcKey(text = "6", onClick = { inputAmount += "6" }, modifier = Modifier.weight(1f))
                CalcKey(
                    text = "⌫",
                    onClick = { if (inputAmount.isNotEmpty()) inputAmount = inputAmount.dropLast(1) },
                    type = CalcKeyType.ACTION,
                    fontSize = 18.sp,
                    modifier = Modifier.weight(1f)
                )
            }
            Row(
                modifier = Modifier.fillMaxWidth().height(keyHeight),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                CalcKey(text = "7", onClick = { inputAmount += "7" }, modifier = Modifier.weight(1f))
                CalcKey(text = "8", onClick = { inputAmount += "8" }, modifier = Modifier.weight(1f))
                CalcKey(text = "9", onClick = { inputAmount += "9" }, modifier = Modifier.weight(1f))
                CalcKey(
                    text = "±",
                    onClick = {
                        inputAmount = if (inputAmount.startsWith("-")) inputAmount.drop(1) else "-$inputAmount"
                    },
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
                        if (!inputAmount.contains(".")) inputAmount = if (inputAmount.isEmpty()) "0." else "$inputAmount."
                    },
                    fontSize = 22.sp,
                    modifier = Modifier.weight(1f)
                )
                CalcKey(text = "0", onClick = { inputAmount += "0" }, modifier = Modifier.weight(1f))
                CalcKey(text = "00", onClick = { if (inputAmount.isNotEmpty()) inputAmount += "00" }, modifier = Modifier.weight(1f))
                CalcKey(
                    text = "Clear",
                    onClick = { inputAmount = "1" },
                    type = CalcKeyType.ACTION,
                    fontSize = 14.sp,
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}
