package com.taxsystem.rules;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

/**
 * Immutable entity representing marginal relief rules.
 * Marginal relief prevents the tax plus surcharge from exceeding
 * the income that exceeds the surcharge trigger point.
 */
public final class MarginalReliefRule {

    private final RuleReference reference;
    private final boolean enabled;
    private final List<Long> thresholds;
    private final String reliefCalculationFormula;

    /**
     * Private constructor - use Builder to create instances.
     */
    private MarginalReliefRule(Builder builder) {
        this.reference = Objects.requireNonNull(builder.reference, "reference cannot be null");
        this.enabled = builder.enabled;
        this.thresholds = Collections.unmodifiableList(new ArrayList<>(
                Objects.requireNonNull(builder.thresholds, "thresholds cannot be null")));
        this.reliefCalculationFormula = Objects.requireNonNull(builder.reliefCalculationFormula,
                "reliefCalculationFormula cannot be null");
    }

    public RuleReference getReference() {
        return reference;
    }

    public boolean isEnabled() {
        return enabled;
    }

    public List<Long> getThresholds() {
        return thresholds;
    }

    public String getReliefCalculationFormula() {
        return reliefCalculationFormula;
    }

    /**
     * Checks if marginal relief is applicable for the given income.
     *
     * @param income the taxable income
     * @return true if marginal relief applies
     */
    public boolean isApplicable(long income) {
        if (!enabled) {
            return false;
        }
        for (Long threshold : thresholds) {
            if (income >= threshold) {
                return true;
            }
        }
        return false;
    }

    /**
     * Finds the applicable threshold for the given income.
     *
     * @param income the taxable income
     * @return the highest applicable threshold, or null if none
     */
    public Long findApplicableThreshold(long income) {
        if (!enabled) {
            return null;
        }
        Long applicable = null;
        for (Long threshold : thresholds) {
            if (income >= threshold) {
                applicable = threshold;
            }
        }
        return applicable;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        MarginalReliefRule that = (MarginalReliefRule) o;
        return Objects.equals(reference.getRuleId(), that.reference.getRuleId());
    }

    @Override
    public int hashCode() {
        return Objects.hash(reference.getRuleId());
    }

    @Override
    public String toString() {
        return "MarginalReliefRule{" +
                "reference=" + reference +
                ", enabled=" + enabled +
                ", thresholds=" + thresholds +
                ", reliefCalculationFormula='" + reliefCalculationFormula + '\'' +
                '}';
    }

    /**
     * Builder for creating MarginalReliefRule instances.
     */
    public static class Builder {
        private RuleReference reference;
        private boolean enabled;
        private List<Long> thresholds = new ArrayList<>();
        private String reliefCalculationFormula;

        public Builder reference(RuleReference reference) {
            this.reference = reference;
            return this;
        }

        public Builder enabled(boolean enabled) {
            this.enabled = enabled;
            return this;
        }

        public Builder addThreshold(long threshold) {
            this.thresholds.add(threshold);
            return this;
        }

        public Builder thresholds(List<Long> thresholds) {
            this.thresholds = new ArrayList<>(thresholds);
            return this;
        }

        public Builder reliefCalculationFormula(String reliefCalculationFormula) {
            this.reliefCalculationFormula = reliefCalculationFormula;
            return this;
        }

        public MarginalReliefRule build() {
            return new MarginalReliefRule(this);
        }
    }
}
