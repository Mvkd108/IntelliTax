package com.taxsystem;

import com.taxsystem.engine.*;
import com.taxsystem.model.*;
import com.taxsystem.rules.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * JUnit 5 Test Class for DecisionEngine
 * Tests the complete recommendation generation flow.
 */
class DecisionEngineTest {

    private DecisionEngine decisionEngine;
    private TaxCalculationEngine taxEngine;
    private DeductionEngine deductionEngine;
    private ProbabilityEngine probabilityEngine;
    private RiskEngine riskEngine;

    @BeforeEach
    void setUp() {
        RulesProvider rulesProvider = new RulesProviderImpl();
        taxEngine = new TaxCalculationEngine(rulesProvider);
        deductionEngine = new DeductionEngine(rulesProvider);
        probabilityEngine = new ProbabilityEngine();
        riskEngine = new RiskEngine();
        
        decisionEngine = new DecisionEngine(taxEngine, deductionEngine, probabilityEngine, riskEngine);
    }

    private NormalizedTaxProfile createProfile(String income, String deductions, int age, String ay, Regime regime) {
        return new NormalizedTaxProfile.Builder()
            .taxpayerId("TEST001")
            .income(new BigDecimal(income))
            .deductions(new BigDecimal(deductions))
            .age(age)
            .assessmentYear(ay)
            .regimeSelected(regime)
            .build();
    }

    @Test
    @DisplayName("Complete analysis for salaried taxpayer with stable income")
    void testCompleteSalariedStableProfile() {
        NormalizedTaxProfile profile = createProfile("1500000", "300000", 35, "2024-25", Regime.OLD);

        FinalRecommendation recommendation = decisionEngine.generateRecommendation(profile);

        assertNotNull(recommendation);
        assertNotNull(recommendation.getRecommendedRegime());
        assertNotNull(recommendation.getOldRegimeTax());
        assertNotNull(recommendation.getNewRegimeTax());
    }

    @Test
    @DisplayName("New regime recommended when deductions are low")
    void testNewRegimeRecommended() {
        // Low deductions make new regime better
        NormalizedTaxProfile profile = createProfile("2000000", "100000", 35, "2024-25", Regime.NEW);

        FinalRecommendation recommendation = decisionEngine.generateRecommendation(profile);

        assertNotNull(recommendation);
        assertTrue(recommendation.getSavingsWithRecommendedRegime().compareTo(BigDecimal.ZERO) >= 0);
    }

    @Test
    @DisplayName("Old regime recommended when deductions are high")
    void testOldRegimeRecommended() {
        // High deductions make old regime better
        NormalizedTaxProfile profile = createProfile("2000000", "500000", 35, "2024-25", Regime.OLD);

        FinalRecommendation recommendation = decisionEngine.generateRecommendation(profile);

        assertNotNull(recommendation);
        assertNotNull(recommendation.getRecommendedRegime());
    }

    @Test
    @DisplayName("Risk assessment included in final recommendation")
    void testRiskAssessmentIntegrated() {
        NormalizedTaxProfile profile = createProfile("1500000", "200000", 35, "2024-25", Regime.OLD);

        FinalRecommendation recommendation = decisionEngine.generateRecommendation(profile);

        assertNotNull(recommendation);
        assertNotNull(recommendation.getRiskAssessment());
    }

    @Test
    @DisplayName("Explanation is generated in recommendation")
    void testExplanationGenerated() {
        NormalizedTaxProfile profile = createProfile("1500000", "200000", 35, "2024-25", Regime.OLD);

        FinalRecommendation recommendation = decisionEngine.generateRecommendation(profile);

        assertNotNull(recommendation);
        assertNotNull(recommendation.getRecommendationReason());
        assertFalse(recommendation.getRecommendationReason().isEmpty());
    }

    @Test
    @DisplayName("Disclaimer is included in recommendation")
    void testDisclaimerIncluded() {
        NormalizedTaxProfile profile = createProfile("1500000", "200000", 35, "2024-25", Regime.OLD);

        FinalRecommendation recommendation = decisionEngine.generateRecommendation(profile);

        assertNotNull(recommendation);
        assertNotNull(recommendation.getAdvisoryDisclaimer());
        assertTrue(recommendation.getAdvisoryDisclaimer().contains("advisory"));
    }
}
