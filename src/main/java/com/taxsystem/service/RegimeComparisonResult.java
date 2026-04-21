/*
 * Copyright (c) 2026 Intelligent Tax Decision System
 * Licensed under the MIT License
 */
package com.taxsystem.service;

import com.taxsystem.model.TaxComputationResult;
import com.taxsystem.rules.Regime;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

/**
 * Immutable result object containing a comprehensive comparison between
 * Old and New tax regimes. This is the return type from
 * {@link TaxDecisionService#compareRegimes}.
 *
 * <p>The result includes detailed computation results for both regimes,
 * the recommended regime based on tax liability, potential savings,
 * and explanatory factors.</p>
 *
 * <p>All fields are final and collections are wrapped in unmodifiable
 * views to ensure thread-safety and immutability.</p>
 *
 * @author Intelligent Tax Decision System
 * @version 1.0.0
 * @since 2026-04-21
 * @see TaxDecisionService
 * @see TaxComputationResult
 */
public final class RegimeComparisonResult {

    private static final int DECIMAL_SCALE = 2;
    private static final RoundingMode ROUNDING_MODE = RoundingMode.HALF_UP;

    private final TaxComputationResult oldRegimeResult;
    private final TaxComputationResult newRegimeResult;
    private final Regime recommendedRegime;
    private final BigDecimal savingsWithRecommended;
    private final String comparisonExplanation;
    private final List<String> factorsFavoringOld;
    private final List<String> factorsFavoringNew;

    /**
     * Creates a new RegimeComparisonResult using the builder pattern.
     *
     * @param builder the builder containing all field values
     * @throws IllegalArgumentException if validation fails
     */
    private RegimeComparisonResult(Builder builder) {
        this.oldRegimeResult = Objects.requireNonNull(builder.oldRegimeResult,
            "Old regime result cannot be null");
        this.newRegimeResult = Objects.requireNonNull(builder.newRegimeResult,
            "New regime result cannot be null");
        this.recommendedRegime = Objects.requireNonNull(builder.recommendedRegime,
            "Recommended regime cannot be null");
        
        this.savingsWithRecommended = builder.savingsWithRecommended != null
            ? builder.savingsWithRecommended.setScale(DECIMAL_SCALE, ROUNDING_MODE)
            : BigDecimal.ZERO;
        
        this.comparisonExplanation = builder.comparisonExplanation != null
            ? builder.comparisonExplanation
            : generateDefaultExplanation();
        
        this.factorsFavoringOld = builder.factorsFavoringOld != null
            ? Collections.unmodifiableList(List.copyOf(builder.factorsFavoringOld))
            : Collections.emptyList();
        
        this.factorsFavoringNew = builder.factorsFavoringNew != null
            ? Collections.unmodifiableList(List.copyOf(builder.factorsFavoringNew))
            : Collections.emptyList();

        // Validate consistency
        validateConsistency();
    }

    private void validateConsistency() {
        BigDecimal oldTax = BigDecimal.valueOf(oldRegimeResult.getFinalTaxPayable());
        BigDecimal newTax = BigDecimal.valueOf(newRegimeResult.getFinalTaxPayable());

        // Verify recommendation is consistent with computed taxes
        if (recommendedRegime == Regime.OLD) {
            if (oldTax.compareTo(newTax) > 0 && savingsWithRecommended.compareTo(BigDecimal.ZERO) > 0) {
                throw new IllegalArgumentException(
                    "Inconsistent recommendation: OLD regime has higher tax but savings > 0"
                );
            }
        } else if (recommendedRegime == Regime.NEW) {
            if (newTax.compareTo(oldTax) > 0 && savingsWithRecommended.compareTo(BigDecimal.ZERO) > 0) {
                throw new IllegalArgumentException(
                    "Inconsistent recommendation: NEW regime has higher tax but savings > 0"
                );
            }
        }

        // Verify savings computation
        BigDecimal expectedSavings;
        if (recommendedRegime == Regime.OLD) {
            expectedSavings = newTax.subtract(oldTax).max(BigDecimal.ZERO);
        } else {
            expectedSavings = oldTax.subtract(newTax).max(BigDecimal.ZERO);
        }

        if (savingsWithRecommended.compareTo(expectedSavings) != 0) {
            throw new IllegalArgumentException(
                String.format("Savings mismatch: expected=%s, actual=%s",
                    expectedSavings, savingsWithRecommended)
            );
        }
    }

