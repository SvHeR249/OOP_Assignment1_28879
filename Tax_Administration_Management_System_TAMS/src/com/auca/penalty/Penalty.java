package com.auca.penalty;

import com.auca.exceptions.InvalidStatusTransitionException;
import com.auca.exceptions.InvalidTaxCalculationException;
import com.auca.exceptions.ValidationException;
import com.auca.interfaces.Identifiable;
import com.auca.interfaces.Validatable;
import com.auca.taxassessment.TaxAssessment;
import java.math.BigDecimal;
import java.math.RoundingMode;

public class Penalty implements Identifiable, Validatable {
    private static final BigDecimal MAX_MONEY = new BigDecimal("999999999999.99");
    private static final BigDecimal TOLERANCE = new BigDecimal("0.01");

    private String penaltyId;
    private TaxAssessment assessment;
    private String penaltyType;
    private BigDecimal penaltyRate;
    private BigDecimal penaltyAmount;
    private String status;

    public Penalty(String penaltyId, TaxAssessment assessment, String penaltyType,
                   BigDecimal penaltyRate, BigDecimal penaltyAmount, String status) {
        this.penaltyId = penaltyId != null ? penaltyId.trim() : null;
        this.assessment = assessment;
        this.penaltyType = penaltyType != null ? penaltyType.trim().toUpperCase() : null;
        this.penaltyRate = penaltyRate;
        this.penaltyAmount = penaltyAmount;
        this.status = status != null ? status.trim().toUpperCase() : "IMPOSED";
    }

    public BigDecimal calculateExpectedPenalty() {
        if (assessment == null || assessment.getAssessedTax() == null || penaltyRate == null) {
            return BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);
        }
        return assessment.getAssessedTax()
                .multiply(penaltyRate)
                .divide(new BigDecimal("100"), 2, RoundingMode.HALF_UP);
    }

    public void validatePenaltyCalculation() throws InvalidTaxCalculationException {
        if (penaltyAmount == null || penaltyRate == null) {
            throw new InvalidTaxCalculationException("Penalty rate and penalty amount cannot be null.");
        }
        BigDecimal expected = calculateExpectedPenalty();
        BigDecimal difference = penaltyAmount.subtract(expected).abs();
        if (difference.compareTo(TOLERANCE) > 0) {
            throw new InvalidTaxCalculationException(
                    "Penalty amount (" + penaltyAmount + ") does not match expected penalty (" + expected + ") within 0.01.");
        }
    }

    public void transitionStatus(String newStatus) throws InvalidStatusTransitionException {
        if (newStatus == null) {
            throw new InvalidStatusTransitionException("Target penalty status cannot be null.");
        }
        String target = newStatus.trim().toUpperCase();
        if ("PAID".equals(this.status) || "CANCELLED".equals(this.status)) {
            throw new InvalidStatusTransitionException("Cannot transition a " + this.status + " penalty.");
        }
        if (!(target.equals("IMPOSED") || target.equals("PAID")
                || target.equals("WAIVED") || target.equals("CANCELLED"))) {
            throw new InvalidStatusTransitionException("Invalid penalty status: " + target);
        }
        this.status = target;
    }

    @Override
    public String getId() {
        return penaltyId;
    }

    @Override
    public String getDisplayName() {
        String assId = assessment != null ? assessment.getAssessmentId() : "N/A";
        return penaltyId + " [" + penaltyType + " on " + assId + " | " + penaltyAmount + "]";
    }

    @Override
    public boolean isActive() {
        return "IMPOSED".equalsIgnoreCase(status);
    }

    @Override
    public void validate() throws ValidationException {
        if (penaltyId == null || penaltyId.length() < 4 || penaltyId.length() > 30) {
            throw new ValidationException("Penalty ID must be between 4 and 30 characters.");
        }
        if (assessment == null) {
            throw new ValidationException("Penalty must reference an existing tax assessment.");
        }
        if (!assessment.isActive()) {
            throw new ValidationException("Cannot impose a penalty on a CANCELLED assessment.");
        }
        if (penaltyType == null || !(penaltyType.equals("LATE_FILING") || penaltyType.equals("LATE_PAYMENT")
                || penaltyType.equals("UNDER_DECLARATION") || penaltyType.equals("NON_COMPLIANCE"))) {
            throw new ValidationException("Penalty type must be LATE_FILING, LATE_PAYMENT, UNDER_DECLARATION, or NON_COMPLIANCE.");
        }
        if (penaltyRate == null || penaltyRate.compareTo(BigDecimal.ZERO) < 0
                || penaltyRate.compareTo(new BigDecimal("100")) > 0
                || penaltyRate.stripTrailingZeros().scale() > 2) {
            throw new ValidationException("Penalty rate must be between 0 and 100 inclusive with at most 2 decimals.");
        }
        if (penaltyAmount == null || penaltyAmount.compareTo(BigDecimal.ZERO) < 0
                || penaltyAmount.compareTo(MAX_MONEY) > 0
                || penaltyAmount.stripTrailingZeros().scale() > 2) {
            throw new ValidationException("Penalty amount must be between 0.00 and 999999999999.99 with at most 2 decimals.");
        }
        if (status == null || !(status.equals("IMPOSED") || status.equals("PAID")
                || status.equals("WAIVED") || status.equals("CANCELLED"))) {
            throw new ValidationException("Penalty status must be IMPOSED, PAID, WAIVED, or CANCELLED.");
        }
        try {
            validatePenaltyCalculation();
        } catch (InvalidTaxCalculationException e) {
            throw new ValidationException(e.getMessage());
        }
    }

    @Override
    public void printDetails() {
        System.out.println("=== TAX PENALTY DETAILS ===");
        System.out.println("Penalty ID    : " + penaltyId);
        System.out.println("Assessment    : " + (assessment != null ? assessment.getDisplayName() : "None"));
        System.out.println("Penalty Type  : " + penaltyType);
        System.out.println("Penalty Rate  : " + penaltyRate + "%");
        System.out.println("Penalty Amount: " + penaltyAmount);
        System.out.println("Status        : " + status);
    }

    @Override
    public String getSummary() {
        return "[Penalty] " + penaltyId + " | " + penaltyType + " (" + penaltyRate + "%) = " + penaltyAmount + " | Status: " + status;
    }

    public String getPenaltyId() { return penaltyId; }
    public void setPenaltyId(String penaltyId) { this.penaltyId = penaltyId != null ? penaltyId.trim() : null; }

    public TaxAssessment getAssessment() { return assessment; }
    public void setAssessment(TaxAssessment assessment) { this.assessment = assessment; }

    public String getPenaltyType() { return penaltyType; }
    public void setPenaltyType(String penaltyType) {
        this.penaltyType = penaltyType != null ? penaltyType.trim().toUpperCase() : null;
    }

    public BigDecimal getPenaltyRate() { return penaltyRate; }
    public void setPenaltyRate(BigDecimal penaltyRate) { this.penaltyRate = penaltyRate; }

    public BigDecimal getPenaltyAmount() { return penaltyAmount; }
    public void setPenaltyAmount(BigDecimal penaltyAmount) { this.penaltyAmount = penaltyAmount; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status != null ? status.trim().toUpperCase() : null; }
}