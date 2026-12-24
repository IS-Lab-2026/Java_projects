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
public class CommuteManager implements CommuteRepository{
    private final CommuteRepository delegate;

    // Default constructor: falls back to local CSV storage
    public CommuteManager() {
        this.delegate = new CsvCommuteManager();
    }

    // Repository constructor: pass JdbcCommuteManager (MySQL) or CsvCommuteManager (CSV)
    public CommuteManager(CommuteRepository delegate) {
        this.delegate = delegate;
    }

    @Override
    public List<RoutePreset> getRoutes() {
        return delegate.getRoutes();
    }

    @Override
    public void addRoute(RoutePreset route) {
        delegate.addRoute(route);
    }

    @Override
    public void deleteRoute(int index) {
        delegate.deleteRoute(index);
    }

    @Override
    public List<TripRecord> getTrips() {
        return delegate.getTrips();
    }

    @Override
    public void addTrip(TripRecord trip) {
        delegate.addTrip(trip);
    }

    @Override
    public Double getMonthlyBudget() {
        return delegate.getMonthlyBudget();
    }

    @Override
    public void setMonthlyBudget(Double budget) {
        delegate.setMonthlyBudget(budget);
    }
}