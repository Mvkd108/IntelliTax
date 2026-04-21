package com.taxsystem.engine;

import com.taxsystem.model.*;

import java.util.ArrayList;
import java.util.List;

/**
 * Main probability engine for income pattern analysis.
 * Implements ML concepts for statistical analysis and forecasting.
 */
public class ProbabilityEngine {

    /**
     * Analyzes income pattern for a taxpayer using their history.
     */
    public ProbabilityAssessment analyzeIncomePattern(Taxpayer taxpayer) {
        if (taxpayer == null || taxpayer.getIncomeHistory() == null || taxpayer.getIncomeHistory().isEmpty()) {
            return createEmptyAssessment();
        }
        return analyzeIncomePattern(taxpayer.getIncomeHistory(), taxpayer.getTaxpayerType());
    }

    /**
     * Analyzes income pattern from historical data and taxpayer type.
     */
    public ProbabilityAssessment analyzeIncomePattern(List<Double> incomeHistory, TaxpayerType type) {
        if (incomeHistory == null || incomeHistory.isEmpty()) {
            return createEmptyAssessment();
        }
        
        double mean = StatisticalUtils.calculateMean(incomeHistory);
        double stdDev = StatisticalUtils.calculateStdDev(incomeHistory);
        double cv = StatisticalUtils.calculateCV(incomeHistory);
        double trend = StatisticalUtils.linearRegressionSlope(incomeHistory);
        IncomePattern pattern = classifyPattern(incomeHistory, type);
        String interpretation = generateInterpretation(cv, trend, type, pattern);
        double stabilityScore = calculateStabilityScore(cv, trend, incomeHistory.size());

        return new ProbabilityAssessment.Builder()
            .taxPayerId("UNKNOWN")
            .incomeMean(mean)
            .incomeStdDev(stdDev)
            .incomeStabilityScore((int) Math.round(stabilityScore))
            .patternClassification(IncomePatternClassification.valueOf(pattern.name()))
            .forecastedMinIncome(Math.max(0, mean - stdDev))
            .forecastedMaxIncome(Math.max(mean, mean + stdDev))
            .confidenceLevel(0.8)
            .analysisExplanation(interpretation + " " + String.join("; ", generateInsights(incomeHistory, cv, trend, type)))
            .build();
    }

    /**
     * Forecasts income range with specified confidence level.
     * ML Concept: Predictive Analytics with Confidence Intervals
     */
    public IncomeForecast forecastIncomeRange(List<Double> incomeHistory, double confidenceLevel) {
        if (incomeHistory == null || incomeHistory.size() < 2) {
            return createEmptyForecast();
        }
        
        // Calculate base statistics
        double mean = StatisticalUtils.calculateMean(incomeHistory);
        double stdDev = StatisticalUtils.calculateStdDev(incomeHistory);
        double trend = StatisticalUtils.linearRegressionSlope(incomeHistory);
        
        // Predict next period value using trend
        int nextIndex = incomeHistory.size();
        double predictedMean = mean + (trend * nextIndex / 2);
        
        // Calculate confidence interval
        double[] confidenceInterval = StatisticalUtils.calculateConfidenceInterval(
            incomeHistory, confidenceLevel);
        
        // Adjust for trend in confidence interval
        double trendAdjustment = trend * nextIndex / 2;
        double lowerBound = confidenceInterval[0] + trendAdjustment;
        double upperBound = confidenceInterval[1] + trendAdjustment;
        
        String reliabilityNote = generateReliabilityNote(incomeHistory, confidenceLevel);
        return new IncomeForecast.Builder()
            .predictedMean(predictedMean)
            .confidenceIntervalLower(Math.max(0, lowerBound))
            .confidenceIntervalUpper(upperBound)
            .confidenceLevel(confidenceLevel)
            .reliabilityNote(reliabilityNote + " Method: Linear Regression")
            .build();
    }

    /**
     * Classifies income pattern based on CV and trend.
     */
    public IncomePattern classifyPattern(List<Double> incomeHistory, TaxpayerType type) {
        if (incomeHistory == null || incomeHistory.size() < 2) {
            return IncomePattern.STABLE;
        }
        
        double cv = StatisticalUtils.calculateCV(incomeHistory);
        double trend = StatisticalUtils.linearRegressionSlope(incomeHistory);
        
        // Detect outliers
        List<Integer> outliers = StatisticalUtils.detectOutliers(incomeHistory, 1.5);
        
        // Classification logic
        if (trend < -0.05 * StatisticalUtils.calculateMean(incomeHistory)) {
            return IncomePattern.DECLINING;
        }
        
        if (cv > 0.50 || !outliers.isEmpty()) {
            return IncomePattern.ANOMALOUS;
        }
        
        if (cv > 0.15 && cv <= 0.30 && trend > 0) {
            return IncomePattern.VARIABLE_GROWTH;
        }
        
        // Seasonal detection for business
        if (type == TaxpayerType.BUSINESS && cv > 0.25 && cv <= 0.50) {
            if (detectSeasonality(incomeHistory)) {
                return IncomePattern.SEASONAL;
            }
        }
        
        return IncomePattern.STABLE;
    }

