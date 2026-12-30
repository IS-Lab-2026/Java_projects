package com.studentmanagement.view;

import com.studentmanagement.model.Student;
import java.util.Scanner;

public class StudentView {

    private Scanner input = new Scanner(System.in);

    private int getValidID() {
        while (true) {
            System.out.print("Enter Student ID: ");
            String value = input.nextLine().trim();

            try {
                int id = Integer.parseInt(value);

                if (id > 0) {
                    return id;
                }

                System.out.println("ID must be greater than zero.");

            } catch (NumberFormatException e) {
                System.out.println("Please enter numbers only.");
            }
        }
    }

    private String getValidText(String message) {
        while (true) {
            System.out.print(message);
            String value = input.nextLine().trim();

            if (!value.isEmpty()) {
                return value;
            }

            System.out.println("This field cannot be empty.");
        }
    }

    public Student getStudentDetails() {

        System.out.println("\n===== STUDENT REGISTRATION =====");

        int id = getValidID();

        String firstName = getValidText("Enter First Name: ");
        String lastName = getValidText("Enter Last Name: ");

        String gender;

        while (true) {
            gender = getValidText("Enter Gender (Male/Female): ");

            if (gender.equalsIgnoreCase("Male")
                    || gender.equalsIgnoreCase("Female")) {
                break;
            }

            System.out.println("Enter Male or Female.");
        }

        String email;

        while (true) {
            email = getValidText("Enter Email: ");

            if (email.matches("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$")) {
                break;
            }

            System.out.println("Please enter a valid email address.");
        }

        String phone;

        while (true) {
            phone = getValidText("Enter Phone: ");

            if (phone.matches("\\+?[0-9]{10,15}")) {
                break;
            }

            System.out.println("Enter a valid phone number (10-15 digits).");
        }

        String department = getValidText("Enter Department: ");

        return new Student(id, firstName, lastName,
                gender, email, phone, department);
    }

    public void showMessage(String message) {
        System.out.println(message);
    }

    public void displayStudent(Student student) {

        if (student != null) {
            System.out.println("\n" + student);
        } else {
            System.out.println("Student not found!");
        }
    }
}