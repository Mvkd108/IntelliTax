package com.taxsystem.engine;

import com.taxsystem.model.DeductionClaim;
import com.taxsystem.model.DeductionSuggestion;
import com.taxsystem.model.NormalizedTaxProfile;
import com.taxsystem.model.OptimizationResult;
import com.taxsystem.model.Priority;
import com.taxsystem.model.TaxRegime;
import com.taxsystem.rules.Regime;
import com.taxsystem.rules.RulesProvider;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/**
 * Optimizes deduction claims for maximum tax savings.
 * 
 * For OLD regime: Suggests additional 80C investments, 80D top-ups
 * For NEW regime: Only suggests 80CCD(1B) - additional NPS contribution
 * 
 * Prioritizes suggestions by tax savings per rupee invested.
 */
public class DeductionOptimizer {

    private final RulesProvider rulesProvider;

    // Tax slabs for FY 2024-25 (OLD regime)
    private static final BigDecimal TAX_SLAB_2_5L = new BigDecimal("250000");
    private static final BigDecimal TAX_SLAB_5L = new BigDecimal("500000");
    private static final BigDecimal TAX_SLAB_10L = new BigDecimal("1000000");
    private static final BigDecimal TAX_RATE_5_PCT = new BigDecimal("0.05");
    private static final BigDecimal TAX_RATE_20_PCT = new BigDecimal("0.20");
    private static final BigDecimal TAX_RATE_30_PCT = new BigDecimal("0.30");

    // Section limits
    private static final BigDecimal SECTION_80C_LIMIT = new BigDecimal("150000");
    private static final BigDecimal SECTION_80CCD1B_LIMIT = new BigDecimal("50000");
    private static final BigDecimal SECTION_80D_SELF_LIMIT = new BigDecimal("25000");
    private static final BigDecimal SECTION_80D_PARENTS_LIMIT = new BigDecimal("25000");

    public DeductionOptimizer(RulesProvider rulesProvider) {
        this.rulesProvider = rulesProvider;
    }

    /**
     * Optimizes deductions for maximum tax benefit based on tax regime.
     *
     * @param profile       The normalized tax profile
     * @param currentClaims Current list of claims
     * @param regime        The tax regime
     * @return OptimizationResult with optimized claims and suggestions
     */
    public OptimizationResult optimizeDeductions(NormalizedTaxProfile profile, 
                                                List<DeductionClaim> currentClaims, 
                                                Regime regime) {
        if (regime == Regime.NEW) {
            return optimizeForNewRegime(profile, currentClaims);
        } else {
            return optimizeForOldRegime(profile, currentClaims);
        }
    }

    /**
     * Suggests additional deductions based on profile and existing claims.
     *
     * @param profile       The normalized tax profile
     * @param existingClaims Current list of claims
     * @return List of deduction suggestions sorted by tax savings efficiency
     */
    public List<DeductionSuggestion> suggestAdditionalDeductions(NormalizedTaxProfile profile, 
                                                                  List<DeductionClaim> existingClaims) {
        Regime regime = profile.getRegime() == TaxRegime.OLD ? Regime.OLD : Regime.NEW;
        return suggestAdditionalDeductions(profile, existingClaims, regime);
    }

    /**
     * Suggests additional deductions for a specific regime.
     */
    public List<DeductionSuggestion> suggestAdditionalDeductions(NormalizedTaxProfile profile, 
                                                                  List<DeductionClaim> existingClaims,
                                                                  Regime regime) {
        List<DeductionSuggestion> suggestions = new ArrayList<>();

        if (regime == Regime.NEW) {
            // NEW regime: Only 80CCD(1B) - Additional NPS contribution is allowed
            suggestions.addAll(suggestNPSAdditional(profile, existingClaims));
        } else {
            // OLD regime: Multiple deduction options available
            suggestions.addAll(suggest80CInvestments(profile, existingClaims));
            suggestions.addAll(suggest80DTopUps(profile, existingClaims));
            suggestions.addAll(suggestNPSAdditional(profile, existingClaims));
            suggestions.addAll(suggestOtherDeductions(profile, existingClaims));
        }

        // Sort by tax savings per rupee (descending)
        suggestions.sort(Comparator.comparing(DeductionSuggestion::getTaxSavingsPerRupee).reversed());

        return suggestions;
    }

    // Private optimization methods

