
package rw.medicarex;

import rw.medicarex.model.entity.Medication;
import rw.medicarex.model.entity.MedicationSchedule;
import rw.medicarex.model.entity.DoseHistoryRecord;
import rw.medicarex.controller.DoseController;

import rw.medicarex.controller.MedicationController;
import rw.medicarex.controller.ScheduleController;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;

import java.awt.*;
import java.sql.SQLException;
import java.time.LocalTime;
import java.time.format.DateTimeParseException;
import java.util.List;

public class DashboardFrame extends JFrame {

    // ==============================
    // COLORS AND LAYOUT
    // ==============================

    private final Color teal = new Color(18, 125, 119);
    private final Color navy = new Color(18, 43, 58);
    private final Color canvas = new Color(244, 248, 250);
    private final String userName;
    private final UserRole userRole;

    private final CardLayout cardLayout = new CardLayout();

    private final JPanel content = new JPanel(cardLayout);

    // ==============================
    // CONTROLLERS
    // ==============================

    private final MedicationController medicationController =
            new MedicationController();

    private final ScheduleController scheduleController =
            new ScheduleController();

    private final DoseController doseController = new DoseController();

    // ==============================
    // TABLE MODELS
    // ==============================

    private DefaultTableModel medicationModel;

    private DefaultTableModel scheduleModel;
    private DefaultTableModel historyModel;
    private DefaultTableModel stockModel;
    private JLabel registeredCountValue;
    private JLabel activeSchedulesValue;
    private JLabel missedCountValue;

    // ==============================
    // SCHEDULE COMPONENTS
    // ==============================

    private JComboBox<Medication> scheduleMedication;

    // ==============================
    // CONSTRUCTOR
    // ==============================

    public DashboardFrame(String userName, UserRole userRole) {

        this.userName = userName;
        this.userRole = userRole;
        setTitle("MediCareX | " + userRole.getDisplayName() + " Workspace");

        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        setSize(1240, 780);

        setMinimumSize(new Dimension(850, 580));

        setLocationRelativeTo(null);

        setLayout(new BorderLayout());

        add(buildSidebar(), BorderLayout.WEST);

        add(buildMainArea(), BorderLayout.CENTER);
        getContentPane().setBackground(canvas);

        // Load existing database records
        refreshMedications();

        loadMedicationOptions();

        refreshSchedules();
    }

    // ==============================
    // SIDEBAR
    // ==============================

    private JPanel buildSidebar() {
        JPanel side = new JPanel();
        side.setBackground(navy);
        side.setPreferredSize(new Dimension(246, 0));
        side.setBorder(new EmptyBorder(24, 16, 20, 16));
        side.setLayout(new BoxLayout(side, BoxLayout.Y_AXIS));

        JLabel brand = new JLabel("✚  MediCareX");
        brand.setForeground(Color.WHITE);
        brand.setFont(new Font("SansSerif", Font.BOLD, 25));
        brand.setBorder(new EmptyBorder(4, 8, 4, 0));
        side.add(brand);
        JLabel tagline = new JLabel("  MEDICATION CARE PLATFORM");
        tagline.setForeground(new Color(164, 193, 199));
        tagline.setFont(new Font("SansSerif", Font.BOLD, 9));
        tagline.setBorder(new EmptyBorder(5, 8, 28, 0));
        side.add(tagline);

        addNavButton(side, "Overview", "dashboard");
        if (userRole.canManageMedication()) addNavButton(side, "Medications", "medications");
        if (userRole.canManageSchedules()) addNavButton(side, "Schedules", "schedules");
        addNavButton(side, "Dose history", "history");
        if (userRole.canManageStock()) addNavButton(side, "Stock & refills", "stock");

        side.add(Box.createVerticalGlue());
        JLabel account = new JLabel("<html><font color='#A4C1C7'>SIGNED IN AS</font><br><font color='white'><b>"
                + userName + "</b></font><br><font color='#A4C1C7'>" + userRole.getDisplayName()
                + "</font></html>");
        account.setBorder(new EmptyBorder(12, 8, 16, 0));
        side.add(account);
        JButton logout = new JButton("Sign out  ↗");
        logout.setAlignmentX(Component.LEFT_ALIGNMENT);
        logout.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        logout.setForeground(Color.BLACK);
        logout.setBackground(new Color(38, 68, 82));
        logout.setFocusPainted(false);
        logout.setBorder(BorderFactory.createEmptyBorder(8, 12, 8, 12));
        logout.addActionListener(e -> {
            dispose();
            new LoginFrame().setVisible(true);
        });
        side.add(logout);
        return side;
    }

