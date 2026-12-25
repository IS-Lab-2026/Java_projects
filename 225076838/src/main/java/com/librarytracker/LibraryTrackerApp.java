package com.librarytracker;

import com.librarytracker.controller.LibraryController;
import com.librarytracker.data.LibraryRepository;
import com.librarytracker.view.LibraryTrackerView;

import javax.swing.SwingUtilities;
import javax.swing.UIManager;
import javax.swing.UnsupportedLookAndFeelException;
import java.io.IOException;
import java.nio.file.Path;
import java.sql.SQLException;

public final class LibraryTrackerApp {
    private LibraryTrackerApp() {
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try {
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
                Path databasePath = Path.of("data", "library-tracker.db").toAbsolutePath();
                LibraryRepository repository = new LibraryRepository(databasePath);
                LibraryTrackerView view = new LibraryTrackerView();
                new LibraryController(repository, view).start();
            } catch (ClassNotFoundException | InstantiationException | IllegalAccessException
                     | UnsupportedLookAndFeelException | IOException | SQLException exception) {
                javax.swing.JOptionPane.showMessageDialog(
                        null,
                        "The library couldn't open. Please try again.",
                        "Couldn't open",
                        javax.swing.JOptionPane.ERROR_MESSAGE
                );
            }
        });
    }
}
