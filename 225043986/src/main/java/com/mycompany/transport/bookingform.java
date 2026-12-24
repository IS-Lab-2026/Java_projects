/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JFrame.java to edit this template
 */
package com.mycompany.transport;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Time;
import java.sql.Types;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.Locale;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;

/**
 *
 * @author alain
 */
public class bookingform extends javax.swing.JFrame {

    private static final java.util.logging.Logger logger =
            java.util.logging.Logger.getLogger(bookingform.class.getName());
    private int activeRouteFareRwf = -1;

    private static final DateTimeFormatter[] DATE_FORMATTERS = {
            DateTimeFormatter.ISO_LOCAL_DATE,          // 2026-12-22
            DateTimeFormatter.ofPattern("dd/MM/yyyy"), // 22/12/2026
            DateTimeFormatter.ofPattern("d/M/yyyy"),   // 2/5/2026
            DateTimeFormatter.ofPattern("dd-MM-yyyy")  // 22-12-2026
    };

    private LocalDate parseTravelDate(String raw) {
        String cleaned = raw.trim();
        for (DateTimeFormatter fmt : DATE_FORMATTERS) {
            try {
                return LocalDate.parse(cleaned, fmt);
            } catch (DateTimeParseException ignored) {
            }
        }
        throw new DateTimeParseException("Unsupported date format: " + cleaned, cleaned, 0);
    }

    private LocalTime parseTravelTime(String raw) {
        String cleaned = raw.trim().toUpperCase(Locale.ROOT);
        if (cleaned.endsWith(" AM") || cleaned.endsWith(" PM")) {
            DateTimeFormatter amPm = DateTimeFormatter.ofPattern("h:mm a", Locale.ROOT);
            return LocalTime.parse(cleaned, amPm);
        }
        if (cleaned.matches("\\d:\\d{2}(:\\d{2})?")) {
            cleaned = "0" + cleaned;
        }
        if (cleaned.length() == 5) {
            cleaned = cleaned + ":00";
        }
        return LocalTime.parse(cleaned, DateTimeFormatter.ISO_LOCAL_TIME);
    }

    /**
     * Creates new form bookingform
     */
    public bookingform() {
        initComponents();
        jTextField9.setEditable(false);
        prefillPassengerFromSession();
        attachPriceListeners();
        recalculateTotalPrice();
    }

    private void prefillPassengerFromSession() {
        String sessionUser = AppContext.getInstance().getCurrentUsername();
        if (sessionUser != null && !sessionUser.isBlank() && jTextField1.getText().trim().isEmpty()) {
            jTextField1.setText(sessionUser.trim());
        }
    }

    private void attachPriceListeners() {
        jComboBox1.addActionListener(e -> {
            activeRouteFareRwf = -1;
            recalculateTotalPrice();
        });

        DocumentListener routeResetListener = new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent e) {
                activeRouteFareRwf = -1;
                recalculateTotalPrice();
            }

            @Override
            public void removeUpdate(DocumentEvent e) {
                activeRouteFareRwf = -1;
                recalculateTotalPrice();
            }

