package edu.unibank.model;

import java.math.BigDecimal;
import java.math.RoundingMode;

/**
 * MVC Model representing a plain-language activity ledger entry.
 */
public class Transaction {

    private final int recordId;
    private final String studentId;
    private final String category;
    private final BigDecimal amount;
    private final String description;
    private final String timestamp;

    public Transaction(int recordId, String studentId, String category, BigDecimal amount, String description, String timestamp) {
        this.recordId = recordId;
        this.studentId = studentId;
        this.category = category;
        this.amount = amount.setScale(2, RoundingMode.HALF_UP);
        this.description = description;
        this.timestamp = timestamp;
    }

    public int getRecordId() {
        return recordId;
    }

    public String getStudentId() {
        return studentId;
    }

    public String getCategory() {
        return category;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public String getDescription() {
        return description;
    }

    public String getTimestamp() {
        return timestamp;
    }

    /**
     * Converts raw database categories into friendly labels for the Activity Ledger table.
     */
    public String getReadableCategory() {
        return switch (category) {
            case "DEPOSIT" -> "Deposit";
            case "TRANSFER_OUT" -> "Peer Transfer (Sent)";
            case "TRANSFER_IN" -> "Peer Transfer (Received)";
            case "LOAN_DISBURSEMENT" -> "0% Loan Disbursement";
            case "LOAN_REPAYMENT" -> "Loan Repayment";
            default -> category;
        };
    }
}
