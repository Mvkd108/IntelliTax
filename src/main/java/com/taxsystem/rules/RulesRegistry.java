package com.taxsystem.rules;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.io.IOException;
import java.io.InputStream;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.*;

/**
 * Central repository for all tax rules.
 * Loads rules from RULES_REGISTRY.json and provides access methods.
 * This class is a singleton and thread-safe.
 */
public class RulesRegistry {

    private static final String RULES_REGISTRY_PATH = "RULES_REGISTRY.json";
    private static RulesRegistry instance;

    private final Map<String, TaxSlabRule> slabRules;
    private final Map<String, RebateRule> rebateRules;
    private final Map<String, SurchargeRule> surchargeRules;
    private final Map<String, MarginalReliefRule> marginalReliefRules;
    private final Map<String, CessRule> cessRules;
    private final Map<String, DeductionRule> deductionRules;

    /**
     * Private constructor for singleton pattern.
     */
    private RulesRegistry() {
        this.slabRules = new HashMap<>();
        this.rebateRules = new HashMap<>();
        this.surchargeRules = new HashMap<>();
        this.marginalReliefRules = new HashMap<>();
        this.cessRules = new HashMap<>();
        this.deductionRules = new HashMap<>();
        loadRulesFromJson();
    }

    /**
     * Gets the singleton instance of RulesRegistry.
     *
     * @return the RulesRegistry instance
     */
    public static synchronized RulesRegistry getInstance() {
        if (instance == null) {
            instance = new RulesRegistry();
        }
        return instance;
    }

