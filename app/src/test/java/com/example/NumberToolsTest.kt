package com.example

import com.example.math.numberToolResult
import org.junit.Assert.*
import org.junit.Test

class NumberToolsTest {
    @Test fun propertiesAndFactors() {
        assertTrue(numberToolResult("Number checker", listOf("153")).contains("Armstrong: Yes"))
        assertTrue(numberToolResult("Number checker", listOf("28")).contains("Perfect: Yes"))
        assertTrue(numberToolResult("Factors & multiples", listOf("12", "3")).contains("2^2"))
        assertEquals("HCF: 6\nLCM: 180", numberToolResult("HCF & LCM", listOf("12,18,30")))
        assertEquals("Primes (4): 2, 3, 5, 7", numberToolResult("Prime range", listOf("1", "10")))
    }

    @Test fun conversionsAndCalculations() {
        assertTrue(numberToolResult("Number bases", listOf("42", "10")).contains("Base 2: 101010"))
        assertEquals("1994 = MCMXCIV", numberToolResult("Roman numerals", listOf("MCMXCIV")))
        assertEquals("Fraction: 3/8\nDecimal: 0.375\nPercent: 37.5%", numberToolResult("Fractions", listOf("37.5%")))
        assertTrue(numberToolResult("Scientific notation", listOf("0.00045")).startsWith("4.5 × 10^-4"))
        assertEquals("Rounded: 123.46", numberToolResult("Rounding", listOf("123.456", "2"), "Decimal places"))
        assertEquals("Quotient: 3\nRemainder: 2\nDivision truncates toward zero.", numberToolResult("Modulo", listOf("17", "5")))
        assertEquals("0, 1, 1, 2, 3, 5", numberToolResult("Sequences", listOf("6"), "Fibonacci"))
    }
}
