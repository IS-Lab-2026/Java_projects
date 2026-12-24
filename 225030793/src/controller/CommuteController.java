/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package controller;

/**
 *
 * @author Gueest
 */
import java.awt.Color;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import javax.swing.JOptionPane;
import javax.swing.table.DefaultTableModel;
import model.CommuteRepository;
import model.RoutePreset;
import model.TripRecord;
import view.LocationPickerDialog;
import view.ModernCommuteFrame;

public class CommuteController {
    private final ModernCommuteFrame frame;
    private final CommuteRepository repository;
    private final DateTimeFormatter tripFmt = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    public CommuteController(ModernCommuteFrame frame, CommuteRepository repository) {
        this.frame = frame;
        this.repository = repository;
        bindEvents();
        refreshAll();
    }
    private void openPicker(javax.swing.JTextField target, String title) {
    java.awt.Frame owner = (java.awt.Frame) javax.swing.SwingUtilities.getWindowAncestor(frame);
    LocationPickerDialog dialog = new LocationPickerDialog(owner, title, target.getText());
    dialog.setVisible(true);
    String picked = dialog.getSelectedLocation();
    if (picked != null && !picked.isBlank()) {
        target.setText(picked);
    }
}

    private void bindEvents() {
        // Navigation
        frame.navHomeBtn.addActionListener(e -> frame.showCard("home"));
        frame.navRoutesBtn.addActionListener(e -> frame.showCard("routes"));
        frame.navInsightsBtn.addActionListener(e -> frame.showCard("insights"));
        frame.pickOriginBtn.addActionListener(e -> openPicker(frame.newOriginField, "Choose Origin"));
        frame.pickDestBtn.addActionListener(e -> openPicker(frame.newDestField, "Choose Destination"));

        // Auto-fill From/To and fare when selecting a saved route
        frame.routeCombo.addActionListener(e -> {
            int idx = frame.routeCombo.getSelectedIndex();
            List<RoutePreset> routes = repository.getRoutes();
            if (idx >= 0 && idx < routes.size()) {
                RoutePreset r = routes.get(idx);
                frame.fromField.setText(r.getOrigin());
                frame.toField.setText(r.getDestination());
                frame.fareInputField.setText(String.valueOf((int) Math.round(r.getOneWayFareRwf())));
                selectPaymentRadio(r.getPaymentMethod());
            }
        });

        // Log a commute ride
        frame.logCommuteBtn.addActionListener(e -> handleLogCommute());

        // Add & delete routes
        frame.saveRouteBtn.addActionListener(e -> handleSaveRoute());
        frame.deleteRouteBtn.addActionListener(e -> handleDeleteRoute());

        // Update monthly budget
        frame.savePrefsBtn.addActionListener(e -> handleUpdateBudget());
    }

    private void handleLogCommute() {
        String from = frame.fromField.getText().trim();
        String to = frame.toField.getText().trim();
        String fareText = frame.fareInputField.getText().trim();
        String note = frame.noteField.getText().trim();

        if (from.isEmpty() || to.isEmpty() || fareText.isEmpty()) {
            JOptionPane.showMessageDialog(frame, "Please fill in From, To, and Price Paid.");
            return;
        }

        double fare;
        try {
            fare = Double.parseDouble(fareText);
            if (fare <= 0) throw new NumberFormatException();
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(frame, "Enter a valid positive fare in RWF.");
            return;
        }

        if (frame.roundTripRadio.isSelected()) {
            fare *= 2.0;
        }

        String payment = getSelectedPaymentRadio();
        String routeLabel = from + " -> " + to;
        String dateTime = LocalDateTime.now().format(tripFmt);

        repository.addTrip(new TripRecord(dateTime, routeLabel, fare, payment, note));
        frame.noteField.setText("");
        refreshDashboard();
        JOptionPane.showMessageDialog(frame, "Commute logged!");
    }

    private void handleSaveRoute() {
        String origin = frame.newOriginField.getText().trim();
        String dest = frame.newDestField.getText().trim();
        String fareText = frame.newFareField.getText().trim();
        String payment = frame.newRoutePaymentCombo.getSelectedItem().toString();

        if (origin.isEmpty() || dest.isEmpty() || fareText.isEmpty()) {
            JOptionPane.showMessageDialog(frame, "Please fill in From, To, and Fare.");
            return;
        }

        double fare;
        try {
            fare = Double.parseDouble(fareText);
            if (fare <= 0) throw new NumberFormatException();
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(frame, "Enter a valid positive fare in RWF.");
            return;
        }

        repository.addRoute(new RoutePreset(origin, dest, fare, payment));
        frame.newOriginField.setText("");
        frame.newDestField.setText("");
        frame.newFareField.setText("");
        refreshRoutes();
        try {
    repository.addRoute(new RoutePreset(origin, dest, fare, payment));
    frame.newOriginField.setText("");
    frame.newDestField.setText("");
    frame.newFareField.setText("");
    refreshRoutes();
} catch (RuntimeException ex) {
    JOptionPane.showMessageDialog(frame, "Could not save route: " + ex.getMessage());
}
    }

