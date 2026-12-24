
package com.gym.management.view;

import com.gym.management.model.Member;
import java.util.ArrayList;

public class MemberView {

    // Display one member
    public void displayMember(Member member) {

        System.out.println("------------------------------");
        System.out.println("MEMBER INFORMATION");
        System.out.println("------------------------------");

        System.out.println("Member ID: " + member.getMemberId());
        System.out.println("Full Name: " + member.getFullName());
        System.out.println("Phone Number: " + member.getPhoneNumber());
        System.out.println("Email: " + member.getEmail());
        System.out.println("Membership Type: " + member.getMembershipType());

        System.out.println("------------------------------");
    }

    // Display all members
    public void displayMembers(ArrayList<Member> members) {

        if (members.isEmpty()) {

            System.out.println("No members registered yet.");

        } else {

            System.out.println("\n========== REGISTERED MEMBERS ==========");

            for (Member member : members) {
                displayMember(member);
            }
        }
    }

    // Display messages
    public void displayMessage(String message) {

        System.out.println(message);
    }
}
