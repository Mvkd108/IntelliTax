package com.taxsystem.engine;

import com.taxsystem.rules.CessRule;

import java.math.BigDecimal;
import java.math.RoundingMode;

/**
 * Calculates Health and Education Cess.
 * Cess is applied on tax after surcharge.
 */
public class CessCalculator {

    private static final int DECIMAL_SCALE = 2;
    private static final RoundingMode ROUNDING_MODE = RoundingMode.HALF_UP;

    /**
     * Calculates cess on the tax amount.
     * 
     * Standard Cess Rate: 4% (Health Cess 1% + Education Cess 3%)
     * Applies to: Tax + Surcharge (after marginal relief)
     * 
     * Formula:
     * Cess = (Tax after surcharge - Marginal Relief) × Cess Rate
     * Final Tax = (Tax after surcharge - Marginal Relief) + Cess
     * 
     * @param taxAfterSurcharge Tax amount after surcharge application
     * @param rule CessRule from RulesProvider
     * @return CessResult containing cess calculation details
     */
    public CessResult calculateCess(BigDecimal taxAfterSurcharge, CessRule rule) {
        
        // Validate inputs
        if (taxAfterSurcharge == null) {
            taxAfterSurcharge = BigDecimal.ZERO;
        }
        if (rule == null) {
            throw new IllegalArgumentException("CessRule cannot be null");
        }

        // Ensure tax is not negative
        if (taxAfterSurcharge.compareTo(BigDecimal.ZERO) < 0) {
            taxAfterSurcharge = BigDecimal.ZERO;
        }

        // Get cess rate from rule
        BigDecimal cessRate = rule.getCessRate();
        
        // Calculate cess amount
        BigDecimal cessAmount = taxAfterSurcharge.multiply(cessRate)
            .setScale(DECIMAL_SCALE, ROUNDING_MODE);

        // Calculate final tax payable
        BigDecimal finalTaxPayable = taxAfterSurcharge.add(cessAmount)
            .setScale(DECIMAL_SCALE, ROUNDING_MODE);

        return new CessResult(cessAmount, cessRate, finalTaxPayable);
    }

    /**
     * Calculates cess with detailed breakdown of components.
     * 
     * @param taxAfterSurcharge Tax amount after surcharge
     * @param rule CessRule from RulesProvider
     * @param includeBreakdown Whether to include detailed component breakdown
     * @return CessResult with optional detailed breakdown
     */
    public CessResult calculateCessWithBreakdown(BigDecimal taxAfterSurcharge, 
                                                CessRule rule, 
                                                boolean includeBreakdown) {
        
        CessResult result = calculateCess(taxAfterSurcharge, rule);
        
        if (includeBreakdown && rule.hasComponentBreakdown()) {
            // If the rule provides individual component rates
            // We could calculate each separately
            // This is useful for detailed tax statements
        }

        return result;
    }

    /**
     * Represents the result of cess calculation.
     */
    public static class CessResult {
        private final BigDecimal cessAmount;
        private final BigDecimal cessRate;
        private final BigDecimal finalTaxPayable;

        public CessResult(BigDecimal cessAmount, 
                         BigDecimal cessRate, 
                         BigDecimal finalTaxPayable) {
            this.cessAmount = cessAmount != null ? cessAmount : BigDecimal.ZERO;
            this.cessRate = cessRate != null ? cessRate : BigDecimal.ZERO;
            this.finalTaxPayable = finalTaxPayable != null ? finalTaxPayable : BigDecimal.ZERO;
        }

        public BigDecimal getCessAmount() {
            return cessAmount;
        }

        public BigDecimal getCessRate() {
            return cessRate;
        }

        public BigDecimal getFinalTaxPayable() {
            return finalTaxPayable;
        }

        /**
         * Gets the health cess portion (typically 1% of 4%).
         */
        public BigDecimal getHealthCessAmount() {
            // Health cess is 1% out of total 4%
            return cessAmount.multiply(new BigDecimal("0.25"))
                .setScale(DECIMAL_SCALE, ROUNDING_MODE);
        }

        /**
         * Gets the education cess portion (typically 3% of 4%).
         */
        public BigDecimal getEducationCessAmount() {
            // Education cess is 3% out of total 4%
            return cessAmount.multiply(new BigDecimal("0.75"))
                .setScale(DECIMAL_SCALE, ROUNDING_MODE);
        }

        public boolean isCessApplied() {
            return cessAmount.compareTo(BigDecimal.ZERO) > 0;
        }

        public String getCessDescription() {
            int ratePercent = cessRate.multiply(new BigDecimal("100")).intValue();
            return String.format("Health & Education Cess @ %d%%", ratePercent);
        }

        @Override
        public String toString() {
            return String.format("CessResult{rate=%s%%, cess=%s, finalTax=%s}",
                cessRate.multiply(new BigDecimal("100")), 
                cessAmount, 
                finalTaxPayable);
        }
    }
}