    private void handleDeleteRoute() {
        int selectedRow = frame.routesTable.getSelectedRow();
        if (selectedRow < 0) {
            JOptionPane.showMessageDialog(frame, "Select a route in the table first.");
            return;
        }
        repository.deleteRoute(selectedRow);
        refreshRoutes();
    }

    private void handleUpdateBudget() {
        String text = frame.budgetInputField.getText().trim();
        if (text.isEmpty()) {
            JOptionPane.showMessageDialog(frame, "Enter a monthly budget in RWF.");
            return;
        }

        try {
            double budget = Double.parseDouble(text);
            if (budget <= 0) throw new NumberFormatException();
            repository.setMonthlyBudget(budget);
            frame.budgetInputField.setText("");
            refreshDashboard();
            JOptionPane.showMessageDialog(frame, "Monthly budget updated.");
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(frame, "Enter a valid positive budget amount.");
        }
    }

    private void refreshAll() {
        refreshRoutes();
        refreshDashboard();
    }

    private void refreshRoutes() {
        List<RoutePreset> routes = repository.getRoutes();
        DefaultTableModel model = (DefaultTableModel) frame.routesTable.getModel();
        model.setRowCount(0);
        frame.routeCombo.removeAllItems();

        for (RoutePreset r : routes) {
            model.addRow(new Object[]{
                r.getOrigin(),
                r.getDestination(),
                Math.round(r.getOneWayFareRwf()),
                r.getPaymentMethod(),
                r.getDateAdded()
            });
            frame.routeCombo.addItem(r.getOrigin() + " -> " + r.getDestination());
        }
    }

    private void refreshDashboard() {
        String currentMonthPrefix = LocalDate.now().toString().substring(0, 7); // yyyy-MM
        double spentThisMonth = 0;
        int ridesThisMonth = 0;

        for (TripRecord t : repository.getTrips()) {
            if (t.getDateTime() != null && t.getDateTime().startsWith(currentMonthPrefix)) {
                spentThisMonth += t.getFareRwf();
                ridesThisMonth++;
            }
        }

        String spentStr = "RWF " + Math.round(spentThisMonth);
        frame.homeMonthSpendLabel.setText(spentStr);
        frame.insightMonthLabel.setText(spentStr);
        frame.homeRidesLabel.setText(ridesThisMonth + (ridesThisMonth == 1 ? " ride" : " rides"));

        Double budget = repository.getMonthlyBudget();
        if (budget == null) {
            frame.insightBudgetLabel.setText("Not set");
            frame.homeRemainingBudgetLabel.setText("No budget set");
            frame.insightRemainingLabel.setText("No budget set");
            frame.homeRemainingBudgetLabel.setForeground(new Color(107, 114, 128));
            frame.insightRemainingLabel.setForeground(new Color(107, 114, 128));
        } else {
            double remaining = budget - spentThisMonth;
            String budgetStr = "RWF " + Math.round(budget);
            String remainingStr = "RWF " + Math.round(remaining);
            Color statusColor = remaining >= 0 ? new Color(21, 128, 61) : new Color(220, 38, 38);

            frame.insightBudgetLabel.setText(budgetStr);
            frame.homeRemainingBudgetLabel.setText(remainingStr);
            frame.insightRemainingLabel.setText(remainingStr);
            frame.homeRemainingBudgetLabel.setForeground(statusColor);
            frame.insightRemainingLabel.setForeground(statusColor);
        }
    }

    private String getSelectedPaymentRadio() {
        if (frame.momoRadio.isSelected()) return "MoMo";
        if (frame.cashRadio.isSelected()) return "Cash";
        return "Tap&Go";
    }

    private void selectPaymentRadio(String payment) {
        if ("MoMo".equalsIgnoreCase(payment)) {
            frame.momoRadio.setSelected(true);
        } else if ("Cash".equalsIgnoreCase(payment)) {
            frame.cashRadio.setSelected(true);
        } else {
            frame.tapGoRadio.setSelected(true);
        }
    }
}