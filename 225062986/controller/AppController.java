
package com.profitline.controller;

import com.profitline.dao.TransactionDAO;
import com.profitline.model.Product;
import com.profitline.model.Session;
import com.profitline.model.User;
import com.profitline.service.AnalyticsService;
import com.profitline.service.BusinessService;
import com.profitline.view.MainFrame;

import javax.swing.*;
import java.awt.*;
import java.math.BigDecimal;
import java.time.LocalDate;

public class AppController {

    private final BusinessService service;
    private final AnalyticsService analyticsService;
    private final TransactionDAO transactionDAO;
    private final MainFrame view;

    public AppController(
            BusinessService service,
            AnalyticsService analyticsService,
            TransactionDAO transactionDAO,
            MainFrame view) {

        this.service = service;
        this.analyticsService = analyticsService;
        this.transactionDAO = transactionDAO;
        this.view = view;

        User user = Session.getCurrentUser();

        if (user == null) {
            throw new IllegalStateException(
                    "No authenticated user is available.");
        }

        view.setCurrentUser(user);

        view.onAdd(this::addProduct);
        view.onEdit(this::editProduct);
        view.onDelete(this::deleteProduct);
        view.onRefresh(this::refresh);

        view.onSale(this::recordSale);
        view.onPurchase(this::recordPurchase);
        view.onExpense(this::recordExpense);

        view.onGenerateReport(this::generateReport);

        refresh();
    }

    private void addProduct() {

        try {

            Product product = productDialog(null);

            if (product == null) {
                return;
            }

            service.saveProduct(
                    product,
                    Session.getCurrentUser());

            refresh();

            view.showMessage("Product added successfully.");

        } catch (Exception e) {
            showError(e);
        }
    }

    private void editProduct() {

        try {

            Product selected = view.getSelectedProduct();

            if (selected == null) {
                view.showMessage("Select a product first.");
                return;
            }

            Product updated = productDialog(selected);

            if (updated == null) {
                return;
            }

            updated.setId(selected.getId());

            service.saveProduct(
                    updated,
                    Session.getCurrentUser());

            refresh();

            view.showMessage("Product updated successfully.");

        } catch (Exception e) {
            showError(e);
        }
    }

    private Product productDialog(Product old) {

        JTextField name = new JTextField(
                old == null ? "" : old.getName());

        JTextField sku = new JTextField(
                old == null ? "" : old.getSku());

        JTextField cost = new JTextField(
                old == null ? "" : old.getCostPrice().toString());

        JTextField selling = new JTextField(
                old == null ? "" : old.getSellingPrice().toString());

        JTextField quantity = new JTextField(
                old == null ? "0" : String.valueOf(old.getQuantity()));

        JTextField reorder = new JTextField(
                old == null ? "5" : String.valueOf(old.getReorderLevel()));

        JPanel panel = new JPanel(new GridLayout(6, 2, 8, 8));

        panel.add(new JLabel("Product Name:"));
        panel.add(name);

        panel.add(new JLabel("SKU:"));
        panel.add(sku);

        panel.add(new JLabel("Cost Price:"));
        panel.add(cost);

        panel.add(new JLabel("Selling Price:"));
        panel.add(selling);

        panel.add(new JLabel("Quantity:"));
        panel.add(quantity);

        panel.add(new JLabel("Reorder Level:"));
        panel.add(reorder);

        int result = JOptionPane.showConfirmDialog(
                view,
                panel,
                old == null ? "Add Product" : "Edit Product",
                JOptionPane.OK_CANCEL_OPTION,
                JOptionPane.PLAIN_MESSAGE);

        if (result != JOptionPane.OK_OPTION) {
            return null;
        }

        try {

            String productName = name.getText().trim();
            String productSku = sku.getText().trim();

            if (productName.isEmpty() || productSku.isEmpty()) {
                throw new IllegalArgumentException(
                        "Product name and SKU are required.");
            }

            BigDecimal costPrice =
                    new BigDecimal(cost.getText().trim());

            BigDecimal sellingPrice =
                    new BigDecimal(selling.getText().trim());

            int stock =
                    Integer.parseInt(quantity.getText().trim());

            int reorderLevel =
                    Integer.parseInt(reorder.getText().trim());

            if (costPrice.signum() < 0 ||
                    sellingPrice.signum() < 0) {
                throw new IllegalArgumentException(
                        "Prices cannot be negative.");
            }

            if (stock < 0 || reorderLevel < 0) {
                throw new IllegalArgumentException(
                        "Stock and reorder level cannot be negative.");
            }

            return new Product(
                    old == null ? 0 : old.getId(),
                    productName,
                    productSku,
                    costPrice,
                    sellingPrice,
                    stock,
                    reorderLevel
            );

        } catch (NumberFormatException e) {

            view.showError(
                    "Please enter valid numbers for prices and quantities.");

            return null;

        } catch (IllegalArgumentException e) {

            view.showError(e.getMessage());

            return null;
        }
    }

