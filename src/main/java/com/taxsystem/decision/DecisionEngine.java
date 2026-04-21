package com.taxsystem.decision;

import com.taxsystem.engine.DeductionEngine;
import com.taxsystem.engine.DeductionValidationResult;
import com.taxsystem.engine.ProbabilityEngine;
import com.taxsystem.engine.RiskEngine;
import com.taxsystem.engine.TaxCalculationEngine;
import com.taxsystem.model.*;
import com.taxsystem.rules.Regime;

import static com.taxsystem.model.TaxRegime.OLD;
import static com.taxsystem.model.TaxRegime.NEW;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

/**
 * Main orchestrator for the Intelligent Tax Decision System (India).
 * Combines all engines to generate final tax regime recommendations.
 * 
 * Thread-safe design - all engines are stateless and injected.
 */
public class DecisionEngine {

    private static final String[] SUPPORTED_ASSESSMENT_YEARS = {"2024-25", "2025-26"};

    // Injected dependencies (stateless engines)
    private final TaxCalculationEngine taxEngine;
    private final DeductionEngine deductionEngine;
    private final ProbabilityEngine probabilityEngine;
    private final RiskEngine riskEngine;

    // Helper components
    private final RecommendationExplainer explainer;
    private final RegimeAdvisor regimeAdvisor;
    private final NextActionGenerator actionGenerator;
    private final AdvisoryDisclaimerGenerator disclaimerGenerator;
    private final LegalBasisFormatter legalBasisFormatter;

    /**
     * Constructs DecisionEngine with all required dependencies.
     */
    public DecisionEngine(TaxCalculationEngine taxEngine,
                          DeductionEngine deductionEngine,
                          ProbabilityEngine probabilityEngine,
                          RiskEngine riskEngine) {
        if (taxEngine == null || deductionEngine == null || 
            probabilityEngine == null || riskEngine == null) {
            throw new IllegalArgumentException("All engine dependencies are required");
        }
        
        this.taxEngine = taxEngine;
        this.deductionEngine = deductionEngine;
        this.probabilityEngine = probabilityEngine;
        this.riskEngine = riskEngine;
        
        // Initialize helper components
        this.explainer = new RecommendationExplainer();
        this.regimeAdvisor = new RegimeAdvisor();
        this.actionGenerator = new NextActionGenerator();
        this.disclaimerGenerator = new AdvisoryDisclaimerGenerator();
        this.legalBasisFormatter = new LegalBasisFormatter();
    }

    /**
     * Main method - generates comprehensive tax recommendation.
     * Follows the 10-step decision flow with graceful error handling.
     */
    public FinalRecommendation generateRecommendation(NormalizedTaxProfile profile) {
        try {
            validateProfile(profile);
            TaxComputationResult oldRegimeResult = taxEngine.computeOldRegimeTax(profile);
            TaxComputationResult newRegimeResult = taxEngine.computeNewRegimeTax(profile);
            ProbabilityAssessment probabilityAssessment = runProbabilityAnalysis(profile);
            DeductionValidationResult deductionResult = runDeductionProcessing(profile);
            RiskAssessment riskAssessment = runRiskAssessment(profile, deductionResult, probabilityAssessment);

            RegimeAdvisor.RegimeAdvice regimeAdvice = regimeAdvisor.advise(
                profile, oldRegimeResult, newRegimeResult, riskAssessment, probabilityAssessment
            );
            OptimizationResult optimization = runOptimization(profile, regimeAdvice.getRecommendedRegime());
            List<String> nextActions = actionGenerator.generateActions(regimeAdvice, optimization, deductionResult, riskAssessment);
            BigDecimal savings = calculateSavings(oldRegimeResult, newRegimeResult, regimeAdvice.getRecommendedRegime());
            TaxRegime recommendedRegime = regimeAdvice.getRecommendedRegime() == Regime.OLD ? OLD : NEW;

            return new FinalRecommendation.Builder()
                .taxPayerId(profile.getTaxpayerId() == null ? "UNKNOWN" : profile.getTaxpayerId())
                .recommendedRegime(recommendedRegime)
                .recommendationReason(regimeAdvice.getPrimaryReason())
                .oldRegimeTax(oldRegimeResult.getFinalTaxPayable())
                .newRegimeTax(newRegimeResult.getFinalTaxPayable())
                .savingsWithRecommendedRegime(savings.doubleValue())
                .riskAssessmentSummary(riskAssessment)
                .probabilityAssessmentSummary(probabilityAssessment)
                .optimizationResultSummary(optimization)
                .specificNextActions(nextActions)
                .advisoryDisclaimer(disclaimerGenerator.generateBriefDisclaimer())
                .legalBasisReferences(legalBasisFormatter.formatLegalReferences(
                    regimeAdvice.getRecommendedRegime() == Regime.OLD ? oldRegimeResult : newRegimeResult))
                .build();
        } catch (Exception e) {
            return createErrorRecommendation("Decision generation failed: " + e.getMessage());
        }
    }

    // ============ Step Implementations ============

