package com.taxsystem.engine;

import com.taxsystem.rules.RebateRule;

import java.math.BigDecimal;
import java.math.RoundingMode;

/**
 * Calculates rebate under Section 87A.
 * Different thresholds and limits apply to Old and New regimes.
 */
public class RebateCalculator {

    private static final int DECIMAL_SCALE = 2;
    private static final RoundingMode ROUNDING_MODE = RoundingMode.HALF_UP;
    private static final String REBATE_SECTION = "87A";

    /**
     * Calculates the rebate amount based on the applicable rule.
     * 
     * Formula:
     * - If taxableIncome <= incomeThreshold AND taxBeforeRebate > 0:
     *   rebate = min(taxBeforeRebate, maxRebateAmount)
     * - Else: rebate = 0
     * 
     * @param taxBeforeRebate Tax amount before applying rebate
     * @param taxableIncome Taxable income
     * @param rule RebateRule from RulesProvider
     * @return RebateResult containing rebate details
     */
    public RebateResult calculateRebate(BigDecimal taxBeforeRebate, 
                                       BigDecimal taxableIncome, 
                                       RebateRule rule) {
        
        // Validate inputs
        if (taxBeforeRebate == null) {
            taxBeforeRebate = BigDecimal.ZERO;
        }
        if (taxableIncome == null) {
            taxableIncome = BigDecimal.ZERO;
        }
        if (rule == null) {
            throw new IllegalArgumentException("RebateRule cannot be null");
        }

        BigDecimal rebateAmount = BigDecimal.ZERO;

        // Check if income is within threshold
        if (taxableIncome.compareTo(rule.getIncomeThreshold()) <= 0 && 
            taxBeforeRebate.compareTo(BigDecimal.ZERO) > 0) {
            
            // Rebate is limited to the lesser of tax amount or max rebate
            rebateAmount = taxBeforeRebate.min(rule.getMaxRebateAmount());
        }

        rebateAmount = rebateAmount.setScale(DECIMAL_SCALE, ROUNDING_MODE);
        BigDecimal taxAfterRebate = taxBeforeRebate.subtract(rebateAmount)
            .setScale(DECIMAL_SCALE, ROUNDING_MODE);

        // Ensure tax after rebate is not negative
        if (taxAfterRebate.compareTo(BigDecimal.ZERO) < 0) {
            taxAfterRebate = BigDecimal.ZERO;
        }

        return new RebateResult(rebateAmount, rule.getSection(), taxAfterRebate);
    }

    /**
     * Represents the result of rebate calculation.
     */
    public static class RebateResult {
        private final BigDecimal rebateAmount;
        private final String rebateSection;
        private final BigDecimal taxAfterRebate;

        public RebateResult(BigDecimal rebateAmount, String rebateSection, BigDecimal taxAfterRebate) {
            this.rebateAmount = rebateAmount != null ? rebateAmount : BigDecimal.ZERO;
            this.rebateSection = rebateSection != null ? rebateSection : REBATE_SECTION;
            this.taxAfterRebate = taxAfterRebate != null ? taxAfterRebate : BigDecimal.ZERO;
        }

        public BigDecimal getRebateAmount() {
            return rebateAmount;
        }

        public String getRebateSection() {
            return rebateSection;
        }

        public BigDecimal getTaxAfterRebate() {
            return taxAfterRebate;
        }

        public boolean isRebateApplied() {
            return rebateAmount.compareTo(BigDecimal.ZERO) > 0;
        }

        @Override
        public String toString() {
            return String.format("RebateResult{section=%s, rebate=%s, taxAfterRebate=%s}",
                rebateSection, rebateAmount, taxAfterRebate);
        }
    }
}
