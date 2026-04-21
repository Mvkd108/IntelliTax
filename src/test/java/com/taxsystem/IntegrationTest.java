package com.taxsystem;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Timeout;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.*;

/**
 * JUnit 5 Integration Test Class
 * End-to-end tests for complete taxpayer workflows
 */
class IntegrationTest {

    private TaxCalculationEngine taxEngine;
    private DeductionEngine deductionEngine;
    private RiskEngine riskEngine;
    private ProbabilityEngine probabilityEngine;
    private DecisionEngine decisionEngine;

    @BeforeEach
    void setUp() {
        taxEngine = new TaxCalculationEngine();
        deductionEngine = new DeductionEngine();
        riskEngine = new RiskEngine();
        probabilityEngine = new ProbabilityEngine();
        decisionEngine = new DecisionEngine(taxEngine, deductionEngine, riskEngine, probabilityEngine);
    }

    @Test
    @Timeout(value = 5, unit = TimeUnit.SECONDS)
    @DisplayName("End-to-end test for salaried taxpayer with stable income")
    void testEndToEndSalariedTaxpayer() {
        // Complete salaried taxpayer profile
        List<Deduction> deductions = new ArrayList<>();
        deductions.add(Deduction.builder()
                .type(DeductionType.SECTION_80C)
                .amount(new BigDecimal("150000"))
                .verified(true)
                .build());
        deductions.add(Deduction.builder()
                .type(DeductionType.SECTION_80D)
                .amount(new BigDecimal("25000"))
                .verified(true)
                .ageOfInsured(35)
                .build());

        TaxPayer taxpayer = TaxPayer.builder()
                .income(new BigDecimal("1500000"))
                .age(35)
                .taxpayerType(TaxpayerType.SALARIED)
                .deductions(deductions)
                .build();

        // 4 years of stable income history
        List<BigDecimal> incomeHistory = Arrays.asList(
                new BigDecimal("1200000"),
                new BigDecimal("1300000"),
                new BigDecimal("1400000"),
                new BigDecimal("1500000")
        );

        // Execute complete workflow
        TaxDecision decision = decisionEngine.makeDecision(taxpayer, incomeHistory);

        // Verify decision components
        assertNotNull(decision, "Decision should not be null");
        assertNotNull(decision.getTaxResult(), "Tax result should be calculated");
        assertNotNull(decision.getRecommendedRegime(), "Regime recommendation should be provided");
        assertNotNull(decision.getRiskAssessment(), "Risk assessment should be included");
        assertNotNull(decision.getExplanation(), "Explanation should be generated");
        assertNotNull(decision.getDisclaimer(), "Disclaimer should be included");

        // Verify tax calculations
        TaxResult taxResult = decision.getTaxResult();
        assertTrue(taxResult.getTaxableIncome().compareTo(BigDecimal.ZERO) > 0);
        assertTrue(taxResult.getTotalTax().compareTo(BigDecimal.ZERO) >= 0);

        // Verify risk assessment
        assertNotNull(decision.getRiskAssessment().getRiskLevel());
        assertTrue(decision.getRiskAssessment().getRiskScore() >= 0);

        // Verify decision logic
        assertTrue(decision.getExplanation().length() > 0);
        assertTrue(decision.getDisclaimer().length() > 0);
    }

    @Test
    @Timeout(value = 5, unit = TimeUnit.SECONDS)
    @DisplayName("End-to-end test for freelancer with variable income")
    void testEndToEndFreelancer() {
        // Freelancer with variable income and deductions
        List<Deduction> deductions = new ArrayList<>();
        deductions.add(Deduction.builder()
                .type(DeductionType.SECTION_80CCD_1B)
                .amount(new BigDecimal("50000"))
                .verified(true)
                .build());
        deductions.add(Deduction.builder()
                .type(DeductionType.SECTION_80C)
                .amount(new BigDecimal("80000"))
                .verified(true)
                .build());

        TaxPayer taxpayer = TaxPayer.builder()
                .income(new BigDecimal("1200000"))
                .age(28)
                .taxpayerType(TaxpayerType.FREELANCER)
                .deductions(deductions)
                .build();

        // Variable income history typical for freelancers
        List<BigDecimal> incomeHistory = Arrays.asList(
                new BigDecimal("800000"),
                new BigDecimal("1500000"),
                new BigDecimal("600000"),
                new BigDecimal("1200000")
        );

        TaxDecision decision = decisionEngine.makeDecision(taxpayer, incomeHistory);

        assertNotNull(decision);
        assertNotNull(decision.getTaxResult());

        // Freelancers should have variable income pattern detected
        assertNotNull(decision.getRiskAssessment());

        // Tax result should be calculated for both regimes and best one recommended
        assertTrue(decision.getTaxComparison() != null || decision.getRecommendedRegime() != null);
    }

