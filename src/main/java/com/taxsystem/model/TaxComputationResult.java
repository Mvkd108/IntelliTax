/*
 * Copyright (c) 2026 Intelligent Tax Decision System
 * Licensed under the MIT License
 */
package com.taxsystem.model;

import java.util.List;
import java.util.Objects;

/**
 * Represents the complete result of a tax computation for a specific
 * tax regime. Contains the normalized profile, selected regime, detailed
 * tax breakdown, and validation status.
 *
 * <p>This class encapsulates both the successful computation result
 * and any validation errors that occurred during computation.</p>
 *
 * @author Intelligent Tax Decision System
 * @version 1.0.0
 * @since 2026-04-21
 */
public final class TaxComputationResult {

    private final NormalizedTaxProfile profile;
    private final TaxRegime regime;
    private final TaxComputationBreakdown breakdown;
    private final boolean valid;
    private final List<String> validationErrors;

    private TaxComputationResult(Builder builder) {
        this.profile = Validations.requireNonNull(builder.profile, "profile");
        this.regime = Validations.requireNonNull(builder.regime, "regime");
        this.breakdown = builder.breakdown;
        this.validationErrors = builder.validationErrors != null
            ? List.copyOf(builder.validationErrors)
            : List.of();
        this.valid = builder.valid && this.validationErrors.isEmpty();

        if (valid && breakdown == null) {
            throw new IllegalArgumentException(
                "Valid result must include a tax computation breakdown"
            );
        }
        if (!valid && breakdown != null) {
            throw new IllegalArgumentException(
                "Invalid result should not include a tax computation breakdown"
            );
        }
    }

    public NormalizedTaxProfile getProfile() {
        return profile;
    }

    public TaxRegime getRegime() {
        return regime;
    }

    public TaxComputationBreakdown getBreakdown() {
        return breakdown;
    }

    public boolean isValid() {
        return valid;
    }

    public List<String> getValidationErrors() {
        return validationErrors;
    }

    public double getFinalTaxPayable() {
        return valid && breakdown != null ? breakdown.getFinalTaxPayable() : 0.0;
    }

    /**
     * Alias for getFinalTaxPayable() for engine compatibility.
     */
    public double getTotalTaxPayable() {
        return getFinalTaxPayable();
    }

    public double getTaxableIncome() {
        return profile.getTaxableIncome();
    }

    public int compareTaxWith(TaxComputationResult other) {
        return Double.compare(this.getFinalTaxPayable(), other.getFinalTaxPayable());
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof TaxComputationResult that)) return false;
        return valid == that.valid &&
               Objects.equals(profile, that.profile) &&
               regime == that.regime;
    }

    @Override
    public int hashCode() {
        return Objects.hash(profile, regime, valid);
    }

    @Override
    public String toString() {
        if (valid) {
            return String.format(
                "TaxComputationResult{regime=%s, taxableIncome=%.2f, finalTax=%.2f, valid=true}",
                regime, getTaxableIncome(), getFinalTaxPayable()
            );
        } else {
            return String.format(
                "TaxComputationResult{regime=%s, valid=false, errors=%s}",
                regime, validationErrors
            );
        }
    }

    public static TaxComputationResult success(
            NormalizedTaxProfile profile,
            TaxRegime regime,
            TaxComputationBreakdown breakdown) {
        return new Builder()
            .profile(profile)
            .regime(regime)
            .breakdown(breakdown)
            .valid(true)
            .build();
    }

    public static TaxComputationResult failure(
            NormalizedTaxProfile profile,
            TaxRegime regime,
            List<String> errors) {
        return new Builder()
            .profile(profile)
            .regime(regime)
            .validationErrors(errors)
            .valid(false)
            .build();
    }

    public static class Builder {
        private NormalizedTaxProfile profile;
        private TaxRegime regime;
        private TaxComputationBreakdown breakdown;
        private boolean valid;
        private List<String> validationErrors;

        public Builder profile(NormalizedTaxProfile profile) {
            this.profile = profile;
            return this;
        }

        public Builder regime(TaxRegime regime) {
            this.regime = regime;
            return this;
        }

        public Builder breakdown(TaxComputationBreakdown breakdown) {
            this.breakdown = breakdown;
            return this;
        }

        public Builder valid(boolean valid) {
            this.valid = valid;
            return this;
        }

        public Builder validationErrors(List<String> errors) {
            this.validationErrors = errors;
            return this;
        }

        public TaxComputationResult build() {
            return new TaxComputationResult(this);
        }
    }
}
