package edu.unibank.model;

import edu.unibank.util.RwfAmounts;

import java.math.BigDecimal;

/**
 * MVC Model representing a zero-interest student micro-loan.
 */
public class StudentLoan {

    private final int loanId;
    private final String studentId;
    private final String purpose;
    private final BigDecimal amount;
    private final String semesterDueDate;
    private final String status;

    public StudentLoan(int loanId, String studentId, String purpose, BigDecimal amount, String semesterDueDate, String status) {
        this.loanId = loanId;
        this.studentId = studentId;
        this.purpose = purpose;
        this.amount = RwfAmounts.fromUnits(RwfAmounts.toUnits(amount));
        this.semesterDueDate = semesterDueDate;
        this.status = status;
    }

    public int getLoanId() {
        return loanId;
    }

    public String getStudentId() {
        return studentId;
    }

    public String getPurpose() {
        return purpose;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public String getSemesterDueDate() {
        return semesterDueDate;
    }

    public String getStatus() {
        return status;
    }
}
