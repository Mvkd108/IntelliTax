package com.taxsystem.rules;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

/**
 * Immutable entity representing surcharge rules.
 * Surcharge is an additional tax levied on high-income earners and companies.
 */
public final class SurchargeRule {

    private final RuleReference reference;
    private final TaxpayerCategory taxpayerCategory;
    private final List<SurchargeSlab> slabs;

    /**
     * Enum representing the category of taxpayer for surcharge calculation.
     */
    public enum TaxpayerCategory {
        INDIVIDUAL,
        FIRM,
        COMPANY
    }

    /**
     * Private constructor - use Builder to create instances.
     */
    private SurchargeRule(Builder builder) {
        this.reference = Objects.requireNonNull(builder.reference, "reference cannot be null");
        this.taxpayerCategory = Objects.requireNonNull(builder.taxpayerCategory, "taxpayerCategory cannot be null");
        this.slabs = Collections.unmodifiableList(new ArrayList<>(
                Objects.requireNonNull(builder.slabs, "slabs cannot be null")));
    }

    public RuleReference getReference() {
        return reference;
    }

    public TaxpayerCategory getTaxpayerCategory() {
        return taxpayerCategory;
    }

    public List<SurchargeSlab> getSlabs() {
        return slabs;
    }

    /**
     * Finds the applicable surcharge slab for a given income.
     *
     * @param income the taxable income
     * @return the applicable SurchargeSlab, or null if no surcharge applies
     */
    public SurchargeSlab findSlabForIncome(long income) {
        for (SurchargeSlab slab : slabs) {
            if (slab.isApplicableFor(income)) {
                return slab;
            }
        }
        return null; // No surcharge applies
    }

    /**
     * Calculates the surcharge amount for the given income and tax amount.
     *
     * @param income the taxable income
     * @param taxAmount the calculated tax amount
     * @return the surcharge amount
     */
    public BigDecimal calculateSurcharge(long income, BigDecimal taxAmount) {
        SurchargeSlab slab = findSlabForIncome(income);
        if (slab == null || taxAmount.compareTo(BigDecimal.ZERO) <= 0) {
            return BigDecimal.ZERO;
        }
        return taxAmount.multiply(slab.getRate()).divide(BigDecimal.valueOf(100));
    }

    /**
     * Backward-compatible helper used by older engine code.
     */
    public BigDecimal getSurchargeRateForIncome(BigDecimal income) {
        if (income == null) {
            return BigDecimal.ZERO;
        }
        SurchargeSlab slab = findSlabForIncome(income.longValue());
        return slab != null ? slab.getRate() : BigDecimal.ZERO;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        SurchargeRule that = (SurchargeRule) o;
        return Objects.equals(reference.getRuleId(), that.reference.getRuleId());
    }

    @Override
    public int hashCode() {
        return Objects.hash(reference.getRuleId());
    }

    @Override
    public String toString() {
        return "SurchargeRule{" +
                "reference=" + reference +
                ", taxpayerCategory=" + taxpayerCategory +
                ", slabs=" + slabs.size() +
                '}';
    }

    /**
     * Immutable inner class representing a single surcharge slab.
     */
    public static final class SurchargeSlab {
        private final long minIncome;
        private final Long maxIncome; // Nullable for "above" case
        private final BigDecimal rate;

        public SurchargeSlab(long minIncome, Long maxIncome, BigDecimal rate) {
            this.minIncome = minIncome;
            this.maxIncome = maxIncome;
            this.rate = Objects.requireNonNull(rate, "rate cannot be null");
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
            return "SurchargeSlab{" + minIncome + " - " + maxStr + " @ " + rate + "%}";
        }
    }

    /**
     * Builder for creating SurchargeRule instances.
     */
    public static class Builder {
        private RuleReference reference;
        private TaxpayerCategory taxpayerCategory;
        private List<SurchargeSlab> slabs = new ArrayList<>();

        public Builder reference(RuleReference reference) {
            this.reference = reference;
            return this;
        }

        public Builder taxpayerCategory(TaxpayerCategory taxpayerCategory) {
            this.taxpayerCategory = taxpayerCategory;
            return this;
        }

        public Builder addSlab(SurchargeSlab slab) {
            this.slabs.add(slab);
            return this;
        }

        public Builder slabs(List<SurchargeSlab> slabs) {
            this.slabs = new ArrayList<>(slabs);
            return this;
        }

        public SurchargeRule build() {
            return new SurchargeRule(this);
        }
    }
}
