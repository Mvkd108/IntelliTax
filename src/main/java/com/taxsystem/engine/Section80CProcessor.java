package com.taxsystem.engine;

import com.taxsystem.model.DeductionClaim;
import com.taxsystem.model.DeductionVerificationStatus;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.*;

/**
 * Special processor for Section 80C and 80CCE aggregate limit handling.
 * 
 * Section 80CCE is the aggregate limit of Rs. 1,50,000 that covers:
 * - Section 80C (LIC, PPF, ELSS, etc.)
 * - Section 80CCC (Pension plan)
 * - Section 80CCD(1) (NPS contribution)
 * 
 * Priority for pro-rata reduction:
 * 1. EPFO (employer contribution) - highest priority
 * 2. PPF (Public Provident Fund)
 * 3. ELSS (Equity Linked Savings Scheme)
 * 4. All others - lowest priority
 */
public class Section80CProcessor {

    // Maximum aggregate limit under 80CCE
    public static final BigDecimal CCE_AGGREGATE_LIMIT = new BigDecimal("150000");
    
    // Priority order for pro-rata reduction (higher number = higher priority, reduced first)
    private static final Map<String, Integer> REDUCTION_PRIORITY = new HashMap<>();
    
    static {
        // Initialize priority order - higher number means it gets reduced first
        REDUCTION_PRIORITY.put("EPFO", 4);        // Highest priority - reduced last (keep full)
        REDUCTION_PRIORITY.put("PPF", 3);         // High priority
        REDUCTION_PRIORITY.put("ELSS", 2);        // Medium priority
        REDUCTION_PRIORITY.put("DEFAULT", 1);     // Low priority - reduced first
    }

    /**
     * Processes all 80C claims and applies priority-based handling.
     *
     * @param claims List of 80C deduction claims
     * @return Processed list with updated amounts
     */
    public List<DeductionClaim> process80CClaims(List<DeductionClaim> claims) {
        if (claims == null || claims.isEmpty()) {
            return new ArrayList<>();
        }

        List<DeductionClaim> processedClaims = new ArrayList<>();
        
        for (DeductionClaim claim : claims) {
            DeductionClaim processed = new DeductionClaim(
                claim.getId(),
                claim.getSectionCode(),
                claim.getClaimedAmount(),
                claim.getDeductionType(),
                claim.getProofDocumentId(),
                claim.getFiscalYear()
            );
            processed.setVerificationStatus(claim.getVerificationStatus());
            processedClaims.add(processed);
        }

        return processedClaims;
    }

    /**
     * Applies 80CCE aggregate cap with priority-based pro-rata reduction.
     * Lower priority items are reduced first.
     *
     * @param claims   List of 80C deduction claims
     * @param maxLimit Maximum allowed aggregate (typically 1.5L)
     * @return List of claims with adjusted allowed amounts
     */
    public List<DeductionClaim> apply80CCECap(List<DeductionClaim> claims, BigDecimal maxLimit) {
        if (claims == null || claims.isEmpty()) {
            return new ArrayList<>();
        }

        // Calculate total claimed
        BigDecimal totalClaimed = claims.stream()
            .map(DeductionClaim::getClaimedAmount)
            .reduce(BigDecimal.ZERO, BigDecimal::add);

        // If under limit, no reduction needed
        if (totalClaimed.compareTo(maxLimit) <= 0) {
            for (DeductionClaim claim : claims) {
                claim.setAllowedAmount(claim.getClaimedAmount());
                claim.setVerificationStatus(DeductionVerificationStatus.VERIFIED);
            }
            return new ArrayList<>(claims);
        }

        // Sort claims by reduction priority (ascending - lowest priority first)
        List<DeductionClaim> sortedClaims = new ArrayList<>(claims);
        sortedClaims.sort(Comparator.comparingInt(this::getPriority).reversed());

        // Apply pro-rata reduction
        BigDecimal remainingLimit = maxLimit;
        List<DeductionClaim> result = new ArrayList<>();

        for (DeductionClaim claim : sortedClaims) {
            BigDecimal claimedAmount = claim.getClaimedAmount();
            
            if (remainingLimit.compareTo(BigDecimal.ZERO) > 0) {
                if (claimedAmount.compareTo(remainingLimit) <= 0) {
                    // Full claim fits within remaining limit
                    claim.setAllowedAmount(claimedAmount);
                    claim.setVerificationStatus(DeductionVerificationStatus.VERIFIED);
                    remainingLimit = remainingLimit.subtract(claimedAmount);
                } else {
                    // Partial approval - only remaining limit available
                    claim.setAllowedAmount(remainingLimit);
                    claim.setVerificationStatus(DeductionVerificationStatus.PARTIALLY_APPROVED);
                    claim.setRejectionReason("80CCE aggregate limit exceeded. Claim reduced to available limit.");
                    remainingLimit = BigDecimal.ZERO;
                }
            } else {
                // No limit remaining - claim disallowed
                claim.setAllowedAmount(BigDecimal.ZERO);
                claim.setVerificationStatus(DeductionVerificationStatus.REJECTED);
                claim.setRejectionReason("80CCE aggregate limit already exhausted.");
            }
            
            result.add(claim);
        }

        return result;
    }

