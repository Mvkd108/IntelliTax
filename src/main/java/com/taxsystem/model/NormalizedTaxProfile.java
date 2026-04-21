/*
 * Copyright (c) 2026 Intelligent Tax Decision System
 * Licensed under the MIT License
 */
package com.taxsystem.model;

import java.util.Map;
import java.util.Collections;
import java.util.HashMap;
import java.util.Objects;

/**
 * Represents a normalized tax profile for a taxpayer for a specific
 * assessment year. This class consolidates income from all heads and
 * prepares the data for tax computation.
 *
 * <p>The normalized profile includes:
 * <ul>
 *   <li>Taxpayer reference</li>
 *   <li>Assessment and financial year</li>
 *   <li>Income breakdown by heads (Salary, Business, Capital Gains, etc.)</li>
 *   <li>Standard deduction claimed</li>
 *   <li>Computed taxable income</li>
 * </ul></p>
 *
 * @author Intelligent Tax Decision System
 * @version 1.0.0
 * @since 2026-04-21
 */
public final class NormalizedTaxProfile {

    private final Taxpayer taxPayer;
    private final String assessmentYear;
    private final String financialYear;
    private final TaxRegime regimeSelected;
    private final Map<String, Double> incomeByHead;
    private final double standardDeductionClaimed;
    private final double taxableIncome;

    /**
     * Income head constants for standardized keys.
     */
    public static final String HEAD_SALARY = "SALARY";
    public static final String HEAD_BUSINESS = "BUSINESS";
    public static final String HEAD_CAPITAL_GAINS = "CAPITAL_GAINS";
    public static final String HEAD_HOUSE_PROPERTY = "HOUSE_PROPERTY";
    public static final String HEAD_OTHER_SOURCES = "OTHER_SOURCES";

    /**
     * Creates a new NormalizedTaxProfile using the builder pattern.
     *
     * @param builder the builder containing all field values
     * @throws IllegalArgumentException if any parameter is invalid
     */
    private NormalizedTaxProfile(Builder builder) {
        this.taxPayer = Validations.requireNonNull(builder.taxPayer, "taxPayer");
        this.assessmentYear = Validations.requireValidAssessmentYear(builder.assessmentYear);
        this.financialYear = Validations.requireValidAssessmentYear(builder.financialYear);
        this.regimeSelected = Validations.requireNonNull(builder.regimeSelected, "regimeSelected");
        this.standardDeductionClaimed = Validations.requireNonNegative(
            builder.standardDeductionClaimed, "standardDeductionClaimed"
        );

        // Create defensive copy of income map
        Map<String, Double> incomeCopy = new HashMap<>();
        if (builder.incomeByHead != null) {
            for (Map.Entry<String, Double> entry : builder.incomeByHead.entrySet()) {
                Validations.requireNonBlank(entry.getKey(), "income head");
                Validations.requireNonNegative(entry.getValue(), "income amount for " + entry.getKey());
                incomeCopy.put(entry.getKey(), entry.getValue());
            }
        }
        this.incomeByHead = Collections.unmodifiableMap(incomeCopy);

        // Validate standard deduction limit
        if (this.standardDeductionClaimed > 50000) {
            throw new IllegalArgumentException(
                "Standard deduction cannot exceed 50,000, got: " + this.standardDeductionClaimed
            );
        }

        // Compute taxable income
        this.taxableIncome = builder.taxableIncome > 0
            ? builder.taxableIncome
            : computeTaxableIncome();
    }

    /**
     * Returns the taxpayer reference.
     *
     * @return the taxpayer
     */
    public Taxpayer getTaxPayer() {
        return taxPayer;
    }

    /**
     * Returns the assessment year (e.g., "2024-25").
     *
     * @return assessment year
     */
    public String getAssessmentYear() {
        return assessmentYear;
    }

    /**
     * Returns the financial year (e.g., "2023-24").
     *
     * @return financial year
     */
    public String getFinancialYear() {
        return financialYear;
    }

    /**
     * Returns the selected tax regime.
     *
     * @return tax regime
     */
    public TaxRegime getRegimeSelected() {
        return regimeSelected;
    }

    /**
     * Returns an unmodifiable view of income breakdown by heads.
     *
     * @return map of income heads to amounts
     */
    public Map<String, Double> getIncomeByHead() {
        return incomeByHead;
    }

    /**
     * Returns income for a specific head.
     *
     * @param head the income head (use constants like {@link #HEAD_SALARY})
     * @return income for that head, or 0.0 if not present
     */
    public double getIncomeForHead(String head) {
        return incomeByHead.getOrDefault(head, 0.0);
    }

    /**
     * Returns the total gross income before deductions.
     *
     * @return sum of all income heads
     */
    public double getTotalGrossIncome() {
        return incomeByHead.values().stream()
            .mapToDouble(Double::doubleValue)
            .sum();
    }

    /**
     * Returns the standard deduction claimed.
     *
     * @return standard deduction amount
     */
    public double getStandardDeductionClaimed() {
        return standardDeductionClaimed;
    }