            @Override
            public void changedUpdate(DocumentEvent e) {
                activeRouteFareRwf = -1;
                recalculateTotalPrice();
            }
        };
        jTextField3.getDocument().addDocumentListener(routeResetListener);
        jTextField4.getDocument().addDocumentListener(routeResetListener);

        jTextField8.getDocument().addDocumentListener(new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent e) {
                recalculateTotalPrice();
            }

            @Override
            public void removeUpdate(DocumentEvent e) {
                recalculateTotalPrice();
            }

            @Override
            public void changedUpdate(DocumentEvent e) {
                recalculateTotalPrice();
            }
        });
    }

    private String buildVehicleLabel(String transportType) {
        if (transportType == null) {
            return "Bus";
        }
        return switch (transportType.trim().toLowerCase(Locale.ROOT)) {
            case "van" -> "Van (VAN-04)";
            case "taxi" -> "Taxi (TAX-01)";
            case "motorcycle" -> "Motorcycle (MOT-01)";
            default -> "Bus (BUS-01)";
        };
    }

    private int saveBookingToDatabase(String passengerName, String phoneNumber, String transportType,
                                      String departure, String destination, String travelDate,
                                      String travelTime, int passengers, int totalFare) {
        String bookingCode = "BK-" + (System.currentTimeMillis() % 1_000_000);
        String vehicleLabel = buildVehicleLabel(transportType);

        String sqlWithIds = "INSERT INTO bookings "
                + "(booking_code, user_id, route_id, vehicle_id, passenger_name, phone_number, "
                + "transport_type, vehicle_label, departure, destination, travel_date, travel_time, "
                + "passenger_count, total_price_rwf, status) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, 'Pending')";

        String sqlMinimal = "INSERT INTO bookings "
                + "(passenger_name, phone_number, transport_type, vehicle_label, departure, destination, "
                + "travel_date, travel_time, passenger_count, total_price_rwf, status) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, 'Pending')";

        LocalDate parsedDate = null;
        LocalTime parsedTime = null;
        try {
            if (!travelDate.isEmpty()) {
                parsedDate = parseTravelDate(travelDate);
            }
            if (!travelTime.isEmpty()) {
                parsedTime = parseTravelTime(travelTime);
            }
        } catch (DateTimeParseException e) {
            javax.swing.JOptionPane.showMessageDialog(this,
                    "Could not parse date/time: \"" + e.getParsedString() + "\"\n"
                            + "Use DD/MM/YYYY or YYYY-MM-DD for Travel Date (e.g. 22/12/2026) "
                            + "and HH:MM for Travel Time (e.g. 10:30).",
                    "Invalid Date/Time Format",
                    javax.swing.JOptionPane.WARNING_MESSAGE);
            return -1;
        }

        try (Connection conn = DatabaseConnection.getConnection()) {
            try (PreparedStatement ps = conn.prepareStatement(sqlWithIds, Statement.RETURN_GENERATED_KEYS)) {
                ps.setString(1, bookingCode);
                ps.setInt(2, 1);
                ps.setInt(3, 1);
                ps.setInt(4, 1);
                ps.setString(5, passengerName);
                ps.setString(6, phoneNumber);
                ps.setString(7, transportType);
                ps.setString(8, vehicleLabel);
                ps.setString(9, departure);
                ps.setString(10, destination);
                bindDateAndTime(ps, 11, 12, parsedDate, parsedTime);
                ps.setInt(13, passengers);
                ps.setDouble(14, totalFare);

                int rows = ps.executeUpdate();
                if (rows > 0) {
                    return extractGeneratedId(ps);
                }
            } catch (SQLException fkOrColEx) {
                logger.log(java.util.logging.Level.WARNING,
                        "Full bookings insert failed, retrying with minimal schema columns", fkOrColEx);
                try (PreparedStatement ps = conn.prepareStatement(sqlMinimal, Statement.RETURN_GENERATED_KEYS)) {
                    ps.setString(1, passengerName);
                    ps.setString(2, phoneNumber);
                    ps.setString(3, transportType);
                    ps.setString(4, vehicleLabel);
                    ps.setString(5, departure);
                    ps.setString(6, destination);
                    bindDateAndTime(ps, 7, 8, parsedDate, parsedTime);
                    ps.setInt(9, passengers);
                    ps.setDouble(10, totalFare);

                    int rows = ps.executeUpdate();
                    if (rows > 0) {
                        return extractGeneratedId(ps);
                    }
                }
            }
            return -1;
        } catch (SQLException e) {
            logger.log(java.util.logging.Level.SEVERE, "Failed to save booking", e);
            javax.swing.JOptionPane.showMessageDialog(this,
                    "Could not save booking to database:\n" + e.getMessage(),
                    "Database Error",
                    javax.swing.JOptionPane.ERROR_MESSAGE);
            return -1;
        }
    }

    private void bindDateAndTime(PreparedStatement ps, int dateIdx, int timeIdx,
                                 LocalDate parsedDate, LocalTime parsedTime) throws SQLException {
        if (parsedDate == null) {
            ps.setNull(dateIdx, Types.DATE);
        } else {
            ps.setDate(dateIdx, Date.valueOf(parsedDate));
        }

        if (parsedTime == null) {
            ps.setNull(timeIdx, Types.TIME);
        } else {
            ps.setTime(timeIdx, Time.valueOf(parsedTime));
        }
    }

    private int extractGeneratedId(PreparedStatement ps) throws SQLException {
        try (ResultSet keys = ps.getGeneratedKeys()) {
            if (keys.next()) {
                return keys.getInt(1);
            }
        }
        return 0;
    }

    private static class RouteOption {
        final String departure;
        final String destination;
        final String transportType;
        final String vehicle;
        final int unitFareRwf;

        RouteOption(String departure, String destination, String transportType, String vehicle, int unitFareRwf) {
            this.departure = departure;
            this.destination = destination;
            this.transportType = transportType;
            this.vehicle = vehicle;
            this.unitFareRwf = unitFareRwf;
        }

        @Override
        public String toString() {
            return departure + " -> " + destination
                    + " | " + transportType + " (" + vehicle + ")"
                    + " | " + String.format("%,d RWF", unitFareRwf);
        }
    }

    private static final RouteOption[] SAMPLE_ROUTES = {
            new RouteOption("Kigali", "Huye", "Bus", "Bus", 4500),
            new RouteOption("Kigali", "Musanze", "Van", "Van", 3500),
            new RouteOption("Kigali", "Rubavu", "Bus", "Bus", 6000),
            new RouteOption("Kigali", "Muhanga", "Taxi", "Taxi", 5000),
            new RouteOption("Kigali", "Gikondo", "Motorcycle", "Motorcycle", 1500),
            new RouteOption("Huye", "Rusizi", "Bus", "Bus", 5500)
    };

    private int fareForTransport(String transportType) {
        if (transportType == null) {
            return 4500;
        }
        switch (transportType.trim().toLowerCase(Locale.ROOT)) {
            case "taxi":
                return 8000;
            case "motorcycle":
                return 2500;
            case "van":
                return 6000;
            case "bus":
            default:
                return 4500;
        }
    }

    private int parsePassengerCount(boolean showWarningIfInvalid) {
        String raw = jTextField8.getText().trim();
        if (raw.isEmpty()) {
            return 1;
        }
        try {
            int count = Integer.parseInt(raw);
            if (count <= 0) {
                throw new NumberFormatException();
            }
            return count;
        } catch (NumberFormatException ex) {
            if (showWarningIfInvalid) {
                javax.swing.JOptionPane.showMessageDialog(this,
                        "Enter a valid positive number of passengers (or leave it blank for 1).",
                        "Invalid Passenger Count",
                        javax.swing.JOptionPane.WARNING_MESSAGE);
            }
            return -1;
        }
    }

    private int getUnitFareRwf() {
        if (activeRouteFareRwf > 0) {
            return activeRouteFareRwf;
        }
        String dep = jTextField3.getText().trim().toLowerCase(Locale.ROOT);
        String dest = jTextField4.getText().trim().toLowerCase(Locale.ROOT);
        String type = String.valueOf(jComboBox1.getSelectedItem()).trim().toLowerCase(Locale.ROOT);

        if (!dep.isEmpty() && !dest.isEmpty()) {
            for (RouteOption opt : SAMPLE_ROUTES) {
                if (opt.departure.toLowerCase(Locale.ROOT).equals(dep)
                        && opt.destination.toLowerCase(Locale.ROOT).equals(dest)
                        && opt.transportType.toLowerCase(Locale.ROOT).equals(type)) {
                    return opt.unitFareRwf;
                }
            }
            for (RouteOption opt : SAMPLE_ROUTES) {
                if (opt.departure.toLowerCase(Locale.ROOT).equals(dep)
                        && opt.destination.toLowerCase(Locale.ROOT).equals(dest)) {
                    return opt.unitFareRwf;
                }
            }
        }
        return fareForTransport(type);
    }

    private void recalculateTotalPrice() {
        int passengers = parsePassengerCount(false);
        if (passengers <= 0) {
            jTextField9.setText("");
            return;
        }
        int totalFare = passengers * getUnitFareRwf();
        jTextField9.setText(String.format("%,d RWF", totalFare));
    }

    /**
     * This method is called from within the constructor to initialize the form.
     * WARNING: Do NOT modify this code. The content of this method is always
     * regenerated by the Form Editor.
     */
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">
    private void initComponents() {

        jLabel1 = new javax.swing.JLabel();
        jLabel2 = new javax.swing.JLabel();
        jLabel3 = new javax.swing.JLabel();
        jLabel4 = new javax.swing.JLabel();
        jLabel5 = new javax.swing.JLabel();
        jTextField1 = new javax.swing.JTextField();
        jTextField2 = new javax.swing.JTextField();
        jLabel6 = new javax.swing.JLabel();
        jLabel7 = new javax.swing.JLabel();
        jComboBox1 = new javax.swing.JComboBox<>();
        jLabel8 = new javax.swing.JLabel();
        jLabel9 = new javax.swing.JLabel();
        jLabel10 = new javax.swing.JLabel();
        jTextField3 = new javax.swing.JTextField();
        jTextField4 = new javax.swing.JTextField();
        jLabel11 = new javax.swing.JLabel();
        jLabel12 = new javax.swing.JLabel();
        jTextField5 = new javax.swing.JTextField();
        jTextField6 = new javax.swing.JTextField();
        jLabel13 = new javax.swing.JLabel();
        jLabel15 = new javax.swing.JLabel();
        jTextField8 = new javax.swing.JTextField();
        jLabel16 = new javax.swing.JLabel();
        jTextField9 = new javax.swing.JTextField();
        jButton1 = new javax.swing.JButton();
        jButton2 = new javax.swing.JButton();
        jButton3 = new javax.swing.JButton();
        jButton5 = new javax.swing.JButton();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);

        jLabel1.setFont(new java.awt.Font("Segoe UI", 1, 14));
        jLabel1.setText("TRANSPORT BOOKING SYSTEM");

        jLabel2.setText("Book your journey with us");

        jLabel3.setFont(new java.awt.Font("Segoe UI", 1, 12));
        jLabel3.setText("1. Passenger Information");

        jLabel4.setFont(new java.awt.Font("Segoe UI", 1, 12));
        jLabel4.setText("Passenger Name");

        jLabel5.setFont(new java.awt.Font("Segoe UI", 1, 12));
        jLabel5.setText("Phone Number");

        jLabel6.setFont(new java.awt.Font("Segoe UI", 1, 12));
        jLabel6.setText("2. Transport Selection ");

        jLabel7.setText("Select your preferred transport");

        jComboBox1.setModel(new javax.swing.DefaultComboBoxModel<>(new String[]{"Bus", "Taxi", "Motorcycle", "Van"}));

        jLabel8.setFont(new java.awt.Font("Segoe UI", 1, 12));
        jLabel8.setText("3. Journey Details");

        jLabel9.setFont(new java.awt.Font("Segoe UI", 1, 12));
        jLabel9.setText("Departure");

        jLabel10.setFont(new java.awt.Font("Segoe UI", 1, 12));
        jLabel10.setText("Destination");

        jLabel11.setFont(new java.awt.Font("Segoe UI", 1, 12));
        jLabel11.setText("Travel Date");

        jLabel12.setFont(new java.awt.Font("Segoe UI", 1, 12));
        jLabel12.setText("Travel Time");

        jLabel13.setFont(new java.awt.Font("Segoe UI", 1, 12));
        jLabel13.setText("4. Vehicles and Booking Details");

        jLabel15.setFont(new java.awt.Font("Segoe UI", 1, 12));
        jLabel15.setText("Number of Passenger");

        jLabel16.setFont(new java.awt.Font("Segoe UI", 1, 12));
        jLabel16.setText("Total Price");

        jButton1.setFont(new java.awt.Font("Segoe UI", 1, 12));
        jButton1.setText("Book Now");
        jButton1.addActionListener(this::jButton1ActionPerformed);

        jButton2.setFont(new java.awt.Font("Segoe UI", 1, 12));
        jButton2.setText("search");
        jButton2.addActionListener(this::jButton2ActionPerformed);

        jButton3.setFont(new java.awt.Font("Segoe UI", 1, 12));
        jButton3.setText("Back");
        jButton3.addActionListener(this::jButton3ActionPerformed);

        jButton5.setFont(new java.awt.Font("Segoe UI", 1, 12));
        jButton5.setText("clear");
        jButton5.addActionListener(this::jButton5ActionPerformed);

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jLabel1)
                    .addComponent(jLabel2)
                    .addComponent(jLabel3)
                    .addGroup(layout.createSequentialGroup()
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(jLabel4)
                            .addComponent(jTextField1, javax.swing.GroupLayout.PREFERRED_SIZE, 145, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addGap(18, 18, 18)
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(jLabel5)
                            .addComponent(jTextField2, javax.swing.GroupLayout.PREFERRED_SIZE, 145, javax.swing.GroupLayout.PREFERRED_SIZE)))
                    .addComponent(jLabel6)
                    .addComponent(jLabel7)
                    .addComponent(jComboBox1, javax.swing.GroupLayout.PREFERRED_SIZE, 145, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jLabel8)
                    .addGroup(layout.createSequentialGroup()
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(jLabel9)
                            .addComponent(jTextField3, javax.swing.GroupLayout.PREFERRED_SIZE, 145, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(jLabel11)
                            .addComponent(jTextField5, javax.swing.GroupLayout.PREFERRED_SIZE, 145, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addGap(18, 18, 18)
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(jLabel10)
                            .addComponent(jTextField4, javax.swing.GroupLayout.PREFERRED_SIZE, 145, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(jLabel12)
                            .addComponent(jTextField6, javax.swing.GroupLayout.PREFERRED_SIZE, 145, javax.swing.GroupLayout.PREFERRED_SIZE)))
                    .addComponent(jLabel13)
                    .addGroup(layout.createSequentialGroup()
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(jLabel15)
                            .addComponent(jTextField8, javax.swing.GroupLayout.PREFERRED_SIZE, 145, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addGap(18, 18, 18)
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(jLabel16)
                            .addComponent(jTextField9, javax.swing.GroupLayout.PREFERRED_SIZE, 145, javax.swing.GroupLayout.PREFERRED_SIZE)))
                    .addGroup(layout.createSequentialGroup()
                        .addComponent(jButton1)
                        .addGap(12, 12, 12)
                        .addComponent(jButton2)
                        .addGap(12, 12, 12)
                        .addComponent(jButton3)
                        .addGap(12, 12, 12)
                        .addComponent(jButton5)))
                .addContainerGap(24, Short.MAX_VALUE))
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jLabel1)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jLabel2)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(jLabel3)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel4)
                    .addComponent(jLabel5))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jTextField1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jTextField2, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(jLabel6)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jLabel7)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jComboBox1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(jLabel8)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel9)
                    .addComponent(jLabel10))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jTextField3, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jTextField4, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel11)
                    .addComponent(jLabel12))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jTextField5, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jTextField6, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(jLabel13)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel15)
                    .addComponent(jLabel16))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jTextField8, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jTextField9, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(18, 18, 18)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jButton1)
                    .addComponent(jButton2)
                    .addComponent(jButton3)
                    .addComponent(jButton5))
                .addContainerGap(18, Short.MAX_VALUE))
        );

        pack();
    }// </editor-fold>

    private void jButton2ActionPerformed(java.awt.event.ActionEvent evt) {
        String passengerQuery = jTextField1.getText().trim().toLowerCase(Locale.ROOT);
        String departureQuery = jTextField3.getText().trim().toLowerCase(Locale.ROOT);
        String destinationQuery = jTextField4.getText().trim().toLowerCase(Locale.ROOT);
        String selectedTransport = String.valueOf(jComboBox1.getSelectedItem()).trim().toLowerCase(Locale.ROOT);

        java.util.List<RouteOption> matches = new java.util.ArrayList<>();
        for (RouteOption opt : SAMPLE_ROUTES) {
            boolean depOk = departureQuery.isEmpty() || opt.departure.toLowerCase(Locale.ROOT).contains(departureQuery);
            boolean destOk = destinationQuery.isEmpty() || opt.destination.toLowerCase(Locale.ROOT).contains(destinationQuery);
            boolean typeOk = selectedTransport.isEmpty()
                    || opt.transportType.toLowerCase(Locale.ROOT).equals(selectedTransport)
                    || (departureQuery.isEmpty() && destinationQuery.isEmpty());

            if (depOk && destOk && typeOk) {
                matches.add(opt);
            }
        }

        if (matches.isEmpty() && (!departureQuery.isEmpty() || !destinationQuery.isEmpty())) {
            for (RouteOption opt : SAMPLE_ROUTES) {
                boolean depOk = departureQuery.isEmpty() || opt.departure.toLowerCase(Locale.ROOT).contains(departureQuery);
                boolean destOk = destinationQuery.isEmpty() || opt.destination.toLowerCase(Locale.ROOT).contains(destinationQuery);
                if (depOk && destOk) {
                    matches.add(opt);
                }
            }
        }

        if (matches.isEmpty()) {
            String filterSummary = (!passengerQuery.isEmpty() ? "Passenger: " + jTextField1.getText().trim() + "\n" : "")
                    + "Departure: " + (departureQuery.isEmpty() ? "Any" : jTextField3.getText().trim()) + "\n"
                    + "Destination: " + (destinationQuery.isEmpty() ? "Any" : jTextField4.getText().trim()) + "\n"
                    + "Transport: " + jComboBox1.getSelectedItem();

            javax.swing.JOptionPane.showMessageDialog(this,
                    "No matching route or vehicle found for:\n\n" + filterSummary,
                    "Search Results",
                    javax.swing.JOptionPane.INFORMATION_MESSAGE);
            return;
        }

        RouteOption[] optionsArray = matches.toArray(new RouteOption[0]);
        RouteOption chosen = (RouteOption) javax.swing.JOptionPane.showInputDialog(
                this,
                "Select a matching route/vehicle to apply:",
                "Search Results (" + matches.size() + " found)",
                javax.swing.JOptionPane.QUESTION_MESSAGE,
                null,
                optionsArray,
                optionsArray[0]
        );

        if (chosen != null) {
            jTextField3.setText(chosen.departure);
            jTextField4.setText(chosen.destination);
            jComboBox1.setSelectedItem(chosen.transportType);
            activeRouteFareRwf = chosen.unitFareRwf;
            recalculateTotalPrice();
        }
    }

    private void jButton3ActionPerformed(java.awt.event.ActionEvent evt) {
        String user = jTextField1.getText().trim();
        if (user.isEmpty()) {
            String sessionUser = AppContext.getInstance().getCurrentUsername();
            user = (sessionUser == null || sessionUser.isBlank()) ? "User" : sessionUser.trim();
        }
        AppContext.getInstance().openDashboard(this, user);
    }

    private void jButton1ActionPerformed(java.awt.event.ActionEvent evt) {
        String passengerName = jTextField1.getText().trim();
        String phoneNumber = jTextField2.getText().trim();
        String transportType = String.valueOf(jComboBox1.getSelectedItem());
        String departure = jTextField3.getText().trim();
        String destination = jTextField4.getText().trim();
        String travelDate = jTextField5.getText().trim();
        String travelTime = jTextField6.getText().trim();

        if (passengerName.isEmpty() || phoneNumber.isEmpty()
                || departure.isEmpty() || destination.isEmpty()) {
            javax.swing.JOptionPane.showMessageDialog(this,
                    "Please fill in Passenger Name, Phone Number, Departure, and Destination.",
                    "Missing Booking Details",
                    javax.swing.JOptionPane.WARNING_MESSAGE);
            return;
        }

        int passengers = parsePassengerCount(true);
        if (passengers <= 0) {
            return;
        }

        int unitFareRwf = getUnitFareRwf();
        int totalFare = passengers * unitFareRwf;
        String formattedTotal = String.format("%,d RWF", totalFare);
        jTextField9.setText(formattedTotal);

        int bookingId = saveBookingToDatabase(
                passengerName, phoneNumber, transportType,
                departure, destination, travelDate, travelTime,
                passengers, totalFare
        );
        if (bookingId < 0) {
            return;
        }

        String summary = "Booking Saved & Confirmed!\n\n"
                + (bookingId > 0 ? "Booking ID  : BK-" + bookingId + "\n" : "")
                + "Passenger   : " + passengerName + "\n"
                + "Phone       : " + phoneNumber + "\n"
                + "Transport   : " + transportType + "\n"
                + "Route       : " + departure + " -> " + destination + "\n"
                + (travelDate.isEmpty() ? "" : "Date        : " + travelDate + "\n")
                + (travelTime.isEmpty() ? "" : "Time        : " + travelTime + "\n")
                + "Passengers  : " + passengers + "\n"
                + "Unit Fare   : " + String.format("%,d RWF", unitFareRwf) + "\n"
                + "Total Price : " + formattedTotal;

        javax.swing.JOptionPane.showMessageDialog(this,
                summary,
                "Booking Confirmation",
                javax.swing.JOptionPane.INFORMATION_MESSAGE);

        AppContext context = AppContext.getInstance();
        String currentRole = context.getCurrentRole();
        context.setSession(passengerName, currentRole);

        paymentform payFrame = new paymentform(
                bookingId > 0 ? bookingId : null,
                totalFare,
                this
        );
        payFrame.setLocationRelativeTo(this);
        payFrame.setVisible(true);
        this.setVisible(false);
    }

    private void jButton5ActionPerformed(java.awt.event.ActionEvent evt) {
        activeRouteFareRwf = -1;
        jTextField1.setText("");
        jTextField2.setText("");
        jTextField3.setText("");
        jTextField4.setText("");
        jTextField5.setText("");
        jTextField6.setText("");
        jTextField8.setText("");
        jComboBox1.setSelectedIndex(0);
        recalculateTotalPrice();
    }

    /**
     * @param args the command line arguments
     */
    public static void main(String args[]) {
        try {
            for (javax.swing.UIManager.LookAndFeelInfo info : javax.swing.UIManager.getInstalledLookAndFeels()) {
                if ("Nimbus".equals(info.getName())) {
                    javax.swing.UIManager.setLookAndFeel(info.getClassName());
                    break;
                }
            }
        } catch (ReflectiveOperationException | javax.swing.UnsupportedLookAndFeelException ex) {
            logger.log(java.util.logging.Level.SEVERE, null, ex);
        }

        java.awt.EventQueue.invokeLater(() -> new bookingform().setVisible(true));
    }

    // Variables declaration - do not modify
    private javax.swing.JButton jButton1;
    private javax.swing.JButton jButton2;
    private javax.swing.JButton jButton3;
    private javax.swing.JButton jButton5;
    private javax.swing.JComboBox<String> jComboBox1;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel10;
    private javax.swing.JLabel jLabel11;
    private javax.swing.JLabel jLabel12;
    private javax.swing.JLabel jLabel13;
    private javax.swing.JLabel jLabel15;
    private javax.swing.JLabel jLabel16;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JLabel jLabel3;
    private javax.swing.JLabel jLabel4;
    private javax.swing.JLabel jLabel5;
    private javax.swing.JLabel jLabel6;
    private javax.swing.JLabel jLabel7;
    private javax.swing.JLabel jLabel8;
    private javax.swing.JLabel jLabel9;
    private javax.swing.JTextField jTextField1;
    private javax.swing.JTextField jTextField2;
    private javax.swing.JTextField jTextField3;
    private javax.swing.JTextField jTextField4;
    private javax.swing.JTextField jTextField5;
    private javax.swing.JTextField jTextField6;
    private javax.swing.JTextField jTextField8;
    private javax.swing.JTextField jTextField9;
    // End of variables declaration
}