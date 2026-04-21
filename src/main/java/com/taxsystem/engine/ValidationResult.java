package com.taxsystem.engine;

import com.taxsystem.model.DeductionVerificationStatus;

import java.math.BigDecimal;

/**
 * Result of single deduction validation.
 */
public class ValidationResult {

    private final boolean valid;
    private final DeductionVerificationStatus status;
    private final String errorCode;
    private final String errorMessage;
    private final BigDecimal allowedAmount;

    private ValidationResult(boolean valid, DeductionVerificationStatus status, String errorCode, 
                             String errorMessage, BigDecimal allowedAmount) {
        this.valid = valid;
        this.status = status;
        this.errorCode = errorCode;
        this.errorMessage = errorMessage;
        this.allowedAmount = allowedAmount != null ? allowedAmount : BigDecimal.ZERO;
    }

    // Factory methods for creating validation results

    public static ValidationResult verified(BigDecimal allowedAmount) {
        return new ValidationResult(true, DeductionVerificationStatus.VERIFIED, null, null, allowedAmount);
    }

    public static ValidationResult pending(String reason) {
        return new ValidationResult(true, DeductionVerificationStatus.PENDING_VERIFICATION, 
            "PENDING", reason, BigDecimal.ZERO);
    }

    public static ValidationResult partiallyApproved(BigDecimal allowedAmount, String reason) {
        return new ValidationResult(true, DeductionVerificationStatus.PARTIALLY_APPROVED, 
            "PARTIAL", reason, allowedAmount);
    }

    public static ValidationResult invalid(String errorCode, String errorMessage) {
        return new ValidationResult(false, DeductionVerificationStatus.REJECTED, 
            errorCode, errorMessage, BigDecimal.ZERO);
    }

    public static ValidationResult insufficientProof(BigDecimal allowedAmount) {
        return new ValidationResult(true, DeductionVerificationStatus.PROOF_REQUIRED, 
            "PROOF_REQUIRED", "Insufficient proof provided", allowedAmount);
    }

    // Getters
    public boolean isValid() {
        return valid;
    }

    public DeductionVerificationStatus getStatus() {
        return status;
    }

    public String getErrorCode() {
        return errorCode;
    }

    public String getErrorMessage() {
        return errorMessage;
    }

    public BigDecimal getAllowedAmount() {
        return allowedAmount;
    }

    @Override
    public String toString() {
        return "ValidationResult{" +
            "valid=" + valid +
            ", status=" + status +
            ", errorCode='" + errorCode + '\'' +
            ", errorMessage='" + errorMessage + '\'' +
            ", allowedAmount=" + allowedAmount +
            '}';
    }
}
