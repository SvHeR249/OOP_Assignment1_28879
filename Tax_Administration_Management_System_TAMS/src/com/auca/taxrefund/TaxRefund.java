package com.auca.taxrefund;

import com.auca.abstracts.RegisteredTaxpayer;
import com.auca.exceptions.InvalidStatusTransitionException;
import com.auca.exceptions.ValidationException;
import com.auca.interfaces.Identifiable;
import com.auca.interfaces.Validatable;
import com.auca.taxassessment.TaxAssessment;
import java.math.BigDecimal;
import java.time.LocalDate;

public class TaxRefund implements Identifiable, Validatable {
    private static final BigDecimal MAX_MONEY = new BigDecimal("999999999999.99");

    private String refundId;
    private RegisteredTaxpayer taxpayer;
    private TaxAssessment assessment;
    private LocalDate requestDate;
    private BigDecimal refundAmount;
    private String status;

    public TaxRefund(String refundId, RegisteredTaxpayer taxpayer, TaxAssessment assessment,
                     LocalDate requestDate, BigDecimal refundAmount, String status) {
        this.refundId = refundId != null ? refundId.trim() : null;
        this.taxpayer = taxpayer;
        this.assessment = assessment;
        this.requestDate = requestDate;
        this.refundAmount = refundAmount;
        this.status = status != null ? status.trim().toUpperCase() : "REQUESTED";
    }

    public void transitionStatus(String newStatus) throws InvalidStatusTransitionException {
        if (newStatus == null) {
            throw new InvalidStatusTransitionException("Target refund status cannot be null.");
        }
        String target = newStatus.trim().toUpperCase();
        if ("DISBURSED".equals(this.status) || "REJECTED".equals(this.status)) {
            throw new InvalidStatusTransitionException("Cannot transition a " + this.status + " refund.");
        }
        if ("APPROVED".equals(this.status) && !("DISBURSED".equals(target) || "REJECTED".equals(target))) {
            throw new InvalidStatusTransitionException("An APPROVED refund can only move to DISBURSED or REJECTED.");
        }
        if (!(target.equals("REQUESTED") || target.equals("APPROVED")
                || target.equals("DISBURSED") || target.equals("REJECTED"))) {
            throw new InvalidStatusTransitionException("Invalid refund status: " + target);
        }
        this.status = target;
    }

    @Override
    public String getId() {
        return refundId;
    }

    @Override
    public String getDisplayName() {
        String tin = taxpayer != null ? taxpayer.getTin() : "N/A";
        return refundId + " [TIN: " + tin + " | Refund: " + refundAmount + " | " + status + "]";
    }

    @Override
    public boolean isActive() {
        return "REQUESTED".equalsIgnoreCase(status) || "APPROVED".equalsIgnoreCase(status);
    }

    @Override
    public void validate() throws ValidationException {
        if (refundId == null || refundId.length() < 4 || refundId.length() > 30) {
            throw new ValidationException("Refund ID must be between 4 and 30 characters.");
        }
        if (taxpayer == null || !taxpayer.isActive()) {
            throw new ValidationException("Refund must belong to an active registered taxpayer.");
        }
        if (assessment == null || !assessment.isActive()) {
            throw new ValidationException("Refund must reference an active tax assessment.");
        }
        // Ensure the assessment belongs to the same taxpayer
        if (assessment.getDeclaration() != null
                && assessment.getDeclaration().getObligation() != null
                && assessment.getDeclaration().getObligation().getTaxpayer() != null) {
            String assessmentTin = assessment.getDeclaration().getObligation().getTaxpayer().getTin();
            if (!taxpayer.getTin().equalsIgnoreCase(assessmentTin)) {
                throw new ValidationException("Refund taxpayer TIN does not match the assessment owner's TIN.");
            }
        }
        if (requestDate == null || requestDate.isAfter(LocalDate.now())) {
            throw new ValidationException("Refund request date cannot be null or in the future.");
        }
        if (assessment.getAssessmentDate() != null && requestDate.isBefore(assessment.getAssessmentDate())) {
            throw new ValidationException("Refund request date cannot precede the assessment date.");
        }
        if (refundAmount == null || refundAmount.compareTo(BigDecimal.ZERO) <= 0
                || refundAmount.compareTo(MAX_MONEY) > 0
                || refundAmount.stripTrailingZeros().scale() > 2) {
            throw new ValidationException("Refund amount must be greater than 0.00 and at most 999999999999.99 with up to 2 decimals.");
        }
        if (status == null || !(status.equals("REQUESTED") || status.equals("APPROVED")
                || status.equals("DISBURSED") || status.equals("REJECTED"))) {
            throw new ValidationException("Refund status must be REQUESTED, APPROVED, DISBURSED, or REJECTED.");
        }
    }

    @Override
    public void printDetails() {
        System.out.println("=== TAX REFUND DETAILS ===");
        System.out.println("Refund ID     : " + refundId);
        System.out.println("Taxpayer      : " + (taxpayer != null ? taxpayer.getDisplayName() : "None"));
        System.out.println("Assessment    : " + (assessment != null ? assessment.getDisplayName() : "None"));
        System.out.println("Request Date  : " + requestDate);
        System.out.println("Refund Amount : " + refundAmount);
        System.out.println("Status        : " + status);
    }

    @Override
    public String getSummary() {
        return "[Refund] " + refundId + " | Amount: " + refundAmount + " | Status: " + status;
    }

    public String getRefundId() { return refundId; }
    public void setRefundId(String refundId) { this.refundId = refundId != null ? refundId.trim() : null; }

    public RegisteredTaxpayer getTaxpayer() { return taxpayer; }
    public void setTaxpayer(RegisteredTaxpayer taxpayer) { this.taxpayer = taxpayer; }

    public TaxAssessment getAssessment() { return assessment; }
    public void setAssessment(TaxAssessment assessment) { this.assessment = assessment; }

    public LocalDate getRequestDate() { return requestDate; }
    public void setRequestDate(LocalDate requestDate) { this.requestDate = requestDate; }

    public BigDecimal getRefundAmount() { return refundAmount; }
    public void setRefundAmount(BigDecimal refundAmount) { this.refundAmount = refundAmount; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status != null ? status.trim().toUpperCase() : null; }
}