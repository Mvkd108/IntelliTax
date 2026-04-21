package com.taxsystem;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * JUnit 5 Test Class for RiskEngine
 * Tests risk assessment and profiling for taxpayers
 */
class RiskEngineTest {

    private RiskEngine riskEngine;

    @BeforeEach
    void setUp() {
        riskEngine = new RiskEngine();
    }

    @Test
    @DisplayName("Low risk profile for clean taxpayer with stable income")
    void testLowRiskProfile() {
        TaxPayer taxpayer = TaxPayer.builder()
                .income(new BigDecimal("800000"))
                .age(30)
                .taxpayerType(TaxpayerType.SALARIED)
                .totalDeductions(new BigDecimal("150000"))
                .verifiedDeductions(new BigDecimal("150000"))
                .build();

        // Stable income history
        List<BigDecimal> incomeHistory = Arrays.asList(
                new BigDecimal("800000"),
                new BigDecimal("810000"),
                new BigDecimal("795000"),
                new BigDecimal("800000")
        );

        RiskAssessment assessment = riskEngine.assessRisk(taxpayer, incomeHistory);

        assertEquals(RiskLevel.LOW, assessment.getRiskLevel());
        assertTrue(assessment.getRiskScore() <= 30);
        assertTrue(assessment.getRiskFactors().isEmpty() || assessment.getRiskFactors().size() <= 1);
    }

    @Test
    @DisplayName("Medium risk when deduction ratio exceeds 50% of income")
    void testMediumRiskHighDeductionRatio() {
        TaxPayer taxpayer = TaxPayer.builder()
                .income(new BigDecimal("500000"))
                .age(30)
                .taxpayerType(TaxpayerType.SALARIED)
                .totalDeductions(new BigDecimal("300000"))
                .verifiedDeductions(new BigDecimal("250000"))
                .build();

        List<BigDecimal> incomeHistory = Arrays.asList(
                new BigDecimal("500000"),
                new BigDecimal("500000"),
                new BigDecimal("500000"),
                new BigDecimal("500000")
        );

        RiskAssessment assessment = riskEngine.assessRisk(taxpayer, incomeHistory);

        assertTrue(assessment.getRiskScore() >= 40 && assessment.getRiskScore() <= 70,
                "Medium risk for high deduction ratio");
        assertTrue(assessment.getRiskFactors().contains(RiskFactor.HIGH_DEDUCTION_RATIO));
    }

    @Test
    @DisplayName("Medium risk when unverified deductions exceed 10% of income")
    void testMediumRiskUnverifiedDeductions() {
        TaxPayer taxpayer = TaxPayer.builder()
                .income(new BigDecimal("1000000"))
                .age(30)
                .taxpayerType(TaxpayerType.SALARIED)
                .totalDeductions(new BigDecimal("200000"))
                .verifiedDeductions(new BigDecimal("50000"))
                .unverifiedDeductions(new BigDecimal("150000"))
                .build();

        List<BigDecimal> incomeHistory = Arrays.asList(
                new BigDecimal("1000000"),
                new BigDecimal("1000000"),
                new BigDecimal("1000000"),
                new BigDecimal("1000000")
        );

        RiskAssessment assessment = riskEngine.assessRisk(taxpayer, incomeHistory);

        assertTrue(assessment.getRiskScore() >= 40 && assessment.getRiskScore() <= 70);
        assertTrue(assessment.getRiskFactors().contains(RiskFactor.HIGH_UNVERIFIED_DEDUCTIONS));
    }

    @Test
    @DisplayName("High risk when multiple risk factors are present")
    void testHighRiskCombinedFactors() {
        TaxPayer taxpayer = TaxPayer.builder()
                .income(new BigDecimal("2000000"))
                .age(30)
                .taxpayerType(TaxpayerType.FREELANCER)
                .totalDeductions(new BigDecimal("1200000"))
                .verifiedDeductions(new BigDecimal("400000"))
                .unverifiedDeductions(new BigDecimal("800000"))
                .build();

        // Erratic income pattern for freelancer
        List<BigDecimal> incomeHistory = Arrays.asList(
                new BigDecimal("500000"),
                new BigDecimal("2000000"),
                new BigDecimal("100000"),
                new BigDecimal("2000000")
        );

        RiskAssessment assessment = riskEngine.assessRisk(taxpayer, incomeHistory);

        assertEquals(RiskLevel.HIGH, assessment.getRiskLevel());
        assertTrue(assessment.getRiskScore() > 70);
        assertTrue(assessment.getRiskFactors().size() >= 2);
    }

    @Test
    @DisplayName("Anomaly detection for salaried with CV > 0.50")
    void testSalariedAnomalyDetection() {
        TaxPayer taxpayer = TaxPayer.builder()
                .income(new BigDecimal("800000"))
                .age(30)
                .taxpayerType(TaxpayerType.SALARIED)
                .build();

        // Highly variable income for salaried - should be flagged
        List<BigDecimal> incomeHistory = Arrays.asList(
                new BigDecimal("100000"),
                new BigDecimal("800000"),
                new BigDecimal("150000"),
                new BigDecimal("800000")
        );

        RiskAssessment assessment = riskEngine.assessRisk(taxpayer, incomeHistory);

        assertTrue(assessment.getRiskFactors().contains(RiskFactor.INCOME_ANOMALY));
    }

    @Test
    @DisplayName("Correct risk factors are identified in assessment")
    void testRiskFactorGeneration() {
        TaxPayer taxpayer = TaxPayer.builder()
                .income(new BigDecimal("600000"))
                .age(30)
                .taxpayerType(TaxpayerType.BUSINESS)
                .totalDeductions(new BigDecimal("400000"))
                .verifiedDeductions(new BigDecimal("100000"))
                .unverifiedDeductions(new BigDecimal("300000"))
                .build();

        List<BigDecimal> incomeHistory = Arrays.asList(
                new BigDecimal("500000"),
                new BigDecimal("700000"),
                new BigDecimal("600000"),
                new BigDecimal("600000")
        );

        RiskAssessment assessment = riskEngine.assessRisk(taxpayer, incomeHistory);

        List<RiskFactor> factors = assessment.getRiskFactors();

        assertNotNull(factors);
        assertFalse(factors.isEmpty());

        // Check specific risk factors
        assertTrue(factors.contains(RiskFactor.HIGH_DEDUCTION_RATIO) ||
                factors.contains(RiskFactor.HIGH_UNVERIFIED_DEDUCTIONS) ||
                factors.contains(RiskFactor.BUSINESS_INCOME));
    }

    @ParameterizedTest
    @CsvSource({
            "100000, 10000, 0.1, false",
            "100000, 50000, 0.5, true",
            "100000, 60000, 0.6, true"
    })
    @DisplayName("Deduction ratio threshold detection")
    void testDeductionRatioThreshold(String income, String deductions, String ratio, String flagged) {
        BigDecimal incomeVal = new BigDecimal(income);
        BigDecimal deductionVal = new BigDecimal(deductions);

        boolean isHighRatio = riskEngine.isHighDeductionRatio(incomeVal, deductionVal);

        assertEquals(Boolean.parseBoolean(flagged), isHighRatio,
                "Deduction ratio of " + ratio + " should be flagged: " + flagged);
    }
}
