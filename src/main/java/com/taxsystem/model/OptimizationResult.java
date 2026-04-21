/*
 * Copyright (c) 2026 Intelligent Tax Decision System
 * Licensed under the MIT License
 */
package com.taxsystem.model;

import java.util.List;
import java.util.Objects;

/**
 * Represents the result of tax optimization analysis for a taxpayer.
 * Contains the optimal regime recommendation, deduction suggestions,
 * and potential savings compared to current approach.
 *
 * <p>The optimization considers:
 * <ul>
 *   <li>Regime selection (Old vs New)</li>
 *   <li>Deduction optimization under Old regime</li>
 *   <li>Cash flow impact of suggested investments</li>
 *   <li>Long-term tax planning opportunities</li>
 * </ul></p>
 *
 * @author Intelligent Tax Decision System
 * @version 1.0.0
 * @since 2026-04-21
 */
public final class OptimizationResult {

    private final String taxPayerId;
    private final TaxRegime optimalRegime;
    private final List<DeductionSuggestion> recommendedDeductions;
    private final double potentialSavingsVsCurrent;
    private final List<String> optimizationNotes;

    // Fields for engine-compatible constructor
    private List<DeductionSuggestion> suggestions;
    private java.math.BigDecimal currentTaxLiability;
    private java.math.BigDecimal optimizedTaxLiability;
    private java.math.BigDecimal potentialTaxSavings;
    private java.math.BigDecimal additionalDeductionsPossible;

    /**
     * Creates a new OptimizationResult using the builder pattern.
     *
     * @param builder the builder containing all field values
     */
    private OptimizationResult(Builder builder) {
        this.taxPayerId = builder.taxPayerId != null ? builder.taxPayerId : "";
        this.optimalRegime = builder.optimalRegime;
        this.recommendedDeductions = builder.recommendedDeductions != null
            ? List.copyOf(builder.recommendedDeductions)
            : List.of();
        this.potentialSavingsVsCurrent = builder.potentialSavingsVsCurrent;
        this.optimizationNotes = builder.optimizationNotes != null
            ? List.copyOf(builder.optimizationNotes)
            : List.of();
        this.suggestions = this.recommendedDeductions;
        this.currentTaxLiability = java.math.BigDecimal.ZERO;
        this.optimizedTaxLiability = java.math.BigDecimal.ZERO;
        this.potentialTaxSavings = java.math.BigDecimal.valueOf(this.potentialSavingsVsCurrent);
        this.additionalDeductionsPossible = java.math.BigDecimal.ZERO;
    }

