package com.mycompany.corpstock;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

public class InventoryStore {
    private static final InventoryStore INSTANCE = new InventoryStore();
    public static final String DEFAULT_STAFF_PASSWORD = "1234";

    private InventoryStore() {
    }

    public static InventoryStore getInstance() {
        return INSTANCE;
    }

    public FirmAccount registerFirm(String companyName, String businessType, String email, String password) {
        if (companyName == null || companyName.trim().isEmpty()
                || email == null || email.trim().isEmpty()
                || password == null || password.trim().isEmpty()) {
            return null;
        }

        try (Connection conn = DatabaseConnection.getConnection()) {
            String checkSql = "SELECT firm_id FROM firms WHERE LOWER(email) = LOWER(?)";
            try (PreparedStatement checkStmt = conn.prepareStatement(checkSql)) {
                checkStmt.setString(1, email.trim());
                try (ResultSet rs = checkStmt.executeQuery()) {
                    if (rs.next()) {
                        return null;
                    }
                }
            }

            String newFirmId = "FIRM-" + (System.currentTimeMillis() % 100000);
            String insertSql = "INSERT INTO firms (firm_id, company_name, business_type, email, password, contacts, address) VALUES (?, ?, ?, ?, ?, '', '')";
            try (PreparedStatement insertStmt = conn.prepareStatement(insertSql)) {
                insertStmt.setString(1, newFirmId);
                insertStmt.setString(2, companyName.trim());
                insertStmt.setString(3, businessType == null ? "General" : businessType.trim());
                insertStmt.setString(4, email.trim());
                insertStmt.setString(5, password);
                insertStmt.executeUpdate();
            }

            String insertStaffSql = "INSERT INTO staff (firm_id, full_name, email, role, status, password, must_change_password) VALUES (?, ?, ?, 'Admin', 'Active', ?, 0)";
            try (PreparedStatement staffStmt = conn.prepareStatement(insertStaffSql)) {
                staffStmt.setString(1, newFirmId);
                staffStmt.setString(2, companyName.trim() + " Admin");
                staffStmt.setString(3, email.trim());
                staffStmt.setString(4, password);
                staffStmt.executeUpdate();
            }

            return new FirmAccount(newFirmId, companyName.trim(),
                    businessType == null ? "General" : businessType.trim(), email.trim(), password);
        } catch (SQLException ex) {
             
            return null;
        }
    }

