package queuesystem;

import java.sql.SQLException;
import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;

public class Main {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try {
                Database db = new Database();
                QueueController controller = new QueueController(new QueueManager(db), db);
                new LoginFrame(db, controller).setVisible(true);
            } catch (SQLException e) {
                JOptionPane.showMessageDialog(null,
                        "Cannot connect to the database. Start MySQL in XAMPP and try again.\n\n" + e.getMessage());
            }
        });
    }
}