    /**
     * Engine-compatible constructor for simplified creation.
     *
     * @param suggestions list of deduction suggestions
     * @param currentTax current tax liability
     * @param potentialSavings potential tax savings
     * @param additionalSuggestions additional deduction suggestions
     * @param notes optimization notes
     */
    public OptimizationResult(List<DeductionSuggestion> suggestions,
                              java.math.BigDecimal currentTax,
                              java.math.BigDecimal potentialSavings,
                              List<DeductionSuggestion> additionalSuggestions,
                              String notes) {
        this.taxPayerId = "";
        this.optimalRegime = null;
        this.suggestions = suggestions != null ? suggestions : List.of();
        this.recommendedDeductions = this.suggestions;
        this.currentTaxLiability = currentTax != null ? currentTax : java.math.BigDecimal.ZERO;
        this.potentialTaxSavings = potentialSavings != null ? potentialSavings : java.math.BigDecimal.ZERO;
        this.potentialSavingsVsCurrent = this.potentialTaxSavings.doubleValue();
        this.additionalDeductionsPossible = java.math.BigDecimal.ZERO;
        this.optimizationNotes = notes != null ? List.of(notes) : List.of();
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
     * Returns the optimal tax regime.
     *
     * @return optimal regime
     */
    public TaxRegime getOptimalRegime() {
        return optimalRegime;
    }

    /**
     * Returns an unmodifiable list of recommended deductions.
     *
     * @return list of deduction suggestions
     */
    public List<DeductionSuggestion> getRecommendedDeductions() {
        return recommendedDeductions;
    }

    /**
     * Returns the potential tax savings compared to current approach.
     *
     * @return potential savings amount
     */
    public double getPotentialSavingsVsCurrent() {
        return potentialSavingsVsCurrent;
    }

    /**
     * Returns an unmodifiable list of optimization notes.
     *
     * @return list of explanatory notes
     */
    public List<String> getOptimizationNotes() {
        return optimizationNotes;
    }

    /**
     * Returns suggestions from engine-compatible mode.
     *
     * @return list of deduction suggestions
     */
    public List<DeductionSuggestion> getSuggestions() {
        return suggestions != null ? suggestions : recommendedDeductions;
    }

    /**
     * Alias for getRecommendedDeductions() - returns additional suggestions.
     *
     * @return list of deduction suggestions
     */
    public List<DeductionSuggestion> getAdditionalSuggestions() {
        return getSuggestions();
    }

    /**
     * Sets the suggestions (for engine compatibility).
     *
     * @param suggestions list of suggestions
     */
    public void setSuggestions(List<DeductionSuggestion> suggestions) {
        this.suggestions = suggestions;
    }

    /**
     * Returns current tax liability (engine-compatible).
     *
     * @return current tax liability
     */
    public java.math.BigDecimal getCurrentTaxLiability() {
        return currentTaxLiability != null ? currentTaxLiability : java.math.BigDecimal.ZERO;
    }

    /**
     * Sets current tax liability (engine-compatible).
     *
     * @param currentTaxLiability current tax
     */
    public void setCurrentTaxLiability(java.math.BigDecimal currentTaxLiability) {
        this.currentTaxLiability = currentTaxLiability;
    }

    /**
     * Returns optimized tax liability (engine-compatible).
     *
     * @return optimized tax liability
     */
    public java.math.BigDecimal getOptimizedTaxLiability() {
        return optimizedTaxLiability != null ? optimizedTaxLiability : java.math.BigDecimal.ZERO;
    }

    /**
     * Sets optimized tax liability (engine-compatible).
     *
     * @param optimizedTaxLiability optimized tax
     */
    public void setOptimizedTaxLiability(java.math.BigDecimal optimizedTaxLiability) {
        this.optimizedTaxLiability = optimizedTaxLiability;
    }

    /**
     * Returns potential tax savings (engine-compatible).
     *
     * @return potential tax savings
     */
    public java.math.BigDecimal getPotentialTaxSavings() {
        return potentialTaxSavings != null ? potentialTaxSavings : java.math.BigDecimal.valueOf(potentialSavingsVsCurrent);
    }

    /**
     * Sets potential tax savings (engine-compatible).
     *
     * @param potentialTaxSavings potential savings
     */
    public void setPotentialTaxSavings(java.math.BigDecimal potentialTaxSavings) {
        this.potentialTaxSavings = potentialTaxSavings;
    }

    /**
     * Returns additional deductions possible (engine-compatible).
     *
     * @return additional deductions possible
     */
    public java.math.BigDecimal getAdditionalDeductionsPossible() {
        return additionalDeductionsPossible != null ? additionalDeductionsPossible : java.math.BigDecimal.ZERO;
    }

    /**
     * Sets additional deductions possible (engine-compatible).
     *
     * @param additionalDeductionsPossible additional deductions
     */
    public void setAdditionalDeductionsPossible(java.math.BigDecimal additionalDeductionsPossible) {
        this.additionalDeductionsPossible = additionalDeductionsPossible;
    }

    /**
     * Returns the number of recommended deductions.
     *
     * @return recommendation count
     */
    public int getRecommendationCount() {
        return recommendedDeductions.size();
    }

    /**
     * Returns high priority recommendations only.
     *
     * @return list of high priority suggestions
     */
    public List<DeductionSuggestion> getHighPriorityRecommendations() {
        return recommendedDeductions.stream()
            .filter(DeductionSuggestion::isHighPriority)
            .toList();
    }

    /**
     * Returns the total suggested investment amount.
     *
     * @return total investment needed
     */
    public double getTotalSuggestedInvestment() {
        return recommendedDeductions.stream()
            .mapToDouble(DeductionSuggestion::getSuggestedAmount)
            .sum();
    }

    /**
     * Checks if any optimizations are available.
     *
     * @return true if savings are possible
     */
    public boolean hasOptimizations() {
        return potentialSavingsVsCurrent > 0 && !recommendedDeductions.isEmpty();
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof OptimizationResult that)) return false;
        return Objects.equals(taxPayerId, that.taxPayerId) &&
               optimalRegime == that.optimalRegime;
    }

    @Override
    public int hashCode() {
        return Objects.hash(taxPayerId, optimalRegime);
    }

    @Override
    public String toString() {
        return String.format(
            "OptimizationResult{taxpayerId='%s', optimalRegime=%s, " +
            "recommendations=%d, potentialSavings=%.2f}",
            taxPayerId, optimalRegime, recommendedDeductions.size(), potentialSavingsVsCurrent
        );
    }

    /**
     * Builder for creating OptimizationResult instances.
     */
    public static class Builder {
        private String taxPayerId;
        private TaxRegime optimalRegime;
        private List<DeductionSuggestion> recommendedDeductions;
        private double potentialSavingsVsCurrent;
        private List<String> optimizationNotes;

        public Builder taxPayerId(String id) {
            this.taxPayerId = id;
            return this;
        }

        public Builder optimalRegime(TaxRegime regime) {
            this.optimalRegime = regime;
            return this;
        }

        public Builder recommendedDeductions(List<DeductionSuggestion> deductions) {
            this.recommendedDeductions = deductions;
            return this;
        }

        public Builder potentialSavingsVsCurrent(double savings) {
            this.potentialSavingsVsCurrent = savings;
            return this;
        }

        public Builder optimizationNotes(List<String> notes) {
            this.optimizationNotes = notes;
            return this;
        }

        public OptimizationResult build() {
            return new OptimizationResult(this);
        }
    }
}
