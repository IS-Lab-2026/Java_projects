package com.mycompany.parking;

public class Parking {

    public static void main(String[] args) {
        java.awt.EventQueue.invokeLater(() -> {
            maindashboardframe dash = new maindashboardframe();
            dash.setLocationRelativeTo(null);
            dash.setVisible(false);
        });
        java.awt.EventQueue.invokeLater(() -> {
            if (loginframe.hasRegisteredBefore()) {
                new loginframe("LOGIN").setVisible(true);
            } else {
                new loginframe("REGISTER").setVisible(true);
            }
        });
    }
}