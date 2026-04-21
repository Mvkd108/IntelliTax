package com.taxsystem.rules;

/**
 * Enum representing the confidence level of a rule based on its source verification.
 */
public enum ConfidenceLevel {
    HIGH("High confidence - verified with official source"),
    MEDIUM("Medium confidence - based on secondary sources or interpretations"),
    LOW("Low confidence - requires further verification");

    private final String description;

    ConfidenceLevel(String description) {
        this.description = description;
    }

    public String getDescription() {
        return description;
    }
}
