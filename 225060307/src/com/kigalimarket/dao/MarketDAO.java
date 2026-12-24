package com.kigalimarket.dao;

import com.kigalimarket.model.Market;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class MarketDAO {

    public boolean addMarket(Market market) throws SQLException {
        String sql = "INSERT INTO markets (name, location) VALUES (?, ?)";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, market.getName().trim());
            pstmt.setString(2, market.getLocation().trim());

            return pstmt.executeUpdate() > 0;
        }
    }

    public List<Market> getAllMarkets() throws SQLException {
        List<Market> markets = new ArrayList<>();
        String sql = "SELECT market_id, name, location FROM markets ORDER BY name ASC";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql);
             ResultSet rs = pstmt.executeQuery()) {

            while (rs.next()) {
                markets.add(mapResultSetToMarket(rs));
            }
        }
        return markets;
    }

    public Market getMarketById(int marketId) throws SQLException {
        String sql = "SELECT market_id, name, location FROM markets WHERE market_id = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, marketId);

            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    return mapResultSetToMarket(rs);
                }
            }
        }
        return null;
    }

    public List<Market> searchMarkets(String keyword) throws SQLException {
        List<Market> markets = new ArrayList<>();
        String sql = """
                SELECT market_id, name, location
                FROM markets
                WHERE LOWER(name) LIKE LOWER(?) OR LOWER(location) LIKE LOWER(?)
                ORDER BY name ASC
                """;

        String pattern = "%" + keyword.trim() + "%";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, pattern);
            pstmt.setString(2, pattern);

            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    markets.add(mapResultSetToMarket(rs));
                }
            }
        }
        return markets;
    }

    public boolean updateMarket(Market market) throws SQLException {
        String sql = "UPDATE markets SET name = ?, location = ? WHERE market_id = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, market.getName().trim());
            pstmt.setString(2, market.getLocation().trim());
            pstmt.setInt(3, market.getMarketId());

            return pstmt.executeUpdate() > 0;
        }
    }

    public boolean deleteMarket(int marketId) throws SQLException {
        String sql = "DELETE FROM markets WHERE market_id = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, marketId);
            return pstmt.executeUpdate() > 0;
        }
    }

    public boolean marketNameExists(String name, int excludeMarketId) throws SQLException {
        String sql = "SELECT COUNT(*) FROM markets WHERE LOWER(name) = LOWER(?) AND market_id <> ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, name.trim());
            pstmt.setInt(2, excludeMarketId);

            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1) > 0;
                }
            }
        }
        return false;
    }

    private Market mapResultSetToMarket(ResultSet rs) throws SQLException {
        return new Market(
                rs.getInt("market_id"),
                rs.getString("name"),
                rs.getString("location")
        );
    }
}