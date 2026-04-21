/*
 * Copyright (c) 2026 Intelligent Tax Decision System
 * Licensed under the MIT License
 */
package com.taxsystem.model;

import java.util.List;
import java.util.Collections;
import java.util.Objects;

/**
 * Represents the overall verification status for all deduction claims.
 * Aggregates individual {@link DeductionClaim} statuses and provides
 * summary statistics.
 *
 * <p>This class provides:
 * <ul>
 *   <li>Overall status based on all claims</li>
 *   <li>Total amounts (claimed, verified, rejected)</li>
 *   <li>Breakdown of individual claims</li>
 * </ul></p>
 *
 * @author Intelligent Tax Decision System
 * @version 1.0.0
 * @since 2026-04-21
 */
public final class DeductionVerificationStatus {

    private final VerificationStatus overallStatus;
    private final List<DeductionClaim> claims;
    private final double totalClaimedAmount;
    private final double totalVerifiedAmount;
    private final double totalRejectedAmount;
    private final double totalAllowedAmount;

    /**
     * Creates a new DeductionVerificationStatus using the builder pattern.
     *
     * @param builder the builder containing all field values
     */
    private DeductionVerificationStatus(Builder builder) {
        this.claims = builder.claims != null
            ? List.copyOf(builder.claims)
            : List.of();

        // Compute totals from claims
        double claimed = 0, verified = 0, rejected = 0, allowed = 0;
        for (DeductionClaim claim : this.claims) {
            claimed += claim.getClaimedAmount();
            verified += claim.getVerifiedAmount();
            allowed += claim.getAllowedAmount();

            if (claim.getVerificationStatus() == VerificationStatus.REJECTED) {
                rejected += claim.getClaimedAmount();
            } else if (claim.getVerificationStatus() == VerificationStatus.PARTIAL) {
                rejected += (claim.getClaimedAmount() - claim.getAllowedAmount());
            }
        }

        this.totalClaimedAmount = claimed;
        this.totalVerifiedAmount = verified;
        this.totalRejectedAmount = rejected;
        this.totalAllowedAmount = allowed;

        // Determine overall status
        this.overallStatus = builder.overallStatus != null
            ? builder.overallStatus
            : computeOverallStatus();
    }

    /**
     * Returns the overall verification status.
     *
     * @return overall status
     */
    public VerificationStatus getOverallStatus() {
        return overallStatus;
    }

    /**
     * Returns an unmodifiable list of all deduction claims.
     *
     * @return list of claims
     */
    public List<DeductionClaim> getClaims() {
        return claims;
    }

    /**
     * Returns the total claimed amount across all claims.
     *
     * @return total claimed
     */
    public double getTotalClaimedAmount() {
        return totalClaimedAmount;
    }

    /**
     * Returns the total verified amount across all claims.
     *
     * @return total verified
     */
    public double getTotalVerifiedAmount() {
        return totalVerifiedAmount;
    }

    /**
     * Returns the total rejected amount across all claims.
     *
     * @return total rejected
     */
    public double getTotalRejectedAmount() {
        return totalRejectedAmount;
    }

    /**
     * Returns the total allowed amount across all claims.
     *
     * @return total allowed
     */
    public double getTotalAllowedAmount() {
        return totalAllowedAmount;
    }

    /**
     * Returns the verification success rate (verified / claimed).
     *
     * @return success rate (0.0 to 1.0), or 1.0 if no claims
     */
    public double getVerificationSuccessRate() {
        if (totalClaimedAmount == 0) {
            return 1.0;
        }
        return totalVerifiedAmount / totalClaimedAmount;
    }

    /**
     * Returns the number of claims.
     *
     * @return claim count
     */
    public int getClaimCount() {
        return claims.size();
    }

    /**
     * Returns the number of verified claims.
     *
     * @return verified claim count
     */
    public long getVerifiedCount() {
        return claims.stream()
            .filter(c -> c.getVerificationStatus() == VerificationStatus.VERIFIED)
            .count();
    }

    /**
     * Returns the number of rejected claims.
     *
     * @return rejected claim count
     */
    public long getRejectedCount() {
        return claims.stream()
            .filter(c -> c.getVerificationStatus() == VerificationStatus.REJECTED)
            .count();
    }

    /**
     * Checks if all claims are verified.
     *
     * @return true if all claims have VERIFIED status
     */
    public boolean isAllVerified() {
        return claims.stream()
            .allMatch(c -> c.getVerificationStatus() == VerificationStatus.VERIFIED);
    }

    /**
     * Computes the overall status based on individual claim statuses.
     *
     * @return computed overall status
     */
    private VerificationStatus computeOverallStatus() {
        if (claims.isEmpty()) {
            return VerificationStatus.CLAIMED;
        }

        boolean allVerified = true;
        boolean anyRejected = false;
        boolean anyPartial = false;

        for (DeductionClaim claim : claims) {
            switch (claim.getVerificationStatus()) {
                case REJECTED -> anyRejected = true;
                case PARTIAL -> anyPartial = true;
                case CLAIMED -> allVerified = false;
                case VERIFIED -> { /* no action */ }
            }
        }

        if (anyRejected && allVerified) {
            return VerificationStatus.REJECTED;
        } else if (anyPartial || (anyRejected && !allVerified)) {
            return VerificationStatus.PARTIAL;
        } else if (allVerified) {
            return VerificationStatus.VERIFIED;
        } else {
            return VerificationStatus.CLAIMED;
        }
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof DeductionVerificationStatus that)) return false;
        return Double.compare(that.totalClaimedAmount, totalClaimedAmount) == 0 &&
               Double.compare(that.totalAllowedAmount, totalAllowedAmount) == 0 &&
               overallStatus == that.overallStatus;
    }

    @Override
    public int hashCode() {
        return Objects.hash(overallStatus, totalClaimedAmount, totalAllowedAmount);
    }

    @Override
    public String toString() {
        return String.format(
            "DeductionVerificationStatus{overall=%s, claims=%d, " +
            "claimed=%.2f, allowed=%.2f, rejected=%.2f}",
            overallStatus, claims.size(), totalClaimedAmount,
            totalAllowedAmount, totalRejectedAmount
        );
    }

    /**
     * Builder for creating DeductionVerificationStatus instances.
     */
    public static class Builder {
        private List<DeductionClaim> claims;
        private VerificationStatus overallStatus;

        public Builder claims(List<DeductionClaim> claims) {
            this.claims = claims;
            return this;
        }

        public Builder overallStatus(VerificationStatus overallStatus) {
            this.overallStatus = overallStatus;
            return this;
        }

        public DeductionVerificationStatus build() {
            return new DeductionVerificationStatus(this);
        }
    }
}
