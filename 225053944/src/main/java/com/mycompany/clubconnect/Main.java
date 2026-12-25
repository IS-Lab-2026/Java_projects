package com.mycompany.clubconnect;

import java.awt.Color;
import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;

public class Main {

    public static void main(String[] args) {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            Color selectBg = new Color(220, 220, 220);
Color selectFg = Color.BLACK;
UIManager.put("Table.selectionBackground", selectBg);
UIManager.put("Table.selectionForeground", selectFg);
UIManager.put("List.selectionBackground", selectBg);
UIManager.put("List.selectionForeground", selectFg);
UIManager.put("ComboBox.selectionBackground", selectBg);
UIManager.put("ComboBox.selectionForeground", selectFg);
UIManager.put("TextField.selectionBackground", selectBg);
UIManager.put("TextField.selectionForeground", selectFg);
UIManager.put("PasswordField.selectionBackground", selectBg);
UIManager.put("PasswordField.selectionForeground", selectFg);
UIManager.put("TextArea.selectionBackground", selectBg);
UIManager.put("TextArea.selectionForeground", selectFg);
UIManager.put("MenuItem.selectionBackground", selectBg);
UIManager.put("MenuItem.selectionForeground", selectFg);
            UIManager.put("TabbedPane.selected", selectBg);
            UIManager.put("TabbedPane.foreground", selectFg);
        } catch (Exception ignored) {
            // Fall back to default Swing Look and Feel if system L&F is unavailable.
        }

        SwingUtilities.invokeLater(() -> {
            try {
                DataStore dataStore = new DataStore();
                MainFrame frame = new MainFrame(dataStore);
                frame.setVisible(true);
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(
                        null,
                        "Unable to initialize ClubConnect local data store:\n" + ex.getMessage(),
                        "ClubConnect Startup Error",
                        JOptionPane.ERROR_MESSAGE
                );
            }
        });
    }
}