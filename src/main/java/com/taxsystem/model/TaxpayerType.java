/*
 * Copyright (c) 2026 Intelligent Tax Decision System
 * Licensed under the MIT License
 */
package com.taxsystem.model;

/**
 * Enumeration representing the type of taxpayer in the Indian tax system.
 * Each type has different characteristics and tax computation rules.
 *
 * <p><strong>SALARIED:</strong> Individuals employed by an organization,
 * receiving regular salary income. Eligible for standard deduction and
 * various allowances.</p>
 *
 * <p><strong>BUSINESS:</strong> Individuals running their own business,
 * subject to presumptive taxation provisions under certain conditions.</p>
 *
 * <p><strong>FREELANCER:</strong> Self-employed professionals providing
 * services on a project basis, with variable income patterns.</p>
 *
 * @author Intelligent Tax Decision System
 * @version 1.0.0
 * @since 2026-04-21
 */
public enum TaxpayerType {
    /**
     * Salaried individual receiving regular income from employment.
     * Typical characteristics:
     * <ul>
     *   <li>Fixed monthly income</li>
     *   <li>Employer deducts TDS</li>
     *   <li>Eligible for Form 16</li>
     *   <li>Standard deduction of ₹50,000 applicable</li>
     * </ul>
     */
    SALARIED,

    /**
     * Business owner or proprietor.
     * May opt for presumptive taxation under Section 44AD, 44ADA, or 44AE
     * if turnover is within prescribed limits.
     */
    BUSINESS,

    /**
     * Self-employed professional providing services.
     * Income is typically project-based and may have high variability.
     * Subject to advance tax provisions.
     */
    FREELANCER
}
