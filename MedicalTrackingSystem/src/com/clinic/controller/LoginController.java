package com.clinic.controller;

import com.clinic.dao.AuditDAO;
import com.clinic.dao.UserDAO;
import com.clinic.model.User;
import com.clinic.view.DashboardFrame;
import com.clinic.view.LoginFrame;

public class LoginController {

    private final LoginFrame view;
    private final UserDAO userDAO;

    public LoginController(LoginFrame view) {
        this.view = view;
        this.userDAO = new UserDAO();
        initController();
    }

    private void initController() {
        view.addLoginListener(e -> handleLogin());
    }

    private void handleLogin() {
        String username = view.getUsername();
        String password = view.getPassword();

        if (username.isEmpty() || password.isEmpty()) {
            view.showWarning("Please enter both username and password.");
            return;
        }

        User user = userDAO.authenticate(username, password);
        if (user != null) {
            AuditDAO.log(user.getUserId(), "USER_LOGIN", user.getUsername());
            new DashboardFrame(user).setVisible(true);
            view.dispose();
        } else {
            view.showError("Invalid username or password.");
            view.clearPassword();
        }
    }
}