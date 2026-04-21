package com.taxsystem.engine;

import com.taxsystem.model.NormalizedTaxProfile;
import com.taxsystem.model.TaxComputationResult;
import com.taxsystem.rules.Regime;

import java.math.BigDecimal;

/**
 * Minimal comparator for old/new regime results.
 */
public class RegimeComparator {

    private final TaxCalculationEngine taxEngine;

    public RegimeComparator(TaxCalculationEngine taxEngine) {
        this.taxEngine = taxEngine;
    }

    public ComparisonResult compare(NormalizedTaxProfile profile) {
        TaxComputationResult oldResult = taxEngine.computeOldRegimeTax(profile);
        TaxComputationResult newResult = taxEngine.computeNewRegimeTax(profile);
        return new ComparisonResult(oldResult, newResult);
    }

    public static class ComparisonResult {
        private final TaxComputationResult oldRegimeResult;
        private final TaxComputationResult newRegimeResult;
        private final Regime recommendedRegime;
        private final BigDecimal savingsWithRecommended;

        public ComparisonResult(TaxComputationResult oldRegimeResult, TaxComputationResult newRegimeResult) {
            this.oldRegimeResult = oldRegimeResult;
            this.newRegimeResult = newRegimeResult;
            double oldTax = oldRegimeResult.getFinalTaxPayable();
            double newTax = newRegimeResult.getFinalTaxPayable();
            if (oldTax <= newTax) {
                this.recommendedRegime = Regime.OLD;
                this.savingsWithRecommended = BigDecimal.valueOf(newTax - oldTax);
            } else {
                this.recommendedRegime = Regime.NEW;
                this.savingsWithRecommended = BigDecimal.valueOf(oldTax - newTax);
            }
        }

        public TaxComputationResult getOldRegimeResult() { return oldRegimeResult; }
        public TaxComputationResult getNewRegimeResult() { return newRegimeResult; }
        public Regime getRecommendedRegime() { return recommendedRegime; }
        public BigDecimal getSavingsWithRecommended() { return savingsWithRecommended; }
    }
}
