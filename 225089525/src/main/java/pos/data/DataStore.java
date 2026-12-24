package pos.data;

import pos.model.Product;
import pos.model.Sale;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

/** Saves and loads products and sales in a SQLite3 database in the "data" folder. */
public class DataStore {
    private static final Path DIR = Paths.get("data");
    private static final Path DB_FILE = DIR.resolve("pos.db");
    private static final String JDBC_URL = "jdbc:sqlite:" + DB_FILE.toString().replace('\\', '/');

    private static final String CREATE_PRODUCTS_TABLE =
            "CREATE TABLE IF NOT EXISTS products ("
                    + "id INTEGER PRIMARY KEY AUTOINCREMENT, "
                    + "name TEXT NOT NULL UNIQUE COLLATE NOCASE, "
                    + "price INTEGER NOT NULL, "
                    + "stock INTEGER NOT NULL, "
                    + "units_sold INTEGER NOT NULL"
                    + ")";

    private static final String CREATE_SALES_TABLE =
            "CREATE TABLE IF NOT EXISTS sales ("
                    + "id INTEGER PRIMARY KEY AUTOINCREMENT, "
                    + "time TEXT NOT NULL, "
                    + "product_name TEXT NOT NULL, "
                    + "quantity INTEGER NOT NULL, "
                    + "total INTEGER NOT NULL"
                    + ")";

    private static Connection connect() throws SQLException, IOException {
        Files.createDirectories(DIR);
        Connection conn = DriverManager.getConnection(JDBC_URL);
        initDatabase(conn);
        return conn;
    }

    private static void initDatabase(Connection conn) throws SQLException {
        try (Statement stmt = conn.createStatement()) {
            stmt.execute(CREATE_PRODUCTS_TABLE);
            stmt.execute(CREATE_SALES_TABLE);
        }
    }

    private static List<Product> starterProducts() {
        List<Product> list = new ArrayList<>();
        list.add(new Product("Bread", 1000, 50, 0));
        list.add(new Product("Milk", 800, 40, 0));
        list.add(new Product("Sugar", 1500, 30, 0));
        list.add(new Product("Rice", 1200, 60, 0));
        list.add(new Product("Soap", 500, 25, 0));
        list.add(new Product("Gas", 15000, 20, 0));
        return list;
    }

    private static void insertProducts(Connection conn, List<Product> products) throws SQLException {
        String sql = "INSERT INTO products (name, price, stock, units_sold) VALUES (?, ?, ?, ?)";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            for (Product p : products) {
                ps.setString(1, p.getName());
                ps.setInt(2, p.getPrice());
                ps.setInt(3, p.getStock());
                ps.setInt(4, p.getUnitsSold());
                ps.addBatch();
            }
            ps.executeBatch();
        }
    }

    private static void insertSales(Connection conn, List<Sale> sales) throws SQLException {
        String sql = "INSERT INTO sales (time, product_name, quantity, total) VALUES (?, ?, ?, ?)";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            for (Sale s : sales) {
                ps.setString(1, s.getTime());
                ps.setString(2, s.getProductName());
                ps.setInt(3, s.getQuantity());
                ps.setInt(4, s.getTotal());
                ps.addBatch();
            }
            ps.executeBatch();
        }
    }

    /** Loads products from SQLite, or seeds the six starter products on first run. */
    public static List<Product> loadProducts() {
        List<Product> list = new ArrayList<>();
        try (Connection conn = connect()) {
            try (Statement stmt = conn.createStatement();
                 ResultSet rs = stmt.executeQuery(
                         "SELECT name, price, stock, units_sold FROM products ORDER BY id")) {
                while (rs.next()) {
                    list.add(new Product(
                            rs.getString("name"),
                            rs.getInt("price"),
                            rs.getInt("stock"),
                            rs.getInt("units_sold")
                    ));
                }
            }
            if (list.isEmpty()) {
                list = starterProducts();
                boolean prevAutoCommit = conn.getAutoCommit();
                conn.setAutoCommit(false);
                try {
                    insertProducts(conn, list);
                    conn.commit();
                } catch (SQLException e) {
                    conn.rollback();
                    throw e;
                } finally {
                    conn.setAutoCommit(prevAutoCommit);
                }
            }
        } catch (SQLException | IOException e) {
            System.err.println("Could not read products: " + e.getMessage());
            if (list.isEmpty()) {
                list = starterProducts();
            }
        }
        return list;
    }

    /** Loads all sales entries from SQLite in recorded order. */
    public static List<Sale> loadSales() {
        List<Sale> list = new ArrayList<>();
        try (Connection conn = connect();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(
                     "SELECT time, product_name, quantity, total FROM sales ORDER BY id")) {
            while (rs.next()) {
                list.add(new Sale(
                        rs.getString("time"),
                        rs.getString("product_name"),
                        rs.getInt("quantity"),
                        rs.getInt("total")
                ));
            }
        } catch (SQLException | IOException e) {
            System.err.println("Could not read sales: " + e.getMessage());
        }
        return list;
    }

    /** Replaces the stored products and sales atomically in a single transaction. */
    public static void save(List<Product> products, List<Sale> sales) {
        try (Connection conn = connect()) {
            conn.setAutoCommit(false);
            try (Statement stmt = conn.createStatement()) {
                stmt.executeUpdate("DELETE FROM products");
                stmt.executeUpdate("DELETE FROM sales");
                insertProducts(conn, products);
                insertSales(conn, sales);
                conn.commit();
            } catch (SQLException e) {
                try {
                    conn.rollback();
                } catch (SQLException rollbackEx) {
                    e.addSuppressed(rollbackEx);
                }
                throw e;
            } finally {
                conn.setAutoCommit(true);
            }
        } catch (SQLException | IOException e) {
            System.err.println("Could not save data: " + e.getMessage());
        }
    }
}
