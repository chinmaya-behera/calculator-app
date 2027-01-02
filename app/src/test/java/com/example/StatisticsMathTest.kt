package com.example

import com.example.math.*
import org.junit.Assert.*
import org.junit.Test

class StatisticsMathTest {
    @Test fun importsValuesAndFrequencies() {
        assertEquals(listOf(1.0, 2.0, 3.0), parseStatisticsData("\uFEFFvalue\n1\n2\n3", false))
        assertEquals(listOf(2.0, 2.0, 5.0), parseStatisticsData("\uFEFFvalue,frequency\n2,2\n5,1", true))
        assertEquals(listOf(1.0, 1.0), parseStatisticsData("value;frequency\n1;2", true))
    }

    @Test fun summaryDistinguishesSampleAndPopulation() {
        val s = summarizeStatistics(listOf(1.0, 2.0, 2.0, 3.0))
        assertEquals(2.0, s.mean, 1e-10)
        assertEquals(listOf(2.0), s.modes)
        assertEquals(0.5, s.populationVariance, 1e-10)
        assertEquals(2.0 / 3, s.sampleVariance!!, 1e-10)
        assertNull(summarizeStatistics(listOf(4.0)).sampleVariance)
    }

    @Test fun histogramIncludesMaximumAndHandlesConstantData() {
        val bins = histogramBins(listOf(0.0, 1.0, 2.0, 3.0, 4.0))
        assertEquals(5, bins.sumOf { it.count })
        assertEquals(4.0, bins.last().upper, 1e-10)
        assertEquals(listOf(HistogramBin(7.0, 7.0, 3)), histogramBins(listOf(7.0, 7.0, 7.0)))
    }

    @Test fun regressionAndDistributionChecks() {
        val r = linearRegression(listOf(1.0, 2.0, 3.0), listOf(3.0, 5.0, 7.0))
        assertEquals(2.0, r.slope, 1e-10)
        assertEquals(1.0, r.intercept, 1e-10)
        assertEquals(0.975, normalCdf(1.95996398454), 1e-8)
        assertEquals(0.05, tTwoSidedP(2.0638985616, 24.0), 1e-8)
    }
}
