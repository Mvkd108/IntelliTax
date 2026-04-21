/*
 * Copyright (c) 2026 Intelligent Tax Decision System
 * Licensed under the MIT License
 */
package com.taxsystem.model;

import java.util.List;
import java.util.Objects;

/**
 * Represents a detailed breakdown of tax computation for a taxpayer.
 * This class provides a step-by-step view of how tax liability is calculated,
 * including slab applications, rebates, surcharge, cess, and marginal relief.
 *
 * <p>The computation follows the sequence:
 * <ol>
 *   <li>Apply tax slabs to taxable income</li>
 *   <li>Sum tax before rebate</li>
 *   <li>Apply Section 87A rebate if eligible</li>
 *   <li>Apply surcharge if applicable</li>
 *   <li>Apply marginal relief if surcharge creates undue burden</li>
 *   <li>Apply Health and Education Cess (4%)</li>
 * </ol></p>
 *
 * @author Intelligent Tax Decision System
 * @version 1.0.0
 * @since 2026-04-21
 */
public final class TaxComputationBreakdown {

    private final double incomeBeforeDeductions;
    private final double totalDeductions;
    private final double taxableIncome;
    private final List<SlabApplication> slabApplications;
    private final double taxBeforeRebate;
    private final double rebateAmount;
    private final String rebateSection;
    private final double taxAfterRebate;
    private final double surchargeAmount;
    private final double surchargeRate;
    private final double marginalReliefAmount;
    private final double cessAmount;
    private final double finalTaxPayable;
    private final List<String> stepByStepExplanation;

    /**
     * Creates a new TaxComputationBreakdown using the builder pattern.
     *
     * @param builder the builder containing all field values
     */
    private TaxComputationBreakdown(Builder builder) {
        this.incomeBeforeDeductions = Validations.requireNonNegative(
            builder.incomeBeforeDeductions, "incomeBeforeDeductions"
        );
        this.totalDeductions = Validations.requireNonNegative(
            builder.totalDeductions, "totalDeductions"
        );
        this.taxableIncome = Validations.requireNonNegative(
            builder.taxableIncome, "taxableIncome"
        );
        this.slabApplications = builder.slabApplications != null
            ? List.copyOf(builder.slabApplications)
            : List.of();
        this.taxBeforeRebate = Validations.requireNonNegative(
            builder.taxBeforeRebate, "taxBeforeRebate"
        );
        this.rebateAmount = Validations.requireNonNegative(
            builder.rebateAmount, "rebateAmount"
        );
        this.rebateSection = builder.rebateSection != null
            ? builder.rebateSection
            : "";
        this.taxAfterRebate = Validations.requireNonNegative(
            builder.taxAfterRebate, "taxAfterRebate"
        );
        this.surchargeAmount = Validations.requireNonNegative(
            builder.surchargeAmount, "surchargeAmount"
        );
        this.surchargeRate = Validations.requireInRange(
            builder.surchargeRate, 0.0, 1.0, "surchargeRate"
        );
        this.marginalReliefAmount = Validations.requireNonNegative(
            builder.marginalReliefAmount, "marginalReliefAmount"
        );
        this.cessAmount = Validations.requireNonNegative(
            builder.cessAmount, "cessAmount"
        );
        this.finalTaxPayable = Validations.requireNonNegative(
            builder.finalTaxPayable, "finalTaxPayable"
        );
        this.stepByStepExplanation = builder.stepByStepExplanation != null
            ? List.copyOf(builder.stepByStepExplanation)
            : List.of();

        validateConsistency();
    }

    private void validateConsistency() {
        double slabTaxSum = slabApplications.stream()
            .mapToDouble(SlabApplication::taxForSlab)
            .sum();
        if (Math.abs(slabTaxSum - taxBeforeRebate) > 0.01) {
            throw new IllegalArgumentException(
                String.format("Tax before rebate (%.2f) doesn't match sum of slab taxes (%.2f)",
                    taxBeforeRebate, slabTaxSum)
            );
        }

        double expectedTaxAfterRebate = Math.max(0, taxBeforeRebate - rebateAmount);
        if (Math.abs(expectedTaxAfterRebate - taxAfterRebate) > 0.01) {
            throw new IllegalArgumentException(
                String.format("Tax after rebate (%.2f) doesn't match expected (%.2f)",
                    taxAfterRebate, expectedTaxAfterRebate)
            );
        }

        double expectedFinal = taxAfterRebate + surchargeAmount - marginalReliefAmount;
        expectedFinal = expectedFinal * 1.04;
        if (Math.abs(expectedFinal - finalTaxPayable) > 0.01) {
            throw new IllegalArgumentException(
                String.format("Final tax (%.2f) doesn't match expected (%.2f)",
                    finalTaxPayable, expectedFinal)
            );
        }
    }

