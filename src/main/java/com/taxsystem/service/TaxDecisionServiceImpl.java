/*
 * Copyright (c) 2026 Intelligent Tax Decision System
 * Licensed under the MIT License
 */
package com.taxsystem.service;

import com.taxsystem.decision.DecisionEngine;
import com.taxsystem.engine.*;
import com.taxsystem.model.*;
import com.taxsystem.rules.Regime;
import com.taxsystem.rules.RulesProvider;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.regex.Pattern;

/**
 * Implementation of {@link TaxDecisionService} that orchestrates all
 * tax computation and analysis engines.
 *
 * <p>This implementation is thread-safe and stateless. All engines are
 * injected at construction time and reused across all requests.</p>
 *
 * @author Intelligent Tax Decision System
 * @version 1.0.0
 */
public class TaxDecisionServiceImpl implements TaxDecisionService {

    private static final Logger logger = LoggerFactory.getLogger(TaxDecisionServiceImpl.class);
    private static final Pattern PAN_PATTERN = Pattern.compile("[A-Z]{5}[0-9]{4}[A-Z]{1}");
    private static final Pattern ASSESSMENT_YEAR_PATTERN = Pattern.compile("\\d{4}-\\d{2}");
    private static final String[] SUPPORTED_ASSESSMENT_YEARS = {"2024-25", "2025-26"};

    // Injected engines (stateless, thread-safe)
    private final DecisionEngine decisionEngine;
    private final TaxCalculationEngine taxCalculationEngine;
    private final DeductionEngine deductionEngine;
    private final ProbabilityEngine probabilityEngine;
    private final RiskEngine riskEngine;
    private final com.taxsystem.engine.RegimeComparator regimeComparator;
    private final RulesProvider rulesProvider;

    /**
     * Constructs service with all required engines.
     */
    public TaxDecisionServiceImpl(DecisionEngine decisionEngine,
                                    TaxCalculationEngine taxCalculationEngine,
                                    DeductionEngine deductionEngine,
                                    ProbabilityEngine probabilityEngine,
                                    RiskEngine riskEngine,
                                    com.taxsystem.engine.RegimeComparator regimeComparator,
                                    RulesProvider rulesProvider) {
        this.decisionEngine = decisionEngine;
        this.taxCalculationEngine = taxCalculationEngine;
        this.deductionEngine = deductionEngine;
        this.probabilityEngine = probabilityEngine;
        this.riskEngine = riskEngine;
        this.regimeComparator = regimeComparator;
        this.rulesProvider = rulesProvider;
    }

    @Override
    public TaxAnalysisResult analyzeTaxpayer(Taxpayer taxpayer, String assessmentYear) {
        return analyzeTaxpayer(taxpayer, assessmentYear, Collections.emptyList());
    }

    @Override
    public TaxAnalysisResult analyzeTaxpayer(Taxpayer taxpayer, String assessmentYear, List<DeductionClaim> claims) {
        String operationId = generateOperationId();
        logger.info("[{}] Starting tax analysis for taxpayer: {}, AY: {}", operationId, taxpayer.getId(), assessmentYear);

        try {
            // Validate inputs
            validateTaxpayer(taxpayer);
            validateAssessmentYear(assessmentYear);

            // Create normalized profile
            NormalizedTaxProfile profile = createNormalizedProfile(taxpayer, assessmentYear, claims);

            // Run decision engine
            FinalRecommendation recommendation = decisionEngine.generateRecommendation(profile);

            // Build result
            return new TaxAnalysisResult(
                taxpayer.getId(),
                assessmentYear,
                recommendation.getRecommendedRegime(),
                recommendation.getOldRegimeResult(),
                recommendation.getNewRegimeResult(),
                recommendation.getRiskAssessment(),
                recommendation.getProbabilityAssessment(),
                recommendation.getOptimizationResult() != null ? 
                    recommendation.getOptimizationResult().getSuggestions() : Collections.emptyList(),
                recommendation.getExplanation(),
                recommendation.getNextActions(),
                recommendation.getAdvisoryDisclaimer()
            );

        } catch (Exception e) {
            logger.error("[{}] Tax analysis failed: {}", operationId, e.getMessage(), e);
            throw new ServiceException("Tax analysis failed: " + e.getMessage(), e);
        }
    }

    @Override
    public RegimeComparisonResult compareRegimes(Taxpayer taxpayer, String assessmentYear) {
        String operationId = generateOperationId();
        logger.info("[{}] Comparing regimes for taxpayer: {}, AY: {}", operationId, taxpayer.getId(), assessmentYear);

        try {
            validateTaxpayer(taxpayer);
            validateAssessmentYear(assessmentYear);

            NormalizedTaxProfile profile = createNormalizedProfile(taxpayer, assessmentYear, Collections.emptyList());

            TaxComputationResult oldResult = taxCalculationEngine.computeOldRegimeTax(profile);
            TaxComputationResult newResult = taxCalculationEngine.computeNewRegimeTax(profile);

            Regime recommended = oldResult.getFinalTaxPayable().compareTo(newResult.getFinalTaxPayable()) <= 0 
                ? Regime.OLD : Regime.NEW;

            return new RegimeComparisonResult(oldResult, newResult, recommended);

        } catch (Exception e) {
            logger.error("[{}] Regime comparison failed: {}", operationId, e.getMessage(), e);
            throw new ServiceException("Regime comparison failed: " + e.getMessage(), e);
        }
    }

