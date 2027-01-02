package com.example

import androidx.compose.material3.MaterialTheme
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.performScrollToNode
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import com.example.ui.screens.ConvertHomeScreen
import com.example.ui.screens.MoneyHomeScreen
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class NavigationRegressionTest {
    @get:Rule val compose = createComposeRule()

    @Test fun propertyOpensAndDisplaysRentalYieldAsPercentage() {
        compose.setContent { MaterialTheme { MoneyHomeScreen() } }
        compose.onNodeWithText("Property", substring = true).performScrollTo().performClick()
        compose.onNodeWithText("4.80%").performScrollTo().assertIsDisplayed()
    }

    @Test fun conversionCardsInvokeTheirOwnDestination() {
        var destination = ""
        compose.setContent {
            MaterialTheme {
                ConvertHomeScreen(
                    onBasic = { destination = "basic" },
                    onScientific = { destination = "scientific" },
                    onCurrency = { destination = "currency" },
                    onDigital = { destination = "digital" },
                    onNumberFormat = { destination = "format" }
                )
            }
        }
        compose.onNodeWithText("Basic Units").performClick()
        compose.runOnIdle { assertEquals("basic", destination) }
        compose.onNodeWithText("Scientific Units").performClick()
        compose.runOnIdle { assertEquals("scientific", destination) }
        compose.onNodeWithText("Currency").performClick()
        compose.runOnIdle { assertEquals("currency", destination) }
        compose.onNodeWithTag("convert_list").performScrollToNode(hasText("Number Formatting"))
        compose.onNodeWithText("Number Formatting").performClick()
        compose.runOnIdle { assertEquals("format", destination) }
    }

    @Test fun consolidatedMoneyScreenOpensLoanCalculator() {
        compose.setContent { MaterialTheme { MoneyHomeScreen() } }
        compose.onNodeWithText("Loans & EMI").performClick()
        compose.onNodeWithText("Monthly EMI").assertIsDisplayed()
    }
}
