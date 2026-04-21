package com.taxsystem.rules;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

/**
 * Immutable entity representing rebate rules under Section 87A.
 * Provides tax rebate for resident individuals with low taxable income.
 */
public final class RebateRule {

    private final RuleReference reference;
    private final Regime regime;
    private final BigDecimal maxRebateAmount;
    private final BigDecimal incomeThreshold;
    private final List<String> applicableSections;

    /**
     * Private constructor - use Builder to create instances.
     */
    private RebateRule(Builder builder) {
        this.reference = Objects.requireNonNull(builder.reference, "reference cannot be null");
        this.regime = Objects.requireNonNull(builder.regime, "regime cannot be null");
        this.maxRebateAmount = Objects.requireNonNull(builder.maxRebateAmount, "maxRebateAmount cannot be null");
        this.incomeThreshold = Objects.requireNonNull(builder.incomeThreshold, "incomeThreshold cannot be null");
        this.applicableSections = Collections.unmodifiableList(new ArrayList<>(
                Objects.requireNonNull(builder.applicableSections, "applicableSections cannot be null")));
    }

    public RuleReference getReference() {
        return reference;
    }

    public Regime getRegime() {
        return regime;
    }

    public BigDecimal getMaxRebateAmount() {
        return maxRebateAmount;
    }

    public BigDecimal getIncomeThreshold() {
        return incomeThreshold;
    }

    public List<String> getApplicableSections() {
        return applicableSections;
    }

    public String getSection() {
        return applicableSections.isEmpty() ? "87A" : applicableSections.get(0);
    }

    /**
     * Checks if rebate is applicable for the given taxable income.
     *
     * @param taxableIncome the taxable income
     * @return true if rebate is applicable
     */
    public boolean isApplicable(BigDecimal taxableIncome) {
        return taxableIncome.compareTo(incomeThreshold) <= 0;
    }

    /**
     * Calculates the rebate amount for the given tax liability.
     *
     * @param taxLiability the calculated tax liability
     * @return the rebate amount (capped at maxRebateAmount and taxLiability)
     */
    public BigDecimal calculateRebate(BigDecimal taxLiability) {
        if (taxLiability.compareTo(BigDecimal.ZERO) <= 0) {
            return BigDecimal.ZERO;
        }
        return taxLiability.min(maxRebateAmount);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        RebateRule that = (RebateRule) o;
        return Objects.equals(reference.getRuleId(), that.reference.getRuleId());
    }

    @Override
    public int hashCode() {
        return Objects.hash(reference.getRuleId());
    }

    @Override
    public String toString() {
        return "RebateRule{" +
                "reference=" + reference +
                ", regime=" + regime +
                ", maxRebateAmount=" + maxRebateAmount +
                ", incomeThreshold=" + incomeThreshold +
                ", applicableSections=" + applicableSections +
                '}';
    }

    /**
     * Builder for creating RebateRule instances.
     */
    public static class Builder {
        private RuleReference reference;
        private Regime regime;
        private BigDecimal maxRebateAmount;
        private BigDecimal incomeThreshold;
        private List<String> applicableSections = new ArrayList<>();

        public Builder reference(RuleReference reference) {
            this.reference = reference;
            return this;
        }

        public Builder regime(Regime regime) {
            this.regime = regime;
            return this;
        }

        public Builder maxRebateAmount(BigDecimal maxRebateAmount) {
            this.maxRebateAmount = maxRebateAmount;
            return this;
        }

        public Builder incomeThreshold(BigDecimal incomeThreshold) {
            this.incomeThreshold = incomeThreshold;
            return this;
        }

        public Builder addApplicableSection(String section) {
            this.applicableSections.add(section);
            return this;
        }

        public Builder applicableSections(List<String> sections) {
            this.applicableSections = new ArrayList<>(sections);
            return this;
        }

        public RebateRule build() {
            return new RebateRule(this);
        }
    }
}
