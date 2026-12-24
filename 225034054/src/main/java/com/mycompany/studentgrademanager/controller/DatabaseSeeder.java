package com.mycompany.studentgrademanager.controller;

import com.mycompany.studentgrademanager.dao.DBConnection;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Statement;

public class DatabaseSeeder {
    public static void main(String[] args) {
        System.out.println("--- STARTING DATABASE SEEDER ---");
        
        String[] usernames = {"admin", "lec_mugisha", "lec_uwase", "lec_habimana", "lec_keza", 
                              "225034001", "225034002", "225034003", "225034004", "225034005"};
        String[] roles = {"ADMIN", "LECTURER", "LECTURER", "LECTURER", "LECTURER", 
                          "STUDENT", "STUDENT", "STUDENT", "STUDENT", "STUDENT"};
        String[] passwords = {"admin123", "lec123", "lec123", "lec123", "lec123", 
                              "stud123", "stud123", "stud123", "stud123", "stud123"};

        try (Connection conn = DBConnection.getConnection()) {
            
            // 0. Clean up
            System.out.println("Wiping old data...");
            try (Statement stmt = conn.createStatement()) {
                stmt.executeUpdate("DELETE FROM audit_log");
                stmt.executeUpdate("DELETE FROM marks");
                stmt.executeUpdate("DELETE FROM enrollments");
                stmt.executeUpdate("DELETE FROM modules");
                stmt.executeUpdate("DELETE FROM students");
                stmt.executeUpdate("DELETE FROM lecturers");
                stmt.executeUpdate("DELETE FROM users");
            }

            // 1. Users
            for (int i = 0; i < usernames.length; i++) {
                String hash = PasswordUtil.hashPassword(passwords[i]);
                String sql = "INSERT INTO users (username, password_hash, role) VALUES (?, ?, ?)";
                try (PreparedStatement stmt = conn.prepareStatement(sql)) {
                    stmt.setString(1, usernames[i]); stmt.setString(2, hash); stmt.setString(3, roles[i]);
                    stmt.executeUpdate();
                }
            }

            // 2. Lecturers
            String[] lecNames = {"Dr. Mugisha", "Prof. Uwase", "Dr. Habimana", "Prof. Keza"};
            String[] lecUsers = {"lec_mugisha", "lec_uwase", "lec_habimana", "lec_keza"};
            for (int i = 0; i < lecNames.length; i++) {
                int userId = getUserId(conn, lecUsers[i]);
                try (PreparedStatement stmt = conn.prepareStatement("INSERT INTO lecturers (full_name, user_id) VALUES (?, ?)")) {
                    stmt.setString(1, lecNames[i]); stmt.setInt(2, userId);
                    stmt.executeUpdate();
                }
            }

            // 3. Students
            String[] stuNames = {"TUYIZERE MANZI", "ISIMBI KEZA", "RWEMA HABIMANA", "GANZA UWASE", "MUGISHA NKURUNZIZA"};
            String[] stuRegs = {"225034001", "225034002", "225034003", "225034004", "225034005"};
            for (int i = 0; i < stuNames.length; i++) {
                int userId = getUserId(conn, stuRegs[i]);
                try (PreparedStatement stmt = conn.prepareStatement("INSERT INTO students (reg_no, full_name, user_id) VALUES (?, ?, ?)")) {
                    stmt.setString(1, stuRegs[i]); stmt.setString(2, stuNames[i]); stmt.setInt(3, userId);
                    stmt.executeUpdate();
                }
            }

            // 4. Modules
            String[] modCodes = {"JAVA101", "NET202", "IS301", "DBS201", "WEB401"};
            String[] modNames = {"Java Programming", "Computer Networks", "Systems Analysis", "Database Systems", "Web Development"};
            String[] modLecUsers = {"lec_mugisha", "lec_mugisha", "lec_uwase", "lec_habimana", "lec_keza"};
            for (int i = 0; i < modCodes.length; i++) {
                int lecId = getLecturerId(conn, modLecUsers[i]);
                try (PreparedStatement stmt = conn.prepareStatement("INSERT INTO modules (module_code, module_name, lecturer_id) VALUES (?, ?, ?)")) {
                    stmt.setString(1, modCodes[i]); stmt.setString(2, modNames[i]); stmt.setInt(3, lecId);
                    stmt.executeUpdate();
                }
            }

            // 5. Enrollments
            String[][] enrollments = {
                {"225034001", "JAVA101"}, {"225034002", "JAVA101"}, 
                {"225034003", "IS301"}, {"225034004", "WEB401"}, {"225034005", "JAVA101"}
            };
            for (String[] en : enrollments) {
                try (PreparedStatement stmt = conn.prepareStatement("INSERT INTO enrollments (reg_no, module_code) VALUES (?, ?)")) {
                    stmt.setString(1, en[0]); stmt.setString(2, en[1]);
                    stmt.executeUpdate();
                }
            }
            
            // --- DEBUG CHECKS ---
            System.out.println("--- SEEDING COMPLETE ---");
            System.out.println("Users saved: " + getCount(conn, "users"));
            System.out.println("Students saved: " + getCount(conn, "students"));
            System.out.println("Lecturers saved: " + getCount(conn, "lecturers"));
            System.out.println("Modules saved: " + getCount(conn, "modules"));
            System.out.println("Enrollments saved: " + getCount(conn, "enrollments"));

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private static int getCount(Connection conn, String table) throws Exception {
        try (Statement stmt = conn.createStatement(); ResultSet rs = stmt.executeQuery("SELECT COUNT(*) FROM " + table)) {
            if (rs.next()) return rs.getInt(1);
        }
        return 0;
    }

    private static int getUserId(Connection conn, String username) throws Exception {
        try (PreparedStatement stmt = conn.prepareStatement("SELECT user_id FROM users WHERE username = ?")) {
            stmt.setString(1, username);
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) return rs.getInt(1);
        }
        return -1;
    }

    private static int getLecturerId(Connection conn, String username) throws Exception {
        try (PreparedStatement stmt = conn.prepareStatement("SELECT lecturer_id FROM lecturers WHERE user_id = (SELECT user_id FROM users WHERE username = ?)")) {
            stmt.setString(1, username);
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) return rs.getInt(1);
        }
        return -1;
    }
}