    private void validateProfile(NormalizedTaxProfile profile) {
        if (profile == null) {
            throw new IllegalArgumentException("Tax profile cannot be null");
        }
        
        if (profile.getAssessmentYear() == null || profile.getAssessmentYear().isEmpty()) {
            throw new IllegalArgumentException("Assessment year is required");
        }
        
        boolean supportedYear = false;
        for (String year : SUPPORTED_ASSESSMENT_YEARS) {
            if (year.equals(profile.getAssessmentYear())) {
                supportedYear = true;
                break;
            }
        }
        if (!supportedYear) {
            throw new IllegalArgumentException("Unsupported assessment year: " + profile.getAssessmentYear());
        }
        
        if (profile.getIncome() < 0) {
            throw new IllegalArgumentException("Income cannot be negative");
        }
        if (profile.getDeductions() < 0) {
            throw new IllegalArgumentException("Deductions cannot be negative");
        }
    }

    private ProbabilityAssessment runProbabilityAnalysis(NormalizedTaxProfile profile) {
        // Use the taxpayer ID for probability analysis
        // Probability engine works with income history directly
        List<Double> incomeHistory = new ArrayList<>();
        if (profile.getIncomeHistory() != null) {
            for (java.math.BigDecimal income : profile.getIncomeHistory()) {
                incomeHistory.add(income.doubleValue());
            }
        }
        
        // If no history, create a single-point assessment
        if (incomeHistory.isEmpty()) {
            incomeHistory.add(profile.getIncome());
        }
        
        TaxpayerType type = TaxpayerType.SALARIED; // Default
        return probabilityEngine.analyzeIncomePattern(incomeHistory, type);
    }

    private DeductionValidationResult runDeductionProcessing(NormalizedTaxProfile profile) {
        List<DeductionClaim> claims = profile.getDeductionClaims();
        if (claims == null || claims.isEmpty()) {
            return createEmptyDeductionResult();
        }
        return deductionEngine.validateAndComputeDeductions(profile, claims);
    }

    private RiskAssessment runRiskAssessment(NormalizedTaxProfile profile,
                                              DeductionValidationResult deductionResult,
                                              ProbabilityAssessment probabilityAssessment) {
        List<DeductionClaim> claims = deductionResult != null ? 
            deductionResult.getValidatedClaims() : new ArrayList<>();
        return riskEngine.assessRisk(profile, claims, probabilityAssessment);
    }

    private OptimizationResult runOptimization(NormalizedTaxProfile profile, Regime regime) {
        List<DeductionClaim> claims = profile.getDeductionClaims();
        if (claims == null) {
            claims = new ArrayList<>();
        }
        
        // For old regime, suggest additional deductions
        List<DeductionSuggestion> suggestions = regime == Regime.OLD
            ? deductionEngine.suggestAdditionalDeductions(profile, claims)
            : List.of();
        return new OptimizationResult(
            suggestions,
            BigDecimal.ZERO,
            calculateTotalPotentialSavings(suggestions),
            suggestions,
            regime == Regime.OLD
                ? "Additional deduction opportunities identified"
                : "New Regime has limited deduction opportunities"
        );
    }

    private BigDecimal calculateTotalPotentialSavings(List<DeductionSuggestion> suggestions) {
        BigDecimal total = BigDecimal.ZERO;
        for (DeductionSuggestion s : suggestions) {
            total = total.add(BigDecimal.valueOf(s.getPotentialTaxSavings()));
        }
        return total;
    }

    // ============ Helper Methods ============

    private BigDecimal calculateSavings(TaxComputationResult oldResult, 
                                        TaxComputationResult newResult, 
                                        Regime recommended) {
        BigDecimal oldTax = BigDecimal.valueOf(oldResult.getFinalTaxPayable());
        BigDecimal newTax = BigDecimal.valueOf(newResult.getFinalTaxPayable());
        return recommended == Regime.OLD
            ? newTax.subtract(oldTax).max(BigDecimal.ZERO)
            : oldTax.subtract(newTax).max(BigDecimal.ZERO);
    }

    private ProbabilityAssessment createDefaultProbabilityAssessment() {
        return new ProbabilityAssessment.Builder()
            .taxPayerId("UNKNOWN")
            .incomeMean(0)
            .incomeStdDev(0)
            .pattern(IncomePatternClassification.STABLE)
            .interpretation("Default assessment - insufficient data for analysis")
            .stabilityScore(50.0)
            .forecastedMinIncome(0)
            .forecastedMaxIncome(0)
            .confidenceLevel(0.5)
            .build();
    }

    private RiskAssessment createDefaultRiskAssessment() {
        return new RiskAssessment.Builder()
            .taxPayerId("UNKNOWN")
            .riskScore(0)
            .summary("Risk assessment unavailable - review all documentation carefully")
            .overallSeverity(RiskLevel.LOW)
            .deductionToIncomeRatio(0.0)
            .build();
    }

    private DeductionValidationResult createEmptyDeductionResult() {
        return new DeductionValidationResult(
            new ArrayList<>(), new ArrayList<>(), 
            BigDecimal.ZERO, BigDecimal.ZERO, BigDecimal.ZERO, 
            new java.util.HashMap<>()
        );
    }

    private FinalRecommendation createErrorRecommendation(String errorMessage) {
        return new FinalRecommendation.Builder()
            .taxPayerId("UNKNOWN")
            .recommendedRegime(TaxRegime.NEW)
            .recommendationReason(errorMessage)
            .oldRegimeTax(0)
            .newRegimeTax(0)
            .savingsWithRecommendedRegime(0)
            .advisoryDisclaimer(disclaimerGenerator.generateBriefDisclaimer())
            .build();
    }
}
