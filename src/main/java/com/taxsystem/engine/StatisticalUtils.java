package com.taxsystem.engine;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Pure mathematical utilities for statistical analysis.
 * Implements ML concepts including descriptive statistics,
 * linear regression, outlier detection, and moving averages.
 */
public class StatisticalUtils {

    /**
     * Calculates the mean (average) of a dataset.
     * ML Concept: Descriptive Statistics - Central Tendency
     */
    public static double calculateMean(List<Double> data) {
        if (data == null || data.isEmpty()) {
            return 0.0;
        }
        
        double sum = 0.0;
        for (Double value : data) {
            sum += value;
        }
        return sum / data.size();
    }

    /**
     * Calculates the variance of a dataset.
     * ML Concept: Descriptive Statistics - Dispersion
     */
    public static double calculateVariance(List<Double> data) {
        if (data == null || data.size() < 2) {
            return 0.0;
        }
        
        double mean = calculateMean(data);
        double sumSquaredDiff = 0.0;
        
        for (Double value : data) {
            double diff = value - mean;
            sumSquaredDiff += diff * diff;
        }
        
        return sumSquaredDiff / (data.size() - 1); // Sample variance
    }

    /**
     * Calculates the standard deviation of a dataset.
     * ML Concept: Descriptive Statistics - Dispersion
     */
    public static double calculateStdDev(List<Double> data) {
        return Math.sqrt(calculateVariance(data));
    }

    /**
     * Calculates the Coefficient of Variation (CV).
     * CV = Standard Deviation / Mean
     * ML Concept: Relative variability measure
     */
    public static double calculateCV(List<Double> data) {
        double mean = calculateMean(data);
        if (mean == 0.0) {
            return 0.0;
        }
        double stdDev = calculateStdDev(data);
        return stdDev / Math.abs(mean);
    }

    /**
     * Calculates the linear regression slope for trend analysis.
     * Uses least squares method.
     * ML Concept: Linear Regression - Trend Forecasting
     */
    public static double linearRegressionSlope(List<Double> data) {
        if (data == null || data.size() < 2) {
            return 0.0;
        }
        
        int n = data.size();
        double sumX = 0.0;
        double sumY = 0.0;
        double sumXY = 0.0;
        double sumX2 = 0.0;
        
        for (int i = 0; i < n; i++) {
            double x = i; // Time index
            double y = data.get(i);
            sumX += x;
            sumY += y;
            sumXY += x * y;
            sumX2 += x * x;
        }
        
        double denominator = n * sumX2 - sumX * sumX;
        if (denominator == 0.0) {
            return 0.0;
        }
        
        // Slope = (nΣXY - ΣXΣY) / (nΣX² - (ΣX)²)
        return (n * sumXY - sumX * sumY) / denominator;
    }

    /**
     * Detects outliers using the IQR (Interquartile Range) method.
     * ML Concept: Anomaly Detection
     * 
     * Outliers are values below Q1 - 1.5*IQR or above Q3 + 1.5*IQR
     */
    public static List<Integer> detectOutliers(List<Double> data, double threshold) {
        List<Integer> outlierIndices = new ArrayList<>();
        
        if (data == null || data.size() < 4) {
            return outlierIndices;
        }
        
        List<Double> sortedData = new ArrayList<>(data);
        Collections.sort(sortedData);
        
        int n = sortedData.size();
        
        // Calculate Q1 (25th percentile) and Q3 (75th percentile)
        double q1 = calculatePercentile(sortedData, 25);
        double q3 = calculatePercentile(sortedData, 75);
        double iqr = q3 - q1;
        
        double lowerBound = q1 - threshold * iqr;
        double upperBound = q3 + threshold * iqr;
        
        // Find outliers in original data
        for (int i = 0; i < data.size(); i++) {
            double value = data.get(i);
            if (value < lowerBound || value > upperBound) {
                outlierIndices.add(i);
            }
        }
        
        return outlierIndices;
    }

