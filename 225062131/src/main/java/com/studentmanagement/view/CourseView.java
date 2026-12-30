/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.studentmanagement.view;

import com.studentmanagement.model.Course;
import java.util.Scanner;

public class CourseView {

    private Scanner input = new Scanner(System.in);

    // Get a valid positive integer
    private int getValidNumber(String message) {

        while (true) {
            System.out.print(message);
            String value = input.nextLine().trim();

            try {
                int number = Integer.parseInt(value);

                if (number > 0) {
                    return number;
                }

                System.out.println("Enter a number greater than zero.");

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

    // Get course details
    public Course getCourseDetails() {

        System.out.println("\n===== ADD NEW COURSE =====");

        int id = getValidNumber("Enter Course ID: ");

        String name = getValidText("Enter Course Name: ");

        String code = getValidText("Enter Course Code: ");

        int credits = getValidNumber("Enter Credits: ");

        String department = getValidText("Enter Department: ");

        return new Course(id, name, code, credits, department);
    }

    // Display course
    public void displayCourse(Course course) {

        if (course != null) {
            System.out.println(course);
        } else {
            System.out.println("Course not found!");
        }
    }
}