
import javax.swing.SwingUtilities;

public class Main {

    public static void main(String[] args) {

        Database.initializeDatabase();

        VenueDatabase.initialize();

        AdminDatabase.initialize();

        SwingUtilities.invokeLater(() -> {

            HomeGUI home = new HomeGUI();

            home.setVisible(true);
        });
    }
}
