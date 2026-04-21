package com.taxsystem.rules;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

/**
 * Immutable entity representing income tax slab rules.
 * Defines the tax slabs for a specific regime and age category.
 */
public final class TaxSlabRule {

    private final RuleReference reference;
    private final Regime regime;
    private final AgeCategory ageCategory;
    private final List<Slab> slabs;
    private final BigDecimal basicExemptionLimit;

    /**
     * Private constructor - use Builder to create instances.
     */
    private TaxSlabRule(Builder builder) {
        this.reference = Objects.requireNonNull(builder.reference, "reference cannot be null");
        this.regime = Objects.requireNonNull(builder.regime, "regime cannot be null");
        this.ageCategory = Objects.requireNonNull(builder.ageCategory, "ageCategory cannot be null");
        this.slabs = Collections.unmodifiableList(new ArrayList<>(
                Objects.requireNonNull(builder.slabs, "slabs cannot be null")));
        this.basicExemptionLimit = Objects.requireNonNull(builder.basicExemptionLimit, "basicExemptionLimit cannot be null");
    }

    public RuleReference getReference() {
        return reference;
    }

    public Regime getRegime() {
        return regime;
    }

    public AgeCategory getAgeCategory() {
        return ageCategory;
    }

    public List<Slab> getSlabs() {
        return slabs;
    }

    public BigDecimal getBasicExemptionLimit() {
        return basicExemptionLimit;
    }

    /**
     * Finds the applicable slab for a given income.
     *
     * @param income the taxable income
     * @return the applicable Slab
     */
    public Slab findSlabForIncome(long income) {
        for (Slab slab : slabs) {
            if (slab.isApplicableFor(income)) {
                return slab;
            }
        }
        throw new IllegalArgumentException("No applicable slab found for income: " + income);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        TaxSlabRule that = (TaxSlabRule) o;
        return Objects.equals(reference.getRuleId(), that.reference.getRuleId());
    }

    @Override
    public int hashCode() {
        return Objects.hash(reference.getRuleId());
    }

    @Override
    public String toString() {
        return "TaxSlabRule{" +
                "reference=" + reference +
                ", regime=" + regime +
                ", ageCategory=" + ageCategory +
                ", slabs=" + slabs.size() +
                ", basicExemptionLimit=" + basicExemptionLimit +
                '}';
    }

    /**
     * Immutable inner class representing a single tax slab.
     */
    public static final class Slab {
        private final long minIncome;
        private final Long maxIncome; // Nullable for "above" case
        private final BigDecimal rate;
        private final String label;

        public Slab(long minIncome, Long maxIncome, BigDecimal rate, String label) {
            this.minIncome = minIncome;
            this.maxIncome = maxIncome;
            this.rate = Objects.requireNonNull(rate, "rate cannot be null");
            this.label = Objects.requireNonNull(label, "label cannot be null");
        }

        public long getMinIncome() {
            return minIncome;
        }

        public Long getMaxIncome() {
            return maxIncome;
        }

        public BigDecimal getRate() {
            return rate;
        }

        public String getLabel() {
            return label;
        }

        /**
         * Checks if this slab is applicable for the given income.
         *
         * @param income the income to check
         * @return true if applicable
         */
        public boolean isApplicableFor(long income) {
            if (maxIncome == null) {
                return income >= minIncome;
            }
            return income >= minIncome && income <= maxIncome;
        }

        @Override
        public String toString() {
            String maxStr = maxIncome == null ? "Above" : maxIncome.toString();
            return "Slab{" + minIncome + " - " + maxStr + " @ " + rate + "%}";
        }
    }

    /**
     * Builder for creating TaxSlabRule instances.
     */
    public static class Builder {
        private RuleReference reference;
        private Regime regime;
        private AgeCategory ageCategory;
        private List<Slab> slabs = new ArrayList<>();
        private BigDecimal basicExemptionLimit;

        public Builder reference(RuleReference reference) {
            this.reference = reference;
            return this;
        }

        public Builder regime(Regime regime) {
            this.regime = regime;
            return this;
        }

        public Builder ageCategory(AgeCategory ageCategory) {
            this.ageCategory = ageCategory;
            return this;
        }

        public Builder addSlab(Slab slab) {
            this.slabs.add(slab);
            return this;
        }

        public Builder slabs(List<Slab> slabs) {
            this.slabs = new ArrayList<>(slabs);
            return this;
        }

        public Builder basicExemptionLimit(BigDecimal basicExemptionLimit) {
            this.basicExemptionLimit = basicExemptionLimit;
            return this;
        }

        public TaxSlabRule build() {
            return new TaxSlabRule(this);
        }
    }
}
