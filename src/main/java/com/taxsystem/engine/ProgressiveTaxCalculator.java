package com.taxsystem.engine;

import com.taxsystem.rules.TaxSlabRule;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.List;

/**
 * Utility class for calculating progressive tax across slabs.
 * All calculations use BigDecimal with proper scale and rounding.
 */
public class ProgressiveTaxCalculator {

    private static final int DECIMAL_SCALE = 2;
    private static final RoundingMode ROUNDING_MODE = RoundingMode.HALF_UP;

    /**
     * Calculates tax progressively across multiple slabs.
     * 
     * @param taxableIncome The income subject to tax
     * @param slabs List of tax slabs from RulesProvider
     * @return SlabWiseResult containing detailed slab applications and total tax
     */
    public SlabWiseResult calculateProgressiveTax(BigDecimal taxableIncome, List<TaxSlabRule.Slab> slabs) {
        if (taxableIncome == null || taxableIncome.compareTo(BigDecimal.ZERO) < 0) {
            taxableIncome = BigDecimal.ZERO;
        }
        
        if (slabs == null || slabs.isEmpty()) {
            throw new IllegalArgumentException("Slabs cannot be null or empty");
        }

        List<SlabApplication> applications = new ArrayList<>();
        BigDecimal totalTax = BigDecimal.ZERO;
        BigDecimal remainingIncome = taxableIncome;

        for (TaxSlabRule.Slab slab : slabs) {
            if (remainingIncome.compareTo(BigDecimal.ZERO) <= 0) {
                break;
            }

            // Calculate the amount that falls within this slab
            BigDecimal slabMin = BigDecimal.valueOf(slab.getMinIncome());
            BigDecimal slabMax = slab.getMaxIncome() != null ? 
                BigDecimal.valueOf(slab.getMaxIncome()) : null;
            BigDecimal slabRate = slab.getRate();

            // Skip if income is below this slab's minimum
            if (taxableIncome.compareTo(slabMin) <= 0) {
                continue;
            }

            // Calculate amount in this slab
            BigDecimal amountInSlab;
            if (slabMax == null || slabMax.compareTo(BigDecimal.ZERO) < 0) {
                // No upper limit (last slab)
                amountInSlab = taxableIncome.subtract(slabMin);
            } else {
                BigDecimal upperBound = taxableIncome.min(slabMax);
                amountInSlab = upperBound.subtract(slabMin);
            }

            // Ensure non-negative
            if (amountInSlab.compareTo(BigDecimal.ZERO) < 0) {
                amountInSlab = BigDecimal.ZERO;
            }

            // Calculate tax for this slab
            BigDecimal taxForSlab = amountInSlab.multiply(slabRate)
                .setScale(DECIMAL_SCALE, ROUNDING_MODE);

            // Create application record
            SlabApplication application = new SlabApplication(
                slabMin,
                slabMax,
                slabRate,
                amountInSlab,
                taxForSlab
            );
            applications.add(application);

            totalTax = totalTax.add(taxForSlab);
            remainingIncome = remainingIncome.subtract(amountInSlab);
        }

        return new SlabWiseResult(applications, totalTax.setScale(DECIMAL_SCALE, ROUNDING_MODE));
    }

    /**
     * Represents the result of progressive tax calculation.
     */
    public static class SlabWiseResult {
        private final List<SlabApplication> applications;
        private final BigDecimal totalTax;

        public SlabWiseResult(List<SlabApplication> applications, BigDecimal totalTax) {
            this.applications = applications != null ? applications : new ArrayList<>();
            this.totalTax = totalTax != null ? totalTax : BigDecimal.ZERO;
        }

        public List<SlabApplication> getApplications() {
            return new ArrayList<>(applications);
        }

        public BigDecimal getTotalTax() {
            return totalTax;
        }

        @Override
        public String toString() {
            StringBuilder sb = new StringBuilder();
            sb.append("SlabWiseResult{\n");
            sb.append("  Total Tax: ").append(totalTax).append("\n");
            sb.append("  Applications:\n");
            for (int i = 0; i < applications.size(); i++) {
                sb.append("    [").append(i + 1).append("] ").append(applications.get(i)).append("\n");
            }
            sb.append("}");
            return sb.toString();
        }
    }

    /**
     * Represents how a single slab was applied to the income.
     */
    public static class SlabApplication {
        private final BigDecimal slabMin;
        private final BigDecimal slabMax;
        private final BigDecimal rate;
        private final BigDecimal amountInSlab;
        private final BigDecimal taxForSlab;

        public SlabApplication(BigDecimal slabMin, BigDecimal slabMax, 
                              BigDecimal rate, BigDecimal amountInSlab, 
                              BigDecimal taxForSlab) {
            this.slabMin = slabMin != null ? slabMin : BigDecimal.ZERO;
            this.slabMax = slabMax;
            this.rate = rate != null ? rate : BigDecimal.ZERO;
            this.amountInSlab = amountInSlab != null ? amountInSlab : BigDecimal.ZERO;
            this.taxForSlab = taxForSlab != null ? taxForSlab : BigDecimal.ZERO;
        }

        public BigDecimal getSlabMin() {
            return slabMin;
        }

        public BigDecimal getSlabMax() {
            return slabMax;
        }

        public BigDecimal getRate() {
            return rate;
        }

        public BigDecimal getAmountInSlab() {
            return amountInSlab;
        }

        public BigDecimal getTaxForSlab() {
            return taxForSlab;
        }

        public String getSlabRange() {
            if (slabMax == null || slabMax.compareTo(BigDecimal.ZERO) < 0) {
                return slabMin + " and above";
            }
            return slabMin + " - " + slabMax;
        }

        @Override
        public String toString() {
            return String.format("Slab %s @ %s%%: Income=%s, Tax=%s",
                getSlabRange(),
                rate.multiply(new BigDecimal("100")),
                amountInSlab,
                taxForSlab);
        }
    }
}
