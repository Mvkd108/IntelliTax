/*
 * Copyright (c) 2026 Intelligent Tax Decision System
 * Licensed under the MIT License
 */
package com.taxsystem.model;

import java.util.Objects;

/**
 * Represents a single deduction claim under a specific section
 * of the Income Tax Act (e.g., 80C, 80D, 80CCD).
 *
 * <p>Deduction claims go through a lifecycle:
 * {@link VerificationStatus#CLAIMED} → {@link VerificationStatus#VERIFIED}
 * or {@link VerificationStatus#PARTIAL} or {@link VerificationStatus#REJECTED}</p>
 *
 * @author Intelligent Tax Decision System
 * @version 1.0.0
 * @since 2026-04-21
 */
public class DeductionClaim {

    private final String section;
    private final double claimedAmount;
    private double verifiedAmount;
    private double allowedAmount;
    private final boolean hasProof;
    private final String proofType;
    private VerificationStatus verificationStatus;
    private String rejectionReason;

    /**
     * Creates a new DeductionClaim using the builder pattern.
     *
     * @param builder the builder containing all field values
     * @throws IllegalArgumentException if any parameter is invalid
     */
    private DeductionClaim(Builder builder) {
        this.section = Validations.requireNonBlank(builder.section, "section");
        this.claimedAmount = Validations.requireNonNegative(builder.claimedAmount, "claimedAmount");
        this.verifiedAmount = Validations.requireNonNegative(builder.verifiedAmount, "verifiedAmount");
        this.allowedAmount = Validations.requireNonNegative(builder.allowedAmount, "allowedAmount");
        this.hasProof = builder.hasProof;
        this.proofType = builder.proofType != null ? builder.proofType : "";
        this.verificationStatus = Validations.requireNonNull(builder.verificationStatus, "verificationStatus");

        // Validate logical constraints
        if (this.verifiedAmount > this.claimedAmount) {
            throw new IllegalArgumentException(
                String.format("Verified amount (%.2f) cannot exceed claimed amount (%.2f)",
                    this.verifiedAmount, this.claimedAmount)
            );
        }
        if (this.allowedAmount > this.verifiedAmount) {
            throw new IllegalArgumentException(
                String.format("Allowed amount (%.2f) cannot exceed verified amount (%.2f)",
                    this.allowedAmount, this.verifiedAmount)
            );
        }

        // Validate proof consistency
        if (this.verificationStatus == VerificationStatus.VERIFIED && !this.hasProof) {
            throw new IllegalArgumentException(
                "Cannot have VERIFIED status without proof documentation"
            );
        }
    }

    /**
     * Returns the section under which deduction is claimed.
     * Examples: "80C", "80D", "80CCD(1B)", "80CCD(2)"
     *
     * @return section code
     */
    public String getSection() {
        return section;
    }

    /**
     * Alias for getSection() - returns section code.
     *
     * @return section code
     */
    public String getSectionCode() {
        return section;
    }

    /**
     * Alias for isHasProof() - checks if proof is available.
     *
     * @return true if proof exists
     */
    public boolean hasProof() {
        return hasProof;
    }

    /**
     * Returns the amount claimed by the taxpayer.
     *
     * @return claimed amount
     */
    public double getClaimedAmount() {
        return claimedAmount;
    }

    /**
     * Returns the amount verified with supporting documentation.
     *
     * @return verified amount
     */
    public double getVerifiedAmount() {
        return verifiedAmount;
    }

    /**
     * Returns the amount allowed after applying statutory limits.
     * This may be less than verified amount due to caps (e.g., 80C limit of ₹1.5L).
     *
     * @return allowed amount
     */
    public double getAllowedAmount() {
        return allowedAmount;
    }

    /**
     * Returns whether proof documentation is available.
     *
     * @return true if proof exists
     */
    public boolean isHasProof() {
        return hasProof;
    }

