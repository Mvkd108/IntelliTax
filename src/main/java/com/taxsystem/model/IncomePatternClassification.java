/*
 * Copyright (c) 2026 Intelligent Tax Decision System
 * Licensed under the MIT License
 */
package com.taxsystem.model;

/**
 * Enumeration representing the classification of income patterns
 * for probability assessment and forecasting.
 *
 * @author Intelligent Tax Decision System
 * @version 1.0.0
 * @since 2026-04-21
 */
public enum IncomePatternClassification {
    /**
     * Income shows minimal variation across periods.
     * Typical for salaried employees with fixed monthly income.
     * Low risk profile, high predictability.
     */
    STABLE,

    /**
     * Income shows consistent upward trend with some variability.
     * Typical for professionals in growing industries or
     * businesses with steady expansion.
     */
    VARIABLE_GROWTH,

    /**
     * Income shows periodic fluctuations based on seasons or
     * quarterly cycles. Common in retail, agriculture-related,
     * and festival-dependent businesses.
     */
    SEASONAL,

    /**
     * Income pattern deviates significantly from expected norms.
     * May indicate data quality issues, one-time events, or
     * require special attention in risk assessment.
     */
    ANOMALOUS
}
