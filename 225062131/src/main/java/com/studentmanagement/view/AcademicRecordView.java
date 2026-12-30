/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.studentmanagement.view;

import java.util.Scanner;
import com.studentmanagement.model.AcademicRecord;

public class AcademicRecordView {

    private Scanner input = new Scanner(System.in);

    // Get a valid positive integer
    private int getValidID(String message) {

        while (true) {
            System.out.print(message);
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

    // Get non-empty text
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

    // Get valid marks between 0 and 100
    private double getValidMarks() {

        while (true) {
            System.out.print("Enter Marks (0-100): ");
            String value = input.nextLine().trim();

            try {
                double marks = Double.parseDouble(value);

                if (Double.isFinite(marks) && marks >= 0 && marks <= 100) {
                    return marks;
                }

                System.out.println("Marks must be between 0 and 100.");

            } catch (NumberFormatException e) {
                System.out.println("Please enter valid numeric marks.");
            }
        }
    }

    // Get academic record details
    public AcademicRecord getRecordDetails() {

        System.out.println("\n===== ACADEMIC RECORD DETAILS =====");

        int recordId = getValidID("Enter Record ID: ");

        int studentId = getValidID("Enter Student ID: ");

        String courseCode = getValidText("Enter Course Code: ");

        double marks = getValidMarks();

        String grade = getValidText("Enter Grade: ");

        String semester = getValidText("Enter Semester: ");

        return new AcademicRecord(recordId, studentId,
                courseCode, marks, grade, semester);
    }

    // Display academic record
    public void displayRecord(AcademicRecord record) {

        if (record != null) {
            System.out.println(record);
        } else {
            System.out.println("Academic record not found!");
        }
    }

    // Display message
    public void showMessage(String message) {
        System.out.println(message);
    }
}