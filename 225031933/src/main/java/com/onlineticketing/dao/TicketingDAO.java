package com.onlineticketing.dao;

import com.onlineticketing.db.DatabaseConnection;
import com.onlineticketing.model.RouteOption;
import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class TicketingDAO {

    public List<RouteOption> getNyabugogoRoutes() throws SQLException {
        List<RouteOption> list = new ArrayList<>();
       String sql = """
    SELECT r.id AS route_id, r.destination AS park_name, r.fare_rwf,
           CONCAT(r.duration_minutes, ' mins') AS estimated_duration
    FROM routes r
    JOIN bus_parks p ON r.park_id = p.id
    WHERE p.name = 'Nyabugogo Bus Terminal'
    ORDER BY r.fare_rwf ASC
    """;

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(new RouteOption(
                    rs.getInt("route_id"),
                    rs.getString("park_name"),
                    rs.getDouble("fare_rwf"),
                    rs.getString("estimated_duration")
                ));
            }
        }
        return list;
    }

    public String bookAndPayTicket(
            String fullName,
            String phone,
            String email,
            String exactLocation,
            RouteOption route,
            LocalDate travelDate,
            String seatNumber,
            String paymentMethod,
            String paymentDetail
    ) throws SQLException {

        String ticketCode = "TKT-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
        String payRef = ("MOMO".equals(paymentMethod) ? "MOMO-" : "VISA-")
                + System.currentTimeMillis();

        String insertPassenger = """
            INSERT INTO passengers (full_name, phone_number, email_address, exact_location)
            VALUES (?, ?, ?, ?)
            """;

        String insertTicket = """
            INSERT INTO tickets
              (ticket_code, passenger_id, route_id, travel_date, seat_number,
               amount_rwf, payment_method, payment_reference, payment_status)
            VALUES (?, ?, ?, ?, ?, ?, ?, ?, 'PAID')
            """;

        try (Connection conn = DatabaseConnection.getConnection()) {
            conn.setAutoCommit(false);
            try {
                int passengerId;
                try (PreparedStatement psPassenger = conn.prepareStatement(
                        insertPassenger, Statement.RETURN_GENERATED_KEYS)) {
                    psPassenger.setString(1, fullName);
                    psPassenger.setString(2, phone);
                    psPassenger.setString(3, email);
                    psPassenger.setString(4, exactLocation);
                    psPassenger.executeUpdate();

                    try (ResultSet keys = psPassenger.getGeneratedKeys()) {
                        if (!keys.next()) {
                            throw new SQLException("Failed to retrieve passenger ID.");
                        }
                        passengerId = keys.getInt(1);
                    }
                }

                try (PreparedStatement psTicket = conn.prepareStatement(insertTicket)) {
                    psTicket.setString(1, ticketCode);
                    psTicket.setInt(2, passengerId);
                    psTicket.setInt(3, route.getRouteId());
                    psTicket.setDate(4, Date.valueOf(travelDate));
                    psTicket.setString(5, seatNumber);
                    psTicket.setDouble(6, route.getFareRwf());
                    psTicket.setString(7, paymentMethod);
                    psTicket.setString(8, payRef);
                    psTicket.executeUpdate();
                }

                conn.commit();
                return buildTicketReceipt(
                    ticketCode, payRef, fullName, phone, email,
                    exactLocation, route, travelDate, seatNumber, paymentMethod, paymentDetail
                );
            } catch (SQLException ex) {
                conn.rollback();
                throw ex;
            } finally {
                conn.setAutoCommit(true);
            }
        }
    }

    private String buildTicketReceipt(
            String ticketCode, String payRef, String fullName, String phone,
            String email, String exactLocation, RouteOption route,
            LocalDate travelDate, String seatNumber, String method, String detail
    ) {
        String maskedDetail = "VISA".equals(method) && detail.length() >= 4
                ? "**** **** **** " + detail.substring(detail.length() - 4)
                : detail;

        return """
            ==================================================
                    ONLINE TICKETING - OFFICIAL E-TICKET
            ==================================================
            Ticket Code   : %s
            Payment Ref   : %s
            Status        : PAID (CONFIRMED FOR TRAVEL)
            --------------------------------------------------
            Passenger     : %s
            Telephone     : %s
            Email         : %s
            Exact Location: %s
            --------------------------------------------------
            Route         : Nyabugogo -> %s
            Travel Date   : %s
            Seat Number   : %s
            Est. Duration : %s
            Fare Paid     : %,.0f RWF
            Payment Via   : %s (%s)
            --------------------------------------------------
            No physical pickup required. Present this ticket
            code at boarding. Arrive 20 mins early.
            ==================================================
            """.formatted(
                ticketCode, payRef, fullName, phone, email, exactLocation,
                route.getDestination(), travelDate, seatNumber, route.getDuration(),
                route.getFareRwf(), method, maskedDetail
            );
    }
}