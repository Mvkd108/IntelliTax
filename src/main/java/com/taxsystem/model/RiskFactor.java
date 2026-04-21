package com.taxsystem.model;

import java.math.BigDecimal;
import java.util.List;

/**
 * Represents a single risk factor with description and mitigation suggestion.
 */
public class RiskFactor {
    private final String factorId;
    private final RiskCategory category;
    private final Severity severity;
    private final String description;
    private final String mitigationSuggestion;

    public RiskFactor(String factorId, RiskCategory category, Severity severity, 
                      String description, String mitigationSuggestion) {
        this.factorId = factorId;
        this.category = category;
        this.severity = severity;
        this.description = description;
        this.mitigationSuggestion = mitigationSuggestion;
    }

    public String getFactorId() {
        return factorId;
    }

    public RiskCategory getCategory() {
        return category;
    }

    public Severity getSeverity() {
        return severity;
    }

    public String getDescription() {
        return description;
    }

    public String getMitigationSuggestion() {
        return mitigationSuggestion;
    }

    /**
     * Enum representing risk categories.
     */
    public enum RiskCategory {
        COMPLIANCE,
        DEDUCTION,
        INCOME,
        DOCUMENTATION
    }

    /**
     * Enum representing severity levels.
     */
    public enum Severity {
        LOW,
        MEDIUM,
        HIGH,
        CRITICAL
    }
}
