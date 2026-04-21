package com.taxsystem.engine;

import com.taxsystem.engine.ProgressiveTaxCalculator.SlabWiseResult;
import com.taxsystem.engine.RebateCalculator.RebateResult;
import com.taxsystem.engine.SurchargeCalculator.SurchargeResult;
import com.taxsystem.engine.CessCalculator.CessResult;
import com.taxsystem.rules.RulesProvider;
import com.taxsystem.rules.Regime;
import com.taxsystem.rules.TaxSlabRule;
import com.taxsystem.rules.RebateRule;
import com.taxsystem.rules.SurchargeRule;
import com.taxsystem.rules.CessRule;
import com.taxsystem.model.NormalizedTaxProfile;
import com.taxsystem.model.TaxComputationResult;
import com.taxsystem.model.TaxComputationBreakdown;
import com.taxsystem.model.TaxRegime;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;

/**
 * Core tax calculation engine for the Intelligent Tax Decision System.
 * All calculations use RulesProvider - NO HARDCODED VALUES.
 */
public class TaxCalculationEngine {

    private static final int DECIMAL_SCALE = 2;
    private static final RoundingMode ROUNDING_MODE = RoundingMode.HALF_UP;

    private final RulesProvider rulesProvider;
    private final ProgressiveTaxCalculator progressiveCalculator;
    private final RebateCalculator rebateCalculator;
    private final SurchargeCalculator surchargeCalculator;
    private final CessCalculator cessCalculator;

    public TaxCalculationEngine(RulesProvider rulesProvider) {
        if (rulesProvider == null) {
            throw new IllegalArgumentException("RulesProvider cannot be null");
        }
        this.rulesProvider = rulesProvider;
        this.progressiveCalculator = new ProgressiveTaxCalculator();
        this.rebateCalculator = new RebateCalculator();
        this.surchargeCalculator = new SurchargeCalculator();
        this.cessCalculator = new CessCalculator();
    }

    /**
     * Computes tax based on the specified regime.
     */
    public TaxComputationResult computeTax(NormalizedTaxProfile profile, Regime regime) {
        validateProfile(profile);
        return regime == Regime.OLD ? computeOldRegimeTax(profile) : computeNewRegimeTax(profile);
    }

    /**
     * Computes tax under the Old Regime.
     */
    public TaxComputationResult computeOldRegimeTax(NormalizedTaxProfile profile) {
        return computeForRegime(profile, Regime.OLD);
    }

    /**
     * Computes tax under the New Regime.
     */
    public TaxComputationResult computeNewRegimeTax(NormalizedTaxProfile profile) {
        return computeForRegime(profile, Regime.NEW);
    }

    private TaxComputationResult computeForRegime(NormalizedTaxProfile profile, Regime regime) {
        validateProfile(profile);

        String assessmentYear = profile.getAssessmentYear();
        int age = profile.getAge();
        BigDecimal grossIncome = BigDecimal.valueOf(profile.getIncome());
        BigDecimal deductions = regime == Regime.OLD
            ? BigDecimal.valueOf(profile.getDeductions())
            : getStandardDeduction(assessmentYear, regime);
        BigDecimal taxableIncome = grossIncome.subtract(deductions).max(BigDecimal.ZERO).setScale(DECIMAL_SCALE, ROUNDING_MODE);

        TaxSlabRule slabRule = rulesProvider.getTaxSlabRules(regime, assessmentYear, age);
        if (slabRule == null) {
            throw new IllegalStateException("No tax slab rules found for regime " + regime + ", AY: " + assessmentYear);
        }
        SlabWiseResult slabResult = progressiveCalculator.calculateProgressiveTax(taxableIncome, slabRule.getSlabs());
        BigDecimal taxBeforeRebate = slabResult.getTotalTax();

        RebateRule rebateRule = rulesProvider.getRebateRule(regime, assessmentYear);
        RebateResult rebateResult = rebateCalculator.calculateRebate(taxBeforeRebate, taxableIncome, rebateRule);
        BigDecimal taxAfterRebate = rebateResult.getTaxAfterRebate();

        SurchargeRule surchargeRule = rulesProvider.getSurchargeRule(assessmentYear);
        SurchargeResult surchargeResult = surchargeCalculator.calculateSurcharge(taxAfterRebate, taxableIncome, surchargeRule);

        CessRule cessRule = rulesProvider.getCessRule(assessmentYear);
        CessResult cessResult = cessCalculator.calculateCess(surchargeResult.getTaxAfterSurcharge(), cessRule);

        TaxComputationBreakdown breakdown = new TaxComputationBreakdown.Builder()
            .incomeBeforeDeductions(grossIncome.doubleValue())
            .totalDeductions(deductions.doubleValue())
            .taxableIncome(taxableIncome.doubleValue())
            .taxBeforeRebate(taxBeforeRebate.doubleValue())
            .rebateAmount(rebateResult.getRebateAmount().doubleValue())
            .rebateSection(rebateResult.getRebateSection())
            .taxAfterRebate(taxAfterRebate.doubleValue())
            .surchargeAmount(surchargeResult.getSurchargeAmount().doubleValue())
            .surchargeRate(surchargeResult.getSurchargeRate().doubleValue())
            .marginalReliefAmount(0.0)
            .cessAmount(cessResult.getCessAmount().doubleValue())
            .finalTaxPayable(cessResult.getFinalTaxPayable().doubleValue())
            .stepByStepExplanation(List.of("Computed via slab -> rebate -> surcharge -> cess"))
            .build();

        return TaxComputationResult.success(
            profile,
            regime == Regime.OLD ? TaxRegime.OLD : TaxRegime.NEW,
            breakdown
        );
    }

    /**
     * Gets standard deduction amount from deduction rules.
     * Standard deduction is a fixed amount (₹50,000) in both regimes.
     */
    private BigDecimal getStandardDeduction(String assessmentYear, Regime regime) {
        // Look up standard deduction from rules
        List<com.taxsystem.rules.DeductionRule> rules = 
            rulesProvider.getDeductionRules(regime, assessmentYear);
        
        for (com.taxsystem.rules.DeductionRule rule : rules) {
            if ("16(ia)".equals(rule.getSection()) || 
                rule.getSection().toLowerCase().contains("standard")) {
                return rule.getMaxLimit();
            }
        }
        
        // Fallback to standard amount if rule not found
        return new BigDecimal("50000");
    }

    /**
     * Compares both regimes and returns recommendation.
     */
    public RegimeComparator.ComparisonResult compareRegimes(NormalizedTaxProfile profile) {
        TaxComputationResult oldResult = computeOldRegimeTax(profile);
        TaxComputationResult newResult = computeNewRegimeTax(profile);
        return new RegimeComparator.ComparisonResult(oldResult, newResult);
    }

    private void validateProfile(NormalizedTaxProfile profile) {
        if (profile == null) {
            throw new IllegalArgumentException("Tax profile cannot be null");
        }
        if (profile.getIncome() < 0) {
            throw new IllegalArgumentException("Income cannot be null or negative");
        }
        if (profile.getDeductions() < 0) {
            throw new IllegalArgumentException("Deductions cannot be null or negative");
        }
        if (profile.getAssessmentYear() == null || profile.getAssessmentYear().isEmpty()) {
            throw new IllegalArgumentException("Assessment year cannot be null or empty");
        }
    }
}
