package com.notes;

import com.notes.controller.AuthController;
import com.notes.model.DatabaseManager;
import com.notes.model.NoteDao;
import com.notes.model.UserDao;
import com.notes.service.GeminiService;
import com.notes.view.LoginFrame;

import javax.swing.*;

/**
 * Application entry point initializing SQLite persistence, services, and the login MVC flow.
 */
public class Main {

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try {
                DatabaseManager dbManager = new DatabaseManager();
                dbManager.initializeSchema();

                UserDao userDao = new UserDao(dbManager);
                NoteDao noteDao = new NoteDao(dbManager);
                GeminiService geminiService = new GeminiService();

                LoginFrame loginFrame = new LoginFrame();
                new AuthController(loginFrame, userDao, noteDao, geminiService);
                loginFrame.setVisible(true);
            } catch (Exception e) {
                JOptionPane.showMessageDialog(
                        null,
                        "Failed to start application: " + e.getMessage(),
                        "Startup Error",
                        JOptionPane.ERROR_MESSAGE
                );
            }
        });
    }
}
