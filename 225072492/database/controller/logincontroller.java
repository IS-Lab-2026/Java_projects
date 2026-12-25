
package controller;

import database.UserDAO;
import model.ReportRepository;
import view.login;
import view.Dashboard;
import view.register;

import javax.swing.*;

public class logincontroller {

    private final login login;
    private final UserDAO userDAO;

    public logincontroller(login login, UserDAO userDAO) {

        this.login = login;
        this.userDAO = userDAO;

        login.getLoginButton().addActionListener(e -> handleLogin());

        login.getCreateAccountButton().addActionListener(e -> {

            login.setVisible(false);

            register registerScreen = new register();

            new RegistrationController(registerScreen, userDAO);

            registerScreen.setVisible(true);
        });
    }

    private void handleLogin() {

        String enteredUsername = login.getUsername();
        String enteredPassword = login.getPassword();

        if (enteredUsername.isEmpty() || enteredPassword.isEmpty()) {

            JOptionPane.showMessageDialog(
                    login,
                    "Please enter your username and password."
            );
            return;
        }

        int userId = userDAO.loginUser(
                enteredUsername,
                enteredPassword
        );

        if (userId != -1) {

            JOptionPane.showMessageDialog(
                    login,
                    "Login successful! Welcome to WaterWatch."
            );

            login.dispose();

            ReportRepository model = new ReportRepository();
            Dashboard dashboard = new Dashboard();

            new controller(model, dashboard);

            dashboard.setVisible(true);

        } else {

            JOptionPane.showMessageDialog(
                    login,
                    "Incorrect username or password. Please try again.",
                    "Login Failed",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }
}
