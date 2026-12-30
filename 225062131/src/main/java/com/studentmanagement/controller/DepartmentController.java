/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.studentmanagement.controller;

import com.studentmanagement.model.Department;
import com.studentmanagement.database.FileManager;
import java.util.ArrayList;

public class DepartmentController {

    private ArrayList<Department> departments;
    private final String fileName = "departments.txt";

    public DepartmentController() {
        departments = new ArrayList<>();
        loadDepartments();
    }

    // Add Department
    public boolean addDepartment(Department department) {

        for (Department d : departments) {

            if (d.getDepartmentId() == department.getDepartmentId()
                    || d.getDepartmentCode().equalsIgnoreCase(
                            department.getDepartmentCode())) {

                return false;
            }
        }

        departments.add(department);
        saveDepartments();

        return true;
    }

    // View All Departments
    public ArrayList<Department> getAllDepartments() {
        return departments;
    }

    // Search Department
    public Department searchDepartment(int id) {

        for (Department d : departments) {

            if (d.getDepartmentId() == id) {
                return d;
            }
        }

        return null;
    }

    // Update Department
    public boolean updateDepartment(int id, String name,
            String code, String description) {

        Department d = searchDepartment(id);

        if (d != null) {

            d.setDepartmentName(name);
            d.setDepartmentCode(code);
            d.setDescription(description);

            saveDepartments();

            return true;
        }

        return false;
    }

    // Delete Department
    public boolean deleteDepartment(int id) {

        Department d = searchDepartment(id);

        if (d != null) {

            departments.remove(d);
            saveDepartments();

            return true;
        }

        return false;
    }

    // Save Departments to File
    private void saveDepartments() {

        ArrayList<String> data = new ArrayList<>();

        for (Department d : departments) {

            data.add(
                    d.getDepartmentId() + "|"
                    + d.getDepartmentName() + "|"
                    + d.getDepartmentCode() + "|"
                    + d.getDescription()
            );
        }

        FileManager.saveData(fileName, data);
    }

    // Load Departments from File
    private void loadDepartments() {

        ArrayList<String> data = FileManager.readData(fileName);

        for (String record : data) {

            String[] parts = record.split("\\|", -1);

            if (parts.length == 4) {

                try {

                    Department d = new Department(
                            Integer.parseInt(parts[0]),
                            parts[1],
                            parts[2],
                            parts[3]
                    );

                    departments.add(d);

                } catch (NumberFormatException e) {

                    System.out.println(
                            "Invalid department record: " + record
                    );
                }
            }
        }
    }
}