package com.taxsystem.decision;

import com.taxsystem.model.RiskAssessment;
import com.taxsystem.model.ProbabilityAssessment;
import com.taxsystem.model.TaxComputationResult;
import com.taxsystem.rules.Regime;

import java.math.BigDecimal;
import java.util.List;

/**
 * Represents advice on which tax regime to choose.
 */
public class RegimeAdvice {
    
    private final Regime recommendedRegime;
    private final BigDecimal savings;
    private final String primaryReason;
    private final List<String> supportingReasons;
    private final List<String> caveats;

    public RegimeAdvice(Regime recommendedRegime, BigDecimal savings, String primaryReason,
                       List<String> supportingReasons, List<String> caveats) {
        this.recommendedRegime = recommendedRegime;
        this.savings = savings;
        this.primaryReason = primaryReason;
        this.supportingReasons = supportingReasons;
        this.caveats = caveats;
    }

    public Regime getRecommendedRegime() {
        return recommendedRegime;
    }

    public BigDecimal getSavings() {
        return savings;
    }

    public String getPrimaryReason() {
        return primaryReason;
    }

    public List<String> getSupportingReasons() {
        return supportingReasons;
    }

    public List<String> getCaveats() {
        return caveats;
    }

    /**
     * Convenience method to check if old regime is recommended.
     */
    public boolean isOldRegimeRecommended() {
        return recommendedRegime == Regime.OLD;
    }

    /**
     * Convenience method to check if new regime is recommended.
     */
    public boolean isNewRegimeRecommended() {
        return recommendedRegime == Regime.NEW;
    }
}
