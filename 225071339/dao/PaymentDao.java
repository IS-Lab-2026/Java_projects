package moviebookingsystem.dao;

import moviebookingsystem.database.DBConnection;
import moviebookingsystem.model.Payment;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.List;

public class PaymentDao {

    // Add a new payment
    public boolean addPayment(Payment payment) {

        String sql = "INSERT INTO payments "
                   + "(booking_id, amount, payment_method, payment_status) "
                   + "VALUES (?, ?, ?, ?)";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement pst = con.prepareStatement(sql)) {

            pst.setInt(1, payment.getBookingId());
            pst.setBigDecimal(2, payment.getAmount());
            pst.setString(3, payment.getPaymentMethod());
            pst.setString(4, payment.getPaymentStatus());

            int rowsInserted = pst.executeUpdate();

            return rowsInserted > 0;

        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    // Retrieve all payments
    public List<Payment> getAllPayments() {

        List<Payment> payments = new ArrayList<>();

        String sql = "SELECT * FROM payments";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement pst = con.prepareStatement(sql);
             ResultSet rs = pst.executeQuery()) {

            while (rs.next()) {

                Payment payment = new Payment(
                    rs.getInt("payment_id"),
                    rs.getInt("booking_id"),
                    rs.getBigDecimal("amount"),
                    rs.getString("payment_method"),
                    rs.getString("payment_status"),
                    rs.getTimestamp("payment_date")
                );

                payments.add(payment);
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return payments;
    }

    // Update an existing payment
    public boolean updatePayment(Payment payment) {

        String sql = "UPDATE payments SET booking_id=?, amount=?, "
                   + "payment_method=?, payment_status=? "
                   + "WHERE payment_id=?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement pst = con.prepareStatement(sql)) {

            pst.setInt(1, payment.getBookingId());
            pst.setBigDecimal(2, payment.getAmount());
            pst.setString(3, payment.getPaymentMethod());
            pst.setString(4, payment.getPaymentStatus());
            pst.setInt(5, payment.getPaymentId());

            int rowsUpdated = pst.executeUpdate();

            return rowsUpdated > 0;

        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    // Delete a payment
    public boolean deletePayment(int paymentId) {

        String sql = "DELETE FROM payments WHERE payment_id=?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement pst = con.prepareStatement(sql)) {

            pst.setInt(1, paymentId);

            int rowsDeleted = pst.executeUpdate();

            return rowsDeleted > 0;

        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }
}
