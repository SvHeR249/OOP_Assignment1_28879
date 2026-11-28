package com.auca.revenueofficer;

import com.auca.abstracts.TaxParty;
import com.auca.exceptions.ValidationException;
import java.time.LocalDate;

public class RevenueOfficer extends TaxParty {
    private String officerId;
    private String rank;             // ASSESSOR, AUDITOR, SUPERVISOR, MANAGER
    private String department;
    private String assignedOffice;
    private LocalDate hireDate;
    private String employmentStatus;

    public RevenueOfficer(String partyId, String firstName, String lastName,
                          String email, String phoneNumber, LocalDate dateOfBirth,
                          String officerId, String rank, String department,
                          String assignedOffice, LocalDate hireDate, String employmentStatus) {
        super(partyId, firstName, lastName, email, phoneNumber, dateOfBirth);
        this.officerId = officerId != null ? officerId.trim().toUpperCase() : null;
        this.rank = rank != null ? rank.trim().toUpperCase() : null;
        this.department = department != null ? department.trim() : null;
        this.assignedOffice = assignedOffice != null ? assignedOffice.trim() : null;
        this.hireDate = hireDate;
        this.employmentStatus = employmentStatus != null ? employmentStatus.trim().toUpperCase() : "ACTIVE";
    }

    public RevenueOfficer(String partyId, String firstName, String lastName,
                          String email, String phoneNumber, LocalDate dateOfBirth,
                          String officerId, String rank, String department, String assignedOffice) {
        this(partyId, firstName, lastName, email, phoneNumber, dateOfBirth,
                officerId, rank, department, assignedOffice, LocalDate.now(), "ACTIVE");
    }

    @Override
    public String getDisplayName() {
        return getFullName() + " [" + officerId + " - " + rank + "]";
    }

    @Override
    public String getPartyRole() {
        return "";
    }

    @Override
    public boolean isActive() {
        return "ACTIVE".equalsIgnoreCase(employmentStatus);
    }


    @Override
    public void validate() throws ValidationException {
        super.validate();
        if (officerId == null || !officerId.matches("^[A-Z0-9-]{4,20}$")) {
            throw new ValidationException("Officer ID must be 4-20 uppercase letters, digits, or hyphens.");
        }
        if (rank == null || !(rank.equals("ASSESSOR") || rank.equals("AUDITOR")
                || rank.equals("SUPERVISOR") || rank.equals("MANAGER"))) {
            throw new ValidationException("Officer rank must be ASSESSOR, AUDITOR, SUPERVISOR, or MANAGER.");
        }
        if (department == null || department.length() < 2 || department.length() > 50) {
            throw new ValidationException("Department must be between 2 and 50 characters.");
        }
        if (assignedOffice == null || assignedOffice.length() < 2 || assignedOffice.length() > 50) {
            throw new ValidationException("Assigned office must be between 2 and 50 characters.");
        }
        if (hireDate == null || hireDate.isAfter(LocalDate.now())) {
            throw new ValidationException("Hire date cannot be null or in the future.");
        }
        if (getDateOfBirth() != null && hireDate.isBefore(getDateOfBirth().plusYears(18))) {
            throw new ValidationException("Revenue officer must be at least 18 years old at hire date.");
        }
        if (employmentStatus == null || !(employmentStatus.equals("ACTIVE") || employmentStatus.equals("ON_LEAVE")
                || employmentStatus.equals("SUSPENDED") || employmentStatus.equals("RETIRED"))) {
            throw new ValidationException("Employment status must be ACTIVE, ON_LEAVE, SUSPENDED, or RETIRED.");
        }
    }

    @Override
    public void printDetails() {
        System.out.println("=== REVENUE OFFICER DETAILS ===");
        System.out.println("Party ID      : " + getId());
        System.out.println("Officer ID    : " + officerId);
        System.out.println("Full Name     : " + getFullName());
        System.out.println("Email / Phone : " + getEmail() + " | " + getPhoneNumber());
        System.out.println("Rank          : " + rank);
        System.out.println("Department    : " + department);
        System.out.println("Office        : " + assignedOffice);
        System.out.println("Hire Date     : " + hireDate);
        System.out.println("Status        : " + employmentStatus);
    }

    @Override
    public String getSummary() {
        return "[Officer] " + officerId + " - " + getFullName() + " (" + rank + ", " + assignedOffice + ") | Status: " + employmentStatus;
    }


    public String getOfficerId() { return officerId; }
    public void setOfficerId(String officerId) { this.officerId = officerId != null ? officerId.trim().toUpperCase() : null; }

    public String getRank() { return rank; }
    public void setRank(String rank) { this.rank = rank != null ? rank.trim().toUpperCase() : null; }

    public String getDepartment() { return department; }
    public void setDepartment(String department) { this.department = department != null ? department.trim() : null; }

    public String getAssignedOffice() { return assignedOffice; }
    public void setAssignedOffice(String assignedOffice) { this.assignedOffice = assignedOffice != null ? assignedOffice.trim() : null; }

    public LocalDate getHireDate() { return hireDate; }
    public void setHireDate(LocalDate hireDate) { this.hireDate = hireDate; }

    public String getEmploymentStatus() { return employmentStatus; }
    public void setEmploymentStatus(String employmentStatus) {
        this.employmentStatus = employmentStatus != null ? employmentStatus.trim().toUpperCase() : null;
    }
}