    public FirmAccount authenticate(String email, String password) {
        if (email == null || password == null) {
            return null;
        }
        String cleanEmail = email.trim();

        String firmSql = "SELECT firm_id, company_name, business_type, email, password FROM firms WHERE LOWER(email) = LOWER(?) AND password = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(firmSql)) {
            stmt.setString(1, cleanEmail);
            stmt.setString(2, password);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return new FirmAccount(
                            rs.getString("firm_id"),
                            rs.getString("company_name"),
                            "Admin",
                            rs.getString("email"),
                            rs.getString("password")
                    );
                }
            }
        } catch (SQLException ex) {
             
        }

        String staffSql = "SELECT s.firm_id, s.email, s.password, s.role, f.company_name, f.business_type "
                + "FROM staff s JOIN firms f ON s.firm_id = f.firm_id "
                + "WHERE LOWER(s.email) = LOWER(?) AND s.password = ? AND LOWER(s.status) = 'active'";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(staffSql)) {
            stmt.setString(1, cleanEmail);
            stmt.setString(2, password);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return new FirmAccount(
                            rs.getString("firm_id"),
                            rs.getString("company_name"),
                            rs.getString("role"),
                            rs.getString("email"),
                            rs.getString("password")
                    );
                }
            }
        } catch (SQLException ex) {
             
        }

        return null;
    }
    

    public boolean staffRequiresPasswordChange(String email, String password) {
        if (email == null || password == null) {
            return false;
        }
        String sql = "SELECT must_change_password FROM staff WHERE LOWER(email) = LOWER(?) AND password = ? AND LOWER(status) = 'active'";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, email.trim());
            stmt.setString(2, password);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt("must_change_password") == 1;
                }
            }
        } catch (SQLException ex) {
             
        }
        return false;
    }

    public boolean updateStaffPassword(String email, String newPassword) {
        if (email == null || email.trim().isEmpty() || newPassword == null || newPassword.trim().isEmpty()) {
            return false;
        }
        String sql = "UPDATE staff SET password = ?, must_change_password = 0 WHERE LOWER(email) = LOWER(?) AND LOWER(status) = 'active'";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, newPassword);
            stmt.setString(2, email.trim());
            return stmt.executeUpdate() > 0;
        } catch (SQLException ex) {
             
            return false;
        }
    }

    public String getCompanyName(String firmId) {
        if (firmId == null || firmId.trim().isEmpty()) {
            return "Company";
        }
        String sql = "SELECT company_name FROM firms WHERE firm_id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, firmId.trim());
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getString("company_name");
                }
            }
        } catch (SQLException ex) {
             
        }
        return "Company";
    }

    public String[] getFirmDetails(String firmId) {
        String[] details = new String[]{firmId, "Company", "", ""};
        String sql = "SELECT firm_id, company_name, COALESCE(contacts, '') AS contacts, COALESCE(address, '') AS address FROM firms WHERE firm_id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, firmId);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    details[0] = rs.getString("firm_id");
                    details[1] = rs.getString("company_name");
                    details[2] = rs.getString("contacts");
                    details[3] = rs.getString("address");
                }
            }
        } catch (SQLException ex) {
        }
        return details;
    }

    public boolean updateFirmDetails(String firmId, String companyName, String contacts, String address) {
        String sql = "UPDATE firms SET company_name = ?, contacts = ?, address = ? WHERE firm_id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, companyName.trim());
            stmt.setString(2, contacts.trim());
            stmt.setString(3, address.trim());
            stmt.setString(4, firmId);
            return stmt.executeUpdate() > 0;
        } catch (SQLException ex) {
            return false;
        }
    }

    public List<StaffMember> getStaffMembers(String firmId) {
        List<StaffMember> list = new ArrayList<>();
        String sql = "SELECT id, firm_id, full_name, email, role, status, password, must_change_password FROM staff WHERE firm_id = ? ORDER BY id ASC";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, firmId);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    list.add(new StaffMember(
                            rs.getInt("id"),
                            rs.getString("firm_id"),
                            rs.getString("full_name"),
                            rs.getString("email"),
                            rs.getString("role"),
                            rs.getString("status"),
                            rs.getString("password"),
                            rs.getInt("must_change_password") == 1
                    ));
                }
            }
        } catch (SQLException ex) {
             
        }
        return list;
    }

    public boolean addStaffMember(String firmId, String fullName, String email, String role, String status) {
        return addStaffMember(firmId, fullName, email, role, status, DEFAULT_STAFF_PASSWORD, true);
    }

    public boolean addStaffMember(String firmId, String fullName, String email, String role, String status, String password) {
        return addStaffMember(firmId, fullName, email, role, status, password, true);
    }

    public boolean addStaffMember(String firmId, String fullName, String email, String role, String status, String password, boolean mustChangePassword) {
        if (firmId == null || fullName == null || fullName.trim().isEmpty()
                || email == null || email.trim().isEmpty()) {
            return false;
        }

        String cleanEmail = email.trim();
        String effectivePassword = (password == null || password.trim().isEmpty())
                ? DEFAULT_STAFF_PASSWORD
                : password;

        try (Connection conn = DatabaseConnection.getConnection()) {
            String checkFirmSql = "SELECT 1 FROM firms WHERE LOWER(email) = LOWER(?)";
            try (PreparedStatement checkFirmStmt = conn.prepareStatement(checkFirmSql)) {
                checkFirmStmt.setString(1, cleanEmail);
                try (ResultSet rs = checkFirmStmt.executeQuery()) {
                    if (rs.next()) {
                        return false;
                    }
                }
            }

            String checkStaffSql = "SELECT 1 FROM staff WHERE LOWER(email) = LOWER(?)";
            try (PreparedStatement checkStaffStmt = conn.prepareStatement(checkStaffSql)) {
                checkStaffStmt.setString(1, cleanEmail);
                try (ResultSet rs = checkStaffStmt.executeQuery()) {
                    if (rs.next()) {
                        return false;
                    }
                }
            }

            String sql = "INSERT INTO staff (firm_id, full_name, email, role, status, password, must_change_password) VALUES (?, ?, ?, ?, ?, ?, ?)";
            try (PreparedStatement stmt = conn.prepareStatement(sql)) {
                stmt.setString(1, firmId);
                stmt.setString(2, fullName.trim());
                stmt.setString(3, cleanEmail);
                stmt.setString(4, role == null || role.trim().isEmpty() ? "Staff" : role.trim());
                stmt.setString(5, status == null || status.trim().isEmpty() ? "Active" : status.trim());
                stmt.setString(6, effectivePassword);
                stmt.setInt(7, mustChangePassword ? 1 : 0);
                return stmt.executeUpdate() > 0;
            }
        } catch (SQLException ex) {
             
            return false;
        }
    }

    public boolean addProduct(Product product) {
        if (product.getSku() == null || product.getSku().trim().isEmpty()) {
            return false;
        }

        String insertProduct = "INSERT INTO products (firm_id, sku, name, category, unit_price, quantity, reorder_limit) VALUES (?, ?, ?, ?, ?, ?, ?)";
        String insertMove = "INSERT INTO stock_movements (firm_id, sku, product_name, move_type, qty_change, created_at) VALUES (?, ?, ?, ?, ?, ?)";

        try (Connection conn = DatabaseConnection.getConnection()) {
            conn.setAutoCommit(false);
            try {
                try (PreparedStatement pStmt = conn.prepareStatement(insertProduct)) {
                    pStmt.setString(1, product.getFirmId());
                    pStmt.setString(2, product.getSku().trim());
                    pStmt.setString(3, product.getName().trim());
                    pStmt.setString(4, product.getCategory().trim());
                    pStmt.setDouble(5, product.getUnitPrice());
                    pStmt.setInt(6, product.getQuantity());
                    pStmt.setInt(7, product.getReorderLimit());
                    pStmt.executeUpdate();
                }

                String now = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm"));
                try (PreparedStatement mStmt = conn.prepareStatement(insertMove)) {
                    mStmt.setString(1, product.getFirmId());
                    mStmt.setString(2, product.getSku().trim());
                    mStmt.setString(3, product.getName().trim());
                    mStmt.setString(4, "IN");
                    mStmt.setInt(5, product.getQuantity());
                    mStmt.setString(6, now);
                    mStmt.executeUpdate();
                }

                conn.commit();
                return true;
            } catch (SQLException ex) {
                conn.rollback();
                return false;
            } finally {
                conn.setAutoCommit(true);
            }
        } catch (SQLException ex) {
             
            return false;
        }
    }

    public List<Product> filterProducts(String firmId, String searchText, String selectedCategory) {
        List<Product> list = new ArrayList<>();
        StringBuilder sql = new StringBuilder(
                "SELECT firm_id, sku, name, category, unit_price, quantity, reorder_limit FROM products WHERE firm_id = ?"
        );
        List<Object> params = new ArrayList<>();
        params.add(firmId);

        if (selectedCategory != null && !selectedCategory.equalsIgnoreCase("All") && !selectedCategory.equalsIgnoreCase("Item 1")) {
            sql.append(" AND LOWER(category) = LOWER(?)");
            params.add(selectedCategory.trim());
        }

        if (searchText != null && !searchText.trim().isEmpty()) {
            String like = "%" + searchText.trim().toLowerCase() + "%";
            sql.append(" AND (LOWER(sku) LIKE ? OR LOWER(name) LIKE ? OR LOWER(category) LIKE ?)");
            params.add(like);
            params.add(like);
            params.add(like);
        }

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql.toString())) {
            for (int i = 0; i < params.size(); i++) {
                stmt.setObject(i + 1, params.get(i));
            }
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    list.add(new Product(
                            rs.getString("firm_id"),
                            rs.getString("sku"),
                            rs.getString("name"),
                            rs.getString("category"),
                            rs.getDouble("unit_price"),
                            rs.getInt("quantity"),
                            rs.getInt("reorder_limit")
                    ));
                }
            }
        } catch (SQLException ex) {
             
        }
        return list;
    }

    public int getTotalProducts(String firmId) {
        String sql = "SELECT COALESCE(SUM(quantity), 0) AS total FROM products WHERE firm_id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, firmId);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt("total");
                }
            }
        } catch (SQLException ex) {
             
        }
        return 0;
    }

    public double getTotalStockValue(String firmId) {
        String sql = "SELECT COALESCE(SUM(unit_price * quantity), 0) AS val FROM products WHERE firm_id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, firmId);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getDouble("val");
                }
            }
        } catch (SQLException ex) {
             
        }
        return 0.0;
    }

    public long getLowStockCount(String firmId) {
        String sql = "SELECT COUNT(*) AS cnt FROM products WHERE firm_id = ? AND quantity <= reorder_limit";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, firmId);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getLong("cnt");
                }
            }
        } catch (SQLException ex) {
             
        }
        return 0L;
    }

    public List<StockMovement> getRecentMovements(String firmId) {
        List<StockMovement> list = new ArrayList<>();
        String sql = "SELECT firm_id, sku, product_name, move_type, qty_change, created_at FROM stock_movements WHERE firm_id = ? ORDER BY id DESC LIMIT 10";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, firmId);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    list.add(new StockMovement(
                            rs.getString("firm_id"),
                            rs.getString("sku"),
                            rs.getString("product_name"),
                            rs.getString("move_type"),
                            rs.getInt("qty_change")
                    ));
                }
            }
        } catch (SQLException ex) {
             
        }
        return list;
    }
    
    public boolean recordStockMovement(String firmId, String sku, String movementType, int qty, String paymentMethod, String customer) {
    if (firmId == null || sku == null || sku.trim().isEmpty() || movementType == null || qty <= 0) {
        return false;
    }

    String type = movementType.trim().toUpperCase();
    if (!"IN".equals(type) && !"OUT".equals(type)) {
        return false;
    }

    String selectSql = "SELECT name, quantity FROM products WHERE firm_id = ? AND sku = ?";
    String updateSql = "UPDATE products SET quantity = ? WHERE firm_id = ? AND sku = ?";
    String insertMovementSql = "INSERT INTO stock_movements (firm_id, sku, product_name, move_type, qty_change, created_at) VALUES (?, ?, ?, ?, ?, ?)";

    try (Connection conn = DatabaseConnection.getConnection()) {
        conn.setAutoCommit(false);
        try {
            String productName;
            int currentQty;

            try (PreparedStatement ps = conn.prepareStatement(selectSql)) {
                ps.setString(1, firmId);
                ps.setString(2, sku.trim());
                try (ResultSet rs = ps.executeQuery()) {
                    if (!rs.next()) {
                        conn.rollback();
                        return false;
                    }
                    productName = rs.getString("name");
                    currentQty = rs.getInt("quantity");
                }
            }

            int newQty = "IN".equals(type) ? currentQty + qty : currentQty - qty;
            if (newQty < 0) {
                conn.rollback();
                return false;
            }

            try (PreparedStatement ps = conn.prepareStatement(updateSql)) {
                ps.setInt(1, newQty);
                ps.setString(2, firmId);
                ps.setString(3, sku.trim());
                ps.executeUpdate();
            }

            int signedChange = "IN".equals(type) ? qty : -qty;
            String now = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm"));

            try (PreparedStatement ps = conn.prepareStatement(insertMovementSql)) {
                ps.setString(1, firmId);
                ps.setString(2, sku.trim());
                ps.setString(3, productName);
                ps.setString(4, type);
                ps.setInt(5, signedChange);
                ps.setString(6, now);
                ps.executeUpdate();
            }

            conn.commit();
            return true;
        } catch (SQLException ex) {
            conn.rollback();
             
            return false;
        } finally {
            conn.setAutoCommit(true);
        }
    } catch (SQLException ex) {
         
        return false;
    }
}
}