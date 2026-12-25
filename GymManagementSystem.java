
package com.gym.management;

import com.gym.management.model.Member;
import com.gym.management.model.Payment;
import com.gym.management.model.memebership;

import com.gym.management.controller.MemberController;
import com.gym.management.controller.PaymentController;
import com.gym.management.controller.memebershipController;

import com.gym.management.view.MemberView;
import com.gym.management.view.PaymentView;
import com.gym.management.view.memebershipView;

import java.util.ArrayList;
import java.util.Scanner;

public class GymManagementSystem {

    public static void main(String[] args) {

        Scanner scanner = new Scanner(System.in);

        ArrayList<Member> members = new ArrayList<>();
        ArrayList<Payment> payments = new ArrayList<>();

        MemberController memberController =
                new MemberController(members);

        PaymentController paymentController =
                new PaymentController(members, payments);

        memebershipController membershipController =
                new memebershipController();

        MemberView memberView = new MemberView();
        PaymentView paymentView = new PaymentView();
        memebershipView membershipView = new memebershipView();

        int choice = 0;

        while (choice != 8) {

            System.out.println("\n====================================");
            System.out.println("       GYM MANAGEMENT SYSTEM");
            System.out.println("====================================");
            System.out.println("1. Register New Member");
            System.out.println("2. View All Members");
            System.out.println("3. Search Member");
            System.out.println("4. Update Member Details");
            System.out.println("5. Delete Member");
            System.out.println("6. Record Payment");
            System.out.println("7. View All Payments");
            System.out.println("8. Exit");
            System.out.println("9. View Gym Membership Plans");
            System.out.println("====================================");

            System.out.print("Enter your choice: ");
            choice = scanner.nextInt();
            scanner.nextLine();

            switch (choice) {

                case 1: {
                    System.out.println("\n========== REGISTER NEW MEMBER ==========");

                    System.out.print("Enter Member ID: ");
                    int id = scanner.nextInt();
                    scanner.nextLine();

                    System.out.print("Enter Full Name: ");
                    String name = scanner.nextLine();

                    System.out.print("Enter Phone Number: ");
                    String phone = scanner.nextLine();

                    System.out.print("Enter Email: ");
                    String email = scanner.nextLine();

                    System.out.println("\n--- CHOOSE MEMBERSHIP PLAN ---");

                    membershipView.displayMemberships(
                            membershipController.getAllMemberships());

                    System.out.print("Enter Membership ID: ");
                    int membershipId = scanner.nextInt();
                    scanner.nextLine();

                    memebership selectedMembership =
                            membershipController.searchMembership(membershipId);

                    if (selectedMembership == null) {
                        System.out.println("Invalid membership ID!");
                        break;
                    }

                    String type = selectedMembership.getMembershipName();

                    Member member = new Member(
                            id, name, phone, email, type);

                    if (memberController.registerMember(member)) {
                        System.out.println("Member registered successfully!");
                    } else {
                        System.out.println("Member ID already exists!");
                    }
                    break;
                }

                case 2: {
                    memberView.displayMembers(
                            memberController.getAllMembers());
                    break;
                }

                case 3: {
                    System.out.print("Enter Member ID to search: ");
                    int id = scanner.nextInt();
                    scanner.nextLine();

                    Member member = memberController.searchMember(id);

                    if (member != null) {
                        memberView.displayMember(member);
                    } else {
                        System.out.println("Member not found!");
                    }
                    break;
                }

                case 4: {
                    System.out.print("Enter Member ID to update: ");
                    int id = scanner.nextInt();
                    scanner.nextLine();

                    System.out.print("Enter New Full Name: ");
                    String name = scanner.nextLine();

                    System.out.print("Enter New Phone Number: ");
                    String phone = scanner.nextLine();

                    System.out.print("Enter New Email: ");
                    String email = scanner.nextLine();

                    System.out.println("\nChoose a membership plan:");

                    membershipView.displayMemberships(
                            membershipController.getAllMemberships());

                    System.out.print("Enter New Membership ID: ");
                    int membershipId = scanner.nextInt();
                    scanner.nextLine();

                    memebership selectedMembership =
                            membershipController.searchMembership(membershipId);

                    if (selectedMembership == null) {
                        System.out.println("Invalid membership ID!");
                        break;
                    }

                    String type = selectedMembership.getMembershipName();

                    if (memberController.updateMember(
                            id, name, phone, email, type)) {
                        System.out.println("Member updated successfully!");
                    } else {
                        System.out.println("Member not found!");
                    }
                    break;
                }

                case 5: {
                    System.out.print("Enter Member ID to delete: ");
                    int id = scanner.nextInt();
                    scanner.nextLine();

                    if (memberController.deleteMember(id)) {
                        System.out.println("Member deleted successfully!");
                    } else {
                        System.out.println("Member not found!");
                    }
                    break;
                }

                case 6: {
                    System.out.println("\n========== RECORD PAYMENT ==========");

                    System.out.print("Enter Member ID: ");
                    int memberId = scanner.nextInt();

                    System.out.print("Enter Amount Paid: ");
                    double amount = scanner.nextDouble();
                    scanner.nextLine();

                    System.out.print("Enter Payment Method: ");
                    String method = scanner.nextLine();

                    if (paymentController.recordPayment(
                            memberId, amount, method)) {
                        System.out.println("Payment recorded successfully!");
                    } else {
                        System.out.println("Invalid Member ID or Amount!");
                    }
                    break;
                }

                case 7: {
                    paymentView.displayPayments(
                            paymentController.getPayments());
                    break;
                }

                case 8: {
                    System.out.println("Thank you for using Gym Management System!");
                    break;
                }

                case 9: {
                    membershipView.displayMemberships(
                            membershipController.getAllMemberships());
                    break;
                }

                default: {
                    System.out.println("Invalid choice! Please try again.");
                }
            }
        }

        scanner.close();
    }
}
