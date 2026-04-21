package com.taxsystem.rules;

/**
 * Enum representing the tax regime - Old or New tax regime.
 */
public enum Regime {
    OLD,
    NEW;

    /**
     * Returns the regime from a string value (case-insensitive).
     *
     * @param value the regime string
     * @return the Regime enum
     * @throws IllegalArgumentException if the value is not valid
     */
    public static Regime fromString(String value) {
        if (value == null || value.trim().isEmpty()) {
            throw new IllegalArgumentException("Regime cannot be null or empty");
        }
        return Regime.valueOf(value.trim().toUpperCase());
    }
}
