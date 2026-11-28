package com.auca.taxobligation;

import com.auca.abstracts.RegisteredTaxpayer;
import com.auca.exceptions.InvalidTaxPeriodException;
import com.auca.exceptions.ValidationException;
import com.auca.interfaces.Identifiable;
import com.auca.interfaces.Validatable;
import com.auca.taxtype.TaxType;
import java.time.LocalDate;

public class TaxObligation implements Identifiable, Validatable {
    private String obligationId;
    private RegisteredTaxpayer taxpayer;
    private TaxType taxType;
    private LocalDate periodStart;
    private LocalDate periodEnd;
    private LocalDate dueDate;

    public TaxObligation(String obligationId, RegisteredTaxpayer taxpayer, TaxType taxType,
                         LocalDate periodStart, LocalDate periodEnd, LocalDate dueDate) {
        this.obligationId = obligationId != null ? obligationId.trim() : null;
        this.taxpayer = taxpayer;
        this.taxType = taxType;
        this.periodStart = periodStart;
        this.periodEnd = periodEnd;
        this.dueDate = dueDate;
    }

    public void validatePeriod() throws InvalidTaxPeriodException {
        if (periodStart == null || periodEnd == null || dueDate == null) {
            throw new InvalidTaxPeriodException("Period start, period end, and due date are all required.");
        }
        if (periodStart.isAfter(periodEnd)) {
            throw new InvalidTaxPeriodException("Period start (" + periodStart + ") must be on or before period end (" + periodEnd + ").");
        }
        if (dueDate.isBefore(periodEnd)) {
            throw new InvalidTaxPeriodException("Due date (" + dueDate + ") must not precede period end (" + periodEnd + ").");
        }
    }

    public boolean overlapsWith(TaxObligation other) {
        if (other == null || this.taxpayer == null || other.taxpayer == null
                || this.taxType == null || other.taxType == null) {
            return false;
        }
        boolean sameTaxpayer = this.taxpayer.getTin().equalsIgnoreCase(other.taxpayer.getTin());
        boolean sameTaxType = this.taxType.getTaxCode().equalsIgnoreCase(other.taxType.getTaxCode());
        if (!sameTaxpayer || !sameTaxType) {
            return false;
        }
        return !this.periodStart.isAfter(other.periodEnd) && !other.periodStart.isAfter(this.periodEnd);
    }

    @Override
    public String getId() {
        return obligationId;
    }

    @Override
    public String getDisplayName() {
        String tin = taxpayer != null ? taxpayer.getTin() : "N/A";
        String code = taxType != null ? taxType.getTaxCode() : "N/A";
        return obligationId + " [" + tin + " - " + code + " (" + periodStart + " to " + periodEnd + ")]";
    }

    @Override
    public boolean isActive() {
        return taxpayer != null && taxpayer.isActive() && taxType != null && taxType.isActive();
    }

    @Override
    public void validate() throws ValidationException {
        if (obligationId == null || obligationId.length() < 4 || obligationId.length() > 30) {
            throw new ValidationException("Obligation ID must be between 4 and 30 characters.");
        }
        if (taxpayer == null) {
            throw new ValidationException("Tax obligation must reference an existing registered taxpayer.");
        }
        if (!taxpayer.isActive()) {
            throw new ValidationException("Tax obligation cannot be assigned to an inactive/suspended taxpayer.");
        }
        if (taxType == null) {
            throw new ValidationException("Tax obligation must reference an existing tax type.");
        }
        if (!taxType.isActive()) {
            throw new ValidationException("Tax obligation cannot use an inactive tax type.");
        }
        try {
            validatePeriod();
        } catch (InvalidTaxPeriodException e) {
            throw new ValidationException(e.getMessage());
        }
    }

    @Override
    public void printDetails() {
        System.out.println("=== TAX OBLIGATION DETAILS ===");
        System.out.println("Obligation ID : " + obligationId);
        System.out.println("Taxpayer      : " + (taxpayer != null ? taxpayer.getDisplayName() : "None"));
        System.out.println("Tax Type      : " + (taxType != null ? taxType.getDisplayName() : "None"));
        System.out.println("Period Start  : " + periodStart);
        System.out.println("Period End    : " + periodEnd);
        System.out.println("Due Date      : " + dueDate);
    }

    @Override
    public String getSummary() {
        return "[Obligation] " + getDisplayName() + " | Due: " + dueDate;
    }

    public String getObligationId() { return obligationId; }
    public void setObligationId(String obligationId) { this.obligationId = obligationId != null ? obligationId.trim() : null; }

    public RegisteredTaxpayer getTaxpayer() { return taxpayer; }
    public void setTaxpayer(RegisteredTaxpayer taxpayer) { this.taxpayer = taxpayer; }

    public TaxType getTaxType() { return taxType; }
    public void setTaxType(TaxType taxType) { this.taxType = taxType; }

    public LocalDate getPeriodStart() { return periodStart; }
    public void setPeriodStart(LocalDate periodStart) { this.periodStart = periodStart; }

    public LocalDate getPeriodEnd() { return periodEnd; }
    public void setPeriodEnd(LocalDate periodEnd) { this.periodEnd = periodEnd; }

    public LocalDate getDueDate() { return dueDate; }
    public void setDueDate(LocalDate dueDate) { this.dueDate = dueDate; }
}