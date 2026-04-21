package com.taxsystem.model;

/**
 * Enum representing income pattern classifications.
 */
public enum IncomePattern {
    STABLE("Stable Income Pattern"),
    VARIABLE_GROWTH("Variable with Growth"),
    SEASONAL("Seasonal/Cyclical"),
    ANOMALOUS("Anomalous - Review Recommended"),
    DECLINING("Declining Trend");

    private final String displayName;

    IncomePattern(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }
}
