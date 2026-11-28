package com.auca.main;

import com.auca.abstracts.RegisteredTaxpayer;
import com.auca.corporatetaxpayer.CorporateTaxpayer;
import com.auca.exceptions.InvalidStatusTransitionException;
import com.auca.exceptions.ValidationException;
import com.auca.individualtaxpayer.IndividualTaxpayer;
import com.auca.interfaces.Identifiable;
import com.auca.interfaces.Validatable;
import com.auca.penalty.Penalty;
import com.auca.revenueofficer.RevenueOfficer;
import com.auca.taxassessment.TaxAssessment;
import com.auca.taxclearance.TaxClearance;
import com.auca.taxdeclaration.TaxDeclaration;
import com.auca.taxobligation.TaxObligation;
import com.auca.taxpayment.TaxPayment;
import com.auca.taxrefund.TaxRefund;
import com.auca.taxtype.TaxType;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

public class Main {
    private static final Scanner scanner = new Scanner(System.in);

    // Polymorphic and domain collections
    private static final List<RegisteredTaxpayer> taxpayers = new ArrayList<>();
    private static final List<RevenueOfficer> officers = new ArrayList<>();
    private static final List<TaxType> taxTypes = new ArrayList<>();
    private static final List<TaxObligation> obligations = new ArrayList<>();
    private static final List<TaxDeclaration> declarations = new ArrayList<>();
    private static final List<TaxAssessment> assessments = new ArrayList<>();
    private static final List<TaxPayment> payments = new ArrayList<>();
    private static final List<Penalty> penalties = new ArrayList<>();
    private static final List<TaxRefund> refunds = new ArrayList<>();
    private static final List<TaxClearance> clearances = new ArrayList<>();

    public static void main(String[] args) {
        System.out.println("=================================================================");
        System.out.println("   TAX ADMINISTRATION MANAGEMENT SYSTEM (TAMS) - AUCA EDITION    ");
        System.out.println("=================================================================");

        boolean running = true;
        while (running) {
            printMenu();
            int choice = readInt("Select an option (0-13): ");

            switch (choice) {
                case 1 -> registerIndividualTaxpayer();
                case 2 -> registerCorporateTaxpayer();
                case 3 -> registerRevenueOfficer();
                case 4 -> configureTaxType();
                case 5 -> assignTaxObligation();
                case 6 -> submitTaxDeclaration();
                case 7 -> issueTaxAssessment();
                case 8 -> recordTaxPayment();
                case 9 -> imposePenalty();
                case 10 -> processTaxRefund();
                case 11 -> issueTaxClearance();
                case 12 -> viewAllRecords();
                case 13 -> runEndToEndDemo();
                case 0 -> {
                    System.out.println("Exiting Tax Administration Management System. Goodbye!");
                    running = false;
                }
                default -> System.out.println("[ERROR] Invalid option. Please choose between 0 and 13.");
            }
        }

    }

    private static void printMenu() {
        System.out.println("\n--------------------------- MAIN MENU ---------------------------");
        System.out.println(" 1. Register Individual Taxpayer");
        System.out.println(" 2. Register Corporate Taxpayer");
        System.out.println(" 3. Register Revenue Officer");
        System.out.println(" 4. Configure Tax Type");
        System.out.println(" 5. Assign Tax Obligation");
        System.out.println(" 6. Submit Tax Declaration");
        System.out.println(" 7. Issue Tax Assessment");
        System.out.println(" 8. Record Tax Payment");
        System.out.println(" 9. Impose Penalty");
        System.out.println("10. Request & Approve Tax Refund");
        System.out.println("11. Issue Tax Clearance Certificate");
        System.out.println("12. View All System Records & Summaries");
        System.out.println("13. Run End-to-End Automated Demo Workflow");
        System.out.println(" 0. Exit");
        System.out.println("-----------------------------------------------------------------");
    }

