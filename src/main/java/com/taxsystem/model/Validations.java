/*
 * Copyright (c) 2026 Intelligent Tax Decision System
 * Licensed under the MIT License
 */
package com.taxsystem.model;

import java.util.Objects;
import java.util.regex.Pattern;

/**
 * Utility class for input validation across the tax system domain model.
 * Provides consistent validation methods for common data types.
 *
 * <p>All methods throw {@link IllegalArgumentException} for invalid inputs,
 * ensuring fail-fast behavior during object construction.</p>
 *
 * @author Intelligent Tax Decision System
 * @version 1.0.0
 * @since 2026-04-21
 */
public final class Validations {

    private static final Pattern PAN_PATTERN = Pattern.compile("[A-Z]{5}[0-9]{4}[A-Z]{1}");
    private static final Pattern ASSESSMENT_YEAR_PATTERN = Pattern.compile("\\d{4}-\\d{2}");

    private Validations() {
        throw new AssertionError("Utility class - do not instantiate");
    }

    /**
     * Validates that the given object is not null.
     *
     * @param object  the object to validate
     * @param fieldName the name of the field being validated (for error message)
     * @param <T>     the type of the object
     * @return the validated object
     * @throws IllegalArgumentException if the object is null
     */
    public static <T> T requireNonNull(T object, String fieldName) {
        if (object == null) {
            throw new IllegalArgumentException(fieldName + " cannot be null");
        }
        return object;
    }

    /**
     * Validates that the given string is not null and not blank.
     *
     * @param value     the string to validate
     * @param fieldName the name of the field being validated
     * @return the validated string (trimmed)
     * @throws IllegalArgumentException if the string is null or blank
     */
    public static String requireNonBlank(String value, String fieldName) {
        if (value == null || value.trim().isEmpty()) {
            throw new IllegalArgumentException(fieldName + " cannot be null or blank");
        }
        return value.trim();
    }

    /**
     * Validates that the given value is positive (greater than zero).
     *
     * @param value     the value to validate
     * @param fieldName the name of the field being validated
     * @return the validated value
     * @throws IllegalArgumentException if the value is not positive
     */
    public static double requirePositive(double value, String fieldName) {
        if (value <= 0) {
            throw new IllegalArgumentException(fieldName + " must be positive, got: " + value);
        }
        return value;
    }

    /**
     * Validates that the given value is non-negative (zero or positive).
     *
     * @param value     the value to validate
     * @param fieldName the name of the field being validated
     * @return the validated value
     * @throws IllegalArgumentException if the value is negative
     */
    public static double requireNonNegative(double value, String fieldName) {
        if (value < 0) {
            throw new IllegalArgumentException(fieldName + " cannot be negative, got: " + value);
        }
        return value;
    }

    /**
     * Validates that the given value is within the specified range (inclusive).
     *
     * @param value     the value to validate
     * @param min       the minimum allowed value
     * @param max       the maximum allowed value
     * @param fieldName the name of the field being validated
     * @return the validated value
     * @throws IllegalArgumentException if the value is outside the range
     */
    public static double requireInRange(double value, double min, double max, String fieldName) {
        if (value < min || value > max) {
            throw new IllegalArgumentException(
                String.format("%s must be between %.2f and %.2f, got: %.2f", fieldName, min, max, value)
            );
        }
        return value;
    }

    /**
     * Validates that the given value is within the specified range (inclusive).
     *
     * @param value     the value to validate
     * @param min       the minimum allowed value
     * @param max       the maximum allowed value
     * @param fieldName the name of the field being validated
     * @return the validated value
     * @throws IllegalArgumentException if the value is outside the range
     */
    public static int requireInRange(int value, int min, int max, String fieldName) {
        if (value < min || value > max) {
            throw new IllegalArgumentException(
                String.format("%s must be between %d and %d, got: %d", fieldName, min, max, value)
            );
        }
        return value;
    }

    /**
     * Validates that the given age is a reasonable value for tax purposes.
     * Taxpayers must be at least 18 years old and not exceed 120 years.
     *
     * @param age the age to validate
     * @return the validated age
     * @throws IllegalArgumentException if age is invalid
     */
    public static int requireValidAge(int age) {
        if (age < 18 || age > 120) {
            throw new IllegalArgumentException("Age must be between 18 and 120, got: " + age);
        }
        return age;
    }

    /**
     * Validates a PAN (Permanent Account Number) format.
     * Format: 5 uppercase letters, 4 digits, 1 uppercase letter (e.g., ABCDE1234F)
     *
     * @param pan the PAN to validate
     * @return the validated PAN (uppercase)
     * @throws IllegalArgumentException if PAN format is invalid
     */
    public static String requireValidPAN(String pan) {
        requireNonBlank(pan, "PAN");
        String upperPan = pan.trim().toUpperCase();
        if (!PAN_PATTERN.matcher(upperPan).matches()) {
            throw new IllegalArgumentException(
                "Invalid PAN format. Expected: ABCDE1234F, got: " + pan
            );
        }
        return upperPan;
    }

    /**
     * Validates an Assessment Year format (e.g., 2024-25).
     *
     * @param assessmentYear the assessment year to validate
     * @return the validated assessment year
     * @throws IllegalArgumentException if format is invalid
     */
    public static String requireValidAssessmentYear(String assessmentYear) {
        requireNonBlank(assessmentYear, "Assessment Year");
        if (!ASSESSMENT_YEAR_PATTERN.matcher(assessmentYear).matches()) {
            throw new IllegalArgumentException(
                "Invalid Assessment Year format. Expected: YYYY-YY, got: " + assessmentYear
            );
        }
        return assessmentYear;
    }

    /**
     * Validates that the given confidence level is between 0.0 and 1.0.
     *
     * @param confidence the confidence level to validate
     * @param fieldName  the name of the field being validated
     * @return the validated confidence level
     * @throws IllegalArgumentException if confidence is outside valid range
     */
    public static double requireValidConfidence(double confidence, String fieldName) {
        if (confidence < 0.0 || confidence > 1.0) {
            throw new IllegalArgumentException(
                String.format("%s must be between 0.0 and 1.0, got: %.2f", fieldName, confidence)
            );
        }
        return confidence;
    }

    /**
     * Validates that the given score is between 0 and 100.
     *
     * @param score     the score to validate
     * @param fieldName the name of the field being validated
     * @return the validated score
     * @throws IllegalArgumentException if score is outside valid range
     */
    public static int requireValidScore(int score, String fieldName) {
        if (score < 0 || score > 100) {
            throw new IllegalArgumentException(
                String.format("%s must be between 0 and 100, got: %d", fieldName, score)
            );
        }
        return score;
    }
}
