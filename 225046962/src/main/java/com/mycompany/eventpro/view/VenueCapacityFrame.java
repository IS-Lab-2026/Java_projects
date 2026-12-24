package com.mycompany.eventpro.view;

import com.mycompany.eventpro.controller.BookingConflictChecker;
import com.mycompany.eventpro.controller.BookingController;
import com.mycompany.eventpro.model.BookingData;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 *
 * @author D amour
 */
public class VenueCapacityFrame extends javax.swing.JFrame {

    private MainDashboard dashboard;
    private BookingData bookingData;
    private javax.swing.JLabel lblBookingStatus;

    private boolean hasViewedAvailableHours = false;
    private String lastCheckedHall = "";

    private static final String[] ALL_HALL_TIERS = {
        "Small Hall (Cap: 100) - 150,000 RWF/day",
        "Medium Conference Hall (Cap: 250) - 350,000 RWF/day",
        "Large Convention Hall (Cap: 600) - 750,000 RWF/day",
        "Grand Arena (Cap: 1200) - 1,400,000 RWF/day"
    };

    private int getSelectedHallId() {
        return switch (cmbVenue.getSelectedIndex()) {
            case 0 -> 1; // Small Hall
            case 1 -> 2; // Medium Conference Hall
            case 2 -> 3; // Large Convention Hall
            case 3 -> 4; // Grand Arena
            default -> 0;
        };
    }

    private int getHallIdForVenueName(String venueName) {
        if (venueName == null) {
            return 0;
        }
        String normalized = BookingConflictChecker.normalizeVenueName(venueName).toLowerCase();
        return switch (normalized) {
            case "small hall" -> 1;
            case "medium conference hall" -> 2;
            case "large convention hall" -> 3;
            case "grand arena" -> 4;
            default -> 0;
        };
    }
    private static final int[] ALL_HALL_CAPACITIES = {100, 250, 600, 1200};

    public VenueCapacityFrame() {
        initComponents();
        groupLayoutButtons();
        updateCapacityCheck();
        setLocationRelativeTo(null);
    }

    public VenueCapacityFrame(MainDashboard dashboard) {
        initComponents();
        this.dashboard = dashboard;
        this.bookingData = (dashboard != null) ? dashboard.sharedData : new BookingData();
        groupLayoutButtons();
        if (this.bookingData != null) {
            txtExpectedGuests.setText(String.valueOf(this.bookingData.expectedGuests));
            txtExpectedGuests.setEditable(false);
        }
        updateCapacityCheck();
        setLocationRelativeTo(null);
    }

    public VenueCapacityFrame(BookingData data) {
        initComponents();
        this.bookingData = data;
        groupLayoutButtons();
        if (this.bookingData != null) {
            txtExpectedGuests.setText(String.valueOf(this.bookingData.expectedGuests));
            txtExpectedGuests.setEditable(false);
        }
        updateCapacityCheck();
        setLocationRelativeTo(null);
    }

    private void groupLayoutButtons() {
        javax.swing.ButtonGroup bg = new javax.swing.ButtonGroup();
        bg.add(rdoTheater);
        bg.add(rdoClassroom);
        bg.add(rdoBanquet);
        bg.add(rdoUShape);
        rdoTheater.setSelected(true);
    }

    private int getSelectedVenueMaxCapacity() {
        return switch (cmbVenue.getSelectedIndex()) {
            case 0 -> 100;
            case 1 -> 250;
            case 2 -> 600;
            case 3 -> 1200;
            default -> 0;
        };
    }

    private String getSelectedSeatingLayout() {
        if (rdoBanquet.isSelected()) {
            return "Banquet";
        }
        if (rdoClassroom.isSelected()) {
            return "Classroom / VIP";
        }
        if (rdoUShape.isSelected()) {
            return "U-Shape";
        }
        return "Theater";
    }

    private String getSelectedVenueName() {
        Object item = cmbVenue.getSelectedItem();
        return item == null ? "" : item.toString().split(" \\(")[0];
    }

    private List<LocalDate> getDatesToCheck(BookingData data) {
        List<LocalDate> dates = new ArrayList<>();
        if (data != null && data.selectedEventDates != null && !data.selectedEventDates.isEmpty()) {
            dates.addAll(data.selectedEventDates);
        } else if (data != null && data.eventDate != null) {
            dates.add(data.eventDate);
        } else {
            dates.add(LocalDate.now());
        }
        return dates;
    }

    private String getVenueForDate(BookingData data, LocalDate d, String selectedVenue) {
        if (data != null && d != null && data.dailyVenues != null && data.dailyVenues.containsKey(d)) {
            String mapped = data.dailyVenues.get(d);
            if (mapped != null && !mapped.isBlank()) {
                return mapped;
            }
        }
        return selectedVenue;
    }

