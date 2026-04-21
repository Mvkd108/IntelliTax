package com.taxsystem.engine;

import com.taxsystem.model.*;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * Demo class showing the Probability and Risk Engine functionality.
 * Demonstrates income pattern analysis and risk assessment.
 * 
 * Uses model classes from com.taxsystem.model package.
 */
public class ProbabilityRiskDemo {

    public static void main(String[] args) {
        System.out.println("=== Intelligent Tax Decision System - Probability + Risk Engine Demo ===\n");

        // Create engines
        ProbabilityEngine probabilityEngine = new ProbabilityEngine();
        RiskEngine riskEngine = new RiskEngine();

        // ===== EXAMPLE 1: Stable Salaried Employee =====
        System.out.println("--- Example 1: Stable Salaried Employee ---");
        demonstrateStableSalaried(probabilityEngine, riskEngine);

        // ===== EXAMPLE 2: Variable Freelancer =====
        System.out.println("\n--- Example 2: Variable Freelancer ---");
        demonstrateVariableFreelancer(probabilityEngine, riskEngine);

        // ===== EXAMPLE 3: Seasonal Business =====
        System.out.println("\n--- Example 3: Seasonal Business ---");
        demonstrateSeasonalBusiness(probabilityEngine, riskEngine);

        // ===== EXAMPLE 4: Anomalous Pattern (Review Opportunity) =====
        System.out.println("\n--- Example 4: Income Pattern with Review Opportunity ---");
        demonstrateAnomalousPattern(probabilityEngine, riskEngine);

        System.out.println("\n=== Demo Complete ===");
    }

    private static void demonstrateStableSalaried(ProbabilityEngine probEngine, RiskEngine riskEngine) {
        // Stable income history - minor variations (bonuses)
        List<Double> incomeHistory = Arrays.asList(
            850000.0, 875000.0, 860000.0, 900000.0, 920000.0
        );

        // Analyze pattern directly with income history
        ProbabilityAssessment probAssessment = probEngine.analyzeIncomePattern(incomeHistory, TaxpayerType.SALARIED);
        System.out.println("Income Pattern: " + probAssessment.getPattern());
        System.out.println("Mean Income: " + String.format("%,.2f", probAssessment.getMeanIncome()));
        System.out.println("Coefficient of Variation: " + String.format("%.4f", probAssessment.getCoefficientOfVariation()));
        System.out.println("Growth Trend: " + String.format("%.4f", probAssessment.getGrowthTrend()));
        System.out.println("Stability Score: " + String.format("%.1f", probAssessment.getStabilityScore()) + "/100");
        System.out.println("Interpretation: " + probAssessment.getInterpretation());

        // Forecast
        IncomeForecast forecast = probEngine.forecastIncomeRange(incomeHistory, 0.95);
        System.out.println("\nForecast (95% confidence):");
        System.out.println("  Predicted: " + String.format("%,.2f", forecast.getPredictedMean()));
        System.out.println("  Range: [" + String.format("%,.2f", forecast.getConfidenceIntervalLower()) + 
                          ", " + String.format("%,.2f", forecast.getConfidenceIntervalUpper()) + "]");

        // Risk assessment with profile
        NormalizedTaxProfile profile = createProfile("TP001", 
            BigDecimal.valueOf(920000), BigDecimal.valueOf(150000), 35);
        
        RiskAssessment riskAssessment = riskEngine.assessRisk(profile, profile.getDeductionClaims(), probAssessment);
        System.out.println("\nRisk Assessment:");
        System.out.println("  Overall Score: " + riskAssessment.getRiskScore() + "/100 (" + riskAssessment.getOverallSeverity() + ")");
        System.out.println("  Risk Factors: " + riskAssessment.getRiskFactors().size());
        System.out.println("  Summary: " + riskAssessment.getSummary());
    }

    private static void demonstrateVariableFreelancer(ProbabilityEngine probEngine, RiskEngine riskEngine) {
        // Variable income - project based
        List<Double> incomeHistory = Arrays.asList(
            450000.0, 680000.0, 520000.0, 750000.0, 480000.0, 820000.0
        );

        ProbabilityAssessment probAssessment = probEngine.analyzeIncomePattern(incomeHistory, TaxpayerType.FREELANCER);
        System.out.println("Income Pattern: " + probAssessment.getPattern());
        System.out.println("Mean Income: " + String.format("%,.2f", probAssessment.getMeanIncome()));
        System.out.println("Coefficient of Variation: " + String.format("%.4f", probAssessment.getCoefficientOfVariation()));
        System.out.println("CV Interpretation: Expected freelancer variability - project-based income normal");
        System.out.println("Stability Score: " + String.format("%.1f", probAssessment.getStabilityScore()) + "/100");
        System.out.println("Interpretation: " + probAssessment.getInterpretation());

        // Risk with some unverified deductions
        NormalizedTaxProfile profile = createProfile("TP002",
            BigDecimal.valueOf(820000), BigDecimal.valueOf(200000), 28);
        
        // Add an unverified large deduction
        DeductionClaim unverified = new DeductionClaim.Builder()
            .id("DC001")
            .sectionCode("80C")
            .claimedAmount(BigDecimal.valueOf(150000))
            .description("Professional Equipment")
            .verificationStatus(VerificationStatus.CLAIMED)
            .build();
        profile.addDeductionClaim(unverified);
        
        RiskAssessment riskAssessment = riskEngine.assessRisk(profile, profile.getDeductionClaims(), probAssessment);
        System.out.println("\nRisk Assessment:");
        System.out.println("  Overall Score: " + riskAssessment.getRiskScore() + "/100 (" + riskAssessment.getOverallSeverity() + ")");
        System.out.println("  Risk Factors:");
        for (RiskFactor factor : riskAssessment.getRiskFactors()) {
            System.out.println("    - " + factor.getCategory() + " [" + factor.getSeverity() + "]: " + factor.getDescription());
        }
    }

