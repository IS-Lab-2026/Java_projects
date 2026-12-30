/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.studentmanagement.controller;
import com.studentmanagement.model.Student;
import com.studentmanagement.model.Course;
import com.studentmanagement.model.Department;
import com.studentmanagement.model.AcademicRecord;
import com.studentmanagement.model.Attendance;

import java.util.ArrayList;
/**
 *
 * @author maria
 */
public class ReportController {
public void generateStudentReport(ArrayList<Student> students) {

        System.out.println("\n===== STUDENT REPORT =====");
        System.out.println("Total Students: " + students.size());

        for (Student s : students) {
            System.out.println(s);
            System.out.println("----------------------");
        }
    }

    public void generateCourseReport(ArrayList<Course> courses) {

        System.out.println("\n===== COURSE REPORT =====");
        System.out.println("Total Courses: " + courses.size());

        for (Course c : courses) {
            System.out.println(c);
            System.out.println("----------------------");
        }
    }

    public void generateDepartmentReport(ArrayList<Department> departments) {

        System.out.println("\n===== DEPARTMENT REPORT =====");
        System.out.println("Total Departments: " + departments.size());

        for (Department d : departments) {
            System.out.println(d);
            System.out.println("----------------------");
        }
    }

    public void generateAcademicReport(ArrayList<AcademicRecord> records) {

        System.out.println("\n===== ACADEMIC REPORT =====");
        System.out.println("Total Academic Records: " + records.size());

        for (AcademicRecord r : records) {
            System.out.println(r);
            System.out.println("----------------------");
        }
    }

    public void generateAttendanceReport(ArrayList<Attendance> records) {

        System.out.println("\n===== ATTENDANCE REPORT =====");
        System.out.println("Total Attendance Records: " + records.size());

        for (Attendance a : records) {
            System.out.println(a);
            System.out.println("----------------------");
        }
    }    
}
