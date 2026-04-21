/*
 * Copyright (c) 2026 Intelligent Tax Decision System
 * Licensed under the MIT License
 */
package com.taxsystem.service;

import com.taxsystem.model.DeductionClaim;
import com.taxsystem.model.DeductionSuggestion;
import com.taxsystem.model.FinalRecommendation;
import com.taxsystem.model.NormalizedTaxProfile;
import com.taxsystem.model.ProbabilityAssessment;
import com.taxsystem.model.RiskAssessment;
import com.taxsystem.model.TaxComputationResult;
import com.taxsystem.model.Taxpayer;
import com.taxsystem.rules.Regime;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

/**
 * Immutable result object containing comprehensive tax analysis for a taxpayer.
 * This is the primary return type from the TaxDecisionService, encapsulating
 * all computation results, assessments, and recommendations.
 *
 * <p>All fields are final and set at construction time. Collections are
 * wrapped in unmodifiable views to ensure immutability.</p>
 *
 * <p>The result includes:
 * <ul>
 *   <li>Final regime recommendation</li>
 *   <li>Tax computation results for both regimes</li>
 *   <li>Probability and risk assessments</li>
 *   <li>Optimization suggestions</li>
 *   <li>Analysis metadata (timestamp, version)</li>
 * </ul></p>
 *
 * @author Intelligent Tax Decision System
 * @version 1.0.0
 * @since 2026-04-21
 * @see TaxDecisionService
 * @see FinalRecommendation
 */
public final class TaxAnalysisResult {

    private final FinalRecommendation recommendation;
    private final TaxComputationResult oldRegimeResult;
    private final TaxComputationResult newRegimeResult;
    private final ProbabilityAssessment probabilityAssessment;
    private final RiskAssessment riskAssessment;
    private final List<DeductionSuggestion> optimizationSuggestions;
    private final LocalDateTime analysisTimestamp;
    private final String systemVersion;

    /**
     * System version identifier for tracking analysis generation.
     */
    public static final String CURRENT_SYSTEM_VERSION = "1.0.0-2026";

    /**
     * Creates a new TaxAnalysisResult using the builder pattern.
     *
     * @param builder the builder containing all field values
     * @throws IllegalArgumentException if any required field is invalid
     */
    private TaxAnalysisResult(Builder builder) {
        this.recommendation = Objects.requireNonNull(builder.recommendation, 
            "FinalRecommendation cannot be null");
        this.oldRegimeResult = Objects.requireNonNull(builder.oldRegimeResult, 
            "Old regime result cannot be null");
        this.newRegimeResult = Objects.requireNonNull(builder.newRegimeResult, 
            "New regime result cannot be null");
        this.probabilityAssessment = builder.probabilityAssessment;
        this.riskAssessment = builder.riskAssessment;
        
        // Create defensive copy of suggestions list
        this.optimizationSuggestions = builder.optimizationSuggestions != null
            ? Collections.unmodifiableList(List.copyOf(builder.optimizationSuggestions))
            : Collections.emptyList();
        
        this.analysisTimestamp = builder.analysisTimestamp != null
            ? builder.analysisTimestamp
            : LocalDateTime.now();
        
        this.systemVersion = builder.systemVersion != null && !builder.systemVersion.isBlank()
            ? builder.systemVersion
            : CURRENT_SYSTEM_VERSION;

        // Validate consistency between results and recommendation
        validateConsistency();
    }

