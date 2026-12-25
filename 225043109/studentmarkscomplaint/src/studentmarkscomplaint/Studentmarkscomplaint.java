/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Main.java to edit this template
 */

package studentmarkscomplaint;

import java.util.ArrayList;
import java.util.Scanner;

public class Studentmarkscomplaint {

    static Scanner input = new Scanner(System.in);

    static ArrayList<String> complaints = new ArrayList<>();

    public static void main(String[] args) {

        int choice;

        do {
            System.out.println("\n==================================");
            System.out.println(" STUDENTS MARKS COMPLAINT SYSTEM");
            System.out.println("==================================");
            System.out.println("1. Student Login");
            System.out.println("2. Lecturer Login");
            System.out.println("3. Admin Login");
            System.out.println("4. Exit");
            System.out.println("==================================");

            System.out.print("Choose an option: ");
            choice = input.nextInt();
            input.nextLine();

            switch (choice) {

                case 1:
                    studentMenu();
                    break;

                case 2:
                    lecturerMenu();
                    break;

                case 3:
                    adminMenu();
                    break;

                case 4:
                    System.out.println("Thank you for using the system!");
                    break;

                default:
                    System.out.println("Invalid choice. Try again.");
            }

        } while (choice != 4);

    }

    // STUDENT MENU
    public static void studentMenu() {

        int choice;

        do {
            System.out.println("\n========== STUDENT MENU ==========");
            System.out.println("1. Submit Marks Complaint");
            System.out.println("2. View My Complaints");
            System.out.println("3. Logout");

            System.out.print("Choose an option: ");
            choice = input.nextInt();
            input.nextLine();

            switch (choice) {

                case 1:
                    submitComplaint();
                    break;

                case 2:
                    viewComplaints();
                    break;

                case 3:
                    System.out.println("Student logged out.");
                    break;

                default:
                    System.out.println("Invalid choice.");
            }

        } while (choice != 3);

    }

    // SUBMIT COMPLAINT
    public static void submitComplaint() {

        System.out.println("\n====== SUBMIT MARKS COMPLAINT ======");

        System.out.print("Enter Student ID: ");
        String studentId = input.nextLine();

        System.out.print("Enter Student Name: ");
        String studentName = input.nextLine();

        System.out.print("Enter Course Name: ");
        String courseName = input.nextLine();

        System.out.print("Enter Marks Received: ");
        String marks = input.nextLine();

        System.out.print("Enter Complaint Description: ");
        String description = input.nextLine();

        String complaint =
                "Student ID: " + studentId
                + "\nStudent Name: " + studentName
                + "\nCourse: " + courseName
                + "\nMarks: " + marks
                + "\nDescription: " + description
                + "\nStatus: Pending"
                + "\n-------------------------------";

        complaints.add(complaint);

        System.out.println("\nComplaint submitted successfully!");
    }

    // VIEW COMPLAINTS
    public static void viewComplaints() {

        System.out.println("\n====== COMPLAINTS LIST ======");

        if (complaints.isEmpty()) {

            System.out.println("No complaints available.");

        } else {

            for (int i = 0; i < complaints.size(); i++) {

                System.out.println("\nComplaint " + (i + 1));
                System.out.println(complaints.get(i));

            }

        }

    }

    // LECTURER MENU
    public static void lecturerMenu() {

        int choice;

        do {
            System.out.println("\n========== LECTURER MENU ==========");
            System.out.println("1. View Student Complaints");
            System.out.println("2. Logout");

            System.out.print("Choose an option: ");
            choice = input.nextInt();
            input.nextLine();

            switch (choice) {

                case 1:
                    viewComplaints();
                    break;

                case 2:
                    System.out.println("Lecturer logged out.");
                    break;

                default:
                    System.out.println("Invalid choice.");
            }

        } while (choice != 2);

    }

    // ADMIN MENU
    public static void adminMenu() {

        int choice;

        do {
            System.out.println("\n========== ADMIN MENU ==========");
            System.out.println("1. View All Complaints");
            System.out.println("2. View Total Complaints");
            System.out.println("3. Logout");

            System.out.print("Choose an option: ");
            choice = input.nextInt();
            input.nextLine();

            switch (choice) {

                case 1:
                    viewComplaints();
                    break;

                case 2:
                    System.out.println(
                            "Total Complaints: " + complaints.size()
                    );
                    break;

                case 3:
                    System.out.println("Admin logged out.");
                    break;

                default:
                    System.out.println("Invalid choice.");
            }

        } while (choice != 3);

    }

}
