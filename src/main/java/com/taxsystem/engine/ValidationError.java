package com.taxsystem.engine;

import com.taxsystem.model.DeductionClaim;
import com.taxsystem.model.ErrorSeverity;

/**
 * Represents a validation error for a deduction claim.
 */
public class ValidationError {

    private final DeductionClaim claim;
    private final String errorCode;
    private final String errorMessage;
    private final ErrorSeverity severity;

    public ValidationError(DeductionClaim claim, String errorCode, String errorMessage, ErrorSeverity severity) {
        this.claim = claim;
        this.errorCode = errorCode;
        this.errorMessage = errorMessage;
        this.severity = severity != null ? severity : ErrorSeverity.ERROR;
    }

    // Getters
    public DeductionClaim getClaim() {
        return claim;
    }

    public String getErrorCode() {
        return errorCode;
    }

    public String getErrorMessage() {
        return errorMessage;
    }

    public ErrorSeverity getSeverity() {
        return severity;
    }

    public boolean isError() {
        return severity == ErrorSeverity.ERROR;
    }

    public boolean isWarning() {
        return severity == ErrorSeverity.WARNING;
    }

    @Override
    public String toString() {
        String claimInfo = claim != null ? " [Section " + claim.getSectionCode() + ", Amount " + claim.getClaimedAmount() + "]" : "";
        return "ValidationError{" +
            "code='" + errorCode + '\'' +
            ", message='" + errorMessage + '\'' +
            ", severity=" + severity +
            claimInfo +
            '}';
    }
}
