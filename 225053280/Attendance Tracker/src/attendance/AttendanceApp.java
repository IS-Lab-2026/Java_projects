package attendance;

import attendance.view.MainFrame;

public class AttendanceApp {

    public static void main(String[] args) {

        java.awt.EventQueue.invokeLater(() -> {
            new MainFrame().setVisible(true);
        });

    }
}