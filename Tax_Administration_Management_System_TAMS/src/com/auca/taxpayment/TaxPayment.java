package com.auca.taxpayment;

import com.auca.exceptions.InvalidStatusTransitionException;
import com.auca.exceptions.ValidationException;
import com.auca.interfaces.Identifiable;
import com.auca.interfaces.Validatable;
import com.auca.taxassessment.TaxAssessment;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;

public class TaxPayment implements Identifiable, Validatable {
    private static final BigDecimal MAX_MONEY = new BigDecimal("999999999999.99");

    private String paymentId;
    private TaxAssessment assessment;
    private LocalDate paymentDate;
    private BigDecimal amountPaid;
    private String paymentMethod;
    private String status;

    public TaxPayment(String paymentId, TaxAssessment assessment, LocalDate paymentDate,
                      BigDecimal amountPaid, String paymentMethod, String status) {
        this.paymentId = paymentId != null ? paymentId.trim() : null;
        this.assessment = assessment;
        this.paymentDate = paymentDate;
        this.amountPaid = amountPaid;
        this.paymentMethod = paymentMethod != null ? paymentMethod.trim().toUpperCase() : null;
        this.status = status != null ? status.trim().toUpperCase() : "COMPLETED";
    }

    public BigDecimal calculateRemainingBalance(BigDecimal totalPaidSoFar) {
        if (assessment == null || assessment.getAssessedTax() == null) {
            return BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);
        }
        BigDecimal paid = totalPaidSoFar != null ? totalPaidSoFar : BigDecimal.ZERO;
        BigDecimal remaining = assessment.getAssessedTax().subtract(paid);
        return remaining.compareTo(BigDecimal.ZERO) > 0
                ? remaining.setScale(2, RoundingMode.HALF_UP)
                : BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);
    }

    public BigDecimal calculateOverpayment(BigDecimal totalPaidSoFar) {
        if (assessment == null || assessment.getAssessedTax() == null || totalPaidSoFar == null) {
            return BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);
        }
        BigDecimal excess = totalPaidSoFar.subtract(assessment.getAssessedTax());
        return excess.compareTo(BigDecimal.ZERO) > 0
                ? excess.setScale(2, RoundingMode.HALF_UP)
                : BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);
    }

    public void transitionStatus(String newStatus) throws InvalidStatusTransitionException {
        if (newStatus == null) {
            throw new InvalidStatusTransitionException("Target payment status cannot be null.");
        }
        String target = newStatus.trim().toUpperCase();
        if ("REVERSED".equals(this.status) || "FAILED".equals(this.status)) {
            throw new InvalidStatusTransitionException("Cannot transition a " + this.status + " payment.");
        }
        if (!(target.equals("COMPLETED") || target.equals("PENDING")
                || target.equals("FAILED") || target.equals("REVERSED"))) {
            throw new InvalidStatusTransitionException("Invalid payment status: " + target);
        }
        this.status = target;
    }


    @Override
    public String getId() {
        return paymentId;
    }

    @Override
    public String getDisplayName() {
        String assId = assessment != null ? assessment.getAssessmentId() : "N/A";
        return paymentId + " [Assessment: " + assId + " | Paid: " + amountPaid + " via " + paymentMethod + "]";
    }

    @Override
    public boolean isActive() {
        return "COMPLETED".equalsIgnoreCase(status) || "PENDING".equalsIgnoreCase(status);
    }

    @Override
    public void validate() throws ValidationException {
        if (paymentId == null || paymentId.length() < 4 || paymentId.length() > 30) {
            throw new ValidationException("Payment ID must be between 4 and 30 characters.");
        }
        if (assessment == null) {
            throw new ValidationException("Payment must reference an existing tax assessment.");
        }
        if (!assessment.isActive()) {
            throw new ValidationException("Cannot record a payment against a CANCELLED assessment.");
        }
        if (paymentDate == null || paymentDate.isAfter(LocalDate.now())) {
            throw new ValidationException("Payment date cannot be null or in the future.");
        }
        if (assessment.getAssessmentDate() != null && paymentDate.isBefore(assessment.getAssessmentDate())) {
            throw new ValidationException("Payment date cannot precede the assessment date.");
        }
        if (amountPaid == null || amountPaid.compareTo(BigDecimal.ZERO) <= 0
                || amountPaid.compareTo(MAX_MONEY) > 0
                || amountPaid.stripTrailingZeros().scale() > 2) {
            throw new ValidationException("Amount paid must be greater than 0.00 and at most 999999999999.99 with up to 2 decimals.");
        }
        if (paymentMethod == null || !(paymentMethod.equals("BANK_TRANSFER") || paymentMethod.equals("MOBILE_MONEY")
                || paymentMethod.equals("CARD") || paymentMethod.equals("CASH"))) {
            throw new ValidationException("Payment method must be BANK_TRANSFER, MOBILE_MONEY, CARD, or CASH.");
        }
        if (status == null || !(status.equals("COMPLETED") || status.equals("PENDING")
                || status.equals("FAILED") || status.equals("REVERSED"))) {
            throw new ValidationException("Payment status must be COMPLETED, PENDING, FAILED, or REVERSED.");
        }
    }

    @Override
    public void printDetails() {
        System.out.println("=== TAX PAYMENT DETAILS ===");
        System.out.println("Payment ID    : " + paymentId);
        System.out.println("Assessment    : " + (assessment != null ? assessment.getDisplayName() : "None"));
        System.out.println("Payment Date  : " + paymentDate);
        System.out.println("Amount Paid   : " + amountPaid);
        System.out.println("Method        : " + paymentMethod);
        System.out.println("Status        : " + status);
    }

    @Override
    public String getSummary() {
        return "[Payment] " + paymentId + " | Amount: " + amountPaid + " (" + paymentMethod + ") | Status: " + status;
    }


    public String getPaymentId() { return paymentId; }
    public void setPaymentId(String paymentId) { this.paymentId = paymentId != null ? paymentId.trim() : null; }

    public TaxAssessment getAssessment() { return assessment; }
    public void setAssessment(TaxAssessment assessment) { this.assessment = assessment; }

    public LocalDate getPaymentDate() { return paymentDate; }
    public void setPaymentDate(LocalDate paymentDate) { this.paymentDate = paymentDate; }

    public BigDecimal getAmountPaid() { return amountPaid; }
    public void setAmountPaid(BigDecimal amountPaid) { this.amountPaid = amountPaid; }

    public String getPaymentMethod() { return paymentMethod; }
    public void setPaymentMethod(String paymentMethod) {
        this.paymentMethod = paymentMethod != null ? paymentMethod.trim().toUpperCase() : null;
    }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status != null ? status.trim().toUpperCase() : null; }
}