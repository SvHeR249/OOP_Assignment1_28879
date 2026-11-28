package com.auca.individualtaxpayer;

import com.auca.abstracts.RegisteredTaxpayer;
import com.auca.exceptions.ValidationException;

import java.math.BigDecimal;
import java.time.LocalDate;

public class IndividualTaxpayer extends RegisteredTaxpayer {
    private static final BigDecimal MAX_MONEY = new BigDecimal("99999999999.99");

    private String nationalId;
    private String occupation;
    private String businessName;
    private LocalDate businessStartDate;
    private BigDecimal annualTurnover;
    private boolean resident;

    public IndividualTaxpayer(String partyId, String firstName, String lastName,
                              String email, String phoneNumber, LocalDate dateOfBirth,
                              String tin, LocalDate registrationDate, String taxpayerStatus,
                              String district, String sector, String taxOffice, String nationalId,
                              String occupation, String businessName, LocalDate businessStartDate,
                              BigDecimal annualTurnover, boolean resident) {
        super(partyId, firstName, lastName, email, phoneNumber, dateOfBirth, tin, registrationDate, taxpayerStatus, district, sector, taxOffice);
        this.nationalId = nationalId != null ? nationalId.trim() : null;
        this.occupation = occupation != null ? occupation.trim() : null;
        this.businessName = businessName != null ? businessName.trim() : null;
        this.businessStartDate = businessStartDate;
        this.annualTurnover = annualTurnover;
        this.resident = resident;
    }

    @Override
    public String getPartyRole() {
        return "INDIVIDUAL_TAXPAYER";
    }

    @Override
    public String getTaxpayerCategory() {
        return "individual";
    }

    @Override
    public String getDisplayName() {
        return getFullName() + " [TIN: " + getTin() + "]";
    }

    @Override
    public void validate() throws ValidationException {
        validateTaxpayerFields();
        if (nationalId == null || !nationalId.matches("^\\d{16}$")){
            throw new ValidationException("National ID must be exactly 16 digits");
        }
        if (occupation == null || occupation.length() < 2 || occupation.length() > 60) {
            throw new ValidationException("Occupation must be between 2 and 60 characters");
        }
        if (businessName == null || businessName.length() < 2 || businessName.length() > 60) {
            throw new ValidationException("Business Name must be between 2 and 60 characters");
        }
        if (businessStartDate == null || !businessStartDate.isBefore(businessStartDate)) {
            throw new ValidationException("Business Start Date must be precede Business Start Date");
        }
        if (annualTurnover == null || annualTurnover.compareTo(BigDecimal.ZERO) < 0 || annualTurnover.compareTo(MAX_MONEY) > 0 || annualTurnover.stripTrailingZeros().scale() > 2) {
            throw new ValidationException("Annual Turnover must be between 0.00 and 999999999.99");
        }
    }

    @Override
    public void printDetails() {
        System.out.println("=== INDIVIDUAL TAXPAYER DETAILS ===");
        super.printDetails();
        System.out.println("National ID: " + nationalId);
        System.out.println("Occupation: " + occupation);
        System.out.println("Business Name: " + businessName);
        System.out.println("Business Start Date: " + businessStartDate);
        System.out.println("Annual Turnover: " + annualTurnover);
        System.out.println("Resident Status: " + (resident ? "Yes" : "No"));
    }

    public String getNationalId() {
        return nationalId;
    }

    public void setNationalId(String nationalId) {
        this.nationalId = nationalId;
    }

    public String getOccupation() {
        return occupation;
    }

    public void setOccupation(String occupation) {
        this.occupation = occupation;
    }

    public String getBusinessName() {
        return businessName;
    }

    public void setBusinessName(String businessName) {
        this.businessName = businessName;
    }

    public LocalDate getBusinessStartDate() {
        return businessStartDate;
    }

    public void setBusinessStartDate(LocalDate businessStartDate) {
        this.businessStartDate = businessStartDate;
    }

    @Override
    public BigDecimal getAnnualTurnover() {
        return annualTurnover;
    }

    public void setAnnualTurnover(BigDecimal annualTurnover) {
        this.annualTurnover = annualTurnover;
    }

    public boolean isResident() {
        return resident;
    }

    public void setResident(boolean resident) {
        this.resident = resident;
    }
}
