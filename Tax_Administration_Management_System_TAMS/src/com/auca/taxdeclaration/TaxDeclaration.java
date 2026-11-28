package com.auca.taxdeclaration;

import com.auca.exceptions.InvalidStatusTransitionException;
import com.auca.exceptions.InvalidTaxCalculationException;
import com.auca.exceptions.ValidationException;
import com.auca.interfaces.Identifiable;
import com.auca.interfaces.Validatable;
import com.auca.taxobligation.TaxObligation;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;

public class TaxDeclaration implements Identifiable, Validatable {
    private static final BigDecimal MAX_MONEY = new BigDecimal("999999999999.99");
    private static final BigDecimal TOLERANCE = new BigDecimal("0.01");

    private String declarationId;
    private TaxObligation obligation;
    private LocalDate filingDate;
    private BigDecimal taxableAmount;
    private BigDecimal declaredTax;
    private String status; // SUBMITTED, LATE, ASSESSED, REJECTED, CANCELLED

    public TaxDeclaration(String declarationId, TaxObligation obligation, LocalDate filingDate,
                          BigDecimal taxableAmount, BigDecimal declaredTax, String status) {
        this.declarationId = declarationId != null ? declarationId.trim() : null;
        this.obligation = obligation;
        this.filingDate = filingDate;
        this.taxableAmount = taxableAmount;
        this.declaredTax = declaredTax;

        String normalizedStatus = status != null ? status.trim().toUpperCase() : "SUBMITTED";
        // Automatically mark as LATE if filed after dueDate while keeping filingDate unchanged
        if ("SUBMITTED".equals(normalizedStatus) && obligation != null
                && obligation.getDueDate() != null && filingDate != null
                && filingDate.isAfter(obligation.getDueDate())) {
            this.status = "LATE";
        } else {
            this.status = normalizedStatus;
        }
    }