    private static void demonstrateSeasonalBusiness(ProbabilityEngine probEngine, RiskEngine riskEngine) {
        // Seasonal business income
        List<Double> incomeHistory = Arrays.asList(
            1200000.0, 800000.0, 600000.0, 1400000.0, 900000.0, 700000.0, 1500000.0, 850000.0
        );

        ProbabilityAssessment probAssessment = probEngine.analyzeIncomePattern(incomeHistory, TaxpayerType.BUSINESS);
        System.out.println("Income Pattern: " + probAssessment.getPattern());
        System.out.println("Mean Income: " + String.format("%,.2f", probAssessment.getMeanIncome()));
        System.out.println("Coefficient of Variation: " + String.format("%.4f", probAssessment.getCoefficientOfVariation()));
        System.out.println("CV Interpretation: Seasonal/cyclical pattern - normal for many businesses");
        System.out.println("Interpretation: " + probAssessment.getInterpretation());

        // Forecast
        IncomeForecast forecast = probEngine.forecastIncomeRange(incomeHistory, 0.90);
        System.out.println("\nForecast (90% confidence):");
        System.out.println("  Predicted: " + String.format("%,.2f", forecast.getPredictedMean()));
    }

    private static void demonstrateAnomalousPattern(ProbabilityEngine probEngine, RiskEngine riskEngine) {
        // Salaried employee with unusual spike (job change + bonus)
        List<Double> incomeHistory = Arrays.asList(
            600000.0, 620000.0, 650000.0, 1800000.0, 900000.0  // Spike in year 4
        );

        ProbabilityAssessment probAssessment = probEngine.analyzeIncomePattern(incomeHistory, TaxpayerType.SALARIED);
        System.out.println("Income Pattern: " + probAssessment.getPattern());
        System.out.println("Mean Income: " + String.format("%,.2f", probAssessment.getMeanIncome()));
        System.out.println("Coefficient of Variation: " + String.format("%.4f", probAssessment.getCoefficientOfVariation()));
        System.out.println("CV Alert: CV > 0.50 indicates review opportunity");
        System.out.println("Interpretation: " + probAssessment.getInterpretation());

        System.out.println("\n--- Outlier Detection (ML Concept) ---");
        List<Integer> outliers = StatisticalUtils.detectOutliers(incomeHistory, 1.5);
        System.out.println("Outlier indices detected: " + outliers);
        System.out.println("Note: Year 4 (index 3) shows elevated income - system flags for review, not accusation");

        // Risk assessment with high deductions
        NormalizedTaxProfile profile = createProfile("TP004",
            BigDecimal.valueOf(900000), BigDecimal.valueOf(550000), 32);

        RiskAssessment riskAssessment = riskEngine.assessRisk(profile, profile.getDeductionClaims(), probAssessment);
        System.out.println("\nRisk Assessment:");
        System.out.println("  Overall Score: " + riskAssessment.getRiskScore() + "/100 (" + riskAssessment.getOverallSeverity() + ")");
        System.out.println("\n  Risk Factors:");
        for (RiskFactor factor : riskAssessment.getRiskFactors()) {
            System.out.println("    - [" + factor.getCategory() + "]");
            System.out.println("      Description: " + factor.getDescription());
            System.out.println("      Mitigation: " + factor.getMitigationSuggestion());
            System.out.println();
        }
    }

    private static NormalizedTaxProfile createProfile(String id, 
                                                       BigDecimal income, BigDecimal deductions, 
                                                       int age) {
        // Create income history list
        List<BigDecimal> incomeHistory = new ArrayList<>();
        incomeHistory.add(income);
        
        return new NormalizedTaxProfile.Builder()
            .taxpayerId(id)
            .income(income)
            .deductions(deductions)
            .age(age)
            .assessmentYear("2024-25")
            .regimeSelected(TaxRegime.OLD)
            .incomeHistory(incomeHistory)
            .build();
    }
}