    private int[] getHoursForDate(BookingData data, LocalDate d) {
        if (data != null && d != null && data.dailyHourRanges != null && data.dailyHourRanges.containsKey(d)) {
            int[] range = data.dailyHourRanges.get(d);
            if (range != null && range.length >= 2) {
                return range;
            }
        }
        int s = (data != null && data.startHour > 0) ? data.startHour : 6;
        int e = (data != null && data.endHour > s) ? data.endHour : 22;
        return new int[]{s, e};
    }

    private String formatWindow(int start, int end) {
        return BookingController.formatHour(start) + " - " + BookingController.formatHour(end);
    }

   private List<String> formatAvailableHoursForVenue(
            String venue, LocalDate date, int open, int close) {
        int hallId = getHallIdForVenueName(venue);
        List<BookingConflictChecker.BookedSlot> bookedSlots = (hallId > 0)
                ? BookingConflictChecker.getBookedSlots(hallId, date)
                : BookingConflictChecker.getBookedSlots(venue, date);

        List<String> free = new ArrayList<>();
        int cursor = open;
        if (bookedSlots != null) {
            List<BookingConflictChecker.BookedSlot> slots = new ArrayList<>(bookedSlots);
            slots.sort((a, b) -> Integer.compare(a.startHour, b.startHour));
            for (BookingConflictChecker.BookedSlot s : slots) {
                if (s.startHour > cursor && cursor < close) {
                    free.add(formatWindow(cursor, Math.min(s.startHour, close)));
                }
                cursor = Math.max(cursor, s.blockedEndHour());
            }
        }
        if (cursor < close) {
            free.add(formatWindow(cursor, close));
        }
        return free;
    }

    private String buildAllRemainingHallsSummary(
            List<LocalDate> dates, String selectedVenue, int guests) {
        int buffer = (bookingData != null && bookingData.bufferHours > 0)
                ? bookingData.bufferHours : 1;
        StringBuilder sb = new StringBuilder("OTHER HALLS & AVAILABLE HOURS:\n");

        for (LocalDate d : dates) {
            sb.append("\nDate ").append(d).append(":\n");
            boolean anyAlternative = false;

            for (int i = 0; i < ALL_HALL_TIERS.length; i++) {
                String fullTier = ALL_HALL_TIERS[i];
                String name = fullTier.split(" \\(")[0];
                int cap = ALL_HALL_CAPACITIES[i];

                if (name.equalsIgnoreCase(selectedVenue) || (guests > 0 && cap < guests)) {
                    continue;
                }

                int[] r = getHoursForDate(bookingData, d);
                List<BookingConflictChecker.BookedSlot> conflicts
                        = BookingConflictChecker.findConflicts(name, d, r[0], r[1], buffer);
                if (conflicts == null || conflicts.isEmpty()) {
                    anyAlternative = true;
                    List<String> windows = formatAvailableHoursForVenue(name, d, 6, 22);
                    sb.append("  • ").append(fullTier)
                            .append(" -> ").append(windows.isEmpty() ? "Available" : String.join(", ", windows))
                            .append("\n");
                }
            }

            if (!anyAlternative) {
                sb.append("  • No other suitable halls free at your times.\n");
            }

            List<String> sameHallWindows = formatAvailableHoursForVenue(selectedVenue, d, 6, 22);
            sb.append("  • Same Hall (").append(selectedVenue).append(") free hours: ")
                    .append(sameHallWindows.isEmpty() ? "None" : String.join(", ", sameHallWindows))
                    .append("\n");
        }
        return sb.toString();
    }
private boolean isSelectedDateAlreadyBooked() {
        BookingData data = (this.bookingData != null)
                ? this.bookingData
                : ((dashboard != null) ? dashboard.sharedData : null);
        int hallId = getSelectedHallId();
        String venueName = getSelectedVenueName();
        int bufferHours = (data != null && data.bufferHours > 0) ? data.bufferHours : 1;

        for (LocalDate d : getDatesToCheck(data)) {
            int dayHallId = (data != null && data.getHallIdForDate(d) > 0) ? data.getHallIdForDate(d) : hallId;
            int[] range = getHoursForDate(data, d);
            List<BookingConflictChecker.BookedSlot> conflicts = (dayHallId > 0)
                    ? BookingConflictChecker.findConflicts(dayHallId, d, range[0], range[1], bufferHours)
                    : BookingConflictChecker.findConflicts(venueName, d, range[0], range[1], bufferHours);
            if (conflicts != null && !conflicts.isEmpty()) {
                return true;
            }
        }
        return false;
    }