    private String generateDefaultExplanation() {
        double oldTax = oldRegimeResult.getFinalTaxPayable();
        double newTax = newRegimeResult.getFinalTaxPayable();

        StringBuilder explanation = new StringBuilder();
        explanation.append("Regime Comparison Analysis:\n");
        explanation.append(String.format("- Old Regime Tax: ₹%.2f%n", oldTax));
        explanation.append(String.format("- New Regime Tax: ₹%.2f%n", newTax));

        if (recommendedRegime == Regime.OLD) {
            explanation.append(String.format("- Recommended: Old Regime (savings: ₹%.2f)%n",
                savingsWithRecommended.doubleValue()));
            explanation.append("- Old regime is more beneficial due to available deductions.");
        } else if (recommendedRegime == Regime.NEW) {
            explanation.append(String.format("- Recommended: New Regime (savings: ₹%.2f)%n",
                savingsWithRecommended.doubleValue()));
            explanation.append("- New regime offers lower tax rates that outweigh deduction benefits.");
        } else {
            explanation.append("- Both regimes result in equivalent tax liability.");
        }

        return explanation.toString();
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
     * Returns the recommended tax regime based on the comparison.
     *
     * @return recommended regime (OLD or NEW, never null)
     */
    public Regime getRecommendedRegime() {
        return recommendedRegime;
    }

    /**
     * Returns the potential savings when choosing the recommended regime.
     *
     * @return savings amount as BigDecimal (never null, always non-negative)
     */
    public BigDecimal getSavingsWithRecommended() {
        return savingsWithRecommended;
    }

    /**
     * Returns the detailed comparison explanation.
     *
     * @return comparison explanation text (never null)
     */
    public String getComparisonExplanation() {
        return comparisonExplanation;
    }

    /**
     * Returns an unmodifiable list of factors favoring the Old Regime.
     *
     * @return list of explanation strings (never null)
     */
    public List<String> getFactorsFavoringOld() {
        return factorsFavoringOld;
    }

    /**
     * Returns an unmodifiable list of factors favoring the New Regime.
     *
     * @return list of explanation strings (never null)
     */
    public List<String> getFactorsFavoringNew() {
        return factorsFavoringNew;
    }

    /**
     * Returns the tax amount for the recommended regime.
     *
     * @return recommended regime tax amount
     */
    public double getRecommendedRegimeTax() {
        return recommendedRegime == Regime.OLD
            ? oldRegimeResult.getFinalTaxPayable()
            : newRegimeResult.getFinalTaxPayable();
    }

    /**
     * Returns the tax amount for the non-recommended regime.
     *
     * @return alternative regime tax amount
     */
    public double getAlternativeRegimeTax() {
        return recommendedRegime == Regime.OLD
            ? newRegimeResult.getFinalTaxPayable()
            : oldRegimeResult.getFinalTaxPayable();
    }

    /**
     * Returns the computation result for the recommended regime.
     *
     * @return recommended regime computation result
     */
    public TaxComputationResult getRecommendedRegimeResult() {
        return recommendedRegime == Regime.OLD ? oldRegimeResult : newRegimeResult;
    }

    /**
     * Returns the computation result for the non-recommended regime.
     *
     * @return non-recommended regime computation result
     */
    public TaxComputationResult getAlternativeRegimeResult() {
        return recommendedRegime == Regime.OLD ? newRegimeResult : oldRegimeResult;
    }

    /**
     * Checks if there are any savings with the recommended regime.
     *
     * @return true if savings > 0
     */
    public boolean hasSavings() {
        return savingsWithRecommended.compareTo(BigDecimal.ZERO) > 0;
    }

    /**
     * Returns the savings percentage relative to the alternative regime.
     *
     * @return savings percentage, or 0 if no savings
     */
    public double getSavingsPercentage() {
        double alternativeTax = getAlternativeRegimeTax();
        if (alternativeTax <= 0) {
            return 0.0;
        }
        return savingsWithRecommended.doubleValue() / alternativeTax * 100.0;
    }

    /**
     * Returns the absolute difference between both regimes regardless
     * of which is recommended.
     *
     * @return absolute tax difference
     */
    public BigDecimal getAbsoluteDifference() {
        BigDecimal oldTax = BigDecimal.valueOf(oldRegimeResult.getFinalTaxPayable());
        BigDecimal newTax = BigDecimal.valueOf(newRegimeResult.getFinalTaxPayable());
        return oldTax.subtract(newTax).abs();
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof RegimeComparisonResult that)) return false;
        return recommendedRegime == that.recommendedRegime &&
               Objects.equals(savingsWithRecommended, that.savingsWithRecommended);
    }

    @Override
    public int hashCode() {
        return Objects.hash(recommendedRegime, savingsWithRecommended);
    }

    @Override
    public String toString() {
        return String.format(
            "RegimeComparisonResult{recommended=%s, oldTax=%.2f, newTax=%.2f, savings=%s}",
            recommendedRegime,
            oldRegimeResult.getFinalTaxPayable(),
            newRegimeResult.getFinalTaxPayable(),
            savingsWithRecommended
        );
    }

    /**
     * Builder for creating RegimeComparisonResult instances.
     * Provides a fluent API for constructing immutable comparison results.
     */
    public static class Builder {
        private TaxComputationResult oldRegimeResult;
        private TaxComputationResult newRegimeResult;
        private Regime recommendedRegime;
        private BigDecimal savingsWithRecommended;
        private String comparisonExplanation;
        private List<String> factorsFavoringOld;
        private List<String> factorsFavoringNew;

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
         * Sets the recommended regime.
         *
         * @param recommendedRegime the recommended regime
         * @return this builder
         */
        public Builder recommendedRegime(Regime recommendedRegime) {
            this.recommendedRegime = recommendedRegime;
            return this;
        }

        /**
         * Sets the savings amount with the recommended regime.
         *
         * @param savingsWithRecommended the savings amount
         * @return this builder
         */
        public Builder savingsWithRecommended(BigDecimal savingsWithRecommended) {
            this.savingsWithRecommended = savingsWithRecommended;
            return this;
        }

        /**
         * Sets the comparison explanation text.
         *
         * @param comparisonExplanation the explanation
         * @return this builder
         */
        public Builder comparisonExplanation(String comparisonExplanation) {
            this.comparisonExplanation = comparisonExplanation;
            return this;
        }

        /**
         * Sets the factors favoring the old regime.
         *
         * @param factorsFavoringOld list of factor descriptions
         * @return this builder
         */
        public Builder factorsFavoringOld(List<String> factorsFavoringOld) {
            this.factorsFavoringOld = factorsFavoringOld;
            return this;
        }

        /**
         * Sets the factors favoring the new regime.
         *
         * @param factorsFavoringNew list of factor descriptions
         * @return this builder
         */
        public Builder factorsFavoringNew(List<String> factorsFavoringNew) {
            this.factorsFavoringNew = factorsFavoringNew;
            return this;
        }

        /**
         * Builds and returns the RegimeComparisonResult.
         *
         * @return a new immutable RegimeComparisonResult
         * @throws IllegalArgumentException if validation fails
         */
        public RegimeComparisonResult build() {
            return new RegimeComparisonResult(this);
        }
    }
}