    /**
     * Returns the computed taxable income.
     *
     * @return taxable income
     */
    public double getTaxableIncome() {
        return taxableIncome;
    }

    /**
     * Computes the taxable income by applying standard deduction.
     *
     * @return computed taxable income
     */
    private double computeTaxableIncome() {
        double grossIncome = getTotalGrossIncome();
        double afterStandardDeduction = grossIncome - standardDeductionClaimed;
        return Math.max(0.0, afterStandardDeduction);
    }

    /**
     * Returns total gross income (alias for engine compatibility).
     *
     * @return income
     */
    public double getIncome() {
        return getTotalGrossIncome();
    }

    /**
     * Returns total deductions (alias for engine compatibility).
     * Currently only includes standard deduction.
     *
     * @return deductions
     */
    public double getDeductions() {
        return standardDeductionClaimed;
    }

    /**
     * Returns the age of the taxpayer (alias for engine compatibility).
     *
     * @return age
     */
    public int getAge() {
        return taxPayer != null ? taxPayer.getAge() : 0;
    }

    /**
     * Returns the taxpayer ID (alias for engine compatibility).
     *
     * @return taxpayer ID
     */
    public String getTaxpayerId() {
        return taxPayer != null ? taxPayer.getId() : null;
    }

    /**
     * Returns the selected regime (alias for engine compatibility).
     *
     * @return tax regime
     */
    public TaxRegime getRegime() {
        return regimeSelected;
    }

    /**
     * Returns deduction claims (alias for engine compatibility).
     *
     * @return list of deduction claims
     */
    public java.util.List<DeductionClaim> getDeductionClaims() {
        // Create a claim for the standard deduction
        if (standardDeductionClaimed > 0) {
            return java.util.List.of(new DeductionClaim.Builder()
                .section("16(ia)")
                .claimedAmount(standardDeductionClaimed)
                .verifiedAmount(standardDeductionClaimed)
                .allowedAmount(standardDeductionClaimed)
                .verificationStatus(VerificationStatus.VERIFIED)
                .hasProof(true)
                .build());
        }
        return java.util.List.of();
    }

    /**
     * Returns income history (alias for engine compatibility).
     *
     * @return list of historical income amounts
     */
    public java.util.List<java.math.BigDecimal> getIncomeHistory() {
        return java.util.List.of(java.math.BigDecimal.valueOf(getTotalGrossIncome()));
    }

    /**
     * Backward-compatible flag for older deduction optimizer logic.
     */
    public boolean hasEducationLoan() {
        return false;
    }

    /**
     * Backward-compatible value for older deduction optimizer logic.
     */
    public java.math.BigDecimal getEducationLoanInterest() {
        return java.math.BigDecimal.ZERO;
    }

    /**
     * Checks if this profile is valid for tax computation.
     * A profile is valid if regime is selected and income is non-negative.
     *
     * @return true if profile is valid
     */
    public boolean isValid() {
        return regimeSelected != TaxRegime.NONE && taxableIncome >= 0;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof NormalizedTaxProfile that)) return false;
        return Double.compare(that.taxableIncome, taxableIncome) == 0 &&
               Objects.equals(taxPayer, that.taxPayer) &&
               Objects.equals(assessmentYear, that.assessmentYear) &&
               regimeSelected == that.regimeSelected;
    }

    @Override
    public int hashCode() {
        return Objects.hash(taxPayer, assessmentYear, regimeSelected, taxableIncome);
    }

    @Override
    public String toString() {
        return String.format(
            "NormalizedTaxProfile{taxpayer='%s', ay='%s', regime=%s, " +
            "grossIncome=%.2f, taxableIncome=%.2f}",
            taxPayer.getName(), assessmentYear, regimeSelected,
            getTotalGrossIncome(), taxableIncome
        );
    }

    /**
     * Builder for creating NormalizedTaxProfile instances.
     */
    public static class Builder {
        private Taxpayer taxPayer;
        private String assessmentYear;
        private String financialYear;
        private TaxRegime regimeSelected;
        private Map<String, Double> incomeByHead;
        private double standardDeductionClaimed;
        private double taxableIncome;

        public Builder taxPayer(Taxpayer taxPayer) {
            this.taxPayer = taxPayer;
            return this;
        }

        public Builder assessmentYear(String assessmentYear) {
            this.assessmentYear = assessmentYear;
            return this;
        }

        public Builder financialYear(String financialYear) {
            this.financialYear = financialYear;
            return this;
        }

        public Builder regimeSelected(TaxRegime regimeSelected) {
            this.regimeSelected = regimeSelected;
            return this;
        }

        public Builder incomeByHead(Map<String, Double> incomeByHead) {
            this.incomeByHead = incomeByHead;
            return this;
        }

        public Builder standardDeductionClaimed(double standardDeductionClaimed) {
            this.standardDeductionClaimed = standardDeductionClaimed;
            return this;
        }

        public Builder taxableIncome(double taxableIncome) {
            this.taxableIncome = taxableIncome;
            return this;
        }

        public NormalizedTaxProfile build() {
            return new NormalizedTaxProfile(this);
        }
    }
}
