package com.mycompany.tailoringmanagement.controller;

import com.mycompany.tailoringmanagement.AuthDAO;

/** Validates login input and delegates password verification to AuthDAO. */
public class AuthenticationController {
    public boolean login(String username, char[] password) throws Exception {
        if (username == null || username.trim().isEmpty())
            throw new IllegalArgumentException("Enter your username.");
        if (password == null || password.length == 0)
            throw new IllegalArgumentException("Enter your password.");
        return AuthDAO.login(username.trim(), password);
    }
}
