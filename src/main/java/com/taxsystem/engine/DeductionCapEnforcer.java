package com.taxsystem.engine;

import com.taxsystem.model.DeductionClaim;
import com.taxsystem.model.VerificationStatus;
import com.taxsystem.rules.DeductionRule;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.*;

/**
 * Enforces deduction caps and handles aggregate limits.
 * 
 * Responsible for:
 * - Applying section-specific limits
 * - Handling aggregate caps (like 80CCE)
 * - Pro-rata reduction when claims exceed limits
 * - Marking partial approvals correctly
 */
public class DeductionCapEnforcer {

    // Aggregate limits
    public static final BigDecimal SECTION_80CCE_LIMIT = new BigDecimal("150000");
    public static final BigDecimal SECTION_80D_TOTAL_LIMIT = new BigDecimal("100000");

    /**
     * Enforces all caps on deduction claims based on applicable rules.
     *
     * @param claims List of deduction claims
     * @param rules  Map of section codes to deduction rules
     * @return List of claims with enforced caps
     */
    public List<DeductionClaim> enforceCaps(List<DeductionClaim> claims, Map<String, DeductionRule> rules) {
        if (claims == null || claims.isEmpty()) {
            return new ArrayList<>();
        }
        List<DeductionClaim> result = new ArrayList<>(claims);
        for (DeductionClaim claim : result) {
            DeductionRule rule = rules.get(claim.getSectionCode());
            if (rule == null) {
                claim.setVerificationStatus(VerificationStatus.CLAIMED);
                claim.setAllowedAmount(0);
                continue;
            }
            double allowed = Math.min(claim.getClaimedAmount(), rule.getMaxLimit().doubleValue());
            claim.setAllowedAmount(allowed);
            claim.setVerifiedAmount(allowed);
            claim.setVerificationStatus(allowed < claim.getClaimedAmount() ? VerificationStatus.PARTIAL : VerificationStatus.VERIFIED);
        }
        return handle80CCECap(result);
    }

    /**
     * Applies a section-specific cap to a group of claims.
     * Uses priority-based reduction if total exceeds cap.
     *
     * @param claims   List of claims for the section
     * @param maxLimit Maximum allowed for this section
     * @return Claims with enforced cap
     */
    private List<DeductionClaim> applySectionCap(List<DeductionClaim> claims, BigDecimal maxLimit) {
        BigDecimal totalClaimed = claims.stream()
            .map(c -> BigDecimal.valueOf(c.getClaimedAmount()))
            .reduce(BigDecimal.ZERO, BigDecimal::add);

        if (totalClaimed.compareTo(maxLimit) <= 0) {
            // All claims fit within limit
            for (DeductionClaim claim : claims) {
                if (claim.getAllowedAmount() == 0) {
                    claim.setAllowedAmount(claim.getClaimedAmount());
                    claim.setVerificationStatus(VerificationStatus.VERIFIED);
                }
            }
            return claims;
        }

        // Need to reduce claims proportionally
        BigDecimal reductionRatio = maxLimit.divide(totalClaimed, 10, RoundingMode.HALF_UP);
        BigDecimal totalAllocated = BigDecimal.ZERO;

        for (int i = 0; i < claims.size(); i++) {
            DeductionClaim claim = claims.get(i);
            BigDecimal claimed = BigDecimal.valueOf(claim.getClaimedAmount());
            
            BigDecimal allowed;
            if (i == claims.size() - 1) {
                // Last claim gets the remainder to avoid rounding issues
                allowed = maxLimit.subtract(totalAllocated);
            } else {
                allowed = claimed.multiply(reductionRatio).setScale(0, RoundingMode.HALF_UP);
                totalAllocated = totalAllocated.add(allowed);
            }

            claim.setAllowedAmount(allowed.max(BigDecimal.ZERO).doubleValue());
            
            if (allowed.compareTo(claimed) < 0) {
                claim.setVerificationStatus(VerificationStatus.PARTIAL);
                claim.setRejectionReason("Section limit exceeded. Reduced proportionally.");
            } else {
                claim.setVerificationStatus(VerificationStatus.VERIFIED);
            }
        }

        return claims;
    }

