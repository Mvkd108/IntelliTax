/*
 * Copyright (c) 2026 Intelligent Tax Decision System
 * Licensed under the MIT License
 */
package com.taxsystem.model;

import java.util.List;
import java.util.Map;
import java.util.Collections;
import java.util.HashMap;
import java.util.Objects;

/**
 * Represents a freelancer or self-employed professional in the Indian
 * Income Tax system. Freelancers typically have variable income from
 * multiple clients and may work on project-based assignments.
 *
 * <p>Key characteristics:
 * <ul>
 *   <li>Multiple client payments</li>
 *   <li>Variable income patterns</li>
 *   <li>Professional service income</li>
 *   <li>Subject to advance tax provisions</li>
 * </ul></p>
 *
 * @author Intelligent Tax Decision System
 * @version 1.0.0
 * @since 2026-04-21
 * @see Taxpayer
 */
public final class FreelancerTaxpayer extends Taxpayer {

    private final String profession;
    private final boolean projectBasedIncome;
    private final Map<String, Double> clientPayments;

    /**
     * Creates a new FreelancerTaxpayer using the builder pattern.
     *
     * @param builder the builder containing all field values
     * @throws IllegalArgumentException if any parameter is invalid
     */
    private FreelancerTaxpayer(Builder builder) {
        super(
            builder.id,
            builder.name,
            builder.age,
            builder.panNumber,
            TaxpayerType.FREELANCER,
            builder.incomeHistory
        );
        this.profession = Validations.requireNonBlank(builder.profession, "profession");
        this.projectBasedIncome = builder.projectBasedIncome;

        // Create defensive copy of client payments
        Map<String, Double> paymentsCopy = new HashMap<>();
        if (builder.clientPayments != null) {
            for (Map.Entry<String, Double> entry : builder.clientPayments.entrySet()) {
                String client = Validations.requireNonBlank(entry.getKey(), "client name");
                double amount = Validations.requireNonNegative(entry.getValue(), "client payment amount");
                paymentsCopy.put(client, amount);
            }
        }
        this.clientPayments = Collections.unmodifiableMap(paymentsCopy);
    }

    /**
     * Returns the profession or area of expertise.
     *
     * @return profession description (e.g., "Software Developer", "Graphic Designer")
     */
    public String getProfession() {
        return profession;
    }

    /**
     * Returns whether income is primarily project-based rather than retainer-based.
     *
     * @return true if income is project-based
     */
    public boolean isProjectBasedIncome() {
        return projectBasedIncome;
    }

    /**
     * Returns an unmodifiable view of client payments.
     * Map key is client name, value is payment amount.
     *
     * @return map of client payments (never null)
     */
    public Map<String, Double> getClientPayments() {
        return clientPayments;
    }

    /**
     * Computes total income from all client payments.
     *
     * @return sum of all client payments
     */
    @Override
    public double computeTotalIncome() {
        return clientPayments.values().stream()
            .mapToDouble(Double::doubleValue)
            .sum();
    }

    /**
     * Returns the number of clients.
     *
     * @return client count
     */
    public int getClientCount() {
        return clientPayments.size();
    }

    /**
     * Returns the average payment per client.
     *
     * @return average payment, or 0.0 if no clients
     */
    public double getAverageClientPayment() {
        if (clientPayments.isEmpty()) {
            return 0.0;
        }
        return computeTotalIncome() / clientPayments.size();
    }

    /**
     * Checks if the freelancer is eligible for presumptive taxation
     * under Section 44ADA.
     *
     * @return true if gross receipts are within ₹50 lakh limit
     */
    public boolean isEligibleForPresumptiveTaxation() {
        return computeTotalIncome() <= 5000000; // 50 lakh limit for 44ADA
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof FreelancerTaxpayer that)) return false;
        if (!super.equals(o)) return false;
        return projectBasedIncome == that.projectBasedIncome &&
               Objects.equals(profession, that.profession) &&
               Objects.equals(clientPayments, that.clientPayments);
    }

    @Override
    public int hashCode() {
        return Objects.hash(super.hashCode(), profession, projectBasedIncome, clientPayments);
    }

    @Override
    public String toString() {
        return String.format(
            "FreelancerTaxpayer{id='%s', name='%s', profession='%s', " +
            "clients=%d, totalIncome=%.2f, projectBased=%s}",
            getId(), getName(), profession, clientPayments.size(),
            computeTotalIncome(), projectBasedIncome
        );
    }

    /**
     * Builder for creating FreelancerTaxpayer instances.
     */
    public static class Builder {
        private String id;
        private String name;
        private int age;
        private String panNumber;
        private List<Double> incomeHistory;
        private String profession;
        private boolean projectBasedIncome;
        private Map<String, Double> clientPayments;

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

        public Builder profession(String profession) {
            this.profession = profession;
            return this;
        }

        public Builder projectBasedIncome(boolean projectBasedIncome) {
            this.projectBasedIncome = projectBasedIncome;
            return this;
        }

        public Builder clientPayments(Map<String, Double> clientPayments) {
            this.clientPayments = clientPayments;
            return this;
        }

        public FreelancerTaxpayer build() {
            return new FreelancerTaxpayer(this);
        }
    }
}
