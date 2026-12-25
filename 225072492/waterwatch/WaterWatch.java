
package com.waterwatch.waterwatch;

import controller.logincontroller;
import database.UserDAO;
import view.login;

import javax.swing.*;

public class WaterWatch {

    public static void main(String[] args) {

        try {
            UIManager.setLookAndFeel(
                    UIManager.getSystemLookAndFeelClassName()
            );
        } catch (Exception ignored) {
        }

        SwingUtilities.invokeLater(() -> {

            UserDAO userDAO = new UserDAO();

            login loginScreen = new login();

            new logincontroller(
                    loginScreen,
                    userDAO
            );

            loginScreen.setVisible(true);
        });
    }
}
