package com.mycompany.tailoringmanagement.controller;

import com.mycompany.tailoringmanagement.Theme;
import com.mycompany.tailoringmanagement.Welcome;
import javax.swing.SwingUtilities;

/** Starts the application and opens its first View. */
public class ApplicationController {
    public void start() {
        SwingUtilities.invokeLater(() -> {
            Theme.install();
            Welcome view = new Welcome();
            view.setLocationRelativeTo(null);
            view.setVisible(true);
        });
    }
}
