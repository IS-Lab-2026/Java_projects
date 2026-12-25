/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package controller;

import db.DBConnection;
import model.Product;
import model.SaleItem;
import model.User;
import view.AdminDashboardView;
import view.CashierView;
import view.LoginView;

import javax.swing.*;
import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class POSController {
    private static final int LOW_STOCK_THRESHOLD = 5;

    private LoginView loginView;
    private CashierView cashierView;
    private AdminDashboardView adminView;
    private User loggedInUser;

    private List<Product> availableProducts = new ArrayList<>();
    private List<SaleItem> cart = new ArrayList<>();

    public POSController(LoginView loginView) {
        this.loginView = loginView;
        this.loginView.btnLogin.addActionListener(e -> handleLogin());
    }

    private void handleLogin() {
        String u = loginView.txtUsername.getText().trim();
        String p = new String(loginView.txtPassword.getPassword());

        String sql = "SELECT * FROM users WHERE username = ? AND password = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, u);
            ps.setString(2, p);
            ResultSet rs = ps.executeQuery();

            if (rs.next()) {
                loggedInUser = new User(
                        rs.getInt("id"),
                        rs.getString("username"),
                        rs.getString("password"),
                        rs.getString("role")
                );
                loginView.dispose();

                if ("ADMIN".equalsIgnoreCase(loggedInUser.getRole())) {
                    openAdminDashboard();
                } else {
                    openCashierScreen();
                }
            } else {
                JOptionPane.showMessageDialog(loginView, "Invalid username or password.");
            }
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(loginView, "DB Error: " + ex.getMessage());
        }
    }

    // ---------------- CASHIER FLOW ----------------
    private void openCashierScreen() {
        cashierView = new CashierView(loggedInUser.getUsername());
        loadProductsForCashier("");

        cashierView.btnSearch.addActionListener(e ->
                loadProductsForCashier(cashierView.txtSearch.getText().trim()));
        cashierView.btnAddCart.addActionListener(e -> addToCart());
        cashierView.btnUpdateQty.addActionListener(e -> updateCartQty());
        cashierView.btnRemoveItem.addActionListener(e -> removeCartItem());
        cashierView.btnCheckout.addActionListener(e -> processCheckout());
        cashierView.btnLogout.addActionListener(e -> logout(cashierView));
        
        cashierView.setVisible(true);
    }

    private void loadProductsForCashier(String keyword) {
        availableProducts.clear();
        cashierView.cmbProducts.removeAllItems();

        String sql = "SELECT * FROM products WHERE quantity > 0 AND (name LIKE ? OR code LIKE ?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            String pattern = "%" + keyword + "%";
            ps.setString(1, pattern);
            ps.setString(2, pattern);
            ResultSet rs = ps.executeQuery();

            while (rs.next()) {
                Product prod = new Product(
                        rs.getInt("id"),
                        rs.getString("code"),
                        rs.getString("name"),
                        rs.getDouble("price"),
                        rs.getInt("quantity")
                );
                availableProducts.add(prod);
                cashierView.cmbProducts.addItem(
                        prod.getCode() + " - " + prod.getName() + " (" + String.format("%,.0f Rwf", prod.getPrice()) + ", Stock:" + prod.getQuantity() + ")"
                );
            }
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(cashierView, "Error loading products: " + ex.getMessage());
        }
    }

    private void addToCart() {
        int idx = cashierView.cmbProducts.getSelectedIndex();
        if (idx < 0 || idx >= availableProducts.size()) return;

        int qty;
        try {
            qty = Integer.parseInt(cashierView.txtQty.getText().trim());
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(cashierView, "Enter a valid quantity.");
            return;
        }

        Product selected = availableProducts.get(idx);
        if (qty <= 0 || qty > selected.getQuantity()) {
            JOptionPane.showMessageDialog(cashierView, "Invalid quantity or not enough stock.");
            return;
        }

        for (SaleItem item : cart) {
            if (item.getProduct().getId() == selected.getId()) {
                if (item.getQty() + qty > selected.getQuantity()) {
                    JOptionPane.showMessageDialog(cashierView, "Exceeds available stock.");
                    return;
                }
                item.setQty(item.getQty() + qty);
                refreshCartTable();
                return;
            }
        }

        cart.add(new SaleItem(selected, qty));
        refreshCartTable();
    }

    private void updateCartQty() {
        int row = cashierView.tblCart.getSelectedRow();
        if (row == -1) {
        JOptionPane.showMessageDialog(cashierView, "Please select an item in the cart first.");
        return;
        }
        try {
            int newQty = Integer.parseInt(cashierView.txtQty.getText().trim());
            SaleItem item = cart.get(row);
            if (newQty <= 0 || newQty > item.getProduct().getQuantity()) {
                JOptionPane.showMessageDialog(cashierView, "Invalid quantity.");
                return;
            }
            item.setQty(newQty);
            refreshCartTable();
            updateCartTotal();
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(cashierView, "Enter a valid number.");
        }
        
    }

    private void removeCartItem() {
        int row = cashierView.tblCart.getSelectedRow();
        if (row >= 0) {
            cart.remove(row);
            refreshCartTable();
        }
       
        if (row == -1) {
        JOptionPane.showMessageDialog(cashierView, "Please select an item in the cart first.");
        return;
    }

        cart.remove(row);
        refreshCartTable();

        updateCartTotal();
    }

    private double calculateCartTotal() {
        double total = 0;
        for (SaleItem item : cart) total += item.getSubtotal();
        return total;
    }

    private void refreshCartTable() {
        cashierView.cartModel.setRowCount(0);
        for (SaleItem item : cart) {
            cashierView.cartModel.addRow(new Object[]{
                    item.getProduct().getCode(),
                    item.getProduct().getName(),
                    item.getProduct().getPrice(),
                    item.getQty(),
                    item.getSubtotal()
            });
        }
        cashierView.lblTotal.setText(String.format("Total: %,.0f Rwf", calculateCartTotal()));
    }

    private void processCheckout() {
        if (cart.isEmpty()) {
            JOptionPane.showMessageDialog(cashierView, "Cart is empty.");
            return;
        }

        double total = calculateCartTotal();
        double paid;
        try {
            paid = Double.parseDouble(cashierView.txtPaid.getText().trim());
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(cashierView, "Enter a valid payment amount.");
            return;
        }

        if (paid < total) {
            JOptionPane.showMessageDialog(cashierView, "Amount paid is less than total.");
            return;
        }

        double change = paid - total;
        cashierView.lblChange.setText(String.format("Change: %,.0f Rwf", change));

        List<String> lowStockWarnings = new ArrayList<>();

        try (Connection conn = DBConnection.getConnection()) {
            conn.setAutoCommit(false);

            String saleSql = "INSERT INTO sales (cashier_name, total_amount, amount_paid, change_amount) VALUES (?, ?, ?, ?)";
            PreparedStatement salePs = conn.prepareStatement(saleSql, Statement.RETURN_GENERATED_KEYS);
            salePs.setString(1, loggedInUser.getUsername());
            salePs.setDouble(2, total);
            salePs.setDouble(3, paid);
            salePs.setDouble(4, change);
            salePs.executeUpdate();

            ResultSet keys = salePs.getGeneratedKeys();
            keys.next();
            int saleId = keys.getInt(1);

            String itemSql = "INSERT INTO sale_items (sale_id, product_id, product_name, quantity, price, subtotal) VALUES (?, ?, ?, ?, ?, ?)";
            String stockSql = "UPDATE products SET quantity = quantity - ? WHERE id = ?";

            for (SaleItem item : cart) {
                PreparedStatement itemPs = conn.prepareStatement(itemSql);
                itemPs.setInt(1, saleId);
                itemPs.setInt(2, item.getProduct().getId());
                itemPs.setString(3, item.getProduct().getName());
                itemPs.setInt(4, item.getQty());
                itemPs.setDouble(5, item.getProduct().getPrice());
                itemPs.setDouble(6, item.getSubtotal());
                itemPs.executeUpdate();

                PreparedStatement stockPs = conn.prepareStatement(stockSql);
                stockPs.setInt(1, item.getQty());
                stockPs.setInt(2, item.getProduct().getId());
                stockPs.executeUpdate();

                int remaining = item.getProduct().getQuantity() - item.getQty();
                if (remaining <= LOW_STOCK_THRESHOLD) {
                    lowStockWarnings.add(item.getProduct().getName() + " (left: " + remaining + ")");
                }
            }

            conn.commit();
            printReceipt(saleId, total, paid, change);

            cart.clear();
            refreshCartTable();
            cashierView.txtPaid.setText("");
            loadProductsForCashier("");

            if (!lowStockWarnings.isEmpty()) {
                JOptionPane.showMessageDialog(cashierView,
                        "Low Stock Warning:\n" + String.join("\n", lowStockWarnings));
            }
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(cashierView, "Checkout failed: " + ex.getMessage());
        }
    }

    private void printReceipt(int saleId, double total, double paid, double change) {
        StringBuilder sb = new StringBuilder();
        sb.append("=== SHOP RECEIPT ===\n");
        sb.append("Sale #: ").append(saleId).append("\n");
        sb.append("Date: ").append(LocalDateTime.now().toString().replace('T', ' ')).append("\n");
        sb.append("Cashier: ").append(loggedInUser.getUsername()).append("\n");
        sb.append("--------------------\n");
        for (SaleItem item : cart) {
            sb.append(item.getProduct().getName())
              .append(" x").append(item.getQty())
              .append(" = ").append(String.format("%,.0f Rwf", item.getSubtotal())).append("\n");
        }
        sb.append("--------------------\n");
        sb.append(String.format("TOTAL:  %,.0f Rwf\n", total));
        sb.append(String.format("PAID:   %,.0f Rwf\n", paid));
        sb.append(String.format("CHANGE: %,.0f Rwf\n", change));
        sb.append("Thank you!\n");
        cashierView.txtReceipt.setText(sb.toString());
    }

    // ---------------- ADMIN FLOW ----------------
    private void openAdminDashboard() {
        adminView = new AdminDashboardView(loggedInUser.getUsername());
        loadAdminProducts("");
        loadSalesAndReports();
        loadUsers();

        adminView.btnAddProd.addActionListener(e -> addProduct());
        adminView.btnEditProd.addActionListener(e -> editProduct());
        adminView.btnDelProd.addActionListener(e -> deleteProduct());
        adminView.btnSearchProd.addActionListener(e -> loadAdminProducts(adminView.txtProdSearch.getText().trim()));

        adminView.btnAddUser.addActionListener(e -> addUser());
        adminView.btnEditUser.addActionListener(e -> editUser());
        adminView.btnDelUser.addActionListener(e -> deleteUser());
        adminView.btnLogout.addActionListener(e -> logout(adminView));
        adminView.setVisible(true);
    }

    private void loadAdminProducts(String keyword) {
        adminView.prodModel.setRowCount(0);
        List<String> lowStock = new ArrayList<>();
        String sql = "SELECT * FROM products WHERE name LIKE ? OR code LIKE ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, "%" + keyword + "%");
            ps.setString(2, "%" + keyword + "%");
            ResultSet rs = ps.executeQuery();

            while (rs.next()) {
                int qty = rs.getInt("quantity");
                String name = rs.getString("name");
                if (qty <= LOW_STOCK_THRESHOLD) lowStock.add(name + " (" + qty + ")");

                adminView.prodModel.addRow(new Object[]{
                        rs.getInt("id"), rs.getString("code"), name,
                        rs.getDouble("price"), qty
                });
            }
            
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(adminView, "Error: " + ex.getMessage());
        }
    }

    private void addProduct() {
        try {
            String code = adminView.txtProdCode.getText().trim();
            String name = adminView.txtProdName.getText().trim();
            double price = Double.parseDouble(adminView.txtProdPrice.getText().trim());
            int qty = Integer.parseInt(adminView.txtProdQty.getText().trim());

            String sql = "INSERT INTO products (code, name, price, quantity) VALUES (?, ?, ?, ?)";
            try (Connection conn = DBConnection.getConnection();
                 PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setString(1, code);
                ps.setString(2, name);
                ps.setDouble(3, price);
                ps.setInt(4, qty);
                ps.executeUpdate();
                loadAdminProducts("");
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(adminView, "Check product inputs: " + ex.getMessage());
        }
    }

    private void editProduct() {
        int row = adminView.tblProducts.getSelectedRow();
        if (row < 0) return;
        int id = (int) adminView.prodModel.getValueAt(row, 0);

        try {
            double price = Double.parseDouble(adminView.txtProdPrice.getText().trim());
            int qty = Integer.parseInt(adminView.txtProdQty.getText().trim());

            String sql = "UPDATE products SET price = ?, quantity = ? WHERE id = ?";
            try (Connection conn = DBConnection.getConnection();
                 PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setDouble(1, price);
                ps.setInt(2, qty);
                ps.setInt(3, id);
                ps.executeUpdate();
                loadAdminProducts("");
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(adminView, "Enter valid price and quantity.");
        }
    }

    private void deleteProduct() {
        int row = adminView.tblProducts.getSelectedRow();
        if (row < 0) return;
        int id = (int) adminView.prodModel.getValueAt(row, 0);

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement("DELETE FROM products WHERE id = ?")) {
            ps.setInt(1, id);
            ps.executeUpdate();
            loadAdminProducts("");
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(adminView, "Cannot delete (may be linked to past sales).");
        }
    }

    private void loadSalesAndReports() {
        adminView.salesModel.setRowCount(0);
        try (Connection conn = DBConnection.getConnection()) {
            ResultSet rs = conn.createStatement().executeQuery("SELECT * FROM sales ORDER BY id DESC");
            while (rs.next()) {
                adminView.salesModel.addRow(new Object[]{
                        rs.getInt("id"), rs.getString("cashier_name"),
                        rs.getDouble("total_amount"), rs.getDouble("amount_paid"),
                        rs.getDouble("change_amount"), rs.getTimestamp("sale_date")
                });
            }

            ResultSet dailyRs = conn.createStatement().executeQuery(
                    "SELECT COALESCE(SUM(total_amount), 0) AS daily_total FROM sales WHERE DATE(sale_date) = CURDATE()"
            );
            if (dailyRs.next()) {
                adminView.lblDailyTotal.setText(String.format("Today's Sales: %,.0f Rwf", dailyRs.getDouble("daily_total")));
            }

            ResultSet topRs = conn.createStatement().executeQuery(
                    "SELECT product_name, SUM(quantity) AS total_sold FROM sale_items GROUP BY product_name ORDER BY total_sold DESC LIMIT 5"
            );
            StringBuilder topSb = new StringBuilder("Top Selling Products:\n");
            while (topRs.next()) {
                topSb.append("- ").append(topRs.getString("product_name"))
                     .append(" (Sold: ").append(topRs.getInt("total_sold")).append(")\n");
            }
            adminView.txtTopProducts.setText(topSb.toString());
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(adminView, "Report error: " + ex.getMessage());
        }
    }

    private void loadUsers() {
        adminView.userModel.setRowCount(0);
        try (Connection conn = DBConnection.getConnection();
             ResultSet rs = conn.createStatement().executeQuery("SELECT id, username, role FROM users")) {
            while (rs.next()) {
                adminView.userModel.addRow(new Object[]{
                        rs.getInt("id"), rs.getString("username"), rs.getString("role")
                });
            }
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(adminView, "Error loading users: " + ex.getMessage());
        }
    }

    private void addUser() {
        String u = adminView.txtUserName.getText().trim();
        String p = adminView.txtUserPass.getText().trim();
        String r = (String) adminView.cmbRole.getSelectedItem();
        if (u.isEmpty() || p.isEmpty()) return;

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement("INSERT INTO users (username, password, role) VALUES (?, ?, ?)")) {
            ps.setString(1, u);
            ps.setString(2, p);
            ps.setString(3, r);
            ps.executeUpdate();
            loadUsers();
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(adminView, "User error: " + ex.getMessage());
        }
    }

    private void editUser() {
        int row = adminView.tblUsers.getSelectedRow();
        if (row < 0) return;
        int id = (int) adminView.userModel.getValueAt(row, 0);
        String p = adminView.txtUserPass.getText().trim();
        String r = (String) adminView.cmbRole.getSelectedItem();
        if (p.isEmpty()) return;

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement("UPDATE users SET password = ?, role = ? WHERE id = ?")) {
            ps.setString(1, p);
            ps.setString(2, r);
            ps.setInt(3, id);
            ps.executeUpdate();
            loadUsers();
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(adminView, "Update error: " + ex.getMessage());
        }
    }

    private void deleteUser() {
        int row = adminView.tblUsers.getSelectedRow();
        if (row < 0) return;
        int id = (int) adminView.userModel.getValueAt(row, 0);

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement("DELETE FROM users WHERE id = ?")) {
            ps.setInt(1, id);
            ps.executeUpdate();
            loadUsers();
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(adminView, "Delete error: " + ex.getMessage());
        }
    }
    private void logout(JFrame currentView) {
    int choice = JOptionPane.showConfirmDialog(
            currentView,
            "Are you sure you want to log out?",
            "Confirm Logout",
            JOptionPane.YES_NO_OPTION
    );

    if (choice == JOptionPane.YES_OPTION) {
        currentView.dispose();
        LoginView loginView = new LoginView();
        new POSController(loginView);
        loginView.setVisible(true);
    }
}

    private void updateCartTotal() {
        throw new UnsupportedOperationException("Not supported yet."); // Generated from nbfs://nbhost/SystemFileSystem/Templates/Classes/Code/GeneratedMethodBody
    }
}

