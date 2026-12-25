package com.mycompany.umutungolandtracker.dao;

import com.mycompany.umutungolandtracker.config.DatabaseConnection;
import com.mycompany.umutungolandtracker.model.Plot;
import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class LandDAO {

    public void addPlot(Plot plot) throws SQLException {
        String sql = """
                INSERT INTO plots (plot_code, owner_name, location, area_sqm, total_price, amount_paid, status)
                VALUES (?, ?, ?, ?, ?, ?, ?)
                """;
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, plot.getPlotCode());
            stmt.setString(2, plot.getOwnerName());
            stmt.setString(3, plot.getLocation());
            stmt.setDouble(4, plot.getAreaSqm());
            stmt.setBigDecimal(5, plot.getTotalPrice());
            stmt.setBigDecimal(6, BigDecimal.ZERO);
            stmt.setString(7, "ACTIVE");
            stmt.executeUpdate();
        }
    }

    public List<Plot> getAllPlots() throws SQLException {
        String sql = """
                SELECT id, plot_code, owner_name, location, area_sqm, total_price, amount_paid, status, created_at
                FROM plots
                ORDER BY id DESC
                """;
        List<Plot> plots = new ArrayList<>();
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            while (rs.next()) {
                Date createdDate = rs.getDate("created_at");
                LocalDate createdAt = createdDate != null ? createdDate.toLocalDate() : null;
                Plot p = new Plot(
                        rs.getInt("id"),
                        rs.getString("plot_code"),
                        rs.getString("owner_name"),
                        rs.getString("location"),
                        rs.getDouble("area_sqm"),
                        rs.getBigDecimal("total_price"),
                        rs.getBigDecimal("amount_paid"),
                        rs.getString("status"),
                        createdAt
                );
                plots.add(p);
            }
        }
        return plots;
    }

    public void recordInstallment(int plotId, BigDecimal amount, LocalDate paymentDate,
                                   String paymentMethod, String receiptRef) throws SQLException {
        String insertInstallment = """
                INSERT INTO installments (plot_id, amount, payment_date, payment_method, receipt_ref)
                VALUES (?, ?, ?, ?, ?)
                """;
        String selectPlot = "SELECT total_price, amount_paid FROM plots WHERE id = ? FOR UPDATE";
        String updatePlot = "UPDATE plots SET amount_paid = ?, status = ? WHERE id = ?";

        try (Connection conn = DatabaseConnection.getConnection()) {
            conn.setAutoCommit(false);
            try {
                try (PreparedStatement ins = conn.prepareStatement(insertInstallment)) {
                    ins.setInt(1, plotId);
                    ins.setBigDecimal(2, amount);
                    ins.setDate(3, Date.valueOf(paymentDate));
                    ins.setString(4, paymentMethod);
                    ins.setString(5, receiptRef);
                    ins.executeUpdate();
                }

                BigDecimal totalPrice;
                BigDecimal currentPaid;
                try (PreparedStatement sel = conn.prepareStatement(selectPlot)) {
                    sel.setInt(1, plotId);
                    try (ResultSet rs = sel.executeQuery()) {
                        if (!rs.next()) {
                            throw new SQLException("Plot not found: " + plotId);
                        }
                        totalPrice = rs.getBigDecimal("total_price");
                        currentPaid = rs.getBigDecimal("amount_paid");
                    }
                }

                BigDecimal newPaid = currentPaid.add(amount);
                String newStatus = newPaid.compareTo(totalPrice) >= 0 ? "COMPLETED" : "ACTIVE";

                try (PreparedStatement upd = conn.prepareStatement(updatePlot)) {
                    upd.setBigDecimal(1, newPaid);
                    upd.setString(2, newStatus);
                    upd.setInt(3, plotId);
                    upd.executeUpdate();
                }

                conn.commit();
            } catch (SQLException ex) {
                conn.rollback();
                throw ex;
            } finally {
                conn.setAutoCommit(true);
            }
        }
    }
}
