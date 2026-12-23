package edu.unibank.model;

import edu.unibank.util.RwfAmounts;

import java.math.BigDecimal;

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
        this.walletBalance = RwfAmounts.fromUnits(RwfAmounts.toUnits(walletBalance));
        this.monthlyBudget = RwfAmounts.fromUnits(RwfAmounts.toUnits(monthlyBudget));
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
        this.walletBalance = RwfAmounts.fromUnits(RwfAmounts.toUnits(walletBalance));
    }

    public BigDecimal getMonthlyBudget() {
        return monthlyBudget;
    }

    public void setMonthlyBudget(BigDecimal monthlyBudget) {
        this.monthlyBudget = RwfAmounts.fromUnits(RwfAmounts.toUnits(monthlyBudget));
    }
}