    // ==============================
    // NAVIGATION BUTTONS
    // ==============================

    private void addNavButton(
            JPanel side,
            String label,
            String card
    ) {

        JButton b = new JButton(label);

        b.setAlignmentX(Component.LEFT_ALIGNMENT);

        b.setMaximumSize(
                new Dimension(Integer.MAX_VALUE, 44)
        );

        b.setFocusPainted(false);

        b.setForeground(Color.BLACK);

        b.setBackground(navy);

        b.setBorder(
                BorderFactory.createEmptyBorder(
                        10, 12, 10, 10
                )
        );

        b.setHorizontalAlignment(
                SwingConstants.LEFT
        );

        b.addActionListener(
                e -> cardLayout.show(content, card)
        );

        side.add(b);

        side.add(
                Box.createVerticalStrut(6)
        );
    }

    // ==============================
    // MAIN AREA
    // ==============================

    private JPanel buildMainArea() {

        JPanel wrap = new JPanel(
                new BorderLayout()
        );

        wrap.setBackground(
                canvas
        );

        JPanel top = new JPanel(
                new BorderLayout()
        );

        top.setBackground(Color.WHITE);

        top.setBorder(
                new EmptyBorder(20, 28, 20, 28)
        );

        JLabel title = new JLabel("Good day, " + userName);


        title.setFont(
                new Font("SansSerif", Font.BOLD, 23)
        );

        top.add(title, BorderLayout.WEST);

        JLabel role = new JLabel(userRole.getDisplayName() + " workspace  •  MediCareX");

        role.setForeground(teal);

        top.add(role, BorderLayout.EAST);

        content.setBackground(
                canvas
        );

        content.add(
                buildDashboard(),
                "dashboard"
        );

        content.add(
                buildMedicationPage(),
                "medications"
        );

        content.add(
                buildSchedulePage(),
                "schedules"
        );

        content.add(buildHistoryPage(), "history");

        content.add(buildStockPage(), "stock");

        wrap.add(top, BorderLayout.NORTH);

        wrap.add(content, BorderLayout.CENTER);

        return wrap;
    }

    // ==============================
    // DASHBOARD PAGE
    // ==============================

    private JPanel buildDashboard() {

        JPanel p = new JPanel(
                new BorderLayout(16, 16)
        );

        p.setBorder(
                new EmptyBorder(25, 28, 25, 28)
        );

        p.setBackground(
                canvas
        );

        JPanel cards = new JPanel(
                new GridLayout(1, 3, 14, 14)
        );

        cards.setOpaque(false);

        registeredCountValue = new JLabel("0");
        activeSchedulesValue = new JLabel("0");
        missedCountValue = new JLabel("0");

        cards.add(statCard("Registered medications",
                registeredCountValue, "Stored in database"));
        cards.add(statCard("Active schedules",
                activeSchedulesValue, "Currently enabled"));
        cards.add(statCard("Missed doses",
                missedCountValue, "Needs caregiver review"));

        JPanel welcome = new JPanel(
                new BorderLayout()
        );

        welcome.setBackground(Color.WHITE);

        welcome.setBorder(
                new EmptyBorder(24, 24, 24, 24)
        );

        JLabel h = new JLabel("Your care operations, in one place");

        h.setFont(
                new Font("SansSerif", Font.BOLD, 21)
        );

        JLabel desc = new JLabel("<html><br>Monitor medication plans, review dose activity and keep care workflows organised.<br>"
                + "Choose a workspace section from the navigation to continue.</html>");

        desc.setFont(
                new Font("SansSerif", Font.PLAIN, 15)
        );

        welcome.add(h, BorderLayout.NORTH);

        welcome.add(desc, BorderLayout.CENTER);

        p.add(cards, BorderLayout.NORTH);

        p.add(welcome, BorderLayout.CENTER);

        return p;
    }

    // ==============================
    // DASHBOARD STAT CARDS
    // ==============================

