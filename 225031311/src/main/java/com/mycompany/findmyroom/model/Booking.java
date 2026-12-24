/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.findmyroom.model;

/**
 *
 * @author USER
 */

public class Booking {
    public String customerName, customerPhone, customerAddress;
    public String roomLocation, roomType, roomPrice, ownerPhone;
    public String time;

    public Booking(String cn, String cp, String ca, String rl, String rt, String rp, String op, String t) {
        customerName = cn;
        customerPhone = cp;
        customerAddress = ca;
        roomLocation = rl;
        roomType = rt;
        roomPrice = rp;
        ownerPhone = op;
        time = t;
    }
}