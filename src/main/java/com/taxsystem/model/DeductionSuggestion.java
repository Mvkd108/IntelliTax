/*
 * Copyright (c) 2026 Intelligent Tax Decision System
 * Licensed under the MIT License
 */
package com.taxsystem.model;

import java.util.Objects;

/**
 * Represents a suggested deduction action to optimize tax liability.
 * Provides specific recommendations for investments or expenditures
 * that can reduce taxable income under various sections of the IT Act.
 *
 * <p>Common suggestions include:
 * <ul>
 *   <li>Section 80C: PPF, ELSS, LIC, NPS (up to 1,50,000)</li>
 *   <li>Section 80D: Health insurance (up to 25,000/50,000)</li>
 *   <li>Section 80CCD(1B): Additional NPS (up to 50,000)</li>
 * </ul></p>
 *
 * @author Intelligent Tax Decision System
 * @version 1.0.0
 * @since 2026-04-21
 */
public final class DeductionSuggestion {

    private final String section;
    private final double suggestedAmount;
    private final double potentialTaxSavings;
    private final Priority priority;
    private final String rationale;

    /**
     * Creates a new DeductionSuggestion using the builder pattern.
     *
     * @param builder the builder containing all field values
     */
    private DeductionSuggestion(Builder builder) {
        this.section = Validations.requireNonBlank(builder.section, "section");
        this.suggestedAmount = Validations.requireNonNegative(
            builder.suggestedAmount, "suggestedAmount"
        );
        this.potentialTaxSavings = Validations.requireNonNegative(
            builder.potentialTaxSavings, "potentialTaxSavings"
        );
        this.priority = Validations.requireNonNull(builder.priority, "priority");
        this.rationale = builder.rationale != null ? builder.rationale : "";
    }

    /**
     * Returns the section under which the deduction can be claimed.
     *
     * @return section code (e.g., "80C", "80D")
     */
    public String getSection() {
        return section;
    }

    /**
     * Returns the suggested investment/expenditure amount.
     *
     * @return suggested amount
     */
    public double getSuggestedAmount() {
        return suggestedAmount;
    }

    /**
     * Returns the potential tax savings from this suggestion.
     *
     * @return potential savings amount
     */
    public double getPotentialTaxSavings() {
        return potentialTaxSavings;
    }

    /**
     * Returns the priority level for this suggestion.
     *
     * @return priority
     */
    public Priority getPriority() {
        return priority;
    }

    /**
     * Returns the rationale explaining why this suggestion is recommended.
     *
     * @return rationale text
     */
    public String getRationale() {
        return rationale;
    }

    /**
     * Alias for getSection() - returns section code.
     *
     * @return section code
     */
    public String getSectionCode() {
        return section;
    }

    /**
     * Alias for getRationale() - returns description.
     *
     * @return description
     */
    public String getDescription() {
        return rationale;
    }

    /**
     * Checks if suggestion is feasible (always true for valid suggestions).
     *
     * @return true
     */
    public boolean isFeasible() {
        return true;
    }

    /**
     * Returns tax savings per rupee invested.
     *
     * @return savings rate
     */
    public double getTaxSavingsPerRupee() {
        return getSavingsRate();
    }

    /**
     * Returns the effective tax savings rate.
     *
     * @return savings rate (savings / investment)
     */
    public double getSavingsRate() {
        if (suggestedAmount == 0) {
            return 0.0;
        }
        return potentialTaxSavings / suggestedAmount;
    }

    /**
     * Checks if this is a high priority suggestion.
     *
     * @return true if priority is HIGH
     */
    public boolean isHighPriority() {
        return priority == Priority.HIGH;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof DeductionSuggestion that)) return false;
        return Objects.equals(section, that.section) &&
               priority == that.priority;
    }

    @Override
    public int hashCode() {
        return Objects.hash(section, priority);
    }

    @Override
    public String toString() {
        return String.format(
            "DeductionSuggestion{section='%s', amount=%.2f, savings=%.2f, priority=%s}",
            section, suggestedAmount, potentialTaxSavings, priority
        );
    }

    /**
     * Builder for creating DeductionSuggestion instances.
     */
    public static class Builder {
        private String section;
        private double suggestedAmount;
        private double potentialTaxSavings;
        private Priority priority;
        private String rationale;

        public Builder section(String section) {
            this.section = section;
            return this;
        }

        public Builder suggestedAmount(double amount) {
            this.suggestedAmount = amount;
            return this;
        }

        public Builder potentialTaxSavings(double savings) {
            this.potentialTaxSavings = savings;
            return this;
        }

        public Builder priority(Priority priority) {
            this.priority = priority;
            return this;
        }

        public Builder rationale(String rationale) {
            this.rationale = rationale;
            return this;
        }

        public DeductionSuggestion build() {
            return new DeductionSuggestion(this);
        }
    }
}
