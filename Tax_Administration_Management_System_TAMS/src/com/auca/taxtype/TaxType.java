package com.auca.taxtype;

import com.auca.exceptions.ValidationException;
import com.auca.interfaces.Identifiable;
import com.auca.interfaces.Validatable;
import java.math.BigDecimal;
import java.math.RoundingMode;

public class TaxType implements Identifiable, Validatable {
    private String taxTypeId;
    private String taxCode;
    private String taxName;
    private BigDecimal rate;
    private String filingFrequency;
    private boolean active;

    public TaxType(String taxTypeId, String taxCode, String taxName,
                   BigDecimal rate, String filingFrequency, boolean active) {
        this.taxTypeId = taxTypeId != null ? taxTypeId.trim() : null;
        this.taxCode = taxCode != null ? taxCode.trim().toUpperCase() : null;
        this.taxName = taxName != null ? taxName.trim() : null;
        this.rate = rate;
        this.filingFrequency = filingFrequency != null ? filingFrequency.trim().toUpperCase() : null;
        this.active = active;
    }

    public BigDecimal calculateExpectedTax(BigDecimal taxableAmount) {
        if (taxableAmount == null || rate == null) {
            return BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);
        }
        return taxableAmount.multiply(rate)
                .divide(new BigDecimal("100"), 2, RoundingMode.HALF_UP);
    }

    @Override
    public String getId() {
        return taxTypeId;
    }

    @Override
    public String getDisplayName() {
        return taxName + " [" + taxCode + " @ " + rate + "%]";
    }

    @Override
    public boolean isActive() {
        return active;
    }

    @Override
    public void validate() throws ValidationException {
        if (taxTypeId == null || taxTypeId.length() < 4 || taxTypeId.length() > 30) {
            throw new ValidationException("Tax Type ID must be between 4 and 30 characters.");
        }
        if (taxCode == null || !taxCode.matches("^[A-Z0-9-]{2,20}$")) {
            throw new ValidationException("Tax code must be 2-20 uppercase letters, digits, or hyphens.");
        }
        if (taxName == null || taxName.length() < 2 || taxName.length() > 60) {
            throw new ValidationException("Tax name must be between 2 and 60 characters.");
        }
        if (rate == null || rate.compareTo(BigDecimal.ZERO) < 0
                || rate.compareTo(new BigDecimal("100")) > 0
                || rate.stripTrailingZeros().scale() > 2) {
            throw new ValidationException("Tax rate must be between 0 and 100 inclusive with at most 2 decimal places.");
        }
        if (filingFrequency == null ||
                !(filingFrequency.equals("MONTHLY") || filingFrequency.equals("QUARTERLY") || filingFrequency.equals("ANNUAL"))) {
            throw new ValidationException("Filing frequency must be MONTHLY, QUARTERLY, or ANNUAL.");
        }
    }

    @Override
    public void printDetails() {
        System.out.println("=== TAX TYPE DETAILS ===");
        System.out.println("Tax Type ID   : " + taxTypeId);
        System.out.println("Tax Code      : " + taxCode);
        System.out.println("Tax Name      : " + taxName);
        System.out.println("Rate (%)      : " + rate);
        System.out.println("Frequency     : " + filingFrequency);
        System.out.println("Active        : " + (active ? "YES" : "NO"));
    }

    @Override
    public String getSummary() {
        return "[TaxType] " + taxCode + " - " + taxName + " (" + rate + "%, " + filingFrequency + ") | Active: " + active;
    }


    public String getTaxTypeId() {
        return taxTypeId;
    }

    public void setTaxTypeId(String taxTypeId) {
        this.taxTypeId = taxTypeId;
    }

    public String getTaxCode() {
        return taxCode;
    }

    public void setTaxCode(String taxCode) {
        this.taxCode = taxCode;
    }

    public String getTaxName() {
        return taxName;
    }

    public void setTaxName(String taxName) {
        this.taxName = taxName;
    }

    public BigDecimal getRate() {
        return rate;
    }

    public void setRate(BigDecimal rate) {
        this.rate = rate;
    }

    public String getFilingFrequency() {
        return filingFrequency;
    }

    public void setFilingFrequency(String filingFrequency) {
        this.filingFrequency = filingFrequency;
    }

    public void setActive(boolean active) {
        this.active = active;
    }
}