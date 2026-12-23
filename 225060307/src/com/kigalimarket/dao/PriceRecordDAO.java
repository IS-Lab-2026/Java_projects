package com.kigalimarket.dao;

import com.kigalimarket.model.PriceRecord;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class PriceRecordDAO {

    public static class PriceChangeRow {
        private final String productName;
        private final String productUnit;
        private final String marketName;
        private final double startPrice;
        private final String startDate;
        private final double endPrice;
        private final String endDate;
        private final double difference;
        private final double percentChange;

        public PriceChangeRow(String productName, String productUnit, String marketName,
                              double startPrice, String startDate,
                              double endPrice, String endDate) {
            this.productName = productName;
            this.productUnit = productUnit;
            this.marketName = marketName;
            this.startPrice = startPrice;
            this.startDate = startDate;
            this.endPrice = endPrice;
            this.endDate = endDate;
            this.difference = endPrice - startPrice;
            this.percentChange = startPrice > 0 ? ((endPrice - startPrice) / startPrice) * 100.0 : 0.0;
        }

        public String getProductName() { return productName; }
        public String getProductUnit() { return productUnit; }
        public String getMarketName() { return marketName; }
        public double getStartPrice() { return startPrice; }
        public String getStartDate() { return startDate; }
        public double getEndPrice() { return endPrice; }
        public String getEndDate() { return endDate; }
        public double getDifference() { return difference; }
        public double getPercentChange() { return percentChange; }
    }

    public boolean addPriceRecord(PriceRecord record) throws SQLException {
        String sql = "INSERT INTO price_records (product_id, market_id, price, recorded_date) VALUES (?, ?, ?, ?)";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, record.getProductId());
            pstmt.setInt(2, record.getMarketId());
            pstmt.setDouble(3, record.getPrice());
            pstmt.setString(4, record.getRecordedDate().trim());

            return pstmt.executeUpdate() > 0;
        }
    }

    public boolean updatePriceRecord(PriceRecord record) throws SQLException {
        String sql = """
                UPDATE price_records
                SET product_id = ?, market_id = ?, price = ?, recorded_date = ?
                WHERE record_id = ?
                """;

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, record.getProductId());
            pstmt.setInt(2, record.getMarketId());
            pstmt.setDouble(3, record.getPrice());
            pstmt.setString(4, record.getRecordedDate().trim());
            pstmt.setInt(5, record.getRecordId());

            return pstmt.executeUpdate() > 0;
        }
    }

    public boolean deletePriceRecord(int recordId) throws SQLException {
        String sql = "DELETE FROM price_records WHERE record_id = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, recordId);
            return pstmt.executeUpdate() > 0;
        }
    }

    public List<PriceRecord> getAllPriceRecords() throws SQLException {
        List<PriceRecord> records = new ArrayList<>();
        String sql = """
                SELECT pr.record_id, pr.product_id, pr.market_id, pr.price, pr.recorded_date,
                       p.name AS product_name, p.unit AS product_unit,
                       m.name AS market_name, m.location AS market_location
                FROM price_records pr
                JOIN products p ON pr.product_id = p.product_id
                JOIN markets m ON pr.market_id = m.market_id
                ORDER BY pr.recorded_date DESC, pr.record_id DESC
                """;

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql);
             ResultSet rs = pstmt.executeQuery()) {

            while (rs.next()) {
                records.add(mapJoinedRecord(rs));
            }
        }
        return records;
    }

    public List<PriceRecord> getFilteredPriceRecords(Integer marketId, String dateFilter, String keyword) throws SQLException {
        List<PriceRecord> records = new ArrayList<>();
        StringBuilder sql = new StringBuilder("""
                SELECT pr.record_id, pr.product_id, pr.market_id, pr.price, pr.recorded_date,
                       p.name AS product_name, p.unit AS product_unit,
                       m.name AS market_name, m.location AS market_location
                FROM price_records pr
                JOIN products p ON pr.product_id = p.product_id
                JOIN markets m ON pr.market_id = m.market_id
                WHERE 1 = 1
                """);

        List<Object> params = new ArrayList<>();

        if (marketId != null && marketId > 0) {
            sql.append(" AND pr.market_id = ?");
            params.add(marketId);
        }
        if (dateFilter != null && !dateFilter.isBlank()) {
            sql.append(" AND pr.recorded_date = ?");
            params.add(dateFilter.trim());
        }
        if (keyword != null && !keyword.isBlank()) {
            sql.append(" AND (LOWER(p.name) LIKE LOWER(?) OR LOWER(m.name) LIKE LOWER(?) OR LOWER(p.category) LIKE LOWER(?))");
            String pattern = "%" + keyword.trim() + "%";
            params.add(pattern);
            params.add(pattern);
            params.add(pattern);
        }

        sql.append(" ORDER BY pr.recorded_date DESC, pr.record_id DESC");

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql.toString())) {

            for (int i = 0; i < params.size(); i++) {
                Object param = params.get(i);
                if (param instanceof Integer intVal) {
                    pstmt.setInt(i + 1, intVal);
                } else {
                    pstmt.setString(i + 1, param.toString());
                }
            }

            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    records.add(mapJoinedRecord(rs));
                }
            }
        }
        return records;
    }

    /**
     * Returns the latest recorded price for a product in each market, sorted cheapest first.
     */
    public List<PriceRecord> getLatestPricesByProduct(int productId) throws SQLException {
        List<PriceRecord> records = new ArrayList<>();
        String sql = """
                SELECT pr.record_id, pr.product_id, pr.market_id, pr.price, pr.recorded_date,
                       p.name AS product_name, p.unit AS product_unit,
                       m.name AS market_name, m.location AS market_location
                FROM (
                    SELECT record_id, product_id, market_id, price, recorded_date,
                           ROW_NUMBER() OVER (
                               PARTITION BY product_id, market_id
                               ORDER BY recorded_date DESC, record_id DESC
                           ) AS rn
                    FROM price_records
                    WHERE product_id = ?
                ) pr
                JOIN products p ON pr.product_id = p.product_id
                JOIN markets m ON pr.market_id = m.market_id
                WHERE pr.rn = 1
                ORDER BY pr.price ASC, m.name ASC
                """;

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, productId);

            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    records.add(mapJoinedRecord(rs));
                }
            }
        }
        return records;
    }

    /**
     * Returns the single latest price for a specific product and market (used by Shopping List).
     */
    public Double getLatestPrice(int productId, int marketId) throws SQLException {
        String sql = """
                SELECT price
                FROM price_records
                WHERE product_id = ? AND market_id = ?
                ORDER BY recorded_date DESC, record_id DESC
                LIMIT 1
                """;

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, productId);
            pstmt.setInt(2, marketId);

            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getDouble("price");
                }
            }
        }
        return null;
    }

    /**
     * Returns historical prices for a product (optionally filtered by market), oldest to newest.
     */
    public List<PriceRecord> getPriceHistory(int productId, Integer marketId) throws SQLException {
        List<PriceRecord> records = new ArrayList<>();
        boolean filterByMarket = marketId != null && marketId > 0;

        String sql = filterByMarket
                ? """
                  SELECT pr.record_id, pr.product_id, pr.market_id, pr.price, pr.recorded_date,
                         p.name AS product_name, p.unit AS product_unit,
                         m.name AS market_name, m.location AS market_location
                  FROM price_records pr
                  JOIN products p ON pr.product_id = p.product_id
                  JOIN markets m ON pr.market_id = m.market_id
                  WHERE pr.product_id = ? AND pr.market_id = ?
                  ORDER BY pr.recorded_date ASC, pr.record_id ASC
                  """
                : """
                  SELECT pr.record_id, pr.product_id, pr.market_id, pr.price, pr.recorded_date,
                         p.name AS product_name, p.unit AS product_unit,
                         m.name AS market_name, m.location AS market_location
                  FROM price_records pr
                  JOIN products p ON pr.product_id = p.product_id
                  JOIN markets m ON pr.market_id = m.market_id
                  WHERE pr.product_id = ?
                  ORDER BY pr.recorded_date ASC, pr.record_id ASC
                  """;

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, productId);
            if (filterByMarket) {
                pstmt.setInt(2, marketId);
            }

            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    records.add(mapJoinedRecord(rs));
                }
            }
        }
        return records;
    }

    /**
     * Calculates the price trend from a chronological (oldest -> newest) history list.
     */
    public String calculateTrend(List<PriceRecord> chronologicalHistory) {
        if (chronologicalHistory == null || chronologicalHistory.size() < 2) {
            return "STABLE (Not enough data)";
        }
        double first = chronologicalHistory.get(0).getPrice();
        double last = chronologicalHistory.get(chronologicalHistory.size() - 1).getPrice();
        double diff = last - first;

        if (diff > 0.009) {
            return "UP (+" + String.format("%,.0f", diff) + " RWF)";
        } else if (diff < -0.009) {
            return "DOWN (" + String.format("%,.0f", diff) + " RWF)";
        }
        return "STABLE (0 RWF)";
    }

    /**
     * Returns latest price records across all products and markets ordered by price.
     * Pass cheapestFirst = true for cheapest items, false for most expensive items.
     */
    public List<PriceRecord> getLatestPricesRanked(boolean cheapestFirst, int limit) throws SQLException {
        List<PriceRecord> records = new ArrayList<>();
        String direction = cheapestFirst ? "ASC" : "DESC";

        String sql = """
                SELECT pr.record_id, pr.product_id, pr.market_id, pr.price, pr.recorded_date,
                       p.name AS product_name, p.unit AS product_unit,
                       m.name AS market_name, m.location AS market_location
                FROM (
                    SELECT record_id, product_id, market_id, price, recorded_date,
                           ROW_NUMBER() OVER (
                               PARTITION BY product_id, market_id
                               ORDER BY recorded_date DESC, record_id DESC
                           ) AS rn
                    FROM price_records
                ) pr
                JOIN products p ON pr.product_id = p.product_id
                JOIN markets m ON pr.market_id = m.market_id
                WHERE pr.rn = 1
                ORDER BY pr.price %s, p.name ASC
                LIMIT ?
                """.formatted(direction);

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, Math.max(1, limit));

            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    records.add(mapJoinedRecord(rs));
                }
            }
        }
        return records;
    }

    /**
     * Finds products/markets with the biggest absolute price changes within a date range.
     */
    public List<PriceChangeRow> getBiggestPriceChanges(String startDate, String endDate) throws SQLException {
        Map<String, List<PriceRecord>> grouped = new LinkedHashMap<>();

        String sql = """
                SELECT pr.record_id, pr.product_id, pr.market_id, pr.price, pr.recorded_date,
                       p.name AS product_name, p.unit AS product_unit,
                       m.name AS market_name, m.location AS market_location
                FROM price_records pr
                JOIN products p ON pr.product_id = p.product_id
                JOIN markets m ON pr.market_id = m.market_id
                WHERE pr.recorded_date >= ? AND pr.recorded_date <= ?
                ORDER BY pr.product_id ASC, pr.market_id ASC, pr.recorded_date ASC, pr.record_id ASC
                """;

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, startDate.trim());
            pstmt.setString(2, endDate.trim());

            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    PriceRecord rec = mapJoinedRecord(rs);
                    String key = rec.getProductId() + "_" + rec.getMarketId();
                    grouped.computeIfAbsent(key, k -> new ArrayList<>()).add(rec);
                }
            }
        }

        List<PriceChangeRow> changes = new ArrayList<>();
        for (List<PriceRecord> history : grouped.values()) {
            if (history.size() >= 2) {
                PriceRecord first = history.get(0);
                PriceRecord last = history.get(history.size() - 1);
                changes.add(new PriceChangeRow(
                        first.getProductName(),
                        first.getProductUnit(),
                        first.getMarketName(),
                        first.getPrice(),
                        first.getRecordedDate(),
                        last.getPrice(),
                        last.getRecordedDate()
                ));
            }
        }

        changes.sort((a, b) -> Double.compare(Math.abs(b.getDifference()), Math.abs(a.getDifference())));
        return changes;
    }

    private PriceRecord mapJoinedRecord(ResultSet rs) throws SQLException {
        PriceRecord record = new PriceRecord(
                rs.getInt("record_id"),
                rs.getInt("product_id"),
                rs.getInt("market_id"),
                rs.getDouble("price"),
                rs.getString("recorded_date")
        );
        record.setProductName(rs.getString("product_name"));
        record.setProductUnit(rs.getString("product_unit"));
        record.setMarketName(rs.getString("market_name"));
        record.setMarketLocation(rs.getString("market_location"));
        return record;
    }
}
