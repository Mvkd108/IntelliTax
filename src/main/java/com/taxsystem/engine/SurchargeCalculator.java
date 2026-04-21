package com.taxsystem.engine;

import com.taxsystem.rules.SurchargeRule;

import java.math.BigDecimal;
import java.math.RoundingMode;

/**
 * Calculates surcharge based on income thresholds.
 * Surcharge applies at different rates for different income levels.
 */
public class SurchargeCalculator {

    private static final int DECIMAL_SCALE = 2;
    private static final RoundingMode ROUNDING_MODE = RoundingMode.HALF_UP;

    /**
     * Calculates surcharge based on taxable income and applicable thresholds.
     * 
     * Surcharge Rates (Standard for FY 2024-25):
     * - 50L to 1Cr: 10%
     * - 1Cr to 2Cr: 15%
     * - 2Cr to 5Cr: 25%
     * - Above 5Cr: 37%
     * 
     * New Regime has different rates (capped at 25% for income above 5Cr).
     * 
     * @param taxAfterRebate Tax amount after rebate application
     * @param taxableIncome Taxable income
     * @param rule SurchargeRule from RulesProvider
     * @return SurchargeResult containing surcharge details
     */
    public SurchargeResult calculateSurcharge(BigDecimal taxAfterRebate,
                                              BigDecimal taxableIncome,
                                              SurchargeRule rule) {
        
        // Validate inputs
        if (taxAfterRebate == null) {
            taxAfterRebate = BigDecimal.ZERO;
        }
        if (taxableIncome == null) {
            taxableIncome = BigDecimal.ZERO;
        }
        if (rule == null) {
            throw new IllegalArgumentException("SurchargeRule cannot be null");
        }

        // Find applicable surcharge rate
        BigDecimal surchargeRate = rule.getSurchargeRateForIncome(taxableIncome);
        
        // Calculate surcharge amount
        BigDecimal surchargeAmount = taxAfterRebate.multiply(surchargeRate)
            .setScale(DECIMAL_SCALE, ROUNDING_MODE);

        BigDecimal taxAfterSurcharge = taxAfterRebate.add(surchargeAmount)
            .setScale(DECIMAL_SCALE, ROUNDING_MODE);

        return new SurchargeResult(surchargeAmount, surchargeRate, taxAfterSurcharge);
    }

    /**
     * Represents the result of surcharge calculation.
     */
    public static class SurchargeResult {
        private final BigDecimal surchargeAmount;
        private final BigDecimal surchargeRate;
        private final BigDecimal taxAfterSurcharge;

        public SurchargeResult(BigDecimal surchargeAmount, 
                              BigDecimal surchargeRate, 
                              BigDecimal taxAfterSurcharge) {
            this.surchargeAmount = surchargeAmount != null ? surchargeAmount : BigDecimal.ZERO;
            this.surchargeRate = surchargeRate != null ? surchargeRate : BigDecimal.ZERO;
            this.taxAfterSurcharge = taxAfterSurcharge != null ? taxAfterSurcharge : BigDecimal.ZERO;
        }

        public BigDecimal getSurchargeAmount() {
            return surchargeAmount;
        }

        public BigDecimal getSurchargeRate() {
            return surchargeRate;
        }

        public BigDecimal getTaxAfterSurcharge() {
            return taxAfterSurcharge;
        }

        public boolean isSurchargeApplied() {
            return surchargeAmount.compareTo(BigDecimal.ZERO) > 0;
        }

        public String getSurchargeDescription() {
            int ratePercent = surchargeRate.multiply(new BigDecimal("100")).intValue();
            if (ratePercent == 0) {
                return "No surcharge applicable";
            }
            return String.format("Surcharge @ %d%%", ratePercent);
        }

        @Override
        public String toString() {
            return String.format("SurchargeResult{rate=%s%%, amount=%s, taxAfter=%s}",
                surchargeRate.multiply(new BigDecimal("100")), 
                surchargeAmount, 
                taxAfterSurcharge);
        }
    }
}
