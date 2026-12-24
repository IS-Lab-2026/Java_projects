
package marketbridge;

import javax.swing.JOptionPane;

public class RegisterController {

    private RegisterView view;
    private UserModel model;
    private LoginView loginView;

    public RegisterController(
        RegisterView view,
        UserModel model,
        LoginView loginView
    ) {

        this.view = view;
        this.model = model;
        this.loginView = loginView;

        view.registerButton.addActionListener(e -> register());

        view.backButton.addActionListener(e -> view.dispose());
    }

    private void register() {

        String fullName =
            view.fullNameField.getText().trim();

        String username =
            view.usernameField.getText().trim();

        String password =
            new String(view.passwordField.getPassword());

        String confirmPassword =
            new String(view.confirmPasswordField.getPassword());

        String role =
            view.roleBox.getSelectedItem().toString();

        if (fullName.isEmpty() || username.isEmpty()
            || password.isEmpty() || confirmPassword.isEmpty()) {

            JOptionPane.showMessageDialog(
                view, "Please fill in all fields!"
            );
            return;
        }

        if (username.length() < 3) {
            JOptionPane.showMessageDialog(
                view, "Username must contain at least 3 characters."
            );
            return;
        }

        if (password.length() < 6) {
            JOptionPane.showMessageDialog(
                view, "Password must contain at least 6 characters."
            );
            return;
        }

        if (!password.equals(confirmPassword)) {

            JOptionPane.showMessageDialog(
                view, "Passwords do not match!"
            );
            return;
        }

        User newUser = new User(
            fullName,
            username,
            password,
            role
        );

        boolean registered = model.registerUser(newUser);

        if (registered) {

            JOptionPane.showMessageDialog(
                view,
                "Account created successfully! You can now login."
            );

            loginView.usernameField.setText(username);
            loginView.roleBox.setSelectedItem(role);

            view.dispose();

        } else {

            JOptionPane.showMessageDialog(
                view,
                "Username already exists. Choose another username."
            );
        }
    }
}
