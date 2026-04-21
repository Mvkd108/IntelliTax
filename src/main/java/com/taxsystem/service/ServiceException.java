/*
 * Copyright (c) 2026 Intelligent Tax Decision System
 * Licensed under the MIT License
 */
package com.taxsystem.service;

import java.util.Objects;

/**
 * Runtime exception for errors occurring in the service layer.
 * This exception encapsulates service-specific error codes and messages
 * to help callers understand and handle failures appropriately.
 *
 * <p>Error codes:
 * <ul>
 *   <li>{@code INVALID_PROFILE} - The tax profile contains validation errors</li>
 *   <li>{@code UNSUPPORTED_YEAR} - The assessment year is not supported</li>
 *   <li>{@code COMPUTATION_ERROR} - An error occurred during tax computation</li>
 * </ul></p>
 *
 * <p>Example usage:
 * <pre>
 * if (!profile.isValid()) {
 *     throw new ServiceException("INVALID_PROFILE", "Profile validation failed");
 * }
 * </pre></p>
 *
 * @author Intelligent Tax Decision System
 * @version 1.0.0
 * @since 2026-04-21
 * @see TaxDecisionService
 */
public class ServiceException extends RuntimeException {

    /**
     * Error code indicating the tax profile failed validation.
     */
    public static final String INVALID_PROFILE = "INVALID_PROFILE";

    /**
     * Error code indicating the assessment year is not supported.
     */
    public static final String UNSUPPORTED_YEAR = "UNSUPPORTED_YEAR";

    /**
     * Error code indicating a computation error occurred.
     */
    public static final String COMPUTATION_ERROR = "COMPUTATION_ERROR";

    /**
     * Error code indicating an unexpected system error.
     */
    public static final String SYSTEM_ERROR = "SYSTEM_ERROR";

    private final String errorCode;

    /**
     * Creates a new ServiceException with the specified error code and message.
     *
     * @param errorCode the error code (should be one of the constants defined in this class)
     * @param message   the detailed error message
     */
    public ServiceException(String errorCode, String message) {
        super(message);
        this.errorCode = validateNotBlank(errorCode, "errorCode");
    }

    /**
     * Creates a new ServiceException with the specified error code, message, and cause.
     *
     * @param errorCode the error code
     * @param message   the detailed error message
     * @param cause     the underlying cause of the exception
     */
    public ServiceException(String errorCode, String message, Throwable cause) {
        super(message, cause);
        this.errorCode = validateNotBlank(errorCode, "errorCode");
    }

    private static String validateNotBlank(String value, String fieldName) {
        if (value == null || value.trim().isEmpty()) {
            throw new IllegalArgumentException(fieldName + " cannot be null or blank");
        }
        return value.trim();
    }

    /**
     * Returns the error code for this exception.
     *
     * @return the error code (never null)
     */
    public String getErrorCode() {
        return errorCode;
    }

    /**
     * Checks if this exception represents an invalid profile error.
     *
     * @return true if error code is INVALID_PROFILE
     */
    public boolean isInvalidProfile() {
        return INVALID_PROFILE.equals(errorCode);
    }

    /**
     * Checks if this exception represents an unsupported year error.
     *
     * @return true if error code is UNSUPPORTED_YEAR
     */
    public boolean isUnsupportedYear() {
        return UNSUPPORTED_YEAR.equals(errorCode);
    }

    /**
     * Checks if this exception represents a computation error.
     *
     * @return true if error code is COMPUTATION_ERROR
     */
    public boolean isComputationError() {
        return COMPUTATION_ERROR.equals(errorCode);
    }

    @Override
    public String toString() {
        return String.format("ServiceException{errorCode='%s', message='%s'}",
            errorCode, getMessage());
    }

    // Factory methods for common exceptions

    /**
     * Creates an exception for invalid profile errors.
     *
     * @param message the error message
     * @return a new ServiceException
     */
    public static ServiceException invalidProfile(String message) {
        return new ServiceException(INVALID_PROFILE, message);
    }

    /**
     * Creates an exception for unsupported year errors.
     *
     * @param year    the unsupported assessment year
     * @param message additional context
     * @return a new ServiceException
     */
    public static ServiceException unsupportedYear(String year, String message) {
        return new ServiceException(UNSUPPORTED_YEAR,
            String.format("Assessment year '%s' is not supported: %s", year, message));
    }

    /**
     * Creates an exception for computation errors.
     *
     * @param message the error message
     * @param cause   the underlying cause
     * @return a new ServiceException
     */
    public static ServiceException computationError(String message, Throwable cause) {
        return new ServiceException(COMPUTATION_ERROR, message, cause);
    }

    /**
     * Creates an exception for system errors.
     *
     * @param message the error message
     * @param cause   the underlying cause
     * @return a new ServiceException
     */
    public static ServiceException systemError(String message, Throwable cause) {
        return new ServiceException(SYSTEM_ERROR, message, cause);
    }
}
