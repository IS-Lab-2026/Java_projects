package edu.unibank.controller;

/**
 * Checked exception carrying student-friendly messages for banking rule violations.
 */
public class BankingException extends Exception {

    public BankingException(String message) {
        super(message);
    }

    public BankingException(String message, Throwable cause) {
        super(message, cause);
    }
}
