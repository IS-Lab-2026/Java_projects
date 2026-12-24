/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package model;

import java.time.LocalDate;

/**
 *
 * @author Gueest
 */
public class RoutePreset {
    private final String origin;
    private final String destination;
    private final double oneWayFareRwf;
    private final String paymentMethod;
    private final String dateAdded;

    // Used when adding a new route from the UI
    public RoutePreset(String origin, String destination, double oneWayFareRwf, String paymentMethod) {
        this(origin, destination, oneWayFareRwf, paymentMethod, LocalDate.now().toString());
    }

    // Used when loading a saved route from DB or CSV (preserves original date)
    public RoutePreset(String origin, String destination, double oneWayFareRwf, String paymentMethod, String dateAdded) {
        this.origin = origin;
        this.destination = destination;
        this.oneWayFareRwf = oneWayFareRwf;
        this.paymentMethod = (paymentMethod == null || paymentMethod.isBlank()) ? "Tap&Go" : paymentMethod;
        this.dateAdded = (dateAdded == null || dateAdded.isBlank()) ? LocalDate.now().toString() : dateAdded;
    }

    public String getOrigin() { return origin; }
    public String getDestination() { return destination; }
    public double getOneWayFareRwf() { return oneWayFareRwf; }
    public String getPaymentMethod() { return paymentMethod; }
    public String getDateAdded() { return dateAdded; }

    @Override
    public String toString() {
        return origin + " -> " + destination;
    }
}