    private OptimizationResult optimizeForOldRegime(NormalizedTaxProfile profile, List<DeductionClaim> currentClaims) {
        OptimizationResult result = new OptimizationResult(List.of(), BigDecimal.ZERO, BigDecimal.ZERO, List.of(), "Optimization");
        
        // Calculate current totals
        BigDecimal current80C = calculateSectionTotal(currentClaims, "80C");
        BigDecimal current80D = calculateSectionTotal(currentClaims, "80D");
        BigDecimal current80CCD1B = calculateSectionTotal(currentClaims, "80CCD1B");
        
        // Suggest additional investments
        List<DeductionSuggestion> suggestions = suggestAdditionalDeductions(profile, currentClaims, Regime.OLD);
        result.setSuggestions(suggestions);
        
        // Calculate potential tax savings
        BigDecimal potentialAdditionalDeductions = BigDecimal.ZERO;
        for (DeductionSuggestion suggestion : suggestions) {
            if (suggestion.isFeasible()) {
                potentialAdditionalDeductions = potentialAdditionalDeductions.add(BigDecimal.valueOf(suggestion.getSuggestedAmount()));
            }
        }
        
        BigDecimal currentTaxableIncome = BigDecimal.valueOf(profile.getTaxableIncome());
        BigDecimal potentialTaxableIncome = currentTaxableIncome.subtract(potentialAdditionalDeductions);
        
        BigDecimal currentTax = calculateTax(currentTaxableIncome, Regime.OLD);
        BigDecimal potentialTax = calculateTax(potentialTaxableIncome, Regime.OLD);
        BigDecimal potentialSavings = currentTax.subtract(potentialTax);
        
        result.setCurrentTaxLiability(currentTax);
        result.setOptimizedTaxLiability(potentialTax);
        result.setPotentialTaxSavings(potentialSavings);
        result.setAdditionalDeductionsPossible(potentialAdditionalDeductions);
        
        return result;
    }

    private OptimizationResult optimizeForNewRegime(NormalizedTaxProfile profile, List<DeductionClaim> currentClaims) {
        OptimizationResult result = new OptimizationResult(List.of(), BigDecimal.ZERO, BigDecimal.ZERO, List.of(), "Optimization");
        
        // NEW regime: Only 80CCD(1B) and 80CCD(2) are allowed
        List<DeductionSuggestion> suggestions = suggestNPSAdditional(profile, currentClaims);
        result.setSuggestions(suggestions);
        
        // Calculate potential savings from NPS
        BigDecimal current80CCD1B = calculateSectionTotal(currentClaims, "80CCD1B");
        BigDecimal remaining80CCD1B = SECTION_80CCD1B_LIMIT.subtract(current80CCD1B);
        
        BigDecimal potentialAdditionalDeductions = remaining80CCD1B.compareTo(BigDecimal.ZERO) > 0 
            ? remaining80CCD1B 
            : BigDecimal.ZERO;
        
        BigDecimal currentTaxableIncome = BigDecimal.valueOf(profile.getTaxableIncome());
        BigDecimal potentialTaxableIncome = currentTaxableIncome.subtract(potentialAdditionalDeductions);
        
        BigDecimal currentTax = calculateTax(currentTaxableIncome, Regime.NEW);
        BigDecimal potentialTax = calculateTax(potentialTaxableIncome, Regime.NEW);
        BigDecimal potentialSavings = currentTax.subtract(potentialTax);
        
        result.setCurrentTaxLiability(currentTax);
        result.setOptimizedTaxLiability(potentialTax);
        result.setPotentialTaxSavings(potentialSavings);
        result.setAdditionalDeductionsPossible(potentialAdditionalDeductions);
        
        return result;
    }

    private List<DeductionSuggestion> suggest80CInvestments(NormalizedTaxProfile profile, List<DeductionClaim> existingClaims) {
        List<DeductionSuggestion> suggestions = new ArrayList<>();
        
        BigDecimal current80C = calculateSectionTotal(existingClaims, "80C");
        BigDecimal remaining80C = SECTION_80C_LIMIT.subtract(current80C);
        
        if (remaining80C.compareTo(BigDecimal.ZERO) > 0) {
            // Calculate marginal tax rate for this user
            BigDecimal marginalRate = getMarginalTaxRate(BigDecimal.valueOf(profile.getTaxableIncome()));
            BigDecimal taxSavingsPerRupee = marginalRate;
            BigDecimal amount = remaining80C.min(new BigDecimal("50000"));
            suggestions.add(new DeductionSuggestion.Builder()
                .section("80C")
                .suggestedAmount(amount.doubleValue())
                .potentialTaxSavings(amount.multiply(taxSavingsPerRupee).setScale(2, RoundingMode.HALF_UP).doubleValue())
                .priority(Priority.HIGH)
                .rationale("Invest in ELSS (Tax Saver Mutual Funds)")
                .build());
            
            // Suggest PPF (Public Provident Fund) - safe, long-term
            BigDecimal ppfSuggestion = remaining80C.min(new BigDecimal("150000"));
            suggestions.add(new DeductionSuggestion.Builder()
                .section("80C")
                .suggestedAmount(ppfSuggestion.doubleValue())
                .potentialTaxSavings(ppfSuggestion.multiply(taxSavingsPerRupee).setScale(2, RoundingMode.HALF_UP).doubleValue())
                .priority(Priority.MEDIUM)
                .rationale("Invest in Public Provident Fund (PPF)")
                .build());
            
            // Suggest NPS Tier 1 (within 80C)
            if (remaining80C.compareTo(new BigDecimal("50000")) >= 0) {
                suggestions.add(new DeductionSuggestion.Builder()
                    .section("80C")
                    .suggestedAmount(50000)
                    .potentialTaxSavings(new BigDecimal("50000").multiply(taxSavingsPerRupee).setScale(2, RoundingMode.HALF_UP).doubleValue())
                    .priority(Priority.MEDIUM)
                    .rationale("Invest in NPS Tier 1 (within 80C limit)")
                    .build());
            }
        }
        
        return suggestions;
    }