    private static void registerIndividualTaxpayer() {
        System.out.println("\n=== REGISTER INDIVIDUAL TAXPAYER ===");
        while (true) {
            try {
                String partyId = readString("Party ID (4-30 chars, e.g., PTY-1001): ");
                if (findById(taxpayers, partyId) != null) {
                    System.out.println("[ERROR] Party ID already exists.");
                    continue;
                }
                String tin = readString("TIN (9 digits, e.g., 100200301): ");
                if (findTaxpayerByTin(tin) != null) {
                    System.out.println("[ERROR] A taxpayer with TIN " + tin + " is already registered.");
                    continue;
                }
                String firstName = readString("First Name: ");
                String lastName = readString("Last Name: ");
                String email = readString("Email: ");
                String phone = readString("Phone Number (e.g., +250788123456): ");
                LocalDate dob = readLocalDate("Date of Birth (YYYY-MM-DD): ");
                LocalDate regDate = readLocalDate("Tax Registration Date (YYYY-MM-DD): ");
                String district = readString("District: ");
                String sector = readString("Sector: ");
                String taxOffice = readString("Assigned Tax Office: ");
                String nationalId = readString("National ID (16 digits): ");
                String occupation = readString("Occupation: ");
                String businessName = readString("Business / Employer Name: ");
                LocalDate businessStartDate = readLocalDate("Business Start Date (YYYY-MM-DD): ");
                BigDecimal annualTurnover = readBigDecimal("Annual Turnover / Income: ");
                boolean resident = readBoolean("Is Resident Taxpayer? (yes/no): ");

                IndividualTaxpayer individual = new IndividualTaxpayer(
                        partyId, firstName, lastName, email, phone, dob,
                        tin, regDate, "ACTIVE", district, sector, taxOffice,
                        nationalId, occupation, businessName, businessStartDate, annualTurnover, resident
                );

                individual.validate();
                taxpayers.add(individual);
                System.out.println("[SUCCESS] Registered: " + individual.getSummary());
                break;
            } catch (ValidationException e) {
                System.out.println("[VALIDATION FAILED] " + e.getMessage());
                if (!readBoolean("Would you like to retry? (yes/no): ")) break;
            }
        }
    }

    private static void registerCorporateTaxpayer() {
        System.out.println("\n=== REGISTER CORPORATE TAXPAYER ===");
        while (true) {
            try {
                String partyId = readString("Party ID (4-30 chars, e.g., PTY-2001): ");
                if (findById(taxpayers, partyId) != null) {
                    System.out.println("[ERROR] Party ID already exists.");
                    continue;
                }
                String tin = readString("Corporate TIN (9 digits, e.g., 900100201): ");
                if (findTaxpayerByTin(tin) != null) {
                    System.out.println("[ERROR] A taxpayer with TIN " + tin + " is already registered.");
                    continue;
                }
                String companyName = readString("Company Name: ");
                String regNumber = readString("Company Registration Number (e.g., RDB-2024-889): ");
                String businessSector = readString("Business Sector (e.g., ICT, Manufacturing): ");
                LocalDate incDate = readLocalDate("Incorporation Date (YYYY-MM-DD): ");
                LocalDate regDate = readLocalDate("Tax Registration Date (YYYY-MM-DD): ");
                BigDecimal turnover = readBigDecimal("Annual Turnover: ");
                boolean vatReg = readBoolean("VAT Registered? (yes/no): ");

                System.out.println("--- Authorized Legal Representative Details ---");
                String repFirst = readString("Representative First Name: ");
                String repLast = readString("Representative Last Name: ");
                String email = readString("Corporate Email: ");
                String phone = readString("Corporate Phone (+250...): ");
                LocalDate repDob = readLocalDate("Representative Date of Birth (YYYY-MM-DD): ");
                String district = readString("District: ");
                String sector = readString("Sector: ");
                String taxOffice = readString("Assigned Tax Office: ");

                CorporateTaxpayer corp = new CorporateTaxpayer(
                        partyId, repFirst, repLast, email, phone, repDob,
                        tin, regDate, "ACTIVE", district, sector, taxOffice,
                        companyName, regNumber, businessSector, incDate, turnover, vatReg
                );
                corp.validate();
                taxpayers.add(corp);
                System.out.println("[SUCCESS] Registered: " + corp.getSummary());
                break;
            } catch (ValidationException e) {
                System.out.println("[VALIDATION FAILED] " + e.getMessage());
                if (!readBoolean("Would you like to retry? (yes/no): ")) break;
            }
        }
    }


    private static void registerRevenueOfficer() {
        System.out.println("\n=== REGISTER REVENUE OFFICER ===");
        while (true) {
            try {
                String partyId = readString("Party ID (e.g., PTY-OFF-01): ");
                String officerId = readString("Officer ID (e.g., OFF-001): ");
                if (findOfficerById(officerId) != null) {
                    System.out.println("[ERROR] Officer ID already exists.");
                    continue;
                }
                String firstName = readString("First Name: ");
                String lastName = readString("Last Name: ");
                String email = readString("Official Email: ");
                String phone = readString("Phone Number: ");
                LocalDate dob = readLocalDate("Date of Birth (YYYY-MM-DD): ");
                String rank = readString("Rank (ASSESSOR / AUDITOR / SUPERVISOR / MANAGER): ");
                String department = readString("Department: ");
                String office = readString("Assigned Office: ");
                LocalDate hireDate = readLocalDate("Hire Date (YYYY-MM-DD): ");

                RevenueOfficer officer = new RevenueOfficer(
                        partyId, firstName, lastName, email, phone, dob,
                        officerId, rank, department, office, hireDate, "ACTIVE"
                );
                officer.validate();
                officers.add(officer);
                System.out.println("[SUCCESS] Registered: " + officer.getSummary());
                break;
            } catch (ValidationException e) {
                System.out.println("[VALIDATION FAILED] " + e.getMessage());
                if (!readBoolean("Would you like to retry? (yes/no): ")) break;
            }
        }
    }


