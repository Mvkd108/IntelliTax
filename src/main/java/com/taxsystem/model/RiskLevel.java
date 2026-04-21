/*
 * Copyright (c) 2026 Intelligent Tax Decision System
 * Licensed under the MIT License
 */
package com.taxsystem.model;

/**
 * Enumeration representing the overall risk level for tax assessment.
 * Used in risk-based analysis and audit selection.
 *
 * @author Intelligent Tax Decision System
 * @version 1.0.0
 * @since 2026-04-21
 */
public enum RiskLevel {
    /**
     * Low risk assessment. Tax profile appears consistent and compliant.
     * <ul>
     *   <li>Income declarations match expected patterns</li>
     *   <li>Deduction claims are proportionate</li>
     *   <li>Documentation is complete</li>
     *   <li>Risk score: 0-33</li>
     * </ul>
     */
    LOW,

    /**
     * Medium risk assessment. Some anomalies detected requiring review.
     * <ul>
     *   <li>Some deductions lack verification</li>
     *   <li>Income pattern shows moderate deviation</li>
     *   <li>Deduction to income ratio is elevated but within bounds</li>
     *   <li>Risk score: 34-66</li>
     * </ul>
     */
    MEDIUM,

    /**
     * High risk assessment. Significant concerns requiring scrutiny.
     * <ul>
     *   <li>High deduction to income ratio</li>
     *   <li>Multiple unverified large deductions</li>
     *   <li>Anomalous income patterns</li>
     *   <li>Risk score: 67-85</li>
     * </ul>
     */
    HIGH,

    /**
     * Critical risk assessment. Severe compliance issues requiring immediate attention.
     * <ul>
     *   <li>Potential fraud indicators</li>
     *   <li>Major documentation discrepancies</li>
     *   <li>Significant underreporting</li>
     *   <li>Risk score: 86-100</li>
     * </ul>
     */
    CRITICAL
}