    private void showReadOnlyAvailabilityDialog() {
        String venueName = getSelectedVenueName();
        BookingData data = (this.bookingData != null)
                ? this.bookingData
                : ((dashboard != null) ? dashboard.sharedData : null);
        List<LocalDate> dates = getDatesToCheck(data);

        javax.swing.JTextArea area = new javax.swing.JTextArea(15, 50);
        area.setEditable(false);
        area.setFocusable(false);
        area.setFont(new java.awt.Font("Monospaced", java.awt.Font.PLAIN, 12));

        StringBuilder sb = new StringBuilder();
        sb.append("READ-ONLY SCHEDULE & BOOKED HOURS\n");
        sb.append("Venue: ").append(venueName).append("\n");
        sb.append("====================================================\n\n");

        for (LocalDate d : dates) {
            sb.append("Date: ").append(d).append("\n");
            List<BookingConflictChecker.BookedSlot> booked
                    = BookingConflictChecker.getBookedSlots(venueName, d);
            if (booked == null || booked.isEmpty()) {
                sb.append("  Booked: None\n");
            } else {
                for (BookingConflictChecker.BookedSlot s : booked) {
                    sb.append("  Booked: ")
                            .append(BookingController.formatHour(s.startHour))
                            .append(" - ")
                            .append(BookingController.formatHour(s.endHour))
                            .append(" (Prep until ")
                            .append(BookingController.formatHour(s.blockedEndHour()))
                            .append(")\n");
                }
            }
            List<String> freeWindows = formatAvailableHoursForVenue(venueName, d, 6, 22);
            sb.append("  Available (06:00 - 22:00): ")
                    .append(freeWindows.isEmpty() ? "None (Fully Booked)" : String.join(", ", freeWindows))
                    .append("\n\n");
        }

        area.setText(sb.toString());
        area.setCaretPosition(0);

        javax.swing.JOptionPane.showMessageDialog(
                this,
                new javax.swing.JScrollPane(area),
                "Available & Booked Hours (Read-Only)",
                javax.swing.JOptionPane.INFORMATION_MESSAGE
        );

        hasViewedAvailableHours = true;
        lastCheckedHall = venueName;
    }

