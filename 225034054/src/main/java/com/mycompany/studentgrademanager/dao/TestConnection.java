package com.mycompany.studentgrademanager.dao;

import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.Statement;

public class TestConnection {
    public static void main(String[] args) {
        System.out.println("Testing connection to TiDB Cloud...");
        try (Connection conn = DBConnection.getConnection()) {
            System.out.println("SUCCESS! Connected to the cloud database.");

            // Only works after the tables exist (next step)
            try (Statement st = conn.createStatement();
                 ResultSet rs = st.executeQuery("SELECT COUNT(*) FROM users")) {
                rs.next();
                System.out.println("Users in database: " + rs.getInt(1));
            } catch (Exception e) {
                System.out.println("Tables not created yet: " + e.getMessage());
            }
        } catch (Exception e) {
            System.out.println("FAILED to connect.");
            e.printStackTrace();
        }
    }
}