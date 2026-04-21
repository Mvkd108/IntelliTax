/*
 * Copyright (c) 2026 Intelligent Tax Decision System
 * Licensed under the MIT License
 */
package com.taxsystem.service;

import java.util.Collections;
import java.util.List;
import java.util.Objects;

/**
 * Immutable result object containing the validation outcome for a
 * NormalizedTaxProfile. Used by {@link TaxDecisionService#validateProfile}
 * to communicate validation status.
 *
 * <p>The result indicates whether the profile is valid, and if not,
 * provides detailed error and warning information.</p>
 *
 * <p>All collections are wrapped in unmodifiable views to ensure
 * immutability and thread-safety.</p>
 *
 * @author Intelligent Tax Decision System
 * @version 1.0.0
 * @since 2026-04-21
 * @see TaxDecisionService
 * @see ValidationError
 * @see ValidationWarning
 */
public final class ValidationResult {

    private final boolean valid;
    private final List<ValidationError> errors;
    private final List<ValidationWarning> warnings;

    /**
     * Creates a new ValidationResult using the builder pattern.
     *
     * @param builder the builder containing all field values
     */
    private ValidationResult(Builder builder) {
        this.errors = builder.errors != null
            ? Collections.unmodifiableList(List.copyOf(builder.errors))
            : Collections.emptyList();
        
        this.warnings = builder.warnings != null
            ? Collections.unmodifiableList(List.copyOf(builder.warnings))
            : Collections.emptyList();
        
        // A profile is valid only if there are no errors
        // Warnings don't invalidate the profile
        this.valid = errors == null || errors.isEmpty();
    }

    /**
     * Returns whether the profile is valid.
     * A profile is considered valid if it has no validation errors.
     * Warnings do not affect validity.
     *
     * @return true if valid (no errors), false otherwise
     */
    public boolean isValid() {
        return valid;
    }

    /**
     * Returns an unmodifiable list of validation errors.
     * Errors indicate critical issues that prevent processing.
     *
     * @return list of errors (never null, may be empty)
     */
    public List<ValidationError> getErrors() {
        return errors;
    }

    /**
     * Returns an unmodifiable list of validation warnings.
     * Warnings indicate potential issues but don't prevent processing.
     *
     * @return list of warnings (never null, may be empty)
     */
    public List<ValidationWarning> getWarnings() {
        return warnings;
    }

    /**
     * Returns the number of validation errors.
     *
     * @return error count
     */
    public int getErrorCount() {
        return errors.size();
    }

    /**
     * Returns the number of validation warnings.
     *
     * @return warning count
     */
    public int getWarningCount() {
        return warnings.size();
    }

    /**
     * Checks if there are any validation errors.
     *
     * @return true if errors exist
     */
    public boolean hasErrors() {
        return !errors.isEmpty();
    }

    /**
     * Checks if there are any validation warnings.
     *
     * @return true if warnings exist
     */
    public boolean hasWarnings() {
        return !warnings.isEmpty();
    }

    /**
     * Checks if there are any issues (errors or warnings).
     *
     * @return true if either errors or warnings exist
     */
    public boolean hasIssues() {
        return !errors.isEmpty() || !warnings.isEmpty();
    }

    /**
     * Gets all error messages as a single concatenated string.
     *
     * @return concatenated error messages, or empty string if no errors
     */
    public String getAllErrorMessages() {
        if (errors.isEmpty()) {
            return "";
        }
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < errors.size(); i++) {
            ValidationError error = errors.get(i);
            sb.append(String.format("[%s] %s: %s",
                error.getErrorCode(), error.getField(), error.getMessage()));
            if (i < errors.size() - 1) {
                sb.append("; ");
            }
        }
        return sb.toString();
    }

    /**
     * Gets all warning messages as a single concatenated string.
     *
     * @return concatenated warning messages, or empty string if no warnings
     */
    public String getAllWarningMessages() {
        if (warnings.isEmpty()) {
            return "";
        }
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < warnings.size(); i++) {
            ValidationWarning warning = warnings.get(i);
            sb.append(String.format("[%s] %s: %s",
                warning.getWarningCode(), warning.getField(), warning.getMessage()));
            if (i < warnings.size() - 1) {
                sb.append("; ");
            }
        }
        return sb.toString();
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof ValidationResult that)) return false;
        return valid == that.valid &&
               Objects.equals(errors, that.errors) &&
               Objects.equals(warnings, that.warnings);
    }

    @Override
    public int hashCode() {
        return Objects.hash(valid, errors, warnings);
    }

    @Override
    public String toString() {
        return String.format(
            "ValidationResult{valid=%s, errors=%d, warnings=%d}",
            valid, errors.size(), warnings.size()
        );
    }

    /**
     * Creates a successful validation result with no errors or warnings.
     *
     * @return a valid ValidationResult
     */
    public static ValidationResult success() {
        return new Builder().build();
    }

    /**
     * Creates a validation result with a single error.
     *
     * @param field the field with the error
     * @param errorCode the error code
     * @param message the error message
     * @return an invalid ValidationResult with one error
     */
    public static ValidationResult error(String field, String errorCode, String message) {
        return new Builder()
            .addError(new ValidationError(field, errorCode, message))
            .build();
    }

    /**
     * Builder for creating ValidationResult instances.
     */
    public static class Builder {
        private List<ValidationError> errors;
        private List<ValidationWarning> warnings;

        /**
         * Sets the list of validation errors.
         *
         * @param errors list of errors
         * @return this builder
         */
        public Builder errors(List<ValidationError> errors) {
            this.errors = errors;
            return this;
        }

        /**
         * Adds a single validation error.
         *
         * @param error the error to add
         * @return this builder
         */
        public Builder addError(ValidationError error) {
            if (this.errors == null) {
                this.errors = new java.util.ArrayList<>();
            }
            this.errors.add(error);
            return this;
        }

        /**
         * Sets the list of validation warnings.
         *
         * @param warnings list of warnings
         * @return this builder
         */
        public Builder warnings(List<ValidationWarning> warnings) {
            this.warnings = warnings;
            return this;
        }

        /**
         * Adds a single validation warning.
         *
         * @param warning the warning to add
         * @return this builder
         */
        public Builder addWarning(ValidationWarning warning) {
            if (this.warnings == null) {
                this.warnings = new java.util.ArrayList<>();
            }
            this.warnings.add(warning);
            return this;
        }

        /**
         * Builds and returns the ValidationResult.
         *
         * @return a new immutable ValidationResult
         */
        public ValidationResult build() {
            return new ValidationResult(this);
        }
    }
}
