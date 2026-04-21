package com.taxsystem.decision;

import com.taxsystem.model.TaxComputationBreakdown;
import com.taxsystem.model.TaxComputationResult;
import com.taxsystem.model.TaxStep;

import java.util.ArrayList;
import java.util.List;

/**
 * Formats legal references from tax computation results.
 * Extracts rule IDs and formats them with source information.
 */
public class LegalBasisFormatter {

    private static final String TAX_COMPUTED_FORMAT = 
        "Tax computed per %s (Source: %s)";

    /**
     * Formats legal references from a tax computation result.
     * Extracts rule references from the computation breakdown steps.
     */
    public List<String> formatLegalReferences(TaxComputationResult result) {
        List<String> references = new ArrayList<>();
        
        if (result == null || result.getBreakdown() == null) {
            references.add("Tax computation details not available");
            return references;
        }
        
        TaxComputationBreakdown breakdown = result.getBreakdown();
        
        // Add regime-specific legal basis
        switch (result.getRegime()) {
            case OLD:
                references.add("Old Regime: Income Tax Act, 1961 - Sections 5, 9, 10, 80C-80U");
                break;
            case NEW:
                references.add("New Regime: Income Tax Act, 1961 - Section 115BAC");
                break;
        }
        
        // Breakdown is immutable in current model and does not expose per-step list.
        // Keep standard references only.
        
        // Add standard references
        references.add("Health & Education Cess: Finance Act provisions");
        references.add("Surcharge: Income Tax Act, 1961 - Section applicable based on income level");
        
        return references;
    }

    /**
     * Formats a tax step into a legal reference.
     */
    private String formatStepReference(TaxStep step) {
        if (step == null || step.getStepName() == null) {
            return null;
        }
        
        String stepName = step.getStepName().toLowerCase();
        
        if (stepName.contains("rebate")) {
            return "Rebate u/s 87A: Income Tax Act, 1961 - Section 87A";
        }
        
        if (stepName.contains("cess")) {
            return "Health & Education Cess: Finance Act, 2024 - 4% on income tax";
        }
        
        if (stepName.contains("surcharge")) {
            return "Surcharge: Income Tax Act, 1961 - Section 2 (Tax Rates)";
        }
        
        if (stepName.contains("marginal relief")) {
            return "Marginal Relief: Income Tax Act, 1961 - Section provisions";
        }
        
        if (stepName.contains("standard deduction")) {
            return "Standard Deduction: Income Tax Act, 1961 - Section 16(ia)";
        }
        
        // Slab references
        if (stepName.contains("slab")) {
            return "Tax Slabs: Income Tax Act, 1961 - First Schedule (Finance Act)";
        }
        
        return null;
    }

    /**
     * Formats a specific rule ID with its source.
     * Example: "SLAB-NEW-002 (Source: Income Tax Act, Section 115BAC)"
     */
    public String formatRuleReference(String ruleId, String sourceType, String sourceSection) {
        if (ruleId == null || ruleId.isEmpty()) {
            return null;
        }
        
        StringBuilder formatted = new StringBuilder();
        formatted.append(ruleId);
        
        if (sourceType != null && !sourceType.isEmpty()) {
            formatted.append(" (Source: ").append(sourceType);
            if (sourceSection != null && !sourceSection.isEmpty()) {
                formatted.append(", ").append(sourceSection);
            }
            formatted.append(")");
        }
        
        return formatted.toString();
    }

    /**
     * Generates comprehensive legal basis section for both regimes.
     */
    public List<String> formatCompleteLegalBasis(TaxComputationResult oldRegimeResult,
                                                  TaxComputationResult newRegimeResult) {
        List<String> allReferences = new ArrayList<>();
        
        allReferences.add("=== LEGAL BASIS FOR COMPUTATION ===");
        allReferences.add("");
        
        if (oldRegimeResult != null) {
            allReferences.add("OLD REGIME:");
            allReferences.addAll(formatLegalReferences(oldRegimeResult));
            allReferences.add("");
        }
        
        if (newRegimeResult != null) {
            allReferences.add("NEW REGIME:");
            allReferences.addAll(formatLegalReferences(newRegimeResult));
            allReferences.add("");
        }
        
        allReferences.add("Note: Tax computations are based on the Income Tax Act, 1961 " +
            "and the Finance Act for the relevant assessment year.");
        
        return allReferences;
    }
}