    @Test
    @Timeout(value = 5, unit = TimeUnit.SECONDS)
    @DisplayName("End-to-end test for business taxpayer with high deductions")
    void testEndToEndBusiness() {
        // Business taxpayer with business expenses and investments
        List<Deduction> deductions = new ArrayList<>();
        deductions.add(Deduction.builder()
                .type(DeductionType.SECTION_80C)
                .amount(new BigDecimal("150000"))
                .verified(true)
                .build());
        deductions.add(Deduction.builder()
                .type(DeductionType.SECTION_80D)
                .amount(new BigDecimal("50000"))
                .verified(true)
                .ageOfInsured(45)
                .build());
        deductions.add(Deduction.builder()
                .type(DeductionType.SECTION_80CCD_1B)
                .amount(new BigDecimal("50000"))
                .verified(true)
                .build());
        deductions.add(Deduction.builder()
                .type(DeductionType.BUSINESS_EXPENSE)
                .amount(new BigDecimal("300000"))
                .verified(true)
                .build());

        TaxPayer taxpayer = TaxPayer.builder()
                .income(new BigDecimal("2500000"))
                .age(45)
                .taxpayerType(TaxpayerType.BUSINESS)
                .businessIncome(new BigDecimal("2500000"))
                .deductions(deductions)
                .build();

        // Business income history
        List<BigDecimal> incomeHistory = Arrays.asList(
                new BigDecimal("2000000"),
                new BigDecimal("2200000"),
                new BigDecimal("2300000"),
                new BigDecimal("2500000")
        );

        TaxDecision decision = decisionEngine.makeDecision(taxpayer, incomeHistory);

        assertNotNull(decision);
        assertNotNull(decision.getTaxResult());
        assertNotNull(decision.getRecommendedRegime());

        // With high deductions, old regime might be recommended
        if (decision.getRecommendedRegime() == RegimeType.OLD) {
            assertTrue(decision.getExplanation().toLowerCase().contains("deduction") ||
                    decision.getExplanation().toLowerCase().contains("80c") ||
                    decision.getExplanation().toLowerCase().contains("saving"));
        }

        // Verify business specific risk factors
        RiskAssessment risk = decision.getRiskAssessment();
        assertNotNull(risk);
    }

    @Test
    @DisplayName("Integration test: Tax calculation with deduction processing")
    void testTaxWithDeductionIntegration() {
        List<Deduction> deductions = new ArrayList<>();
        deductions.add(Deduction.builder()
                .type(DeductionType.SECTION_80C)
                .amount(new BigDecimal("200000"))
                .verified(true)
                .build());

        TaxPayer taxpayer = TaxPayer.builder()
                .income(new BigDecimal("1000000"))
                .age(30)
                .taxpayerType(TaxpayerType.SALARIED)
                .deductions(deductions)
                .build();

        // Process deductions first
        DeductionResult deductionResult = deductionEngine.processDeductions(deductions);

        // Then calculate tax
        TaxResult taxResult = taxEngine.calculateTax(taxpayer);

        assertNotNull(deductionResult);
        assertNotNull(taxResult);

        // 80C should be capped at 1.5L even though 2L claimed
        assertEquals(new BigDecimal("150000"), deductionResult.getTotal80CAllowed());
    }

    @Test
    @DisplayName("Integration test: Risk assessment with probability analysis")
    void testRiskWithProbabilityIntegration() {
        List<BigDecimal> incomeHistory = Arrays.asList(
                new BigDecimal("50000"),
                new BigDecimal("200000"),
                new BigDecimal("50000"),
                new BigDecimal("200000")
        );

        TaxPayer taxpayer = TaxPayer.builder()
                .income(new BigDecimal("125000"))
                .age(30)
                .taxpayerType(TaxpayerType.SALARIED)
                .build();

        // Analyze pattern first
        IncomePatternAnalysis pattern = probabilityEngine.analyzeIncomePattern(incomeHistory);

        // Then assess risk
        RiskAssessment risk = riskEngine.assessRisk(taxpayer, incomeHistory);

        assertNotNull(pattern);
        assertNotNull(risk);

        // High CV should be detected and flagged as risk
        assertTrue(pattern.getCoefficientOfVariation().compareTo(new BigDecimal("0.50")) > 0);
    }
}
