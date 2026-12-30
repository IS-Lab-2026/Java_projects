
package com.profitline.dao;

import com.profitline.config.Database;
import com.profitline.model.FinancialSummary;

import java.sql.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class AnalyticsDAO {

    public record DailyReport(
            LocalDate date,
            BigDecimal revenue,
            BigDecimal purchases,
            BigDecimal expenses,
            BigDecimal cogs,
            BigDecimal grossProfit,
            BigDecimal netProfit
    ) {}

    public FinancialSummary getSummary(
            LocalDate start, LocalDate end) throws SQLException {

        validateDateRange(start, end);

        String sql = """
            SELECT
                COALESCE(SUM(CASE WHEN type = 'SALE'
                    THEN amount ELSE 0 END), 0) AS revenue,
                COALESCE(SUM(CASE WHEN type = 'SALE'
                    THEN quantity * cost_price_at_sale ELSE 0 END), 0) AS cogs,
                COALESCE(SUM(CASE WHEN type = 'EXPENSE'
                    THEN amount ELSE 0 END), 0) AS expenses
            FROM transactions
            WHERE created_at >= ? AND created_at < ?
        """;

        BigDecimal revenue;
        BigDecimal cogs;
        BigDecimal expenses;

        try (Connection c = Database.getConnection();
             PreparedStatement p = c.prepareStatement(sql)) {

            p.setTimestamp(1, Timestamp.valueOf(start.atStartOfDay()));
            p.setTimestamp(2, Timestamp.valueOf(end.plusDays(1).atStartOfDay()));

            try (ResultSet r = p.executeQuery()) {
                r.next();

                revenue = r.getBigDecimal("revenue");
                cogs = r.getBigDecimal("cogs");
                expenses = r.getBigDecimal("expenses");
            }
        }

        int lowStock;

        try (Connection c = Database.getConnection();
             PreparedStatement p = c.prepareStatement("""
                SELECT COUNT(*)
                FROM products
                WHERE active = TRUE
                AND quantity <= reorder_level
             """);
             ResultSet r = p.executeQuery()) {

            r.next();
            lowStock = r.getInt(1);
        }

        return new FinancialSummary(
                revenue,
                cogs,
                expenses,
                lowStock
        );
    }

    public List<DailyReport> getDailyReport(
            LocalDate start, LocalDate end) throws SQLException {

        validateDateRange(start, end);

        String sql = """
            SELECT
                DATE(created_at) AS report_date,

                COALESCE(SUM(CASE
                    WHEN type = 'SALE'
                    THEN amount ELSE 0
                END), 0) AS revenue,

                COALESCE(SUM(CASE
                    WHEN type = 'PURCHASE'
                    THEN amount ELSE 0
                END), 0) AS purchases,

                COALESCE(SUM(CASE
                    WHEN type = 'EXPENSE'
                    THEN amount ELSE 0
                END), 0) AS expenses,

                COALESCE(SUM(CASE
                    WHEN type = 'SALE'
                    THEN quantity * cost_price_at_sale ELSE 0
                END), 0) AS cogs

            FROM transactions

            WHERE created_at >= ?
            AND created_at < ?

            GROUP BY DATE(created_at)
            ORDER BY report_date ASC
        """;

        List<DailyReport> reports = new ArrayList<>();

        try (Connection c = Database.getConnection();
             PreparedStatement p = c.prepareStatement(sql)) {

            p.setTimestamp(1, Timestamp.valueOf(start.atStartOfDay()));
            p.setTimestamp(2, Timestamp.valueOf(end.plusDays(1).atStartOfDay()));

            try (ResultSet r = p.executeQuery()) {

                while (r.next()) {

                    LocalDate date = r.getDate("report_date").toLocalDate();

                    BigDecimal revenue = r.getBigDecimal("revenue");
                    BigDecimal purchases = r.getBigDecimal("purchases");
                    BigDecimal expenses = r.getBigDecimal("expenses");
                    BigDecimal cogs = r.getBigDecimal("cogs");

                    BigDecimal grossProfit = revenue.subtract(cogs);
                    BigDecimal netProfit = grossProfit.subtract(expenses);

                    reports.add(new DailyReport(
                            date,
                            revenue,
                            purchases,
                            expenses,
                            cogs,
                            grossProfit,
                            netProfit
                    ));
                }
            }
        }

        return reports;
    }

    private void validateDateRange(
            LocalDate start, LocalDate end) {

        if (start == null || end == null) {
            throw new IllegalArgumentException(
                    "Start date and end date are required."
            );
        }

        if (start.isAfter(end)) {
            throw new IllegalArgumentException(
                    "Start date cannot be after end date."
            );
        }
    }
}