    private static void configureTaxType() {
        System.out.println("\n=== CONFIGURE TAX TYPE ===");
        while (true) {
            try {
                String typeId = readString("Tax Type ID (e.g., TYPE-VAT-18): ");
                String code = readString("Tax Code (e.g., VAT, PAYE, CIT): ").toUpperCase();
                if (findTaxTypeByCode(code) != null) {
                    System.out.println("[ERROR] Tax code " + code + " already exists.");
                    continue;
                }
                String name = readString("Tax Name (e.g., Value Added Tax): ");
                BigDecimal rate = readBigDecimal("Tax Rate % (0 - 100): ");
                String frequency = readString("Filing Frequency (MONTHLY / QUARTERLY / ANNUAL): ");

                TaxType taxType = new TaxType(typeId, code, name, rate, frequency, true);
                taxType.validate();
                taxTypes.add(taxType);
                System.out.println("[SUCCESS] Configured: " + taxType.getSummary());
                break;
            } catch (ValidationException e) {
                System.out.println("[VALIDATION FAILED] " + e.getMessage());
                if (!readBoolean("Would you like to retry? (yes/no): ")) break;
            }
        }
    }


    private static void assignTaxObligation() {
        System.out.println("\n=== ASSIGN TAX OBLIGATION ===");
        if (taxpayers.isEmpty() || taxTypes.isEmpty()) {
            System.out.println("[ERROR] Register at least one taxpayer and one tax type first.");
            return;
        }
        while (true) {
            try {
                String obId = readString("Obligation ID (e.g., OBL-2026-001): ");
                if (findById(obligations, obId) != null) {
                    System.out.println("[ERROR] Obligation ID already exists.");
                    continue;
                }
                String tin = readString("Taxpayer TIN: ");
                RegisteredTaxpayer tp = findTaxpayerByTin(tin);
                if (tp == null) {
                    System.out.println("[ERROR] Taxpayer not found for TIN: " + tin);
                    continue;
                }
                String code = readString("Tax Code (e.g., VAT, CIT): ");
                TaxType tt = findTaxTypeByCode(code);
                if (tt == null) {
                    System.out.println("[ERROR] Tax Type not found for code: " + code);
                    continue;
                }
                LocalDate start = readLocalDate("Period Start (YYYY-MM-DD): ");
                LocalDate end = readLocalDate("Period End (YYYY-MM-DD): ");
                LocalDate due = readLocalDate("Due Date (YYYY-MM-DD): ");

                TaxObligation obligation = new TaxObligation(obId, tp, tt, start, end, due);
                obligation.validate();

                // Check for overlapping tax periods
                for (TaxObligation existing : obligations) {
                    if (obligation.overlapsWith(existing)) {
                        throw new ValidationException("Period overlaps with existing obligation: " + existing.getObligationId());
                    }
                }

                obligations.add(obligation);
                System.out.println("[SUCCESS] Assigned: " + obligation.getSummary());
                break;
            } catch (ValidationException e) {
                System.out.println("[VALIDATION FAILED] " + e.getMessage());
                if (!readBoolean("Would you like to retry? (yes/no): ")) break;
            }
        }
    }

