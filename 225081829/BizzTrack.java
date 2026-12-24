package com.mycompany.bizztrack;

import javax.swing.*;
import java.awt.*;

public class BizzTrack {

    public static void main(String[] args) {
        DatabaseManager.initializeDatabase();

        SwingUtilities.invokeLater(() -> {
            JFrame frame = new JFrame("BizTrack Management System");
            frame.setSize(650, 520);
            frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            frame.setLocationRelativeTo(null);

            CardLayout cardLayout = new CardLayout();
            JPanel mainPanel = new JPanel(cardLayout);

            DashboardPanel dashboardPanel = new DashboardPanel(
                    () -> cardLayout.show(mainPanel, "Login")
            );

            LoginPanel loginPanel = new LoginPanel(
                    () -> {
                        dashboardPanel.refreshReport();
                        cardLayout.show(mainPanel, "Dashboard");
                    },
                    () -> cardLayout.show(mainPanel, "Register")
            );

            RegisterPanel registerPanel = new RegisterPanel(
                    () -> cardLayout.show(mainPanel, "Login")
            );

            mainPanel.add(loginPanel, "Login");
            mainPanel.add(registerPanel, "Register");
            mainPanel.add(dashboardPanel, "Dashboard");

            frame.add(mainPanel);
            cardLayout.show(mainPanel, "Login");
            frame.setVisible(true);
        });
    }
}