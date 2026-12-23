package edu.unibank.controller;

import edu.unibank.model.Student;
import edu.unibank.model.StudentDAO;
import edu.unibank.util.RwfAmounts;
import edu.unibank.util.SecurityUtil;

import java.math.BigDecimal;
import java.sql.SQLException;
import java.util.Optional;

/**
 * MVC Controller for Student Portal Login and Zero-Fee Account Registration.
 */
public class AuthController {

    private final StudentDAO studentDAO;

    public AuthController(StudentDAO studentDAO) {
        this.studentDAO = studentDAO;
    }

    public Student login(String studentId, char[] pin) throws BankingException {
        if (studentId == null || studentId.isBlank()) {
            throw new BankingException("Please enter your University Student ID.");
        }
        if (pin == null || pin.length < 4) {
            throw new BankingException("Please enter your 4+ digit PIN.");
        }

        try {
            Optional<Student> found = studentDAO.findById(studentId);
            if (found.isEmpty() || !SecurityUtil.verifyPin(studentId, pin, found.get().getPinHash())) {
                throw new BankingException("Invalid Student ID or PIN. Please try again.");
            }
            return found.get();
        } catch (SQLException e) {
            throw new BankingException("Unable to verify login right now: " + e.getMessage(), e);
        }
    }

    public Student registerStudent(String studentId, String fullName, char[] pin, BigDecimal monthlyBudget)
            throws BankingException {
        if (studentId == null || studentId.isBlank()) {
            throw new BankingException("Student ID is required (e.g., STU-2026).");
        }
        if (fullName == null || fullName.isBlank()) {
            throw new BankingException("Full name is required.");
        }
        if (pin == null || pin.length < 4) {
            throw new BankingException("PIN must be at least 4 characters.");
        }
        if (monthlyBudget == null || monthlyBudget.compareTo(BigDecimal.ZERO) <= 0) {
            throw new BankingException("Monthly budget allowance must be greater than RWF 0.");
        }
        try {
            RwfAmounts.toUnits(monthlyBudget);
        } catch (ArithmeticException e) {
            throw new BankingException("Monthly budget allowance must be a whole number of RWF.");
        }

        String normalizedId = studentId.trim().toUpperCase();
        try {
            if (studentDAO.findById(normalizedId).isPresent()) {
                throw new BankingException("A student account with ID " + normalizedId + " already exists.");
            }
            String pinHash = SecurityUtil.hashPin(normalizedId, pin);
            Student newStudent = new Student(normalizedId, fullName.trim(), pinHash, BigDecimal.ZERO, monthlyBudget);
            studentDAO.createStudent(newStudent);
            return newStudent;
        } catch (SQLException e) {
            throw new BankingException("Could not create student account: " + e.getMessage(), e);
        }
    }
}
