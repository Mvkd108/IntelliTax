/*
 * Copyright (c) 2026 Intelligent Tax Decision System
 * Licensed under the MIT License
 */
package com.taxsystem.model;

import java.util.List;
import java.util.Collections;
import java.util.Objects;

/**
 * Represents a comprehensive risk assessment for a taxpayer.
 * Evaluates potential compliance risks based on deduction patterns,
 * verification status, and income characteristics.
 *
 * <p>Risk factors considered:
 * <ul>
 *   <li>Deduction to income ratio</li>
 *   <li>Unverified deduction claims</li>
 *   <li>Income pattern anomalies</li>
 *   <li>Historical compliance behavior</li>
 * </ul></p>
 *
 * @author Intelligent Tax Decision System
 * @version 1.0.0
 * @since 2026-04-21
 */
public final class RiskAssessment {

    private final String taxPayerId;
    private final RiskLevel overallRiskLevel;
    private final int riskScore;
    private final double deductionToIncomeRatio;
    private final List<DeductionClaim> unverifiedDeductions;
    private final List<String> riskFactors;
    private final List<String> mitigationSuggestions;

    /**
     * Creates a new RiskAssessment using the builder pattern.
     *
     * @param builder the builder containing all field values
     */
    private RiskAssessment(Builder builder) {
        this.taxPayerId = Validations.requireNonBlank(builder.taxPayerId, "taxPayerId");
        this.overallRiskLevel = Validations.requireNonNull(builder.overallRiskLevel, "overallRiskLevel");
        this.riskScore = Validations.requireValidScore(builder.riskScore, "riskScore");
        this.deductionToIncomeRatio = Validations.requireInRange(
            builder.deductionToIncomeRatio, 0.0, 1.0, "deductionToIncomeRatio"
        );

        this.unverifiedDeductions = builder.unverifiedDeductions != null
            ? List.copyOf(builder.unverifiedDeductions)
            : List.of();

        this.riskFactors = builder.riskFactors != null
            ? List.copyOf(builder.riskFactors)
            : List.of();

        this.mitigationSuggestions = builder.mitigationSuggestions != null
            ? List.copyOf(builder.mitigationSuggestions)
            : List.of();

        // Validate consistency between risk score and level
        validateRiskConsistency();
    }

    private void validateRiskConsistency() {
        RiskLevel expectedLevel;
        if (riskScore <= 33) {
            expectedLevel = RiskLevel.LOW;
        } else if (riskScore <= 66) {
            expectedLevel = RiskLevel.MEDIUM;
        } else {
            expectedLevel = RiskLevel.HIGH;
        }

        // Allow some flexibility - level can be one step higher than score indicates
        if (overallRiskLevel.ordinal() > expectedLevel.ordinal() + 1) {
            throw new IllegalArgumentException(
                String.format("Risk level %s is inconsistent with score %d (expected: %s or lower)",
                    overallRiskLevel, riskScore, expectedLevel)
            );
        }
    }

    /**
     * Returns the taxpayer ID.
     *
     * @return taxpayer ID
     */
    public String getTaxPayerId() {
        return taxPayerId;
    }

    /**
     * Returns the overall risk level.
     *
     * @return risk level
     */
    public RiskLevel getOverallRiskLevel() {
        return overallRiskLevel;
    }

    /**
     * Returns the risk score (0-100).
     *
     * @return risk score
     */
    public int getRiskScore() {
        return riskScore;
    }

    /**
     * Returns the deduction to income ratio.
     *
     * @return ratio as decimal (0.0-1.0)
     */
    public double getDeductionToIncomeRatio() {
        return deductionToIncomeRatio;
    }

    /**
     * Returns an unmodifiable list of unverified deductions.
     *
     * @return list of unverified claims
     */
    public List<DeductionClaim> getUnverifiedDeductions() {
        return unverifiedDeductions;
    }

    /**
     * Returns an unmodifiable list of identified risk factors.
     *
     * @return list of risk factor explanations
     */
    public List<String> getRiskFactors() {
        return riskFactors;
    }

    /**
     * Returns an unmodifiable list of mitigation suggestions.
     *
     * @return list of suggested actions
     */
    public List<String> getMitigationSuggestions() {
        return mitigationSuggestions;
    }

