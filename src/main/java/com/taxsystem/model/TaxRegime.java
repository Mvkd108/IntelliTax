/*
 * Copyright (c) 2026 Intelligent Tax Decision System
 * Licensed under the MIT License
 */
package com.taxsystem.model;

/**
 * Enumeration representing the tax regime selected by the taxpayer.
 * India offers two distinct tax regimes with different slab rates and
 * deduction provisions.
 *
 * <p><strong>OLD Regime:</strong> Higher tax rates but allows various
 * deductions under Chapter VI-A (80C, 80D, etc.).</p>
 *
 * <p><strong>NEW Regime:</strong> Lower tax rates but most deductions
 * are disallowed. Standard deduction is available in both regimes
 * from AY 2024-25 onwards.</p>
 *
 * @author Intelligent Tax Decision System
 * @version 1.0.0
 * @since 2026-04-21
 */
public enum TaxRegime {
    /**
     * Old tax regime with higher rates but full deduction benefits.
     * Key features:
     * <ul>
     *   <li>Slab rates: 0%, 5%, 20%, 30%</li>
     *   <li>Section 80C deduction up to ₹1.5L</li>
     *   <li>Section 80D deduction for health insurance</li>
     *   <li>HRA exemption available</li>
     *   <li>Section 87A rebate up to ₹12,500</li>
     * </ul>
     */
    OLD,

    /**
     * New tax regime with lower rates but limited deductions.
     * Key features:
     * <ul>
     *   <li>Slab rates: 0%, 5%, 10%, 15%, 20%, 30%</li>
     *   <li>Standard deduction of ₹50,000 available</li>
     *   <li>Section 80CCD(2) - employer NPS contribution</li>
     *   <li>Section 80CCD(1B) - additional NPS ₹50,000</li>
     *   <li>Section 87A rebate up to ₹25,000</li>
     * </ul>
     */
    NEW,

    /**
     * No regime selected. Used during initial assessment or
     * when regime selection is pending.
     */
    NONE
}
