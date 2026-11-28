package com.auca.abstracts;

import com.auca.exceptions.ValidationException;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Locale;

public abstract class RegisteredTaxpayer extends TaxParty {
    private String tin;
    private LocalDate registrationDate;
    private String taxpayerStatus;
    private String district;
    private String sector;
    private String taxOffice;

    protected RegisteredTaxpayer(String partyId, String firstName, String lastName, String email, String phoneNumber, LocalDate dateOfBirth, String tin, LocalDate registrationDate, String taxpayerStatus, String district, String sector, String taxOffice) {
        super(partyId, firstName, lastName, email, phoneNumber, dateOfBirth);
        this.tin = tin != null ? tin.trim() : null;
        this.registrationDate = registrationDate;
        this.taxpayerStatus = taxpayerStatus != null ? taxpayerStatus.trim().toUpperCase() : null;
        this.district = district != null ? district.trim() : null;
        this.sector = sector != null ? sector.trim() : null;
        this.taxOffice = taxOffice != null ? taxOffice.trim() : null;
    }

    @Override
    public boolean isActive() {
        return "ACTIVE".equalsIgnoreCase(taxpayerStatus);
    }

    public abstract BigDecimal getAnnualTurnover();
    public abstract String getTaxpayerCategory();

    protected void validateTaxpayerFields() throws ValidationException {
        validateBaseFields();
        if (tin == null || !tin.matches("^\\d{9}$")){
            throw new ValidationException("TIN must be exactly 9 digits");
        }
        if (registrationDate == null || !registrationDate.isAfter(LocalDate.now())) {
            throw new ValidationException("Registration Date cannot be null or in the future");
        }
        if (!getDateOfBirth().isBefore(registrationDate)) {
            throw new ValidationException("Date of Birth must precede registration date");
        }
        if (taxpayerStatus == null || !(taxpayerStatus.equalsIgnoreCase("ACTIVE") || taxpayerStatus.equalsIgnoreCase("INACTIVE") || taxpayerStatus.equalsIgnoreCase("SUSPENDED"))) {
            throw new ValidationException("Taxpayer Status must be ACTIVE or INACTIVE or SUSPENDED");
        }
        if (district == null || district.length() < 2 || district.length() > 60) {
            throw new ValidationException("District must be between 2 and 60 characters");
        }
        if (sector == null || sector.length() < 2 || sector.length() > 60) {
            throw new ValidationException("Sector must be between 2 and 60 characters");
        }
        if (taxOffice == null || taxOffice.length() < 2 || taxOffice.length() > 60) {
            throw new ValidationException("TaxOffice must be between 2 and 60 characters");
        }

    }

    @Override
    public void validate() throws ValidationException {
        validateTaxpayerFields();
    }

    @Override
    public void printDetails() {
        super.printDetails();
        System.out.println("TIN: " + tin);
        System.out.println("Registration Date: " + registrationDate);
        System.out.println("Status: " + taxpayerStatus);
        System.out.println("District: " + district);
        System.out.println("Sector: " + sector);
        System.out.println("Tax Office: " + taxOffice);
    }

    @Override
    public String getSummary() {
        return "[" + getTaxpayerCategory() + "] TIN: " + tin + " | " + getDisplayName() + " | Status: " + taxpayerStatus;
    }

    public String getTin() {
        return tin;
    }

    public void setTin(String tin) {
        this.tin = tin;
    }

    public LocalDate getRegistrationDate() {
        return registrationDate;
    }

    public void setRegistrationDate(LocalDate registrationDate) {
        this.registrationDate = registrationDate;
    }

    public String getTaxpayerStatus() {
        return taxpayerStatus;
    }

    public void setTaxpayerStatus(String taxpayerStatus) {
        this.taxpayerStatus = taxpayerStatus;
    }

    public String getDistrict() {
        return district;
    }

    public void setDistrict(String district) {
        this.district = district;
    }

    public String getSector() {
        return sector;
    }

    public void setSector(String sector) {
        this.sector = sector;
    }

    public String getTaxOffice() {
        return taxOffice;
    }

    public void setTaxOffice(String taxOffice) {
        this.taxOffice = taxOffice;
    }
}


