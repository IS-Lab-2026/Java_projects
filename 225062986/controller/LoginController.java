
package com.profitline.controller;

import com.profitline.model.User;
import com.profitline.model.Session;
import com.profitline.service.AuthService;
import com.profitline.view.LoginFrame;

import javax.swing.*;
import java.util.function.Consumer;

public class LoginController {

    private final AuthService service;
    private final LoginFrame frame;
    private final Consumer<User> success;

    public LoginController(AuthService service, Consumer<User> success) {
        this.service = service;
        this.success = success;
        this.frame = new LoginFrame(this::login);
    }

    public void start() {
        frame.setVisible(true);
    }

    private void login(String username, String password) {

        new SwingWorker<User,Void>() {

            protected User doInBackground() throws Exception {
                return service.login(username,password);
            }

            protected void done() {
                try {
                    User user = get();

                    if (user == null) {
                        frame.showError("Invalid username or password.");
                        return;
                    }

                    Session.start(user);
                    frame.closeWindow();
                    success.accept(user);

                } catch (Exception e) {
                    frame.showError("Login failed. Check your database.");
                    e.printStackTrace();
                }
            }
        }.execute();
    }
}
