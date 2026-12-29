package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ui.components.CalculatorAppMode
import com.example.ui.components.ModeSelector
import com.example.ui.screens.*
import com.example.ui.theme.OmniCalcTheme
import com.example.viewmodel.CalculatorViewModel
import com.example.viewmodel.CurrencyViewModel
import com.example.model.UnitCategory

private enum class ConvertDestination { BASIC, SCIENTIFIC, CURRENCY, REGIONAL, DIGITAL, NUMBER_FORMAT }

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val systemDark = isSystemInDarkTheme()
            var userDarkTheme by remember { mutableStateOf<Boolean?>(null) }
            val isDark = userDarkTheme ?: systemDark

            OmniCalcTheme(darkTheme = isDark) {
                OmniCalcApp(
                    isDarkTheme = isDark,
                    onToggleTheme = {
                        userDarkTheme = !isDark
                    }
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun OmniCalcApp(
    isDarkTheme: Boolean,
    onToggleTheme: () -> Unit
) {
    var currentMode by remember { mutableStateOf(CalculatorAppMode.EVERYDAY) }
    var everydayTool by remember { mutableStateOf<EverydayTool?>(null) }
    var convertDestination by remember { mutableStateOf<ConvertDestination?>(null) }

    val calcViewModel: CalculatorViewModel = viewModel()
    val currencyViewModel: CurrencyViewModel = viewModel()

    BackHandler(enabled = currentMode != CalculatorAppMode.EVERYDAY || everydayTool != null) {
        if (currentMode == CalculatorAppMode.CONVERT && convertDestination != null) {
            convertDestination = null
        } else if (currentMode == CalculatorAppMode.EVERYDAY && everydayTool != null) {
            everydayTool = null
        } else {
            currentMode = CalculatorAppMode.EVERYDAY
            everydayTool = null
        }
    }

    Scaffold(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .navigationBarsPadding(),
        topBar = {
            Column(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 6.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = "OmniCalc",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                        Surface(
                            shape = MaterialTheme.shapes.extraSmall,
                            color = MaterialTheme.colorScheme.primaryContainer,
                            modifier = Modifier.padding(top = 2.dp)
                        ) {
                            Text(
                                text = currentMode.title.uppercase(),
                                style = MaterialTheme.typography.labelSmall,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                            )
                        }
                    }

                    IconButton(
                        onClick = onToggleTheme,
                        modifier = Modifier.testTag("theme_toggle_btn")
                    ) {
                        Icon(
                            imageVector = if (isDarkTheme) Icons.Default.LightMode else Icons.Default.DarkMode,
                            contentDescription = if (isDarkTheme) "Switch to Light Mode" else "Switch to Dark Mode",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                // Modes Carousel Selector
                ModeSelector(
                    currentMode = currentMode,
                    onModeSelected = { currentMode = it; everydayTool = null; convertDestination = null }
                )
            }
        },
        containerColor = MaterialTheme.colorScheme.background
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            AnimatedContent(
                targetState = currentMode,
                transitionSpec = {
                    fadeIn() togetherWith fadeOut()
                },
                label = "screenTransition"
            ) { mode ->
                when (mode) {
                    CalculatorAppMode.EVERYDAY -> when (everydayTool) {
                        null -> EverydayHomeScreen(onToolSelected = { everydayTool = it })
                        EverydayTool.STANDARD, EverydayTool.SCIENTIFIC -> ScientificScreen(viewModel = calcViewModel)
                        EverydayTool.PERCENTAGE, EverydayTool.SHOPPING, EverydayTool.COOKING -> EverydayUtilityScreen(initialTool = everydayTool!!)
                        EverydayTool.SPLIT_BILL -> FinanceScreen(initialTab = FinanceTab.TIP)
                        EverydayTool.DATE_TIME -> DateScreen()
                    }
                    CalculatorAppMode.CALCULATOR -> ScientificScreen(viewModel = calcViewModel)
                    CalculatorAppMode.CURRENCY -> CurrencyScreen(viewModel = currencyViewModel)
                    CalculatorAppMode.UNIT -> UnitConverterScreen()
                    CalculatorAppMode.CONVERT -> when (convertDestination) {
                        null -> ConvertHomeScreen(
                            onBasic = { convertDestination = ConvertDestination.BASIC },
                            onScientific = { convertDestination = ConvertDestination.SCIENTIFIC },
                            onCurrency = { convertDestination = ConvertDestination.CURRENCY },
                            onRegional = { convertDestination = ConvertDestination.REGIONAL },
                            onDigital = { convertDestination = ConvertDestination.DIGITAL },
                            onNumberFormat = { convertDestination = ConvertDestination.NUMBER_FORMAT }
                        )
                        ConvertDestination.BASIC -> UnitConverterScreen()
                        ConvertDestination.SCIENTIFIC -> UnitConverterScreen(initialCategory = UnitCategory.PRESSURE)
                        ConvertDestination.CURRENCY -> CurrencyScreen(viewModel = currencyViewModel)
                        ConvertDestination.REGIONAL -> RegionalUnitsScreen()
                        ConvertDestination.DIGITAL -> UnitConverterScreen(initialCategory = UnitCategory.DIGITAL)
                        ConvertDestination.NUMBER_FORMAT -> NumberFormattingScreen()
                    }
                    CalculatorAppMode.MONEY -> MoneyHomeScreen()
                    CalculatorAppMode.BUSINESS -> BusinessHomeScreen()
                    CalculatorAppMode.STUDY -> StudyScienceScreen()
                    CalculatorAppMode.LIFESTYLE -> LifestyleCreativeScreen()
                    CalculatorAppMode.FINANCE -> FinanceScreen()
                    CalculatorAppMode.DATE -> DateScreen()
                    CalculatorAppMode.HEALTH -> HealthScreen()
                    CalculatorAppMode.PROGRAMMER -> ProgrammerScreen()
                }
            }
        }
    }
}