    private JPanel statCard(
            String heading,
            JLabel v,
            String hint
    ) {

        JPanel c = new JPanel();

        c.setBackground(Color.WHITE);

        c.setBorder(
                new EmptyBorder(20, 20, 20, 20)
        );

        c.setLayout(
                new BoxLayout(c, BoxLayout.Y_AXIS)
        );

        JLabel h = new JLabel(heading);

        h.setForeground(Color.GRAY);

        v.setFont(
                new Font("SansSerif", Font.BOLD, 28)
        );

        v.setForeground(teal);

        JLabel t = new JLabel(hint);

        t.setForeground(Color.GRAY);

        c.add(h);

        c.add(Box.createVerticalStrut(12));

        c.add(v);

        c.add(Box.createVerticalStrut(8));

        c.add(t);

        return c;
    }

    // ==============================
    // MEDICATION REGISTRATION PAGE
    // ==============================

    private JPanel buildMedicationPage() {

        JPanel page = new JPanel(
                new BorderLayout(12, 12)
        );

        page.setBorder(
                new EmptyBorder(22, 24, 22, 24)
        );

        page.setBackground(
                canvas
        );

        JPanel form = new JPanel(
                new GridLayout(0, 2, 10, 9)
        );

        form.setBackground(Color.WHITE);

        form.setBorder(
                BorderFactory.createTitledBorder(
                        "Register medication"
                )
        );

        JTextField patientId = new JTextField("1");

        JTextField name = new JTextField();

        JTextField instructions = new JTextField();

        JTextField quantity = new JTextField("1");

        JTextField compartment = new JTextField("1");

        JTextField stock = new JTextField("30");

        JTextField threshold = new JTextField("5");

        addField(
                form,
                "Patient ID (create patient first)",
                patientId
        );

        addField(
                form,
                "Medication name",
                name
        );

        addField(
                form,
                "Instructions (as prescribed)",
                instructions
        );

        addField(
                form,
                "Quantity per scheduled dose",
                quantity
        );

        addField(
                form,
                "Compartment number",
                compartment
        );

        addField(
                form,
                "Current stock (units)",
                stock
        );

        addField(
                form,
                "Refill alert threshold",
                threshold
        );

        JButton save = new JButton(
                "Save medication"
        );

        save.setBackground(teal);

        save.setForeground(Color.WHITE);

        save.addActionListener(e -> {

            try {

                Medication m = new Medication(

                        Integer.parseInt(
                                patientId.getText().trim()
                        ),

                        name.getText().trim(),

                        instructions.getText().trim(),

                        Integer.parseInt(
                                quantity.getText().trim()
                        ),

                        Integer.parseInt(
                                compartment.getText().trim()
                        ),

                        Integer.parseInt(
                                stock.getText().trim()
                        ),

                        Integer.parseInt(
                                threshold.getText().trim()
                        )
                );

                String result =
                        medicationController.registerMedication(m);

                JOptionPane.showMessageDialog(
                        this,
                        result
                );

                if (result.equals(
                        "Medication registered successfully."
                )) {

                    name.setText("");

                    instructions.setText("");

                    refreshMedications();

                    loadMedicationOptions();

                    refreshSchedules();
                }

            } catch (NumberFormatException ex) {

                JOptionPane.showMessageDialog(
                        this,
                        "Patient ID, quantity, compartment, "
                        + "stock and threshold must be whole numbers."
                );
            }
        });

        JPanel formWrap = new JPanel(
                new BorderLayout(8, 8)
        );

        formWrap.setOpaque(false);

        formWrap.add(
                form,
                BorderLayout.CENTER
        );

        JPanel action = new JPanel(
                new FlowLayout(FlowLayout.RIGHT)
        );

        action.setOpaque(false);

        action.add(save);

        formWrap.add(
                action,
                BorderLayout.SOUTH
        );

        // Medication table

        medicationModel = new DefaultTableModel(

                new Object[]{
                    "ID",
                    "Patient",
                    "Medication",
                    "Qty / dose",
                    "Compartment",
                    "Stock"
                },

                0

        ) {

            @Override
            public boolean isCellEditable(
                    int row,
                    int column
            ) {

                return false;
            }
        };

        JTable table = new JTable(
                medicationModel
        );

        table.setRowHeight(30);

        JScrollPane scroll = new JScrollPane(
                table
        );

        scroll.setBorder(
                BorderFactory.createTitledBorder(
                        "Registered medications"
                )
        );

        page.add(
                formWrap,
                BorderLayout.NORTH
        );

        page.add(
                scroll,
                BorderLayout.CENTER
        );

        return page;
    }

    // ==============================
    // COMMON FORM FIELD METHOD
    // Accepts JTextField and JComboBox
    // ==============================

    private void addField(
            JPanel panel,
            String label,
            Component field
    ) {

        panel.add(
                new JLabel(label)
        );

        panel.add(field);
    }

