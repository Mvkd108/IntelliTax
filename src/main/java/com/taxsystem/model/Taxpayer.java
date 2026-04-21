/*
 * Copyright (c) 2026 Intelligent Tax Decision System
 * Licensed under the MIT License
 */
package com.taxsystem.model;

import java.util.List;
import java.util.Collections;
import java.util.Objects;

/**
 * Abstract base class representing a taxpayer in the Indian Income Tax system.
 * This class provides common attributes and behavior for all taxpayer types.
 *
 * <p>Subclasses must implement {@link #computeTotalIncome()} to provide
 * type-specific income calculation logic.</p>
 *
 * <p>Instances are immutable - all fields are set at construction time
 * and cannot be modified thereafter.</p>
 *
 * @author Intelligent Tax Decision System
 * @version 1.0.0
 * @since 2026-04-21
 * @see SalariedTaxpayer
 * @see BusinessTaxpayer
 * @see FreelancerTaxpayer
 */
public abstract class Taxpayer {

    private final String id;
    private final String name;
    private final int age;
    private final String panNumber;
    private final TaxpayerType taxpayerType;
    private final List<Double> incomeHistory;

    /**
     * Creates a new taxpayer with the specified attributes.
     *
     * @param id             unique identifier for the taxpayer (cannot be null or blank)
     * @param name           full name of the taxpayer (cannot be null or blank)
     * @param age            age of the taxpayer (must be between 18 and 120)
     * @param panNumber      PAN (Permanent Account Number) - must be valid format
     * @param taxpayerType   type of taxpayer (SALARIED, BUSINESS, FREELANCER)
     * @param incomeHistory  list of historical income values (monthly/periodic)
     * @throws IllegalArgumentException if any parameter is invalid
     */
    protected Taxpayer(String id, String name, int age, String panNumber,
                       TaxpayerType taxpayerType, List<Double> incomeHistory) {
        this.id = Validations.requireNonBlank(id, "id");
        this.name = Validations.requireNonBlank(name, "name");
        this.age = Validations.requireValidAge(age);
        this.panNumber = Validations.requireValidPAN(panNumber);
        this.taxpayerType = Validations.requireNonNull(taxpayerType, "taxpayerType");
        this.incomeHistory = incomeHistory != null
            ? List.copyOf(incomeHistory)
            : List.of();

        // Validate all income entries are non-negative
        for (int i = 0; i < this.incomeHistory.size(); i++) {
            if (this.incomeHistory.get(i) < 0) {
                throw new IllegalArgumentException(
                    "Income history entry at index " + i + " cannot be negative"
                );
            }
        }
    }

    /**
     * Returns the unique identifier of the taxpayer.
     *
     * @return the taxpayer ID
     */
    public String getId() {
        return id;
    }

    /**
     * Returns the full name of the taxpayer.
     *
     * @return the taxpayer name
     */
    public String getName() {
        return name;
    }

    /**
     * Returns the age of the taxpayer.
     *
     * @return the taxpayer age
     */
    public int getAge() {
        return age;
    }

    /**
     * Returns the PAN (Permanent Account Number) of the taxpayer.
     *
     * @return the PAN number
     */
    public String getPanNumber() {
        return panNumber;
    }

    /**
     * Returns the type of taxpayer.
     *
     * @return the taxpayer type
     */
    public TaxpayerType getTaxpayerType() {
        return taxpayerType;
    }

    /**
     * Returns an unmodifiable view of the income history.
     * This list contains monthly or periodic income values.
     *
     * @return list of historical income values (never null)
     */
    public List<Double> getIncomeHistory() {
        return incomeHistory;
    }

    /**
     * Computes the total income for this taxpayer.
     * Subclasses must implement this with type-specific calculation logic.
     *
     * @return the total computed income
     */
    public abstract double computeTotalIncome();

    /**
     * Computes the average income from the income history.
     *
     * @return average income, or 0.0 if no history available
     */
    public double computeAverageIncome() {
        if (incomeHistory.isEmpty()) {
            return 0.0;
        }
        return incomeHistory.stream()
            .mapToDouble(Double::doubleValue)
            .average()
            .orElse(0.0);
    }

    /**
     * Returns the basic exemption limit based on age.
     * As per Indian tax rules:
     * <ul>
     *   <li>Below 60 years: ₹2,50,000</li>
     *   <li>60-80 years (senior): ₹3,00,000</li>
     *   <li>Above 80 years (super senior): ₹5,00,000</li>
     * </ul>
     *
     * @return the applicable basic exemption limit
     */
    public double getBasicExemptionLimit() {
        if (age > 80) {
            return 500000.0;
        } else if (age >= 60) {
            return 300000.0;
        } else {
            return 250000.0;
        }
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Taxpayer taxpayer)) return false;
        return Objects.equals(id, taxpayer.id) &&
               Objects.equals(panNumber, taxpayer.panNumber);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, panNumber);
    }

    @Override
    public String toString() {
        return String.format("Taxpayer{id='%s', name='%s', panNumber='%s', type=%s, age=%d}",
            id, name, panNumber, taxpayerType, age);
    }
}
