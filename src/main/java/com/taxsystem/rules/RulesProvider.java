package com.taxsystem.rules;

import java.util.List;

/**
 * Interface for providing access to tax rules.
 * Implementations handle year-aware rule retrieval and validation.
 */
public interface RulesProvider {

    /**
     * Gets tax slab rules for the specified regime, assessment year, and age category.
     *
     * @param regime the tax regime (OLD or NEW)
     * @param assessmentYear the assessment year (e.g., "2024-25")
     * @param age the age of the taxpayer
     * @return the applicable TaxSlabRule
     * @throws RuleNotFoundException if no rule is found for the given parameters
     * @throws IllegalArgumentException if any parameter is invalid
     */
    TaxSlabRule getTaxSlabRules(Regime regime, String assessmentYear, int age);

    /**
     * Gets tax slab rules for the specified regime, assessment year, and age category.
     *
     * @param regime the tax regime
     * @param assessmentYear the assessment year
     * @param ageCategory the age category
     * @return the applicable TaxSlabRule
     * @throws RuleNotFoundException if no rule is found
     */
    TaxSlabRule getTaxSlabRules(Regime regime, String assessmentYear, AgeCategory ageCategory);

    /**
     * Gets rebate rule for the specified regime and assessment year.
     *
     * @param regime the tax regime
     * @param assessmentYear the assessment year
     * @return the applicable RebateRule
     * @throws RuleNotFoundException if no rule is found
     */
    RebateRule getRebateRule(Regime regime, String assessmentYear);

    /**
     * Gets surcharge rule for the specified assessment year.
     *
     * @param assessmentYear the assessment year
     * @return the applicable SurchargeRule
     * @throws RuleNotFoundException if no rule is found
     */
    SurchargeRule getSurchargeRule(String assessmentYear);

    /**
     * Gets cess rule for the specified assessment year.
     *
     * @param assessmentYear the assessment year
     * @return the applicable CessRule
     * @throws RuleNotFoundException if no rule is found
     */
    CessRule getCessRule(String assessmentYear);

    /**
     * Gets all deduction rules for the specified regime and assessment year.
     *
     * @param regime the tax regime
     * @param assessmentYear the assessment year
     * @return list of applicable DeductionRule objects
     * @throws RuleNotFoundException if no rules are found
     */
    List<DeductionRule> getDeductionRules(Regime regime, String assessmentYear);

    /**
     * Gets marginal relief rule for the specified assessment year.
     *
     * @param assessmentYear the assessment year
     * @return the applicable MarginalReliefRule
     * @throws RuleNotFoundException if no rule is found
     */
    MarginalReliefRule getMarginalReliefRule(String assessmentYear);

    /**
     * Exception thrown when a requested rule cannot be found.
     */
    class RuleNotFoundException extends RuntimeException {
        public RuleNotFoundException(String message) {
            super(message);
        }

        public RuleNotFoundException(String message, Throwable cause) {
            super(message, cause);
        }
    }
}
