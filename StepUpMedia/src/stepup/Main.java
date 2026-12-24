package stepup;

import java.awt.Color;
import java.awt.Insets;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;

/** The program starts here. It opens the login window. */
public class Main {

    public static void main(String[] args) {
        try {
            // Nimbus is a nicer look that comes free with Java.
            UIManager.put("nimbusBase", new Color(30, 64, 110));
            UIManager.put("Button.contentMargins", new Insets(7, 14, 7, 14));
            UIManager.setLookAndFeel("javax.swing.plaf.nimbus.NimbusLookAndFeel");
        } catch (Exception e) {
            System.out.println("Nimbus not found, using the normal look.");
        }
        SwingUtilities.invokeLater(() -> new LoginFrame().setVisible(true));
    }
}