    @Override
    public List<DeductionSuggestion> getDeductionSuggestions(Taxpayer taxpayer, String assessmentYear) {
        try {
            validateTaxpayer(taxpayer);
            validateAssessmentYear(assessmentYear);

            NormalizedTaxProfile profile = createNormalizedProfile(taxpayer, assessmentYear, Collections.emptyList());
            
            // Only suggest for old regime
            if (profile.getRegimeSelected() == TaxRegime.NEW) {
                return Collections.emptyList();
            }

            return deductionEngine.suggestAdditionalDeductions(profile, profile.getDeductionClaims());
        } catch (Exception e) {
            logger.error("Failed to get deduction suggestions: {}", e.getMessage(), e);
            return Collections.emptyList();
        }
    }

    @Override
    public ValidationResult validateProfile(NormalizedTaxProfile profile) {
        List<ValidationError> errors = new ArrayList<>();
        List<ValidationWarning> warnings = new ArrayList<>();

        if (profile == null) {
            errors.add(new ValidationError("profile", "PROFILE_NULL", "Profile cannot be null"));
            return new ValidationResult(false, errors, warnings);
        }

        if (profile.getIncome() == null || profile.getIncome().compareTo(BigDecimal.ZERO) < 0) {
            errors.add(new ValidationError("income", "INCOME_INVALID", "Income cannot be null or negative"));
        }

        if (profile.getDeductions() == null || profile.getDeductions().compareTo(BigDecimal.ZERO) < 0) {
            errors.add(new ValidationError("deductions", "DEDUCTIONS_INVALID", "Deductions cannot be negative"));
        }

        boolean supportedYear = false;
        for (String year : SUPPORTED_ASSESSMENT_YEARS) {
            if (year.equals(profile.getAssessmentYear())) {
                supportedYear = true;
                break;
            }
        }
        if (!supportedYear) {
            errors.add(new ValidationError("assessmentYear", "YEAR_UNSUPPORTED", 
                "Unsupported assessment year. Supported: 2024-25, 2025-26"));
        }

        return new ValidationResult(errors.isEmpty(), errors, warnings);
    }

    @Override
    public List<String> getSupportedAssessmentYears() {
        return List.of(SUPPORTED_ASSESSMENT_YEARS);
    }

    @Override
    public List<String> getSupportedDeductions(String assessmentYear, Regime regime) {
        if (!isValidAssessmentYear(assessmentYear)) {
            return Collections.emptyList();
        }
        
        return rulesProvider.getDeductionRules(regime, assessmentYear).stream()
            .map(r -> r.getSection())
            .toList();
    }

    // ============ Helper Methods ============

    private NormalizedTaxProfile createNormalizedProfile(Taxpayer taxpayer, String assessmentYear, List<DeductionClaim> claims) {
        return new NormalizedTaxProfile.Builder()
            .taxpayerId(taxpayer.getId())
            .income(taxpayer.getTotalIncome())
            .deductions(calculateTotalDeductions(claims))
            .deductionClaims(claims != null ? claims : Collections.emptyList())
            .age(taxpayer.getAge())
            .assessmentYear(assessmentYear)
            .regimeSelected(TaxRegime.NEW) // Default to new regime
            .incomeHistory(taxpayer.getIncomeHistory())
            .build();
    }

    private BigDecimal calculateTotalDeductions(List<DeductionClaim> claims) {
        if (claims == null || claims.isEmpty()) {
            return BigDecimal.ZERO;
        }
        return claims.stream()
            .map(DeductionClaim::getAllowedAmount)
            .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    private void validateTaxpayer(Taxpayer taxpayer) {
        if (taxpayer == null) {
            throw new IllegalArgumentException("Taxpayer cannot be null");
        }
        if (taxpayer.getId() == null || taxpayer.getId().isEmpty()) {
            throw new IllegalArgumentException("Taxpayer ID is required");
        }
        if (taxpayer.getAge() < 0 || taxpayer.getAge() > 120) {
            throw new IllegalArgumentException("Invalid taxpayer age");
        }
    }

    private void validateAssessmentYear(String assessmentYear) {
        if (assessmentYear == null || assessmentYear.isEmpty()) {
            throw new IllegalArgumentException("Assessment year is required");
        }
        if (!ASSESSMENT_YEAR_PATTERN.matcher(assessmentYear).matches()) {
            throw new IllegalArgumentException("Invalid assessment year format. Expected: YYYY-YY");
        }
        if (!isValidAssessmentYear(assessmentYear)) {
            throw new IllegalArgumentException("Unsupported assessment year: " + assessmentYear + 
                ". Supported years: 2024-25, 2025-26");
        }
    }

    private boolean isValidAssessmentYear(String assessmentYear) {
        for (String year : SUPPORTED_ASSESSMENT_YEARS) {
            if (year.equals(assessmentYear)) {
                return true;
            }
        }
        return false;
    }

    private String generateOperationId() {
        return "TXN" + System.currentTimeMillis();
    }
}
