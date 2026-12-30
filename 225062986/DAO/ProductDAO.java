
package com.profitline.dao;

import com.profitline.config.Database;
import com.profitline.model.Product;

import java.sql.*;
import java.util.*;
import java.math.BigDecimal;

public class ProductDAO {

    public List<Product> findAll() throws SQLException {

        List<Product> products = new ArrayList<>();

        String sql = """
            SELECT * FROM products WHERE active=TRUE ORDER BY name
        """;

        try (Connection c = Database.getConnection();
             PreparedStatement p = c.prepareStatement(sql);
             ResultSet r = p.executeQuery()) {

            while (r.next()) {
                products.add(map(r));
            }
        }
        return products;
    }

    private Product map(ResultSet r) throws SQLException {
        return new Product(
                r.getInt("id"),
                r.getString("name"),
                r.getString("sku"),
                r.getBigDecimal("cost_price"),
                r.getBigDecimal("selling_price"),
                r.getInt("quantity"),
                r.getInt("reorder_level")
        );
    }

    public void save(Product p) throws SQLException {

        if (p.getId() == 0) {
            String sql = """
                INSERT INTO products
                (name,sku,cost_price,selling_price,quantity,reorder_level)
                VALUES(?,?,?,?,?,?)
            """;

            try (Connection c = Database.getConnection();
                 PreparedStatement s = c.prepareStatement(sql)) {

                setValues(s, p);
                s.executeUpdate();
            }
        } else {
            String sql = """
                UPDATE products SET name=?,sku=?,cost_price=?,
                selling_price=?,quantity=?,reorder_level=?
                WHERE id=?
            """;

            try (Connection c = Database.getConnection();
                 PreparedStatement s = c.prepareStatement(sql)) {

                setValues(s, p);
                s.setInt(7, p.getId());
                s.executeUpdate();
            }
        }
    }

    private void setValues(PreparedStatement s, Product p)
            throws SQLException {

        s.setString(1, p.getName());
        s.setString(2, p.getSku());
        s.setBigDecimal(3, p.getCostPrice());
        s.setBigDecimal(4, p.getSellingPrice());
        s.setInt(5, p.getQuantity());
        s.setInt(6, p.getReorderLevel());
    }

    public void archive(int id) throws SQLException {

        try (Connection c = Database.getConnection();
             PreparedStatement s = c.prepareStatement(
                     "UPDATE products SET active=FALSE WHERE id=?")) {

            s.setInt(1, id);
            s.executeUpdate();
        }
    }
}
