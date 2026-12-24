package edu.unibank.model;

import java.math.BigDecimal;
import java.math.RoundingMode;

/**
 * MVC Model representing a UniBank student account.
 */
public class Student {

    private final String studentId;
    private final String name;
    private final String pinHash;
    private BigDecimal walletBalance;
    private BigDecimal monthlyBudget;

    public Student(String studentId, String name, String pinHash, BigDecimal walletBalance, BigDecimal monthlyBudget) {
        this.studentId = studentId;
        this.name = name;
        this.pinHash = pinHash;
        this.walletBalance = walletBalance.setScale(2, RoundingMode.HALF_UP);
        this.monthlyBudget = monthlyBudget.setScale(2, RoundingMode.HALF_UP);
    }

    public String getStudentId() {
        return studentId;
    }

    public String getName() {
        return name;
    }

    public String getPinHash() {
        return pinHash;
    }

    public BigDecimal getWalletBalance() {
        return walletBalance;
    }

    public void setWalletBalance(BigDecimal walletBalance) {
        this.walletBalance = walletBalance.setScale(2, RoundingMode.HALF_UP);
    }

    public BigDecimal getMonthlyBudget() {
        return monthlyBudget;
    }

    public void setMonthlyBudget(BigDecimal monthlyBudget) {
        this.monthlyBudget = monthlyBudget.setScale(2, RoundingMode.HALF_UP);
    }
}
