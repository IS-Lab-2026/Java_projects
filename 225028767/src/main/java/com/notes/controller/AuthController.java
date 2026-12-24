package com.notes.controller;

import com.notes.model.NoteDao;
import com.notes.model.User;
import com.notes.model.UserDao;
import com.notes.service.GeminiService;
import com.notes.view.LoginFrame;
import com.notes.view.MainFrame;

import javax.swing.*;
import java.util.Arrays;
import java.util.Optional;

/**
 * Controller coordinating user authentication and transitions between LoginFrame and MainFrame.
 */
public class AuthController {

    private final LoginFrame loginView;
    private final UserDao userDao;
    private final NoteDao noteDao;
    private final GeminiService geminiService;

    public AuthController(
            LoginFrame loginView,
            UserDao userDao,
            NoteDao noteDao,
            GeminiService geminiService
    ) {
        this.loginView = loginView;
        this.userDao = userDao;
        this.noteDao = noteDao;
        this.geminiService = geminiService;

        this.loginView.addLoginListener(e -> handleLogin());
        this.loginView.addRegisterListener(e -> handleRegister());
    }

    private void handleLogin() {
        String username = loginView.getUsername().trim();
        char[] password = loginView.getPassword();

        if (username.isEmpty() || password.length == 0) {
            Arrays.fill(password, '\0');
            loginView.showStatus("Please enter both username and password.", true);
            return;
        }

        loginView.setBusy(true);
        loginView.showStatus("Signing in...", false);

        SwingWorker<Optional<User>, Void> worker = new SwingWorker<>() {
            @Override
            protected Optional<User> doInBackground() throws Exception {
                try {
                    return userDao.authenticate(username, password);
                } finally {
                    Arrays.fill(password, '\0');
                }
            }

            @Override
            protected void done() {
                loginView.setBusy(false);
                try {
                    Optional<User> result = get();
                    if (result.isPresent()) {
                        openMainWorkspace(result.get());
                    } else {
                        loginView.clearPassword();
                        loginView.showStatus("Invalid username or password.", true);
                    }
                } catch (Exception e) {
                    Throwable cause = e.getCause() != null ? e.getCause() : e;
                    loginView.showStatus("Login failed: " + cause.getMessage(), true);
                }
            }
        };

        worker.execute();
    }

    private void handleRegister() {
        String username = loginView.getUsername().trim();
        char[] password = loginView.getPassword();

        if (username.length() < 3) {
            Arrays.fill(password, '\0');
            loginView.showStatus("Username must be at least 3 characters.", true);
            return;
        }
        if (password.length < 4) {
            Arrays.fill(password, '\0');
            loginView.showStatus("Password must be at least 4 characters.", true);
            return;
        }

        loginView.setBusy(true);
        loginView.showStatus("Creating account...", false);

        SwingWorker<User, Void> worker = new SwingWorker<>() {
            @Override
            protected User doInBackground() throws Exception {
                try {
                    return userDao.register(username, password);
                } finally {
                    Arrays.fill(password, '\0');
                }
            }

            @Override
            protected void done() {
                loginView.setBusy(false);
                try {
                    User createdUser = get();
                    openMainWorkspace(createdUser);
                } catch (Exception e) {
                    Throwable cause = e.getCause() != null ? e.getCause() : e;
                    loginView.showStatus(cause.getMessage(), true);
                }
            }
        };

        worker.execute();
    }

    private void openMainWorkspace(User user) {
        loginView.dispose();

        MainFrame mainView = new MainFrame();
        new NoteController(user, noteDao, mainView, geminiService, () -> {
            mainView.dispose();
            LoginFrame nextLogin = new LoginFrame();
            new AuthController(nextLogin, userDao, noteDao, geminiService);
            nextLogin.setVisible(true);
        });
        mainView.setVisible(true);
    }
}
