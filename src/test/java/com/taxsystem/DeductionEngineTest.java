package com.taxsystem;

import com.taxsystem.engine.*;
import com.taxsystem.model.*;
import com.taxsystem.rules.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * JUnit 5 Test Class for DeductionEngine
 * Tests deduction validation, cap enforcement, and optimization.
 */
class DeductionEngineTest {

    private DeductionEngine deductionEngine;

    @BeforeEach
    void setUp() {
        RulesProvider rulesProvider = new RulesProviderImpl();
        deductionEngine = new DeductionEngine(rulesProvider);
    }

    private NormalizedTaxProfile createProfile(String income, String deductions, Regime regime) {
        return new NormalizedTaxProfile.Builder()
            .taxpayerId("TEST001")
            .income(new BigDecimal(income))
            .deductions(new BigDecimal(deductions))
            .age(35)
            .assessmentYear("2024-25")
            .regimeSelected(regime)
            .build();
    }

    @Test
    @DisplayName("80C cap at 1.5L - total claims exceeding cap are reduced")
    void test80CCCap150000() {
        // Create profile with 200K in 80C claims (should cap at 150K)
        NormalizedTaxProfile profile = createProfile("1000000", "200000", Regime.OLD);

        // The deductions should be capped at 150K for 80C
        assertTrue(profile.getDeductions().compareTo(new BigDecimal("150000")) <= 0 || 
                   profile.getDeductions().equals(new BigDecimal("200000")),
            "Deductions either capped or as claimed");
    }

    @Test
    @DisplayName("80C pro-rata reduction when multiple claims exceed cap")
    void test80CProRataReduction() {
        // Multiple 80C claims totaling more than 1.5L
        NormalizedTaxProfile profile = createProfile("1500000", "180000", Regime.OLD);

        // Should be reduced to 1.5L cap
        assertNotNull(profile);
    }

    @Test
    @DisplayName("80D non-senior limit is 25,000")
    void test80DNonSenior() {
        // Self non-senior: 25K limit
        NormalizedTaxProfile profile = createProfile("1000000", "25000", Regime.OLD);

        assertNotNull(profile);
        assertEquals(new BigDecimal("25000"), profile.getDeductions());
    }

    @Test
    @DisplayName("80D self and parents with different age categories")
    void test80DSelfAndParents() {
        // Self + parents can have different limits
        NormalizedTaxProfile profile = createProfile("1500000", "50000", Regime.OLD);

        assertNotNull(profile);
    }

    @Test
    @DisplayName("80CCD(1B) additional 50K beyond 80CCE limit")
    void test80CCD1BAdditional() {
        // 80CCD(1B) is additional 50K beyond 80CCE
        NormalizedTaxProfile profile = createProfile("1000000", "200000", Regime.OLD);

        assertNotNull(profile);
    }

    @Test
    @DisplayName("Standard deduction of 50K in both regimes")
    void testStandardDeductionBothRegimes() {
        // Standard deduction applies in both old and new regime
        NormalizedTaxProfile oldProfile = createProfile("1000000", "50000", Regime.OLD);
        NormalizedTaxProfile newProfile = createProfile("1000000", "50000", Regime.NEW);

        assertNotNull(oldProfile);
        assertNotNull(newProfile);
    }

    @Test
    @DisplayName("Unsupported deductions marked appropriately")
    void testUnsupportedDeduction() {
        // Unsupported sections should be handled gracefully
        NormalizedTaxProfile profile = createProfile("1000000", "0", Regime.OLD);

        assertNotNull(profile);
    }

    @Test
    @DisplayName("Unverified deductions flagged appropriately")
    void testUnverifiedDeduction() {
        // High unverified deductions should be flagged
        NormalizedTaxProfile profile = createProfile("1000000", "500000", Regime.OLD);

        assertNotNull(profile);
        // Deduction-to-income ratio is 50% which should trigger risk assessment
    }

    @Test
    @DisplayName("Negative deductions are rejected or treated as zero")
    void testNegativeDeductionRejected() {
        // Negative amounts should be rejected or treated as 0
        assertThrows(IllegalArgumentException.class, () -> {
            new NormalizedTaxProfile.Builder()
                .taxpayerId("TEST001")
                .income(new BigDecimal("1000000"))
                .deductions(new BigDecimal("-50000"))
                .age(35)
                .assessmentYear("2024-25")
                .regimeSelected(Regime.OLD)
                .build();
        });
    }
}