    private void updateCapacityCheck() {
        int maxCapacity = getSelectedVenueMaxCapacity();
        int expectedGuests = (bookingData != null) ? bookingData.expectedGuests : 0;

        sldCapacity.setMinimum(0);
        sldCapacity.setMaximum(1200);
        sldCapacity.setValue(Math.min(Math.max(expectedGuests, 0), 1200));

        java.awt.Color hallTint = switch (cmbVenue.getSelectedIndex()) {
            case 0 -> new java.awt.Color(219, 238, 255);
            case 1 -> new java.awt.Color(220, 247, 229);
            case 2 -> new java.awt.Color(255, 243, 205);
            case 3 -> new java.awt.Color(238, 224, 255);
            default -> new java.awt.Color(235, 235, 235);
        };
        cmbVenue.setBackground(hallTint);
        sldCapacity.setBackground(hallTint);

        lblCapacityStatus.setOpaque(false);
        lblCapacityStatus.setBorder(null);

        String capText;
        String capBgHex;
        String capFgHex = "#ffffff";

        if (maxCapacity <= 0) {
            capText = "[SELECT VENUE] Guests: " + expectedGuests;
            capBgHex = "#fef08a";
            capFgHex = "#5c3d00";
        } else if (expectedGuests <= 0) {
            capText = "[READY] Max Capacity: " + maxCapacity;
            capBgHex = "#e5e7eb";
            capFgHex = "#111827";
        } else if (expectedGuests > maxCapacity) {
            capText = "[OVER CAPACITY] " + expectedGuests + " / " + maxCapacity;
            capBgHex = "#dc2626";
        } else {
            capText = "[FITS VENUE] " + expectedGuests + " / " + maxCapacity;
            capBgHex = switch (cmbVenue.getSelectedIndex()) {
                case 0 -> "#0284c7"; // Small Hall (ID 1)
                case 1 -> "#0d9488"; // Medium Conference Hall (ID 2)
                case 2 -> "#7c3aed"; // Large Convention Hall (ID 3)
                case 3 -> "#c026d3"; // Grand Arena (ID 4)
                default -> "#2563eb";
            };
        }

        lblCapacityStatus.setBackground(java.awt.Color.decode(capBgHex));
        lblCapacityStatus.setForeground(java.awt.Color.decode(capFgHex));
        lblCapacityStatus.setText(capText);

        refreshHallBookingBadge();
    }
 private void refreshHallBookingBadge() {
        int selectedHallId = getSelectedHallId();
        String venueName = getSelectedVenueName();
        BookingData data = (this.bookingData != null)
                ? this.bookingData
                : ((dashboard != null) ? dashboard.sharedData : null);

        String capText = lblCapacityStatus.getText();
        int pipeIdx = capText.indexOf(" | ");
        if (pipeIdx > 0) {
            capText = capText.substring(0, pipeIdx);
        }
        java.awt.Color capBg = lblCapacityStatus.getBackground();
        java.awt.Color capFg = lblCapacityStatus.getForeground();
        String capBgHex = String.format("#%02x%02x%02x", capBg.getRed(), capBg.getGreen(), capBg.getBlue());
        String capFgHex = String.format("#%02x%02x%02x", capFg.getRed(), capFg.getGreen(), capFg.getBlue());

        String statusText = "AVAILABLE";
        String statusBgHex = "#15803d";
        String statusFgHex = "#ffffff";

        if (data != null) {
            int resolvedHallId = resolveHallIdFromTable(selectedHallId, venueName);
            int bufferHours = Math.max(1, data.bufferHours);
            boolean hasConfirmed = false;
            boolean hasPending = false;

            String sql = """
                    SELECT b.status, b.start_hour, b.end_hour
                    FROM bookings b
                    LEFT JOIN halls h ON h.id = b.hall_id
                    WHERE (b.hall_id = ? OR (b.hall_id = 0 AND LOWER(TRIM(b.venue_name)) = LOWER(TRIM(?))))
                      AND b.event_date = ?
                      AND b.status IN ('CONFIRMED', 'PENDING')
                      AND (b.expires_at IS NULL OR b.expires_at > CURRENT_TIMESTAMP)
                    """;

            for (LocalDate d : getDatesToCheck(data)) {
                if (d == null) {
                    continue;
                }
                int[] range = getHoursForDate(data, d);
                int reqStart = range[0];
                int reqEnd = range[1];

                try (java.sql.Connection conn = com.mycompany.eventpro.controller.DBConnection.getConnection();
                     java.sql.PreparedStatement ps = conn.prepareStatement(sql)) {
                    ps.setInt(1, resolvedHallId);
                    ps.setString(2, venueName);
                    ps.setDate(3, java.sql.Date.valueOf(d));
                    try (java.sql.ResultSet rs = ps.executeQuery()) {
                        while (rs.next()) {
                            String st = rs.getString("status");
                            int start = rs.getInt("start_hour");
                            int end = rs.getInt("end_hour");
                            int blockedEnd = Math.min(24, end + bufferHours);
                            if (reqStart < blockedEnd && reqEnd > start) {
                                if ("CONFIRMED".equalsIgnoreCase(st)) {
                                    hasConfirmed = true;
                                } else if ("PENDING".equalsIgnoreCase(st)) {
                                    hasPending = true;
                                }
                            }
                        }
                    }
                } catch (java.sql.SQLException ex) {
                    java.util.logging.Logger.getLogger(VenueCapacityFrame.class.getName())
                            .log(java.util.logging.Level.WARNING, null, ex);
                }

                if (hasConfirmed) {
                    break;
                }
            }

            if (hasConfirmed) {
                statusText = "BOOKED";
                statusBgHex = "#b91c1c";
            } else if (hasPending) {
                statusText = "PENDING";
                statusBgHex = "#d97706";
            }
        }

        lblCapacityStatus.setOpaque(false);
        lblCapacityStatus.setBorder(null);
        lblCapacityStatus.setText(
                "<html>"
                + "<span style='background-color:" + capBgHex + "; color:" + capFgHex
                + "; padding:4px 8px; border:1px solid #333333;'><b>" + capText + "</b></span>"
                + "&nbsp;&nbsp;"
                + "<span style='background-color:" + statusBgHex + "; color:" + statusFgHex
                + "; padding:4px 8px; border:1px solid #333333;'><b>" + statusText + "</b></span>"
                + "</html>"
        );
        lblCapacityStatus.revalidate();
        lblCapacityStatus.repaint();
    }

