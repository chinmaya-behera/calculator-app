package com.example

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.example.math.ExpressionEvaluator
import com.example.model.UnitCategory
import com.example.model.UnitRegistry
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class ExampleRobolectricTest {

    @Test
    fun `read string from context`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val appName = context.getString(R.string.app_name)
        assertEquals("Omnical App", appName)
    }

    @Test
    fun `test basic math evaluation`() {
        val result = ExpressionEvaluator.evaluate("2 + 3 × 4").getOrThrow()
        assertEquals(14.0, result, 0.0001)
    }

    @Test
    fun `test scientific degree trig evaluation`() {
        val sin30 = ExpressionEvaluator.evaluate("sin(30)", isDegrees = true).getOrThrow()
        assertEquals(0.5, sin30, 0.0001)

        val cos60 = ExpressionEvaluator.evaluate("cos(60)", isDegrees = true).getOrThrow()
        assertEquals(0.5, cos60, 0.0001)
    }

    @Test
    fun `test unit conversion length`() {
        val lengthUnits = UnitRegistry.categories[UnitCategory.LENGTH]!!
        val km = lengthUnits.first { it.id == "km" }
        val m = lengthUnits.first { it.id == "m" }

        val converted = UnitRegistry.convert(UnitCategory.LENGTH, km, m, 1.0)
        assertEquals(1000.0, converted, 0.001)
    }
}