    /**
     * Returns the type of proof documentation.
     *
     * @return proof type description (e.g., "Investment Receipt", "Insurance Policy")
     */
    public String getProofType() {
        return proofType;
    }

    /**
     * Returns the current verification status.
     *
     * @return verification status
     */
    public VerificationStatus getVerificationStatus() {
        return verificationStatus;
    }

    /**
     * Returns the disallowed amount (claimed - allowed).
     *
     * @return disallowed amount
     */
    public double getDisallowedAmount() {
        return claimedAmount - allowedAmount;
    }

    /**
     * Checks if the claim is fully verified and allowed.
     *
     * @return true if status is VERIFIED and fully allowed
     */
    public boolean isFullyAllowed() {
        return verificationStatus == VerificationStatus.VERIFIED &&
               allowedAmount == claimedAmount;
    }

    /**
     * Returns the rejection reason if status is REJECTED.
     *
     * @return rejection reason, or null if not rejected
     */
    public String getRejectionReason() {
        if (verificationStatus == VerificationStatus.REJECTED) {
            if (rejectionReason != null) {
                return rejectionReason;
            }
            if (!hasProof) {
                return "Proof documentation not provided";
            }
            if (verifiedAmount == 0) {
                return "Claim could not be verified";
            }
            return "Claim exceeds statutory limit or eligibility criteria";
        }
        return rejectionReason;
    }

    /**
     * Sets the allowed amount after verification.
     *
     * @param allowedAmount the allowed amount
     */
    public void setAllowedAmount(double allowedAmount) {
        this.allowedAmount = allowedAmount;
    }

    /**
     * Sets the verification status.
     *
     * @param verificationStatus the verification status
     */
    public void setVerificationStatus(VerificationStatus verificationStatus) {
        this.verificationStatus = verificationStatus;
    }

    /**
     * Sets the rejection reason.
     *
     * @param rejectionReason the rejection reason
     */
    public void setRejectionReason(String rejectionReason) {
        this.rejectionReason = rejectionReason;
    }

    /**
     * Sets the verified amount.
     *
     * @param verifiedAmount the verified amount
     */
    public void setVerifiedAmount(double verifiedAmount) {
        this.verifiedAmount = verifiedAmount;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof DeductionClaim that)) return false;
        return Double.compare(that.claimedAmount, claimedAmount) == 0 &&
               Objects.equals(section, that.section) &&
               verificationStatus == that.verificationStatus;
    }

    @Override
    public int hashCode() {
        return Objects.hash(section, claimedAmount, verificationStatus);
    }

    @Override
    public String toString() {
        return String.format(
            "DeductionClaim{section='%s', claimed=%.2f, allowed=%.2f, status=%s}",
            section, claimedAmount, allowedAmount, verificationStatus
        );
    }

    /**
     * Builder for creating DeductionClaim instances.
     */
    public static class Builder {
        private String section;
        private double claimedAmount;
        private double verifiedAmount;
        private double allowedAmount;
        private boolean hasProof;
        private String proofType;
        private VerificationStatus verificationStatus = VerificationStatus.CLAIMED;

        public Builder section(String section) {
            this.section = section;
            return this;
        }

        public Builder claimedAmount(double claimedAmount) {
            this.claimedAmount = claimedAmount;
            return this;
        }

        public Builder verifiedAmount(double verifiedAmount) {
            this.verifiedAmount = verifiedAmount;
            return this;
        }

        public Builder allowedAmount(double allowedAmount) {
            this.allowedAmount = allowedAmount;
            return this;
        }

        public Builder hasProof(boolean hasProof) {
            this.hasProof = hasProof;
            return this;
        }

        public Builder proofType(String proofType) {
            this.proofType = proofType;
            return this;
        }

        public Builder verificationStatus(VerificationStatus verificationStatus) {
            this.verificationStatus = verificationStatus;
            return this;
        }

        public DeductionClaim build() {
            return new DeductionClaim(this);
        }
    }
}
