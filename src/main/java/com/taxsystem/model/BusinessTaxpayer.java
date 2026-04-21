/*
 * Copyright (c) 2026 Intelligent Tax Decision System
 * Licensed under the MIT License
 */
package com.taxsystem.model;

import java.util.List;
import java.util.Objects;

/**
 * Represents a business owner taxpayer in the Indian Income Tax system.
 * Supports both regular taxation and presumptive taxation under
 * Sections 44AD, 44ADA, or 44AE.
 *
 * <p>Key attributes include:
 * <ul>
 *   <li>Business identification (name, type)</li>
 *   <li>Financial metrics (turnover, expenses)</li>
 *   <li>Presumptive taxation election</li>
 * </ul></p>
 *
 * <p>When presumptive taxation is elected, tax is calculated on a
 * deemed profit percentage rather than actual profit.</p>
 *
 * @author Intelligent Tax Decision System
 * @version 1.0.0
 * @since 2026-04-21
 * @see Taxpayer
 */
public final class BusinessTaxpayer extends Taxpayer {

    private final String businessName;
    private final String businessType;
    private final double turnover;
    private final double expenses;
    private final boolean presumptiveTaxation;
    private final Double deemedProfitPercentage;

    /**
     * Creates a new BusinessTaxpayer using the builder pattern.
     *
     * @param builder the builder containing all field values
     * @throws IllegalArgumentException if any parameter is invalid
     */
    private BusinessTaxpayer(Builder builder) {
        super(
            builder.id,
            builder.name,
            builder.age,
            builder.panNumber,
            TaxpayerType.BUSINESS,
            builder.incomeHistory
        );
        this.businessName = Validations.requireNonBlank(builder.businessName, "businessName");
        this.businessType = Validations.requireNonBlank(builder.businessType, "businessType");
        this.turnover = Validations.requireNonNegative(builder.turnover, "turnover");
        this.expenses = Validations.requireNonNegative(builder.expenses, "expenses");
        this.presumptiveTaxation = builder.presumptiveTaxation;
        this.deemedProfitPercentage = builder.deemedProfitPercentage;

        // Validate expenses don't exceed turnover
        if (this.expenses > this.turnover) {
            throw new IllegalArgumentException(
                String.format("Expenses (%.2f) cannot exceed turnover (%.2f)",
                    this.expenses, this.turnover)
            );
        }

        // Validate deemed profit percentage if presumptive taxation is selected
        if (this.presumptiveTaxation) {
            if (this.deemedProfitPercentage == null) {
                throw new IllegalArgumentException(
                    "Deemed profit percentage is required when presumptive taxation is selected"
                );
            }
            Validations.requireInRange(
                this.deemedProfitPercentage, 0.0, 100.0, "deemedProfitPercentage"
            );
        }
    }

    /**
     * Returns the business name.
     *
     * @return business name
     */
    public String getBusinessName() {
        return businessName;
    }

    /**
     * Returns the type of business (e.g., "Retail", "Manufacturing", "Services").
     *
     * @return business type
     */
    public String getBusinessType() {
        return businessType;
    }

    /**
     * Returns the annual turnover of the business.
     *
     * @return turnover amount
     */
    public double getTurnover() {
        return turnover;
    }

    /**
     * Returns the business expenses.
     *
     * @return expenses amount
     */
    public double getExpenses() {
        return expenses;
    }

    /**
     * Returns whether presumptive taxation is elected.
     *
     * @return true if presumptive taxation applies
     */
    public boolean isPresumptiveTaxation() {
        return presumptiveTaxation;
    }

    /**
     * Returns the deemed profit percentage for presumptive taxation.
     * Only applicable when {@link #isPresumptiveTaxation()} returns true.
     *
     * @return deemed profit percentage (0-100), or null if not applicable
     */
    public Double getDeemedProfitPercentage() {
        return deemedProfitPercentage;
    }

    /**
     * Computes the business profit.
     * If presumptive taxation is elected, returns deemed profit based on
     * the prescribed percentage of turnover.
     *
     * @return computed profit amount
     */
    public double computeProfit() {
        if (presumptiveTaxation && deemedProfitPercentage != null) {
            return turnover * (deemedProfitPercentage / 100.0);
        }
        return turnover - expenses;
    }

    /**
     * Computes total taxable income from the business.
     *
     * @return total computed income
     */
    @Override
    public double computeTotalIncome() {
        return computeProfit();
    }

    /**
     * Checks if the business is eligible for presumptive taxation.
     * Current limits (as per Finance Act 2023/2024):
     * <ul>
     *   <li>Section 44AD: Turnover up to ₹2 crore</li>
     *   <li>Section 44ADA: Gross receipts up to ₹50 lakh (professionals)</li>
     *   <li>Section 44AE: Goods carriage up to 10 vehicles</li>
     * </ul>
     *
     * @return true if eligible for presumptive taxation
     */
    public boolean isEligibleForPresumptiveTaxation() {
        // Section 44AD limit
        return turnover <= 20000000; // 2 crore
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof BusinessTaxpayer that)) return false;
        if (!super.equals(o)) return false;
        return Double.compare(that.turnover, turnover) == 0 &&
               Double.compare(that.expenses, expenses) == 0 &&
               presumptiveTaxation == that.presumptiveTaxation &&
               Objects.equals(businessName, that.businessName) &&
               Objects.equals(businessType, that.businessType) &&
               Objects.equals(deemedProfitPercentage, that.deemedProfitPercentage);
    }

    @Override
    public int hashCode() {
        return Objects.hash(super.hashCode(), businessName, businessType, turnover,
                           expenses, presumptiveTaxation, deemedProfitPercentage);
    }

    @Override
    public String toString() {
        return String.format(
            "BusinessTaxpayer{id='%s', name='%s', businessName='%s', " +
            "turnover=%.2f, profit=%.2f, presumptive=%s}",
            getId(), getName(), businessName, turnover, computeProfit(), presumptiveTaxation
        );
    }

    /**
     * Builder for creating BusinessTaxpayer instances.
     */
    public static class Builder {
        private String id;
        private String name;
        private int age;
        private String panNumber;
        private List<Double> incomeHistory;
        private String businessName;
        private String businessType;
        private double turnover;
        private double expenses;
        private boolean presumptiveTaxation;
        private Double deemedProfitPercentage;

        public Builder id(String id) {
            this.id = id;
            return this;
        }

        public Builder name(String name) {
            this.name = name;
            return this;
        }

        public Builder age(int age) {
            this.age = age;
            return this;
        }

        public Builder panNumber(String panNumber) {
            this.panNumber = panNumber;
            return this;
        }

        public Builder incomeHistory(List<Double> incomeHistory) {
            this.incomeHistory = incomeHistory;
            return this;
        }

        public Builder businessName(String businessName) {
            this.businessName = businessName;
            return this;
        }

        public Builder businessType(String businessType) {
            this.businessType = businessType;
            return this;
        }

        public Builder turnover(double turnover) {
            this.turnover = turnover;
            return this;
        }

        public Builder expenses(double expenses) {
            this.expenses = expenses;
            return this;
        }

        public Builder presumptiveTaxation(boolean presumptiveTaxation) {
            this.presumptiveTaxation = presumptiveTaxation;
            return this;
        }

        public Builder deemedProfitPercentage(Double deemedProfitPercentage) {
            this.deemedProfitPercentage = deemedProfitPercentage;
            return this;
        }

        public BusinessTaxpayer build() {
            return new BusinessTaxpayer(this);
        }
    }
}
