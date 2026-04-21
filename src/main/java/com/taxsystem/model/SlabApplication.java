/*
 * Copyright (c) 2026 Intelligent Tax Decision System
 * Licensed under the MIT License
 */
package com.taxsystem.model;

import java.util.Objects;

/**
 * Record representing the application of a single tax slab.
 * Used within {@link TaxComputationBreakdown} to show which slabs
 * were applied and how much tax was computed for each.
 *
 * @param minIncome       minimum income for this slab
 * @param maxIncome       maximum income for this slab (null for top slab)
 * @param rate            tax rate for this slab (e.g., 0.05 for 5%)
 * @param label           human-readable label (e.g., "5%")
 * @param incomeInSlab    amount of income falling in this slab
 * @param taxForSlab      tax computed for this slab
 * @author Intelligent Tax Decision System
 * @version 1.0.0
 * @since 2026-04-21
 */
public record SlabApplication(
    double minIncome,
    Double maxIncome,
    double rate,
    String label,
    double incomeInSlab,
    double taxForSlab
) {
    /**
     * Compact constructor for validation.
     */
    public SlabApplication {
        if (minIncome < 0) {
            throw new IllegalArgumentException("minIncome cannot be negative: " + minIncome);
        }
        if (rate < 0 || rate > 1) {
            throw new IllegalArgumentException("rate must be between 0 and 1: " + rate);
        }
        Validations.requireNonBlank(label, "label");
        if (incomeInSlab < 0) {
            throw new IllegalArgumentException("incomeInSlab cannot be negative: " + incomeInSlab);
        }
        if (taxForSlab < 0) {
            throw new IllegalArgumentException("taxForSlab cannot be negative: " + taxForSlab);
        }
    }
}
