package com.auca.taxclearance;

import com.auca.abstracts.RegisteredTaxpayer;
import com.auca.exceptions.InvalidStatusTransitionException;
import com.auca.exceptions.ValidationException;
import com.auca.interfaces.Identifiable;
import com.auca.interfaces.Validatable;
import com.auca.revenueofficer.RevenueOfficer;
import java.time.LocalDate;

public class TaxClearance implements Identifiable, Validatable {
    private String clearanceId;
    private RegisteredTaxpayer taxpayer;
    private RevenueOfficer issuedBy;
    private LocalDate issueDate;
    private LocalDate expiryDate;
    private String status;

    public TaxClearance(String clearanceId, RegisteredTaxpayer taxpayer, RevenueOfficer issuedBy,
                        LocalDate issueDate, LocalDate expiryDate, String status) {
        this.clearanceId = clearanceId != null ? clearanceId.trim() : null;
        this.taxpayer = taxpayer;
        this.issuedBy = issuedBy;
        this.issueDate = issueDate;
        this.expiryDate = expiryDate;
        this.status = status != null ? status.trim().toUpperCase() : "VALID";
    }

    public boolean isCurrentlyValid() {
        return "VALID".equalsIgnoreCase(status)
                && expiryDate != null
                && !LocalDate.now().isAfter(expiryDate)
                && taxpayer != null
                && taxpayer.isActive();
    }

    public void transitionStatus(String newStatus) throws InvalidStatusTransitionException {
        if (newStatus == null) {
            throw new InvalidStatusTransitionException("Target clearance status cannot be null.");
        }
        String target = newStatus.trim().toUpperCase();
        if ("REVOKED".equals(this.status)) {
            throw new InvalidStatusTransitionException("Cannot transition a REVOKED tax clearance certificate.");
        }
        if (!(target.equals("VALID") || target.equals("EXPIRED") || target.equals("REVOKED"))) {
            throw new InvalidStatusTransitionException("Invalid clearance status: " + target);
        }
        this.status = target;
    }

    @Override
    public String getId() {
        return clearanceId;
    }

    @Override
    public String getDisplayName() {
        String tin = taxpayer != null ? taxpayer.getTin() : "N/A";
        return clearanceId + " [TIN: " + tin + " | Expires: " + expiryDate + " | " + status + "]";
    }

    @Override
    public boolean isActive() {
        return isCurrentlyValid();
    }

    @Override
    public void validate() throws ValidationException {
        if (clearanceId == null || clearanceId.length() < 4 || clearanceId.length() > 30) {
            throw new ValidationException("Clearance ID must be between 4 and 30 characters.");
        }
        if (taxpayer == null || !taxpayer.isActive()) {
            throw new ValidationException("Tax clearance can only be issued to an active registered taxpayer.");
        }
        if (issuedBy == null || !issuedBy.isActive()) {
            throw new ValidationException("Tax clearance must be issued by an active revenue officer.");
        }
        if (issueDate == null || issueDate.isAfter(LocalDate.now())) {
            throw new ValidationException("Issue date cannot be null or in the future.");
        }
        if (expiryDate == null || !expiryDate.isAfter(issueDate)) {
            throw new ValidationException("Expiry date must be strictly after the issue date.");
        }
        if (status == null || !(status.equals("VALID") || status.equals("EXPIRED") || status.equals("REVOKED"))) {
            throw new ValidationException("Clearance status must be VALID, EXPIRED, or REVOKED.");
        }
    }

    @Override
    public void printDetails() {
        System.out.println("=== TAX CLEARANCE CERTIFICATE ===");
        System.out.println("Clearance ID  : " + clearanceId);
        System.out.println("Taxpayer      : " + (taxpayer != null ? taxpayer.getDisplayName() : "None"));
        System.out.println("Issued By     : " + (issuedBy != null ? issuedBy.getDisplayName() : "None"));
        System.out.println("Issue Date    : " + issueDate);
        System.out.println("Expiry Date   : " + expiryDate);
        System.out.println("Status        : " + status + (isCurrentlyValid() ? " (ACTIVE)" : " (INACTIVE)"));
    }

    @Override
    public String getSummary() {
        return "[Clearance] " + clearanceId + " | TIN: " + (taxpayer != null ? taxpayer.getTin() : "N/A")
                + " | Valid Until: " + expiryDate + " | Status: " + status;
    }

    public String getClearanceId() { return clearanceId; }
    public void setClearanceId(String clearanceId) { this.clearanceId = clearanceId != null ? clearanceId.trim() : null; }

    public RegisteredTaxpayer getTaxpayer() { return taxpayer; }
    public void setTaxpayer(RegisteredTaxpayer taxpayer) { this.taxpayer = taxpayer; }

    public RevenueOfficer getIssuedBy() { return issuedBy; }
    public void setIssuedBy(RevenueOfficer issuedBy) { this.issuedBy = issuedBy; }

    public LocalDate getIssueDate() { return issueDate; }
    public void setIssueDate(LocalDate issueDate) { this.issueDate = issueDate; }

    public LocalDate getExpiryDate() { return expiryDate; }
    public void setExpiryDate(LocalDate expiryDate) { this.expiryDate = expiryDate; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status != null ? status.trim().toUpperCase() : null; }
}