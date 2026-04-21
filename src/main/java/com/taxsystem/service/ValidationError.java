/*
 * Copyright (c) 2026 Intelligent Tax Decision System
 * Licensed under the MIT License
 */
package com.taxsystem.service;

import java.util.Objects;

/**
 * Represents a single validation error for a specific field in a tax profile.
 * Errors indicate critical issues that prevent the profile from being processed.
 *
 * <p>Examples of validation errors:
 * <ul>
 *   <li>Invalid PAN format</li>
 *   <li>Negative income values</li>
 *   <li>Unsupported assessment year</li>
 *   <li>Missing required fields</li>
 * </ul></p>
 *
 * <p>This class is immutable - all fields are set at construction time.</p>
 *
 * @author Intelligent Tax Decision System
 * @version 1.0.0
 * @since 2026-04-21
 * @see ValidationResult
 * @see ValidationWarning
 */
public final class ValidationError {

    private final String field;
    private final String errorCode;
    private final String message;

    /**
     * Creates a new validation error.
     *
     * @param field     the field name where the error occurred (cannot be null or blank)
     * @param errorCode the error code for programmatic handling (cannot be null or blank)
     * @param message   the human-readable error message (cannot be null or blank)
     * @throws IllegalArgumentException if any parameter is invalid
     */
    public ValidationError(String field, String errorCode, String message) {
        this.field = validateNotBlank(field, "field");
        this.errorCode = validateNotBlank(errorCode, "errorCode");
        this.message = validateNotBlank(message, "message");
    }

    private static String validateNotBlank(String value, String fieldName) {
        if (value == null || value.trim().isEmpty()) {
            throw new IllegalArgumentException(fieldName + " cannot be null or blank");
        }
        return value.trim();
    }

    /**
     * Returns the field name where the error occurred.
     *
     * @return field name (never null or blank)
     */
    public String getField() {
        return field;
    }

    /**
     * Returns the error code for programmatic handling.
     * Error codes follow a standardized format like "INVALID_PAN", "NEGATIVE_INCOME", etc.
     *
     * @return error code (never null or blank)
     */
    public String getErrorCode() {
        return errorCode;
    }

    /**
     * Returns the human-readable error message.
     *
     * @return error message (never null or blank)
     */
    public String getMessage() {
        return message;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof ValidationError that)) return false;
        return Objects.equals(field, that.field) &&
               Objects.equals(errorCode, that.errorCode);
    }

    @Override
    public int hashCode() {
        return Objects.hash(field, errorCode);
    }

    @Override
    public String toString() {
        return String.format("ValidationError{field='%s', code='%s', message='%s'}",
            field, errorCode, message);
    }
}
