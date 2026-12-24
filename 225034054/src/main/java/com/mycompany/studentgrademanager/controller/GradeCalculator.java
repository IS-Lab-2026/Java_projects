package com.mycompany.studentgrademanager.controller;

public class GradeCalculator {

    public static double calculateTotal(double continuousAssessment, double examScore) {
        return continuousAssessment + examScore;
    }

    public static String calculateGrade(double total) {
        if (total >= 80) {
            return "A";
        }
        if (total >= 70) {
            return "B";
        }
        if (total >= 60) {
            return "C";
        }
        if (total >= 50) {
            return "D";
        }
        return "F";
    }

    public static String calculateRemark(double total) {
        return total >= 50 ? "Pass" : "Fail";
    }
}