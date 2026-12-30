/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.studentmanagement.view;

import java.util.Scanner;
import com.studentmanagement.model.Department;

public class DepartmentView {

    private Scanner input = new Scanner(System.in);

    // Get valid positive department ID
    private int getValidID() {

        while (true) {
            System.out.print("Enter Department ID: ");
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

    // Get department details
    public Department getDepartmentDetails() {

        System.out.println("\n===== DEPARTMENT DETAILS =====");

        int id = getValidID();

        String name = getValidText("Enter Department Name: ");

        String code = getValidText("Enter Department Code: ");

        String description = getValidText("Enter Description: ");

        return new Department(id, name, code, description);
    }

    // Display one department
    public void displayDepartment(Department department) {

        if (department != null) {
            System.out.println(department);
        } else {
            System.out.println("Department not found!");
        }
    }

    // Display message
    public void showMessage(String message) {
        System.out.println(message);
    }
}