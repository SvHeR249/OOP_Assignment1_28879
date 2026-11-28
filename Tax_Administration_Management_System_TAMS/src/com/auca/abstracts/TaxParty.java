package com.auca.abstracts;

import com.auca.exceptions.ValidationException;
import com.auca.interfaces.Identifiable;
import com.auca.interfaces.Validatable;

import java.time.LocalDate;

public abstract class TaxParty implements Identifiable, Validatable {
    private String partyId;
    private String firstName;
    private String lastName;
    private String email;
    private String phoneNumber;
    private LocalDate dateOfBirth;

    protected TaxParty(String partyId, String firstName, String lastName, String email, String phoneNumber) {
        this(partyId, firstName, lastName, email, phoneNumber, LocalDate.of(1990, 1, 1));
    }

    protected TaxParty(String partyId, String firstName, String lastName, String email, String phoneNumber, LocalDate dateOfBirth) {
        this.partyId = partyId != null ? partyId.trim() : null;
        this.firstName = firstName != null ? firstName.trim() : null;
        this.lastName = lastName != null ? lastName.trim() : null;
        this.email = email != null ? email.trim() : null;
        this.phoneNumber = phoneNumber != null ? phoneNumber.trim() : null;
        this.dateOfBirth = dateOfBirth;
    }

    @Override
    public String getId() {
        return partyId;
    }

    @Override
    public String getDisplayName() {
        return getFullName() + " (" + partyId + ") ";
    }

    public String getFullName() {
        return firstName + " " + lastName;
    }

    public abstract String getPartyRole();

    public void updateContact(String email, String phoneNumber) throws ValidationException {
        String oldEmail = this.email;
        String oldPhoneNumber = this.phoneNumber;
        this.email = email != null ? email.trim() : null;
        this.phoneNumber = phoneNumber != null ? phoneNumber.trim() : null;
        try {
            validateBaseFields();
        }catch (ValidationException e){
            this.email = oldEmail;
            this.phoneNumber = oldPhoneNumber;
            throw e;
        }
    }



    protected void validateBaseFields() throws ValidationException {
        if (partyId == null || partyId.length() < 4 || partyId.length() > 300) {
            throw new ValidationException("Party ID must be between 4 and 300 characters.");
        }
        if (firstName == null || firstName.length() < 2 || firstName.length() > 60) {
            throw new ValidationException("First name must be between 2 and 60 characters.");
        }
        if (lastName == null || lastName.length() < 2 || lastName.length() > 60) {
            throw new ValidationException("Last name must be between 2 and 60 characters.");
        }
        if (email == null || email.length() > 120 || !email.matches("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$")) {
            throw new ValidationException("Email address must be between 2 and 120 characters.");
        }
        if (phoneNumber == null || !phoneNumber.matches("^\\+?\\d{10,15}$")) {
            throw new ValidationException("Phone number must be between 10 and 15 characters.");
        }
        if (dateOfBirth == null || !dateOfBirth.isBefore(LocalDate.now())) {
            throw new ValidationException("Date of birth must be before now.");
        }


    }

    @Override
    public void validate() throws ValidationException {
        validateBaseFields();
    }

    @Override
    public void printDetails() {
        System.out.println("Party ID: " + partyId);
        System.out.println("Full Name: " + getFullName());
        System.out.println("Email: " + email);
        System.out.println("Phone Number: " + phoneNumber);
        System.out.println("Date of Birth: " + dateOfBirth);
    }

    @Override
    public String getSummary() {
        return "[" + getPartyRole() + "] " + getDisplayName() + " | Email: " + email;
    }

    public String getPartyId() {
        return partyId;
    }

    public void setPartyId(String partyId) {
        this.partyId = partyId;
    }

    public String getFirstName() {
        return firstName;
    }

    public void setFirstName(String firstName) {
        this.firstName = firstName;
    }

    public String getLastName() {
        return lastName;
    }

    public void setLastName(String lastName) {
        this.lastName = lastName;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getPhoneNumber() {
        return phoneNumber;
    }

    public void setPhoneNumber(String phoneNumber) {
        this.phoneNumber = phoneNumber;
    }

    public LocalDate getDateOfBirth() {
        return dateOfBirth;
    }

    public void setDateOfBirth(LocalDate dateOfBirth) {
        this.dateOfBirth = dateOfBirth;
    }
}
