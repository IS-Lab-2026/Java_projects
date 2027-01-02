package rw.medicarex;

import javax.swing.SwingUtilities;
import javax.swing.UIManager;
import rw.medicarex.model.service.MedicationReminderService;

public class Main {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try {
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            } catch (Exception ignored) { }
            new LoginFrame().setVisible(true);
            MedicationReminderService reminderService = new MedicationReminderService();
            reminderService.startReminders();
        });
    }
}
