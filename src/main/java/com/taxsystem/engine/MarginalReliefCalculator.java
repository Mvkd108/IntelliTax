package com.taxsystem.engine;

import com.taxsystem.rules.SurchargeRule;

import java.math.BigDecimal;
import java.math.RoundingMode;

/**
 * Calculates marginal relief to prevent excessive tax burden at surcharge thresholds.
 * 
 * Marginal Relief Formula:
 * Marginal Relief = Tax with surcharge - (Tax at threshold + Income above threshold)
 * 
 * This ensures that the increase in tax due to surcharge does not exceed 
 * the actual increase in income beyond the threshold.
 */
public class MarginalReliefCalculator {

    private static final int DECIMAL_SCALE = 2;
    private static final RoundingMode ROUNDING_MODE = RoundingMode.HALF_UP;

    // Standard surcharge thresholds in India (in Lakhs)
    private static final BigDecimal[] STANDARD_THRESHOLDS = {
        new BigDecimal("5000000"),  // 50 Lakhs
        new BigDecimal("10000000"), // 1 Crore
        new BigDecimal("20000000"), // 2 Crores
        new BigDecimal("50000000")  // 5 Crores
    };

    /**
     * Calculates marginal relief if applicable.
     * 
     * @param taxWithSurcharge Tax amount including surcharge
     * @param taxableIncome Current taxable income
     * @param rule SurchargeRule containing threshold information
     * @return Marginal relief amount (zero if not applicable)
     */
    public BigDecimal calculateMarginalRelief(BigDecimal taxWithSurcharge,
                                             BigDecimal taxableIncome,
                                             SurchargeRule rule) {
        
        if (taxWithSurcharge == null || taxableIncome == null || rule == null) {
            return BigDecimal.ZERO;
        }

        // Check if we should apply relief
        if (!shouldApplyRelief(taxableIncome, rule)) {
            return BigDecimal.ZERO;
        }

        // Find the applicable threshold
        BigDecimal applicableThreshold = findApplicableThreshold(taxableIncome, rule);
        if (applicableThreshold == null) {
            return BigDecimal.ZERO;
        }

        // Calculate income above threshold
        BigDecimal incomeAboveThreshold = taxableIncome.subtract(applicableThreshold);
        
        // Calculate what tax would be at threshold (without surcharge)
        // This requires recalculating tax at the threshold income
        BigDecimal taxAtThreshold = rule.calculateTaxAtThreshold(applicableThreshold);
        
        // Calculate marginal relief
        // Relief = Tax with surcharge - (Tax at threshold + Income above threshold)
        BigDecimal expectedTaxAtCurrentIncome = taxAtThreshold.add(incomeAboveThreshold);
        BigDecimal marginalRelief = taxWithSurcharge.subtract(expectedTaxAtCurrentIncome);

        // Marginal relief cannot be negative
        if (marginalRelief.compareTo(BigDecimal.ZERO) < 0) {
            marginalRelief = BigDecimal.ZERO;
        }

        return marginalRelief.setScale(DECIMAL_SCALE, ROUNDING_MODE);
    }

    /**
     * Alternative method with explicit threshold values.
     * Used when threshold tax is pre-calculated.
     * 
     * @param taxWithSurcharge Tax amount including surcharge
     * @param taxableIncome Current taxable income
     * @param thresholdIncome The surcharge threshold crossed
     * @param taxAtThreshold Tax amount at the threshold income
     * @return Marginal relief amount
     */
    public BigDecimal calculateMarginalRelief(BigDecimal taxWithSurcharge,
                                             BigDecimal taxableIncome,
                                             BigDecimal thresholdIncome,
                                             BigDecimal taxAtThreshold) {
        
        if (taxWithSurcharge == null || taxableIncome == null || 
            thresholdIncome == null || taxAtThreshold == null) {
            return BigDecimal.ZERO;
        }

        // Calculate income above threshold
        BigDecimal incomeAboveThreshold = taxableIncome.subtract(thresholdIncome);
        
        if (incomeAboveThreshold.compareTo(BigDecimal.ZERO) <= 0) {
            return BigDecimal.ZERO;
        }

        // Calculate marginal relief
        // Relief = Tax with surcharge - (Tax at threshold + Income above threshold)
        BigDecimal expectedTaxAtCurrentIncome = taxAtThreshold.add(incomeAboveThreshold);
        BigDecimal marginalRelief = taxWithSurcharge.subtract(expectedTaxAtCurrentIncome);

        // Marginal relief cannot be negative
        if (marginalRelief.compareTo(BigDecimal.ZERO) < 0) {
            marginalRelief = BigDecimal.ZERO;
        }

        return marginalRelief.setScale(DECIMAL_SCALE, ROUNDING_MODE);
    }