    private List<DeductionSuggestion> suggest80DTopUps(NormalizedTaxProfile profile, List<DeductionClaim> existingClaims) {
        List<DeductionSuggestion> suggestions = new ArrayList<>();
        
        BigDecimal currentSelf80D = calculateSectionTotal(existingClaims, "80D_SELF");
        BigDecimal currentParents80D = calculateSectionTotal(existingClaims, "80D_PARENTS");
        
        BigDecimal marginalRate = getMarginalTaxRate(BigDecimal.valueOf(profile.getTaxableIncome()));
        
        // Self/Family health insurance
        BigDecimal remainingSelf = SECTION_80D_SELF_LIMIT.subtract(currentSelf80D);
        if (remainingSelf.compareTo(BigDecimal.ZERO) > 0) {
            suggestions.add(new DeductionSuggestion.Builder().section("80D")
                .suggestedAmount(remainingSelf.doubleValue())
                .potentialTaxSavings(remainingSelf.multiply(marginalRate).setScale(2, RoundingMode.HALF_UP).doubleValue())
                .priority(Priority.HIGH)
                .rationale("Increase health insurance coverage for self/family")
                .build());
        }
        
        // Parents health insurance
        BigDecimal remainingParents = SECTION_80D_PARENTS_LIMIT.subtract(currentParents80D);
        if (remainingParents.compareTo(BigDecimal.ZERO) > 0) {
            suggestions.add(new DeductionSuggestion.Builder().section("80D")
                .suggestedAmount(remainingParents.doubleValue())
                .potentialTaxSavings(remainingParents.multiply(marginalRate).setScale(2, RoundingMode.HALF_UP).doubleValue())
                .priority(Priority.HIGH)
                .rationale("Increase health insurance coverage for parents")
                .build());
        }
        
        return suggestions;
    }

    private List<DeductionSuggestion> suggestNPSAdditional(NormalizedTaxProfile profile, List<DeductionClaim> existingClaims) {
        List<DeductionSuggestion> suggestions = new ArrayList<>();
        
        BigDecimal current80CCD1B = calculateSectionTotal(existingClaims, "80CCD1B");
        BigDecimal remaining80CCD1B = SECTION_80CCD1B_LIMIT.subtract(current80CCD1B);
        
        if (remaining80CCD1B.compareTo(BigDecimal.ZERO) > 0) {
            BigDecimal marginalRate = getMarginalTaxRate(BigDecimal.valueOf(profile.getTaxableIncome()));
            suggestions.add(new DeductionSuggestion.Builder().section("80CCD1B")
                .suggestedAmount(remaining80CCD1B.doubleValue())
                .potentialTaxSavings(remaining80CCD1B.multiply(marginalRate).setScale(2, RoundingMode.HALF_UP).doubleValue())
                .priority(Priority.HIGH)
                .rationale("Additional NPS contribution u/s 80CCD(1B)")
                .build());
        }
        
        return suggestions;
    }

