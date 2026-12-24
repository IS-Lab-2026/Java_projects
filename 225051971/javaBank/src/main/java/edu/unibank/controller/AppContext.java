package edu.unibank.controller;

import edu.unibank.model.DatabaseManager;
import edu.unibank.model.LoanDAO;
import edu.unibank.model.StudentDAO;
import edu.unibank.model.TransactionDAO;

/**
 * Simple dependency container wiring Models, DAOs, and Controllers together (KISS).
 */
public class AppContext {

    private final DatabaseManager dbManager;
    private final AuthController authController;
    private final WalletController walletController;
    private final LoanController loanController;
    private final LedgerController ledgerController;

    public AppContext(DatabaseManager dbManager) {
        this.dbManager = dbManager;
        Object sharedTxLock = new Object();

        StudentDAO studentDAO = new StudentDAO(dbManager);
        LoanDAO loanDAO = new LoanDAO(dbManager);
        TransactionDAO transactionDAO = new TransactionDAO(dbManager);

        this.authController = new AuthController(studentDAO);
        this.walletController = new WalletController(dbManager, studentDAO, transactionDAO, sharedTxLock);
        this.loanController = new LoanController(dbManager, studentDAO, loanDAO, transactionDAO, sharedTxLock);
        this.ledgerController = new LedgerController(transactionDAO);
    }

    public DatabaseManager getDbManager() {
        return dbManager;
    }

    public AuthController getAuthController() {
        return authController;
    }

    public WalletController getWalletController() {
        return walletController;
    }

    public LoanController getLoanController() {
        return loanController;
    }

    public LedgerController getLedgerController() {
        return ledgerController;
    }
}
