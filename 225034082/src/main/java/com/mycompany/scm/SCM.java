package com.mycompany.scm;

import javax.swing.SwingUtilities;

/**
 * SCM = where the program starts (the main method).
 * It only opens the Login screen. Everything else is opened from there.
 */
public class SCM {

    public static void main(String[] args) {
        SwingUtilities.invokeLater(new Runnable() {
            @Override
            public void run() {
                LoginFrame login = new LoginFrame();
                login.setVisible(true);
            }
        });
    }
}
