package com.taxsystem.engine;

import com.taxsystem.model.DeductionClaim;
import com.taxsystem.model.DeductionVerificationStatus;

import java.math.BigDecimal;

/**
 * Processor for Section 80D - Health Insurance Premium deductions.
 * 
 * Section 80D provides deduction for:
 * - Health insurance premium paid for self, spouse, and dependent children
 * - Health insurance premium paid for parents
 * - Preventive health check-up expenses (within the limits)
 * 
 * Limits:
 * - Self + Family (non-senior): Up to Rs. 25,000
 * - Self + Family (senior citizen): Up to Rs. 50,000
 * - Parents (non-senior): Up to Rs. 25,000
 * - Parents (senior citizen): Up to Rs. 50,000
 * - Total maximum: Rs. 1,00,000
 * - Preventive health check-up: Up to Rs. 5,000 (within above limits)
 */
public class Section80DProcessor {

    // Maximum limits for different categories
    public static final BigDecimal SELF_NON_SENIOR_LIMIT = new BigDecimal("25000");
    public static final BigDecimal SELF_SENIOR_LIMIT = new BigDecimal("50000");
    public static final BigDecimal PARENTS_NON_SENIOR_LIMIT = new BigDecimal("25000");
    public static final BigDecimal PARENTS_SENIOR_LIMIT = new BigDecimal("50000");
    public static final BigDecimal TOTAL_MAX_LIMIT = new BigDecimal("100000");
    public static final BigDecimal PREVENTIVE_CHECKUP_LIMIT = new BigDecimal("5000");

    /**
     * Calculates the total 80D deduction based on self and parents claims.
     *
     * @param selfClaim      Claim for self, spouse, and dependent children
     * @param parentsClaim   Claim for parents
     * @param selfSenior     Whether self is a senior citizen (60+ years)
     * @param parentsSenior  Whether parents are senior citizens (60+ years)
     * @return Total allowed deduction under 80D
     */
    public BigDecimal calculate80DDeduction(DeductionClaim selfClaim, DeductionClaim parentsClaim, 
                                             boolean selfSenior, boolean parentsSenior) {
        BigDecimal selfLimit = selfSenior ? SELF_SENIOR_LIMIT : SELF_NON_SENIOR_LIMIT;
        BigDecimal parentsLimit = parentsSenior ? PARENTS_SENIOR_LIMIT : PARENTS_NON_SENIOR_LIMIT;

        BigDecimal selfDeduction = calculateSelfDeduction(selfClaim, selfLimit);
        BigDecimal parentsDeduction = calculateParentsDeduction(parentsClaim, parentsLimit);

        BigDecimal totalDeduction = selfDeduction.add(parentsDeduction);
        
        // Apply overall cap
        return totalDeduction.min(TOTAL_MAX_LIMIT);
    }

    /**
     * Calculates the deduction for self, spouse, and dependent children.
     *
     * @param claim  The deduction claim
     * @param limit  The applicable limit based on age
     * @return Allowed deduction amount
     */
    public BigDecimal calculateSelfDeduction(DeductionClaim claim, BigDecimal limit) {
        if (claim == null || claim.getClaimedAmount() == null) {
            return BigDecimal.ZERO;
        }

        BigDecimal claimed = claim.getClaimedAmount();
        
        // Separate preventive check-up amount if specified
        BigDecimal preventiveAmount = claim.getPreventiveCheckupAmount() != null 
            ? claim.getPreventiveCheckupAmount() 
            : BigDecimal.ZERO;
        
        BigDecimal insurancePremium = claimed.subtract(preventiveAmount);
        
        // Apply preventive check-up cap
        BigDecimal allowedPreventive = preventiveAmount.min(PREVENTIVE_CHECKUP_LIMIT);
        
        // Calculate total with preventive within overall limit
        BigDecimal totalWithoutCap = insurancePremium.add(allowedPreventive);
        BigDecimal allowedTotal = totalWithoutCap.min(limit);
        
        // Update claim status
        if (allowedTotal.compareTo(claimed) < 0) {
            claim.setAllowedAmount(allowedTotal);
            claim.setVerificationStatus(DeductionVerificationStatus.PARTIALLY_APPROVED);
        } else {
            claim.setAllowedAmount(allowedTotal);
            claim.setVerificationStatus(DeductionVerificationStatus.VERIFIED);
        }
        
        return allowedTotal;
    }
    