    // --- Business Calculation & Status Helpers ---
    public BigDecimal getExpectedTax() {
        if (obligation == null || obligation.getTaxType() == null || taxableAmount == null) {
            return BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);
        }
        return obligation.getTaxType().calculateExpectedTax(taxableAmount);
    }

    public boolean isLate() {
        return obligation != null && obligation.getDueDate() != null
                && filingDate != null && filingDate.isAfter(obligation.getDueDate());
    }

    public void validateTaxCalculation(boolean authorizedAdjustment) throws InvalidTaxCalculationException {
        if (taxableAmount == null || declaredTax == null) {
            throw new InvalidTaxCalculationException("Taxable amount and declared tax cannot be null.");
        }
        BigDecimal expected = getExpectedTax();
        BigDecimal difference = declaredTax.subtract(expected).abs();
        if (!authorizedAdjustment && difference.compareTo(TOLERANCE) > 0) {
            throw new InvalidTaxCalculationException(
                    "Declared tax (" + declaredTax + ") does not match expected tax (" + expected + ") within 0.01.");
        }
    }

    public void transitionStatus(String newStatus) throws InvalidStatusTransitionException {
        if (newStatus == null) {
            throw new InvalidStatusTransitionException("Target declaration status cannot be null.");
        }
        String target = newStatus.trim().toUpperCase();
        if ("REJECTED".equals(this.status) || "CANCELLED".equals(this.status)) {
            throw new InvalidStatusTransitionException("Cannot transition a " + this.status + " declaration.");
        }
        if ("ASSESSED".equals(this.status) && !"CANCELLED".equals(target)) {
            throw new InvalidStatusTransitionException("An ASSESSED declaration can only be moved to CANCELLED.");
        }
        if (!(target.equals("SUBMITTED") || target.equals("LATE") || target.equals("ASSESSED")
                || target.equals("REJECTED") || target.equals("CANCELLED"))) {
            throw new InvalidStatusTransitionException("Invalid declaration status: " + target);
        }
        this.status = target;
    }

    // --- Identifiable implementation ---
    @Override
    public String getId() {
        return declarationId;
    }

    @Override
    public String getDisplayName() {
        String obId = obligation != null ? obligation.getObligationId() : "N/A";
        return declarationId + " [Obligation: " + obId + " | Status: " + status + "]";
    }

    @Override
    public boolean isActive() {
        return !"REJECTED".equalsIgnoreCase(status) && !"CANCELLED".equalsIgnoreCase(status);
    }

    // --- Validatable implementation ---
    @Override
    public void validate() throws ValidationException {
        if (declarationId == null || declarationId.length() < 4 || declarationId.length() > 30) {
            throw new ValidationException("Declaration ID must be between 4 and 30 characters.");
        }
        if (obligation == null) {
            throw new ValidationException("Declaration must reference a valid tax obligation.");
        }
        if (filingDate == null || filingDate.isAfter(LocalDate.now())) {
            throw new ValidationException("Filing date cannot be null or in the future.");
        }
        if (taxableAmount == null || taxableAmount.compareTo(BigDecimal.ZERO) < 0
                || taxableAmount.compareTo(MAX_MONEY) > 0
                || taxableAmount.stripTrailingZeros().scale() > 2) {
            throw new ValidationException("Taxable amount must be between 0.00 and 999999999999.99 with at most 2 decimals.");
        }
        if (declaredTax == null || declaredTax.compareTo(BigDecimal.ZERO) < 0
                || declaredTax.compareTo(MAX_MONEY) > 0
                || declaredTax.stripTrailingZeros().scale() > 2) {
            throw new ValidationException("Declared tax must be between 0.00 and 999999999999.99 with at most 2 decimals.");
        }
        if (status == null || !(status.equals("SUBMITTED") || status.equals("LATE")
                || status.equals("ASSESSED") || status.equals("REJECTED") || status.equals("CANCELLED"))) {
            throw new ValidationException("Declaration status must be SUBMITTED, LATE, ASSESSED, REJECTED, or CANCELLED.");
        }
        if (isLate() && "SUBMITTED".equals(status)) {
            throw new ValidationException("Declaration filed after due date must have status LATE.");
        }
        try {
            validateTaxCalculation(false);
        } catch (InvalidTaxCalculationException e) {
            throw new ValidationException(e.getMessage());
        }
    }

    @Override
    public void printDetails() {
        System.out.println("=== TAX DECLARATION DETAILS ===");
        System.out.println("Declaration ID: " + declarationId);
        System.out.println("Obligation    : " + (obligation != null ? obligation.getDisplayName() : "None"));
        System.out.println("Filing Date   : " + filingDate + (isLate() ? " (LATE)" : " (ON TIME)"));
        System.out.println("Taxable Amount: " + taxableAmount);
        System.out.println("Expected Tax  : " + getExpectedTax());
        System.out.println("Declared Tax  : " + declaredTax);
        System.out.println("Status        : " + status);
    }

    @Override
    public String getSummary() {
        return "[Declaration] " + declarationId + " | Taxable: " + taxableAmount
                + " | Declared: " + declaredTax + " | Status: " + status;
    }

    // --- Getters and Setters ---
    public String getDeclarationId() { return declarationId; }
    public void setDeclarationId(String declarationId) { this.declarationId = declarationId != null ? declarationId.trim() : null; }

    public TaxObligation getObligation() { return obligation; }
    public void setObligation(TaxObligation obligation) { this.obligation = obligation; }

    public LocalDate getFilingDate() { return filingDate; }
    public void setFilingDate(LocalDate filingDate) { this.filingDate = filingDate; }

    public BigDecimal getTaxableAmount() { return taxableAmount; }
    public void setTaxableAmount(BigDecimal taxableAmount) { this.taxableAmount = taxableAmount; }

    public BigDecimal getDeclaredTax() { return declaredTax; }
    public void setDeclaredTax(BigDecimal declaredTax) { this.declaredTax = declaredTax; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status != null ? status.trim().toUpperCase() : null; }
}
