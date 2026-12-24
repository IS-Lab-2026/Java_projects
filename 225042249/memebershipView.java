
package com.gym.management.view;

import com.gym.management.model.memebership;
import java.util.ArrayList;

public class memebershipView {

    public void displayMemberships(ArrayList<memebership> memberships) {

        System.out.println("\n========== GYM MEMBERSHIP PLANS ==========");

        for (memebership membership : memberships) {

            System.out.println("------------------------------");
            System.out.println("Membership ID: "
                    + membership.getMembershipId());

            System.out.println("Plan Name: "
                    + membership.getMembershipName());

            System.out.println("Duration: "
                    + membership.getDurationDays() + " days");

            System.out.println("Fee: "
                    + membership.getFee() + " RWF");
        }

        System.out.println("------------------------------");
    }

    public void displayMessage(String message) {
        System.out.println(message);
    }
}
