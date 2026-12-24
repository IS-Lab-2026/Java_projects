package com.marketdecision.repository;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;

import com.marketdecision.model.Grade;
import com.marketdecision.model.Market;
import com.marketdecision.model.PriceEntry;
import com.marketdecision.model.Product;
import com.marketdecision.model.UnitType;

public class MySqlPriceRepository {

    public List<PriceEntry> findAllPriceEntries() throws SQLException {
        String sql = """
                SELECT
                    pe.id AS pe_id,
                    pe.price,
                    pe.unit_type,
                    pe.recorded_at,
                    m.id AS m_id,
                    m.name AS m_name,
                    m.location AS m_location,
                    m.distance_km,
                    m.transport_cost,
                    p.id AS p_id,
                    p.name AS p_name,
                    p.category,
                    p.grade
                FROM price_entries pe
                JOIN markets m ON pe.market_id = m.id
                JOIN products p ON pe.product_id = p.id
                ORDER BY pe.recorded_at DESC
                """;

        List<PriceEntry> entries = new ArrayList<>();
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {
                Market market = new Market(
                        rs.getString("m_id"),
                        rs.getString("m_name"),
                        rs.getString("m_location"),
                        rs.getDouble("distance_km"),
                        rs.getBigDecimal("transport_cost")
                );
                Product product = new Product(
                        rs.getString("p_id"),
                        rs.getString("p_name"),
                        rs.getString("category"),
                        Grade.valueOf(rs.getString("grade"))
                );
                PriceEntry entry = new PriceEntry(
                        rs.getString("pe_id"),
                        market,
                        product,
                        rs.getBigDecimal("price"),
                        UnitType.valueOf(rs.getString("unit_type")),
                        rs.getTimestamp("recorded_at").toLocalDateTime()
                );
                entries.add(entry);
            }
        }
        return entries;
    }

    public void insertPriceEntry(PriceEntry entry) throws SQLException {
        String sql = """
                INSERT INTO price_entries
                    (id, market_id, product_id, price, unit_type, recorded_at)
                VALUES (?, ?, ?, ?, ?, ?)
                """;

        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, entry.getId());
            stmt.setString(2, entry.getMarket().getId());
            stmt.setString(3, entry.getProduct().getId());
            stmt.setBigDecimal(4, entry.getPrice());
            stmt.setString(5, entry.getUnitType().name());
            stmt.setTimestamp(6, Timestamp.valueOf(entry.getRecordedAt()));
            stmt.executeUpdate();
        }
    }
}