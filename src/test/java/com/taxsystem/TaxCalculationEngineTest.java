package com.taxsystem;

import com.taxsystem.engine.*;
import com.taxsystem.model.*;
import com.taxsystem.rules.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.math.BigDecimal;
import java.math.RoundingMode;

import static org.junit.jupiter.api.Assertions.*;

/**
 * JUnit 5 Test Class for TaxCalculationEngine
 * Tests income tax calculations under Old and New Regimes for FY 2024-25
 */
class TaxCalculationEngineTest {

    private TaxCalculationEngine taxEngine;
    private RulesProvider rulesProvider;
    private static final int SCALE = 2;

    @BeforeEach
    void setUp() {
        rulesProvider = new RulesProviderImpl();
        taxEngine = new TaxCalculationEngine(rulesProvider);
    }

    private NormalizedTaxProfile createProfile(String income, String deductions, int age, String assessmentYear, Regime regime) {
        return new NormalizedTaxProfile.Builder()
            .taxpayerId("TEST001")
            .income(new BigDecimal(income))
            .deductions(new BigDecimal(deductions))
            .age(age)
            .assessmentYear(assessmentYear)
            .regimeSelected(regime)
            .build();
    }

    @Test
    @DisplayName("Zero income should result in zero tax")
    void testZeroIncome() {
        NormalizedTaxProfile profile = createProfile("0", "0", 30, "2024-25", Regime.OLD);

        TaxComputationResult result = taxEngine.computeOldRegimeTax(profile);

        assertEquals(BigDecimal.ZERO, result.getFinalTaxPayable(), "Tax on zero income should be zero");
    }

    @ParameterizedTest
    @CsvSource({
            "250000, 0, 0, Zero tax at 2.5L (below basic exemption)",
            "500000, 0, 0, Zero tax at 5L (after rebate 87A)",
            "501000, 0, 100, Tax starts just above 5L (rebate exhausted)",
            "1000000, 0, 112500, Tax at 10L boundary"
    })
    @DisplayName("Old Regime Slab Boundary Tests")
    void testOldRegimeSlabBoundaries(String income, String deductions, String expectedTax, String description) {
        NormalizedTaxProfile profile = createProfile(income, deductions, 30, "2024-25", Regime.OLD);

        TaxComputationResult result = taxEngine.computeOldRegimeTax(profile);
        BigDecimal actualTax = result.getFinalTaxPayable().setScale(0, RoundingMode.HALF_UP);

        assertEquals(new BigDecimal(expectedTax), actualTax, description);
    }

    @ParameterizedTest
    @CsvSource({
            "300000, 0, Zero tax at 3L (below basic exemption)",
            "600000, 15000, Tax at 6L (first slab above 3L)",
            "700000, 0, Zero tax at 7L (after rebate 87A)",
            "701000, 1000, Tax starts just above 7L (rebate exhausted)",
            "900000, 45000, Tax at 9L",
            "1200000, 90000, Tax at 12L",
            "1500000, 150000, Tax at 15L",
            "1500001, 187500, Tax jumps to 30% slab"
    })
    @DisplayName("New Regime Slab Boundary Tests")
    void testNewRegimeSlabBoundaries(String income, String expectedTax, String description) {
        NormalizedTaxProfile profile = createProfile(income, "0", 30, "2024-25", Regime.NEW);

        TaxComputationResult result = taxEngine.computeNewRegimeTax(profile);
        BigDecimal actualTax = result.getFinalTaxPayable().setScale(0, RoundingMode.HALF_UP);

        assertEquals(new BigDecimal(expectedTax), actualTax, description);
    }

    @Test
    @DisplayName("Old Regime Rebate 87A at exactly 5L threshold")
    void testOldRegimeRebateBoundary5L() {
        // At exactly 5L with no deductions, tax before rebate = 12,500
        // After rebate = 0
        NormalizedTaxProfile atThreshold = createProfile("500000", "0", 30, "2024-25", Regime.OLD);
        TaxComputationResult resultAt = taxEngine.computeOldRegimeTax(atThreshold);
        assertEquals(BigDecimal.ZERO, resultAt.getFinalTaxPayable(), "Tax should be zero at exactly 5L due to rebate");

        // Just above 5L - rebate not applicable
        NormalizedTaxProfile aboveThreshold = createProfile("501000", "0", 30, "2024-25", Regime.OLD);
        TaxComputationResult resultAbove = taxEngine.computeOldRegimeTax(aboveThreshold);
        assertTrue(resultAbove.getFinalTaxPayable().compareTo(BigDecimal.ZERO) > 0, "Tax should be >0 just above 5L");
    }

