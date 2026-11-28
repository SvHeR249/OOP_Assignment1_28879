package com.auca.corporatetaxpayer;

import com.auca.abstracts.RegisteredTaxpayer;
import com.auca.exceptions.ValidationException;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;

public class CorporateTaxpayer extends RegisteredTaxpayer {
    private static final BigDecimal MAX_MONEY = new BigDecimal("999999999999.99");

    private String companyName;
    private String registrationNumber;
    private String businessSector;
    private LocalDate incorporationDate;
    private BigDecimal annualTurnover;
    private boolean vatRegistered;

    public CorporateTaxpayer(String partyId, String firstName, String lastName,
                             String email, String phoneNumber, LocalDate dateOfBirth,
                             String tin, LocalDate registrationDate, String taxpayerStatus,
                             String district, String sector, String taxOffice,
                             String companyName, String registrationNumber, String businessSector,
                             LocalDate incorporationDate, BigDecimal annualTurnover, boolean vatRegistered) {
        super(partyId, firstName, lastName, email, phoneNumber, dateOfBirth,
                tin, registrationDate, taxpayerStatus, district, sector, taxOffice);
        this.companyName = companyName != null ? companyName.trim() : null;
        this.registrationNumber = registrationNumber != null ? registrationNumber.trim().toUpperCase() : null;
        this.businessSector = businessSector != null ? businessSector.trim() : null;
        this.incorporationDate = incorporationDate;
        this.annualTurnover = annualTurnover != null ? annualTurnover : BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);
        this.vatRegistered = vatRegistered;
    }

    public CorporateTaxpayer(String partyId, String firstName, String lastName,
                             String email, String phoneNumber, LocalDate dateOfBirth,
                             String tin, LocalDate registrationDate, String taxpayerStatus,
                             String district, String sector, String taxOffice,
                             String companyName, String registrationNumber, String businessSector,
                             LocalDate incorporationDate) {
        this(partyId, firstName, lastName, email, phoneNumber, dateOfBirth,
                tin, registrationDate, taxpayerStatus, district, sector, taxOffice,
                companyName, registrationNumber, businessSector, incorporationDate,
                BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP), false);
    }

    @Override
    public String getDisplayName() {
        return companyName + " (TIN: " + getTin() + ")";
    }

    @Override
    public String getPartyRole() {
        return "";
    }

    @Override
    public void validate() throws ValidationException {
        super.validate();
        if (companyName == null || companyName.length() < 2 || companyName.length() > 100) {
            throw new ValidationException("Company name must be between 2 and 100 characters.");
        }
        if (registrationNumber == null || !registrationNumber.matches("^[A-Z0-9-]{4,25}$")) {
            throw new ValidationException("Company registration number must be 4-25 uppercase letters, digits, or hyphens.");
        }
        if (businessSector == null || businessSector.length() < 2 || businessSector.length() > 60) {
            throw new ValidationException("Business sector must be between 2 and 60 characters.");
        }
        if (incorporationDate == null || incorporationDate.isAfter(LocalDate.now())) {
            throw new ValidationException("Incorporation date cannot be null or in the future.");
        }
        if (getRegistrationDate() != null && getRegistrationDate().isBefore(incorporationDate)) {
            throw new ValidationException("Tax registration date cannot precede the company's incorporation date.");
        }
        if (annualTurnover == null || annualTurnover.compareTo(BigDecimal.ZERO) < 0
                || annualTurnover.compareTo(MAX_MONEY) > 0
                || annualTurnover.stripTrailingZeros().scale() > 2) {
            throw new ValidationException("Annual turnover must be between 0.00 and 999999999999.99 with at most 2 decimals.");
        }
    }

    @Override
    public void printDetails() {
        System.out.println("=== CORPORATE TAXPAYER DETAILS ===");
        System.out.println("Party ID      : " + getId());
        System.out.println("TIN           : " + getTin());
        System.out.println("Company Name  : " + companyName);
        System.out.println("Reg. Number   : " + registrationNumber);
        System.out.println("Sector        : " + businessSector);
        System.out.println("Incorporated  : " + incorporationDate);
        System.out.println("Turnover      : " + annualTurnover);
        System.out.println("VAT Registered: " + (vatRegistered ? "YES" : "NO"));
        System.out.println("Legal Rep     : " + getFullName() + " (" + getEmail() + " | " + getPhoneNumber() + ")");
        System.out.println("Location      : " + getDistrict() + " / " + getSector() + " (Office: " + getTaxOffice() + ")");
        System.out.println("Status        : " + getTaxpayerStatus());
    }

    @Override
    public String getSummary() {
        return "[Corporate] TIN: " + getTin() + " | " + companyName + " (" + businessSector + ") | Status: " + getTaxpayerStatus();
    }

    public String getCompanyName() { return companyName; }
    public void setCompanyName(String companyName) { this.companyName = companyName != null ? companyName.trim() : null; }

    public String getRegistrationNumber() { return registrationNumber; }
    public void setRegistrationNumber(String registrationNumber) {
        this.registrationNumber = registrationNumber != null ? registrationNumber.trim().toUpperCase() : null;
    }

    public String getBusinessSector() { return businessSector; }
    public void setBusinessSector(String businessSector) { this.businessSector = businessSector != null ? businessSector.trim() : null; }

    public LocalDate getIncorporationDate() { return incorporationDate; }
    public void setIncorporationDate(LocalDate incorporationDate) { this.incorporationDate = incorporationDate; }

    public BigDecimal getAnnualTurnover() { return annualTurnover; }

    @Override
    public String getTaxpayerCategory() {
        return "";
    }

    public void setAnnualTurnover(BigDecimal annualTurnover) { this.annualTurnover = annualTurnover; }

    public boolean isVatRegistered() { return vatRegistered; }
    public void setVatRegistered(boolean vatRegistered) { this.vatRegistered = vatRegistered; }


}