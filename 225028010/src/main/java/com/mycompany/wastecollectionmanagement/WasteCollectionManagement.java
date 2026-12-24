package com.mycompany.wastecollectionmanagement;

import java.sql.Connection;
import java.sql.SQLException;
import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;

public class WasteCollectionManagement {

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            applyLookAndFeel();
            checkDatabaseConnection();

            loginframe frame = new loginframe();
            frame.setLocationRelativeTo(null);
            frame.setVisible(true);
        });
    }

    public static void showLogin() {
        loginframe frame = new loginframe();
        frame.setLocationRelativeTo(null);
        frame.setVisible(true);
    }

    public static void showRegister() {
        registerframe frame = new registerframe();
        frame.setLocationRelativeTo(null);
        frame.setVisible(true);
    }

    public static void showResidentDashboard(int residentId, String residentName) {
        ResidentDashboard frame = new ResidentDashboard(residentId, residentName);
        frame.setLocationRelativeTo(null);
        frame.setVisible(true);
    }

    public static void showAdminDashboard(int adminId, String adminName) {
        AdminDashboard frame = new AdminDashboard(adminId, adminName);
        frame.setLocationRelativeTo(null);
        frame.setVisible(true);
    }

    public static Connection getConnection() throws SQLException {
        return DBConnection.getConnection();
    }

    private static void checkDatabaseConnection() {
        try (Connection con = DBConnection.getConnection()) {
            if (con == null || con.isClosed()) {
                showDbWarning("Database connection returned closed.");
            }
        } catch (SQLException ex) {
            showDbWarning(ex.getMessage());
        }
    }

    private static void showDbWarning(String details) {
        JOptionPane.showMessageDialog(
                null,
                "Database connection failed:\n" + details,
                "Startup Warning",
                JOptionPane.WARNING_MESSAGE
        );
    }

    private static void applyLookAndFeel() {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception ignored) {
        }
    }
}