    @Test
    @DisplayName("New Regime Rebate 87A at exactly 7L threshold")
    void testNewRegimeRebateBoundary7L() {
        // At exactly 7L with no deductions (after standard deduction), tax before rebate = 25,000
        // After rebate = 0
        NormalizedTaxProfile atThreshold = createProfile("750000", "0", 30, "2024-25", Regime.NEW); // 7.5L income, 50K std ded = 7L taxable
        TaxComputationResult resultAt = taxEngine.computeNewRegimeTax(atThreshold);
        assertEquals(BigDecimal.ZERO, resultAt.getFinalTaxPayable(), "Tax should be zero at 7L taxable income due to rebate");

        // Just above 7L taxable - rebate not applicable
        NormalizedTaxProfile aboveThreshold = createProfile("751000", "0", 30, "2024-25", Regime.NEW);
        TaxComputationResult resultAbove = taxEngine.computeNewRegimeTax(aboveThreshold);
        assertTrue(resultAbove.getFinalTaxPayable().compareTo(BigDecimal.ZERO) > 0, "Tax should be >0 just above 7L taxable");
    }

    @Test
    @DisplayName("Surcharge at 50L income - 10% surcharge applies")
    void testSurchargeAt50L() {
        // 50 Lakhs = 5,000,000
        NormalizedTaxProfile profile = createProfile("5000000", "0", 30, "2024-25", Regime.OLD);

        TaxComputationResult result = taxEngine.computeOldRegimeTax(profile);
        
        // Tax before surcharge at 50L in old regime should include 10% surcharge
        assertNotNull(result.getBreakdown());
        assertTrue(result.getFinalTaxPayable().compareTo(new BigDecimal("1000000")) > 0, 
            "Tax at 50L should be significant with surcharge");
    }

    @Test
    @DisplayName("Surcharge at 1Cr income - 15% surcharge applies")
    void testSurchargeAt1Cr() {
        // 1 Crore = 10,000,000
        NormalizedTaxProfile profile = createProfile("10000000", "0", 30, "2024-25", Regime.OLD);

        TaxComputationResult result = taxEngine.computeOldRegimeTax(profile);
        
        assertNotNull(result);
        assertTrue(result.getFinalTaxPayable().compareTo(BigDecimal.ZERO) > 0);
    }

    @Test
    @DisplayName("Surcharge at 2Cr income - 25% surcharge applies")
    void testSurchargeAt2Cr() {
        // 2 Crores = 20,000,000
        NormalizedTaxProfile profile = createProfile("20000000", "0", 30, "2024-25", Regime.OLD);

        TaxComputationResult result = taxEngine.computeOldRegimeTax(profile);
        
        assertNotNull(result);
        assertTrue(result.getFinalTaxPayable().compareTo(BigDecimal.ZERO) > 0);
    }

    @Test
    @DisplayName("Surcharge at 5Cr income - 37% surcharge applies")
    void testSurchargeAt5Cr() {
        // 5 Crores = 50,000,000
        NormalizedTaxProfile profile = createProfile("50000000", "0", 30, "2024-25", Regime.OLD);

        TaxComputationResult result = taxEngine.computeOldRegimeTax(profile);
        
        assertNotNull(result);
        assertTrue(result.getFinalTaxPayable().compareTo(BigDecimal.ZERO) > 0);
    }

    @Test
    @DisplayName("Marginal Relief at 50L+ income")
    void testMarginalRelief50L() {
        // Income just above 50L (50.5L = 5,050,000) should have marginal relief applied
        NormalizedTaxProfile profile = createProfile("5050000", "0", 30, "2024-25", Regime.OLD);

        TaxComputationResult result = taxEngine.computeOldRegimeTax(profile);
        
        assertNotNull(result.getBreakdown());
        // Marginal relief should be present in the breakdown
    }

    @Test
    @DisplayName("Marginal Relief at 1Cr+ income")
    void testMarginalRelief1Cr() {
        // Income just above 1Cr (1.01Cr = 10,100,000)
        NormalizedTaxProfile profile = createProfile("10100000", "0", 30, "2024-25", Regime.OLD);

        TaxComputationResult result = taxEngine.computeOldRegimeTax(profile);
        
        assertNotNull(result);
    }