    private void deleteProduct() {

        try {

            int id = view.getSelectedProductId();

            if (id == -1) {
                view.showMessage("Select a product first.");
                return;
            }

            int confirm = JOptionPane.showConfirmDialog(
                    view,
                    "Archive this product? Its transaction history will be preserved.",
                    "Confirm Archive",
                    JOptionPane.YES_NO_OPTION,
                    JOptionPane.WARNING_MESSAGE);

            if (confirm != JOptionPane.YES_OPTION) {
                return;
            }

            service.archiveProduct(
                    id,
                    Session.getCurrentUser());

            refresh();

            view.showMessage("Product archived successfully.");

        } catch (Exception e) {
            showError(e);
        }
    }

    private void recordSale() {

        try {

            int productId =
                    view.askProductId(service.getProducts());

            if (productId == -1) {
                return;
            }

            int quantity =
                    view.askInt("Quantity sold:", 1);

            if (quantity <= 0) {
                view.showError("Quantity must be greater than zero.");
                return;
            }

            String description =
                    view.askText("Sale description (optional):");

            if (description == null) {
                description = "";
            }

            service.recordSale(
                    productId,
                    quantity,
                    description,
                    Session.getCurrentUser());

            refresh();

            view.showMessage(
                    "Sale recorded successfully. Stock updated automatically.");

        } catch (Exception e) {
            showError(e);
        }
    }

    private void recordPurchase() {

        try {

            int productId =
                    view.askProductId(service.getProducts());

            if (productId == -1) {
                return;
            }

            int quantity =
                    view.askInt("Quantity purchased:", 1);

            if (quantity <= 0) {
                view.showError("Quantity must be greater than zero.");
                return;
            }

            BigDecimal unitCost =
                    view.askMoney("Purchase cost per unit:");

            if (unitCost == null) {
                return;
            }

            if (unitCost.signum() <= 0) {
                view.showError(
                        "Purchase cost must be greater than zero.");
                return;
            }

            String description =
                    view.askText("Purchase description (optional):");

            if (description == null) {
                description = "";
            }

            service.recordPurchase(
                    productId,
                    quantity,
                    unitCost,
                    description,
                    Session.getCurrentUser());

            refresh();

            view.showMessage(
                    "Purchase recorded successfully. Stock and average cost updated.");

        } catch (Exception e) {
            showError(e);
        }
    }

    private void recordExpense() {

        try {

            BigDecimal amount =
                    view.askMoney("Expense amount:");

            if (amount == null) {
                return;
            }

            if (amount.signum() <= 0) {
                view.showError(
                        "Expense amount must be greater than zero.");
                return;
            }

            String description =
                    view.askText("Expense description:");

            if (description == null ||
                    description.trim().isEmpty()) {

                view.showError(
                        "Please provide an expense description.");

                return;
            }

            service.recordExpense(
                    amount,
                    description,
                    Session.getCurrentUser());

            refresh();

            view.showMessage("Expense recorded successfully.");

        } catch (Exception e) {
            showError(e);
        }
    }

    private void generateReport(
            LocalDate start, LocalDate end) {

        try {

            User user = Session.getCurrentUser();

            var reports = analyticsService.getDailyReport(
                    start,
                    end,
                    user);

            view.updateReports(reports);

        } catch (Exception e) {
            showError(e);
        }
    }

    private void refresh() {

        try {

            User user = Session.getCurrentUser();

            view.updateProducts(service.getProducts());

            view.updateTransactions(
                    transactionDAO.getTransactions());

            if (user.isOwner() || user.isManager()) {

                var summary = analyticsService.getSummary(
                        LocalDate.now().withDayOfMonth(1),
                        LocalDate.now(),
                        user);

                view.updateDashboard(summary);
            }

        } catch (Exception e) {

            view.showError(
                    "Could not load application data: " + e.getMessage());
        }
    }

    private void showError(Exception e) {

        String message = e.getMessage();

        if (message == null || message.isBlank()) {
            message = "An unexpected error occurred.";
        }

        view.showError(message);
    }
}