    /**
     * Returns the number of unverified deductions.
     *
     * @return unverified count
     */
    public int getUnverifiedDeductionCount() {
        return unverifiedDeductions.size();
    }

    /**
     * Returns the overall severity (alias for engine compatibility).
     *
     * @return severity level
     */
    public String getOverallSeverity() {
        return overallRiskLevel.name();
    }

    /**
     * Returns the overall score (alias for engine compatibility).
     *
     * @return risk score
     */
    public int getOverallScore() {
        return riskScore;
    }

    /**
     * Returns a summary of the risk assessment (alias for engine compatibility).
     *
     * @return summary
     */
    public String getSummary() {
        return "Risk Score: " + riskScore + "/100 (" + overallRiskLevel + ")";
    }

    /**
     * Returns an advisory message (alias for engine compatibility).
     *
     * @return advisory message
     */
    public String getAdvisoryMessage() {
        return mitigationSuggestions.isEmpty() ? 
            "No specific risks identified. Continue maintaining good documentation." :
            String.join(" ", mitigationSuggestions);
    }

    /**
     * Checks if there are high or critical risks (alias for engine compatibility).
     *
     * @return true if high or critical risks exist
     */
    public boolean hasHighOrCriticalRisks() {
        return overallRiskLevel == RiskLevel.HIGH || overallRiskLevel == RiskLevel.CRITICAL;
    }

    /**
     * Returns the total amount of unverified deductions.
     *
     * @return unverified amount
     */
    public double getTotalUnverifiedAmount() {
        return unverifiedDeductions.stream()
            .mapToDouble(DeductionClaim::getClaimedAmount)
            .sum();
    }

    /**
     * Checks if this is a high-risk assessment.
     *
     * @return true if risk level is HIGH
     */
    public boolean isHighRisk() {
        return overallRiskLevel == RiskLevel.HIGH;
    }

    /**
     * Checks if this is a low-risk assessment.
     *
     * @return true if risk level is LOW
     */
    public boolean isLowRisk() {
        return overallRiskLevel == RiskLevel.LOW;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof RiskAssessment that)) return false;
        return Objects.equals(taxPayerId, that.taxPayerId);
    }

    @Override
    public int hashCode() {
        return Objects.hash(taxPayerId);
    }

    @Override
    public String toString() {
        return String.format(
            "RiskAssessment{taxpayerId='%s', level=%s, score=%d, " +
            "deductionRatio=%.2f, unverifiedDeductions=%d}",
            taxPayerId, overallRiskLevel, riskScore,
            deductionToIncomeRatio, unverifiedDeductions.size()
        );
    }

    /**
     * Builder for creating RiskAssessment instances.
     */
    public static class Builder {
        private String taxPayerId;
        private RiskLevel overallRiskLevel;
        private int riskScore;
        private double deductionToIncomeRatio;
        private List<DeductionClaim> unverifiedDeductions;
        private List<String> riskFactors;
        private List<String> mitigationSuggestions;

        public Builder taxPayerId(String id) {
            this.taxPayerId = id;
            return this;
        }

        public Builder overallRiskLevel(RiskLevel level) {
            this.overallRiskLevel = level;
            return this;
        }

        public Builder riskScore(int score) {
            this.riskScore = score;
            return this;
        }

        public Builder deductionToIncomeRatio(double ratio) {
            this.deductionToIncomeRatio = ratio;
            return this;
        }

        public Builder unverifiedDeductions(List<DeductionClaim> deductions) {
            this.unverifiedDeductions = deductions;
            return this;
        }

        public Builder riskFactors(List<String> factors) {
            this.riskFactors = factors;
            return this;
        }

        public Builder mitigationSuggestions(List<String> suggestions) {
            this.mitigationSuggestions = suggestions;
            return this;
        }

        /**
         * Backward-compatible alias for older decision engine code.
         */
        public Builder summary(String summary) {
            if (summary == null || summary.isBlank()) {
                return this;
            }
            this.riskFactors = List.of(summary);
            return this;
        }

        public Builder overallSeverity(RiskLevel level) {
            this.overallRiskLevel = level;
            return this;
        }

        public RiskAssessment build() {
            return new RiskAssessment(this);
        }
    }
}
