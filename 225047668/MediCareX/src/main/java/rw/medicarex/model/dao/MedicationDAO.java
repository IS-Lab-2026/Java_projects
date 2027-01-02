package rw.medicarex.model.dao;
import rw.medicarex.model.entity.Medication;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import rw.medicarex.DbConnection;

public class MedicationDAO {
    public void add(Medication m) throws SQLException {
        String sql = "INSERT INTO medications "
            + "(patient_id, medication_name, instructions, quantity_per_dose, compartment_number, stock_quantity, refill_threshold) "
            + "VALUES (?, ?, ?, ?, ?, ?, ?)";
        try (Connection c = DbConnection.getConnection();
             PreparedStatement p = c.prepareStatement(sql)) {
            p.setInt(1, m.getPatientId());
            p.setString(2, m.getName());
            p.setString(3, m.getInstructions());
            p.setInt(4, m.getQuantityPerDose());
            p.setInt(5, m.getCompartmentNumber());
            p.setInt(6, m.getStockQuantity());
            p.setInt(7, m.getRefillThreshold());
            p.executeUpdate();
        }
    }

    public List<Medication> findAll() throws SQLException {
        List<Medication> result = new ArrayList<>();
        String sql = "SELECT * FROM medications ORDER BY medication_name";
        try (Connection c = DbConnection.getConnection();
             PreparedStatement p = c.prepareStatement(sql);
             ResultSet r = p.executeQuery()) {
            while (r.next()) {
                Medication m = new Medication(
                    r.getInt("patient_id"), r.getString("medication_name"),
                    r.getString("instructions"), r.getInt("quantity_per_dose"),
                    r.getInt("compartment_number"), r.getInt("stock_quantity"),
                    r.getInt("refill_threshold"));
                m.setId(r.getInt("medication_id"));
                result.add(m);
            }
        }
        return result;
    }

    public void updateStock(int medicationId, int newQuantity)
            throws SQLException {
        String sql = "UPDATE medications SET stock_quantity = ? "
                + "WHERE medication_id = ?";
        try (Connection c = DbConnection.getConnection();
             PreparedStatement p = c.prepareStatement(sql)) {
            p.setInt(1, newQuantity);
            p.setInt(2, medicationId);
            if (p.executeUpdate() == 0) {
                throw new SQLException("Medication record was not found.");
            }
        }
    }
}
