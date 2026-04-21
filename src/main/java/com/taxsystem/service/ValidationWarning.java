/*
 * Copyright (c) 2026 Intelligent Tax Decision System
 * Licensed under the MIT License
 */
package com.taxsystem.service;

import java.util.Objects;

/**
 * Represents a validation warning for a specific field in a tax profile.
 * Warnings indicate potential issues or concerns that don't prevent processing
 * but may require attention.
 *
 * <p>Examples of validation warnings:
 * <ul>
 *   <li>Incomplete deduction documentation</li>
 *   <li>Unusually high deduction-to-income ratio</li>
 *   <li>Inconsistent income patterns</li>
 *   <li>Missing optional fields that could improve analysis</li>
 * </ul></p>
 *
 * <p>This class is immutable - all fields are set at construction time.</p>
 *
 * @author Intelligent Tax Decision System
 * @version 1.0.0
 * @since 2026-04-21
 * @see ValidationResult
 * @see ValidationError
 * @see Severity
 */
public final class ValidationWarning {

    private final String field;
    private final String warningCode;
    private final String message;
    private final Severity severity;

    /**
     * Severity levels for validation warnings.
     */
    public enum Severity {
        /**
         * Informational warning - minor suggestion for improvement.
         */
        INFO,

        /**
         * Medium severity - potential issue that should be reviewed.
         */
        MEDIUM,

        /**
         * High severity - significant concern requiring attention.
         */
        HIGH
    }

    /**
     * Creates a new validation warning.
     *
     * @param field       the field name where the warning occurred (cannot be null or blank)
     * @param warningCode the warning code for programmatic handling (cannot be null or blank)
     * @param message     the human-readable warning message (cannot be null or blank)
     * @param severity    the severity level (cannot be null)
     * @throws IllegalArgumentException if any parameter is invalid
     */
    public ValidationWarning(String field, String warningCode, String message, Severity severity) {
        this.field = validateNotBlank(field, "field");
        this.warningCode = validateNotBlank(warningCode, "warningCode");
        this.message = validateNotBlank(message, "message");
        this.severity = Objects.requireNonNull(severity, "severity cannot be null");
    }

    private static String validateNotBlank(String value, String fieldName) {
        if (value == null || value.trim().isEmpty()) {
            throw new IllegalArgumentException(fieldName + " cannot be null or blank");
        }
        return value.trim();
    }

    /**
     * Creates a new validation warning with default MEDIUM severity.
     *
     * @param field       the field name where the warning occurred
     * @param warningCode the warning code
     * @param message     the warning message
     */
    public ValidationWarning(String field, String warningCode, String message) {
        this(field, warningCode, message, Severity.MEDIUM);
    }

    /**
     * Returns the field name where the warning occurred.
     *
     * @return field name (never null or blank)
     */
    public String getField() {
        return field;
    }

    /**
     * Returns the warning code for programmatic handling.
     * Warning codes follow a standardized format like "INCOMPLETE_DOCS",
     * "HIGH_DEDUCTION_RATIO", etc.
     *
     * @return warning code (never null or blank)
     */
    public String getWarningCode() {
        return warningCode;
    }

    /**
     * Returns the human-readable warning message.
     *
     * @return warning message (never null or blank)
     */
    public String getMessage() {
        return message;
    }

    /**
     * Returns the severity level of this warning.
     *
     * @return severity level (never null)
     */
    public Severity getSeverity() {
        return severity;
    }

    /**
     * Checks if this is a high severity warning.
     *
     * @return true if severity is HIGH
     */
    public boolean isHighSeverity() {
        return severity == Severity.HIGH;
    }

    /**
     * Checks if this is an informational warning.
     *
     * @return true if severity is INFO
     */
    public boolean isInfo() {
        return severity == Severity.INFO;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof ValidationWarning that)) return false;
        return Objects.equals(field, that.field) &&
               Objects.equals(warningCode, that.warningCode) &&
               severity == that.severity;
    }

    @Override
    public int hashCode() {
        return Objects.hash(field, warningCode, severity);
    }

    @Override
    public String toString() {
        return String.format("ValidationWarning{field='%s', code='%s', severity=%s, message='%s'}",
            field, warningCode, severity, message);
    }
}