    // ==============================
    // DOSE HISTORY / CAREGIVER MONITORING
    // ==============================

    private JPanel buildHistoryPage() {
        JPanel page = new JPanel(new BorderLayout(10, 10));
        page.setBorder(new EmptyBorder(24, 24, 24, 24));
        page.setBackground(new Color(246, 249, 249));

        historyModel = new DefaultTableModel(new Object[]{
            "Medication", "Scheduled date", "Scheduled time",
            "Status", "Confirmed at"
        }, 0) {
            @Override public boolean isCellEditable(int row, int col) {
                return false;
            }
        };

        JTable table = new JTable(historyModel);
        table.setRowHeight(30);

        JButton refresh = new JButton("Refresh history");
        refresh.addActionListener(e -> refreshHistory());

        JLabel note = new JLabel(
            "Caregiver view: review reported dose confirmations and missed doses. "
            + "A confirmation is a patient report, not proof of physical collection."
        );

        JPanel top = new JPanel(new BorderLayout(8, 8));
        top.setOpaque(false);
        top.add(note, BorderLayout.CENTER);
        top.add(refresh, BorderLayout.EAST);

        page.add(top, BorderLayout.NORTH);
        page.add(new JScrollPane(table), BorderLayout.CENTER);
        refreshHistory();
        return page;
    }

