package com.kigalimarket.dao;

import com.kigalimarket.model.Product;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class ProductDAO {

    public boolean addProduct(Product product) throws SQLException {
        String sql = "INSERT INTO products (name, category, unit) VALUES (?, ?, ?)";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, product.getName().trim());
            pstmt.setString(2, product.getCategory().trim());
            pstmt.setString(3, product.getUnit().trim());

            return pstmt.executeUpdate() > 0;
        }
    }

    public List<Product> getAllProducts() throws SQLException {
        List<Product> products = new ArrayList<>();
        String sql = "SELECT product_id, name, category, unit FROM products ORDER BY name ASC";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql);
             ResultSet rs = pstmt.executeQuery()) {

            while (rs.next()) {
                products.add(mapResultSetToProduct(rs));
            }
        }
        return products;
    }

    public Product getProductById(int productId) throws SQLException {
        String sql = "SELECT product_id, name, category, unit FROM products WHERE product_id = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, productId);

            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    return mapResultSetToProduct(rs);
                }
            }
        }
        return null;
    }

    public List<Product> searchProducts(String keyword, String category) throws SQLException {
        List<Product> products = new ArrayList<>();
        boolean filterByCategory = category != null && !category.isBlank() && !"All".equalsIgnoreCase(category);
        String pattern = "%" + (keyword == null ? "" : keyword.trim()) + "%";

        String sql;
        if (filterByCategory) {
            sql = """
                    SELECT product_id, name, category, unit
                    FROM products
                    WHERE (LOWER(name) LIKE LOWER(?) OR LOWER(category) LIKE LOWER(?))
                      AND LOWER(category) = LOWER(?)
                    ORDER BY name ASC
                    """;
        } else {
            sql = """
                    SELECT product_id, name, category, unit
                    FROM products
                    WHERE LOWER(name) LIKE LOWER(?) OR LOWER(category) LIKE LOWER(?)
                    ORDER BY name ASC
                    """;
        }

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, pattern);
            pstmt.setString(2, pattern);
            if (filterByCategory) {
                pstmt.setString(3, category.trim());
            }

            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    products.add(mapResultSetToProduct(rs));
                }
            }
        }
        return products;
    }

    public List<String> getDistinctCategories() throws SQLException {
        List<String> categories = new ArrayList<>();
        String sql = "SELECT DISTINCT category FROM products ORDER BY category ASC";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql);
             ResultSet rs = pstmt.executeQuery()) {

            while (rs.next()) {
                categories.add(rs.getString("category"));
            }
        }
        return categories;
    }

    public boolean updateProduct(Product product) throws SQLException {
        String sql = "UPDATE products SET name = ?, category = ?, unit = ? WHERE product_id = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, product.getName().trim());
            pstmt.setString(2, product.getCategory().trim());
            pstmt.setString(3, product.getUnit().trim());
            pstmt.setInt(4, product.getProductId());

            return pstmt.executeUpdate() > 0;
        }
    }

    public boolean deleteProduct(int productId) throws SQLException {
        String sql = "DELETE FROM products WHERE product_id = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, productId);
            return pstmt.executeUpdate() > 0;
        }
    }

    private Product mapResultSetToProduct(ResultSet rs) throws SQLException {
        return new Product(
                rs.getInt("product_id"),
                rs.getString("name"),
                rs.getString("category"),
                rs.getString("unit")
        );
    }
}