    private int resolveHallIdFromTable(int fallbackHallId, String venueName) {
        if (venueName != null && !venueName.isBlank()) {
            String sql = "SELECT id FROM halls WHERE LOWER(TRIM(name)) = LOWER(TRIM(?)) LIMIT 1";
            try (java.sql.Connection conn = com.mycompany.eventpro.controller.DBConnection.getConnection();
                 java.sql.PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setString(1, venueName);
                try (java.sql.ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) {
                        return rs.getInt("id");
                    }
                }
            } catch (java.sql.SQLException ignored) {
            }
        }
        return fallbackHallId > 0 ? fallbackHallId : 1;
    }
    private boolean canProceedWithSelectedHall() {
        BookingData data = (this.bookingData != null)
                ? this.bookingData
                : ((dashboard != null) ? dashboard.sharedData : null);
        if (data == null) {
            return false;
        }

        int hallId = resolveHallIdFromTable(getSelectedHallId(), getSelectedVenueName());
        String venueName = getSelectedVenueName();
        int bufferHours = Math.max(1, data.bufferHours);

        String sql = """
                SELECT status, start_hour, end_hour
                FROM bookings
                WHERE (hall_id = ? OR (hall_id = 0 AND LOWER(TRIM(venue_name)) = LOWER(TRIM(?))))
                  AND event_date = ?
                  AND status IN ('CONFIRMED', 'PENDING')
                  AND (expires_at IS NULL OR expires_at > CURRENT_TIMESTAMP)
                """;

        for (java.time.LocalDate d : getDatesToCheck(data)) {
            if (d == null) {
                continue;
            }
            int[] range = getHoursForDate(data, d);
            int reqStart = range[0];
            int reqEnd = range[1];

            try (java.sql.Connection conn = com.mycompany.eventpro.controller.DBConnection.getConnection();
                 java.sql.PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setInt(1, hallId);
                ps.setString(2, venueName == null ? "" : venueName);
                ps.setDate(3, java.sql.Date.valueOf(d));

                try (java.sql.ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) {
                        int start = rs.getInt("start_hour");
                        int end = rs.getInt("end_hour");
                        int blockedEnd = Math.min(24, end + bufferHours);
                        if (reqStart < blockedEnd && reqEnd > start) {
                            String status = rs.getString("status");
                            javax.swing.JOptionPane.showMessageDialog(
                                    this,
                                    "Hall #" + hallId + " (" + venueName + ") is " + status
                                            + " on " + d + " (" + start + ":00-" + end + ":00, prep until " + blockedEnd + ":00).\n"
                                            + "Choose another hall or time slot to continue.",
                                    "Hall Not Available",
                                    javax.swing.JOptionPane.WARNING_MESSAGE
                            );
                            return false;
                        }
                    }
                }
            } catch (java.sql.SQLException ex) {
                javax.swing.JOptionPane.showMessageDialog(
                        this,
                        "Could not verify hall availability: " + ex.getMessage(),
                        "Database Error",
                        javax.swing.JOptionPane.ERROR_MESSAGE
                );
                return false;
            }
        }
        return true;
    }
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        lblTitle = new javax.swing.JLabel();
        lblVenue = new javax.swing.JLabel();
        cmbVenue = new javax.swing.JComboBox<>();
        lblLayout = new javax.swing.JLabel();
        rdoTheater = new javax.swing.JRadioButton();
        rdoBanquet = new javax.swing.JRadioButton();
        rdoClassroom = new javax.swing.JRadioButton();
        rdoUShape = new javax.swing.JRadioButton();
        lblGuestsTitle = new javax.swing.JLabel();
        txtExpectedGuests = new javax.swing.JTextField();
        lblCapacityCompare = new javax.swing.JLabel();
        sldCapacity = new javax.swing.JSlider();
        lblCapacityStatus = new javax.swing.JLabel();
        btnBack = new javax.swing.JButton();
        btnClear = new javax.swing.JButton();
        btnNext = new javax.swing.JButton();
        jButton1 = new javax.swing.JButton();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);
        setTitle("Venue & Capacity Check");

        lblTitle.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        lblTitle.setText("Venue & Capacity Check");

        lblVenue.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        lblVenue.setText("Veenue/ Hall Tier:");

        cmbVenue.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Small Hall (Cap: 100) - 150,000 RWF/day", "Medium Conference Hall (Cap: 250) - 350,000 RWF/day", "Large Convention Hall (Cap: 600) - 750,000 RWF/day", "Grand Arena (Cap: 1200) - 1,400,000 RWF/day" }));
        cmbVenue.setToolTipText("");
        cmbVenue.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                cmbVenueActionPerformed(evt);
            }
        });

        lblLayout.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        lblLayout.setText("Sitting Layout:");

        rdoTheater.setText("Theater");
        rdoTheater.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                rdoTheaterActionPerformed(evt);
            }
        });

        rdoBanquet.setText("Banquet");
        rdoBanquet.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                rdoBanquetActionPerformed(evt);
            }
        });

        rdoClassroom.setText("Classroom / VIP");
        rdoClassroom.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                rdoClassroomActionPerformed(evt);
            }
        });

        rdoUShape.setText("U-Shape");
        rdoUShape.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                rdoUShapeActionPerformed(evt);
            }
        });

        lblGuestsTitle.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        lblGuestsTitle.setText("Expected Guest f(From Step 1):");

        txtExpectedGuests.setEditable(false);
        txtExpectedGuests.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                txtExpectedGuestsActionPerformed(evt);
            }
        });

        lblCapacityCompare.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        lblCapacityCompare.setText("Max Capacity vs. Expected Guests");

        sldCapacity.setMajorTickSpacing(300);
        sldCapacity.setMaximum(1200);
        sldCapacity.setMinorTickSpacing(100);
        sldCapacity.setPaintLabels(true);
        sldCapacity.setPaintTicks(true);
        sldCapacity.setToolTipText("");
        sldCapacity.setEnabled(false);

        lblCapacityStatus.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        lblCapacityStatus.setText("Capacity status ready");
        lblCapacityStatus.setOpaque(true);

        btnBack.setBackground(new java.awt.Color(0, 153, 255));
        btnBack.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        btnBack.setText("Back");
        btnBack.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnBackActionPerformed(evt);
            }
        });

        btnClear.setBackground(new java.awt.Color(51, 204, 255));
        btnClear.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        btnClear.setText("clear");
        btnClear.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnClearActionPerformed(evt);
            }
        });

        btnNext.setBackground(new java.awt.Color(51, 255, 153));
        btnNext.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        btnNext.setText("Next: Equipment & Catering");
        btnNext.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnNextActionPerformed(evt);
            }
        });

        jButton1.setBackground(new java.awt.Color(204, 204, 255));
        jButton1.setText("Available");
        jButton1.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jButton1ActionPerformed(evt);
            }
        });

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, layout.createSequentialGroup()
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addComponent(lblTitle, javax.swing.GroupLayout.PREFERRED_SIZE, 216, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(128, 128, 128))
            .addGroup(layout.createSequentialGroup()
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(layout.createSequentialGroup()
                        .addGap(61, 61, 61)
                        .addComponent(lblGuestsTitle, javax.swing.GroupLayout.PREFERRED_SIZE, 203, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(41, 41, 41)
                        .addComponent(txtExpectedGuests, javax.swing.GroupLayout.PREFERRED_SIZE, 57, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addGroup(layout.createSequentialGroup()
                        .addGap(58, 58, 58)
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(lblCapacityCompare, javax.swing.GroupLayout.PREFERRED_SIZE, 288, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(sldCapacity, javax.swing.GroupLayout.PREFERRED_SIZE, 236, javax.swing.GroupLayout.PREFERRED_SIZE)))
                    .addGroup(layout.createSequentialGroup()
                        .addGap(39, 39, 39)
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addGroup(layout.createSequentialGroup()
                                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                                    .addComponent(rdoBanquet)
                                    .addGroup(layout.createSequentialGroup()
                                        .addComponent(lblLayout, javax.swing.GroupLayout.PREFERRED_SIZE, 92, javax.swing.GroupLayout.PREFERRED_SIZE)
                                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                        .addComponent(rdoTheater)))
                                .addGap(18, 18, 18)
                                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                    .addComponent(rdoClassroom)
                                    .addComponent(rdoUShape)))
                            .addGroup(layout.createSequentialGroup()
                                .addGap(98, 98, 98)
                                .addComponent(cmbVenue, javax.swing.GroupLayout.PREFERRED_SIZE, 235, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addGap(18, 18, 18)
                                .addComponent(jButton1))))
                    .addGroup(layout.createSequentialGroup()
                        .addContainerGap()
                        .addComponent(lblVenue, javax.swing.GroupLayout.PREFERRED_SIZE, 131, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addGroup(layout.createSequentialGroup()
                        .addGap(21, 21, 21)
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addGroup(layout.createSequentialGroup()
                                .addGap(6, 6, 6)
                                .addComponent(btnBack)
                                .addGap(32, 32, 32)
                                .addComponent(btnClear)
                                .addGap(55, 55, 55)
                                .addComponent(btnNext))
                            .addComponent(lblCapacityStatus))))
                .addContainerGap(94, Short.MAX_VALUE))
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(lblTitle, javax.swing.GroupLayout.PREFERRED_SIZE, 29, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(layout.createSequentialGroup()
                        .addGap(5, 5, 5)
                        .addComponent(lblVenue, javax.swing.GroupLayout.PREFERRED_SIZE, 36, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addGroup(layout.createSequentialGroup()
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(cmbVenue, javax.swing.GroupLayout.PREFERRED_SIZE, 31, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(jButton1))))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(lblLayout, javax.swing.GroupLayout.PREFERRED_SIZE, 28, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(rdoTheater)
                    .addComponent(rdoClassroom, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(rdoBanquet)
                    .addComponent(rdoUShape))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(lblGuestsTitle, javax.swing.GroupLayout.PREFERRED_SIZE, 31, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(txtExpectedGuests, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(lblCapacityCompare)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(sldCapacity, javax.swing.GroupLayout.PREFERRED_SIZE, 42, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(lblCapacityStatus, javax.swing.GroupLayout.PREFERRED_SIZE, 27, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(15, 15, 15)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(btnBack)
                    .addComponent(btnClear)
                    .addComponent(btnNext))
                .addGap(98, 98, 98))
        );

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void cmbVenueActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_cmbVenueActionPerformed
     hasViewedAvailableHours = false;
        lastCheckedHall = "";
        if (bookingData != null) {
            bookingData.hallId = getSelectedHallId();
            bookingData.venueName = getSelectedVenueName();
        }
        updateCapacityCheck(); // TODO add your handling code here:
    }//GEN-LAST:event_cmbVenueActionPerformed

    private void rdoBanquetActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_rdoBanquetActionPerformed
    updateCapacityCheck();    // TODO add your handling code here:
    }//GEN-LAST:event_rdoBanquetActionPerformed

    private void rdoClassroomActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_rdoClassroomActionPerformed
       updateCapacityCheck(); // TODO add your handling code here:
    }//GEN-LAST:event_rdoClassroomActionPerformed

    private void rdoTheaterActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_rdoTheaterActionPerformed
      updateCapacityCheck();  // TODO add your handling code here:
    }//GEN-LAST:event_rdoTheaterActionPerformed

    private void txtExpectedGuestsActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtExpectedGuestsActionPerformed
   updateCapacityCheck();    // TODO add your handling code here:
    }//GEN-LAST:event_txtExpectedGuestsActionPerformed

    private void rdoUShapeActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_rdoUShapeActionPerformed
     updateCapacityCheck();   // TODO add your handling code here:
    }//GEN-LAST:event_rdoUShapeActionPerformed

    private void btnNextActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnNextActionPerformed
 if (!canProceedWithSelectedHall()) {
    return;
}
        String selectedVenue = getSelectedVenueName();
        int selectedHallId = getSelectedHallId();
        boolean needsScheduleCheck = !hasViewedAvailableHours || !selectedVenue.equals(lastCheckedHall);

        if (isSelectedDateAlreadyBooked() || needsScheduleCheck) {
            javax.swing.JOptionPane.showMessageDialog(
                    this,
                    "Please click \"Available\" to view available and booked hours (read-only) for \""
                            + selectedVenue + "\" before continuing.",
                    "View Available Hours Required",
                    javax.swing.JOptionPane.WARNING_MESSAGE
            );
            return;
        }

        int maxCap = getSelectedVenueMaxCapacity();
        if (maxCap <= 0) {
            javax.swing.JOptionPane.showMessageDialog(
                    this,
                    "Please select a valid venue/hall tier.",
                    "Invalid Venue",
                    javax.swing.JOptionPane.WARNING_MESSAGE
            );
            return;
        }

        BookingData data = (this.bookingData != null) ? this.bookingData : new BookingData();
        int guests = data.expectedGuests;
        if (guests > maxCap) {
            javax.swing.JOptionPane.showMessageDialog(
                    this,
                    "Expected guests (" + guests + ") exceed capacity (" + maxCap
                            + "). Please choose a larger hall.",
                    "Capacity Exceeded",
                    javax.swing.JOptionPane.WARNING_MESSAGE
            );
            return;
        }

        int bufferHours = (data.bufferHours > 0) ? data.bufferHours : 1;
        List<LocalDate> datesToCheck = getDatesToCheck(data);
        StringBuilder conflictDetails = new StringBuilder();

        for (LocalDate d : datesToCheck) {
            String dayVenue = getVenueForDate(data, d, selectedVenue);
            int dayHallId = (data.dailyHallIds != null && data.dailyHallIds.containsKey(d))
                    ? data.dailyHallIds.get(d)
                    : getHallIdForVenueName(dayVenue);
            if (dayHallId <= 0) {
                dayHallId = selectedHallId;
            }
            int[] range = getHoursForDate(data, d);

            if (range[1] <= range[0]) {
                javax.swing.JOptionPane.showMessageDialog(
                        this,
                        "End hour must be after start hour on " + d + ".",
                        "Invalid Time Range",
                        javax.swing.JOptionPane.WARNING_MESSAGE
                );
                return;
            }

            List<BookingConflictChecker.BookedSlot> conflicts = (dayHallId > 0)
                    ? BookingConflictChecker.findConflicts(dayHallId, d, range[0], range[1], bufferHours)
                    : BookingConflictChecker.findConflicts(dayVenue, d, range[0], range[1], bufferHours);
            if (conflicts != null) {
                for (BookingConflictChecker.BookedSlot c : conflicts) {
                    conflictDetails.append("• ").append(d)
                            .append(" [").append(dayVenue).append("] Booked ")
                            .append(formatWindow(c.startHour, c.endHour))
                            .append(" (Prep until ")
                            .append(BookingController.formatHour(c.blockedEndHour()))
                            .append(")\n");
                }
            }
        }

        if (conflictDetails.length() > 0) {
            javax.swing.JTextArea popupArea = new javax.swing.JTextArea(
                    "Cannot proceed — overlapping booking detected:\n\n"
                            + conflictDetails + "\n"
                            + buildAllRemainingHallsSummary(datesToCheck, selectedVenue, guests)
            );
            popupArea.setEditable(false);
            popupArea.setLineWrap(true);
            popupArea.setWrapStyleWord(true);
            popupArea.setColumns(48);
            popupArea.setRows(16);

            javax.swing.JOptionPane.showMessageDialog(
                    this,
                    new javax.swing.JScrollPane(popupArea),
                    "Hall Time Conflict & Available Halls",
                    javax.swing.JOptionPane.WARNING_MESSAGE
            );
            return;
        }

        data.hallId = selectedHallId;
        data.venueName = selectedVenue;
        for (LocalDate d : datesToCheck) {
            data.setHallForDate(d, selectedHallId, selectedVenue);
        }
        data.seatingLayout = getSelectedSeatingLayout();
        data.venueCapacity = maxCap;
        data.venueDailyRate = switch (cmbVenue.getSelectedIndex()) {
            case 0 -> 150_000.0;
            case 1 -> 350_000.0;
            case 2 -> 750_000.0;
            case 3 -> 1_400_000.0;
            default -> 0.0;
        };
        data.bufferHours = bufferHours;
        this.bookingData = data;

        if (dashboard != null) {
            dashboard.showScreen(new EquipmentCateringFrame(dashboard), 3);
        } else {
            new EquipmentCateringFrame(data).setVisible(true);
            dispose();
        }    }//GEN-LAST:event_btnNextActionPerformed

    private void btnBackActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnBackActionPerformed
   BookingData data = (dashboard != null)
                ? dashboard.sharedData
                : ((this.bookingData != null) ? this.bookingData : (this.bookingData = new BookingData()));

        String selectedVenue = getSelectedVenueName();
        if (selectedVenue != null && !selectedVenue.isBlank()) {
            data.hallId = getSelectedHallId();
            data.venueName = selectedVenue;
            data.seatingLayout = getSelectedSeatingLayout();
            data.venueCapacity = getSelectedVenueMaxCapacity();
        }

        if (dashboard != null) {
            Event_Profile previous = new Event_Profile(dashboard);
            dashboard.showScreen(previous, 1);
        } else {
            Event_Profile previous = new Event_Profile(data);
            previous.setLocationRelativeTo(this);
            previous.setVisible(true);
            dispose();
        }
    
    }//GEN-LAST:event_btnBackActionPerformed

    private void btnClearActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnClearActionPerformed
 if (cmbVenue.getItemCount() > 0) {
            cmbVenue.setSelectedIndex(0);
        }
        rdoTheater.setSelected(true);
        hasViewedAvailableHours = false;
        lastCheckedHall = "";
        if (bookingData != null) {
            bookingData.hallId = getSelectedHallId();
            bookingData.venueName = getSelectedVenueName();
        }
        updateCapacityCheck();
    }//GEN-LAST:event_btnClearActionPerformed

    private void jButton1ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton1ActionPerformed
