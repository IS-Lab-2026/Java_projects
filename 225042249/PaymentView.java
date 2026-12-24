
package com.gym.management.view;

import com.gym.management.model.Payment;
import java.util.ArrayList;

public class PaymentView {

    // Display one payment
    public void displayPayment(Payment payment) {

        System.out.println("------------------------------");
        System.out.println("       PAYMENT INFORMATION");
        System.out.println("------------------------------");

        System.out.println("Member ID: "
                + payment.getMemberId());

        System.out.println("Amount Paid: "
                + payment.getAmount() + " RWF");

        System.out.println("Payment Method: "
                + payment.getPaymentMethod());

        System.out.println("Payment Date: "
                + payment.getPaymentDate());

        System.out.println("------------------------------");
    }

    // Display all payments
    public void displayPayments(ArrayList<Payment> payments) {

        if (payments.isEmpty()) {

            System.out.println("No payments recorded yet.");

        } else {

            System.out.println("\n========== PAYMENT RECORDS ==========");

            for (Payment payment : payments) {

                displayPayment(payment);
            }
        }
    }
}