    private void refreshHistory() {
        if (historyModel == null) return;
        historyModel.setRowCount(0);
        try {
            for (DoseHistoryRecord record : doseController.getHistory()) {
                historyModel.addRow(new Object[]{
                    record.getMedicationName(),
                    record.getScheduledDate(),
                    record.getScheduledTime(),
                    record.getStatus(),
                    record.getConfirmedAt() == null
                        ? "Not confirmed" : record.getConfirmedAt()
                });
            }
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this,
                "Could not load dose history: " + ex.getMessage());
        }
        updateDashboardStats();
    }

    // ==============================
    // STOCK AND REFILL MANAGEMENT
    // ==============================

    private JPanel buildStockPage() {
        JPanel page = new JPanel(new BorderLayout(10, 10));
        page.setBorder(new EmptyBorder(24, 24, 24, 24));
        page.setBackground(new Color(246, 249, 249));

        stockModel = new DefaultTableModel(new Object[]{
            "ID", "Medication", "Compartment", "Stock",
            "Refill threshold", "Stock status"
        }, 0) {
            @Override public boolean isCellEditable(int row, int col) {
                return false;
            }
        };

        JTable table = new JTable(stockModel);
        table.setRowHeight(30);

        JButton refresh = new JButton("Refresh stock");
        refresh.addActionListener(e -> refreshStock());

        JButton update = new JButton("Update selected stock");
        update.addActionListener(e -> {
            int row = table.getSelectedRow();
            if (row < 0) {
                JOptionPane.showMessageDialog(this,
                    "Select a medication first.");
                return;
            }

            int modelRow = table.convertRowIndexToModel(row);
            int medicationId = (Integer) stockModel.getValueAt(modelRow, 0);
            Object current = stockModel.getValueAt(modelRow, 3);

            String value = JOptionPane.showInputDialog(this,
                "Enter the new stock quantity:", current);
            if (value == null) return;

            try {
                int quantity = Integer.parseInt(value.trim());
                String result = medicationController.updateStock(
                    medicationId, quantity);
                JOptionPane.showMessageDialog(this, result);
                refreshStock();
                refreshMedications();
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(this,
                    "Stock quantity must be a whole number.");
            }
        });

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        actions.setOpaque(false);
        actions.add(refresh);
        actions.add(update);

        JLabel note = new JLabel(
            "Low stock is indicated when the current quantity is at or below the refill threshold."
        );

        JPanel top = new JPanel(new BorderLayout());
        top.setOpaque(false);
        top.add(note, BorderLayout.CENTER);
        top.add(actions, BorderLayout.EAST);

        page.add(top, BorderLayout.NORTH);
        page.add(new JScrollPane(table), BorderLayout.CENTER);
        refreshStock();
        return page;
    }

    private void refreshStock() {
        if (stockModel == null) return;
        stockModel.setRowCount(0);
        try {
            List<Medication> medications =
                    medicationController.getAllMedications();

            for (Medication m : medications) {
                String status = m.getStockQuantity() <= m.getRefillThreshold()
                        ? "REFILL REQUIRED" : "In stock";
                stockModel.addRow(new Object[]{
                    m.getId(), m.getName(), m.getCompartmentNumber(),
                    m.getStockQuantity(), m.getRefillThreshold(), status
                });
            }
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this,
                "Could not load stock: " + ex.getMessage());
        }
    }

    private void updateDashboardStats() {
        try {
            if (registeredCountValue != null) {
                registeredCountValue.setText(
                    String.valueOf(medicationController.getAllMedications().size()));
            }
            if (activeSchedulesValue != null) {
                int active = 0;
                for (MedicationSchedule schedule : scheduleController.getAllSchedules()) {
                    if (schedule.isActive()) active++;
                }
                activeSchedulesValue.setText(String.valueOf(active));
            }
            if (missedCountValue != null) {
                missedCountValue.setText(String.valueOf(doseController.getMissedCount()));
            }
        } catch (SQLException ex) {
            System.err.println("Could not refresh dashboard statistics: "
                    + ex.getMessage());
        }
    }

    // ==============================
    // REFRESH MEDICATION TABLE
    // ==============================

    private void refreshMedications() {

        if (medicationModel == null) {
            return;
        }

        medicationModel.setRowCount(0);

        try {

            List<Medication> list =
                    medicationController.getAllMedications();

            for (Medication m : list) {

                medicationModel.addRow(
                        new Object[]{

                            m.getId(),

                            m.getPatientId(),

                            m.getName(),

                            m.getQuantityPerDose(),

                            m.getCompartmentNumber(),

                            m.getStockQuantity()
                        }
                );
            }

        } catch (SQLException ex) {

            System.err.println(
                    "Database not connected: "
                    + ex.getMessage()
            );
        }

        updateDashboardStats();
    }

    // ==============================
    // SCHEDULE MANAGEMENT PAGE
    // ==============================

    private JPanel buildSchedulePage() {

        JPanel page = new JPanel(
                new BorderLayout(12, 12)
        );

        page.setBorder(
                new EmptyBorder(22, 24, 22, 24)
        );

        page.setBackground(
                canvas
        );

        // Schedule registration form

        JPanel form = new JPanel(
                new GridLayout(0, 2, 10, 10)
        );

        form.setBackground(Color.WHITE);

        form.setBorder(
                BorderFactory.createTitledBorder(
                        "Create medication schedule"
                )
        );

        scheduleMedication = new JComboBox<>();

        JTextField timeField = new JTextField("08:00");

        JTextField daysField = new JTextField("EVERY_DAY");

        addField(
                form,
                "Select medication",
                scheduleMedication
        );

        addField(
                form,
                "Scheduled time (HH:mm)",
                timeField
        );

        addField(
                form,
                "Days (EVERY_DAY or MON,TUE)",
                daysField
        );

        JButton save = new JButton(
                "Save schedule"
        );

        save.setBackground(teal);

        save.setForeground(Color.WHITE);

        save.addActionListener(e -> {

            try {

                Medication selected =
                        (Medication) scheduleMedication.getSelectedItem();

                if (selected == null) {

                    JOptionPane.showMessageDialog(
                            this,
                            "Register a medication before creating a schedule."
                    );

                    return;
                }

                LocalTime time =
                        LocalTime.parse(
                                timeField.getText().trim()
                        );

                MedicationSchedule schedule =
                        new MedicationSchedule(

                                selected.getId(),

                                time,

                                daysField.getText()
                                        .trim()
                                        .toUpperCase()
                        );

                scheduleController.createSchedule(
                        schedule
                );

                JOptionPane.showMessageDialog(
                        this,
                        "Medication schedule created successfully."
                );

                timeField.setText("08:00");

                refreshSchedules();

            } catch (DateTimeParseException ex) {

                JOptionPane.showMessageDialog(
                        this,
                        "Enter time using HH:mm format, "
                        + "for example 08:30."
                );

            } catch (IllegalArgumentException ex) {

                JOptionPane.showMessageDialog(
                        this,
                        ex.getMessage()
                );

            } catch (SQLException ex) {

                JOptionPane.showMessageDialog(
                        this,
                        "Database error: " + ex.getMessage()
                );
            }
        });

        JPanel formWrap = new JPanel(
                new BorderLayout(8, 8)
        );

        formWrap.setOpaque(false);

        formWrap.add(
                form,
                BorderLayout.CENTER
        );

        JPanel actions = new JPanel(
                new FlowLayout(FlowLayout.RIGHT)
        );

        actions.setOpaque(false);

        actions.add(save);

        formWrap.add(
                actions,
                BorderLayout.SOUTH
        );

        // Schedule table

        scheduleModel = new DefaultTableModel(

                new Object[]{

                    "Schedule ID",

                    "Medication",

                    "Time",

                    "Days",

                    "Status"
                },

                0

        ) {

            @Override
            public boolean isCellEditable(
                    int row,
                    int column
            ) {

                return false;
            }
        };

        JTable table = new JTable(
                scheduleModel
        );

        table.setRowHeight(30);

        JScrollPane scroll = new JScrollPane(
                table
        );

        scroll.setBorder(
                BorderFactory.createTitledBorder(
                        "Medication schedules"
                )
        );

        // Activate / deactivate selected schedule

        JButton changeStatus = new JButton(
                "Activate / Deactivate"
        );

        changeStatus.addActionListener(e -> {

            int row = table.getSelectedRow();

            if (row == -1) {

                JOptionPane.showMessageDialog(
                        this,
                        "Select a schedule first."
                );

                return;
            }

            try {

                int id = Integer.parseInt(

                        scheduleModel.getValueAt(
                                row,
                                0
                        ).toString()
                );

                String currentStatus =
                        scheduleModel.getValueAt(
                                row,
                                4
                        ).toString();

                boolean newStatus =
                        !currentStatus.equals("Active");

                scheduleController.changeScheduleStatus(
                        id,
                        newStatus
                );

                refreshSchedules();

            } catch (SQLException ex) {

                JOptionPane.showMessageDialog(
                        this,
                        "Database error: " + ex.getMessage()
                );
            }
        });

        JPanel bottom = new JPanel(
                new FlowLayout(FlowLayout.RIGHT)
        );

        bottom.setOpaque(false);

        bottom.add(changeStatus);

        JPanel tableArea = new JPanel(
                new BorderLayout(8, 8)
        );

        tableArea.setOpaque(false);

        tableArea.add(
                scroll,
                BorderLayout.CENTER
        );

        tableArea.add(
                bottom,
                BorderLayout.SOUTH
        );

        page.add(
                formWrap,
                BorderLayout.NORTH
        );

        page.add(
                tableArea,
                BorderLayout.CENTER
        );

        return page;
    }

    // ==============================
    // LOAD MEDICATION DROPDOWN
    // ==============================

    private void loadMedicationOptions() {

        if (scheduleMedication == null) {
            return;
        }

        scheduleMedication.removeAllItems();

        try {

            List<Medication> medications =
                    medicationController.getAllMedications();

            for (Medication medication : medications) {

                scheduleMedication.addItem(
                        medication
                );
            }

            scheduleMedication.setRenderer(

                    new DefaultListCellRenderer() {

                        @Override
                        public Component getListCellRendererComponent(

                                JList<?> list,

                                Object value,

                                int index,

                                boolean isSelected,

                                boolean cellHasFocus
                        ) {

                            super.getListCellRendererComponent(

                                    list,

                                    value,

                                    index,

                                    isSelected,

                                    cellHasFocus
                            );

                            if (value instanceof Medication) {

                                Medication m =
                                        (Medication) value;

                                setText(

                                        m.getName()
                                        + " (ID: "
                                        + m.getId()
                                        + ")"
                                );
                            }

                            return this;
                        }
                    }
            );

        } catch (SQLException ex) {

            JOptionPane.showMessageDialog(
                    this,
                    "Could not load medications: "
                    + ex.getMessage()
            );
        }
    }

    // ==============================
    // REFRESH SCHEDULE TABLE
    // ==============================

    private void refreshSchedules() {

        if (scheduleModel == null) {
            return;
        }

        scheduleModel.setRowCount(0);

        try {

            List<MedicationSchedule> schedules =
                    scheduleController.getAllSchedules();

            for (MedicationSchedule schedule : schedules) {

                scheduleModel.addRow(

                        new Object[]{

                            schedule.getScheduleId(),

                            schedule.getMedicationName(),

                            schedule.getScheduledTime(),

                            schedule.getDaysOfWeek(),

                            schedule.isActive()
                                    ? "Active"
                                    : "Inactive"
                        }
                );
            }

        } catch (SQLException ex) {

            JOptionPane.showMessageDialog(
                    this,
                    "Could not load schedules: "
                    + ex.getMessage()
            );
        }

        updateDashboardStats();
    }

}