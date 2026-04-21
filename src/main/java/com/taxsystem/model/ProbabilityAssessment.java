/*
 * Copyright (c) 2026 Intelligent Tax Decision System
 * Licensed under the MIT License
 */
package com.taxsystem.model;

import java.util.Objects;

/**
 * Represents a probabilistic assessment of a taxpayer's income patterns.
 * Uses statistical analysis to classify income stability and forecast
 * future income ranges with confidence intervals.
 *
 * <p>This assessment helps in:
 * <ul>
 *   <li>Risk evaluation</li>
 *   <li>Advance tax planning</li>
 *   <li>Regime selection advice for variable income earners</li>
 * </ul></p>
 *
 * @author Intelligent Tax Decision System
 * @version 1.0.0
 * @since 2026-04-21
 */
public final class ProbabilityAssessment {

    private final String taxPayerId;
    private final double incomeMean;
    private final double incomeStdDev;
    private final int incomeStabilityScore;
    private final IncomePatternClassification patternClassification;
    private final double forecastedMinIncome;
    private final double forecastedMaxIncome;
    private final double confidenceLevel;
    private final String analysisExplanation;

    /**
     * Creates a new ProbabilityAssessment using the builder pattern.
     *
     * @param builder the builder containing all field values
     */
    private ProbabilityAssessment(Builder builder) {
        this.taxPayerId = Validations.requireNonBlank(builder.taxPayerId, "taxPayerId");
        this.incomeMean = Validations.requireNonNegative(builder.incomeMean, "incomeMean");
        this.incomeStdDev = Validations.requireNonNegative(builder.incomeStdDev, "incomeStdDev");
        this.incomeStabilityScore = Validations.requireValidScore(
            builder.incomeStabilityScore, "incomeStabilityScore"
        );
        this.patternClassification = Validations.requireNonNull(
            builder.patternClassification, "patternClassification"
        );
        this.forecastedMinIncome = Validations.requireNonNegative(
            builder.forecastedMinIncome, "forecastedMinIncome"
        );
        this.forecastedMaxIncome = Validations.requireNonNegative(
            builder.forecastedMaxIncome, "forecastedMaxIncome"
        );
        this.confidenceLevel = Validations.requireValidConfidence(
            builder.confidenceLevel, "confidenceLevel"
        );
        this.analysisExplanation = builder.analysisExplanation != null
            ? builder.analysisExplanation
            : "";

        // Validate forecast consistency
        if (forecastedMinIncome > forecastedMaxIncome) {
            throw new IllegalArgumentException(
                String.format("Min forecast (%.2f) cannot exceed max forecast (%.2f)",
                    forecastedMinIncome, forecastedMaxIncome)
            );
        }
    }

    /**
     * Returns the taxpayer ID.
     *
     * @return taxpayer ID
     */
    public String getTaxPayerId() {
        return taxPayerId;
    }

    /**
     * Returns the mean (average) income from historical data.
     *
     * @return income mean
     */
    public double getIncomeMean() {
        return incomeMean;
    }

    /**
     * Returns the standard deviation of income.
     *
     * @return income standard deviation
     */
    public double getIncomeStdDev() {
        return incomeStdDev;
    }

    /**
     * Returns the income stability score (0-100).
     * Higher scores indicate more stable/predictable income.
     *
     * @return stability score
     */
    public int getIncomeStabilityScore() {
        return incomeStabilityScore;
    }

    /**
     * Returns the classified income pattern.
     *
     * @return pattern classification
     */
    public IncomePatternClassification getPatternClassification() {
        return patternClassification;
    }

    /**
     * Returns the classified income pattern (alias for engine compatibility).
     *
     * @return pattern
     */
    public IncomePattern getPattern() {
        // Convert from IncomePatternClassification to IncomePattern
        return IncomePattern.valueOf(patternClassification.name());
    }

    /**
     * Returns the income stability score as double (alias for engine compatibility).
     *
     * @return stability score
     */
    public double getStabilityScore() {
        return (double) incomeStabilityScore;
    }

    /**
     * Returns the mean income (alias for engine compatibility).
     *
     * @return mean income
     */
    public double getMeanIncome() {
        return incomeMean;
    }

