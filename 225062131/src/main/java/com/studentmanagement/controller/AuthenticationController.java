/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.studentmanagement.controller;
import com.studentmanagement.model.User;
import java.util.ArrayList;

/**
 *
 * @author maria
 */
public class AuthenticationController {
  private ArrayList<User> users = new ArrayList<>();

    private User loggedInUser;

    public AuthenticationController() {

        // Default administrator account
        users.add(new User("admin", "admin123", "Administrator"));

    }

    // Login
    public boolean login(String username, String password) {

        for (User user : users) {

            if (user.getUsername().equals(username)
                    && user.getPassword().equals(password)) {

                loggedInUser = user;

                return true;
            }
        }

        return false;
    }

    // Logout
    public void logout() {
        loggedInUser = null;
    }

    // Check logged-in user
    public User getLoggedInUser() {
        return loggedInUser;
    }  
}
