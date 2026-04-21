/*
 * Copyright (c) 2026 Intelligent Tax Decision System
 * Licensed under the MIT License
 */
package com.taxsystem.model;

/**
 * Enumeration representing the verification status of a deduction claim.
 * Tracks the lifecycle of deduction claims from initial submission through
 * final verification.
 *
 * @author Intelligent Tax Decision System
 * @version 1.0.0
 * @since 2026-04-21
 */
public enum VerificationStatus {
    /**
     * Deduction has been claimed by the taxpayer but not yet verified.
     * Initial state when a claim is first submitted.
     */
    CLAIMED,

    /**
     * Deduction claim has been verified with supporting documentation.
     * Full amount has been approved for tax computation.
     */
    VERIFIED,

    /**
     * Deduction claim has been rejected due to:
     * <ul>
     *   <li>Insufficient proof</li>
     *   <li>Exceeds statutory limit</li>
     *   <li>Not applicable to taxpayer's regime</li>
     *   <li>Fraudulent claim detected</li>
     * </ul>
     */
    REJECTED,

    /**
     * Deduction claim partially verified. A portion of the claimed
     * amount has been approved, remainder rejected or capped.
     * Example: Claimed ₹2L under 80C, but limit is ₹1.5L.
     */
    PARTIAL,

    /**
     * Deduction is pending verification (alias for engine compatibility).
     */
    PENDING_VERIFICATION,

    /**
     * Proof is required for verification (alias for engine compatibility).
     */
    PROOF_REQUIRED,

    /**
     * Deduction is not applicable to the selected regime.
     */
    NOT_APPLICABLE,

    /**
     * Deduction section is not yet implemented in the system.
     */
    NOT_IMPLEMENTED
}
