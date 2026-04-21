package com.taxsystem.decision;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Structured breakdown of recommendation explanation.
 * Used by RecommendationExplainer and FinalRecommendation.
 */
public class ExplanationBreakdown {
    
    private final String regimeComparisonExplanation;
    private final String deductionExplanation;
    private final String riskExplanation;
    private final String incomePatternExplanation;
    private final List<String> nextActions;
    private final String disclaimer;

    public ExplanationBreakdown(String regimeComparisonExplanation, String deductionExplanation,
                                String riskExplanation, String incomePatternExplanation,
                                List<String> nextActions, String disclaimer) {
        this.regimeComparisonExplanation = regimeComparisonExplanation != null ? regimeComparisonExplanation : "";
        this.deductionExplanation = deductionExplanation != null ? deductionExplanation : "";
        this.riskExplanation = riskExplanation != null ? riskExplanation : "";
        this.incomePatternExplanation = incomePatternExplanation != null ? incomePatternExplanation : "";
        this.nextActions = nextActions != null ? new ArrayList<>(nextActions) : new ArrayList<>();
        this.disclaimer = disclaimer != null ? disclaimer : "";
    }

    // Getters
    public String getRegimeComparisonExplanation() {
        return regimeComparisonExplanation;
    }

    public String getDeductionExplanation() {
        return deductionExplanation;
    }

    public String getRiskExplanation() {
        return riskExplanation;
    }

    public String getIncomePatternExplanation() {
        return incomePatternExplanation;
    }

    public List<String> getNextActions() {
        return Collections.unmodifiableList(nextActions);
    }

    public String getDisclaimer() {
        return disclaimer;
    }

    @Override
    public String toString() {
        return "ExplanationBreakdown{" +
            "regimeComparison='" + regimeComparisonExplanation + '\'' +
            ", deductionExplanation='" + deductionExplanation + '\'' +
            ", riskExplanation='" + riskExplanation + '\'' +
            ", nextActions=" + nextActions.size() +
            '}';
    }
}
