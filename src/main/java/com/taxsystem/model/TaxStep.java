package com.taxsystem.model;

import java.math.BigDecimal;

/**
 * Represents a single step in tax computation.
 */
public class TaxStep {
    private final String stepName;
    private final BigDecimal amount;
    private final String description;

    public TaxStep(String stepName, BigDecimal amount, String description) {
        this.stepName = stepName;
        this.amount = amount;
        this.description = description;
    }

    // Getters
    public String getStepName() {
        return stepName;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public String getDescription() {
        return description;
    }

    @Override
    public String toString() {
        return String.format("TaxStep{name='%s', amount=%s}", stepName, amount);
    }
}
