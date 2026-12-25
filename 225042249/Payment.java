
package com.gym.management.model;

import java.time.LocalDate;

public class Payment {

    private int memberId;
    private double amount;
    private String paymentMethod;
    private LocalDate paymentDate;

    // Constructor
    public Payment(int memberId, double amount,
                   String paymentMethod) {

        this.memberId = memberId;
        this.amount = amount;
        this.paymentMethod = paymentMethod;
        this.paymentDate = LocalDate.now();
    }

    // Getters
    public int getMemberId() {
        return memberId;
    }

    public double getAmount() {
        return amount;
    }

    public String getPaymentMethod() {
        return paymentMethod;
    }

    public LocalDate getPaymentDate() {
        return paymentDate;
    }

    // Setters
    public void setAmount(double amount) {
        this.amount = amount;
    }

    public void setPaymentMethod(String paymentMethod) {
        this.paymentMethod = paymentMethod;
    }
}
