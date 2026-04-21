/*
 * Copyright (c) 2026 Intelligent Tax Decision System
 * Licensed under the MIT License
 */
package com.taxsystem.service;

import com.taxsystem.model.DeductionClaim;
import com.taxsystem.model.DeductionSuggestion;
import com.taxsystem.model.NormalizedTaxProfile;
import com.taxsystem.model.Taxpayer;
import com.taxsystem.rules.Regime;

import java.util.List;

/**
 * Main service interface for the Intelligent Tax Decision System (India).
 * This is the primary API facade that external clients use to interact
 * with the tax decision system.
 *
 * <p>The service provides comprehensive tax analysis capabilities:
 * <ul>
 *   <li>Complete taxpayer analysis with regime recommendation</li>
 *   <li>Side-by-side regime comparison</li>
 *   <li>Deduction optimization suggestions</li>
 *   <li>Profile validation</li>
 *   <li>System metadata queries</li>
 * </ul></p>
 *
 * <p><strong>Thread Safety:</strong> Implementations of this interface
 * must be thread-safe and stateless. All engines should be created once
 * and reused across multiple requests.</p>
 *
 * <p><strong>Error Handling:</strong> All methods may throw
 * {@link ServiceException} for business logic errors (invalid input,
 * unsupported years, computation failures). Runtime exceptions
 * from underlying engines are caught and wrapped.</p>
 *
 * @author Intelligent Tax Decision System
 * @version 1.0.0
 * @since 2026-04-21
 * @see TaxDecisionServiceImpl
 * @see TaxAnalysisResult
 * @see RegimeComparisonResult
 * @see ServiceException
 */
public interface TaxDecisionService {

    /**
     * Performs comprehensive tax analysis for a taxpayer.
     * Computes tax under both regimes, performs risk and probability
     * assessments, and provides optimization suggestions.
     *
     * <p>This is the main entry point for tax analysis. It creates a
     * normalized profile from the taxpayer data and orchestrates all
     * engines to generate a complete recommendation.</p>
     *
     * @param taxpayer       the taxpayer to analyze (cannot be null)
     * @param assessmentYear the assessment year in format "YYYY-YY" (e.g., "2024-25")
     * @return comprehensive tax analysis result
     * @throws ServiceException if validation fails, year is unsupported, or computation error occurs
     * @throws IllegalArgumentException if taxpayer is null or assessment year is invalid
     */
    TaxAnalysisResult analyzeTaxpayer(Taxpayer taxpayer, String assessmentYear);

    /**
     * Performs comprehensive tax analysis with explicit deduction claims.
     * This overloaded method allows callers to provide specific deduction
     * claims to be considered in the analysis.
     *
     * <p>Use this method when you have specific deduction information
     * that should be included in the tax computation.</p>
     *
     * @param taxpayer       the taxpayer to analyze (cannot be null)
     * @param assessmentYear the assessment year in format "YYYY-YY"
     * @param claims         list of deduction claims (can be null or empty)
     * @return comprehensive tax analysis result
     * @throws ServiceException if validation fails, year is unsupported, or computation error occurs
     * @throws IllegalArgumentException if taxpayer is null or assessment year is invalid
     */
    TaxAnalysisResult analyzeTaxpayer(Taxpayer taxpayer, String assessmentYear, List<DeductionClaim> claims);

    /**
     * Compares tax liability under Old and New regimes without generating
     * a full recommendation. Useful when callers only need the comparison
     * without the complete analysis.
     *
     * <p>This method is lighter weight than {@link #analyzeTaxpayer} as it
     * only performs tax computations for both regimes without additional
     * assessments or suggestions.</p>
     *
     * @param taxpayer       the taxpayer to compare (cannot be null)
     * @param assessmentYear the assessment year in format "YYYY-YY"
     * @return comparison result with both regimes analyzed
     * @throws ServiceException if validation fails, year is unsupported, or computation error occurs
     * @throws IllegalArgumentException if taxpayer is null or assessment year is invalid
     */
    RegimeComparisonResult compareRegimes(Taxpayer taxpayer, String assessmentYear);

    /**
     * Returns optimization suggestions for the taxpayer based on their
     * profile and the recommended regime.
     *
     * <p>Suggestions include:
     * <ul>
     *   <li>Additional investments under Section 80C</li>
     *   <li>Health insurance top-ups under Section 80D</li>
     *   <li>Additional NPS contributions under Section 80CCD(1B)</li>
     * </ul></p>
     *
     * @param taxpayer       the taxpayer to analyze (cannot be null)
     * @param assessmentYear the assessment year in format "YYYY-YY"
     * @return list of deduction suggestions, sorted by priority
     * @throws ServiceException if validation fails or computation error occurs
     * @throws IllegalArgumentException if taxpayer is null or assessment year is invalid
     */
    List<DeductionSuggestion> getDeductionSuggestions(Taxpayer taxpayer, String assessmentYear);

    /**
     * Validates a normalized tax profile without performing computations.
     * Checks for required fields, valid values, and logical consistency.
     *
     * <p>Use this method to pre-validate profiles before calling other
     * service methods to avoid unnecessary processing.</p>
     *
     * @param profile the normalized tax profile to validate (cannot be null)
     * @return validation result with errors and warnings
     * @throws IllegalArgumentException if profile is null
     */
    ValidationResult validateProfile(NormalizedTaxProfile profile);

    /**
     * Returns the list of supported assessment years.
     * These are the years for which the system has complete tax rules.
     *
     * @return unmodifiable list of assessment year strings in format "YYYY-YY"
     */
    List<String> getSupportedAssessmentYears();

    /**
     * Returns the list of supported deduction sections for a given assessment
     * year and tax regime.
     *
     * <p>For the OLD regime, this includes all standard deductions like
     * 80C, 80D, 80CCD, etc. For the NEW regime, only a limited set is
     * available (80CCD(2), 80CCD(1B), and standard deduction).</p>
     *
     * @param assessmentYear the assessment year in format "YYYY-YY"
     * @param regime         the tax regime (OLD or NEW)
     * @return list of supported section codes (e.g., "80C", "80D")
     * @throws ServiceException if the assessment year is unsupported
     * @throws IllegalArgumentException if assessment year or regime is null/invalid
     */
    List<String> getSupportedDeductions(String assessmentYear, Regime regime);
}
