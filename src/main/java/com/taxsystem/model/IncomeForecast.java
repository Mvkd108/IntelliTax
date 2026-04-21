package com.taxsystem.model;

import java.math.BigDecimal;

/**
 * Represents an income forecast with confidence intervals.
 */
public class IncomeForecast {
    private final double predictedMean;
    private final double confidenceIntervalLower;
    private final double confidenceIntervalUpper;
    private final double confidenceLevel;
    private final String reliabilityNote;

    public IncomeForecast(double predictedMean, double confidenceIntervalLower, 
                          double confidenceIntervalUpper, double confidenceLevel,
                          String reliabilityNote) {
        this.predictedMean = predictedMean;
        this.confidenceIntervalLower = confidenceIntervalLower;
        this.confidenceIntervalUpper = confidenceIntervalUpper;
        this.confidenceLevel = confidenceLevel;
        this.reliabilityNote = reliabilityNote;
    }

    public double getPredictedMean() {
        return predictedMean;
    }

    public double getConfidenceIntervalLower() {
        return confidenceIntervalLower;
    }

    public double getConfidenceIntervalUpper() {
        return confidenceIntervalUpper;
    }

    public double getConfidenceLevel() {
        return confidenceLevel;
    }

    public String getReliabilityNote() {
        return reliabilityNote;
    }

    /**
     * Builder for IncomeForecast.
     */
    public static class Builder {
        private double predictedMean;
        private double confidenceIntervalLower;
        private double confidenceIntervalUpper;
        private double confidenceLevel;
        private String reliabilityNote;

        public Builder predictedMean(double predictedMean) {
            this.predictedMean = predictedMean;
            return this;
        }

        public Builder confidenceIntervalLower(double confidenceIntervalLower) {
            this.confidenceIntervalLower = confidenceIntervalLower;
            return this;
        }

        public Builder confidenceIntervalUpper(double confidenceIntervalUpper) {
            this.confidenceIntervalUpper = confidenceIntervalUpper;
            return this;
        }

        public Builder confidenceLevel(double confidenceLevel) {
            this.confidenceLevel = confidenceLevel;
            return this;
        }

        public Builder reliabilityNote(String reliabilityNote) {
            this.reliabilityNote = reliabilityNote;
            return this;
        }

        public IncomeForecast build() {
            return new IncomeForecast(predictedMean, confidenceIntervalLower, 
                confidenceIntervalUpper, confidenceLevel, reliabilityNote);
        }
    }
}
