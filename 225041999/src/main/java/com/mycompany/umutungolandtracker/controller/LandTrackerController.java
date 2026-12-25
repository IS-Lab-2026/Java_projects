package com.mycompany.umutungolandtracker.controller;

import com.mycompany.umutungolandtracker.dao.LandDAO;
import com.mycompany.umutungolandtracker.model.Plot;
import com.mycompany.umutungolandtracker.view.LandTrackerFrame;
import java.math.BigDecimal;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.List;
import javax.swing.JOptionPane;

public class LandTrackerController {

    private final LandDAO dao;
    private final LandTrackerFrame view;

    public LandTrackerController(LandDAO dao, LandTrackerFrame view) {
        this.dao = dao;
        this.view = view;
        wireEvents();
        refreshPlots();
    }

    private void wireEvents() {
        view.getAddPlotButton().addActionListener(e -> handleAddPlot());
        view.getRecordPaymentButton().addActionListener(e -> handleRecordPayment());
        view.getRefreshButton().addActionListener(e -> refreshPlots());
    }

    public void refreshPlots() {
        try {
            List<Plot> plots = dao.getAllPlots();
            view.setPlots(plots);
        } catch (SQLException ex) {
            showError("Failed to load plots: " + ex.getMessage());
        }
    }

    private void handleAddPlot() {
        try {
            String code = view.getPlotCodeInput().trim();
            String owner = view.getOwnerNameInput().trim();
            String location = view.getLocationInput().trim();
            double area = Double.parseDouble(view.getAreaInput().trim());
            BigDecimal price = new BigDecimal(view.getTotalPriceInput().trim());

            if (code.isEmpty() || owner.isEmpty() || location.isEmpty()) {
                showError("Plot code, owner name, and location are required.");
                return;
            }
            if (area <= 0 || price.compareTo(BigDecimal.ZERO) <= 0) {
                showError("Area and total price must be greater than zero.");
                return;
            }

            Plot plot = new Plot();
            plot.setPlotCode(code);
            plot.setOwnerName(owner);
            plot.setLocation(location);
            plot.setAreaSqm(area);
            plot.setTotalPrice(price);

            dao.addPlot(plot);
            view.clearPlotInputs();
            refreshPlots();
            JOptionPane.showMessageDialog(view, "Plot registered.");
        } catch (NumberFormatException ex) {
            showError("Enter valid numeric values for area and total price.");
        } catch (SQLException ex) {
            showError("Database error while adding plot: " + ex.getMessage());
        }
    }

    private void handleRecordPayment() {
        Integer plotId = view.getSelectedPlotId();
        if (plotId == null) {
            showError("Select a plot row in the table first.");
            return;
        }

        try {
            BigDecimal amount = new BigDecimal(view.getInstallmentAmountInput().trim());
            if (amount.compareTo(BigDecimal.ZERO) <= 0) {
                showError("Installment amount must be greater than zero.");
                return;
            }

            LocalDate date = LocalDate.parse(view.getPaymentDateInput().trim());
            String method = view.getPaymentMethodInput();
            String ref = view.getReceiptRefInput().trim();

            dao.recordInstallment(plotId, amount, date, method, ref.isEmpty() ? null : ref);
            view.clearPaymentInputs();
            refreshPlots();
            JOptionPane.showMessageDialog(view, "Installment recorded.");
        } catch (NumberFormatException ex) {
            showError("Enter a valid installment amount.");
        } catch (DateTimeParseException ex) {
            showError("Use YYYY-MM-DD for the payment date.");
        } catch (SQLException ex) {
            showError("Database error recording installment: " + ex.getMessage());
        }
    }

    private void showError(String message) {
        JOptionPane.showMessageDialog(view, message, "Error", JOptionPane.ERROR_MESSAGE);
    }
}
