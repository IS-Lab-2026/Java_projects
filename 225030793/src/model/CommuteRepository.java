/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package model;

/**
 *
 * @author Gueest
 */
import java.util.List;
public interface CommuteRepository {
    List<RoutePreset> getRoutes();
    void addRoute(RoutePreset route);
    void deleteRoute(int index);

    List<TripRecord> getTrips();
    void addTrip(TripRecord trip);

    Double getMonthlyBudget();
    void setMonthlyBudget(Double budget);
}
