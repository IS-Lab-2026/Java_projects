package com.librarytracker;

import com.librarytracker.controller.LibraryController;
import com.librarytracker.data.LibraryRepository;
import com.librarytracker.view.LibraryTrackerView;

import javax.swing.SwingUtilities;
import javax.swing.UIManager;
import javax.swing.UnsupportedLookAndFeelException;
import java.sql.SQLException;

public final class LibraryTrackerApp {
    private LibraryTrackerApp() {
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try {
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
                String jdbcUrl = System.getenv().getOrDefault(
                        "LIBRARY_DB_URL",
                        "jdbc:mysql://localhost:3306/library_tracker"
                );
                String username = System.getenv("LIBRARY_DB_USER");
                if (username == null || username.isBlank()) {
                    throw new IllegalStateException("Set the LIBRARY_DB_USER environment variable.");
                }
                String password = System.getenv().getOrDefault("LIBRARY_DB_PASSWORD", "");
                LibraryRepository repository = new LibraryRepository(jdbcUrl, username, password);
                LibraryTrackerView view = new LibraryTrackerView();
                new LibraryController(repository, view).start();
            } catch (ClassNotFoundException | InstantiationException | IllegalAccessException
                     | UnsupportedLookAndFeelException | SQLException | IllegalStateException exception) {
                javax.swing.JOptionPane.showMessageDialog(
                        null,
                        "The library couldn't open.\n" + exception.getMessage(),
                        "Couldn't open",
                        javax.swing.JOptionPane.ERROR_MESSAGE
                );
            }
        });
    }
}