    /**
     * Handles the 80CCE aggregate cap (1.5L limit across 80C, 80CCC, 80CCD(1)).
     *
     * @param claims All deduction claims
     * @return Claims with 80CCE cap applied
     */
    private List<DeductionClaim> handle80CCECap(List<DeductionClaim> claims) {
        // Identify 80CCE components: 80C, 80CCC, 80CCD(1)
        List<DeductionClaim> cceClaims = new ArrayList<>();
        List<DeductionClaim> otherClaims = new ArrayList<>();

        for (DeductionClaim claim : claims) {
            String section = claim.getSectionCode().toUpperCase();
            if (section.equals("80C") || section.equals("80CCC") || 
                section.equals("80CCD1") || section.equals("80CCD(1)")) {
                cceClaims.add(claim);
            } else {
                otherClaims.add(claim);
            }
        }

        if (cceClaims.isEmpty()) {
            return claims;
        }

        // Calculate total allowed so far
        BigDecimal totalCCEAllowed = cceClaims.stream()
            .map(c -> BigDecimal.valueOf(c.getAllowedAmount()))
            .reduce(BigDecimal.ZERO, BigDecimal::add);

        if (totalCCEAllowed.compareTo(SECTION_80CCE_LIMIT) <= 0) {
            // Within limit, no action needed
            otherClaims.addAll(cceClaims);
            return otherClaims;
        }

        // Apply pro-rata reduction
        BigDecimal reductionRatio = SECTION_80CCE_LIMIT.divide(totalCCEAllowed, 10, RoundingMode.HALF_UP);
        BigDecimal totalAllocated = BigDecimal.ZERO;

        for (int i = 0; i < cceClaims.size(); i++) {
            DeductionClaim claim = cceClaims.get(i);
            BigDecimal currentAllowed = BigDecimal.valueOf(claim.getAllowedAmount());
            
            BigDecimal newAllowed;
            if (i == cceClaims.size() - 1) {
                // Last claim gets remainder
                newAllowed = SECTION_80CCE_LIMIT.subtract(totalAllocated);
            } else {
                newAllowed = currentAllowed.multiply(reductionRatio).setScale(0, RoundingMode.HALF_UP);
                totalAllocated = totalAllocated.add(newAllowed);
            }

            newAllowed = newAllowed.max(BigDecimal.ZERO);
            
            if (newAllowed.compareTo(BigDecimal.valueOf(claim.getClaimedAmount())) < 0) {
                claim.setAllowedAmount(newAllowed.doubleValue());
                claim.setVerificationStatus(VerificationStatus.PARTIAL);
                claim.setRejectionReason("80CCE aggregate limit (1.5L) exceeded. Reduced proportionally.");
            } else {
                claim.setAllowedAmount(newAllowed.doubleValue());
            }
        }

        otherClaims.addAll(cceClaims);
        return otherClaims;
    }

    /**
     * Reduces claims proportionally if they exceed a specified cap.
     * Updates claim status and amounts accordingly.
     *
     * @param claims   List of claims to reduce
     * @param cap      Maximum total allowed
     * @param capName  Name of the cap for error messages
     * @return List of reduced claims
     */
    public List<DeductionClaim> reduceClaimsProportionally(List<DeductionClaim> claims, 
                                                           BigDecimal cap, 
                                                           String capName) {
        if (claims == null || claims.isEmpty()) {
            return new ArrayList<>();
        }

        BigDecimal total = claims.stream()
            .map(c -> BigDecimal.valueOf(c.getClaimedAmount()))
            .reduce(BigDecimal.ZERO, BigDecimal::add);

        if (total.compareTo(cap) <= 0) {
            return claims;
        }

        BigDecimal ratio = cap.divide(total, 10, RoundingMode.HALF_UP);
        
        for (DeductionClaim claim : claims) {
            BigDecimal newAllowed = BigDecimal.valueOf(claim.getClaimedAmount()).multiply(ratio).setScale(0, RoundingMode.HALF_UP);
            claim.setAllowedAmount(newAllowed.doubleValue());
            claim.setVerificationStatus(VerificationStatus.PARTIAL);
            claim.setRejectionReason(capName + " limit exceeded. Pro-rata reduction applied.");
        }

        return claims;
    }

    /**
     * Marks a claim as partially approved with specific allowed amount.
     */
    public void markPartialApproval(DeductionClaim claim, BigDecimal allowedAmount, String reason) {
        claim.setAllowedAmount(allowedAmount.doubleValue());
        claim.setVerificationStatus(VerificationStatus.PARTIAL);
        claim.setRejectionReason(reason);
    }

    /**
     * Marks a claim as rejected with reason.
     */
    public void markRejected(DeductionClaim claim, String reason) {
        claim.setAllowedAmount(0);
        claim.setVerificationStatus(VerificationStatus.REJECTED);
        claim.setRejectionReason(reason);
    }

    /**
     * Checks if aggregate caps would be exceeded.
     */
    public boolean wouldExceedAggregateCap(List<DeductionClaim> claims, String aggregateSection) {
        if ("80CCE".equals(aggregateSection)) {
            BigDecimal total = claims.stream()
                .filter(c -> is80CCEComponent(c.getSectionCode()))
                .map(c -> BigDecimal.valueOf(c.getClaimedAmount()))
                .reduce(BigDecimal.ZERO, BigDecimal::add);
            return total.compareTo(SECTION_80CCE_LIMIT) > 0;
        }
        return false;
    }

    private boolean is80CCEComponent(String sectionCode) {
        String normalized = sectionCode.toUpperCase();
        return normalized.equals("80C") || normalized.equals("80CCC") || 
               normalized.equals("80CCD1") || normalized.equals("80CCD(1)");
    }
}
