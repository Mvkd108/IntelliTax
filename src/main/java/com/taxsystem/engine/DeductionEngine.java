package com.taxsystem.engine;

import com.taxsystem.model.DeductionClaim;
import com.taxsystem.model.DeductionSuggestion;
import com.taxsystem.model.NormalizedTaxProfile;
import com.taxsystem.model.OptimizationResult;
import com.taxsystem.model.VerificationStatus;
import com.taxsystem.rules.Regime;
import com.taxsystem.rules.RulesProvider;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

/**
 * Simplified deduction engine aligned with current model APIs.
 */
public class DeductionEngine {

    private final DeductionOptimizer optimizer;

    public DeductionEngine(RulesProvider rulesProvider) {
        this.optimizer = new DeductionOptimizer(rulesProvider);
    }

    public DeductionValidationResult validateAndComputeDeductions(NormalizedTaxProfile profile, List<DeductionClaim> claims) {
        if (claims == null || claims.isEmpty()) {
            return createEmptyResult();
        }

        List<DeductionClaim> validated = new ArrayList<>();
        double totalClaimed = 0.0;
        double totalVerified = 0.0;
        double totalAllowed = 0.0;
        HashMap<String, BigDecimal> sectionTotals = new HashMap<>();

        for (DeductionClaim claim : claims) {
            totalClaimed += claim.getClaimedAmount();
            double allowed = claim.hasProof() ? claim.getClaimedAmount() : 0.0;
            claim.setAllowedAmount(allowed);
            claim.setVerifiedAmount(allowed);
            claim.setVerificationStatus(claim.hasProof() ? VerificationStatus.VERIFIED : VerificationStatus.CLAIMED);
            validated.add(claim);
            totalVerified += allowed;
            totalAllowed += allowed;
            sectionTotals.merge(claim.getSectionCode(), BigDecimal.valueOf(allowed), BigDecimal::add);
        }

        return new DeductionValidationResult(
            validated,
            List.of(),
            BigDecimal.valueOf(totalClaimed),
            BigDecimal.valueOf(totalVerified),
            BigDecimal.valueOf(totalAllowed),
            sectionTotals
        );
    }

    public BigDecimal computeTotalAllowedDeductions(List<DeductionClaim> verifiedClaims) {
        if (verifiedClaims == null || verifiedClaims.isEmpty()) {
            return BigDecimal.ZERO;
        }
        return BigDecimal.valueOf(verifiedClaims.stream().mapToDouble(DeductionClaim::getAllowedAmount).sum());
    }

    public List<DeductionSuggestion> suggestAdditionalDeductions(NormalizedTaxProfile profile, List<DeductionClaim> existingClaims) {
        return optimizer.suggestAdditionalDeductions(profile, existingClaims);
    }

    public OptimizationResult optimizeDeductions(NormalizedTaxProfile profile, List<DeductionClaim> currentClaims, Regime regime) {
        return optimizer.optimizeDeductions(profile, currentClaims, regime);
    }

    private DeductionValidationResult createEmptyResult() {
        return new DeductionValidationResult(
            List.of(),
            List.of(),
            BigDecimal.ZERO,
            BigDecimal.ZERO,
            BigDecimal.ZERO,
            new HashMap<>()
        );
    }
}
