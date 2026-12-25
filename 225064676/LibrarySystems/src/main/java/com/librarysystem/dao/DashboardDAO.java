
package com.librarysystem.dao;

import com.librarysystem.database.DBconnection;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class DashboardDAO {

    public int[] getDashboardStats() {

        int[] stats = new int[5];

        String sql =
            "SELECT " +
            "(SELECT COUNT(*) FROM books WHERE record_status = 'Active'), " +
            "(SELECT COUNT(*) FROM books WHERE record_status = 'Active' AND status = 'Available'), " +
            "(SELECT COUNT(*) FROM students WHERE status = 'Active'), " +
            "(SELECT COUNT(*) FROM books WHERE record_status = 'Active' AND status = 'Borrowed'), " +
            "(SELECT COUNT(*) FROM borrowings WHERE status = 'Borrowed' AND return_date < CURDATE())";

        try (Connection con = DBconnection.getConnection();
             PreparedStatement pst = con.prepareStatement(sql);
             ResultSet rs = pst.executeQuery()) {

            if (rs.next()) {
                stats[0] = rs.getInt(1);
                stats[1] = rs.getInt(2);
                stats[2] = rs.getInt(3);
                stats[3] = rs.getInt(4);
                stats[4] = rs.getInt(5);
            }

        } catch (SQLException e) {
            System.out.println("Dashboard statistics error: " + e.getMessage());
        }

        return stats;
    }
}
