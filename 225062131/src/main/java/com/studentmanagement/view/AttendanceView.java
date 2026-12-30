/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.studentmanagement.view;

import com.studentmanagement.model.Attendance;
import java.util.Scanner;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;

public class AttendanceView {

    private Scanner input = new Scanner(System.in);

    // Get valid positive ID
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

    // Validate date
    private String getValidDate() {

        while (true) {
            System.out.print("Enter Date (YYYY-MM-DD): ");
            String date = input.nextLine().trim();

            try {
                LocalDate parsedDate = LocalDate.parse(date);

                if (parsedDate.toString().equals(date)) {
                    return date;
                }

                System.out.println("Use YYYY-MM-DD format.");

            } catch (DateTimeParseException e) {
                System.out.println("Invalid date. Example: 2026-12-22");
            }
        }
    }

    // Validate attendance status
    private String getValidStatus() {

        while (true) {
            String status = getValidText(
                    "Enter Status (Present/Absent): ");

            if (status.equalsIgnoreCase("Present")) {
                return "Present";
            }

            if (status.equalsIgnoreCase("Absent")) {
                return "Absent";
            }

            System.out.println("Enter Present or Absent.");
        }
    }

    // Get attendance details
    public Attendance getAttendanceDetails() {

        System.out.println("\n===== ATTENDANCE DETAILS =====");

        int attendanceId = getValidID("Enter Attendance ID: ");

        int studentId = getValidID("Enter Student ID: ");

        String courseCode = getValidText("Enter Course Code: ");

        String date = getValidDate();

        String status = getValidStatus();

        return new Attendance(attendanceId, studentId,
                courseCode, date, status);
    }

    // Display attendance details
    public void displayAttendance(Attendance attendance) {

        if (attendance != null) {
            System.out.println(attendance);
        } else {
            System.out.println("Attendance record not found!");
        }
    }

    // Display messages
    public void showMessage(String message) {
        System.out.println(message);
    }
}