/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */

package controller;

import model.ReportRepository;
import model.WaterReport;
import view.Dashboard;

import javax.swing.*;
import java.util.List;

public class controller {

    private final ReportRepository repository;
    private final Dashboard view;

    public controller(ReportRepository repository, Dashboard view) {
        this.repository = repository;
        this.view = view;

        initController();
        refreshAllViews();
    }

    private void initController() {

        // Sidebar Navigation
        view.getNavHomeBtn().addActionListener(e -> {
            refreshDashboardStats();
            view.showPage(Dashboard.PAGE_HOME);
        });

        view.getNavReportBtn().addActionListener(e ->
                view.showPage(Dashboard.PAGE_REPORT));

        view.getNavListBtn().addActionListener(e -> {
            loadReportsTable();
            view.showPage(Dashboard.PAGE_LIST);
        });

        // Home Page Quick Actions
        view.getHomePanel().getBtnQuickReport().addActionListener(e ->
                view.showPage(Dashboard.PAGE_REPORT));

        view.getHomePanel().getBtnQuickView().addActionListener(e -> {
            loadReportsTable();
            view.showPage(Dashboard.PAGE_LIST);
        });

        // Report Form Actions
        view.getReportFormPanel().getBtnSubmit().addActionListener(e ->
                handleReportSubmission());

        view.getReportFormPanel().getBtnClear().addActionListener(e ->
                view.getReportFormPanel().clearForm());

        // Reports List Actions
        view.getReportsListPanel().getBtnSearch().addActionListener(e ->
                handleSearchAndFilter());

        view.getReportsListPanel().getBtnResetFilters().addActionListener(e -> {
            view.getReportsListPanel().resetFilters();
            loadReportsTable();
        });

        view.getReportsListPanel().getBtnUpdateStatus().addActionListener(e ->
                handleStatusUpdate());
    }

    // Submit a Water Problem Report
    private void handleReportSubmission() {

        String problemType =
                view.getReportFormPanel().getSelectedProblemType();

        String location =
                view.getReportFormPanel().getLocationInput().trim();

        String description =
                view.getReportFormPanel().getDescriptionInput().trim();

        if (location.isEmpty() || description.isEmpty()) {

            JOptionPane.showMessageDialog(
                    view,
                    "Please enter both the location and a short description of the water problem.",
                    "Missing Information",
                    JOptionPane.WARNING_MESSAGE
            );

            return;
        }

        repository.addReport(
                problemType,
                location,
                description,
                "Pending"
        );

        view.getReportFormPanel().clearForm();

        refreshAllViews();

        JOptionPane.showMessageDialog(
                view,
                "Water problem reported successfully! Status is set to Pending.",
                "Report Submitted",
                JOptionPane.INFORMATION_MESSAGE
        );

        view.showPage(Dashboard.PAGE_LIST);
    }

    // Search and Filter Reports
    private void handleSearchAndFilter() {

        String keyword =
                view.getReportsListPanel().getSearchKeyword();

        String typeFilter =
                view.getReportsListPanel().getSelectedTypeFilter();

        String statusFilter =
                view.getReportsListPanel().getSelectedStatusFilter();

        List<WaterReport> filtered =
                repository.filterReports(
                        keyword,
                        typeFilter,
                        statusFilter
                );

        view.getReportsListPanel().displayReports(filtered);
    }

    // Update Report Status
    private void handleStatusUpdate() {

        int selectedId =
                view.getReportsListPanel().getSelectedReportId();

        if (selectedId == -1) {

            JOptionPane.showMessageDialog(
                    view,
                    "Please select a report row in the table first.",
                    "No Report Selected",
                    JOptionPane.WARNING_MESSAGE
            );

            return;
        }

        String newStatus =
                view.getReportsListPanel().getSelectedNewStatus();

        boolean updated =
                repository.updateStatus(selectedId, newStatus);

        if (updated) {

            refreshAllViews();

            JOptionPane.showMessageDialog(
                    view,
                    "Report #" + selectedId
                    + " status updated to '" + newStatus + "'.",
                    "Status Updated",
                    JOptionPane.INFORMATION_MESSAGE
            );
        }
    }

    // Refresh Dashboard and Reports
    private void refreshAllViews() {
        refreshDashboardStats();
        loadReportsTable();
    }

    // Update Dashboard Statistics
    private void refreshDashboardStats() {

        int total = repository.getTotalCount();

        int pending = repository.countByStatus("Pending");

        int inProgress = repository.countByStatus("In Progress");

        int resolved = repository.countByStatus("Resolved");

        view.getHomePanel().updateStats(
                total,
                pending,
                inProgress,
                resolved
        );
    }

    // Load All Reports
    private void loadReportsTable() {

        view.getReportsListPanel().displayReports(
                repository.getAllReports()
        );
    }
}
