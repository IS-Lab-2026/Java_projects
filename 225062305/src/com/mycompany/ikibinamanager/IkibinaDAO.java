package com.mycompany.ikibinamanager;

import ikibina.Member;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class IkibinaDAO {

    public Object[] getGroupConfig() throws SQLException {
        String sql = "SELECT group_name, contribution, active_round FROM group_config ORDER BY id ASC LIMIT 1";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            if (rs.next()) {
                return new Object[]{
                        rs.getString("group_name"),
                        rs.getDouble("contribution"),
                        rs.getInt("active_round")
                };
            }
        }
        return new Object[]{"", 0.0, 1};
    }

    public void saveGroupConfig(String name, double contribution, int activeRound) throws SQLException {
        String sql = """
                INSERT INTO group_config (id, group_name, contribution, active_round)
                VALUES (1, ?, ?, ?)
                ON DUPLICATE KEY UPDATE
                    group_name = VALUES(group_name),
                    contribution = VALUES(contribution),
                    active_round = VALUES(active_round)
                """;
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, name);
            ps.setDouble(2, contribution);
            ps.setInt(3, activeRound);
            ps.executeUpdate();
        }
    }

    public List<Member> findAllMembers() throws SQLException {
        String sql = "SELECT code, turn_no, full_name, phone FROM members ORDER BY turn_no";
        List<Member> members = new ArrayList<>();
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                members.add(new Member(
                        rs.getString("code"),
                        rs.getInt("turn_no"),
                        rs.getString("full_name"),
                        rs.getString("phone")
                ));
            }
        }
        return members;
    }

    public void insertMember(Member member) throws SQLException {
        String sql = "INSERT INTO members (code, turn_no, full_name, phone) VALUES (?, ?, ?, ?)";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, member.getCode());
            ps.setInt(2, member.getTurn());
            ps.setString(3, member.getName());
            ps.setString(4, member.getPhone());
            ps.executeUpdate();
        }
    }

    public void deleteMemberByCode(String code) throws SQLException {
        String sql = "DELETE FROM members WHERE code = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, code);
            ps.executeUpdate();
        }
    }

    public List<Object[]> findPaidMembersByRound(int roundNo) throws SQLException {
        String sql = """
                SELECT m.code, m.turn_no, m.full_name, p.status
                FROM members m
                JOIN payments p ON p.member_code = m.code
                WHERE p.round_no = ? AND p.status = 'PAID'
                ORDER BY m.turn_no
                """;
        List<Object[]> rows = new ArrayList<>();
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, roundNo);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    rows.add(new Object[]{
                            rs.getString("code"),
                            rs.getInt("turn_no"),
                            rs.getString("full_name"),
                            rs.getString("status")
                    });
                }
            }
        }
        return rows;
    }

    public double getRoundTotal(int roundNo) throws SQLException {
        String sql = "SELECT COALESCE(SUM(amount), 0) FROM payments WHERE round_no = ? AND status = 'PAID'";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, roundNo);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getDouble(1) : 0.0;
            }
        }
    }

    public void recordPayment(String memberCode, int roundNo, double amount) throws SQLException {
        String sql = """
                INSERT INTO payments (member_code, round_no, amount, status)
                VALUES (?, ?, ?, 'PAID')
                ON DUPLICATE KEY UPDATE amount = VALUES(amount), status = 'PAID'
                """;
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, memberCode);
            ps.setInt(2, roundNo);
            ps.setDouble(3, amount);
            ps.executeUpdate();
        }
    }

    public void deletePayment(String memberCode, int roundNo) throws SQLException {
        String sql = "DELETE FROM payments WHERE member_code = ? AND round_no = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, memberCode);
            ps.setInt(2, roundNo);
            ps.executeUpdate();
        }
    }

    public void recordPayout(String memberCode, int roundNo, double amount) throws SQLException {
        String sql = "INSERT INTO payouts (member_code, round_no, amount) VALUES (?, ?, ?)";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, memberCode);
            ps.setInt(2, roundNo);
            ps.setDouble(3, amount);
            ps.executeUpdate();
        }
    }

    public int countCyclePayouts() throws SQLException {
        String sql = "SELECT COUNT(DISTINCT member_code) FROM payouts";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            return rs.next() ? rs.getInt(1) : 0;
        }
    }

    public List<String> findPayoutHistory() throws SQLException {
        String sql = """
                SELECT p.round_no, m.code, m.full_name, p.amount
                FROM payouts p
                JOIN members m ON m.code = p.member_code
                ORDER BY p.id DESC
                """;
        List<String> list = new ArrayList<>();
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add("Round " + rs.getInt("round_no") + " | " + rs.getString("code")
                        + " - " + rs.getString("full_name") + " | " + (long) rs.getDouble("amount") + " RWF");
            }
        }
        return list;
    }

    public void resetCycle() throws SQLException {
        try (Connection conn = DatabaseConnection.getConnection()) {
            conn.createStatement().executeUpdate("DELETE FROM payouts");
            conn.createStatement().executeUpdate("DELETE FROM payments");
            try (PreparedStatement ps = conn.prepareStatement("UPDATE group_config SET active_round = 1 WHERE id = 1")) {
                ps.executeUpdate();
            }
        }
    }
}
