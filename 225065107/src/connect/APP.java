package connect;

import java.sql.SQLException;
import javax.swing.JOptionPane;

/**
 * Start the program from here: right-click APP.java > Run File (or press F6).
 *
 * @author ornella
 */
public class APP {

    /**
     * @param args the command line arguments
     */
    public static void main(String[] args) {
        // Create the database and tables first (needs MySQL started in XAMPP).
        try {
            DatabaseConnection.initialize();
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(null,
                    "Cannot connect to the database.\nIs MySQL started in XAMPP?\n" + ex.getMessage(),
                    "Database error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        java.awt.EventQueue.invokeLater(new Runnable() {
            @Override
            public void run() {
                new connect_with_us().setVisible(true);
            }
        });
    }

}
