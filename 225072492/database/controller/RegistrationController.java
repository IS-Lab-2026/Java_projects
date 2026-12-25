
package controller;

import database.UserDAO;
import view.register;
import view.login;
import javax.swing.JOptionPane;

public class RegistrationController {

    private final register register;
    private final UserDAO userDAO;

    public RegistrationController(register register, UserDAO userDAO) {

        this.register = register;
        this.userDAO = userDAO;

        register.getRegisterButton().addActionListener(
                e -> handleRegistration()
        );

        register.getBackButton().addActionListener(e -> {
            register.dispose();

            login loginScreen = new login();
            new logincontroller(loginScreen, userDAO);
            loginScreen.setVisible(true);
        });
    }

    private void handleRegistration() {

        String fullName = register.getFullName();
        String username = register.getUsername();
        String email = register.getEmail();
        String password = register.getPassword();
        String confirmPassword = register.getConfirmPassword();

        if (fullName.isEmpty() || username.isEmpty()
                || email.isEmpty() || password.isEmpty()
                || confirmPassword.isEmpty()) {

            JOptionPane.showMessageDialog(
                    register,
                    "Please fill in all fields.",
                    "Missing Information",
                    JOptionPane.WARNING_MESSAGE
            );
            return;
        }

        if (!email.matches("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+$")) {

            JOptionPane.showMessageDialog(
                    register,
                    "Please enter a valid email address.",
                    "Invalid Email",
                    JOptionPane.WARNING_MESSAGE
            );
            return;
        }

        if (password.length() < 8) {

            JOptionPane.showMessageDialog(
                    register,
                    "Password must contain at least 8 characters.",
                    "Weak Password",
                    JOptionPane.WARNING_MESSAGE
            );
            return;
        }

        if (!password.equals(confirmPassword)) {

            JOptionPane.showMessageDialog(
                    register,
                    "Passwords do not match.",
                    "Password Error",
                    JOptionPane.ERROR_MESSAGE
            );
            return;
        }

        boolean registered = userDAO.registerUser(
                fullName,
                username,
                email,
                password,
                "USER"
        );

        if (registered) {

            JOptionPane.showMessageDialog(
                    register,
                    "Account created successfully! You can now log in.",
                    "Registration Successful",
                    JOptionPane.INFORMATION_MESSAGE
            );

            register.dispose();

            login loginScreen = new login();
            new logincontroller(loginScreen, userDAO);
            loginScreen.setVisible(true);

        } else {

            JOptionPane.showMessageDialog(
                    register,
                    "Username or email already exists, or registration failed.",
                    "Registration Failed",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }
}
