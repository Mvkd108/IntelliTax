package com.taxsystem.rules;

import java.time.LocalDate;
import java.util.Objects;

/**
 * Immutable entity representing a reference to a specific tax rule.
 * Provides source information and verification details for auditability.
 */
public final class RuleReference {

    private final String ruleId;
    private final String ruleName;
    private final String assessmentYear;
    private final String financialYear;
    private final SourceType sourceType;
    private final String sourceUrl;
    private final String sourceSection;
    private final LocalDate lastVerifiedDate;
    private final ConfidenceLevel confidenceLevel;
    private final String notes;

    /**
     * Private constructor - use Builder to create instances.
     */
    private RuleReference(Builder builder) {
        this.ruleId = Objects.requireNonNull(builder.ruleId, "ruleId cannot be null");
        this.ruleName = Objects.requireNonNull(builder.ruleName, "ruleName cannot be null");
        this.assessmentYear = Objects.requireNonNull(builder.assessmentYear, "assessmentYear cannot be null");
        this.financialYear = Objects.requireNonNull(builder.financialYear, "financialYear cannot be null");
        this.sourceType = Objects.requireNonNull(builder.sourceType, "sourceType cannot be null");
        this.sourceUrl = builder.sourceUrl;
        this.sourceSection = builder.sourceSection;
        this.lastVerifiedDate = Objects.requireNonNull(builder.lastVerifiedDate, "lastVerifiedDate cannot be null");
        this.confidenceLevel = Objects.requireNonNull(builder.confidenceLevel, "confidenceLevel cannot be null");
        this.notes = builder.notes;
    }

    public String getRuleId() {
        return ruleId;
    }

    public String getRuleName() {
        return ruleName;
    }

    public String getAssessmentYear() {
        return assessmentYear;
    }

    public String getFinancialYear() {
        return financialYear;
    }

    public SourceType getSourceType() {
        return sourceType;
    }

    public String getSourceUrl() {
        return sourceUrl;
    }

    public String getSourceSection() {
        return sourceSection;
    }

    public LocalDate getLastVerifiedDate() {
        return lastVerifiedDate;
    }

    public ConfidenceLevel getConfidenceLevel() {
        return confidenceLevel;
    }

    public String getNotes() {
        return notes;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        RuleReference that = (RuleReference) o;
        return Objects.equals(ruleId, that.ruleId);
    }

    @Override
    public int hashCode() {
        return Objects.hash(ruleId);
    }

    @Override
    public String toString() {
        return "RuleReference{" +
                "ruleId='" + ruleId + '\'' +
                ", ruleName='" + ruleName + '\'' +
                ", assessmentYear='" + assessmentYear + '\'' +
                ", sourceType=" + sourceType +
                ", sourceSection='" + sourceSection + '\'' +
                ", confidenceLevel=" + confidenceLevel +
                '}';
    }

    /**
     * Builder for creating RuleReference instances.
     */
    public static class Builder {
        private String ruleId;
        private String ruleName;
        private String assessmentYear;
        private String financialYear;
        private SourceType sourceType;
        private String sourceUrl;
        private String sourceSection;
        private LocalDate lastVerifiedDate;
        private ConfidenceLevel confidenceLevel;
        private String notes;

        public Builder ruleId(String ruleId) {
            this.ruleId = ruleId;
            return this;
        }

        public Builder ruleName(String ruleName) {
            this.ruleName = ruleName;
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

        public Builder sourceType(SourceType sourceType) {
            this.sourceType = sourceType;
            return this;
        }

        public Builder sourceUrl(String sourceUrl) {
            this.sourceUrl = sourceUrl;
            return this;
        }

        public Builder sourceSection(String sourceSection) {
            this.sourceSection = sourceSection;
            return this;
        }

        public Builder lastVerifiedDate(LocalDate lastVerifiedDate) {
            this.lastVerifiedDate = lastVerifiedDate;
            return this;
        }

        public Builder confidenceLevel(ConfidenceLevel confidenceLevel) {
            this.confidenceLevel = confidenceLevel;
            return this;
        }

        public Builder notes(String notes) {
            this.notes = notes;
            return this;
        }

        public RuleReference build() {
            return new RuleReference(this);
        }
    }
}
