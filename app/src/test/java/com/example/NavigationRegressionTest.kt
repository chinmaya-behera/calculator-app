package com.example

import androidx.compose.material3.MaterialTheme
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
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
                    onCurrency = { destination = "currency" },
                    onNumberFormat = { destination = "format" }
                )
            }
        }
        compose.onNodeWithText("Currency").performClick()
        compose.runOnIdle { assertEquals("currency", destination) }
        compose.onNodeWithText("Number Formatting").performClick()
        compose.runOnIdle { assertEquals("format", destination) }
    }

    @Test fun consolidatedMoneyScreenOpensLoanCalculator() {
        compose.setContent { MaterialTheme { MoneyHomeScreen() } }
        compose.onNodeWithText("Loans & EMI").performClick()
        compose.onNodeWithText("Monthly EMI").assertIsDisplayed()
    }
}