    // =========================================================================
    // 6. SUBMIT TAX DECLARATION
    // =========================================================================
    private static void submitTaxDeclaration() {
        System.out.println("\n=== SUBMIT TAX DECLARATION ===");
        if (obligations.isEmpty()) {
            System.out.println("[ERROR] No tax obligations exist. Assign an obligation first.");
            return;
        }
        while (true) {
            try {
                String decId = readString("Declaration ID (e.g., DEC-2026-001): ");
                if (findById(declarations, decId) != null) {
                    System.out.println("[ERROR] Declaration ID already exists.");
                    continue;
                }
                String obId = readString("Obligation ID: ");
                TaxObligation ob = findById(obligations, obId);
                if (ob == null) {
                    System.out.println("[ERROR] Obligation ID not found.");
                    continue;
                }
                LocalDate filingDate = readLocalDate("Filing Date (YYYY-MM-DD): ");
                BigDecimal taxableAmount = readBigDecimal("Taxable Amount: ");
                BigDecimal expected = ob.getTaxType().calculateExpectedTax(taxableAmount);
                System.out.println("[INFO] Calculated Expected Tax (" + ob.getTaxType().getRate() + "%): " + expected);
                BigDecimal declaredTax = readBigDecimal("Declared Tax Amount: ");

                TaxDeclaration declaration = new TaxDeclaration(
                        decId, ob, filingDate, taxableAmount, declaredTax, "SUBMITTED"
                );
                declaration.validate();
                declarations.add(declaration);
                System.out.println("[SUCCESS] Filed: " + declaration.getSummary());
                break;
            } catch (ValidationException e) {
                System.out.println("[VALIDATION FAILED] " + e.getMessage());
                if (!readBoolean("Would you like to retry? (yes/no): ")) break;
            }
        }
    }
    // =========================================================================
    // 7. ISSUE TAX ASSESSMENT
    // =========================================================================
    private static void issueTaxAssessment() {
        System.out.println("\n=== ISSUE TAX ASSESSMENT ===");
        if (declarations.isEmpty() || officers.isEmpty()) {
            System.out.println("[ERROR] Ensure at least one declaration and one revenue officer exist.");
            return;
        }
        while (true) {
            try {
                String assId = readString("Assessment ID (e.g., ASM-2026-001): ");
                if (findById(assessments, assId) != null) {
                    System.out.println("[ERROR] Assessment ID already exists.");
                    continue;
                }
                String decId = readString("Declaration ID to assess: ");
                TaxDeclaration dec = findById(declarations, decId);
                if (dec == null) {
                    System.out.println("[ERROR] Declaration ID not found.");
                    continue;
                }
                String offId = readString("Assessing Officer ID: ");
                RevenueOfficer officer = findOfficerById(offId);
                if (officer == null) {
                    System.out.println("[ERROR] Revenue Officer ID not found.");
                    continue;
                }
                LocalDate assDate = readLocalDate("Assessment Date (YYYY-MM-DD): ");
                System.out.println("[INFO] Taxpayer Declared Tax: " + dec.getDeclaredTax());
                BigDecimal assessedTax = readBigDecimal("Assessed Tax Amount: ");

                TaxAssessment assessment = new TaxAssessment(
                        assId, dec, officer, assDate, assessedTax, "ISSUED"
                );
                assessment.validate();
                dec.transitionStatus("ASSESSED");
                assessments.add(assessment);
                System.out.println("[SUCCESS] Issued: " + assessment.getSummary()
                        + " | Variance: " + assessment.getVarianceFromDeclared());
                break;
            } catch (ValidationException | InvalidStatusTransitionException e) {
                System.out.println("[VALIDATION FAILED] " + e.getMessage());
                if (!readBoolean("Would you like to retry? (yes/no): ")) break;
            }
        }
    }
    // =========================================================================
    // 8. RECORD TAX PAYMENT
    // =========================================================================
    private static void recordTaxPayment() {
        System.out.println("\n=== RECORD TAX PAYMENT ===");
        if (assessments.isEmpty()) {
            System.out.println("[ERROR] No assessments available to pay.");
            return;
        }
        while (true) {
            try {
                String payId = readString("Payment ID (e.g., PAY-2026-001): ");
                if (findById(payments, payId) != null) {
                    System.out.println("[ERROR] Payment ID already exists.");
                    continue;
                }
                String assId = readString("Assessment ID: ");
                TaxAssessment asm = findById(assessments, assId);
                if (asm == null) {
                    System.out.println("[ERROR] Assessment ID not found.");
                    continue;
                }
                BigDecimal alreadyPaid = getTotalCompletedPayments(asm);
                BigDecimal balance = asm.getAssessedTax().subtract(alreadyPaid).max(BigDecimal.ZERO);
                System.out.println("[INFO] Assessed Tax: " + asm.getAssessedTax()
                        + " | Paid So Far: " + alreadyPaid + " | Remaining Due: " + balance);

                LocalDate payDate = readLocalDate("Payment Date (YYYY-MM-DD): ");
                BigDecimal amount = readBigDecimal("Amount Paid: ");
                String method = readString("Payment Method (BANK_TRANSFER / MOBILE_MONEY / CARD / CASH): ");

                TaxPayment payment = new TaxPayment(payId, asm, payDate, amount, method, "COMPLETED");
                payment.validate();
                payments.add(payment);

                // Update Assessment Status automatically based on cumulative payments
                BigDecimal newTotalPaid = alreadyPaid.add(amount);
                int cmp = newTotalPaid.compareTo(asm.getAssessedTax());
                if (cmp < 0) {
                    asm.transitionStatus("PARTIALLY_PAID");
                } else if (cmp == 0) {
                    asm.transitionStatus("PAID");
                } else {
                    asm.transitionStatus("OVERPAID");
                }

                System.out.println("[SUCCESS] Recorded: " + payment.getSummary());
                System.out.println("[INFO] Updated Assessment Status: " + asm.getStatus()
                        + " | Remaining Balance: " + payment.calculateRemainingBalance(newTotalPaid)
                        + " | Overpayment: " + payment.calculateOverpayment(newTotalPaid));
                break;
            } catch (ValidationException | InvalidStatusTransitionException e) {
                System.out.println("[VALIDATION FAILED] " + e.getMessage());
                if (!readBoolean("Would you like to retry? (yes/no): ")) break;
            }
        }
    }

