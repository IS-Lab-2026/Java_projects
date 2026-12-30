
package com.profitline.config;

import java.sql.*;
import java.io.InputStream;
import java.util.Properties;

public class Database {

    private static String url;
    private static String username;
    private static String password;

    static {
        try {
            Properties p = new Properties();

            try (InputStream in = Database.class
                    .getClassLoader()
                    .getResourceAsStream("db.properties")) {

                if (in == null)
                    throw new RuntimeException("db.properties not found");

                p.load(in);
            }

            url = p.getProperty("db.url");
            username = p.getProperty("db.username");
            password = p.getProperty("db.password");

        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(url, username, password);
    }

    public static void initialize() throws SQLException {

        try (Connection c = getConnection();
             Statement s = c.createStatement()) {

            s.execute("""
                CREATE TABLE IF NOT EXISTS users (
                    id SERIAL PRIMARY KEY,
                    full_name VARCHAR(120) NOT NULL,
                    username VARCHAR(60) UNIQUE NOT NULL,
                    password_hash VARCHAR(100) NOT NULL,
                    role VARCHAR(20) NOT NULL
                        CHECK(role IN ('OWNER','MANAGER','CASHIER')),
                    active BOOLEAN DEFAULT TRUE,
                    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
                )
            """);

            s.execute("""
                CREATE TABLE IF NOT EXISTS products (
                    id SERIAL PRIMARY KEY,
                    name VARCHAR(120) NOT NULL,
                    sku VARCHAR(60) UNIQUE NOT NULL,
                    cost_price NUMERIC(14,2) NOT NULL CHECK(cost_price >= 0),
                    selling_price NUMERIC(14,2) NOT NULL CHECK(selling_price >= 0),
                    quantity INTEGER NOT NULL DEFAULT 0 CHECK(quantity >= 0),
                    reorder_level INTEGER NOT NULL DEFAULT 5
                        CHECK(reorder_level >= 0),
                    active BOOLEAN DEFAULT TRUE
                )
            """);

            s.execute("""
                CREATE TABLE IF NOT EXISTS transactions (
                    id SERIAL PRIMARY KEY,
                    type VARCHAR(20) NOT NULL
                        CHECK(type IN ('SALE','PURCHASE','EXPENSE')),
                    product_id INTEGER REFERENCES products(id),
                    quantity INTEGER DEFAULT 0,
                    unit_price NUMERIC(14,2) NOT NULL,
                    amount NUMERIC(14,2) NOT NULL,
                    cost_price_at_sale NUMERIC(14,2),
                    description TEXT,
                    user_id INTEGER REFERENCES users(id),
                    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
                )
            """);

            s.execute("""
                CREATE TABLE IF NOT EXISTS audit_logs (
                    id SERIAL PRIMARY KEY,
                    user_id INTEGER REFERENCES users(id),
                    action VARCHAR(100) NOT NULL,
                    details TEXT,
                    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
                )
            """);

            s.execute("""
                CREATE INDEX IF NOT EXISTS idx_transactions_date
                ON transactions(created_at)
            """);

            s.execute("""
                CREATE INDEX IF NOT EXISTS idx_transactions_type
                ON transactions(type)
            """);

            s.execute("""
                CREATE INDEX IF NOT EXISTS idx_transactions_user
                ON transactions(user_id)
            """);
        }
    }
}