    public double getIncomeBeforeDeductions() { return incomeBeforeDeductions; }
    public double getTotalDeductions() { return totalDeductions; }
    public double getTaxableIncome() { return taxableIncome; }
    public List<SlabApplication> getSlabApplications() { return slabApplications; }
    public double getTaxBeforeRebate() { return taxBeforeRebate; }
    public double getRebateAmount() { return rebateAmount; }
    public String getRebateSection() { return rebateSection; }
    public double getTaxAfterRebate() { return taxAfterRebate; }
    public double getSurchargeAmount() { return surchargeAmount; }
    public double getSurchargeRate() { return surchargeRate; }
    public double getMarginalReliefAmount() { return marginalReliefAmount; }
    public double getCessAmount() { return cessAmount; }
    public double getFinalTaxPayable() { return finalTaxPayable; }
    public List<String> getStepByStepExplanation() { return stepByStepExplanation; }

    public double getEffectiveTaxRate() {
        if (taxableIncome <= 0) {
            return 0.0;
        }
        return finalTaxPayable / taxableIncome;
    }

    public double getTaxBeforeCess() {
        return taxAfterRebate + surchargeAmount - marginalReliefAmount;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof TaxComputationBreakdown that)) return false;
        return Double.compare(that.finalTaxPayable, finalTaxPayable) == 0 &&
               Double.compare(that.taxableIncome, taxableIncome) == 0;
    }

    @Override
    public int hashCode() {
        return Objects.hash(finalTaxPayable, taxableIncome);
    }

    @Override
    public String toString() {
        return String.format(
            "TaxComputationBreakdown{taxableIncome=%.2f, taxBeforeRebate=%.2f, " +
            "rebate=%.2f, surcharge=%.2f, cess=%.2f, finalTax=%.2f}",
            taxableIncome, taxBeforeRebate, rebateAmount,
            surchargeAmount, cessAmount, finalTaxPayable
        );
    }

    public static class Builder {
        private double incomeBeforeDeductions;
        private double totalDeductions;
        private double taxableIncome;
        private List<SlabApplication> slabApplications;
        private double taxBeforeRebate;
        private double rebateAmount;
        private String rebateSection;
        private double taxAfterRebate;
        private double surchargeAmount;
        private double surchargeRate;
        private double marginalReliefAmount;
        private double cessAmount;
        private double finalTaxPayable;
        private List<String> stepByStepExplanation;

        public Builder incomeBeforeDeductions(double income) {
            this.incomeBeforeDeductions = income;
            return this;
        }

        public Builder totalDeductions(double deductions) {
            this.totalDeductions = deductions;
            return this;
        }

        public Builder taxableIncome(double income) {
            this.taxableIncome = income;
            return this;
        }

        public Builder slabApplications(List<SlabApplication> slabs) {
            this.slabApplications = slabs;
            return this;
        }

        public Builder taxBeforeRebate(double tax) {
            this.taxBeforeRebate = tax;
            return this;
        }

        public Builder rebateAmount(double amount) {
            this.rebateAmount = amount;
            return this;
        }

        public Builder rebateSection(String section) {
            this.rebateSection = section;
            return this;
        }

        public Builder taxAfterRebate(double tax) {
            this.taxAfterRebate = tax;
            return this;
        }

        public Builder surchargeAmount(double amount) {
            this.surchargeAmount = amount;
            return this;
        }

        public Builder surchargeRate(double rate) {
            this.surchargeRate = rate;
            return this;
        }

        public Builder marginalReliefAmount(double amount) {
            this.marginalReliefAmount = amount;
            return this;
        }

        public Builder cessAmount(double amount) {
            this.cessAmount = amount;
            return this;
        }

        public Builder finalTaxPayable(double tax) {
            this.finalTaxPayable = tax;
            return this;
        }

        public Builder stepByStepExplanation(List<String> steps) {
            this.stepByStepExplanation = steps;
            return this;
        }

        public TaxComputationBreakdown build() {
            return new TaxComputationBreakdown(this);
        }
    }
}
