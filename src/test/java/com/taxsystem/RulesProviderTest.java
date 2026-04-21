package com.taxsystem;

import com.taxsystem.rules.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.math.BigDecimal;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * JUnit 5 Test Class for RulesProvider
 * Tests loading and validation of tax rules from RULES_REGISTRY.json
 */
class RulesProviderTest {

    private RulesProvider rulesProvider;

    @BeforeEach
    void setUp() {
        rulesProvider = new RulesProviderImpl();
    }

    @Test
    @DisplayName("Old Regime tax slabs for AY 2024-25 loaded correctly")
    void testLoadOldRegimeSlabs2024_25() {
        TaxSlabRule slabRule = rulesProvider.getTaxSlabRules(Regime.OLD, "2024-25", 35);

        assertNotNull(slabRule, "Slab rule should not be null");
        assertEquals(Regime.OLD, slabRule.getRegime());
        assertEquals(AgeCategory.BELOW_60, slabRule.getAgeCategory());
        
        List<Slab> slabs = slabRule.getSlabs();
        assertNotNull(slabs);
        assertEquals(4, slabs.size(), "Old regime should have 4 slabs");

        // Check first slab: 0 - 2.5L at 0%
        assertEquals(0L, slabs.get(0).getMinIncome());
        assertEquals(250000L, slabs.get(0).getMaxIncome());
        assertEquals(new BigDecimal("0.00"), slabs.get(0).getRate());

        // Check second slab: 2.5L - 5L at 5%
        assertEquals(250001L, slabs.get(1).getMinIncome());
        assertEquals(500000L, slabs.get(1).getMaxIncome());
        assertEquals(new BigDecimal("0.05"), slabs.get(1).getRate());

        // Check fourth slab: Above 10L at 30%
        assertEquals(1000001L, slabs.get(3).getMinIncome());
        assertNull(slabs.get(3).getMaxIncome());
        assertEquals(new BigDecimal("0.30"), slabs.get(3).getRate());
    }

    @Test
    @DisplayName("New Regime tax slabs for AY 2024-25 loaded correctly")
    void testLoadNewRegimeSlabs2024_25() {
        TaxSlabRule slabRule = rulesProvider.getTaxSlabRules(Regime.NEW, "2024-25", 35);

        assertNotNull(slabRule, "Slab rule should not be null");
        
        List<Slab> slabs = slabRule.getSlabs();
        assertNotNull(slabs);
        assertEquals(6, slabs.size(), "New regime for AY 2024-25 should have 6 slabs");

        // Check first slab: 0 - 3L at 0%
        assertEquals(0L, slabs.get(0).getMinIncome());
        assertEquals(300000L, slabs.get(0).getMaxIncome());
        assertEquals(new BigDecimal("0.00"), slabs.get(0).getRate());

        // Check 3L - 6L at 5%
        assertEquals(300001L, slabs.get(1).getMinIncome());
        assertEquals(600000L, slabs.get(1).getMaxIncome());
        assertEquals(new BigDecimal("0.05"), slabs.get(1).getRate());

        // Check 6L - 9L at 10%
        assertEquals(600001L, slabs.get(2).getMinIncome());
        assertEquals(900000L, slabs.get(2).getMaxIncome());
        assertEquals(new BigDecimal("0.10"), slabs.get(2).getRate());

        // Check 9L - 12L at 15%
        assertEquals(900001L, slabs.get(3).getMinIncome());
        assertEquals(1200000L, slabs.get(3).getMaxIncome());
        assertEquals(new BigDecimal("0.15"), slabs.get(3).getRate());

        // Check 12L - 15L at 20%
        assertEquals(1200001L, slabs.get(4).getMinIncome());
        assertEquals(1500000L, slabs.get(4).getMaxIncome());
        assertEquals(new BigDecimal("0.20"), slabs.get(4).getRate());

        // Check above 15L at 30%
        assertEquals(1500001L, slabs.get(5).getMinIncome());
        assertNull(slabs.get(5).getMaxIncome());
        assertEquals(new BigDecimal("0.30"), slabs.get(5).getRate());
    }

    @Test
    @DisplayName("New Regime tax slabs for AY 2025-26 have updated 7L slab")
    void testLoadNewRegimeSlabs2025_26() {
        TaxSlabRule slabRule = rulesProvider.getTaxSlabRules(Regime.NEW, "2025-26", 35);

        assertNotNull(slabRule, "Slab rule should not be null");
        
        List<Slab> slabs = slabRule.getSlabs();
        assertNotNull(slabs);
        assertEquals(6, slabs.size());

        // Check 3L - 7L at 5% (updated from 3L-6L in AY 2024-25)
        assertEquals(300001L, slabs.get(1).getMinIncome());
        assertEquals(700000L, slabs.get(1).getMaxIncome());
        assertEquals(new BigDecimal("0.05"), slabs.get(1).getRate());

        // Check 7L - 10L at 10%
        assertEquals(700001L, slabs.get(2).getMinIncome());
        assertEquals(1000000L, slabs.get(2).getMaxIncome());
        assertEquals(new BigDecimal("0.10"), slabs.get(2).getRate());
    }

    @Test
    @DisplayName("Section 87A Rebate rules for Old Regime loaded correctly")
    void testRebateRuleOldRegime() {
        RebateRule rebate = rulesProvider.getRebateRule(Regime.OLD, "2024-25");

        assertNotNull(rebate);
        assertEquals(Regime.OLD, rebate.getRegime());
        assertEquals(new BigDecimal("500000"), rebate.getIncomeThreshold());
        assertEquals(new BigDecimal("12500"), rebate.getMaxRebateAmount());
    }