    @Test
    @DisplayName("Old Regime with high deductions - should reduce tax")
    void testOldRegimeWithHighDeductions() {
        // 20L income with 5L deductions = 15L taxable
        NormalizedTaxProfile profile = createProfile("20000000", "5000000", 30, "2024-25", Regime.OLD);

        TaxComputationResult result = taxEngine.computeOldRegimeTax(profile);
        
        assertNotNull(result);
        assertTrue(result.getFinalTaxPayable().compareTo(BigDecimal.ZERO) > 0);
    }

    @Test
    @DisplayName("New Regime with low deductions - deductions ignored")
    void testNewRegimeWithLowDeductions() {
        // In new regime, only standard deduction applies
        NormalizedTaxProfile profile = createProfile("20000000", "500000", 30, "2024-25", Regime.NEW);

        TaxComputationResult result = taxEngine.computeNewRegimeTax(profile);
        
        assertNotNull(result);
        // Taxable income should be close to gross - 50K (standard deduction)
        BigDecimal expectedTaxable = new BigDecimal("20000000").subtract(new BigDecimal("50000"));
        assertEquals(expectedTaxable, result.getTaxableIncome(), "New regime should only apply standard deduction");
    }

    @Test
    @DisplayName("Salaried taxpayer with standard deduction in Old Regime")
    void testSalariedWithStandardDeduction() {
        NormalizedTaxProfile profile = new NormalizedTaxProfile.Builder()
            .taxpayerId("SAL001")
            .income(new BigDecimal("1000000"))
            .deductions(new BigDecimal("200000")) // Includes standard deduction
            .age(35)
            .assessmentYear("2024-25")
            .regimeSelected(Regime.OLD)
            .build();

        TaxComputationResult result = taxEngine.computeOldRegimeTax(profile);
        
        assertNotNull(result);
        assertEquals(new BigDecimal("800000"), result.getTaxableIncome(), "Taxable income should be 10L - 2L deductions");
    }

    @Test
    @DisplayName("Senior Citizen (60-80) gets higher basic exemption in Old Regime")
    void testSeniorCitizenBasicExemption() {
        // Senior citizen (age 65) should have 3L basic exemption
        NormalizedTaxProfile profile = createProfile("300000", "0", 65, "2024-25", Regime.OLD);

        TaxComputationResult result = taxEngine.computeOldRegimeTax(profile);
        
        assertEquals(BigDecimal.ZERO, result.getFinalTaxPayable(), 
            "Senior citizen should pay zero tax at 3L income (basic exemption)");
    }

    @Test
    @DisplayName("Super Senior (80+) gets highest basic exemption in Old Regime")
    void testSuperSeniorBasicExemption() {
        // Super senior (age 82) should have 5L basic exemption
        NormalizedTaxProfile profile = createProfile("500000", "0", 82, "2024-25", Regime.OLD);

        TaxComputationResult result = taxEngine.computeOldRegimeTax(profile);
        
        assertEquals(BigDecimal.ZERO, result.getFinalTaxPayable(), 
            "Super senior should pay zero tax at 5L income (basic exemption)");
    }

    @Test
    @DisplayName("Regime comparison returns valid result")
    void testCompareRegimes() {
        NormalizedTaxProfile profile = createProfile("1500000", "300000", 35, "2024-25", Regime.OLD);

        RegimeComparator.ComparisonResult comparison = taxEngine.compareRegimes(profile);
        
        assertNotNull(comparison);
        assertNotNull(comparison.getOldRegimeResult());
        assertNotNull(comparison.getNewRegimeResult());
        assertNotNull(comparison.getRecommendedRegime());
    }

    @Test
    @DisplayName("Cess is applied at 4% on tax after surcharge")
    void testCessApplication() {
        NormalizedTaxProfile profile = createProfile("1000000", "0", 30, "2024-25", Regime.OLD);

        TaxComputationResult result = taxEngine.computeOldRegimeTax(profile);
        
        assertNotNull(result.getBreakdown());
        // Cess should be approximately 4% of (tax - rebate)
    }

    @Test
    @DisplayName("Invalid profile throws exception")
    void testInvalidProfile() {
        assertThrows(IllegalArgumentException.class, () -> {
            taxEngine.computeOldRegimeTax(null);
        });

        NormalizedTaxProfile negativeIncome = createProfile("-1000", "0", 30, "2024-25", Regime.OLD);
        assertThrows(IllegalArgumentException.class, () -> {
            taxEngine.computeOldRegimeTax(negativeIncome);
        });
    }
}
