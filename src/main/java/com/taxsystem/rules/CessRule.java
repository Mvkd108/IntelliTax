package com.taxsystem.rules;

import java.math.BigDecimal;
import java.util.Objects;

/**
 * Immutable entity representing Health and Education Cess rules.
 * Cess is levied on the tax amount after rebate and surcharge.
 */
public final class CessRule {

    private final RuleReference reference;
    private final CessType cessType;
    private final BigDecimal rate;
    private final String appliesTo;

    /**
     * Enum representing the type of cess.
     */
    public enum CessType {
        HEALTH_EDUCATION("Health and Education Cess");

        private final String displayName;

        CessType(String displayName) {
            this.displayName = displayName;
        }

        public String getDisplayName() {
            return displayName;
        }
    }

    /**
     * Private constructor - use Builder to create instances.
     */
    private CessRule(Builder builder) {
        this.reference = Objects.requireNonNull(builder.reference, "reference cannot be null");
        this.cessType = Objects.requireNonNull(builder.cessType, "cessType cannot be null");
        this.rate = Objects.requireNonNull(builder.rate, "rate cannot be null");
        this.appliesTo = Objects.requireNonNull(builder.appliesTo, "appliesTo cannot be null");
    }

    public RuleReference getReference() {
        return reference;
    }

    public CessType getCessType() {
        return cessType;
    }

    public BigDecimal getRate() {
        return rate;
    }

    /**
     * Backward-compatible alias used by older engine code.
     */
    public BigDecimal getCessRate() {
        return getRate();
    }

    public String getAppliesTo() {
        return appliesTo;
    }

    /**
     * Backward-compatible helper used by older engine code paths.
     */
    public boolean hasComponentBreakdown() {
        return false;
    }

    /**
     * Calculates the cess amount for the given base amount.
     *
     * @param baseAmount the amount on which cess is calculated (tax after rebate + surcharge)
     * @return the cess amount
     */
    public BigDecimal calculateCess(BigDecimal baseAmount) {
        if (baseAmount.compareTo(BigDecimal.ZERO) <= 0) {
            return BigDecimal.ZERO;
        }
        return baseAmount.multiply(rate).divide(BigDecimal.valueOf(100));
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        CessRule cessRule = (CessRule) o;
        return Objects.equals(reference.getRuleId(), cessRule.reference.getRuleId());
    }

    @Override
    public int hashCode() {
        return Objects.hash(reference.getRuleId());
    }

    @Override
    public String toString() {
        return "CessRule{" +
                "reference=" + reference +
                ", cessType=" + cessType +
                ", rate=" + rate +
                ", appliesTo='" + appliesTo + '\'' +
                '}';
    }

    /**
     * Builder for creating CessRule instances.
     */
    public static class Builder {
        private RuleReference reference;
        private CessType cessType;
        private BigDecimal rate;
        private String appliesTo;

        public Builder reference(RuleReference reference) {
            this.reference = reference;
            return this;
        }

        public Builder cessType(CessType cessType) {
            this.cessType = cessType;
            return this;
        }

        public Builder rate(BigDecimal rate) {
            this.rate = rate;
            return this;
        }

        public Builder appliesTo(String appliesTo) {
            this.appliesTo = appliesTo;
            return this;
        }

        public CessRule build() {
            return new CessRule(this);
        }
    }
}
