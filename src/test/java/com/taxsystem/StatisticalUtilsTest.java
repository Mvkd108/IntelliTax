package com.taxsystem;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * JUnit 5 Test Class for StatisticalUtils
 * Tests statistical calculation utilities
 */
class StatisticalUtilsTest {

    private StatisticalUtils statsUtils;
    private static final int SCALE = 2;

    @BeforeEach
    void setUp() {
        statsUtils = new StatisticalUtils();
    }

    @ParameterizedTest
    @CsvSource({
            "10, 20, 30, 40, 50, 30.00, Mean of 5 numbers",
            "5, 5, 5, 5, 5, 5.00, Mean of identical values",
            "100, 200, 300, 400, 500, 300.00, Mean of larger numbers"
    })
    @DisplayName("Mean calculation accuracy")
    void testMeanCalculation(String v1, String v2, String v3, String v4, String v5, String expectedMean, String description) {
        List<BigDecimal> values = Arrays.asList(
                new BigDecimal(v1),
                new BigDecimal(v2),
                new BigDecimal(v3),
                new BigDecimal(v4),
                new BigDecimal(v5)
        );

        BigDecimal mean = statsUtils.calculateMean(values);

        assertEquals(new BigDecimal(expectedMean), mean.setScale(2, RoundingMode.HALF_UP), description);
    }

    @Test
    @DisplayName("Standard deviation calculation accuracy")
    void testStdDevCalculation() {
        List<BigDecimal> values = Arrays.asList(
                new BigDecimal("2"),
                new BigDecimal("4"),
                new BigDecimal("4"),
                new BigDecimal("4"),
                new BigDecimal("5"),
                new BigDecimal("5"),
                new BigDecimal("7"),
                new BigDecimal("9")
        );

        BigDecimal stdDev = statsUtils.calculateStandardDeviation(values);

        // Known population SD for this data is 2
        assertEquals(new BigDecimal("2.00"), stdDev.setScale(2, RoundingMode.HALF_UP));
    }

    @Test
    @DisplayName("Standard deviation of identical values is zero")
    void testStdDevOfIdenticalValues() {
        List<BigDecimal> values = Arrays.asList(
                new BigDecimal("100"),
                new BigDecimal("100"),
                new BigDecimal("100"),
                new BigDecimal("100")
        );

        BigDecimal stdDev = statsUtils.calculateStandardDeviation(values);

        assertEquals(BigDecimal.ZERO, stdDev);
    }

    @Test
    @DisplayName("Linear regression trend line calculation")
    void testLinearRegression() {
        // Simple linear data: y = 2x + 1
        List<BigDecimal> xValues = Arrays.asList(
                new BigDecimal("1"),
                new BigDecimal("2"),
                new BigDecimal("3"),
                new BigDecimal("4"),
                new BigDecimal("5")
        );

        List<BigDecimal> yValues = Arrays.asList(
                new BigDecimal("3"),
                new BigDecimal("5"),
                new BigDecimal("7"),
                new BigDecimal("9"),
                new BigDecimal("11")
        );

        LinearRegressionResult regression = statsUtils.calculateLinearRegression(xValues, yValues);

        assertNotNull(regression);
        assertEquals(new BigDecimal("2.00"), regression.getSlope().setScale(2, RoundingMode.HALF_UP));
        assertEquals(new BigDecimal("1.00"), regression.getIntercept().setScale(2, RoundingMode.HALF_UP));
    }

    @Test
    @DisplayName("Linear regression with negative slope")
    void testLinearRegressionNegativeSlope() {
        // Declining trend
        List<BigDecimal> xValues = Arrays.asList(
                new BigDecimal("1"),
                new BigDecimal("2"),
                new BigDecimal("3"),
                new BigDecimal("4"),
                new BigDecimal("5")
        );

        List<BigDecimal> yValues = Arrays.asList(
                new BigDecimal("50"),
                new BigDecimal("40"),
                new BigDecimal("30"),
                new BigDecimal("20"),
                new BigDecimal("10")
        );

        LinearRegressionResult regression = statsUtils.calculateLinearRegression(xValues, yValues);

        assertTrue(regression.getSlope().compareTo(BigDecimal.ZERO) < 0);
        assertEquals(new BigDecimal("-10.00"), regression.getSlope().setScale(2, RoundingMode.HALF_UP));
    }

    @ParameterizedTest
    @CsvSource({
            "1, 2, 3, 4, 100, true, Z-score outlier detection",
            "10, 20, 30, 40, 50, false, Normal value not outlier",
            "1, 1, 1, 1, 10, true, Spike detected as outlier"
    })
    @DisplayName("Z-score outlier detection")
    void testOutlierDetectionZScore(String v1, String v2, String v3, String v4, String testVal, String isOutlier, String description) {
        List<BigDecimal> values = Arrays.asList(
                new BigDecimal(v1),
                new BigDecimal(v2),
                new BigDecimal(v3),
                new BigDecimal(v4)
        );

        BigDecimal testValue = new BigDecimal(testVal);
        boolean detected = statsUtils.isOutlierZScore(values, testValue, new BigDecimal("2.0"));

        assertEquals(Boolean.parseBoolean(isOutlier), detected, description);
    }