    // =========================================================================
    // 9. IMPOSE PENALTY
    // =========================================================================
    private static void imposePenalty() {
        System.out.println("\n=== IMPOSE TAX PENALTY ===");
        if (assessments.isEmpty()) {
            System.out.println("[ERROR] No assessments found.");
            return;
        }
        while (true) {
            try {
                String penId = readString("Penalty ID (e.g., PEN-2026-001): ");
                if (findById(penalties, penId) != null) {
                    System.out.println("[ERROR] Penalty ID already exists.");
                    continue;
                }
                String assId = readString("Assessment ID: ");
                TaxAssessment asm = findById(assessments, assId);
                if (asm == null) {
                    System.out.println("[ERROR] Assessment ID not found.");
                    continue;
                }
                String penType = readString("Penalty Type (LATE_FILING / LATE_PAYMENT / UNDER_DECLARATION / NON_COMPLIANCE): ");
                BigDecimal rate = readBigDecimal("Penalty Rate % (0 - 100): ");
                BigDecimal expectedPen = asm.getAssessedTax()
                        .multiply(rate)
                        .divide(new BigDecimal("100"), 2, RoundingMode.HALF_UP);
                System.out.println("[INFO] Expected Penalty Amount: " + expectedPen);
                BigDecimal penAmount = readBigDecimal("Penalty Amount: ");

                Penalty penalty = new Penalty(penId, asm, penType, rate, penAmount, "IMPOSED");
                penalty.validate();
                penalties.add(penalty);
                System.out.println("[SUCCESS] Imposed: " + penalty.getSummary());
                break;
            } catch (ValidationException e) {
                System.out.println("[VALIDATION FAILED] " + e.getMessage());
                if (!readBoolean("Would you like to retry? (yes/no): ")) break;
            }
        }
    }

    // =========================================================================
    // 10. REQUEST & APPROVE TAX REFUND
    // =========================================================================
    private static void processTaxRefund() {
        System.out.println("\n=== REQUEST & APPROVE TAX REFUND ===");
        if (assessments.isEmpty()) {
            System.out.println("[ERROR] No assessments found.");
            return;
        }
        while (true) {
            try {
                String refId = readString("Refund ID (e.g., REF-2026-001): ");
                if (findById(refunds, refId) != null) {
                    System.out.println("[ERROR] Refund ID already exists.");
                    continue;
                }
                String tin = readString("Taxpayer TIN: ");
                RegisteredTaxpayer tp = findTaxpayerByTin(tin);
                if (tp == null) {
                    System.out.println("[ERROR] Taxpayer not found.");
                    continue;
                }
                String assId = readString("Overpaid Assessment ID: ");
                TaxAssessment asm = findById(assessments, assId);
                if (asm == null) {
                    System.out.println("[ERROR] Assessment not found.");
                    continue;
                }

                BigDecimal totalPaid = getTotalCompletedPayments(asm);
                BigDecimal overpayment = totalPaid.subtract(asm.getAssessedTax()).max(BigDecimal.ZERO);
                BigDecimal alreadyRefunded = getTotalActiveOrDisbursedRefunds(asm);
                BigDecimal availableRefund = overpayment.subtract(alreadyRefunded).max(BigDecimal.ZERO);

                if (availableRefund.compareTo(BigDecimal.ZERO) <= 0) {
                    System.out.println("[ELIGIBILITY DENIED] Assessment " + assId + " has no remaining refundable overpayment.");
                    break;
                }

                System.out.println("[INFO] Available Refundable Overpayment: " + availableRefund);
                LocalDate reqDate = readLocalDate("Request Date (YYYY-MM-DD): ");
                BigDecimal refAmount = readBigDecimal("Refund Amount Requested: ");

                if (refAmount.compareTo(availableRefund) > 0) {
                    throw new ValidationException("Requested refund (" + refAmount
                            + ") exceeds available overpayment (" + availableRefund + ").");
                }

                TaxRefund refund = new TaxRefund(refId, tp, asm, reqDate, refAmount, "REQUESTED");
                refund.validate();
                refund.transitionStatus("APPROVED");
                refunds.add(refund);
                System.out.println("[SUCCESS] Refund Approved: " + refund.getSummary());
                break;
            } catch (ValidationException | InvalidStatusTransitionException e) {
                System.out.println("[VALIDATION FAILED] " + e.getMessage());
                if (!readBoolean("Would you like to retry? (yes/no): ")) break;
            }
        }
    }

