
package marketbridge;

import javax.swing.JOptionPane;

public class LoginController {

    private LoginView loginView;
    private UserModel userModel;
    private ProductModel productModel;

    public LoginController(
        LoginView loginView,
        UserModel userModel,
        ProductModel productModel
    ) {

        this.loginView = loginView;
        this.userModel = userModel;
        this.productModel = productModel;

        loginView.loginButton.addActionListener(e -> login());

        loginView.registerButton.addActionListener(
            e -> openRegistration()
        );
    }

    private void openRegistration() {

        RegisterView registerView = new RegisterView();

        new RegisterController(
            registerView,
            userModel,
            loginView
        );

        registerView.setVisible(true);
    }

    private void login() {

        String username =
            loginView.usernameField.getText().trim();

        String password =
            new String(loginView.passwordField.getPassword());

        String role =
            loginView.roleBox.getSelectedItem().toString();

        User user = userModel.loginUser(
            username,
            password,
            role
        );

        if (user != null) {

            MarketBridgeView dashboard =
                new MarketBridgeView(role);

            new MarketBridgeController(
                productModel,
                dashboard,
                role
            );

            dashboard.setVisible(true);

            loginView.dispose();

        } else {

            JOptionPane.showMessageDialog(
                loginView,
                "Invalid username, password or account type!"
            );
        }
    }
}

