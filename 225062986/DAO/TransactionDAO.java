
package com.profitline.dao;

import com.profitline.config.Database;
import com.profitline.model.*;

import java.sql.*;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

public class TransactionDAO {

    public void record(String type, Integer productId,
                       int quantity, BigDecimal unitPrice,
                       String description, User user)
            throws Exception {

        if (user == null)
            throw new SecurityException("Login required.");

        if (!"SALE".equals(type)
                && !"PURCHASE".equals(type)
                && !"EXPENSE".equals(type)) {
            throw new IllegalArgumentException("Invalid transaction type.");
        }

        if (unitPrice == null || unitPrice.signum() < 0)
            throw new IllegalArgumentException("Invalid price.");

        if (!"EXPENSE".equals(type) && quantity <= 0)
            throw new IllegalArgumentException("Invalid quantity.");

        if ("EXPENSE".equals(type) && unitPrice.signum() <= 0)
            throw new IllegalArgumentException("Expense must be positive.");

        if (!"EXPENSE".equals(type) && productId == null)
            throw new IllegalArgumentException("Select a product.");

        try (Connection c = Database.getConnection()) {

            c.setAutoCommit(false);

            try {
                BigDecimal amount = unitPrice.multiply(
                        BigDecimal.valueOf(quantity)
                );

                BigDecimal costAtSale = null;

                if ("SALE".equals(type)) {

                    try (PreparedStatement p = c.prepareStatement("""
                        SELECT quantity, cost_price
                        FROM products
                        WHERE id = ? AND active = TRUE
                        FOR UPDATE
                    """)) {

                        p.setInt(1, productId);

                        try (ResultSet r = p.executeQuery()) {
                            if (!r.next())
                                throw new SQLException("Product not found.");

                            if (r.getInt("quantity") < quantity)
                                throw new SQLException("Insufficient stock.");

                            costAtSale = r.getBigDecimal("cost_price");
                        }
                    }

                    try (PreparedStatement p = c.prepareStatement("""
                        UPDATE products
                        SET quantity = quantity - ?
                        WHERE id = ?
                    """)) {

                        p.setInt(1, quantity);
                        p.setInt(2, productId);
                        p.executeUpdate();
                    }
                }

                if ("PURCHASE".equals(type)) {

                    try (PreparedStatement p = c.prepareStatement("""
                        SELECT quantity, cost_price
                        FROM products
                        WHERE id = ? AND active = TRUE
                        FOR UPDATE
                    """)) {

                        p.setInt(1, productId);

                        try (ResultSet r = p.executeQuery()) {
                            if (!r.next())
                                throw new SQLException("Product not found.");

                            int oldQuantity = r.getInt("quantity");
                            BigDecimal oldCost = r.getBigDecimal("cost_price");

                            int newQuantity = oldQuantity + quantity;

                            BigDecimal average = oldCost
                                    .multiply(BigDecimal.valueOf(oldQuantity))
                                    .add(unitPrice.multiply(
                                            BigDecimal.valueOf(quantity)
                                    ))
                                    .divide(
                                            BigDecimal.valueOf(newQuantity),
                                            2,
                                            java.math.RoundingMode.HALF_UP
                                    );

                            try (PreparedStatement update = c.prepareStatement("""
                                UPDATE products
                                SET quantity = ?, cost_price = ?
                                WHERE id = ?
                            """)) {

                                update.setInt(1, newQuantity);
                                update.setBigDecimal(2, average);
                                update.setInt(3, productId);
                                update.executeUpdate();
                            }
                        }
                    }
                }

                try (PreparedStatement p = c.prepareStatement("""
                    INSERT INTO transactions
                    (type, product_id, quantity, unit_price, amount,
                     cost_price_at_sale, description, user_id)
                    VALUES (?, ?, ?, ?, ?, ?, ?, ?)
                """)) {

                    p.setString(1, type);

                    if (productId == null)
                        p.setNull(2, Types.INTEGER);
                    else
                        p.setInt(2, productId);

                    p.setInt(3, quantity);
                    p.setBigDecimal(4, unitPrice);
                    p.setBigDecimal(5, amount);

                    if (costAtSale == null)
                        p.setNull(6, Types.NUMERIC);
                    else
                        p.setBigDecimal(6, costAtSale);

                    p.setString(7, description);
                    p.setInt(8, user.getId());

                    p.executeUpdate();
                }

                c.commit();

            } catch (Exception e) {
                c.rollback();
                throw e;
            } finally {
                c.setAutoCommit(true);
            }
        }
    }

    public List<BusinessTransaction> getTransactions() throws Exception {

        List<BusinessTransaction> transactions = new ArrayList<>();

        String sql = """
            SELECT
                t.id,
                t.type,
                COALESCE(p.name, 'General Expense') AS product_name,
                t.quantity,
                t.unit_price,
                t.amount,
                t.description,
                t.created_at
            FROM transactions t
            LEFT JOIN products p ON t.product_id = p.id
            ORDER BY t.created_at DESC, t.id DESC
        """;

        try (Connection c = Database.getConnection();
             PreparedStatement p = c.prepareStatement(sql);
             ResultSet r = p.executeQuery()) {

            while (r.next()) {

                Timestamp timestamp = r.getTimestamp("created_at");

                BusinessTransaction transaction = new BusinessTransaction(
                        r.getInt("id"),
                        r.getString("type"),
                        r.getString("product_name"),
                        r.getInt("quantity"),
                        r.getBigDecimal("unit_price"),
                        r.getBigDecimal("amount"),
                        r.getString("description"),
                        timestamp == null ? null : timestamp.toLocalDateTime()
                );

                transactions.add(transaction);
            }
        }

        return transactions;
    }
}
