package com.kigalimarket.controller;

import com.kigalimarket.dao.UserDAO;
import com.kigalimarket.model.User;
import com.kigalimarket.view.LoginView;
import java.sql.SQLException;
import java.util.function.Consumer;

public class LoginController {

    private final LoginView view;
    private final UserDAO userDAO;
    private final Consumer<User> onLoginSuccess;

    public LoginController(LoginView view, UserDAO userDAO, Consumer<User> onLoginSuccess) {
        this.view = view;
        this.userDAO = userDAO;
        this.onLoginSuccess = onLoginSuccess;

        this.view.addLoginListener(e -> handleLogin());
        this.view.addRegisterListener(e -> handleRegister());
    }

    private void handleLogin() {
        view.clearLoginStatus();
        String username = view.getLoginUsername().trim();
        String password = view.getLoginPassword();

        if (username.isEmpty() || password.isEmpty()) {
            view.showLoginError("Please enter both username and password.");
            return;
        }

        try {
            User authenticatedUser = userDAO.authenticate(username, password);
            if (authenticatedUser == null) {
                view.showLoginError("Invalid username or password.");
                return;
            }

            view.dispose();
            onLoginSuccess.accept(authenticatedUser);
        } catch (SQLException ex) {
            view.showLoginError("Database error: " + ex.getMessage());
        }
    }

    private void handleRegister() {
        String username = view.getRegisterUsername().trim();
        String password = view.getRegisterPassword();
        String confirmPassword = view.getRegisterConfirmPassword();

        if (username.isEmpty() || password.isEmpty() || confirmPassword.isEmpty()) {
            view.showRegisterError("All fields are required.");
            return;
        }
        if (username.length() < 3) {
            view.showRegisterError("Username must be at least 3 characters.");
            return;
        }
        if (password.length() < 4) {
            view.showRegisterError("Password must be at least 4 characters.");
            return;
        }
        if (!password.equals(confirmPassword)) {
            view.showRegisterError("Passwords do not match.");
            return;
        }

        try {
            User newUser = new User(username, password, "USER");
            boolean created = userDAO.registerUser(newUser);
            if (!created) {
                view.showRegisterError("Username is already taken. Try another.");
                return;
            }

            view.clearRegisterFields();
            view.showRegisterSuccess("Account created! You can sign in now.");
            view.prefillLoginAndSwitch(username);
            view.showLoginError("Account created! Enter your password to sign in.");
        } catch (SQLException ex) {
            view.showRegisterError("Database error: " + ex.getMessage());
        }
    }
}