    /**
     * Calculates the deduction for parents.
     *
     * @param claim  The deduction claim for parents
     * @param limit  The applicable limit based on parents' age
     * @return Allowed deduction amount
     */
    public BigDecimal calculateParentsDeduction(DeductionClaim claim, BigDecimal limit) {
        if (claim == null || claim.getClaimedAmount() == null) {
            return BigDecimal.ZERO;
        }

        BigDecimal claimed = claim.getClaimedAmount();
        
        // Separate preventive check-up amount if specified
        BigDecimal preventiveAmount = claim.getPreventiveCheckupAmount() != null 
            ? claim.getPreventiveCheckupAmount() 
            : BigDecimal.ZERO;
        
        BigDecimal insurancePremium = claimed.subtract(preventiveAmount);
        
        // Apply preventive check-up cap
        BigDecimal allowedPreventive = preventiveAmount.min(PREVENTIVE_CHECKUP_LIMIT);
        
        // Calculate total with preventive within overall limit
        BigDecimal totalWithoutCap = insurancePremium.add(allowedPreventive);
        BigDecimal allowedTotal = totalWithoutCap.min(limit);
        
        // Update claim status
        if (allowedTotal.compareTo(claimed) < 0) {
            claim.setAllowedAmount(allowedTotal);
            claim.setVerificationStatus(DeductionVerificationStatus.PARTIALLY_APPROVED);
        } else {
            claim.setAllowedAmount(allowedTotal);
            claim.setVerificationStatus(DeductionVerificationStatus.VERIFIED);
        }
        
        return allowedTotal;
    }

    /**
     * Processes a list of 80D claims and applies appropriate limits.
     * 
     * @param selfClaims     Claims for self/family
     * @param parentsClaims  Claims for parents
     * @param selfSenior     Whether taxpayer is senior citizen
     * @param parentsSenior  Whether parents are senior citizens
     * @return Total allowed deduction
     */
    public BigDecimal process80DClaims(DeductionClaim selfClaims, DeductionClaim parentsClaims,
                                        boolean selfSenior, boolean parentsSenior) {
        return calculate80DDeduction(selfClaims, parentsClaims, selfSenior, parentsSenior);
    }

    /**
     * Validates if the claimed amount is within section limits.
     *
     * @param claimed        The claimed amount
     * @param selfSenior     Whether taxpayer is senior citizen
     * @param parentsSenior  Whether parents are senior citizens
     * @return Validation result with allowed amount
     */
    public ValidationResult validate80DClaim(BigDecimal claimed, boolean selfSenior, boolean parentsSenior) {
        if (claimed == null || claimed.compareTo(BigDecimal.ZERO) <= 0) {
            return ValidationResult.invalid("INVALID_AMOUNT", "Claimed amount must be greater than zero");
        }

        BigDecimal maxPossibleLimit;
        if (selfSenior && parentsSenior) {
            maxPossibleLimit = SELF_SENIOR_LIMIT.add(PARENTS_SENIOR_LIMIT);
        } else if (selfSenior) {
            maxPossibleLimit = SELF_SENIOR_LIMIT.add(PARENTS_NON_SENIOR_LIMIT);
        } else if (parentsSenior) {
            maxPossibleLimit = SELF_NON_SENIOR_LIMIT.add(PARENTS_SENIOR_LIMIT);
        } else {
            maxPossibleLimit = SELF_NON_SENIOR_LIMIT.add(PARENTS_NON_SENIOR_LIMIT);
        }

        maxPossibleLimit = maxPossibleLimit.min(TOTAL_MAX_LIMIT);

        if (claimed.compareTo(maxPossibleLimit) > 0) {
            return ValidationResult.partiallyApproved(maxPossibleLimit,
                "Claim exceeds maximum 80D limit of " + maxPossibleLimit);
        }

        return ValidationResult.verified(claimed);
    }

    /**
     * Gets the applicable limit for self based on age.
     */
    public BigDecimal getSelfLimit(boolean isSenior) {
        return isSenior ? SELF_SENIOR_LIMIT : SELF_NON_SENIOR_LIMIT;
    }

    /**
     * Gets the applicable limit for parents based on their age.
     */
    public BigDecimal getParentsLimit(boolean isSenior) {
        return isSenior ? PARENTS_SENIOR_LIMIT : PARENTS_NON_SENIOR_LIMIT;
    }

    /**
     * Checks if the total 80D deduction is at maximum capacity.
     */
    public boolean isAtMaxCapacity(BigDecimal currentDeduction) {
        return currentDeduction.compareTo(TOTAL_MAX_LIMIT) >= 0;
    }

    /**
     * Calculates remaining capacity under 80D.
     */
    public BigDecimal getRemainingCapacity(BigDecimal currentDeduction) {
        BigDecimal remaining = TOTAL_MAX_LIMIT.subtract(currentDeduction != null ? currentDeduction : BigDecimal.ZERO);
        return remaining.compareTo(BigDecimal.ZERO) > 0 ? remaining : BigDecimal.ZERO;
    }
}