    private void validateConsistency() {
        // Verify that recommendation regime matches the provided results
        Regime recommendedRegime = recommendation.getRecommendedRegime();
        
        // Verify tax amounts in recommendation match computation results
        double expectedOldTax = oldRegimeResult.getFinalTaxPayable();
        double expectedNewTax = newRegimeResult.getFinalTaxPayable();
        
        double recommendedOldTax = recommendation.getOldRegimeTax();
        double recommendedNewTax = recommendation.getNewRegimeTax();
        
        // Allow small floating point tolerance
        if (Math.abs(expectedOldTax - recommendedOldTax) > 0.01) {
            throw new IllegalArgumentException(
                String.format("Old regime tax mismatch: computed=%.2f, recommendation=%.2f",
                    expectedOldTax, recommendedOldTax)
            );
        }
        
        if (Math.abs(expectedNewTax - recommendedNewTax) > 0.01) {
            throw new IllegalArgumentException(
                String.format("New regime tax mismatch: computed=%.2f, recommendation=%.2f",
                    expectedNewTax, recommendedNewTax)
            );
        }
    }

    /**
     * Returns the final recommendation containing the advised regime
     * and comprehensive analysis explanation.
     *
     * @return the final recommendation (never null)
     */
    public FinalRecommendation getRecommendation() {
        return recommendation;
    }

    /**
     * Returns the tax computation result for the Old Regime.
     *
     * @return old regime computation result (never null)
     */
    public TaxComputationResult getOldRegimeResult() {
        return oldRegimeResult;
    }

    /**
     * Returns the tax computation result for the New Regime.
     *
     * @return new regime computation result (never null)
     */
    public TaxComputationResult getNewRegimeResult() {
        return newRegimeResult;
    }

    /**
     * Returns the probability assessment for income patterns.
     * May be null if probability analysis was not performed or failed.
     *
     * @return probability assessment, or null
     */
    public ProbabilityAssessment getProbabilityAssessment() {
        return probabilityAssessment;
    }

    /**
     * Returns the risk assessment for the tax profile.
     * May be null if risk analysis was not performed or failed.
     *
     * @return risk assessment, or null
     */
    public RiskAssessment getRiskAssessment() {
        return riskAssessment;
    }

    /**
     * Returns an unmodifiable list of optimization suggestions.
     *
     * @return list of deduction suggestions (never null, may be empty)
     */
    public List<DeductionSuggestion> getOptimizationSuggestions() {
        return optimizationSuggestions;
    }

    /**
     * Returns the timestamp when this analysis was generated.
     *
     * @return analysis timestamp (never null)
     */
    public LocalDateTime getAnalysisTimestamp() {
        return analysisTimestamp;
    }

    /**
     * Returns the system version that generated this analysis.
     *
     * @return system version string (never null)
     */
    public String getSystemVersion() {
        return systemVersion;
    }

    /**
     * Returns the recommended tax regime.
     * Convenience method that delegates to the FinalRecommendation.
     *
     * @return recommended regime
     */
    public Regime getRecommendedRegime() {
        return recommendation.getRecommendedRegime();
    }

    /**
     * Returns the tax amount for the recommended regime.
     * Convenience method combining results and recommendation.
     *
     * @return recommended regime tax amount
     */
    public double getRecommendedRegimeTax() {
        return recommendation.getRecommendedRegimeTax();
    }

    /**
     * Returns the potential savings with the recommended regime.
     * Convenience method delegating to the FinalRecommendation.
     *
     * @return savings amount
     */
    public double getSavingsWithRecommendedRegime() {
        return recommendation.getSavingsWithRecommendedRegime();
    }

    /**
     * Returns the computation result for the recommended regime.
     *
     * @return recommended regime computation result
     */
    public TaxComputationResult getRecommendedRegimeResult() {
        return getRecommendedRegime() == Regime.OLD
            ? oldRegimeResult
            : newRegimeResult;
    }

    /**
     * Checks if there are any high priority optimization suggestions.
     *
     * @return true if at least one HIGH priority suggestion exists
     */
    public boolean hasHighPrioritySuggestions() {
        return optimizationSuggestions.stream()
            .anyMatch(DeductionSuggestion::isHighPriority);
    }