    @Test
    @DisplayName("Section 87A Rebate rules for New Regime loaded correctly")
    void testRebateRuleNewRegime() {
        RebateRule rebate = rulesProvider.getRebateRule(Regime.NEW, "2024-25");

        assertNotNull(rebate);
        assertEquals(Regime.NEW, rebate.getRegime());
        assertEquals(new BigDecimal("700000"), rebate.getIncomeThreshold());
        assertEquals(new BigDecimal("25000"), rebate.getMaxRebateAmount());
    }

    @ParameterizedTest
    @CsvSource({
            "5000000, 0.00, 0% below 50L",
            "5000001, 0.10, 10% at 50L+",
            "10000000, 0.15, 15% at 1Cr",
            "20000000, 0.25, 25% at 2Cr",
            "50000000, 0.37, 37% at 5Cr"
    })
    @DisplayName("Surcharge rules for all income thresholds")
    void testSurchargeRules(long income, double expectedRate, String description) {
        SurchargeRule surchargeRule = rulesProvider.getSurchargeRule("2024-25");

        assertNotNull(surchargeRule, "Surcharge rule should not be null");
        
        // Find applicable slab
        SurchargeRule.SurchargeSlab applicableSlab = surchargeRule.getSlabs().stream()
            .filter(slab -> income > slab.getMinIncome() && 
                (slab.getMaxIncome() == null || income <= slab.getMaxIncome()))
            .findFirst()
            .orElse(null);
        
        assertNotNull(applicableSlab, "Should find applicable surcharge slab");
        assertEquals(new BigDecimal(String.valueOf(expectedRate)), applicableSlab.getRate(), description);
    }

    @Test
    @DisplayName("Health and Education Cess rule - 4% cess on tax")
    void testCessRule() {
        CessRule cessRule = rulesProvider.getCessRule("2024-25");

        assertNotNull(cessRule);
        assertEquals(new BigDecimal("0.04"), cessRule.getRate());
        assertEquals(CessRule.CessType.HEALTH_EDUCATION, cessRule.getCessType());
    }

    @Test
    @DisplayName("Section 80C rule - 1.5L cap on deductions")
    void test80CRule() {
        List<DeductionRule> oldRegimeDeductions = rulesProvider.getDeductionRules(Regime.OLD, "2024-25");
        
        DeductionRule rule80C = oldRegimeDeductions.stream()
            .filter(r -> "80C".equals(r.getSection()))
            .findFirst()
            .orElse(null);

        assertNotNull(rule80C, "80C rule should exist");
        assertEquals(new BigDecimal("150000"), rule80C.getMaxLimit());
        assertTrue(rule80C.isApplicableForRegime(Regime.OLD));
        assertFalse(rule80C.isApplicableForRegime(Regime.NEW)); // Not in new regime
    }

    @ParameterizedTest
    @CsvSource({
            "80D, OLD, true",
            "80D, NEW, false",
            "80C, OLD, true",
            "80C, NEW, false",
            "80CCD(1B), OLD, true",
            "80CCD(1B), NEW, true"
    })
    @DisplayName("Deduction rules regime applicability")
    void testDeductionRegimeApplicability(String section, String regime, boolean shouldBeApplicable) {
        List<DeductionRule> deductions = rulesProvider.getDeductionRules(Regime.valueOf(regime), "2024-25");
        
        boolean found = deductions.stream()
            .anyMatch(r -> section.equals(r.getSection()) && r.isApplicableForRegime(Regime.valueOf(regime)));
        
        if (shouldBeApplicable) {
            assertTrue(found, section + " should be applicable in " + regime + " regime");
        } else {
            assertFalse(found, section + " should NOT be applicable in " + regime + " regime");
        }
    }

    @Test
    @DisplayName("Standard deduction applicable in both regimes")
    void testStandardDeductionBothRegimes() {
        List<DeductionRule> oldDeductions = rulesProvider.getDeductionRules(Regime.OLD, "2024-25");
        List<DeductionRule> newDeductions = rulesProvider.getDeductionRules(Regime.NEW, "2024-25");
        
        boolean inOld = oldDeductions.stream().anyMatch(r -> r.getSection().contains("Standard") || r.getSection().equals("16(ia)"));
        boolean inNew = newDeductions.stream().anyMatch(r -> r.getSection().contains("Standard") || r.getSection().equals("16(ia)"));
        
        assertTrue(inOld, "Standard deduction should be in old regime");
        assertTrue(inNew, "Standard deduction should be in new regime");
    }

    @Test
    @DisplayName("Marginal relief rule is enabled")
    void testMarginalReliefRule() {
        MarginalReliefRule reliefRule = rulesProvider.getMarginalReliefRule("2024-25");
        
        assertNotNull(reliefRule);
        assertTrue(reliefRule.isEnabled());
        assertNotNull(reliefRule.getThresholds());
        assertTrue(reliefRule.getThresholds().contains(5000000L)); // 50L threshold
        assertTrue(reliefRule.getThresholds().contains(10000000L)); // 1Cr threshold
    }

    @Test
    @DisplayName("Rule references have proper source metadata")
    void testRuleReferences() {
        TaxSlabRule slabRule = rulesProvider.getTaxSlabRules(Regime.OLD, "2024-25", 35);
        
        assertNotNull(slabRule);
        assertNotNull(slabRule.getReference());
        assertNotNull(slabRule.getReference().getRuleId());
        assertNotNull(slabRule.getReference().getSourceUrl());
        assertNotNull(slabRule.getReference().getConfidenceLevel());
    }
}
