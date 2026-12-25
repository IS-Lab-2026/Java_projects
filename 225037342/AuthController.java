package personalexpensetracker.controller;
import personalexpensetracker.model.DataStore;
import personalexpensetracker.view.LoginView;
import personalexpensetracker.view.DashboardView;
import javax.swing.JOptionPane;

public class AuthController {
    private final DataStore model;
    private final LoginView view;
    public AuthController(DataStore model, LoginView view) {
        this.model = model; this.view = view;
    }
    public void login(String username, String password) {
        if (model.login(username, password)) {
            view.openDashboard(username.trim());
        } else {
            view.showMessage("Incorrect username or password.", JOptionPane.ERROR_MESSAGE);
        }
    }
    public void register(String username, String password, String confirm) {
        if (!password.equals(confirm)) {
            view.showMessage("Passwords do not match.", JOptionPane.ERROR_MESSAGE); return;
        }
        if (model.register(username, password)) {
            view.showMessage("Account created. You can now log in.", JOptionPane.INFORMATION_MESSAGE);
            view.clearPasswordFields();
        } else {
            view.showMessage("Registration failed. Use a new username and a password of at least 6 characters.",
                    JOptionPane.ERROR_MESSAGE);
        }
    }
}