    @Test
    @DisplayName("IQR method outlier detection")
    void testOutlierDetectionIQR() {
        List<BigDecimal> values = Arrays.asList(
                new BigDecimal("10"),
                new BigDecimal("12"),
                new BigDecimal("14"),
                new BigDecimal("16"),
                new BigDecimal("18"),
                new BigDecimal("100") // Clear outlier
        );

        boolean isOutlier = statsUtils.isOutlierIQR(values, new BigDecimal("100"));

        assertTrue(isOutlier, "100 should be detected as outlier using IQR method");

        boolean isNormal = statsUtils.isOutlierIQR(values, new BigDecimal("15"));

        assertFalse(isNormal, "15 should not be detected as outlier");
    }

    @Test
    @DisplayName("Moving average smoothing calculation")
    void testMovingAverage() {
        List<BigDecimal> values = Arrays.asList(
                new BigDecimal("10"),
                new BigDecimal("20"),
                new BigDecimal("30"),
                new BigDecimal("40"),
                new BigDecimal("50")
        );

        List<BigDecimal> movingAvg = statsUtils.calculateMovingAverage(values, 3);

        assertNotNull(movingAvg);
        assertEquals(3, movingAvg.size()); // 5 - 3 + 1 = 3

        // First moving average: (10 + 20 + 30) / 3 = 20
        assertEquals(new BigDecimal("20.00"), movingAvg.get(0).setScale(2, RoundingMode.HALF_UP));

        // Second moving average: (20 + 30 + 40) / 3 = 30
        assertEquals(new BigDecimal("30.00"), movingAvg.get(1).setScale(2, RoundingMode.HALF_UP));

        // Third moving average: (30 + 40 + 50) / 3 = 40
        assertEquals(new BigDecimal("40.00"), movingAvg.get(2).setScale(2, RoundingMode.HALF_UP));
    }

    @Test
    @DisplayName("Moving average with window size equal to data size")
    void testMovingAverageFullWindow() {
        List<BigDecimal> values = Arrays.asList(
                new BigDecimal("10"),
                new BigDecimal("20"),
                new BigDecimal("30")
        );

        List<BigDecimal> movingAvg = statsUtils.calculateMovingAverage(values, 3);

        assertEquals(1, movingAvg.size());
        assertEquals(new BigDecimal("20.00"), movingAvg.get(0).setScale(2, RoundingMode.HALF_UP));
    }

    @Test
    @DisplayName("Moving average throws exception for window larger than data")
    void testMovingAverageInvalidWindow() {
        List<BigDecimal> values = Arrays.asList(
                new BigDecimal("10"),
                new BigDecimal("20")
        );

        assertThrows(IllegalArgumentException.class, () -> {
            statsUtils.calculateMovingAverage(values, 5);
        });
    }

    @Test
    @DisplayName("Coefficient of variation calculation")
    void testCoefficientOfVariation() {
        List<BigDecimal> values = Arrays.asList(
                new BigDecimal("10"),
                new BigDecimal("20"),
                new BigDecimal("30"),
                new BigDecimal("40"),
                new BigDecimal("50")
        );

        BigDecimal cv = statsUtils.calculateCV(values);

        assertNotNull(cv);
        assertTrue(cv.compareTo(BigDecimal.ZERO) > 0);
        // CV = SD / Mean = 15.81 / 30 = 0.527
        assertTrue(cv.compareTo(new BigDecimal("0.5")) > 0);
        assertTrue(cv.compareTo(new BigDecimal("0.6")) < 0);
    }

    @Test
    @DisplayName("Percentile calculation")
    void testPercentileCalculation() {
        List<BigDecimal> values = Arrays.asList(
                new BigDecimal("10"),
                new BigDecimal("20"),
                new BigDecimal("30"),
                new BigDecimal("40"),
                new BigDecimal("50")
        );

        BigDecimal median = statsUtils.calculatePercentile(values, 50);
        BigDecimal q1 = statsUtils.calculatePercentile(values, 25);
        BigDecimal q3 = statsUtils.calculatePercentile(values, 75);

        assertEquals(new BigDecimal("30"), median);
        assertTrue(q1.compareTo(new BigDecimal("10")) >= 0 && q1.compareTo(new BigDecimal("30")) <= 0);
        assertTrue(q3.compareTo(new BigDecimal("30")) >= 0 && q3.compareTo(new BigDecimal("50")) <= 0);
    }
}
