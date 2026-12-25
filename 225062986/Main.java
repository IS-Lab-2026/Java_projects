
package com.profitline;

import com.formdev.flatlaf.FlatLightLaf;
import com.profitline.config.Database;
import com.profitline.controller.AppController;
import com.profitline.controller.LoginController;
import com.profitline.dao.AnalyticsDAO;
import com.profitline.dao.ProductDAO;
import com.profitline.dao.TransactionDAO;
import com.profitline.dao.UserDAO;
import com.profitline.model.Session;
import com.profitline.model.User;
import com.profitline.service.AnalyticsService;
import com.profitline.service.AuthService;
import com.profitline.service.BusinessService;
import com.profitline.service.PermissionService;
import com.profitline.view.MainFrame;

import javax.swing.*;
import java.awt.*;

public class Main {

    private static AuthService auth;
    private static UserDAO userDAO;
    private static MainFrame mainFrame;

    public static void main(String[] args) {

        FlatLightLaf.setup();

        SwingUtilities.invokeLater(() -> {
            try {
                Database.initialize();

                userDAO = new UserDAO();
                auth = new AuthService(userDAO);

                if (!auth.ownerExists()) {
                    createFirstOwner();
                }

                showLogin();

            } catch (Exception e) {
                JOptionPane.showMessageDialog(
                        null,
                        "ProfitLine could not start:\n" + e.getMessage(),
                        "Startup Error",
                        JOptionPane.ERROR_MESSAGE
                );

                e.printStackTrace();
            }
        });
    }

    private static void createFirstOwner() throws Exception {

        JTextField name = new JTextField();
        JTextField username = new JTextField();
        JPasswordField password = new JPasswordField();

        JPanel panel = new JPanel(new GridLayout(0, 1, 5, 5));

        panel.add(new JLabel("Owner's Full Name"));
        panel.add(name);

        panel.add(new JLabel("Username"));
        panel.add(username);

        panel.add(new JLabel("Password (8 characters minimum)"));
        panel.add(password);

        int result = JOptionPane.showConfirmDialog(
                null,
                panel,
                "Create First Owner",
                JOptionPane.OK_CANCEL_OPTION,
                JOptionPane.PLAIN_MESSAGE
        );

        if (result != JOptionPane.OK_OPTION) {
            System.exit(0);
            return;
        }

        auth.createInitialOwner(
                name.getText().trim(),
                username.getText().trim(),
                new String(password.getPassword())
        );
    }

    private static void showLogin() {

        LoginController controller = new LoginController(
                auth,
                Main::openDashboard
        );

        controller.start();
    }

    private static void openDashboard(User user) {

        try {
            ProductDAO productDAO = new ProductDAO();
            TransactionDAO transactionDAO = new TransactionDAO();
            AnalyticsDAO analyticsDAO = new AnalyticsDAO();

            PermissionService permissionService = new PermissionService();

            BusinessService businessService = new BusinessService(
                    productDAO,
                    transactionDAO,
                    permissionService
            );

            AnalyticsService analyticsService = new AnalyticsService(
                    analyticsDAO,
                    permissionService
            );

            mainFrame = new MainFrame();

            new AppController(
                    businessService,
                    analyticsService,
                    transactionDAO,
                    mainFrame
            );

            mainFrame.onLogout(() -> {
                int choice = JOptionPane.showConfirmDialog(
                        mainFrame,
                        "Are you sure you want to log out?",
                        "Confirm Logout",
                        JOptionPane.YES_NO_OPTION
                );

                if (choice == JOptionPane.YES_OPTION) {
                    Session.logout();
                    mainFrame.dispose();
                    mainFrame = null;
                    showLogin();
                }
            });

            mainFrame.setLocationRelativeTo(null);
            mainFrame.setVisible(true);

        } catch (Exception e) {
            JOptionPane.showMessageDialog(
                    null,
                    "Could not open ProfitLine dashboard:\n" + e.getMessage(),
                    "Dashboard Error",
                    JOptionPane.ERROR_MESSAGE
            );

            e.printStackTrace();
        }
    }
}
