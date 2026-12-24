
package com.gym.management.controller;

import com.gym.management.model.Member;
import com.gym.management.model.Payment;
import java.util.ArrayList;

public class PaymentController {

    private ArrayList<Member> members;
    private ArrayList<Payment> payments;

    // Constructor
    public PaymentController(ArrayList<Member> members,
                             ArrayList<Payment> payments) {

        this.members = members;
        this.payments = payments;
    }

    // Check if member exists
    public boolean memberExists(int memberId) {

        for (Member member : members) {

            if (member.getMemberId() == memberId) {
                return true;
            }
        }

        return false;
    }

    // Record payment
    public boolean recordPayment(int memberId,
                                 double amount,
                                 String method) {

        if (!memberExists(memberId) || amount <= 0) {
            return false;
        }

        Payment payment = new Payment(
                memberId, amount, method
        );

        payments.add(payment);

        return true;
    }

    // Get all payments
    public ArrayList<Payment> getPayments() {

        return payments;
    }
}
