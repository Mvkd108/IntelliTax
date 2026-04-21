package com.taxsystem.decision;

import com.taxsystem.model.*;
import com.taxsystem.engine.DeductionValidationResult;
import com.taxsystem.rules.Regime;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

/**
 * Generates specific next actions for the taxpayer based on recommendation analysis.
 * Provides actionable items to optimize tax position and ensure compliance.
 */
public class NextActionGenerator {

    private static final int MAX_ACTIONS = 5;

    /**
     * Generates prioritized list of next actions from recommendation.
     */
    public List<String> generateActions(FinalRecommendation recommendation) {
        return generateActions(
            getRegimeAdvice(recommendation),
            recommendation.getExplanationBreakdown() != null ?
                getOptimizationFromBreakdown(recommendation.getExplanationBreakdown()) : null,
            null, // deduction validation not available in recommendation directly
            recommendation.getRiskAssessment()
        );
    }

    /**
     * Internal method for generating actions from components.
     */
    public List<String> generateActions(RegimeAdvisor.RegimeAdvice regimeAdvice,
                                        OptimizationResult optimization,
                                        DeductionValidationResult deductionResult,
                                        RiskAssessment riskAssessment) {
        
        List<String> actions = new ArrayList<>();
        
        // Add optimization-based actions
        addOptimizationActions(actions, optimization);
        
        // Add deduction verification actions
        addDeductionActions(actions, deductionResult, regimeAdvice.getRecommendedRegime());
        
        // Add regime-specific actions
        addRegimeActions(actions, regimeAdvice);
        
        // Add risk-based actions
        addRiskActions(actions, riskAssessment);
        
        // Add income pattern actions
        addIncomePatternActions(actions, riskAssessment);
        
        // Limit to maximum actions
        if (actions.size() > MAX_ACTIONS) {
            actions = actions.subList(0, MAX_ACTIONS);
        }
        
        return actions;
    }

    private void addOptimizationActions(List<String> actions, OptimizationResult optimization) {
        if (optimization == null || optimization.getAdditionalSuggestions().isEmpty()) {
            return;
        }
        
        // Add top 2 optimization suggestions
        int count = 0;
        for (DeductionSuggestion suggestion : optimization.getAdditionalSuggestions()) {
            if (count >= 2) break;
            
            String action = String.format(
                "Consider investing ₹%,.0f more in %s (%s) to save ₹%,.0f tax",
                suggestion.getSuggestedAmount(),
                suggestion.getSectionCode(),
                suggestion.getDescription(),
                suggestion.getPotentialTaxSavings()
            );
            actions.add(action);
            count++;
        }
    }

    private void addDeductionActions(List<String> actions, 
                                     DeductionValidationResult deductionResult,
                                     Regime regime) {
        if (deductionResult == null) {
            return;
        }
        
        // Check for unverified deductions
        long unverifiedCount = deductionResult.getValidatedClaims().stream()
            .filter(c -> c.getVerificationStatus() == VerificationStatus.CLAIMED)
            .count();
        
        if (unverifiedCount > 0) {
            actions.add(String.format(
                "Verify %d deduction(s) with supporting documents before filing",
                unverifiedCount
            ));
        }
        
        // Check for rejected deductions
        long rejectedCount = deductionResult.getValidatedClaims().stream()
            .filter(c -> c.getVerificationStatus() == VerificationStatus.REJECTED)
            .count();
        
        if (rejectedCount > 0) {
            actions.add(String.format(
                "Review %d rejected deduction(s) - may need to appeal or adjust claim",
                rejectedCount
            ));
        }
        
        // Check for section-specific issues
        BigDecimal disallowed80C = deductionResult.getDisallowedAmount();
        if (disallowed80C.compareTo(BigDecimal.ZERO) > 0) {
            actions.add(String.format(
                "Section 80C limit exceeded by ₹%,.0f - review investments for FY 2024-25",
                disallowed80C
            ));
        }
    }

    private void addRegimeActions(List<String> actions, RegimeAdvisor.RegimeAdvice regimeAdvice) {
        if (regimeAdvice.getRecommendedRegime() == Regime.OLD) {
            // Form 10-IEA deadline
            String deadline = getFormDeadline();
            actions.add("File Form 10-IEA by " + deadline + " to opt for Old Regime");
            
            // Check if there are caveats about documentation
            boolean hasDocCaveat = regimeAdvice.getCaveats().stream()
                .anyMatch(c -> c.toLowerCase().contains("proof") || c.toLowerCase().contains("document"));
            
            if (!hasDocCaveat) {
                actions.add("Maintain organized folder of all deduction proofs for assessment");
            }
        } else {
            actions.add("Confirm no HRA, 80C, or other deductions will be claimed this year");
            
            // New regime is simpler, add note about it
            if (regimeAdvice.getSavings().compareTo(BigDecimal.ZERO) == 0) {
                actions.add("Review: Both regimes equal - New Regime chosen for simplicity");
            }
        }
    }

    private void addRiskActions(List<String> actions, RiskAssessment riskAssessment) {
        if (riskAssessment == null || riskAssessment.getRiskFactors() == null) {
            return;
        }

        if (riskAssessment.hasHighOrCriticalRisks()) {
            actions.add("Consult a Chartered Accountant for complex deduction verification");
        }

        for (String factor : riskAssessment.getRiskFactors()) {
            if (factor != null && !factor.isBlank()) {
                actions.add("Review risk item: " + factor);
                break;
            }
        }
    }

    private void addIncomePatternActions(List<String> actions, RiskAssessment riskAssessment) {
        // Income pattern insights are embedded in risk assessment insights
        // This is a placeholder for any specific income pattern actions
    }

    private String getFormDeadline() {
        // Form 10-IEA deadline is typically before filing return
        // For FY 2024-25, due date would be July 31, 2025
        LocalDate dueDate = LocalDate.of(2025, 7, 31);
        return dueDate.format(DateTimeFormatter.ofPattern("MMMM d, yyyy"));
    }

    // Helper methods for working with FinalRecommendation
    private RegimeAdvisor.RegimeAdvice getRegimeAdvice(FinalRecommendation recommendation) {
        // Reconstruct RegimeAdvice from recommendation
        return new RegimeAdvisor.RegimeAdvice(
            recommendation.getRecommendedRegime() == TaxRegime.OLD ? Regime.OLD : Regime.NEW,
            BigDecimal.valueOf(recommendation.getSavingsAmount()),
            "Recommended based on comprehensive analysis",
            new ArrayList<>(),
            new ArrayList<>()
        );
    }

    private OptimizationResult getOptimizationFromBreakdown(ExplanationBreakdown breakdown) {
        // Try to extract optimization info from breakdown
        // This is a simplified version
        return null;
    }
}
