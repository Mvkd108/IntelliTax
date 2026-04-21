package com.taxsystem.engine;

import com.taxsystem.model.DeductionClaim;
import com.taxsystem.model.NormalizedTaxProfile;
import com.taxsystem.model.ProbabilityAssessment;
import com.taxsystem.model.RiskAssessment;
import com.taxsystem.model.RiskLevel;
import com.taxsystem.model.VerificationStatus;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

/**
 * Lightweight risk engine compatible with immutable model APIs.
 */
public class RiskEngine {

    public RiskAssessment assessRisk(NormalizedTaxProfile profile,
                                     List<DeductionClaim> claims,
                                     ProbabilityAssessment probabilityAssessment) {
        double income = profile != null ? profile.getIncome() : 0.0;
        double deductionRatio = income > 0 ? calculateDeductionToIncomeRatio(claims, BigDecimal.valueOf(income)) : 0.0;
        double unverifiedRatio = income > 0 ? calculateUnverifiedDeductionRatio(claims, BigDecimal.valueOf(income)) : 0.0;

        int score = 0;
        List<String> factors = new ArrayList<>();
        List<String> mitigations = new ArrayList<>();

        if (deductionRatio > 0.5) {
            score += 35;
            factors.add("High deduction-to-income ratio");
            mitigations.add("Maintain complete deduction documentation");
        }
        if (unverifiedRatio > 0.1) {
            score += 25;
            factors.add("Unverified deduction claims");
            mitigations.add("Verify pending deduction claims");
        }
        if (probabilityAssessment != null && probabilityAssessment.getCoefficientOfVariation() > 0.5) {
            score += 20;
            factors.add("High income variability");
            mitigations.add("Maintain source-wise income records");
        }

        score = Math.min(100, score);
        RiskLevel level = score > 66 ? RiskLevel.HIGH : (score > 33 ? RiskLevel.MEDIUM : RiskLevel.LOW);

        return new RiskAssessment.Builder()
            .taxPayerId(profile != null && profile.getTaxpayerId() != null ? profile.getTaxpayerId() : "UNKNOWN")
            .overallRiskLevel(level)
            .riskScore(score)
            .deductionToIncomeRatio(Math.min(1.0, deductionRatio))
            .unverifiedDeductions(claims == null ? List.of() : claims.stream()
                .filter(c -> c.getVerificationStatus() != VerificationStatus.VERIFIED)
                .toList())
            .riskFactors(factors)
            .mitigationSuggestions(mitigations)
            .build();
    }

    public double calculateDeductionToIncomeRatio(List<DeductionClaim> claims, BigDecimal totalIncome) {
        if (claims == null || claims.isEmpty() || totalIncome == null || totalIncome.compareTo(BigDecimal.ZERO) <= 0) {
            return 0.0;
        }
        double total = claims.stream().mapToDouble(DeductionClaim::getAllowedAmount).sum();
        return total / totalIncome.doubleValue();
    }

    public List<com.taxsystem.model.RiskFactor> identifyRiskFactors(NormalizedTaxProfile profile,
                                                                     List<DeductionClaim> claims,
                                                                     ProbabilityAssessment probabilityAssessment) {
        return List.of();
    }

    public int calculateClaimRiskScore(DeductionClaim claim, BigDecimal totalIncome) {
        if (claim == null || totalIncome == null || totalIncome.compareTo(BigDecimal.ZERO) <= 0) {
            return 0;
        }
        int score = 0;
        if (claim.getClaimedAmount() / totalIncome.doubleValue() > 0.2) score += 15;
        if (!claim.hasProof()) score += 10;
        if (claim.getVerificationStatus() != VerificationStatus.VERIFIED) score += 5;
        return Math.min(30, score);
    }

    private double calculateUnverifiedDeductionRatio(List<DeductionClaim> claims, BigDecimal totalIncome) {
        if (claims == null || claims.isEmpty() || totalIncome.compareTo(BigDecimal.ZERO) <= 0) {
            return 0.0;
        }
        double total = claims.stream()
            .filter(c -> c.getVerificationStatus() != VerificationStatus.VERIFIED)
            .mapToDouble(DeductionClaim::getClaimedAmount)
            .sum();
        return total / totalIncome.doubleValue();
    }
}