    /**
     * Loads all rules from the RULES_REGISTRY.json file.
     */
    private void loadRulesFromJson() {
        ObjectMapper mapper = new ObjectMapper();
        
        try (InputStream is = getClass().getClassLoader().getResourceAsStream(RULES_REGISTRY_PATH)) {
            if (is == null) {
                System.err.println("Rules registry file not found: " + RULES_REGISTRY_PATH);
                return;
            }

            JsonNode root = mapper.readTree(is);

            // Load tax slab rules
            if (root.has("taxSlabRules")) {
                loadTaxSlabRules(root.get("taxSlabRules"));
            }

            // Load rebate rules
            if (root.has("rebateRules")) {
                loadRebateRules(root.get("rebateRules"));
            }

            // Load surcharge rules
            if (root.has("surchargeRules")) {
                loadSurchargeRules(root.get("surchargeRules"));
            }

            // Load marginal relief rules
            if (root.has("marginalReliefRules")) {
                loadMarginalReliefRules(root.get("marginalReliefRules"));
            }

            // Load cess rules
            if (root.has("cessRules")) {
                loadCessRules(root.get("cessRules"));
            }

            // Load deduction rules
            if (root.has("deductionRules")) {
                loadDeductionRules(root.get("deductionRules"));
            }

        } catch (IOException e) {
            System.err.println("Failed to load rules registry: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private void loadTaxSlabRules(JsonNode node) {
        for (JsonNode ruleNode : node) {
            try {
                RuleReference reference = parseRuleReference(ruleNode.get("reference"));
                Regime regime = Regime.valueOf(ruleNode.get("regime").asText());
                AgeCategory ageCategory = AgeCategory.valueOf(ruleNode.get("ageCategory").asText());
                BigDecimal basicExemptionLimit = new BigDecimal(ruleNode.get("basicExemptionLimit").asText());

                TaxSlabRule.Builder builder = new TaxSlabRule.Builder()
                        .reference(reference)
                        .regime(regime)
                        .ageCategory(ageCategory)
                        .basicExemptionLimit(basicExemptionLimit);

                // Parse slabs
                for (JsonNode slabNode : ruleNode.get("slabs")) {
                    long minIncome = slabNode.get("minIncome").asLong();
                    Long maxIncome = slabNode.has("maxIncome") && !slabNode.get("maxIncome").isNull()
                            ? slabNode.get("maxIncome").asLong()
                            : null;
                    BigDecimal rate = new BigDecimal(slabNode.get("rate").asText());
                    String label = slabNode.get("label").asText();

                    builder.addSlab(new TaxSlabRule.Slab(minIncome, maxIncome, rate, label));
                }

                TaxSlabRule rule = builder.build();
                slabRules.put(reference.getRuleId(), rule);
            } catch (Exception e) {
                System.err.println("Failed to parse tax slab rule: " + e.getMessage());
            }
        }
    }

    private void loadRebateRules(JsonNode node) {
        for (JsonNode ruleNode : node) {
            try {
                RuleReference reference = parseRuleReference(ruleNode.get("reference"));
                Regime regime = Regime.valueOf(ruleNode.get("regime").asText());
                BigDecimal maxRebateAmount = new BigDecimal(ruleNode.get("maxRebateAmount").asText());
                BigDecimal incomeThreshold = new BigDecimal(ruleNode.get("incomeThreshold").asText());

                RebateRule.Builder builder = new RebateRule.Builder()
                        .reference(reference)
                        .regime(regime)
                        .maxRebateAmount(maxRebateAmount)
                        .incomeThreshold(incomeThreshold);

                // Parse applicable sections
                if (ruleNode.has("applicableSections")) {
                    for (JsonNode sectionNode : ruleNode.get("applicableSections")) {
                        builder.addApplicableSection(sectionNode.asText());
                    }
                }

                RebateRule rule = builder.build();
                rebateRules.put(reference.getRuleId(), rule);
            } catch (Exception e) {
                System.err.println("Failed to parse rebate rule: " + e.getMessage());
            }
        }
    }

    private void loadSurchargeRules(JsonNode node) {
        for (JsonNode ruleNode : node) {
            try {
                RuleReference reference = parseRuleReference(ruleNode.get("reference"));
                SurchargeRule.TaxpayerCategory category = 
                        SurchargeRule.TaxpayerCategory.valueOf(ruleNode.get("taxpayerCategory").asText());

                SurchargeRule.Builder builder = new SurchargeRule.Builder()
                        .reference(reference)
                        .taxpayerCategory(category);

                // Parse surcharge slabs
                for (JsonNode slabNode : ruleNode.get("slabs")) {
                    long minIncome = slabNode.get("minIncome").asLong();
                    Long maxIncome = slabNode.has("maxIncome") && !slabNode.get("maxIncome").isNull()
                            ? slabNode.get("maxIncome").asLong()
                            : null;
                    BigDecimal rate = new BigDecimal(slabNode.get("rate").asText());

                    builder.addSlab(new SurchargeRule.SurchargeSlab(minIncome, maxIncome, rate));
                }

                SurchargeRule rule = builder.build();
                surchargeRules.put(reference.getRuleId(), rule);
            } catch (Exception e) {
                System.err.println("Failed to parse surcharge rule: " + e.getMessage());
            }
        }
    }

    private void loadMarginalReliefRules(JsonNode node) {
        for (JsonNode ruleNode : node) {
            try {
                RuleReference reference = parseRuleReference(ruleNode.get("reference"));
                boolean enabled = ruleNode.get("enabled").asBoolean();
                String formula = ruleNode.get("reliefCalculationFormula").asText();

                MarginalReliefRule.Builder builder = new MarginalReliefRule.Builder()
                        .reference(reference)
                        .enabled(enabled)
                        .reliefCalculationFormula(formula);

                // Parse thresholds
                for (JsonNode thresholdNode : ruleNode.get("thresholds")) {
                    builder.addThreshold(thresholdNode.asLong());
                }

                MarginalReliefRule rule = builder.build();
                marginalReliefRules.put(reference.getRuleId(), rule);
            } catch (Exception e) {
                System.err.println("Failed to parse marginal relief rule: " + e.getMessage());
            }
        }
    }

    private void loadCessRules(JsonNode node) {
        for (JsonNode ruleNode : node) {
            try {
                RuleReference reference = parseRuleReference(ruleNode.get("reference"));
                CessRule.CessType cessType = CessRule.CessType.valueOf(ruleNode.get("cessType").asText());
                BigDecimal rate = new BigDecimal(ruleNode.get("rate").asText());
                String appliesTo = ruleNode.get("appliesTo").asText();

                CessRule rule = new CessRule.Builder()
                        .reference(reference)
                        .cessType(cessType)
                        .rate(rate)
                        .appliesTo(appliesTo)
                        .build();

                cessRules.put(reference.getRuleId(), rule);
            } catch (Exception e) {
                System.err.println("Failed to parse cess rule: " + e.getMessage());
            }
        }
    }

    private void loadDeductionRules(JsonNode node) {
        for (JsonNode ruleNode : node) {
            try {
                RuleReference reference = parseRuleReference(ruleNode.get("reference"));
                String section = ruleNode.get("section").asText();
                BigDecimal maxLimit = new BigDecimal(ruleNode.get("maxLimit").asText());
                boolean requiresProof = ruleNode.get("requiresProof").asBoolean();

                DeductionRule.Builder builder = new DeductionRule.Builder()
                        .reference(reference)
                        .section(section)
                        .maxLimit(maxLimit)
                        .requiresProof(requiresProof);

                // Parse optional minLimit
                if (ruleNode.has("minLimit") && !ruleNode.get("minLimit").isNull()) {
                    builder.minLimit(new BigDecimal(ruleNode.get("minLimit").asText()));
                }

                // Parse applicable regimes
                for (JsonNode regimeNode : ruleNode.get("applicableRegimes")) {
                    builder.addApplicableRegime(Regime.valueOf(regimeNode.asText()));
                }

                // Parse eligibility conditions
                if (ruleNode.has("eligibilityConditions")) {
                    for (JsonNode conditionNode : ruleNode.get("eligibilityConditions")) {
                        builder.addEligibilityCondition(conditionNode.asText());
                    }
                }

                // Parse proof types
                if (ruleNode.has("proofTypesAccepted")) {
                    for (JsonNode proofNode : ruleNode.get("proofTypesAccepted")) {
                        builder.addProofType(proofNode.asText());
                    }
                }

                // Parse dependent sections
                if (ruleNode.has("dependentOnSections")) {
                    for (JsonNode depNode : ruleNode.get("dependentOnSections")) {
                        builder.addDependentSection(depNode.asText());
                    }
                }

                DeductionRule rule = builder.build();
                deductionRules.put(reference.getRuleId(), rule);
            } catch (Exception e) {
                System.err.println("Failed to parse deduction rule: " + e.getMessage());
            }
        }
    }

    private RuleReference parseRuleReference(JsonNode node) {
        RuleReference.Builder builder = new RuleReference.Builder()
                .ruleId(node.get("ruleId").asText())
                .ruleName(node.get("ruleName").asText())
                .assessmentYear(node.get("assessmentYear").asText())
                .financialYear(node.get("financialYear").asText())
                .sourceType(SourceType.valueOf(node.get("sourceType").asText()))
                .sourceSection(node.has("sourceSection") ? node.get("sourceSection").asText() : null)
                .sourceUrl(node.has("sourceUrl") ? node.get("sourceUrl").asText() : null)
                .lastVerifiedDate(LocalDate.parse(node.get("lastVerifiedDate").asText()))
                .confidenceLevel(ConfidenceLevel.valueOf(node.get("confidenceLevel").asText()))
                .notes(node.has("notes") ? node.get("notes").asText() : null);

        return builder.build();
    }

    // ==================== PUBLIC ACCESS METHODS ====================

    /**
     * Gets slab rules for a specific regime, assessment year, and age category.
     *
     * @param regime the tax regime (OLD or NEW)
     * @param assessmentYear the assessment year (e.g., "2024-25")
     * @param ageCategory the age category
     * @return the matching TaxSlabRule, or null if not found
     */
    public TaxSlabRule getSlabRulesForRegimeAndYear(Regime regime, String assessmentYear, AgeCategory ageCategory) {
        return slabRules.values().stream()
                .filter(rule -> rule.getRegime() == regime)
                .filter(rule -> rule.getReference().getAssessmentYear().equals(assessmentYear))
                .filter(rule -> rule.getAgeCategory() == ageCategory)
                .findFirst()
                .orElse(null);
    }

    /**
     * Gets rebate rule for a specific regime and assessment year.
     *
     * @param regime the tax regime
     * @param assessmentYear the assessment year
     * @return the matching RebateRule, or null if not found
     */
    public RebateRule getRebateRuleForRegimeAndYear(Regime regime, String assessmentYear) {
        return rebateRules.values().stream()
                .filter(rule -> rule.getRegime() == regime)
                .filter(rule -> rule.getReference().getAssessmentYear().equals(assessmentYear))
                .findFirst()
                .orElse(null);
    }

    /**
     * Gets surcharge rule for a specific assessment year.
     *
     * @param assessmentYear the assessment year
     * @return the matching SurchargeRule, or null if not found
     */
    public SurchargeRule getSurchargeRule(String assessmentYear) {
        // Returns the individual surcharge rule for the given year
        return surchargeRules.values().stream()
                .filter(rule -> rule.getTaxpayerCategory() == SurchargeRule.TaxpayerCategory.INDIVIDUAL)
                .filter(rule -> rule.getReference().getAssessmentYear().equals(assessmentYear))
                .findFirst()
                .orElse(null);
    }

    /**
     * Gets cess rule for a specific assessment year.
     *
     * @param assessmentYear the assessment year
     * @return the matching CessRule, or null if not found
     */
    public CessRule getCessRule(String assessmentYear) {
        return cessRules.values().stream()
                .filter(rule -> rule.getReference().getAssessmentYear().equals(assessmentYear))
                .findFirst()
                .orElse(null);
    }

    /**
     * Gets all deduction rules applicable for a specific regime and assessment year.
     *
     * @param regime the tax regime
     * @param assessmentYear the assessment year
     * @return list of applicable DeductionRule objects
     */
    public List<DeductionRule> getDeductionRulesForRegime(Regime regime, String assessmentYear) {
        return deductionRules.values().stream()
                .filter(rule -> rule.getReference().getAssessmentYear().equals(assessmentYear))
                .filter(rule -> rule.isApplicableForRegime(regime))
                .toList();
    }

    /**
     * Gets a rule by its unique rule ID.
     *
     * @param ruleId the rule ID
     * @return the rule object, or null if not found
     */
    public Object getRuleById(String ruleId) {
        if (slabRules.containsKey(ruleId)) return slabRules.get(ruleId);
        if (rebateRules.containsKey(ruleId)) return rebateRules.get(ruleId);
        if (surchargeRules.containsKey(ruleId)) return surchargeRules.get(ruleId);
        if (marginalReliefRules.containsKey(ruleId)) return marginalReliefRules.get(ruleId);
        if (cessRules.containsKey(ruleId)) return cessRules.get(ruleId);
        if (deductionRules.containsKey(ruleId)) return deductionRules.get(ruleId);
        return null;
    }

    // ==================== REGISTRY STATE METHODS ====================

    /**
     * Returns all loaded tax slab rules.
     *
     * @return unmodifiable map of slab rules
     */
    public Map<String, TaxSlabRule> getAllSlabRules() {
        return Collections.unmodifiableMap(slabRules);
    }

    /**
     * Returns all loaded rebate rules.
     *
     * @return unmodifiable map of rebate rules
     */
    public Map<String, RebateRule> getAllRebateRules() {
        return Collections.unmodifiableMap(rebateRules);
    }

    /**
     * Returns all loaded surcharge rules.
     *
     * @return unmodifiable map of surcharge rules
     */
    public Map<String, SurchargeRule> getAllSurchargeRules() {
        return Collections.unmodifiableMap(surchargeRules);
    }

    /**
     * Returns all loaded marginal relief rules.
     *
     * @return unmodifiable map of marginal relief rules
     */
    public Map<String, MarginalReliefRule> getAllMarginalReliefRules() {
        return Collections.unmodifiableMap(marginalReliefRules);
    }

    /**
     * Returns all loaded cess rules.
     *
     * @return unmodifiable map of cess rules
     */
    public Map<String, CessRule> getAllCessRules() {
        return Collections.unmodifiableMap(cessRules);
    }

    /**
     * Returns all loaded deduction rules.
     *
     * @return unmodifiable map of deduction rules
     */
    public Map<String, DeductionRule> getAllDeductionRules() {
        return Collections.unmodifiableMap(deductionRules);
    }

    /**
     * Clears all rules and reloads from the JSON file.
     * Useful for hot-reloading during development.
     */
    public synchronized void reloadRules() {
        slabRules.clear();
        rebateRules.clear();
        surchargeRules.clear();
        marginalReliefRules.clear();
        cessRules.clear();
        deductionRules.clear();
        loadRulesFromJson();
    }
}
