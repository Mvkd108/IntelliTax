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
 * JUnit 5 Test Class for ProbabilityEngine
 * Tests statistical analysis of income patterns and forecasting
 */
class ProbabilityEngineTest {

    private ProbabilityEngine probabilityEngine;
    private static final int SCALE = 4;

    @BeforeEach
    void setUp() {
        probabilityEngine = new ProbabilityEngine();
    }

    @Test
    @DisplayName("Stable income pattern with CV < 0.15 for salaried employee")
    void testStableIncomePattern() {
        // Stable monthly income: 50K +/- small variation
        List<BigDecimal> monthlyIncomes = Arrays.asList(
                new BigDecimal("50000"),
                new BigDecimal("50500"),
                new BigDecimal("49800"),
                new BigDecimal("50200"),
                new BigDecimal("50100"),
                new BigDecimal("49900")
        );

        IncomePatternAnalysis analysis = probabilityEngine.analyzeIncomePattern(monthlyIncomes);

        assertTrue(analysis.getCoefficientOfVariation().compareTo(new BigDecimal("0.15")) < 0,
                "CV should be less than 0.15 for stable income");
        assertEquals(IncomeStability.STABLE, analysis.getStability());
    }

    @Test
    @DisplayName("Freelancer variable growth with CV between 0.15-0.40")
    void testFreelancerVariableGrowth() {
        // Variable freelancer income
        List<BigDecimal> monthlyIncomes = Arrays.asList(
                new BigDecimal("30000"),
                new BigDecimal("80000"),
                new BigDecimal("45000"),
                new BigDecimal("65000"),
                new BigDecimal("35000"),
                new BigDecimal("70000")
        );

        IncomePatternAnalysis analysis = probabilityEngine.analyzeIncomePattern(monthlyIncomes);

        BigDecimal cv = analysis.getCoefficientOfVariation();
        assertTrue(cv.compareTo(new BigDecimal("0.15")) >= 0 && cv.compareTo(new BigDecimal("0.40")) <= 0,
                "CV should be between 0.15 and 0.40 for variable income");
        assertEquals(IncomeStability.VARIABLE, analysis.getStability());
    }

    @Test
    @DisplayName("Anomalous income pattern with CV > 0.50")
    void testAnomalousIncomePattern() {
        // Highly irregular income (spikes and drops)
        List<BigDecimal> monthlyIncomes = Arrays.asList(
                new BigDecimal("10000"),
                new BigDecimal("150000"),
                new BigDecimal("5000"),
                new BigDecimal("200000"),
                new BigDecimal("8000"),
                new BigDecimal("120000")
        );

        IncomePatternAnalysis analysis = probabilityEngine.analyzeIncomePattern(monthlyIncomes);

        assertTrue(analysis.getCoefficientOfVariation().compareTo(new BigDecimal("0.50")) > 0,
                "CV should be greater than 0.50 for anomalous income");
        assertEquals(IncomeStability.ANOMALOUS, analysis.getStability());
    }

    @Test
    @DisplayName("Declining income trend with negative slope")
    void testDecliningIncomeTrend() {
        // Consistently declining income over months
        List<BigDecimal> monthlyIncomes = Arrays.asList(
                new BigDecimal("100000"),
                new BigDecimal("90000"),
                new BigDecimal("80000"),
                new BigDecimal("70000"),
                new BigDecimal("60000"),
                new BigDecimal("50000")
        );

        IncomePatternAnalysis analysis = probabilityEngine.analyzeIncomePattern(monthlyIncomes);

        assertTrue(analysis.getTrendSlope().compareTo(BigDecimal.ZERO) < 0,
                "Trend slope should be negative for declining income");
        assertEquals(IncomeTrend.DECLINING, analysis.getTrend());
    }

    @Test
    @DisplayName("Income forecast with mean and confidence intervals")
    void testIncomeForecast() {
        List<BigDecimal> historicalIncomes = Arrays.asList(
                new BigDecimal("50000"),
                new BigDecimal("52000"),
                new BigDecimal("51000"),
                new BigDecimal("53000"),
                new BigDecimal("50000"),
                new BigDecimal("54000"),
                new BigDecimal("52000"),
                new BigDecimal("55000"),
                new BigDecimal("53000"),
                new BigDecimal("51000"),
                new BigDecimal("54000"),
                new BigDecimal("52000")
        );

        IncomeForecast forecast = probabilityEngine.forecastIncome(historicalIncomes, 3);

        assertNotNull(forecast.getMeanForecast());
        assertNotNull(forecast.getLowerConfidenceBound());
        assertNotNull(forecast.getUpperConfidenceBound());
        assertTrue(forecast.getMeanForecast().compareTo(BigDecimal.ZERO) > 0);
        assertTrue(forecast.getUpperConfidenceBound().compareTo(forecast.getLowerConfidenceBound()) > 0);
    }

    @ParameterizedTest
    @CsvSource({
            "50000, 200000, true, Sudden spike detected",
            "200000, 50000, true, Sudden drop detected",
            "50000, 51000, false, Normal variation not flagged"
    })
    @DisplayName("Outlier detection for sudden spikes and drops")
    void testOutlierDetection(String prevIncome, String currIncome, String expectedOutlier, String description) {
        List<BigDecimal> incomeHistory = Arrays.asList(
                new BigDecimal("50000"),
                new BigDecimal("51000"),
                new BigDecimal("49500"),
                new BigDecimal(prevIncome)
        );

        BigDecimal currentIncome = new BigDecimal(currIncome);
        boolean isOutlier = probabilityEngine.detectOutlier(incomeHistory, currentIncome);

        assertEquals(Boolean.parseBoolean(expectedOutlier), isOutlier, description);
    }
}