    // =========================================================================
    // 11. ISSUE TAX CLEARANCE CERTIFICATE (WITH FULL COMPLIANCE CHECK)
    // =========================================================================
    private static void issueTaxClearance() {
        System.out.println("\n=== ISSUE TAX CLEARANCE CERTIFICATE ===");
        if (taxpayers.isEmpty() || officers.isEmpty()) {
            System.out.println("[ERROR] Register at least one taxpayer and one revenue officer first.");
            return;
        }
        while (true) {
            try {
                String clrId = readString("Clearance ID (e.g., TCC-2026-001): ");
                if (findById(clearances, clrId) != null) {
                    System.out.println("[ERROR] Clearance ID already exists.");
                    continue;
                }
                String tin = readString("Taxpayer TIN: ");
                RegisteredTaxpayer tp = findTaxpayerByTin(tin);
                if (tp == null) {
                    System.out.println("[ERROR] Taxpayer not found.");
                    continue;
                }


                List<String> complianceIssues = checkTaxpayerCompliance(tp);
                if (!complianceIssues.isEmpty()) {
                    System.out.println("[CLEARANCE DENIED] Taxpayer " + tp.getDisplayName() + " failed compliance checks:");
                    for (String issue : complianceIssues) {
                        System.out.println("  - " + issue);
                    }
                    break;
                }

                String offId = readString("Issuing Revenue Officer ID: ");
                RevenueOfficer officer = findOfficerById(offId);
                if (officer == null) {
                    System.out.println("[ERROR] Revenue Officer not found.");
                    continue;
                }
                LocalDate issueDate = readLocalDate("Issue Date (YYYY-MM-DD): ");
                LocalDate expiryDate = readLocalDate("Expiry Date (YYYY-MM-DD): ");

                TaxClearance clearance = new TaxClearance(clrId, tp, officer, issueDate, expiryDate, "VALID");
                clearance.validate();
                clearances.add(clearance);
                System.out.println("[SUCCESS] Issued: " + clearance.getSummary());
                clearance.printDetails();
                break;
            } catch (ValidationException e) {
                System.out.println("[VALIDATION FAILED] " + e.getMessage());
                if (!readBoolean("Would you like to retry? (yes/no): ")) break;
            }
        }
    }

    // =========================================================================
    // 12. VIEW ALL SYSTEM RECORDS (POLYMORPHIC DISPLAY)
    // =========================================================================
    private static void viewAllRecords() {
        System.out.println("\n================ SYSTEM REGISTRY OVERVIEW ================");
        printCollection("TAXPAYERS", taxpayers);
        printCollection("REVENUE OFFICERS", officers);
        printCollection("TAX TYPES", taxTypes);
        printCollection("TAX OBLIGATIONS", obligations);
        printCollection("TAX DECLARATIONS", declarations);
        printCollection("TAX ASSESSMENTS", assessments);
        printCollection("TAX PAYMENTS", payments);
        printCollection("PENALTIES", penalties);
        printCollection("TAX REFUNDS", refunds);
        printCollection("TAX CLEARANCE CERTIFICATES", clearances);
    }

    private static <T extends Validatable> void printCollection(String title, List<T> items) {
        System.out.println("\n--- " + title + " (" + items.size() + ") ---");
        if (items.isEmpty()) {
            System.out.println("  (None registered)");
        } else {
            for (T item : items) {
                System.out.println("  " + item.getSummary());
            }
        }
    }