    /**
     * Generates interpretation based on CV thresholds by taxpayer type.
     * Uses neutral, advisory language - never accusatory.
     */
    private String generateInterpretation(double cv, double trend, TaxpayerType type, IncomePattern pattern) {
        StringBuilder interpretation = new StringBuilder();
        
        switch (type) {
            case SALARIED:
                if (cv < 0.10) {
                    interpretation.append("Stable income pattern - typical for salaried employees. ");
                } else if (cv <= 0.25) {
                    interpretation.append("Moderate variation - likely due to bonuses or variable pay components. ");
                } else if (cv <= 0.40) {
                    interpretation.append("Income pattern shows variation - may indicate additional income sources or job transitions. ");
                } else {
                    interpretation.append("Review income pattern variation - consider bonuses, job changes, or supplementary income sources. ");
                }
                break;
                
            case FREELANCER:
                if (cv < 0.20) {
                    interpretation.append("Stable freelance income - indicates consistent client relationships. ");
                } else if (cv <= 0.40) {
                    interpretation.append("Expected freelancer variability - project-based income fluctuations are normal. ");
                } else if (cv <= 0.60) {
                    interpretation.append("Elevated income variability - typical for project-based work. ");
                } else {
                    interpretation.append("High income volatility - consider quarterly advance tax planning for better cash flow management. ");
                }
                break;
                
            case BUSINESS:
                if (cv < 0.25) {
                    interpretation.append("Stable business income - consistent operational performance. ");
                } else if (cv <= 0.50) {
                    interpretation.append("Seasonal or cyclical pattern - normal for many business operations. ");
                } else if (cv <= 0.70) {
                    interpretation.append("Business income variability - may reflect market conditions or seasonal factors. ");
                } else {
                    interpretation.append("Significant income variation - review for one-time transactions or extraordinary items. ");
                }
                break;
                
            default:
                interpretation.append("Income pattern analysis completed. ");
        }
        
        // Add trend interpretation
        if (Math.abs(trend) > 0.01) {
            if (trend > 0) {
                interpretation.append("Upward income trend observed.");
            } else {
                interpretation.append("Income trend suggests review opportunity.");
            }
        }
        
        return interpretation.toString();
    }

    /**
     * Generates specific insights for the income pattern.
     */
    private List<String> generateInsights(List<Double> incomeHistory, double cv, double trend, TaxpayerType type) {
        List<String> insights = new ArrayList<>();
        
        double mean = StatisticalUtils.calculateMean(incomeHistory);
        
        // Trend insight
        if (trend > mean * 0.05) {
            insights.add("Income shows consistent growth trajectory");
        } else if (trend < -mean * 0.05) {
            insights.add("Income pattern suggests review opportunity for planning");
        }
        
        // Variability insight
        if (cv > 0.30 && type == TaxpayerType.SALARIED) {
            insights.add("Income variation above typical salaried norms - review supplementary income documentation");
        }
        
        // Outlier insight
        List<Integer> outliers = StatisticalUtils.detectOutliers(incomeHistory, 1.5);
        if (!outliers.isEmpty()) {
            insights.add("Unusual income values detected in periods: " + outliers + " - verify with supporting records");
        }
        
        // Stability insight
        if (cv < 0.15) {
            insights.add("Highly consistent income pattern - favorable for financial planning");
        }
        
        // Seasonal insight for business
        if (type == TaxpayerType.BUSINESS && cv > 0.20) {
            insights.add("Business income shows variability - consider quarterly tax installment planning");
        }
        
        return insights;
    }

    /**
     * Calculates stability score (0-100).
     */
    private double calculateStabilityScore(double cv, double trend, int dataPoints) {
        double score = 100.0;
        
        // Deduct for high variation
        score -= Math.min(50, cv * 100);
        
        // Deduct for declining trend
        if (trend < 0) {
            score -= 15;
        }
        
        // Bonus for longer history
        score += Math.min(10, dataPoints * 2);
        
        return Math.max(0, Math.min(100, score));
    }

    /**
     * Simple seasonality detection using moving averages.
     */
    private boolean detectSeasonality(List<Double> incomeHistory) {
        if (incomeHistory.size() < 8) {
            return false;
        }
        
        // Calculate moving averages
        List<Double> ma4 = StatisticalUtils.movingAverage(incomeHistory, 4);
        
        // Check for repeating patterns by comparing deviations from moving average
        int seasonalCount = 0;
        for (int i = 4; i < incomeHistory.size(); i++) {
            double deviation = Math.abs(incomeHistory.get(i) - ma4.get(i));
            double relativeDeviation = deviation / ma4.get(i);
            if (relativeDeviation > 0.15) {
                seasonalCount++;
            }
        }
        
        return seasonalCount >= incomeHistory.size() / 4;
    }

    private String generateReliabilityNote(List<Double> incomeHistory, double confidenceLevel) {
        int dataPoints = incomeHistory.size();
        
        if (dataPoints < 3) {
            return "Limited historical data - forecast reliability is low. Consider gathering more income records.";
        } else if (dataPoints < 6) {
            return "Moderate historical data - forecast provides directional guidance.";
        } else {
            return "Sufficient historical data - forecast reliability is good at " + (int)(confidenceLevel * 100) + "% confidence level.";
        }
    }

    private ProbabilityAssessment createEmptyAssessment() {
        return new ProbabilityAssessment.Builder()
            .taxPayerId("UNKNOWN")
            .incomeMean(0)
            .incomeStdDev(0)
            .incomeStabilityScore(50)
            .patternClassification(IncomePatternClassification.STABLE)
            .forecastedMinIncome(0)
            .forecastedMaxIncome(0)
            .confidenceLevel(0.5)
            .analysisExplanation("Insufficient data for pattern analysis")
            .build();
    }

    private IncomeForecast createEmptyForecast() {
        return new IncomeForecast.Builder()
            .predictedMean(0)
            .confidenceIntervalLower(0)
            .confidenceIntervalUpper(0)
            .confidenceLevel(0)
            .reliabilityNote("Add at least 2 periods of income history for forecasting")
            .build();
    }
}