    /**
     * Returns the coefficient of variation (alias for engine compatibility).
     *
     * @return coefficient of variation
     */
    public double getCoefficientOfVariation() {
        return incomeMean > 0 ? incomeStdDev / incomeMean : 0;
    }

    /**
     * Returns the growth trend (placeholder for engine compatibility).
     *
     * @return growth trend
     */
    public double getGrowthTrend() {
        return 0; // Placeholder - would need historical data to calculate
    }

    /**
     * Returns insights based on the analysis (alias for engine compatibility).
     *
     * @return list of insights
     */
    public java.util.List<String> getInsights() {
        return java.util.List.of(analysisExplanation);
    }

    /**
     * Returns the interpretation (alias for engine compatibility).
     *
     * @return interpretation
     */
    public String getInterpretation() {
        return analysisExplanation;
    }

    /**
     * Returns the minimum forecasted income.
     *
     * @return forecasted minimum
     */
    public double getForecastedMinIncome() {
        return forecastedMinIncome;
    }

    /**
     * Returns the maximum forecasted income.
     *
     * @return forecasted maximum
     */
    public double getForecastedMaxIncome() {
        return forecastedMaxIncome;
    }

    /**
     * Returns the confidence level for the forecast (0.0-1.0).
     *
     * @return confidence level
     */
    public double getConfidenceLevel() {
        return confidenceLevel;
    }

    /**
     * Returns the detailed analysis explanation.
     *
     * @return explanation text
     */
    public String getAnalysisExplanation() {
        return analysisExplanation;
    }

    /**
     * Returns the forecasted income range.
     *
     * @return range (max - min)
     */
    public double getForecastedRange() {
        return forecastedMaxIncome - forecastedMinIncome;
    }

    /**
     * Checks if the income is considered stable.
     *
     * @return true if stability score >= 70
     */
    public boolean isStableIncome() {
        return incomeStabilityScore >= 70;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof ProbabilityAssessment that)) return false;
        return Objects.equals(taxPayerId, that.taxPayerId);
    }

    @Override
    public int hashCode() {
        return Objects.hash(taxPayerId);
    }

    @Override
    public String toString() {
        return String.format(
            "ProbabilityAssessment{taxpayerId='%s', classification=%s, " +
            "stabilityScore=%d, mean=%.2f, stdDev=%.2f}",
            taxPayerId, patternClassification, incomeStabilityScore,
            incomeMean, incomeStdDev
        );
    }

    /**
     * Builder for creating ProbabilityAssessment instances.
     */
    public static class Builder {
        private String taxPayerId;
        private double incomeMean;
        private double incomeStdDev;
        private int incomeStabilityScore;
        private IncomePatternClassification patternClassification;
        private double forecastedMinIncome;
        private double forecastedMaxIncome;
        private double confidenceLevel;
        private String analysisExplanation;

        public Builder taxPayerId(String id) {
            this.taxPayerId = id;
            return this;
        }

        public Builder incomeMean(double mean) {
            this.incomeMean = mean;
            return this;
        }

        public Builder incomeStdDev(double stdDev) {
            this.incomeStdDev = stdDev;
            return this;
        }

        public Builder incomeStabilityScore(int score) {
            this.incomeStabilityScore = score;
            return this;
        }

        public Builder patternClassification(IncomePatternClassification classification) {
            this.patternClassification = classification;
            return this;
        }

        /**
         * Backward-compatible alias for older decision engine code.
         */
        public Builder pattern(IncomePatternClassification classification) {
            return patternClassification(classification);
        }

        public Builder forecastedMinIncome(double min) {
            this.forecastedMinIncome = min;
            return this;
        }

        public Builder forecastedMaxIncome(double max) {
            this.forecastedMaxIncome = max;
            return this;
        }

        public Builder confidenceLevel(double confidence) {
            this.confidenceLevel = confidence;
            return this;
        }

        public Builder interpretation(String interpretation) {
            this.analysisExplanation = interpretation;
            return this;
        }

        public Builder stabilityScore(double stabilityScore) {
            this.incomeStabilityScore = (int) Math.round(stabilityScore);
            return this;
        }

        public Builder analysisExplanation(String explanation) {
            this.analysisExplanation = explanation;
            return this;
        }

        public ProbabilityAssessment build() {
            return new ProbabilityAssessment(this);
        }
    }
}
