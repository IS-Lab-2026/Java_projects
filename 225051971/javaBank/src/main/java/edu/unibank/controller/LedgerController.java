package edu.unibank.controller;

import edu.unibank.model.Transaction;
import edu.unibank.model.TransactionDAO;

import java.sql.SQLException;
import java.util.List;

/**
 * MVC Controller for the Clear Activity Ledger screen.
 */
public class LedgerController {

    private final TransactionDAO transactionDAO;

    public LedgerController(TransactionDAO transactionDAO) {
        this.transactionDAO = transactionDAO;
    }

    public List<Transaction> getTransactions(String studentId, String categoryFilter) throws BankingException {
        try {
            return transactionDAO.findByStudentId(studentId, categoryFilter);
        } catch (SQLException e) {
            throw new BankingException("Could not load activity ledger: " + e.getMessage(), e);
        }
    }
}