    /**
     * Returns the total potential tax savings from all suggestions.
     *
     * @return sum of potential tax savings
     */
    public double getTotalPotentialSavings() {
        return optimizationSuggestions.stream()
            .mapToDouble(DeductionSuggestion::getPotentialTaxSavings)
            .sum();
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof TaxAnalysisResult that)) return false;
        return Objects.equals(recommendation, that.recommendation) &&
               Objects.equals(analysisTimestamp, that.analysisTimestamp);
    }

    @Override
    public int hashCode() {
        return Objects.hash(recommendation, analysisTimestamp);
    }

    @Override
    public String toString() {
        return String.format(
            "TaxAnalysisResult{recommendedRegime=%s, oldTax=%.2f, newTax=%.2f, " +
            "savings=%.2f, suggestions=%d, timestamp=%s, version=%s}",
            getRecommendedRegime(),
            oldRegimeResult.getFinalTaxPayable(),
            newRegimeResult.getFinalTaxPayable(),
            getSavingsWithRecommendedRegime(),
            optimizationSuggestions.size(),
            analysisTimestamp,
            systemVersion
        );
    }

    /**
     * Builder for creating TaxAnalysisResult instances.
     * Provides a fluent API for constructing immutable result objects.
     */
    public static class Builder {
        private FinalRecommendation recommendation;
        private TaxComputationResult oldRegimeResult;
        private TaxComputationResult newRegimeResult;
        private ProbabilityAssessment probabilityAssessment;
        private RiskAssessment riskAssessment;
        private List<DeductionSuggestion> optimizationSuggestions;
        private LocalDateTime analysisTimestamp;
        private String systemVersion;

        /**
         * Sets the final recommendation.
         *
         * @param recommendation the final recommendation
         * @return this builder
         */
        public Builder recommendation(FinalRecommendation recommendation) {
            this.recommendation = recommendation;
            return this;
        }

        /**
         * Sets the old regime computation result.
         *
         * @param oldRegimeResult the old regime result
         * @return this builder
         */
        public Builder oldRegimeResult(TaxComputationResult oldRegimeResult) {
            this.oldRegimeResult = oldRegimeResult;
            return this;
        }

        /**
         * Sets the new regime computation result.
         *
         * @param newRegimeResult the new regime result
         * @return this builder
         */
        public Builder newRegimeResult(TaxComputationResult newRegimeResult) {
            this.newRegimeResult = newRegimeResult;
            return this;
        }

        /**
         * Sets the probability assessment.
         *
         * @param probabilityAssessment the probability assessment
         * @return this builder
         */
        public Builder probabilityAssessment(ProbabilityAssessment probabilityAssessment) {
            this.probabilityAssessment = probabilityAssessment;
            return this;
        }

        /**
         * Sets the risk assessment.
         *
         * @param riskAssessment the risk assessment
         * @return this builder
         */
        public Builder riskAssessment(RiskAssessment riskAssessment) {
            this.riskAssessment = riskAssessment;
            return this;
        }

        /**
         * Sets the optimization suggestions.
         *
         * @param optimizationSuggestions list of suggestions
         * @return this builder
         */
        public Builder optimizationSuggestions(List<DeductionSuggestion> optimizationSuggestions) {
            this.optimizationSuggestions = optimizationSuggestions;
            return this;
        }

        /**
         * Sets the analysis timestamp.
         * If not set, defaults to current time at build.
         *
         * @param analysisTimestamp the timestamp
         * @return this builder
         */
        public Builder analysisTimestamp(LocalDateTime analysisTimestamp) {
            this.analysisTimestamp = analysisTimestamp;
            return this;
        }

        /**
         * Sets the system version.
         * If not set, defaults to {@link #CURRENT_SYSTEM_VERSION}.
         *
         * @param systemVersion the version string
         * @return this builder
         */
        public Builder systemVersion(String systemVersion) {
            this.systemVersion = systemVersion;
            return this;
        }

        /**
         * Builds and returns the TaxAnalysisResult.
         *
         * @return a new immutable TaxAnalysisResult
         * @throws IllegalArgumentException if any validation fails
         */
        public TaxAnalysisResult build() {
            return new TaxAnalysisResult(this);
        }
    }
}