    /**
     * Alternative outlier detection using Z-Score method.
     * ML Concept: Statistical Anomaly Detection
     */
    public static List<Integer> detectOutliersZScore(List<Double> data, double zThreshold) {
        List<Integer> outlierIndices = new ArrayList<>();
        
        if (data == null || data.size() < 2) {
            return outlierIndices;
        }
        
        double mean = calculateMean(data);
        double stdDev = calculateStdDev(data);
        
        if (stdDev == 0.0) {
            return outlierIndices;
        }
        
        for (int i = 0; i < data.size(); i++) {
            double zScore = Math.abs((data.get(i) - mean) / stdDev);
            if (zScore > zThreshold) {
                outlierIndices.add(i);
            }
        }
        
        return outlierIndices;
    }

    /**
     * Calculates moving average for smoothing time series data.
     * ML Concept: Time Series Smoothing
     */
    public static List<Double> movingAverage(List<Double> data, int window) {
        List<Double> result = new ArrayList<>();
        
        if (data == null || data.isEmpty() || window <= 0) {
            return result;
        }
        
        for (int i = 0; i < data.size(); i++) {
            int start = Math.max(0, i - window + 1);
            int count = i - start + 1;
            
            double sum = 0.0;
            for (int j = start; j <= i; j++) {
                sum += data.get(j);
            }
            result.add(sum / count);
        }
        
        return result;
    }

    /**
     * Calculates a specific percentile of the dataset.
     */
    private static double calculatePercentile(List<Double> sortedData, double percentile) {
        int n = sortedData.size();
        double index = (percentile / 100.0) * (n - 1);
        int lowerIndex = (int) Math.floor(index);
        int upperIndex = (int) Math.ceil(index);
        
        if (lowerIndex == upperIndex) {
            return sortedData.get(lowerIndex);
        }
        
        double weight = index - lowerIndex;
        return sortedData.get(lowerIndex) * (1 - weight) + sortedData.get(upperIndex) * weight;
    }

    /**
     * Calculates the correlation coefficient between two datasets.
     * ML Concept: Correlation Analysis
     */
    public static double calculateCorrelation(List<Double> x, List<Double> y) {
        if (x == null || y == null || x.size() != y.size() || x.size() < 2) {
            return 0.0;
        }
        
        double meanX = calculateMean(x);
        double meanY = calculateMean(y);
        
        double numerator = 0.0;
        double sumX2 = 0.0;
        double sumY2 = 0.0;
        
        for (int i = 0; i < x.size(); i++) {
            double diffX = x.get(i) - meanX;
            double diffY = y.get(i) - meanY;
            numerator += diffX * diffY;
            sumX2 += diffX * diffX;
            sumY2 += diffY * diffY;
        }
        
        double denominator = Math.sqrt(sumX2 * sumY2);
        if (denominator == 0.0) {
            return 0.0;
        }
        
        return numerator / denominator;
    }

    /**
     * Calculates confidence interval for a given confidence level.
     * ML Concept: Statistical Inference
     */
    public static double[] calculateConfidenceInterval(List<Double> data, double confidenceLevel) {
        double mean = calculateMean(data);
        double stdDev = calculateStdDev(data);
        int n = data.size();
        
        if (n < 2 || stdDev == 0.0) {
            return new double[]{mean, mean};
        }
        
        // Z-scores for common confidence levels
        double zScore;
        if (confidenceLevel >= 0.99) {
            zScore = 2.576;
        } else if (confidenceLevel >= 0.95) {
            zScore = 1.96;
        } else if (confidenceLevel >= 0.90) {
            zScore = 1.645;
        } else {
            zScore = 1.28;
        }
        
        double marginOfError = zScore * (stdDev / Math.sqrt(n));
        
        return new double[]{mean - marginOfError, mean + marginOfError};
    }

    /**
     * Calculates the median of a dataset.
     */
    public static double calculateMedian(List<Double> data) {
        if (data == null || data.isEmpty()) {
            return 0.0;
        }
        
        List<Double> sorted = new ArrayList<>(data);
        Collections.sort(sorted);
        
        int n = sorted.size();
        if (n % 2 == 1) {
            return sorted.get(n / 2);
        } else {
            return (sorted.get(n / 2 - 1) + sorted.get(n / 2)) / 2.0;
        }
    }
}
