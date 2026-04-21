/*
 * Copyright (c) 2026 Intelligent Tax Decision System
 * Licensed under the MIT License
 */
package com.taxsystem.model;

/**
 * Enumeration representing priority levels for deduction suggestions.
 *
 * @author Intelligent Tax Decision System
 * @version 1.0.0
 * @since 2026-04-21
 */
public enum Priority {
    /**
     * High priority suggestion with significant tax savings potential.
     * Should be implemented immediately if feasible.
     */
    HIGH,

    /**
     * Medium priority suggestion with moderate tax savings.
     * Should be considered based on cash flow and investment horizon.
     */
    MEDIUM,

    /**
     * Low priority suggestion with smaller tax impact.
     * Optional optimization that can be deferred.
     */
    LOW
}
