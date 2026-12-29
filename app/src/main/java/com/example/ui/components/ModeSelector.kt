package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.AmberAccent
import com.example.ui.theme.AmberAccentDark
import com.example.ui.theme.Slate950

enum class CalculatorAppMode(
    val title: String,
    val icon: ImageVector,
    val shortTag: String
) {
    EVERYDAY("Everyday", Icons.Default.Dashboard, "everyday"),
    CALCULATOR("Calculator", Icons.Default.Calculate, "calc"),
    CURRENCY("Currency", Icons.Default.CurrencyExchange, "currency"),
    UNIT("Units", Icons.Default.Straighten, "unit"),
    CONVERT("Convert", Icons.Default.SwapHoriz, "convert"),
    MONEY("Money", Icons.Default.AccountBalanceWallet, "money"),
    BUSINESS("Business", Icons.Default.BusinessCenter, "business"),
    STUDY("Study & Science", Icons.Default.School, "study"),
    LIFESTYLE("Lifestyle & Creative", Icons.Default.FitnessCenter, "lifestyle"),
    FINANCE("Finance", Icons.Default.AccountBalance, "finance"),
    DATE("Date & Age", Icons.Default.CalendarMonth, "date"),
    HEALTH("Health", Icons.Default.FitnessCenter, "health"),
    PROGRAMMER("Programmer", Icons.Default.Code, "prog")
}

@Composable
fun ModeSelector(
    currentMode: CalculatorAppMode,
    onModeSelected: (CalculatorAppMode) -> Unit,
    modifier: Modifier = Modifier
) {
    val scrollState = rememberScrollState()

    Row(
        modifier = modifier
            .fillMaxWidth()
            .horizontalScroll(scrollState)
            .padding(horizontal = 16.dp, vertical = 6.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        CalculatorAppMode.values().forEach { mode ->
            val isSelected = mode == currentMode
            val bgColor by animateColorAsState(
                targetValue = if (isSelected) {
                    MaterialTheme.colorScheme.primaryContainer
                } else {
                    MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
                },
                label = "modeBg"
            )
            val contentColor by animateColorAsState(
                targetValue = if (isSelected) {
                    MaterialTheme.colorScheme.primary
                } else {
                    MaterialTheme.colorScheme.onSurfaceVariant
                },
                label = "modeContent"
            )

            Surface(
                modifier = Modifier
                    .testTag("mode_${mode.shortTag}")
                    .clickable { onModeSelected(mode) },
                shape = RoundedCornerShape(20.dp),
                color = bgColor,
                border = BorderStroke(
                    1.dp,
                    if (isSelected) MaterialTheme.colorScheme.primary.copy(alpha = 0.4f) else MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f)
                )
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = mode.icon,
                        contentDescription = mode.title,
                        tint = contentColor,
                        modifier = Modifier.size(17.dp)
                    )
                    Text(
                        text = mode.title,
                        color = contentColor,
                        fontSize = 13.sp,
                        fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal
                    )
                }
            }
        }
    }
}
