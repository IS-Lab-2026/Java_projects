package com.studymate;

import com.studymate.controller.StudyMateController;
import com.studymate.dao.DatabaseInitializer;
import com.studymate.view.MainFrame;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;

public class Main {
    public static void main(String[] args) {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            DatabaseInitializer.initialize();
            SwingUtilities.invokeLater(() -> {
                StudyMateController controller = new StudyMateController();
                MainFrame frame = new MainFrame(controller);
                frame.setVisible(true);
            });
        } catch (Exception ex) {
            ex.printStackTrace();
            javax.swing.JOptionPane.showMessageDialog(null,
                    "StudyMate could not start. Please check the database configuration.\n" + ex.getMessage(),
                    "Startup error", javax.swing.JOptionPane.ERROR_MESSAGE);
        }
    }
}