    /**
     * Determines if marginal relief should be applied based on income and thresholds.
     * 
     * @param taxableIncome Current taxable income
     * @param rule SurchargeRule containing threshold information
     * @return true if marginal relief should be considered
     */
    public boolean shouldApplyRelief(BigDecimal taxableIncome, SurchargeRule rule) {
        if (taxableIncome == null || rule == null) {
            return false;
        }

        // Check against each surcharge threshold
        BigDecimal[] thresholds = rule.getThresholds();
        if (thresholds == null) {
            thresholds = STANDARD_THRESHOLDS;
        }

        for (BigDecimal threshold : thresholds) {
            if (taxableIncome.compareTo(threshold) > 0) {
                // Income is above a threshold - marginal relief may apply
                // Check if it's reasonably close to the threshold
                BigDecimal excess = taxableIncome.subtract(threshold);
                // Marginal relief typically applies within a certain range
                // The relief is most significant near the threshold
                if (excess.compareTo(new BigDecimal("1000000")) < 0) { // Within 10L of threshold
                    return true;
                }
            }
        }

        return false;
    }

    /**
     * Checks against standard surcharge thresholds: 50L, 1Cr, 2Cr, 5Cr
     * 
     * @param taxableIncome Current taxable income
     * @return true if income crosses any surcharge threshold
     */
    public boolean shouldApplyRelief(BigDecimal taxableIncome) {
        return shouldApplyRelief(taxableIncome, STANDARD_THRESHOLDS);
    }

    /**
     * Checks against specified thresholds.
     * 
     * @param taxableIncome Current taxable income
     * @param thresholds Array of surcharge thresholds
     * @return true if income crosses any threshold
     */
    public boolean shouldApplyRelief(BigDecimal taxableIncome, BigDecimal[] thresholds) {
        if (taxableIncome == null || thresholds == null) {
            return false;
        }

        for (BigDecimal threshold : thresholds) {
            if (threshold != null && taxableIncome.compareTo(threshold) > 0) {
                return true;
            }
        }

        return false;
    }

    /**
     * Finds the applicable threshold for marginal relief calculation.
     */
    private BigDecimal findApplicableThreshold(BigDecimal taxableIncome, SurchargeRule rule) {
        BigDecimal[] thresholds = rule.getThresholds();
        if (thresholds == null) {
            thresholds = STANDARD_THRESHOLDS;
        }

        BigDecimal applicableThreshold = null;
        
        for (BigDecimal threshold : thresholds) {
            if (threshold != null && taxableIncome.compareTo(threshold) > 0) {
                applicableThreshold = threshold;
            }
        }

        return applicableThreshold;
    }

    /**
     * Gets the standard surcharge thresholds used in India.
     * 
     * @return Array of threshold values in absolute numbers
     */
    public static BigDecimal[] getStandardThresholds() {
        return STANDARD_THRESHOLDS.clone();
    }

    /**
     * Calculates the maximum possible marginal relief at a given threshold.
     * This helps in understanding the worst-case impact of crossing a threshold.
     * 
     * @param thresholdIncome The threshold value
     * @param taxRateAtThreshold Tax rate just at/above threshold
     * @param taxRateBelowThreshold Tax rate just below threshold
     * @return Maximum possible marginal relief at this threshold
     */
    public BigDecimal calculateMaxMarginalRelief(BigDecimal thresholdIncome,
                                                BigDecimal taxRateAtThreshold,
                                                BigDecimal taxRateBelowThreshold) {
        
        if (thresholdIncome == null || taxRateAtThreshold == null || taxRateBelowThreshold == null) {
            return BigDecimal.ZERO;
        }

        // This is a simplified calculation
        // At the threshold point, the tax jump equals:
        // Tax at threshold * (surcharge_rate - 0)
        
        // For exact calculation, we'd need the actual tax computation
        // This is an approximation for analysis purposes
        
        return BigDecimal.ZERO; // Placeholder - actual calculation needs full tax engine
    }
}
