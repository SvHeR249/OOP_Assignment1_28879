package com.auca.taxassessment;

import com.auca.exceptions.InvalidStatusTransitionException;
import com.auca.exceptions.ValidationException;
import com.auca.interfaces.Identifiable;
import com.auca.interfaces.Validatable;
import com.auca.revenueofficer.RevenueOfficer;
import com.auca.taxdeclaration.TaxDeclaration;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;

public class TaxAssessment implements Identifiable, Validatable {
    private static final BigDecimal MAX_MONEY = new BigDecimal("999999999999.99");

    private String assessmentId;
    private TaxDeclaration declaration;
    private RevenueOfficer assessedBy;
    private LocalDate assessmentDate;
    private BigDecimal assessedTax;
    private String status; // ISSUED, PARTIALLY_PAID, PAID, OVERPAID, DISPUTED, CANCELLED

    public TaxAssessment(String assessmentId, TaxDeclaration declaration, RevenueOfficer assessedBy,
                         LocalDate assessmentDate, BigDecimal assessedTax, String status) {
        this.assessmentId = assessmentId != null ? assessmentId.trim() : null;
        this.declaration = declaration;
        this.assessedBy = assessedBy;
        this.assessmentDate = assessmentDate;
        this.assessedTax = assessedTax;
        this.status = status != null ? status.trim().toUpperCase() : "ISSUED";
    }

    public BigDecimal getVarianceFromDeclared() {
        if (assessedTax == null || declaration == null || declaration.getDeclaredTax() == null) {
            return BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);
        }
        return assessedTax.subtract(declaration.getDeclaredTax()).setScale(2, RoundingMode.HALF_UP);
    }

    public void transitionStatus(String newStatus) throws InvalidStatusTransitionException {
        if (newStatus == null) {
            throw new InvalidStatusTransitionException("Target assessment status cannot be null.");
        }
        String target = newStatus.trim().toUpperCase();
        if ("CANCELLED".equals(this.status)) {
            throw new InvalidStatusTransitionException("Cannot transition a CANCELLED assessment.");
        }
        if (!(target.equals("ISSUED") || target.equals("PARTIALLY_PAID") || target.equals("PAID")
                || target.equals("OVERPAID") || target.equals("DISPUTED") || target.equals("CANCELLED"))) {
            throw new InvalidStatusTransitionException("Invalid assessment status: " + target);
        }
        this.status = target;
    }

    @Override
    public String getId() {
        return assessmentId;
    }

    @Override
    public String getDisplayName() {
        String decId = declaration != null ? declaration.getDeclarationId() : "N/A";
        return assessmentId + " [Declaration: " + decId + " | Assessed: " + assessedTax + " | " + status + "]";
    }

    @Override
    public boolean isActive() {
        return !"CANCELLED".equalsIgnoreCase(status);
    }


    @Override
    public void validate() throws ValidationException {
        if (assessmentId == null || assessmentId.length() < 4 || assessmentId.length() > 30) {
            throw new ValidationException("Assessment ID must be between 4 and 30 characters.");
        }
        if (declaration == null) {
            throw new ValidationException("Assessment must reference a valid tax declaration.");
        }
        if (!declaration.isActive()) {
            throw new ValidationException("Cannot assess a REJECTED or CANCELLED declaration.");
        }
        if (assessedBy == null || !assessedBy.isActive()) {
            throw new ValidationException("Assessment must be performed by an active revenue officer.");
        }
        if (assessmentDate == null || assessmentDate.isAfter(LocalDate.now())) {
            throw new ValidationException("Assessment date cannot be null or in the future.");
        }
        if (declaration.getFilingDate() != null && assessmentDate.isBefore(declaration.getFilingDate())) {
            throw new ValidationException("Assessment date cannot precede the declaration filing date.");
        }
        if (assessedTax == null || assessedTax.compareTo(BigDecimal.ZERO) < 0
                || assessedTax.compareTo(MAX_MONEY) > 0
                || assessedTax.stripTrailingZeros().scale() > 2) {
            throw new ValidationException("Assessed tax must be between 0.00 and 999999999999.99 with at most 2 decimals.");
        }
        if (status == null || !(status.equals("ISSUED") || status.equals("PARTIALLY_PAID")
                || status.equals("PAID") || status.equals("OVERPAID")
                || status.equals("DISPUTED") || status.equals("CANCELLED"))) {
            throw new ValidationException("Assessment status must be ISSUED, PARTIALLY_PAID, PAID, OVERPAID, DISPUTED, or CANCELLED.");
        }
    }

    @Override
    public void printDetails() {
        System.out.println("=== TAX ASSESSMENT DETAILS ===");
        System.out.println("Assessment ID : " + assessmentId);
        System.out.println("Declaration   : " + (declaration != null ? declaration.getDisplayName() : "None"));
        System.out.println("Assessed By   : " + (assessedBy != null ? assessedBy.getDisplayName() : "None"));
        System.out.println("Assessment Dt : " + assessmentDate);
        System.out.println("Assessed Tax  : " + assessedTax);
        System.out.println("Variance      : " + getVarianceFromDeclared());
        System.out.println("Status        : " + status);
    }

    @Override
    public String getSummary() {
        return "[Assessment] " + assessmentId + " | Assessed Tax: " + assessedTax + " | Status: " + status;
    }

    public String getAssessmentId() { return assessmentId; }
    public void setAssessmentId(String assessmentId) { this.assessmentId = assessmentId != null ? assessmentId.trim() : null; }

    public TaxDeclaration getDeclaration() { return declaration; }
    public void setDeclaration(TaxDeclaration declaration) { this.declaration = declaration; }

    public RevenueOfficer getAssessedBy() { return assessedBy; }
    public void setAssessedBy(RevenueOfficer assessedBy) { this.assessedBy = assessedBy; }

    public LocalDate getAssessmentDate() { return assessmentDate; }
    public void setAssessmentDate(LocalDate assessmentDate) { this.assessmentDate = assessmentDate; }

    public BigDecimal getAssessedTax() { return assessedTax; }
    public void setAssessedTax(BigDecimal assessedTax) { this.assessedTax = assessedTax; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status != null ? status.trim().toUpperCase() : null; }
}
