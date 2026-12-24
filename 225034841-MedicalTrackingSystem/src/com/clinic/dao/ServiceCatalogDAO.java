package com.clinic.dao;

import com.clinic.db.DBConnection;
import com.clinic.model.ServiceItem;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ServiceCatalogDAO {

    public List<ServiceItem> getAllServices() {
        List<ServiceItem> list = new ArrayList<>();
        String sql = "SELECT service_id, service_name, category, unit_price "
                   + "FROM service_catalog "
                   + "ORDER BY category, service_name";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(new ServiceItem(
                    rs.getInt("service_id"),
                    rs.getString("service_name"),
                    rs.getString("category"),
                    rs.getDouble("unit_price")
                ));
            }
        } catch (SQLException e) {
            System.err.println("Error loading service catalog: " + e.getMessage());
        }
        return list;
    }

    public boolean addService(ServiceItem item) {
        String sql = "INSERT INTO service_catalog (service_name, category, unit_price) VALUES (?, ?, ?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, item.getServiceName());
            ps.setString(2, item.getCategory());
            ps.setDouble(3, Math.max(0.0, item.getUnitPrice()));
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Error adding service item: " + e.getMessage());
            return false;
        }
    }

    public boolean updateService(int serviceId, String serviceName, String category, double unitPrice) {
        String sql = "UPDATE service_catalog SET service_name = ?, category = ?, unit_price = ? WHERE service_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, serviceName);
            ps.setString(2, category);
            ps.setDouble(3, Math.max(0.0, unitPrice));
            ps.setInt(4, serviceId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Error updating service item: " + e.getMessage());
            return false;
        }
    }

    public boolean deleteService(int serviceId) {
        String sql = "DELETE FROM service_catalog WHERE service_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, serviceId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Error deleting service item: " + e.getMessage());
            return false;
        }
    }
}