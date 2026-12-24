package campusfix;

import javax.swing.SwingUtilities;

public final class CampusFix {
    private CampusFix() {}

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new CampusFixFrame(new TicketManager()).setVisible(true));
    }
}