    // =========================================================================
    // 13. END-TO-END AUTOMATED DEMONSTRATION WORKFLOW
    // =========================================================================
    private static void runEndToEndDemo() {
        System.out.println("\n=================================================================");
        System.out.println("        RUNNING END-TO-END TAMS DEMONSTRATION WORKFLOW           ");
        System.out.println("=================================================================");
        try {

            IndividualTaxpayer ind = new IndividualTaxpayer(
                    "PTY-DEMO-01", "Alice", "Uwase", "alice.uwase@example.rw", "+250788111222",
                    LocalDate.of(1992, 5, 14), "100100101", LocalDate.of(2022, 1, 10), "ACTIVE",
                    "Gasabo", "Kimironko", "Kigali East Office",
                    "1199270012345678", "Software Engineer", "Kigali Tech Consult",
                    LocalDate.of(2022, 2, 1), new BigDecimal("18000000.00"), true
            );

            ind.validate();
            if (findTaxpayerByTin(ind.getTin()) == null) taxpayers.add(ind);

            CorporateTaxpayer corp = new CorporateTaxpayer(
                    "PTY-DEMO-02", "Jean", "Mugabo", "finance@horizonfoods.rw", "+250788333444",
                    LocalDate.of(1985, 8, 20), "900900901", LocalDate.of(2020, 3, 15), "ACTIVE",
                    "Kicukiro", "Niboye", "Large Taxpayers Office",
                    "Horizon Foods Ltd", "RDB-2020-4412", "Agro-Processing",
                    LocalDate.of(2020, 2, 1), new BigDecimal("85000000.00"), true
            );
            corp.validate();
            if (findTaxpayerByTin(corp.getTin()) == null) taxpayers.add(corp);

            // 2. Register Revenue Officer
            RevenueOfficer officer = new RevenueOfficer(
                    "PTY-DEMO-OFF", "Grace", "Mukamana", "g.mukamana@rra.gov.rw", "+250788555666",
                    LocalDate.of(1988, 11, 3), "OFF-DEMO-01", "AUDITOR",
                    "Domestic Taxes", "Kigali HQ", LocalDate.of(2016, 6, 1), "ACTIVE"
            );
            officer.validate();
            if (findOfficerById(officer.getOfficerId()) == null) officers.add(officer);

            // 3. Configure Tax Type (VAT @ 18%)
            TaxType vat = new TaxType("TYPE-DEMO-VAT", "VAT-DEMO", "Value Added Tax (Demo)",
                    new BigDecimal("18.00"), "MONTHLY", true);
            vat.validate();
            if (findTaxTypeByCode(vat.getTaxCode()) == null) taxTypes.add(vat);

            // 4. Assign Tax Obligation
            TaxObligation obl = new TaxObligation(
                    "OBL-DEMO-01", corp, vat,
                    LocalDate.of(2026, 1, 1), LocalDate.of(2026, 1, 31), LocalDate.of(2026, 2, 15)
            );
            obl.validate();
            if (findById(obligations, obl.getObligationId()) == null) obligations.add(obl);

            // 5. Submit Tax Declaration (Filed on time: 18% of 10,000,000 = 1,800,000)
            TaxDeclaration dec = new TaxDeclaration(
                    "DEC-DEMO-01", obl, LocalDate.of(2026, 2, 10),
                    new BigDecimal("10000000.00"), new BigDecimal("1800000.00"), "SUBMITTED"
            );
            dec.validate();
            if (findById(declarations, dec.getDeclarationId()) == null) declarations.add(dec);

            // 6. Issue Tax Assessment
            TaxAssessment asm = new TaxAssessment(
                    "ASM-DEMO-01", dec, officer, LocalDate.of(2026, 2, 12),
                    new BigDecimal("1800000.00"), "ISSUED"
            );
            asm.validate();
            dec.transitionStatus("ASSESSED");
            if (findById(assessments, asm.getAssessmentId()) == null) assessments.add(asm);

            // 7. Record Overpayment (Pays 2,000,000 against 1,800,000 -> 200,000 overpayment)
            TaxPayment pay = new TaxPayment(
                    "PAY-DEMO-01", asm, LocalDate.of(2026, 2, 14),
                    new BigDecimal("2000000.00"), "BANK_TRANSFER", "COMPLETED"
            );
            pay.validate();
            if (findById(payments, pay.getPaymentId()) == null) payments.add(pay);
            asm.transitionStatus("OVERPAID");

            // 8. Process Tax Refund for the 200,000 Overpayment
            TaxRefund ref = new TaxRefund(
                    "REF-DEMO-01", corp, asm, LocalDate.of(2026, 2, 20),
                    new BigDecimal("200000.00"), "REQUESTED"
            );
            ref.validate();
            ref.transitionStatus("APPROVED");
            ref.transitionStatus("DISBURSED");
            if (findById(refunds, ref.getRefundId()) == null) refunds.add(ref);

            // 9. Verify Compliance & Issue Tax Clearance Certificate
            List<String> issues = checkTaxpayerCompliance(corp);
            if (issues.isEmpty()) {
                TaxClearance tcc = new TaxClearance(
                        "TCC-DEMO-01", corp, officer,
                        LocalDate.now(), LocalDate.now().plusMonths(6), "VALID"
                );
                tcc.validate();
                if (findById(clearances, tcc.getClearanceId()) == null) clearances.add(tcc);
                System.out.println("[DEMO] Compliance Passed -> Tax Clearance Issued: " + tcc.getSummary());
            }

            System.out.println("[DEMO] End-to-end workflow completed successfully! Select Option 12 to inspect all records.");
        } catch (Exception e) {
            System.out.println("[DEMO ERROR] " + e.getMessage());
        }
    }

    // =========================================================================
    // COMPLIANCE & LOOKUP HELPERS
    // =========================================================================
    private static List<String> checkTaxpayerCompliance(RegisteredTaxpayer tp) {
        List<String> issues = new ArrayList<>();
        if (!tp.isActive()) {
            issues.add("Taxpayer status is not ACTIVE (" + tp.getTaxpayerStatus() + ").");
        }
        // Check that all due obligations have an active declaration
        for (TaxObligation ob : obligations) {
            if (ob.getTaxpayer().getTin().equalsIgnoreCase(tp.getTin())
                    && ob.getDueDate().isBefore(LocalDate.now())) {
                boolean hasFiled = false;
                for (TaxDeclaration dec : declarations) {
                    if (dec.getObligation().getObligationId().equalsIgnoreCase(ob.getObligationId())
                            && dec.isActive()) {
                        hasFiled = true;
                        break;
                    }
                }
                if (!hasFiled) {
                    issues.add("Unfiled overdue obligation: " + ob.getObligationId());
                }
            }
        }
        // Check for unpaid assessments and active penalties
        for (TaxAssessment asm : assessments) {
            RegisteredTaxpayer owner = asm.getDeclaration().getObligation().getTaxpayer();
            if (owner.getTin().equalsIgnoreCase(tp.getTin()) && asm.isActive()) {
                String st = asm.getStatus();
                if ("ISSUED".equals(st) || "PARTIALLY_PAID".equals(st) || "DISPUTED".equals(st)) {
                    issues.add("Unsettled assessment " + asm.getAssessmentId() + " (Status: " + st + ")");
                }
                for (Penalty pen : penalties) {
                    if (pen.getAssessment().getAssessmentId().equalsIgnoreCase(asm.getAssessmentId())
                            && pen.isActive()) {
                        issues.add("Unpaid imposed penalty " + pen.getPenaltyId() + " (" + pen.getPenaltyAmount() + ")");
                    }
                }
            }
        }
        return issues;
    }