    /**
     * Alternative method: Apply strict pro-rata reduction across all claims.
     * Each claim is reduced proportionally.
     *
     * @param claims   List of 80C deduction claims
     * @param maxLimit Maximum allowed aggregate
     * @return List of claims with proportionally reduced allowed amounts
     */
    public List<DeductionClaim> applyProRataReduction(List<DeductionClaim> claims, BigDecimal maxLimit) {
        if (claims == null || claims.isEmpty()) {
            return new ArrayList<>();
        }

        BigDecimal totalClaimed = claims.stream()
            .map(DeductionClaim::getClaimedAmount)
            .reduce(BigDecimal.ZERO, BigDecimal::add);

        if (totalClaimed.compareTo(maxLimit) <= 0) {
            for (DeductionClaim claim : claims) {
                claim.setAllowedAmount(claim.getClaimedAmount());
                claim.setVerificationStatus(DeductionVerificationStatus.VERIFIED);
            }
            return new ArrayList<>(claims);
        }

        // Calculate reduction ratio
        BigDecimal ratio = maxLimit.divide(totalClaimed, 10, RoundingMode.HALF_UP);
        List<DeductionClaim> result = new ArrayList<>();

        for (DeductionClaim claim : claims) {
            BigDecimal reducedAmount = claim.getClaimedAmount().multiply(ratio)
                .setScale(0, RoundingMode.HALF_UP);
            
            claim.setAllowedAmount(reducedAmount);
            
            if (reducedAmount.compareTo(claim.getClaimedAmount()) < 0) {
                claim.setVerificationStatus(DeductionVerificationStatus.PARTIALLY_APPROVED);
                claim.setRejectionReason("Pro-rata reduction applied due to 80CCE aggregate limit.");
            } else {
                claim.setVerificationStatus(DeductionVerificationStatus.VERIFIED);
            }
            
            result.add(claim);
        }

        return result;
    }

    /**
     * Gets the reduction priority for a claim type.
     * Higher number = higher priority (preserved more during reduction)
     */
    private int getPriority(DeductionClaim claim) {
        String type = claim.getDeductionType();
        if (type == null) {
            return REDUCTION_PRIORITY.get("DEFAULT");
        }
        
        String normalizedType = type.toUpperCase();
        for (Map.Entry<String, Integer> entry : REDUCTION_PRIORITY.entrySet()) {
            if (normalizedType.contains(entry.getKey().toUpperCase())) {
                return entry.getValue();
            }
        }
        
        return REDUCTION_PRIORITY.get("DEFAULT");
    }

    /**
     * Updates the priority configuration for a specific deduction type.
     * Can be used to customize priority order.
     */
    public void setPriority(String deductionType, int priority) {
        REDUCTION_PRIORITY.put(deductionType.toUpperCase(), priority);
    }

    /**
     * Calculates remaining 80CCE capacity after existing claims.
     */
    public BigDecimal calculateRemainingCapacity(List<DeductionClaim> existingClaims) {
        if (existingClaims == null || existingClaims.isEmpty()) {
            return CCE_AGGREGATE_LIMIT;
        }

        BigDecimal totalAllowed = existingClaims.stream()
            .map(DeductionClaim::getAllowedAmount)
            .reduce(BigDecimal.ZERO, BigDecimal::add);

        BigDecimal remaining = CCE_AGGREGATE_LIMIT.subtract(totalAllowed);
        return remaining.compareTo(BigDecimal.ZERO) > 0 ? remaining : BigDecimal.ZERO;
    }
}
