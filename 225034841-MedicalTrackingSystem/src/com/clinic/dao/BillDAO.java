package com.clinic.dao;

import com.clinic.db.DBConnection;
import com.clinic.model.Bill;
import java.sql.*;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class BillDAO {

    public String generateNextBillCode() {
        String sql = "SELECT bill_code FROM bills ORDER BY bill_id DESC LIMIT 1";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            if (rs.next()) {
                String lastCode = rs.getString("bill_code");
                if (lastCode != null && lastCode.startsWith("BILL-")) {
                    int num = Integer.parseInt(lastCode.substring(5)) + 1;
                    return String.format("BILL-%04d", num);
                }
            }
        } catch (Exception e) {
            System.err.println("Error generating bill code: " + e.getMessage());
        }
        return "BILL-0001";
    }

    public boolean createBillForVisit(int patientId, int visitId, double consultationFee) {
        if (getBillByVisitId(visitId) != null) {
            return refreshTreatmentTotal(visitId);
        }

        double treatmentTotal = new TreatmentDAO().getTreatmentTotalByVisit(visitId);
        double totalAmount = Math.max(0.0, consultationFee + treatmentTotal);
        String billCode = generateNextBillCode();

        String sql = "INSERT INTO bills (bill_code, patient_id, visit_id, consultation_fee, treatment_total, discount, total_amount, amount_paid, payment_method, payment_status) "
                   + "VALUES (?, ?, ?, ?, ?, 0.00, ?, 0.00, 'Unpaid', 'PENDING')";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, billCode);
            ps.setInt(2, patientId);
            ps.setInt(3, visitId);
            ps.setDouble(4, consultationFee);
            ps.setDouble(5, treatmentTotal);
            ps.setDouble(6, totalAmount);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Error creating bill: " + e.getMessage());
            return false;
        }
    }

    public void syncMissingBillsForVisits(double defaultConsultationFee) {
        String sql = "SELECT v.visit_id, v.patient_id "
                   + "FROM visits v "
                   + "LEFT JOIN bills b ON v.visit_id = b.visit_id "
                   + "WHERE b.bill_id IS NULL "
                   + "ORDER BY v.visit_id ASC";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                int visitId = rs.getInt("visit_id");
                int patientId = rs.getInt("patient_id");
                createBillForVisit(patientId, visitId, defaultConsultationFee);
            }
        } catch (SQLException e) {
            System.err.println("Error syncing visit bills: " + e.getMessage());
        }
    }

    public boolean refreshTreatmentTotal(int visitId) {
        Bill existing = getBillByVisitId(visitId);
        if (existing == null) {
            return false;
        }
        double treatmentTotal = new TreatmentDAO().getTreatmentTotalByVisit(visitId);
        existing.setTreatmentTotal(treatmentTotal);
        existing.recalculateTotal();

        String status;
        if (existing.getTotalAmount() <= 0 && existing.getAmountPaid() <= 0) {
            status = existing.getDiscount() > 0 && "Insurance".equals(existing.getPaymentMethod()) ? "PAID" : "PENDING";
        } else if (existing.getAmountPaid() >= existing.getTotalAmount()) {
            status = "PAID";
        } else if (existing.getAmountPaid() > 0) {
            status = "PARTIAL";
        } else {
            status = "PENDING";
        }

        String sql = "UPDATE bills SET treatment_total = ?, total_amount = ?, payment_status = ? WHERE visit_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setDouble(1, treatmentTotal);
            ps.setDouble(2, existing.getTotalAmount());
            ps.setString(3, status);
            ps.setInt(4, visitId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Error refreshing bill total: " + e.getMessage());
            return false;
        }
    }

    public boolean savePayment(Bill bill) {
        bill.recalculateTotal();

        double gross = bill.getConsultationFee() + bill.getTreatmentTotal();
        boolean fullyCoveredByInsurance = gross > 0 && bill.getTotalAmount() == 0.0
                && "Insurance".equals(bill.getPaymentMethod());

        String status;
        if (fullyCoveredByInsurance || (bill.getTotalAmount() > 0 && bill.getAmountPaid() >= bill.getTotalAmount())) {
            status = "PAID";
        } else if (bill.getAmountPaid() > 0) {
            status = "PARTIAL";
        } else {
            status = "PENDING";
        }
        bill.setPaymentStatus(status);

        String sql = "UPDATE bills SET consultation_fee = ?, treatment_total = ?, discount = ?, total_amount = ?, "
                   + "amount_paid = ?, payment_method = ?, payment_status = ?, notes = ?, billed_by = ?, "
                   + "paid_at = CASE WHEN ? = 'PAID' THEN COALESCE(paid_at, CURRENT_TIMESTAMP) ELSE paid_at END "
                   + "WHERE bill_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setDouble(1, bill.getConsultationFee());
            ps.setDouble(2, bill.getTreatmentTotal());
            ps.setDouble(3, bill.getDiscount());
            ps.setDouble(4, bill.getTotalAmount());
            ps.setDouble(5, bill.getAmountPaid());
            ps.setString(6, bill.getPaymentMethod());
            ps.setString(7, status);
            ps.setString(8, bill.getNotes());
            if (bill.getBilledBy() > 0) {
                ps.setInt(9, bill.getBilledBy());
            } else {
                ps.setNull(9, Types.INTEGER);
            }
            ps.setString(10, status);
            ps.setInt(11, bill.getBillId());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Error saving payment: " + e.getMessage());
            return false;
        }
    }

    public List<Bill> getBills(String statusFilter, String keyword) {
        List<Bill> list = new ArrayList<>();
        StringBuilder sql = new StringBuilder(
            "SELECT b.*, p.patient_code, p.full_name AS patient_name, "
          + "DATE_FORMAT(v.visit_date, '%Y-%m-%d %H:%i') AS visit_date_str, "
          + "u.full_name AS billed_by_name "
          + "FROM bills b "
          + "JOIN patients p ON b.patient_id = p.patient_id "
          + "JOIN visits v ON b.visit_id = v.visit_id "
          + "LEFT JOIN users u ON b.billed_by = u.user_id "
          + "WHERE 1=1 "
        );

        boolean hasStatus = statusFilter != null && !statusFilter.equalsIgnoreCase("ALL");
        boolean hasKeyword = keyword != null && !keyword.trim().isEmpty();

        if (hasStatus) {
            sql.append("AND b.payment_status = ? ");
        }
        if (hasKeyword) {
            sql.append("AND (b.bill_code LIKE ? OR p.patient_code LIKE ? OR p.full_name LIKE ? OR p.phone LIKE ?) ");
        }
        sql.append("ORDER BY FIELD(b.payment_status, 'PENDING', 'PARTIAL', 'PAID'), b.created_at DESC");

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql.toString())) {
            int idx = 1;
            if (hasStatus) {
                ps.setString(idx++, statusFilter.toUpperCase());
            }
            if (hasKeyword) {
                String pattern = "%" + keyword.trim() + "%";
                ps.setString(idx++, pattern);
                ps.setString(idx++, pattern);
                ps.setString(idx++, pattern);
                ps.setString(idx++, pattern);
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapRow(rs));
                }
            }
        } catch (SQLException e) {
            System.err.println("Error loading bills: " + e.getMessage());
        }
        return list;
    }

    public Bill getBillById(int billId) {
        String sql = "SELECT b.*, p.patient_code, p.full_name AS patient_name, "
                   + "DATE_FORMAT(v.visit_date, '%Y-%m-%d %H:%i') AS visit_date_str, "
                   + "u.full_name AS billed_by_name "
                   + "FROM bills b "
                   + "JOIN patients p ON b.patient_id = p.patient_id "
                   + "JOIN visits v ON b.visit_id = v.visit_id "
                   + "LEFT JOIN users u ON b.billed_by = u.user_id "
                   + "WHERE b.bill_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, billId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapRow(rs);
                }
            }
        } catch (SQLException e) {
            System.err.println("Error finding bill by ID: " + e.getMessage());
        }
        return null;
    }

    public Bill getBillByVisitId(int visitId) {
        String sql = "SELECT b.*, p.patient_code, p.full_name AS patient_name, "
                   + "DATE_FORMAT(v.visit_date, '%Y-%m-%d %H:%i') AS visit_date_str, "
                   + "u.full_name AS billed_by_name "
                   + "FROM bills b "
                   + "JOIN patients p ON b.patient_id = p.patient_id "
                   + "JOIN visits v ON b.visit_id = v.visit_id "
                   + "LEFT JOIN users u ON b.billed_by = u.user_id "
                   + "WHERE b.visit_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, visitId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapRow(rs);
                }
            }
        } catch (SQLException e) {
            System.err.println("Error finding bill by visit ID: " + e.getMessage());
        }
        return null;
    }

    public Bill getLatestBillByPatient(int patientId) {
        String sql = "SELECT b.*, p.patient_code, p.full_name AS patient_name, "
                   + "DATE_FORMAT(v.visit_date, '%Y-%m-%d %H:%i') AS visit_date_str, "
                   + "u.full_name AS billed_by_name "
                   + "FROM bills b "
                   + "JOIN patients p ON b.patient_id = p.patient_id "
                   + "JOIN visits v ON b.visit_id = v.visit_id "
                   + "LEFT JOIN users u ON b.billed_by = u.user_id "
                   + "WHERE b.patient_id = ? "
                   + "ORDER BY b.created_at DESC, b.bill_id DESC LIMIT 1";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, patientId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapRow(rs);
                }
            }
        } catch (SQLException e) {
            System.err.println("Error loading latest patient bill: " + e.getMessage());
        }
        return null;
    }

    public String getPaymentStatusByVisit(int visitId) {
        String sql = "SELECT payment_status FROM bills WHERE visit_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, visitId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getString("payment_status");
                }
            }
        } catch (SQLException e) {
            System.err.println("Error checking visit payment status: " + e.getMessage());
        }
        return "PENDING";
    }

    public double getTodayCollectedTotal() {
        String sql = "SELECT COALESCE(SUM(amount_paid), 0) AS total FROM bills WHERE DATE(paid_at) = CURDATE()";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            if (rs.next()) {
                return rs.getDouble("total");
            }
        } catch (SQLException e) {
            System.err.println("Error calculating today's revenue: " + e.getMessage());
        }
        return 0.0;
    }

    public double getTotalPendingBalance() {
        String sql = "SELECT COALESCE(SUM(GREATEST(total_amount - amount_paid, 0)), 0) AS pending "
                   + "FROM bills WHERE payment_status <> 'PAID'";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            if (rs.next()) {
                return rs.getDouble("pending");
            }
        } catch (SQLException e) {
            System.err.println("Error calculating pending balance: " + e.getMessage());
        }
        return 0.0;
    }

    public String buildFinancialReport(String fromDate, String toDate) {
        int totalBills = 0, paidCount = 0, partialCount = 0, pendingCount = 0;
        double grossTotal = 0.0, discountTotal = 0.0, netPayable = 0.0, collectedTotal = 0.0, pendingTotal = 0.0;
        Map<String, Double> methodTotals = new LinkedHashMap<>();
        methodTotals.put("Cash", 0.0);
        methodTotals.put("Mobile Money", 0.0);
        methodTotals.put("Card", 0.0);
        methodTotals.put("Insurance", 0.0);

        String summarySql = "SELECT "
                + "COUNT(*) AS total_bills, "
                + "COALESCE(SUM(CASE WHEN payment_status = 'PAID' THEN 1 ELSE 0 END), 0) AS paid_count, "
                + "COALESCE(SUM(CASE WHEN payment_status = 'PARTIAL' THEN 1 ELSE 0 END), 0) AS partial_count, "
                + "COALESCE(SUM(CASE WHEN payment_status = 'PENDING' THEN 1 ELSE 0 END), 0) AS pending_count, "
                + "COALESCE(SUM(consultation_fee + treatment_total), 0) AS gross_total, "
                + "COALESCE(SUM(discount), 0) AS discount_total, "
                + "COALESCE(SUM(total_amount), 0) AS net_payable, "
                + "COALESCE(SUM(amount_paid), 0) AS collected_total, "
                + "COALESCE(SUM(GREATEST(total_amount - amount_paid, 0)), 0) AS pending_total "
                + "FROM bills "
                + "WHERE DATE(created_at) BETWEEN ? AND ?";

        String methodSql = "SELECT payment_method, COALESCE(SUM(amount_paid), 0) AS total_paid "
                + "FROM bills "
                + "WHERE DATE(COALESCE(paid_at, created_at)) BETWEEN ? AND ? "
                + "AND amount_paid > 0 "
                + "GROUP BY payment_method";

        try (Connection conn = DBConnection.getConnection()) {
            try (PreparedStatement ps = conn.prepareStatement(summarySql)) {
                ps.setString(1, fromDate);
                ps.setString(2, toDate);
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) {
                        totalBills = rs.getInt("total_bills");
                        paidCount = rs.getInt("paid_count");
                        partialCount = rs.getInt("partial_count");
                        pendingCount = rs.getInt("pending_count");
                        grossTotal = rs.getDouble("gross_total");
                        discountTotal = rs.getDouble("discount_total");
                        netPayable = rs.getDouble("net_payable");
                        collectedTotal = rs.getDouble("collected_total");
                        pendingTotal = rs.getDouble("pending_total");
                    }
                }
            }

            try (PreparedStatement ps = conn.prepareStatement(methodSql)) {
                ps.setString(1, fromDate);
                ps.setString(2, toDate);
                try (ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) {
                        methodTotals.put(rs.getString("payment_method"), rs.getDouble("total_paid"));
                    }
                }
            }
        } catch (SQLException e) {
            return "Error generating financial report: " + e.getMessage();
        }

        StringBuilder sb = new StringBuilder();
        sb.append("==================================================\n");
        sb.append("     MEDICAL TRACKING & TREATMENT SYSTEM          \n");
        sb.append("           FINANCIAL REVENUE REPORT               \n");
        sb.append("==================================================\n");
        sb.append("Period : ").append(fromDate).append(" to ").append(toDate).append("\n");
        sb.append("--------------------------------------------------\n");
        sb.append(String.format("Total Bills      : %d\n", totalBills));
        sb.append(String.format("  - PAID         : %d\n", paidCount));
        sb.append(String.format("  - PARTIAL      : %d\n", partialCount));
        sb.append(String.format("  - PENDING      : %d\n", pendingCount));
        sb.append("--------------------------------------------------\n");
        sb.append(String.format("%-30s %18,.2f\n", "Gross Charges (Before Ins.)", grossTotal));
        sb.append(String.format("%-30s %18,.2f\n", "Insurance / Discount Covered", discountTotal));
        sb.append(String.format("%-30s %18,.2f\n", "Net Patient Payable", netPayable));
        sb.append(String.format("%-30s %18,.2f\n", "TOTAL COLLECTED", collectedTotal));
        sb.append(String.format("%-30s %18,.2f\n", "OUTSTANDING BALANCE", pendingTotal));
        sb.append("--------------------------------------------------\n");
        sb.append("COLLECTED BY PAYMENT METHOD:\n");
        for (Map.Entry<String, Double> entry : methodTotals.entrySet()) {
            sb.append(String.format("  %-28s %18,.2f\n", entry.getKey(), entry.getValue()));
        }
        sb.append("==================================================\n");
        return sb.toString();
    }

    private Bill mapRow(ResultSet rs) throws SQLException {
        Bill b = new Bill();
        b.setBillId(rs.getInt("bill_id"));
        b.setBillCode(rs.getString("bill_code"));
        b.setPatientId(rs.getInt("patient_id"));
        b.setVisitId(rs.getInt("visit_id"));
        b.setConsultationFee(rs.getDouble("consultation_fee"));
        b.setTreatmentTotal(rs.getDouble("treatment_total"));
        b.setDiscount(rs.getDouble("discount"));
        b.setTotalAmount(rs.getDouble("total_amount"));
        b.setAmountPaid(rs.getDouble("amount_paid"));
        b.setPaymentMethod(rs.getString("payment_method"));
        b.setPaymentStatus(rs.getString("payment_status"));
        b.setNotes(rs.getString("notes"));
        b.setBilledBy(rs.getInt("billed_by"));
        b.setCreatedAt(rs.getTimestamp("created_at"));
        b.setPaidAt(rs.getTimestamp("paid_at"));
        b.setPatientCode(rs.getString("patient_code"));
        b.setPatientName(rs.getString("patient_name"));
        b.setVisitDate(rs.getString("visit_date_str"));
        b.setBilledByName(rs.getString("billed_by_name"));
        return b;
    }
}