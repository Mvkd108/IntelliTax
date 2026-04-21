package com.taxsystem.engine;

import com.taxsystem.model.DeductionClaim;
import com.taxsystem.model.ErrorSeverity;

import java.math.BigDecimal;
import java.util.Collections;
import java.util.List;
import java.util.Map;

/**
 * Result of deduction validation containing validated claims, errors, and totals.
 */
public class DeductionValidationResult {

    private final List<DeductionClaim> validatedClaims;
    private final List<ValidationError> errors;
    private final BigDecimal totalClaimed;
    private final BigDecimal totalVerified;
    private final BigDecimal totalAllowed;
    private final Map<String, BigDecimal> sectionWiseTotals;

    public DeductionValidationResult(
            List<DeductionClaim> validatedClaims,
            List<ValidationError> errors,
            BigDecimal totalClaimed,
            BigDecimal totalVerified,
            BigDecimal totalAllowed,
            Map<String, BigDecimal> sectionWiseTotals) {
        this.validatedClaims = validatedClaims != null ? Collections.unmodifiableList(validatedClaims) : Collections.emptyList();
        this.errors = errors != null ? Collections.unmodifiableList(errors) : Collections.emptyList();
        this.totalClaimed = totalClaimed != null ? totalClaimed : BigDecimal.ZERO;
        this.totalVerified = totalVerified != null ? totalVerified : BigDecimal.ZERO;
        this.totalAllowed = totalAllowed != null ? totalAllowed : BigDecimal.ZERO;
        this.sectionWiseTotals = sectionWiseTotals != null ? Collections.unmodifiableMap(sectionWiseTotals) : Collections.emptyMap();
    }

    // Getters
    public List<DeductionClaim> getValidatedClaims() {
        return validatedClaims;
    }

    public List<ValidationError> getErrors() {
        return errors;
    }

    public BigDecimal getTotalClaimed() {
        return totalClaimed;
    }

    public BigDecimal getTotalVerified() {
        return totalVerified;
    }

    public BigDecimal getTotalAllowed() {
        return totalAllowed;
    }

    public Map<String, BigDecimal> getSectionWiseTotals() {
        return sectionWiseTotals;
    }

    // Helper methods
    public boolean hasErrors() {
        return !errors.isEmpty();
    }

    public boolean hasCriticalErrors() {
        return errors.stream().anyMatch(e -> e.getSeverity() == ErrorSeverity.ERROR);
    }

    public long getErrorCount() {
        return errors.stream().filter(e -> e.getSeverity() == ErrorSeverity.ERROR).count();
    }

    public long getWarningCount() {
        return errors.stream().filter(e -> e.getSeverity() == ErrorSeverity.WARNING).count();
    }

    public BigDecimal getDisallowedAmount() {
        return totalClaimed.subtract(totalAllowed);
    }

    public BigDecimal getSectionTotal(String sectionCode) {
        return sectionWiseTotals.getOrDefault(sectionCode, BigDecimal.ZERO);
    }

    @Override
    public String toString() {
        return "DeductionValidationResult{" +
            "totalClaimed=" + totalClaimed +
            ", totalVerified=" + totalVerified +
            ", totalAllowed=" + totalAllowed +
            ", errors=" + errors.size() +
            ", sectionWiseTotals=" + sectionWiseTotals +
            '}';
    }
}
