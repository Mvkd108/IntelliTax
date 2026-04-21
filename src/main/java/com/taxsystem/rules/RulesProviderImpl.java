package com.taxsystem.rules;

import java.util.List;
import java.util.Objects;

/**
 * Implementation of RulesProvider that uses RulesRegistry internally.
 * Provides year-aware access with validation.
 */
public class RulesProviderImpl implements RulesProvider {

    private final RulesRegistry rulesRegistry;

    /**
     * Creates a new RulesProviderImpl using the default RulesRegistry instance.
     */
    public RulesProviderImpl() {
        this.rulesRegistry = RulesRegistry.getInstance();
    }

    /**
     * Creates a new RulesProviderImpl with the specified RulesRegistry.
     * Useful for testing with a mock registry.
     *
     * @param rulesRegistry the rules registry to use
     */
    public RulesProviderImpl(RulesRegistry rulesRegistry) {
        this.rulesRegistry = Objects.requireNonNull(rulesRegistry, "rulesRegistry cannot be null");
    }

    @Override
    public TaxSlabRule getTaxSlabRules(Regime regime, String assessmentYear, int age) {
        validateRegime(regime);
        validateAssessmentYear(assessmentYear);
        validateAge(age);

        AgeCategory ageCategory = AgeCategory.fromAge(age);
        TaxSlabRule rule = rulesRegistry.getSlabRulesForRegimeAndYear(regime, assessmentYear, ageCategory);

        if (rule == null) {
            throw new RuleNotFoundException(
                    String.format("No tax slab rule found for regime=%s, ay=%s, age=%d, category=%s",
                            regime, assessmentYear, age, ageCategory));
        }

        return rule;
    }

    @Override
    public TaxSlabRule getTaxSlabRules(Regime regime, String assessmentYear, AgeCategory ageCategory) {
        validateRegime(regime);
        validateAssessmentYear(assessmentYear);
        Objects.requireNonNull(ageCategory, "ageCategory cannot be null");

        TaxSlabRule rule = rulesRegistry.getSlabRulesForRegimeAndYear(regime, assessmentYear, ageCategory);

        if (rule == null) {
            throw new RuleNotFoundException(
                    String.format("No tax slab rule found for regime=%s, ay=%s, category=%s",
                            regime, assessmentYear, ageCategory));
        }

        return rule;
    }

    @Override
    public RebateRule getRebateRule(Regime regime, String assessmentYear) {
        validateRegime(regime);
        validateAssessmentYear(assessmentYear);

        RebateRule rule = rulesRegistry.getRebateRuleForRegimeAndYear(regime, assessmentYear);

        if (rule == null) {
            throw new RuleNotFoundException(
                    String.format("No rebate rule found for regime=%s, ay=%s", regime, assessmentYear));
        }

        return rule;
    }

    @Override
    public SurchargeRule getSurchargeRule(String assessmentYear) {
        validateAssessmentYear(assessmentYear);

        SurchargeRule rule = rulesRegistry.getSurchargeRule(assessmentYear);

        if (rule == null) {
            throw new RuleNotFoundException(
                    String.format("No surcharge rule found for ay=%s", assessmentYear));
        }

        return rule;
    }

    @Override
    public CessRule getCessRule(String assessmentYear) {
        validateAssessmentYear(assessmentYear);

        CessRule rule = rulesRegistry.getCessRule(assessmentYear);

        if (rule == null) {
            throw new RuleNotFoundException(
                    String.format("No cess rule found for ay=%s", assessmentYear));
        }

        return rule;
    }

    @Override
    public List<DeductionRule> getDeductionRules(Regime regime, String assessmentYear) {
        validateRegime(regime);
        validateAssessmentYear(assessmentYear);

        List<DeductionRule> rules = rulesRegistry.getDeductionRulesForRegime(regime, assessmentYear);

        if (rules.isEmpty()) {
            throw new RuleNotFoundException(
                    String.format("No deduction rules found for regime=%s, ay=%s", regime, assessmentYear));
        }

        return rules;
    }

    @Override
    public MarginalReliefRule getMarginalReliefRule(String assessmentYear) {
        validateAssessmentYear(assessmentYear);

        // Get from registry - may need to search all
        MarginalReliefRule rule = rulesRegistry.getAllMarginalReliefRules().values().stream()
                .filter(r -> r.getReference().getAssessmentYear().equals(assessmentYear))
                .findFirst()
                .orElse(null);

        if (rule == null) {
            throw new RuleNotFoundException(
                    String.format("No marginal relief rule found for ay=%s", assessmentYear));
        }

        return rule;
    }

    // ==================== VALIDATION METHODS ====================

    private void validateRegime(Regime regime) {
        Objects.requireNonNull(regime, "regime cannot be null");
    }

    private void validateAssessmentYear(String assessmentYear) {
        Objects.requireNonNull(assessmentYear, "assessmentYear cannot be null");
        if (!assessmentYear.matches("\\d{4}-\\d{2}")) {
            throw new IllegalArgumentException(
                    "Invalid assessment year format. Expected: YYYY-YY, got: " + assessmentYear);
        }
    }

    private void validateAge(int age) {
        if (age < 0 || age > 150) {
            throw new IllegalArgumentException("Age must be between 0 and 150, got: " + age);
        }
    }
}
