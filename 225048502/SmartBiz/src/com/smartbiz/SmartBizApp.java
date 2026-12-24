
package com.smartbiz;

import com.smartbiz.ui.MainDashboardFrame;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;

public class SmartBizApp {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try { UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName()); } catch (Exception ignored) {}
            new MainDashboardFrame().setVisible(true);
        });
    }
}
