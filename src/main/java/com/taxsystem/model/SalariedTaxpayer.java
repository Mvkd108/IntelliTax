/*
 * Copyright (c) 2026 Intelligent Tax Decision System
 * Licensed under the MIT License
 */
package com.taxsystem.model;

import java.util.List;
import java.util.Objects;

/**
 * Represents a salaried individual taxpayer in the Indian Income Tax system.
 * Extends {@link Taxpayer} with salary-specific attributes such as
 * basic salary, HRA, allowances, and employer information.
 *
 * <p>Income computation for salaried taxpayers includes:
 * <ul>
 *   <li>Basic Salary</li>
 *   <li>HRA (may be partially exempt)</li>
 *   <li>Special Allowances (taxable)</li>
 *   <li>Other Income sources</li>
 * </ul></p>
 *
 * @author Intelligent Tax Decision System
 * @version 1.0.0
 * @since 2026-04-21
 * @see Taxpayer
 */
public final class SalariedTaxpayer extends Taxpayer {

    private final double basicSalary;
    private final double hra;
    private final double specialAllowances;
    private final double otherIncome;
    private final String employerName;
    private final String employeeId;

    /**
     * Creates a new SalariedTaxpayer using the builder pattern.
     *
     * @param builder the builder containing all field values
     * @throws IllegalArgumentException if any parameter is invalid
     */
    private SalariedTaxpayer(Builder builder) {
        super(
            builder.id,
            builder.name,
            builder.age,
            builder.panNumber,
            TaxpayerType.SALARIED,
            builder.incomeHistory
        );
        this.basicSalary = Validations.requireNonNegative(builder.basicSalary, "basicSalary");
        this.hra = Validations.requireNonNegative(builder.hra, "hra");
        this.specialAllowances = Validations.requireNonNegative(builder.specialAllowances, "specialAllowances");
        this.otherIncome = Validations.requireNonNegative(builder.otherIncome, "otherIncome");
        this.employerName = Validations.requireNonBlank(builder.employerName, "employerName");
        this.employeeId = Validations.requireNonBlank(builder.employeeId, "employeeId");
    }

    /**
     * Returns the basic salary component.
     *
     * @return basic salary amount
     */
    public double getBasicSalary() {
        return basicSalary;
    }

    /**
     * Returns the HRA (House Rent Allowance) component.
     *
     * @return HRA amount
     */
    public double getHra() {
        return hra;
    }

    /**
     * Returns special allowances component.
     *
     * @return special allowances amount
     */
    public double getSpecialAllowances() {
        return specialAllowances;
    }

    /**
     * Returns other income sources.
     *
     * @return other income amount
     */
    public double getOtherIncome() {
        return otherIncome;
    }

    /**
     * Returns the employer name.
     *
     * @return employer name
     */
    public String getEmployerName() {
        return employerName;
    }

    /**
     * Returns the employee ID.
     *
     * @return employee ID
     */
    public String getEmployeeId() {
        return employeeId;
    }

    /**
     * Computes the gross salary before exemptions.
     *
     * @return basicSalary + hra + specialAllowances
     */
    public double getGrossSalary() {
        return basicSalary + hra + specialAllowances;
    }

    /**
     * Computes total income including all sources.
     * <p>Note: HRA exemption calculation is complex and may be handled
     * separately in the tax computation engine.</p>
     *
     * @return total computed income
     */
    @Override
    public double computeTotalIncome() {
        // For gross total income, we include full HRA
        // HRA exemption is applied later during tax computation
        return getGrossSalary() + otherIncome;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof SalariedTaxpayer that)) return false;
        if (!super.equals(o)) return false;
        return Double.compare(that.basicSalary, basicSalary) == 0 &&
               Double.compare(that.hra, hra) == 0 &&
               Double.compare(that.specialAllowances, specialAllowances) == 0 &&
               Double.compare(that.otherIncome, otherIncome) == 0 &&
               Objects.equals(employerName, that.employerName) &&
               Objects.equals(employeeId, that.employeeId);
    }

    @Override
    public int hashCode() {
        return Objects.hash(super.hashCode(), basicSalary, hra, specialAllowances,
                           otherIncome, employerName, employeeId);
    }

    @Override
    public String toString() {
        return String.format(
            "SalariedTaxpayer{id='%s', name='%s', pan='%s', employer='%s', " +
            "grossSalary=%.2f, totalIncome=%.2f}",
            getId(), getName(), getPanNumber(), employerName,
            getGrossSalary(), computeTotalIncome()
        );
    }

    /**
     * Builder for creating SalariedTaxpayer instances.
     */
    public static class Builder {
        private String id;
        private String name;
        private int age;
        private String panNumber;
        private List<Double> incomeHistory;
        private double basicSalary;
        private double hra;
        private double specialAllowances;
        private double otherIncome;
        private String employerName;
        private String employeeId;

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

        public Builder basicSalary(double basicSalary) {
            this.basicSalary = basicSalary;
            return this;
        }

        public Builder hra(double hra) {
            this.hra = hra;
            return this;
        }

        public Builder specialAllowances(double specialAllowances) {
            this.specialAllowances = specialAllowances;
            return this;
        }

        public Builder otherIncome(double otherIncome) {
            this.otherIncome = otherIncome;
            return this;
        }

        public Builder employerName(String employerName) {
            this.employerName = employerName;
            return this;
        }

        public Builder employeeId(String employeeId) {
            this.employeeId = employeeId;
            return this;
        }

        public SalariedTaxpayer build() {
            return new SalariedTaxpayer(this);
        }
    }
}
