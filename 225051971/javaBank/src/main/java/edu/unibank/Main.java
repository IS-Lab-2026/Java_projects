package edu.unibank;

import edu.unibank.controller.AppContext;
import edu.unibank.model.DatabaseManager;
import edu.unibank.view.LoginFrame;

import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;

/**
 * UniBank Desktop Application Entry Point.
 * Initializes the SQLite relational database and launches Screen 1 (Student Portal Login)
 * on the Swing Event Dispatch Thread (EDT).
 */
public class Main {

    public static void main(String[] args) {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception ignored) {
            // Fall back cleanly to default Swing look and feel
        }

        DatabaseManager dbManager = new DatabaseManager();
        try {
            dbManager.initializeDatabase();
        } catch (Exception e) {
            JOptionPane.showMessageDialog(
                    null,
                    "Failed to initialize UniBank SQLite database:\n" + e.getMessage(),
                    "Startup Error",
                    JOptionPane.ERROR_MESSAGE
            );
            System.exit(1);
        }

        AppContext context = new AppContext(dbManager);
        SwingUtilities.invokeLater(() -> {
            LoginFrame loginFrame = new LoginFrame(context);
            loginFrame.setVisible(true);
        });
    }
}