    private static BigDecimal getTotalCompletedPayments(TaxAssessment asm) {
        BigDecimal sum = BigDecimal.ZERO;
        for (TaxPayment p : payments) {
            if (p.getAssessment().getAssessmentId().equalsIgnoreCase(asm.getAssessmentId())
                    && "COMPLETED".equalsIgnoreCase(p.getStatus())) {
                sum = sum.add(p.getAmountPaid());
            }
        }
        return sum.setScale(2, RoundingMode.HALF_UP);
    }

    private static BigDecimal getTotalActiveOrDisbursedRefunds(TaxAssessment asm) {
        BigDecimal sum = BigDecimal.ZERO;
        for (TaxRefund r : refunds) {
            if (r.getAssessment().getAssessmentId().equalsIgnoreCase(asm.getAssessmentId())
                    && !"REJECTED".equalsIgnoreCase(r.getStatus())) {
                sum = sum.add(r.getRefundAmount());
            }
        }
        return sum.setScale(2, RoundingMode.HALF_UP);
    }

    private static <T extends Identifiable> T findById(List<T> list, String id) {
        if (id == null) return null;
        for (T item : list) {
            if (item.getId() != null && item.getId().equalsIgnoreCase(id.trim())) {
                return item;
            }
        }
        return null;
    }

    private static RegisteredTaxpayer findTaxpayerByTin(String tin) {
        if (tin == null) return null;
        for (RegisteredTaxpayer tp : taxpayers) {
            if (tp.getTin() != null && tp.getTin().equalsIgnoreCase(tin.trim())) {
                return tp;
            }
        }
        return null;
    }

    private static RevenueOfficer findOfficerById(String officerId) {
        if (officerId == null) return null;
        for (RevenueOfficer off : officers) {
            if (off.getOfficerId() != null && off.getOfficerId().equalsIgnoreCase(officerId.trim())) {
                return off;
            }
        }
        return null;
    }

    private static TaxType findTaxTypeByCode(String code) {
        if (code == null) return null;
        for (TaxType tt : taxTypes) {
            if (tt.getTaxCode() != null && tt.getTaxCode().equalsIgnoreCase(code.trim())) {
                return tt;
            }
        }
        return null;
    }

    // =========================================================================
    // INPUT PARSING & RETRY HELPERS
    // =========================================================================
    private static String readString(String prompt) {
        while (true) {
            System.out.print(prompt);
            String input = scanner.nextLine().trim();
            if (!input.isEmpty()) {
                return input;
            }
            System.out.println("[ERROR] Input cannot be empty. Please try again.");
        }
    }

    private static int readInt(String prompt) {
        while (true) {
            System.out.print(prompt);
            String raw = scanner.nextLine().trim();
            try {
                return Integer.parseInt(raw);
            } catch (NumberFormatException e) {
                System.out.println("[ERROR] Please enter a valid whole number.");
            }
        }
    }

    private static BigDecimal readBigDecimal(String prompt) {
        while (true) {
            System.out.print(prompt);
            String raw = scanner.nextLine().trim();
            try {
                return new BigDecimal(raw);
            } catch (NumberFormatException e) {
                System.out.println("[ERROR] Please enter a valid decimal number (e.g., 150000.00).");
            }
        }
    }

    private static LocalDate readLocalDate(String prompt) {
        while (true) {
            System.out.print(prompt);
            String raw = scanner.nextLine().trim();
            try {
                return LocalDate.parse(raw);
            } catch (DateTimeParseException e) {
                System.out.println("[ERROR] Invalid date format. Use YYYY-MM-DD (e.g., 2026-02-15).");
            }
        }
    }

    private static boolean readBoolean(String prompt) {
        while (true) {
            System.out.print(prompt);
            String raw = scanner.nextLine().trim().toLowerCase();
            if (raw.equals("yes") || raw.equals("y") || raw.equals("true")) return true;
            if (raw.equals("no") || raw.equals("n") || raw.equals("false")) return false;
            System.out.println("[ERROR] Please enter 'yes' or 'no'.");
        }
    }

}