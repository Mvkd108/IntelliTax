package com.taxsystem.decision;

import com.taxsystem.model.DeductionSuggestion;
import com.taxsystem.model.OptimizationResult;
import com.taxsystem.model.ProbabilityAssessment;
import com.taxsystem.model.RiskAssessment;
import com.taxsystem.model.TaxComputationResult;
import com.taxsystem.rules.Regime;

import java.util.ArrayList;
import java.util.List;

/**
 * Generates human-readable explanations for tax recommendations.
 */
public class RecommendationExplainer {

    public String generateExplanation(ExplanationBreakdown breakdown) {
        return breakdown.getRegimeComparisonExplanation()
            + "\n\n" + breakdown.getDeductionExplanation()
            + "\n\n" + breakdown.getRiskExplanation()
            + "\n\n" + breakdown.getIncomePatternExplanation();
    }

    public ExplanationBreakdown generateStructuredExplanation(
        RegimeAdvice regimeAdvice,
        TaxComputationResult oldResult,
        TaxComputationResult newResult,
        RiskAssessment riskAssessment,
        ProbabilityAssessment probabilityAssessment,
        OptimizationResult optimization) {
        return new ExplanationBreakdown(
            explainRegimeChoice(regimeAdvice.getRecommendedRegime(), oldResult, newResult),
            explainOptimization(optimization),
            String.join("; ", explainRiskFactors(riskAssessment)),
            explainIncomePattern(probabilityAssessment),
            generateNextActions(regimeAdvice, optimization, riskAssessment),
            ""
        );
    }

    public String explainRegimeChoice(Regime recommended, TaxComputationResult oldResult, TaxComputationResult newResult) {
        double oldTax = oldResult.getTotalTaxPayable();
        double newTax = newResult.getTotalTaxPayable();
        double diff = Math.abs(oldTax - newTax);
        return (recommended == Regime.OLD ? "OLD" : "NEW") + " regime recommended. "
            + String.format("Old tax: %.2f, New tax: %.2f, Difference: %.2f", oldTax, newTax, diff);
    }

    public List<String> explainRiskFactors(RiskAssessment riskAssessment) {
        if (riskAssessment == null) return List.of("Risk assessment unavailable");
        List<String> details = new ArrayList<>();
        details.add("Risk score: " + riskAssessment.getRiskScore());
        details.addAll(riskAssessment.getRiskFactors());
        return details;
    }

    public String explainOptimization(OptimizationResult optimization) {
        if (optimization == null || optimization.getAdditionalSuggestions().isEmpty()) {
            return "No additional optimization opportunities identified.";
        }
        StringBuilder sb = new StringBuilder("Optimization suggestions: ");
        for (DeductionSuggestion suggestion : optimization.getAdditionalSuggestions()) {
            sb.append(String.format("[%s %.2f save %.2f] ",
                suggestion.getSectionCode(), suggestion.getSuggestedAmount(), suggestion.getPotentialTaxSavings()));
        }
        return sb.toString().trim();
    }

    public String explainIncomePattern(ProbabilityAssessment probability) {
        if (probability == null) return "Income pattern unavailable.";
        return "Pattern: " + probability.getPattern().getDisplayName()
            + ", stability: " + probability.getStabilityScore();
    }

    private List<String> generateNextActions(RegimeAdvice regimeAdvice,
                                             OptimizationResult optimization,
                                             RiskAssessment riskAssessment) {
        List<String> actions = new ArrayList<>();
        actions.add(regimeAdvice.getRecommendedRegime() == Regime.OLD
            ? "Collect all deduction documents"
            : "Confirm no old-regime deductions are claimed");
        if (optimization != null && !optimization.getAdditionalSuggestions().isEmpty()) {
            actions.add("Review top deduction suggestion");
        }
        if (riskAssessment != null && riskAssessment.hasHighOrCriticalRisks()) {
            actions.add("Consult a CA for high risk profile");
        }
        return actions;
    }
}