    private List<DeductionSuggestion> suggestOtherDeductions(NormalizedTaxProfile profile, List<DeductionClaim> existingClaims) {
        List<DeductionSuggestion> suggestions = new ArrayList<>();
        
        // These are situation-specific suggestions
        // Only suggest if applicable based on profile
        
        // 80E - Education loan interest
        if (profile.hasEducationLoan()) {
            BigDecimal marginalRate = getMarginalTaxRate(BigDecimal.valueOf(profile.getTaxableIncome()));
            BigDecimal interestAmount = profile.getEducationLoanInterest();
            suggestions.add(new DeductionSuggestion.Builder().section("80E")
                .suggestedAmount(interestAmount.doubleValue())
                .potentialTaxSavings(interestAmount.multiply(marginalRate).setScale(2, RoundingMode.HALF_UP).doubleValue())
                .priority(Priority.HIGH)
                .rationale("Claim education loan interest deduction")
                .build());
        }
        
        // 80G - Donations
        BigDecimal marginalRate = getMarginalTaxRate(BigDecimal.valueOf(profile.getTaxableIncome()));
        suggestions.add(new DeductionSuggestion.Builder().section("80G")
            .suggestedAmount(10000)
            .potentialTaxSavings(new BigDecimal("10000").multiply(marginalRate).multiply(new BigDecimal("0.50")).setScale(2, RoundingMode.HALF_UP).doubleValue())
            .priority(Priority.MEDIUM)
            .rationale("Consider charitable donations for 50-100% deduction")
            .build());
        
        return suggestions;
    }

    // Helper methods

    private BigDecimal calculateSectionTotal(List<DeductionClaim> claims, String sectionCode) {
        if (claims == null) return BigDecimal.ZERO;
        
        return claims.stream()
            .filter(c -> sectionCode.equals(c.getSectionCode()))
            .map(c -> BigDecimal.valueOf(c.getAllowedAmount()))
            .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    private BigDecimal getMarginalTaxRate(BigDecimal taxableIncome) {
        // Simplified marginal rate calculation for OLD regime
        if (taxableIncome.compareTo(TAX_SLAB_10L) > 0) {
            return TAX_RATE_30_PCT;
        } else if (taxableIncome.compareTo(TAX_SLAB_5L) > 0) {
            return TAX_RATE_20_PCT;
        } else {
            return TAX_RATE_5_PCT;
        }
    }

    private BigDecimal calculateTax(BigDecimal taxableIncome, Regime regime) {
        // Simplified tax calculation for optimization purposes
        // In real implementation, this would call the Tax Engine
        
        if (regime == Regime.NEW) {
            return calculateNewRegimeTax(taxableIncome);
        } else {
            return calculateOldRegimeTax(taxableIncome);
        }
    }

    private BigDecimal calculateOldRegimeTax(BigDecimal income) {
        BigDecimal tax = BigDecimal.ZERO;
        
        if (income.compareTo(TAX_SLAB_10L) > 0) {
            tax = tax.add(income.subtract(TAX_SLAB_10L).multiply(TAX_RATE_30_PCT));
            income = TAX_SLAB_10L;
        }
        if (income.compareTo(TAX_SLAB_5L) > 0) {
            tax = tax.add(income.subtract(TAX_SLAB_5L).multiply(TAX_RATE_20_PCT));
            income = TAX_SLAB_5L;
        }
        if (income.compareTo(TAX_SLAB_2_5L) > 0) {
            tax = tax.add(income.subtract(TAX_SLAB_2_5L).multiply(TAX_RATE_5_PCT));
        }
        
        // Add 4% cess
        tax = tax.multiply(new BigDecimal("1.04"));
        
        return tax.setScale(2, RoundingMode.HALF_UP);
    }

    private BigDecimal calculateNewRegimeTax(BigDecimal income) {
        // NEW regime tax slabs (simplified)
        BigDecimal tax = BigDecimal.ZERO;
        
        if (income.compareTo(new BigDecimal("1500000")) > 0) {
            tax = tax.add(income.subtract(new BigDecimal("1500000")).multiply(TAX_RATE_30_PCT));
            income = new BigDecimal("1500000");
        }
        if (income.compareTo(new BigDecimal("1200000")) > 0) {
            tax = tax.add(income.subtract(new BigDecimal("1200000")).multiply(new BigDecimal("0.25")));
            income = new BigDecimal("1200000");
        }
        if (income.compareTo(new BigDecimal("900000")) > 0) {
            tax = tax.add(income.subtract(new BigDecimal("900000")).multiply(new BigDecimal("0.20")));
            income = new BigDecimal("900000");
        }
        if (income.compareTo(new BigDecimal("600000")) > 0) {
            tax = tax.add(income.subtract(new BigDecimal("600000")).multiply(new BigDecimal("0.15")));
            income = new BigDecimal("600000");
        }
        if (income.compareTo(new BigDecimal("300000")) > 0) {
            tax = tax.add(income.subtract(new BigDecimal("300000")).multiply(TAX_RATE_5_PCT));
        }
        
        // Add 4% cess
        tax = tax.multiply(new BigDecimal("1.04"));
        
        return tax.setScale(2, RoundingMode.HALF_UP);
    }
}
