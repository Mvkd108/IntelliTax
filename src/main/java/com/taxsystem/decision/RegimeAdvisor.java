package com.taxsystem.decision;

import com.taxsystem.model.*;
import com.taxsystem.rules.Regime;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.List;

/**
 * Advises on the optimal tax regime based on comprehensive analysis.
 * Considers tax savings, income stability, and complexity factors.
 */
public class RegimeAdvisor {

    private static final int DECIMAL_SCALE = 2;
    private static final RoundingMode ROUNDING_MODE = RoundingMode.HALF_UP;
    private static final BigDecimal MINIMUM_SIGNIFICANT_SAVINGS = new BigDecimal("5000");
    private static final double SAVINGS_PERCENTAGE_THRESHOLD = 5.0;
    private static final double STABILITY_THRESHOLD = 0.30;

    /**
     * Generates regime advice based on complete analysis.
     */
    public RegimeAdvice advise(NormalizedTaxProfile profile,
                               TaxComputationResult oldResult,
                               TaxComputationResult newResult,
                               RiskAssessment riskAssessment,
                               ProbabilityAssessment probabilityAssessment) {

        double oldTax = oldResult.getTotalTaxPayable();
        double newTax = newResult.getTotalTaxPayable();
        double difference = oldTax - newTax;

        Regime recommendedRegime;
        BigDecimal savings;
        String primaryReason;
        List<String> supportingReasons = new ArrayList<>();
        List<String> caveats = new ArrayList<>();

        // Basic tax comparison
        if (difference > 0) {
            recommendedRegime = Regime.OLD;
            savings = BigDecimal.valueOf(difference);
            primaryReason = "Old Regime results in lower tax liability";
        } else if (difference < 0) {
            recommendedRegime = Regime.NEW;
            savings = BigDecimal.valueOf(-difference);
            primaryReason = "New Regime results in lower tax liability";
        } else {
            // Equal tax - use secondary factors
            recommendedRegime = determineTieBreaker(profile, probabilityAssessment, riskAssessment);
            savings = BigDecimal.ZERO;
            primaryReason = "Both regimes have equal tax liability - simplicity factor applied";
        }

        // Apply simplicity override if savings are minimal
        if (shouldPreferSimplicity(savings.doubleValue(), oldTax)) {
            recommendedRegime = Regime.NEW;
            primaryReason = "New Regime recommended for simplicity - tax savings difference is minimal (< 5%)";
            caveats.add("Switching to New Regime for simplicity may result in slightly higher tax");
        }
        
        // Add supporting reasons
        addSupportingReasons(supportingReasons, recommendedRegime, profile, 
            probabilityAssessment, riskAssessment, savings);
        
        // Add caveats
        addCaveats(caveats, recommendedRegime, profile, riskAssessment, savings);
        
        return new RegimeAdvice(recommendedRegime, savings, primaryReason,
            supportingReasons, caveats);
    }

    private Regime determineTieBreaker(NormalizedTaxProfile profile,
                                        ProbabilityAssessment probabilityAssessment,
                                        RiskAssessment riskAssessment) {
        // Default to New Regime for simplicity when taxes are equal

        // Unless there are high deductions that might be optimized
        if (profile.getDeductions() > 200000) {
            return Regime.OLD;
        }

        // Or if income is unstable (new regime is simpler)
        if (probabilityAssessment != null &&
            probabilityAssessment.getCoefficientOfVariation() > STABILITY_THRESHOLD) {
            return Regime.NEW;
        }

        return Regime.NEW;
    }

    private boolean shouldPreferSimplicity(double savings, double baseTax) {
        if (baseTax <= 0) {
            return false;
        }

        // Check if savings is below percentage threshold
        double savingsPercent = (savings * 100.0) / baseTax;

        // If savings < 5% and absolute savings < 5000, prefer simplicity
        return savingsPercent < SAVINGS_PERCENTAGE_THRESHOLD &&
               savings < MINIMUM_SIGNIFICANT_SAVINGS.doubleValue();
    }

    private void addSupportingReasons(List<String> reasons, Regime recommended,
                                      NormalizedTaxProfile profile,
                                      ProbabilityAssessment probabilityAssessment,
                                      RiskAssessment riskAssessment,
                                      BigDecimal savings) {
        
        if (recommended == Regime.OLD) {
            reasons.add(String.format("Tax savings of ₹%,.2f achievable through claimed deductions", savings));

            if (profile.getDeductions() > 150000) {
                reasons.add("Significant deductions (₹" + profile.getDeductions() + ") support Old Regime choice");
            }

            if (probabilityAssessment != null &&
                probabilityAssessment.getStabilityScore() > 70) {
                reasons.add("Stable income pattern supports planned deduction strategy");
            }
        } else {
            reasons.add("Lower tax rates in New Regime provide immediate benefit");
            reasons.add("Simplified compliance - no deduction documentation required");

            if (probabilityAssessment != null &&
                probabilityAssessment.getCoefficientOfVariation() > 0.25) {
                reasons.add("Variable income pattern - New Regime provides predictability");
            }

            if (profile.getDeductions() < 100000) {
                reasons.add("Limited deductions make New Regime more attractive");
            }
        }
        
        // Add risk-based reason
        if (riskAssessment != null && riskAssessment.getOverallSeverity() != null) {
            String severity = riskAssessment.getOverallSeverity();
            if ("HIGH".equals(severity) || "CRITICAL".equals(severity)) {
                reasons.add("New Regime reduces documentation risk given current risk profile");
            }
        }
    }

    private void addCaveats(List<String> caveats, Regime recommended,
                            NormalizedTaxProfile profile,
                            RiskAssessment riskAssessment,
                            BigDecimal savings) {
        
        if (recommended == Regime.OLD) {
            caveats.add("Ensure all deduction proofs are available for verification");
            caveats.add("Old Regime requires Form 10-IEA if switching from New Regime");

            if (profile.getDeductions() < 50000) {
                caveats.add("With limited deductions, consider reviewing New Regime option");
            }
        } else {
            caveats.add("Most deductions (80C, 80D, HRA, etc.) are NOT available in New Regime");
            caveats.add("Once opted, Form 10-IEA required to switch back to Old Regime");

            if (savings.doubleValue() == 0) {
                caveats.add("Both regimes result in equal tax - New Regime chosen for simplicity");
            }
        }

        // General caveats
        if (riskAssessment != null && riskAssessment.hasHighOrCriticalRisks()) {
            caveats.add("High risk factors present - consider professional tax consultation");
        }
    }

    /**
     * Backward-compatible nested alias for older call sites.
     */
    public static class RegimeAdvice extends com.taxsystem.decision.RegimeAdvice {
        public RegimeAdvice(Regime recommendedRegime,
                            BigDecimal savings,
                            String primaryReason,
                            List<String> supportingReasons,
                            List<String> caveats) {
            super(recommendedRegime, savings, primaryReason, supportingReasons, caveats);
        }
    }

}
