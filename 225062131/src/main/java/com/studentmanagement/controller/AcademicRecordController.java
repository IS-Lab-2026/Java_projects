/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.studentmanagement.controller;
import com.studentmanagement.model.AcademicRecord;
import com.studentmanagement.database.FileManager;
import java.util.ArrayList;

public class AcademicRecordController {

    private ArrayList<AcademicRecord> records;
    private final String fileName = "academic_records.txt";

    public AcademicRecordController() {
        records = new ArrayList<>();
        loadRecords();
    }

    // Add Academic Record
    public boolean addRecord(AcademicRecord record) {

        for (AcademicRecord r : records) {
            if (r.getRecordId() == record.getRecordId()) {
                return false;
            }
        }

        records.add(record);
        saveRecords();

        return true;
    }

    // View All Records
    public ArrayList<AcademicRecord> getAllRecords() {
        return records;
    }

    // Search Record by ID
    public AcademicRecord searchRecord(int id) {

        for (AcademicRecord r : records) {
            if (r.getRecordId() == id) {
                return r;
            }
        }

        return null;
    }

    // Search Records by Student ID
    public ArrayList<AcademicRecord> searchByStudentId(int studentId) {

        ArrayList<AcademicRecord> result = new ArrayList<>();

        for (AcademicRecord r : records) {
            if (r.getStudentId() == studentId) {
                result.add(r);
            }
        }

        return result;
    }

    // Update Academic Record
    public boolean updateRecord(int id, String courseCode,
            double marks, String grade, String semester) {

        AcademicRecord r = searchRecord(id);

        if (r != null) {

            r.setCourseCode(courseCode);
            r.setMarks(marks);
            r.setGrade(grade);
            r.setSemester(semester);

            saveRecords();

            return true;
        }

        return false;
    }

    // Delete Academic Record
    public boolean deleteRecord(int id) {

        AcademicRecord r = searchRecord(id);

        if (r != null) {

            records.remove(r);
            saveRecords();

            return true;
        }

        return false;
    }

    // Save Records to File
    private void saveRecords() {

        ArrayList<String> data = new ArrayList<>();

        for (AcademicRecord r : records) {

            data.add(
                    r.getRecordId() + "|"
                    + r.getStudentId() + "|"
                    + r.getCourseCode() + "|"
                    + r.getMarks() + "|"
                    + r.getGrade() + "|"
                    + r.getSemester()
            );
        }

        FileManager.saveData(fileName, data);
    }

    // Load Records from File
    private void loadRecords() {

        ArrayList<String> data = FileManager.readData(fileName);

        for (String record : data) {

            String[] parts = record.split("\\|", -1);

            if (parts.length == 6) {

                try {

                    AcademicRecord r = new AcademicRecord(
                            Integer.parseInt(parts[0]),
                            Integer.parseInt(parts[1]),
                            parts[2],
                            Double.parseDouble(parts[3]),
                            parts[4],
                            parts[5]
                    );

                    records.add(r);

                } catch (NumberFormatException e) {

                    System.out.println(
                            "Invalid academic record: " + record
                    );
                }
            }
        }
    }
}