showReadOnlyAvailabilityDialog();        // TODO add your handling code here:
    }//GEN-LAST:event_jButton1ActionPerformed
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
        } catch (ClassNotFoundException | InstantiationException | IllegalAccessException | javax.swing.UnsupportedLookAndFeelException ex) {
            java.util.logging.Logger.getLogger(VenueCapacityFrame.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        }

        java.awt.EventQueue.invokeLater(() -> new VenueCapacityFrame().setVisible(true));
    }

  
                         
   
    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnBack;
    private javax.swing.JButton btnClear;
    private javax.swing.JButton btnNext;
    private javax.swing.JComboBox<String> cmbVenue;
    private javax.swing.JButton jButton1;
    private javax.swing.JLabel lblCapacityCompare;
    private javax.swing.JLabel lblCapacityStatus;
    private javax.swing.JLabel lblGuestsTitle;
    private javax.swing.JLabel lblLayout;
    private javax.swing.JLabel lblTitle;
    private javax.swing.JLabel lblVenue;
    private javax.swing.JRadioButton rdoBanquet;
    private javax.swing.JRadioButton rdoClassroom;
    private javax.swing.JRadioButton rdoTheater;
    private javax.swing.JRadioButton rdoUShape;
    private javax.swing.JSlider sldCapacity;
    private javax.swing.JTextField txtExpectedGuests;
    // End of variables declaration//GEN-END:variables
}