/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 */
package com.mycompany.findmyroom.view;

import com.mycompany.findmyroom.view.login;
import com.mycompany.findmyroom.model.Booking;
import com.mycompany.findmyroom.view.welcome;

public class Findmyroom {
    public static String loggedInName = "";
public static String loggedInPhone = "";
public static String loggedInRole = "";
public static java.util.ArrayList<Booking> bookings = new java.util.ArrayList<>();

    public static void main(String[] args) {
        java.awt.EventQueue.invokeLater(new Runnable() {
            public void run() {
                 new login().setVisible(true);
            }
        });
    }
}
