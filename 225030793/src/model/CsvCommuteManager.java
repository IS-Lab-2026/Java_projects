/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package model;

/**
 *
 * @author Gueest
 */
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;
public class CsvCommuteManager implements CommuteRepository{
    private final Path dataDir = Paths.get(System.getProperty("user.home"), "TransitFareData");
    private final Path routesFile = dataDir.resolve("routes.csv");
    private final Path tripsFile = dataDir.resolve("trips.csv");
    private final Path budgetFile = dataDir.resolve("budget.txt");

    private final List<RoutePreset> routes = new ArrayList<>();
    private final List<TripRecord> trips = new ArrayList<>();
    private Double monthlyBudget;

    public CsvCommuteManager() {
        loadAll();
    }

    private void loadAll() {
        try {
            Files.createDirectories(dataDir);
            if (Files.exists(budgetFile)) {
                String raw = Files.readString(budgetFile, StandardCharsets.UTF_8).trim();
                if (!raw.isEmpty()) {
                    monthlyBudget = Double.parseDouble(raw);
                }
            }
            if (Files.exists(routesFile)) {
                for (String line : Files.readAllLines(routesFile, StandardCharsets.UTF_8)) {
                    if (line.isBlank()) continue;
                    String[] p = line.split(",", -1);
                    if (p.length >= 5) {
                        routes.add(new RoutePreset(p[0], p[1], Double.parseDouble(p[2]), p[3], p[4]));
                    }
                }
            }
            if (Files.exists(tripsFile)) {
                for (String line : Files.readAllLines(tripsFile, StandardCharsets.UTF_8)) {
                    if (line.isBlank()) continue;
                    String[] p = line.split(",", -1);
                    if (p.length >= 5) {
                        trips.add(new TripRecord(p[0], p[1], Double.parseDouble(p[2]), p[3], p[4]));
                    }
                }
            }
        } catch (IOException | NumberFormatException e) {
            throw new RuntimeException("Failed to load CSV commute data", e);
        }
    }

    private void saveRoutes() {
        List<String> lines = new ArrayList<>();
        for (RoutePreset r : routes) {
            lines.add(String.join(",",
                    r.getOrigin(), r.getDestination(),
                    String.valueOf(r.getOneWayFareRwf()),
                    r.getPaymentMethod(), r.getDateAdded()));
        }
        writeLines(routesFile, lines);
    }

    private void saveTrips() {
        List<String> lines = new ArrayList<>();
        for (TripRecord t : trips) {
            lines.add(String.join(",",
                    t.getDateTime(), t.getRouteLabel(),
                    String.valueOf(t.getFareRwf()),
                    t.getPaymentMethod(), t.getNote()));
        }
        writeLines(tripsFile, lines);
    }

    private void writeLines(Path file, List<String> lines) {
        try {
            Files.createDirectories(dataDir);
            Files.write(file, lines, StandardCharsets.UTF_8);
        } catch (IOException e) {
            throw new RuntimeException("Failed writing " + file, e);
        }
    }

    @Override
    public List<RoutePreset> getRoutes() {
        return List.copyOf(routes);
    }

    @Override
    public void addRoute(RoutePreset route) {
        routes.add(route);
        saveRoutes();
    }

    @Override
    public void deleteRoute(int index) {
        if (index >= 0 && index < routes.size()) {
            routes.remove(index);
            saveRoutes();
        }
    }

    @Override
    public List<TripRecord> getTrips() {
        return List.copyOf(trips);
    }

    @Override
    public void addTrip(TripRecord trip) {
        trips.add(trip);
        saveTrips();
    }

    @Override
    public Double getMonthlyBudget() {
        return monthlyBudget;
    }

    @Override
    public void setMonthlyBudget(Double budget) {
        this.monthlyBudget = budget;
        writeLines(budgetFile, List.of(budget == null ? "" : String.valueOf(budget)));
    }
}
