/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package model;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 *
 * @author Gueest
 */
public class TripRecord {
    private final String dateTime;
    private final String routeLabel;
    private final double fareRwf;
    private final String paymentMethod;
    private final String note;

    public TripRecord(String dateTime, String routeLabel, double fareRwf, String paymentMethod, String note) {
        this.dateTime = dateTime;
        this.routeLabel = routeLabel;
        this.fareRwf = fareRwf;
        this.paymentMethod = paymentMethod;
        this.note = (note == null) ? "" : note;
    }

    public String getDateTime() { return dateTime; }
    public String getRouteLabel() { return routeLabel; }
    public double getFareRwf() { return fareRwf; }
    public String getPaymentMethod() { return paymentMethod; }
    public String getNote() { return note; }
}