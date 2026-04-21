package com.taxsystem.rules;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

/**
 * Immutable entity representing deduction rules under various sections.
 * Examples: 80C, 80D, 80E, 80G, etc.
 */
public final class DeductionRule {

    private final RuleReference reference;
    private final String section;
    private final List<Regime> applicableRegimes;
    private final BigDecimal maxLimit;
    private final BigDecimal minLimit;
    private final List<String> eligibilityConditions;
    private final boolean requiresProof;
    private final List<String> proofTypesAccepted;
    private final List<String> dependentOnSections;

    /**
     * Private constructor - use Builder to create instances.
     */
    private DeductionRule(Builder builder) {
        this.reference = Objects.requireNonNull(builder.reference, "reference cannot be null");
        this.section = Objects.requireNonNull(builder.section, "section cannot be null");
        this.applicableRegimes = Collections.unmodifiableList(new ArrayList<>(
                Objects.requireNonNull(builder.applicableRegimes, "applicableRegimes cannot be null")));
        this.maxLimit = Objects.requireNonNull(builder.maxLimit, "maxLimit cannot be null");
        this.minLimit = builder.minLimit; // Nullable
        this.eligibilityConditions = Collections.unmodifiableList(new ArrayList<>(
                Objects.requireNonNull(builder.eligibilityConditions, "eligibilityConditions cannot be null")));
        this.requiresProof = builder.requiresProof;
        this.proofTypesAccepted = Collections.unmodifiableList(new ArrayList<>(
                Objects.requireNonNull(builder.proofTypesAccepted, "proofTypesAccepted cannot be null")));
        this.dependentOnSections = Collections.unmodifiableList(new ArrayList<>(
                Objects.requireNonNull(builder.dependentOnSections, "dependentOnSections cannot be null")));
    }

    public RuleReference getReference() {
        return reference;
    }

    public String getSection() {
        return section;
    }

    public List<Regime> getApplicableRegimes() {
        return applicableRegimes;
    }

    public BigDecimal getMaxLimit() {
        return maxLimit;
    }

    public BigDecimal getMinLimit() {
        return minLimit;
    }

    public List<String> getEligibilityConditions() {
        return eligibilityConditions;
    }

    public boolean isRequiresProof() {
        return requiresProof;
    }

    public List<String> getProofTypesAccepted() {
        return proofTypesAccepted;
    }

    public List<String> getDependentOnSections() {
        return dependentOnSections;
    }

    /**
     * Checks if this deduction is applicable for the given regime.
     *
     * @param regime the tax regime
     * @return true if applicable
     */
    public boolean isApplicableForRegime(Regime regime) {
        return applicableRegimes.contains(regime);
    }

    /**
     * Checks if this deduction is part of an aggregate limit (like 80CCE for 80C, 80CCC, 80CCD(1)).
     *
     * @return true if it has dependent sections
     */
    public boolean hasAggregateLimit() {
        return !dependentOnSections.isEmpty();
    }

    /**
     * Calculates the allowable deduction amount.
     *
     * @param claimedAmount the amount claimed by the taxpayer
     * @return the allowable deduction (capped at maxLimit, at least minLimit if applicable)
     */
    public BigDecimal calculateAllowableDeduction(BigDecimal claimedAmount) {
        if (claimedAmount.compareTo(BigDecimal.ZERO) <= 0) {
            return BigDecimal.ZERO;
        }

        BigDecimal allowable = claimedAmount.min(maxLimit);

        if (minLimit != null && allowable.compareTo(minLimit) < 0) {
            // If min limit is set, amount must be at least minLimit to qualify
            // This is for sections where minimum investment is required
            return BigDecimal.ZERO; // Does not meet minimum requirement
        }

        return allowable;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        DeductionRule that = (DeductionRule) o;
        return Objects.equals(reference.getRuleId(), that.reference.getRuleId());
    }

    @Override
    public int hashCode() {
        return Objects.hash(reference.getRuleId());
    }

    @Override
    public String toString() {
        return "DeductionRule{" +
                "reference=" + reference +
                ", section='" + section + '\'' +
                ", applicableRegimes=" + applicableRegimes +
                ", maxLimit=" + maxLimit +
                ", requiresProof=" + requiresProof +
                '}';
    }

    /**
     * Builder for creating DeductionRule instances.
     */
    public static class Builder {
        private RuleReference reference;
        private String section;
        private List<Regime> applicableRegimes = new ArrayList<>();
        private BigDecimal maxLimit;
        private BigDecimal minLimit;
        private List<String> eligibilityConditions = new ArrayList<>();
        private boolean requiresProof;
        private List<String> proofTypesAccepted = new ArrayList<>();
        private List<String> dependentOnSections = new ArrayList<>();

        public Builder reference(RuleReference reference) {
            this.reference = reference;
            return this;
        }

        public Builder section(String section) {
            this.section = section;
            return this;
        }

        public Builder addApplicableRegime(Regime regime) {
            this.applicableRegimes.add(regime);
            return this;
        }

        public Builder applicableRegimes(List<Regime> regimes) {
            this.applicableRegimes = new ArrayList<>(regimes);
            return this;
        }

        public Builder maxLimit(BigDecimal maxLimit) {
            this.maxLimit = maxLimit;
            return this;
        }

        public Builder minLimit(BigDecimal minLimit) {
            this.minLimit = minLimit;
            return this;
        }

        public Builder addEligibilityCondition(String condition) {
            this.eligibilityConditions.add(condition);
            return this;
        }

        public Builder eligibilityConditions(List<String> conditions) {
            this.eligibilityConditions = new ArrayList<>(conditions);
            return this;
        }

        public Builder requiresProof(boolean requiresProof) {
            this.requiresProof = requiresProof;
            return this;
        }

        public Builder addProofType(String proofType) {
            this.proofTypesAccepted.add(proofType);
            return this;
        }

        public Builder proofTypesAccepted(List<String> proofTypes) {
            this.proofTypesAccepted = new ArrayList<>(proofTypes);
            return this;
        }

        public Builder addDependentSection(String section) {
            this.dependentOnSections.add(section);
            return this;
        }

        public Builder dependentOnSections(List<String> sections) {
            this.dependentOnSections = new ArrayList<>(sections);
            return this;
        }

        public DeductionRule build() {
            return new DeductionRule(this);
        }
    }
}
