
package gui_is;

import javax.swing.*;
import javax.swing.table.*;
import java.awt.*;
import java.awt.event.*;
import java.sql.*;
import java.util.Calendar;
import java.util.Date;
import java.util.Arrays;
import java.util.Base64;
import java.security.SecureRandom;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;

public class MainGUI extends JFrame {

    // =========================================================
    // USER SESSION
    // =========================================================

    private final int loggedInUserId;
    private final String loggedInUsername;
    private final String loggedInRole;

    private boolean isAdmin() {
        return "ADMIN".equalsIgnoreCase(loggedInRole);
    }

    // =========================================================
    // COLOURS
    // =========================================================

    private final Color DARK_BLUE = new Color(20, 45, 85);
    private final Color BLUE = new Color(38, 105, 190);
    private final Color GREEN = new Color(30, 150, 85);
    private final Color RED = new Color(205, 65, 65);
    private final Color ORANGE = new Color(225, 140, 35);
    private final Color LIGHT_BACKGROUND = new Color(245, 247, 251);

    // =========================================================
    // COMPONENTS
    // =========================================================

    private JComboBox<ClassItem> classComboBox;

    private JLabel classNameLabel;
    private JLabel classDescriptionLabel;
    private JLabel classYearLabel;

    private JLabel totalLabel;
    private JLabel presentLabel;
    private JLabel absentLabel;
    private JLabel lateLabel;

    private JTable studentTable;
    private DefaultTableModel tableModel;

    private JTextField searchField;
    private JSpinner dateSpinner;

    private Timer dateTimer;

    private boolean loadingClasses = false;

    // =========================================================
    // CONSTRUCTOR
    // =========================================================

    public MainGUI(int userId, String username, String role) {

        if (userId <= 0 || username == null || role == null
                || (!role.equalsIgnoreCase("ADMIN")
                && !role.equalsIgnoreCase("LECTURER"))) {

            throw new IllegalArgumentException(
                    "Invalid authenticated account information."
            );
        }

        loggedInUserId = userId;
        loggedInUsername = username;
        loggedInRole = role.toUpperCase();

        setTitle("Smart Student Attendance Management System");
        setSize(1250, 750);
        setMinimumSize(new Dimension(1050, 650));
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        getContentPane().setBackground(LIGHT_BACKGROUND);
        setLayout(new BorderLayout());

        createInterface();
        loadClasses();

        dateTimer = new Timer(1000, e -> checkDateChange());
        dateTimer.start();

        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                if (dateTimer != null) {
                    dateTimer.stop();
                }
            }
        });
    }

    // =========================================================
    // MAIN INTERFACE
    // =========================================================

    private void createInterface() {

        add(createHeader(), BorderLayout.NORTH);

        JPanel mainPanel = new JPanel(new BorderLayout(15, 15));
        mainPanel.setBackground(LIGHT_BACKGROUND);
        mainPanel.setBorder(
                BorderFactory.createEmptyBorder(15, 20, 15, 20)
        );

        JPanel topPanel = new JPanel(new BorderLayout(10, 10));
        topPanel.setOpaque(false);

        topPanel.add(createClassManagementPanel(), BorderLayout.NORTH);
        topPanel.add(createDashboard(), BorderLayout.CENTER);

        mainPanel.add(topPanel, BorderLayout.NORTH);
        mainPanel.add(createAttendanceArea(), BorderLayout.CENTER);
        mainPanel.add(createBottomButtons(), BorderLayout.SOUTH);

        add(mainPanel, BorderLayout.CENTER);
    }

    // =========================================================
    // HEADER AND ACCOUNT CONTROLS
    // =========================================================

    private JPanel createHeader() {

        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(DARK_BLUE);
        header.setBorder(
                BorderFactory.createEmptyBorder(12, 20, 12, 20)
        );

        JLabel title = new JLabel(
                "UNIVERSITY OF RWANDA",
                SwingConstants.CENTER
        );

        title.setForeground(Color.WHITE);
        title.setFont(new Font("Arial", Font.BOLD, 25));

        JLabel subtitle = new JLabel(
                "SMART STUDENT ATTENDANCE MANAGEMENT SYSTEM",
                SwingConstants.CENTER
        );

        subtitle.setForeground(new Color(210, 225, 245));
        subtitle.setFont(new Font("Arial", Font.BOLD, 13));

        JPanel titlePanel = new JPanel(new GridLayout(2, 1, 0, 4));
        titlePanel.setOpaque(false);
        titlePanel.add(title);
        titlePanel.add(subtitle);

        JLabel usernameLabel = new JLabel(
                loggedInUsername + "  |  " + loggedInRole
        );

        usernameLabel.setForeground(Color.WHITE);
        usernameLabel.setFont(new Font("Arial", Font.BOLD, 12));
        usernameLabel.setHorizontalAlignment(SwingConstants.RIGHT);

        JButton changePasswordButton =
                createButton("CHANGE PASSWORD", BLUE);

        changePasswordButton.addActionListener(
                e -> changeOwnPassword()
        );

        JButton logoutButton = createButton("LOGOUT", RED);
        logoutButton.setPreferredSize(new Dimension(90, 32));
        logoutButton.addActionListener(e -> logout());

        JPanel accountPanel = new JPanel();
        accountPanel.setOpaque(false);
        accountPanel.setLayout(
                new BoxLayout(accountPanel, BoxLayout.Y_AXIS)
        );

        usernameLabel.setAlignmentX(Component.RIGHT_ALIGNMENT);
        changePasswordButton.setAlignmentX(Component.RIGHT_ALIGNMENT);
        logoutButton.setAlignmentX(Component.RIGHT_ALIGNMENT);

        accountPanel.add(usernameLabel);
        accountPanel.add(Box.createVerticalStrut(7));
        accountPanel.add(changePasswordButton);
        accountPanel.add(Box.createVerticalStrut(7));
        accountPanel.add(logoutButton);

        header.add(titlePanel, BorderLayout.CENTER);
        header.add(accountPanel, BorderLayout.EAST);

        return header;
    }

    // =========================================================
    // CLASS MANAGEMENT PANEL
    // =========================================================

    private JPanel createClassManagementPanel() {

        JPanel panel = new JPanel(new BorderLayout(10, 8));
        panel.setBackground(Color.WHITE);

        panel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(
                        new Color(220, 225, 235)
                ),
                BorderFactory.createEmptyBorder(10, 12, 10, 12)
        ));

        JPanel selectionPanel =
                new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 3));

        selectionPanel.setOpaque(false);

        JLabel selectLabel = new JLabel("SELECT CLASS:");
        selectLabel.setFont(new Font("Arial", Font.BOLD, 13));

        classComboBox = new JComboBox<>();
        classComboBox.setPreferredSize(new Dimension(220, 30));
        classComboBox.setFont(new Font("Arial", Font.PLAIN, 13));

        classComboBox.addActionListener(e -> {

            if (!loadingClasses) {
                updateSelectedClassInformation();
                loadStudents();
                updateDashboard();
            }
        });

        JButton addClassButton =
                createButton("+ CREATE CLASS", BLUE);

        JButton editClassButton =
                createButton("EDIT CLASS", ORANGE);

        JButton deleteClassButton =
                createButton("DELETE CLASS", RED);

        addClassButton.addActionListener(e -> createClass());
        editClassButton.addActionListener(e -> editClass());
        deleteClassButton.addActionListener(e -> deleteClass());

        selectionPanel.add(selectLabel);
        selectionPanel.add(classComboBox);
        selectionPanel.add(addClassButton);
        selectionPanel.add(editClassButton);
        selectionPanel.add(deleteClassButton);

        if (isAdmin()) {

            JButton accountsButton =
                    createButton("ACCOUNT MANAGEMENT", DARK_BLUE);

            accountsButton.addActionListener(
                    e -> manageLecturerAccounts()
            );

            selectionPanel.add(accountsButton);
        }

        JPanel informationPanel =
                new JPanel(new FlowLayout(FlowLayout.LEFT, 15, 5));

        informationPanel.setBackground(new Color(235, 242, 252));
        informationPanel.setBorder(
                BorderFactory.createEmptyBorder(5, 8, 5, 8)
        );

        classNameLabel = new JLabel("Class: Not selected");
        classYearLabel = new JLabel("Year: -");
        classDescriptionLabel = new JLabel("Description: -");

        classNameLabel.setFont(new Font("Arial", Font.BOLD, 14));
        classYearLabel.setFont(new Font("Arial", Font.BOLD, 13));
        classDescriptionLabel.setFont(
                new Font("Arial", Font.PLAIN, 13)
        );

        informationPanel.add(classNameLabel);
        informationPanel.add(new JLabel("|"));
        informationPanel.add(classYearLabel);
        informationPanel.add(new JLabel("|"));
        informationPanel.add(classDescriptionLabel);

        panel.add(selectionPanel, BorderLayout.NORTH);
        panel.add(informationPanel, BorderLayout.CENTER);

        return panel;
    }

    // =========================================================
    // DASHBOARD
    // =========================================================

    private JPanel createDashboard() {

        JPanel panel = new JPanel(new GridLayout(1, 4, 12, 0));
        panel.setOpaque(false);
        panel.setBorder(
                BorderFactory.createEmptyBorder(10, 0, 5, 0)
        );

        panel.add(createDashboardCard("TOTAL STUDENTS", BLUE, 0));
        panel.add(createDashboardCard("PRESENT", GREEN, 1));
        panel.add(createDashboardCard("ABSENT", RED, 2));
        panel.add(createDashboardCard("LATE", ORANGE, 3));

        return panel;
    }

    private JPanel createDashboardCard(
            String title, Color color, int type) {

        JPanel card = new JPanel(new BorderLayout(5, 5));
        card.setBackground(Color.WHITE);

        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(
                        new Color(225, 230, 238)
                ),
                BorderFactory.createEmptyBorder(12, 15, 12, 15)
        ));

        JLabel titleLabel = new JLabel(title);
        titleLabel.setFont(new Font("Arial", Font.BOLD, 12));
        titleLabel.setForeground(new Color(90, 100, 115));

        JLabel valueLabel = new JLabel("0");
        valueLabel.setFont(new Font("Arial", Font.BOLD, 27));
        valueLabel.setForeground(color);

        if (type == 0) totalLabel = valueLabel;
        if (type == 1) presentLabel = valueLabel;
        if (type == 2) absentLabel = valueLabel;
        if (type == 3) lateLabel = valueLabel;

        card.add(titleLabel, BorderLayout.NORTH);
        card.add(valueLabel, BorderLayout.CENTER);

        return card;
    }

    // =========================================================
    // ATTENDANCE AREA
    // =========================================================

    private JPanel createAttendanceArea() {

        JPanel area = new JPanel(new BorderLayout(8, 8));
        area.setBackground(Color.WHITE);

        area.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(
                        new Color(220, 225, 235)
                ),
                BorderFactory.createEmptyBorder(12, 12, 12, 12)
        ));

        JPanel controls = new JPanel(
                new FlowLayout(FlowLayout.LEFT, 8, 5)
        );

        controls.setBackground(Color.WHITE);

        JLabel searchLabel = new JLabel("Search student:");
        searchField = new JTextField(18);

        JButton searchButton = createButton("SEARCH", BLUE);
        JButton resetButton = createButton(
                "RESET", new Color(100, 110, 125)
        );
        JButton refreshButton = createButton("REFRESH", GREEN);

        searchButton.addActionListener(e -> loadStudents());

        resetButton.addActionListener(e -> {
            searchField.setText("");
            loadStudents();
        });

        refreshButton.addActionListener(e -> {
            loadStudents();
            updateDashboard();
        });

        JLabel dateLabel = new JLabel("Attendance date:");
        dateSpinner = createDateSpinner();

        controls.add(searchLabel);
        controls.add(searchField);
        controls.add(searchButton);
        controls.add(resetButton);
        controls.add(refreshButton);
        controls.add(Box.createHorizontalStrut(15));
        controls.add(dateLabel);
        controls.add(dateSpinner);

        JLabel tableTitle = new JLabel("STUDENT ATTENDANCE LIST");
        tableTitle.setFont(new Font("Arial", Font.BOLD, 16));
        tableTitle.setForeground(DARK_BLUE);

        JPanel tableTop = new JPanel(new BorderLayout(5, 5));
        tableTop.setBackground(Color.WHITE);
        tableTop.add(controls, BorderLayout.NORTH);
        tableTop.add(tableTitle, BorderLayout.SOUTH);

        tableModel = new DefaultTableModel(
                new Object[]{
                    "REGISTRATION NUMBER",
                    "FULL NAME",
                    "COURSE",
                    "PRESENT",
                    "ABSENT",
                    "LATE"
                }, 0
        ) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return column >= 3;
            }
        };

        studentTable = new JTable(tableModel);
        studentTable.setRowHeight(48);
        studentTable.setFont(new Font("Arial", Font.PLAIN, 13));
        studentTable.setSelectionBackground(
                new Color(220, 235, 250)
        );
        studentTable.setGridColor(new Color(230, 230, 230));
        studentTable.setShowVerticalLines(false);
        studentTable.setFillsViewportHeight(true);

        JTableHeader tableHeader = studentTable.getTableHeader();
        tableHeader.setPreferredSize(new Dimension(100, 40));
        tableHeader.setReorderingAllowed(false);

        DefaultTableCellRenderer headerRenderer =
                new DefaultTableCellRenderer();

        headerRenderer.setHorizontalAlignment(SwingConstants.CENTER);
        headerRenderer.setVerticalAlignment(SwingConstants.CENTER);
        headerRenderer.setBackground(DARK_BLUE);
        headerRenderer.setForeground(Color.WHITE);
        headerRenderer.setFont(new Font("Arial", Font.BOLD, 12));
        headerRenderer.setOpaque(true);

        tableHeader.setDefaultRenderer(headerRenderer);

        studentTable.getColumnModel().getColumn(3)
                .setCellRenderer(new AttendanceRenderer(
                        GREEN, "✓ PRESENT"
                ));

        studentTable.getColumnModel().getColumn(4)
                .setCellRenderer(new AttendanceRenderer(
                        RED, "✕ ABSENT"
                ));

        studentTable.getColumnModel().getColumn(5)
                .setCellRenderer(new AttendanceRenderer(
                        ORANGE, "◷ LATE"
                ));

        studentTable.getColumnModel().getColumn(3)
                .setCellEditor(new AttendanceEditor("Present"));

        studentTable.getColumnModel().getColumn(4)
                .setCellEditor(new AttendanceEditor("Absent"));

        studentTable.getColumnModel().getColumn(5)
                .setCellEditor(new AttendanceEditor("Late"));

        studentTable.getColumnModel().getColumn(0)
                .setPreferredWidth(150);

        studentTable.getColumnModel().getColumn(1)
                .setPreferredWidth(220);

        studentTable.getColumnModel().getColumn(2)
                .setPreferredWidth(150);

        for (int i = 3; i <= 5; i++) {
            studentTable.getColumnModel()
                    .getColumn(i).setPreferredWidth(125);
        }

        JScrollPane scrollPane = new JScrollPane(studentTable);

        scrollPane.setBorder(
                BorderFactory.createLineBorder(
                        new Color(225, 230, 235)
                )
        );

        area.add(tableTop, BorderLayout.NORTH);
        area.add(scrollPane, BorderLayout.CENTER);

        return area;
    }

    // =========================================================
    // BOTTOM BUTTONS
    // =========================================================

    private JPanel createBottomButtons() {

        JPanel panel = new JPanel(
                new FlowLayout(FlowLayout.LEFT, 10, 5)
        );

        panel.setOpaque(false);

        JButton addButton = createButton("+ ADD STUDENT", GREEN);
        JButton editButton = createButton("EDIT STUDENT", BLUE);
        JButton deleteButton = createButton("DELETE STUDENT", RED);
        JButton historyButton =
                createButton("ATTENDANCE HISTORY", DARK_BLUE);

        addButton.addActionListener(e -> addStudent());
        editButton.addActionListener(e -> editStudent());
        deleteButton.addActionListener(e -> deleteStudent());
        historyButton.addActionListener(e -> showAttendanceHistory());

        panel.add(addButton);
        panel.add(editButton);
        panel.add(deleteButton);
        panel.add(historyButton);

        return panel;
    }

    // =========================================================
    // BUTTON DESIGN
    // =========================================================

    private JButton createButton(String text, Color color) {

        JButton button = new JButton(text);

        button.setFont(new Font("Arial", Font.BOLD, 11));
        button.setForeground(Color.WHITE);
        button.setBackground(color);
        button.setOpaque(true);
        button.setContentAreaFilled(true);
        button.setBorderPainted(false);
        button.setFocusPainted(false);
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));

        button.setBorder(
                BorderFactory.createEmptyBorder(7, 11, 7, 11)
        );

        return button;
    }

    // =========================================================
    // DATE MANAGEMENT
    // =========================================================

    private JSpinner createDateSpinner() {

        Date now = new Date();

        SpinnerDateModel model = new SpinnerDateModel(
                now, null, getTodayEnd(), Calendar.DAY_OF_MONTH
        );

        JSpinner spinner = new JSpinner(model);

        JSpinner.DateEditor editor =
                new JSpinner.DateEditor(spinner, "dd-MM-yyyy");

        spinner.setEditor(editor);
        editor.getTextField().setEditable(false);
        spinner.setPreferredSize(new Dimension(125, 30));

        return spinner;
    }

    private Date getTodayEnd() {

        Calendar calendar = Calendar.getInstance();

        calendar.set(Calendar.HOUR_OF_DAY, 23);
        calendar.set(Calendar.MINUTE, 59);
        calendar.set(Calendar.SECOND, 59);
        calendar.set(Calendar.MILLISECOND, 999);

        return calendar.getTime();
    }

    private void checkDateChange() {

        Date selectedDate = (Date) dateSpinner.getValue();

        Calendar selectedCalendar = Calendar.getInstance();
        selectedCalendar.setTime(selectedDate);

        Calendar today = Calendar.getInstance();

        boolean selectedIsBeforeToday =
                selectedCalendar.get(Calendar.YEAR)
                < today.get(Calendar.YEAR)
                ||
                (selectedCalendar.get(Calendar.YEAR)
                == today.get(Calendar.YEAR)
                &&
                selectedCalendar.get(Calendar.DAY_OF_YEAR)
                < today.get(Calendar.DAY_OF_YEAR));

        SpinnerDateModel model =
                (SpinnerDateModel) dateSpinner.getModel();

        model.setEnd(getTodayEnd());

        if (selectedIsBeforeToday) {
            return;
        }

        Calendar selectedDay = Calendar.getInstance();
        selectedDay.setTime(selectedDate);

        boolean sameDay =
                selectedDay.get(Calendar.YEAR)
                == today.get(Calendar.YEAR)
                &&
                selectedDay.get(Calendar.DAY_OF_YEAR)
                == today.get(Calendar.DAY_OF_YEAR);

        if (!sameDay) {
            dateSpinner.setValue(new Date());
            loadStudents();
            updateDashboard();
        }
    }

    private java.sql.Date getSelectedSQLDate() {
        Date selected = (Date) dateSpinner.getValue();
        return new java.sql.Date(selected.getTime());
    }

    // =========================================================
    // CLASS ITEM
    // =========================================================

    private static class ClassItem {

        int id;
        String name;
        String description;
        int year;
        int ownerId;
        String ownerName;

        ClassItem(
                int id,
                String name,
                String description,
                int year,
                int ownerId,
                String ownerName) {

            this.id = id;
            this.name = name;
            this.description = description;
            this.year = year;
            this.ownerId = ownerId;
            this.ownerName = ownerName;
        }

        @Override
        public String toString() {
            if (ownerName != null) {
                return name + " (" + ownerName + ")";
            }
            return name;
        }
    }

    private ClassItem getSelectedClass() {
        return (ClassItem) classComboBox.getSelectedItem();
    }

    // =========================================================
    // OWNERSHIP CONDITIONS
    // =========================================================

    private String classOwnershipCondition(String alias) {

        if (isAdmin()) {
            return "";
        }

        return " AND " + alias + ".user_id = ? ";
    }

    private void setOwnershipParameter(
            PreparedStatement ps, int parameterIndex) throws SQLException {

        if (!isAdmin()) {
            ps.setInt(parameterIndex, loggedInUserId);
        }
    }

    // =========================================================
    // LOAD CLASSES
    // =========================================================

    private void loadClasses() {

        loadingClasses = true;
        classComboBox.removeAllItems();

        String sql =
                "SELECT c.class_id, c.class_name, c.description, "
                + "c.year_of_study, c.user_id, u.username "
                + "FROM classes c "
                + "INNER JOIN users u ON c.user_id=u.user_id ";

        if (!isAdmin()) {
            sql += "WHERE c.user_id=? ";
        }

        sql += "ORDER BY c.class_name";

        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            if (!isAdmin()) {
                ps.setInt(1, loggedInUserId);
            }

            try (ResultSet rs = ps.executeQuery()) {

                while (rs.next()) {

                    classComboBox.addItem(
                            new ClassItem(
                                    rs.getInt("class_id"),
                                    rs.getString("class_name"),
                                    rs.getString("description"),
                                    rs.getInt("year_of_study"),
                                    rs.getInt("user_id"),
                                    rs.getString("username")
                            )
                    );
                }
            }

        } catch (SQLException ex) {
            showError("Unable to load classes:\n" + ex.getMessage());
        }

        loadingClasses = false;

        if (classComboBox.getItemCount() > 0) {
            classComboBox.setSelectedIndex(0);
        }

        updateSelectedClassInformation();
        loadStudents();
        updateDashboard();
    }

    private void updateSelectedClassInformation() {

        ClassItem selected = getSelectedClass();

        if (selected == null) {

            classNameLabel.setText("Class: No class selected");
            classYearLabel.setText("Year: -");
            classDescriptionLabel.setText("Description: -");

            return;
        }

        classNameLabel.setText("Class: " + selected.name);
        classYearLabel.setText("Year: Year " + selected.year);

        String description = selected.description;

        if (description == null || description.trim().isEmpty()) {
            description = "No description provided";
        }

        classDescriptionLabel.setText("Description: " + description);
    }

    // =========================================================
    // CREATE CLASS
    // =========================================================

    private void createClass() {

        JTextField nameField = new JTextField(18);
        JTextField descriptionField = new JTextField(22);

        JComboBox<Integer> yearComboBox =
                new JComboBox<>(new Integer[]{1, 2, 3, 4});

        JPanel form = new JPanel(new GridBagLayout());

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(7, 7, 7, 7);
        gbc.anchor = GridBagConstraints.WEST;

        gbc.gridx = 0;
        gbc.gridy = 0;
        form.add(new JLabel("Class name:"), gbc);

        gbc.gridx = 1;
        form.add(nameField, gbc);

        gbc.gridx = 0;
        gbc.gridy = 1;
        form.add(new JLabel("Description:"), gbc);

        gbc.gridx = 1;
        form.add(descriptionField, gbc);

        gbc.gridx = 0;
        gbc.gridy = 2;
        form.add(new JLabel("Year of study:"), gbc);

        gbc.gridx = 1;
        form.add(yearComboBox, gbc);

        int result = JOptionPane.showConfirmDialog(
                this, form, "CREATE NEW CLASS",
                JOptionPane.OK_CANCEL_OPTION,
                JOptionPane.PLAIN_MESSAGE
        );

        if (result != JOptionPane.OK_OPTION) return;

        String name = nameField.getText().trim();
        String description = descriptionField.getText().trim();
        int year = (Integer) yearComboBox.getSelectedItem();

        if (name.isEmpty()) {
            showError("Please enter the class name.");
            return;
        }

        String sql =
                "INSERT INTO classes "
                + "(class_name, description, year_of_study, user_id) "
                + "VALUES (?, ?, ?, ?)";

        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, name);
            ps.setString(2, description);
            ps.setInt(3, year);
            ps.setInt(4, loggedInUserId);

            ps.executeUpdate();

            JOptionPane.showMessageDialog(
                    this, "Class created successfully."
            );

            loadClasses();
            selectClassByName(name);

        } catch (SQLException ex) {
            showError("Unable to create class:\n" + ex.getMessage());
        }
    }

    // =========================================================
    // EDIT CLASS
    // =========================================================

    private void editClass() {

        ClassItem selected = getSelectedClass();

        if (selected == null) {
            showError("Please select a class first.");
            return;
        }

        if (!isAdmin() && selected.ownerId != loggedInUserId) {
            showError("You cannot edit another lecturer's class.");
            return;
        }

        JTextField nameField = new JTextField(selected.name, 18);

        JTextField descriptionField = new JTextField(
                selected.description == null
                ? "" : selected.description, 22
        );

        JComboBox<Integer> yearComboBox =
                new JComboBox<>(new Integer[]{1, 2, 3, 4});

        yearComboBox.setSelectedItem(selected.year);

        JPanel form = new JPanel(new GridBagLayout());

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(7, 7, 7, 7);
        gbc.anchor = GridBagConstraints.WEST;

        gbc.gridx = 0;
        gbc.gridy = 0;
        form.add(new JLabel("Class name:"), gbc);

        gbc.gridx = 1;
        form.add(nameField, gbc);

        gbc.gridx = 0;
        gbc.gridy = 1;
        form.add(new JLabel("Description:"), gbc);

        gbc.gridx = 1;
        form.add(descriptionField, gbc);

        gbc.gridx = 0;
        gbc.gridy = 2;
        form.add(new JLabel("Year of study:"), gbc);

        gbc.gridx = 1;
        form.add(yearComboBox, gbc);

        int result = JOptionPane.showConfirmDialog(
                this, form, "EDIT CLASS",
                JOptionPane.OK_CANCEL_OPTION,
                JOptionPane.PLAIN_MESSAGE
        );

        if (result != JOptionPane.OK_OPTION) return;

        String name = nameField.getText().trim();
        String description = descriptionField.getText().trim();
        int year = (Integer) yearComboBox.getSelectedItem();

        if (name.isEmpty()) {
            showError("Class name cannot be empty.");
            return;
        }

        String sql =
                "UPDATE classes SET class_name=?, description=?, "
                + "year_of_study=? WHERE class_id=? "
                + classOwnershipCondition("classes");

        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, name);
            ps.setString(2, description);
            ps.setInt(3, year);
            ps.setInt(4, selected.id);
            setOwnershipParameter(ps, 5);

            int updated = ps.executeUpdate();

            if (updated == 0) {
                showError("Class not found or permission denied.");
                return;
            }

            JOptionPane.showMessageDialog(
                    this, "Class updated successfully."
            );

            loadClasses();
            selectClassByName(name);

        } catch (SQLException ex) {
            showError("Unable to update class:\n" + ex.getMessage());
        }
    }

    // =========================================================
    // DELETE CLASS
    // =========================================================

    private void deleteClass() {

        ClassItem selected = getSelectedClass();

        if (selected == null) {
            showError("Please select a class first.");
            return;
        }

        if (!isAdmin() && selected.ownerId != loggedInUserId) {
            showError("You cannot delete another lecturer's class.");
            return;
        }

        int confirm = JOptionPane.showConfirmDialog(
                this,
                "Delete class " + selected.name + "?\n"
                + "A class containing students cannot be deleted.",
                "DELETE CLASS",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE
        );

        if (confirm != JOptionPane.YES_OPTION) return;

        String sql =
                "DELETE FROM classes WHERE class_id=? "
                + classOwnershipCondition("classes");

        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, selected.id);
            setOwnershipParameter(ps, 2);

            int deleted = ps.executeUpdate();

            if (deleted == 0) {
                showError("Class not found or permission denied.");
                return;
            }

            JOptionPane.showMessageDialog(
                    this, "Class deleted successfully."
            );

            loadClasses();

        } catch (SQLException ex) {
            showError(
                    "Unable to delete class:\n"
                    + "Make sure the class has no registered students.\n"
                    + ex.getMessage()
            );
        }
    }

    private void selectClassByName(String name) {

        for (int i = 0; i < classComboBox.getItemCount(); i++) {

            ClassItem item = classComboBox.getItemAt(i);

            if (item.name.equals(name)) {
                classComboBox.setSelectedIndex(i);
                return;
            }
        }
    }

    // =========================================================
    // LOAD STUDENTS
    // =========================================================

    private void loadStudents() {

        if (tableModel == null) return;

        tableModel.setRowCount(0);

        ClassItem selected = getSelectedClass();

        if (selected == null) {
            updateDashboard();
            return;
        }

        String search = searchField.getText().trim();

        String sql =
                "SELECT s.student_id, s.registration_number, "
                + "s.full_name, s.course, a.status "
                + "FROM students s "
                + "INNER JOIN classes c ON s.class_id=c.class_id "
                + "LEFT JOIN attendance a "
                + "ON s.student_id=a.student_id "
                + "AND a.attendance_date=? "
                + "WHERE s.class_id=? "
                + classOwnershipCondition("c")
                + "AND (s.registration_number LIKE ? "
                + "OR s.full_name LIKE ? OR s.course LIKE ?) "
                + "ORDER BY s.full_name";

        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setDate(1, getSelectedSQLDate());
            ps.setInt(2, selected.id);

            int index = 3;

            if (!isAdmin()) {
                ps.setInt(index++, loggedInUserId);
            }

            String keyword = "%" + search + "%";

            ps.setString(index++, keyword);
            ps.setString(index++, keyword);
            ps.setString(index, keyword);

            try (ResultSet rs = ps.executeQuery()) {

                while (rs.next()) {

                    tableModel.addRow(new Object[]{
                        rs.getString("registration_number"),
                        rs.getString("full_name"),
                        rs.getString("course"),
                        "PRESENT",
                        "ABSENT",
                        "LATE"
                    });
                }
            }

        } catch (SQLException ex) {
            showError("Unable to load students:\n" + ex.getMessage());
        }

        updateDashboard();
    }

    // =========================================================
    // STUDENT ID LOOKUP
    // =========================================================

    private int getStudentIdAtRow(int row) {

        if (row < 0 || row >= studentTable.getRowCount()) {
            return -1;
        }

        String registrationNumber =
                studentTable.getValueAt(row, 0).toString();

        ClassItem selected = getSelectedClass();

        if (selected == null) return -1;

        String sql =
                "SELECT s.student_id FROM students s "
                + "INNER JOIN classes c ON s.class_id=c.class_id "
                + "WHERE s.registration_number=? AND s.class_id=? "
                + classOwnershipCondition("c");

        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, registrationNumber);
            ps.setInt(2, selected.id);
            setOwnershipParameter(ps, 3);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return rs.getInt("student_id");
            }

        } catch (SQLException ex) {
            showError(ex.getMessage());
        }

        return -1;
    }

    // =========================================================
    // ADD STUDENT
    // =========================================================

    private void addStudent() {

        ClassItem selected = getSelectedClass();

        if (selected == null) {
            showError("Please create or select a class first.");
            return;
        }

        JTextField registrationField = new JTextField(20);
        JTextField nameField = new JTextField(20);
        JTextField courseField = new JTextField(20);

        JPanel form = new JPanel(new GridLayout(3, 2, 8, 10));

        form.add(new JLabel("Registration number:"));
        form.add(registrationField);
        form.add(new JLabel("Full name:"));
        form.add(nameField);
        form.add(new JLabel("Course:"));
        form.add(courseField);

        int result = JOptionPane.showConfirmDialog(
                this, form, "REGISTER NEW STUDENT",
                JOptionPane.OK_CANCEL_OPTION
        );

        if (result != JOptionPane.OK_OPTION) return;

        String registration = registrationField.getText().trim();
        String name = nameField.getText().trim();
        String course = courseField.getText().trim();

        if (registration.isEmpty() || name.isEmpty()
                || course.isEmpty()) {
            showError("Please fill in all student information.");
            return;
        }

        String sql =
                "INSERT INTO students "
                + "(registration_number, full_name, course, class_id) "
                + "SELECT ?, ?, ?, c.class_id FROM classes c "
                + "WHERE c.class_id=? "
                + classOwnershipCondition("c");

        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, registration);
            ps.setString(2, name);
            ps.setString(3, course);
            ps.setInt(4, selected.id);
            setOwnershipParameter(ps, 5);

            int inserted = ps.executeUpdate();

            if (inserted == 0) {
                showError("Class not found or permission denied.");
                return;
            }

            JOptionPane.showMessageDialog(
                    this, "Student registered successfully."
            );

            loadStudents();

        } catch (SQLException ex) {
            showError("Unable to register student:\n" + ex.getMessage());
        }
    }

    // =========================================================
    // EDIT STUDENT
    // =========================================================

    private void editStudent() {

        int row = studentTable.getSelectedRow();

        if (row < 0) {
            showError("Please select a student from the table.");
            return;
        }

        String registration =
                studentTable.getValueAt(row, 0).toString();

        String currentName =
                studentTable.getValueAt(row, 1).toString();

        String currentCourse =
                studentTable.getValueAt(row, 2).toString();

        JTextField registrationField =
                new JTextField(registration, 20);

        JTextField nameField = new JTextField(currentName, 20);
        JTextField courseField = new JTextField(currentCourse, 20);

        JPanel form = new JPanel(new GridLayout(3, 2, 8, 10));

        form.add(new JLabel("Registration number:"));
        form.add(registrationField);
        form.add(new JLabel("Full name:"));
        form.add(nameField);
        form.add(new JLabel("Course:"));
        form.add(courseField);

        int result = JOptionPane.showConfirmDialog(
                this, form, "EDIT STUDENT INFORMATION",
                JOptionPane.OK_CANCEL_OPTION
        );

        if (result != JOptionPane.OK_OPTION) return;

        String newRegistration = registrationField.getText().trim();
        String newName = nameField.getText().trim();
        String newCourse = courseField.getText().trim();

        if (newRegistration.isEmpty()
                || newName.isEmpty()
                || newCourse.isEmpty()) {
            showError("All fields are required.");
            return;
        }

        ClassItem selected = getSelectedClass();
        if (selected == null) return;

        String sql =
                "UPDATE students s "
                + "INNER JOIN classes c ON s.class_id=c.class_id "
                + "SET s.registration_number=?, s.full_name=?, s.course=? "
                + "WHERE s.registration_number=? AND s.class_id=? "
                + classOwnershipCondition("c");

        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, newRegistration);
            ps.setString(2, newName);
            ps.setString(3, newCourse);
            ps.setString(4, registration);
            ps.setInt(5, selected.id);
            setOwnershipParameter(ps, 6);

            int updated = ps.executeUpdate();

            if (updated == 0) {
                showError("Student not found or permission denied.");
                return;
            }

            JOptionPane.showMessageDialog(
                    this, "Student information updated."
            );

            loadStudents();

        } catch (SQLException ex) {
            showError("Unable to update student:\n" + ex.getMessage());
        }
    }

    // =========================================================
    // DELETE STUDENT
    // =========================================================

    private void deleteStudent() {

        int row = studentTable.getSelectedRow();

        if (row < 0) {
            showError("Please select a student first.");
            return;
        }

        String registration =
                studentTable.getValueAt(row, 0).toString();

        ClassItem selected = getSelectedClass();
        if (selected == null) return;

        int confirm = JOptionPane.showConfirmDialog(
                this,
                "Are you sure you want to delete this student?\n"
                + "Their attendance history will also be deleted.",
                "DELETE STUDENT",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE
        );

        if (confirm != JOptionPane.YES_OPTION) return;

        String sql =
                "DELETE s FROM students s "
                + "INNER JOIN classes c ON s.class_id=c.class_id "
                + "WHERE s.registration_number=? AND s.class_id=? "
                + classOwnershipCondition("c");

        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, registration);
            ps.setInt(2, selected.id);
            setOwnershipParameter(ps, 3);

            int deleted = ps.executeUpdate();

            if (deleted == 0) {
                showError("Student not found or permission denied.");
                return;
            }

            JOptionPane.showMessageDialog(
                    this, "Student deleted successfully."
            );

            loadStudents();

        } catch (SQLException ex) {
            showError("Unable to delete student:\n" + ex.getMessage());
        }
    }

    // =========================================================
    // SAVE ATTENDANCE
    // =========================================================

    private void markAttendance(int studentId, String status) {

        if (studentId == -1) {
            showError("Unable to identify the selected student.");
            return;
        }

        ClassItem selected = getSelectedClass();
        if (selected == null) return;

        String ownershipSQL =
                "SELECT s.student_id FROM students s "
                + "INNER JOIN classes c ON s.class_id=c.class_id "
                + "WHERE s.student_id=? AND c.class_id=? "
                + classOwnershipCondition("c");

        try (Connection con = DatabaseConnection.getConnection()) {

            try (PreparedStatement check =
                    con.prepareStatement(ownershipSQL)) {

                check.setInt(1, studentId);
                check.setInt(2, selected.id);
                setOwnershipParameter(check, 3);

                try (ResultSet rs = check.executeQuery()) {
                    if (!rs.next()) {
                        showError("Permission denied for this student.");
                        return;
                    }
                }
            }

            String sql =
                    "INSERT INTO attendance "
                    + "(student_id, attendance_date, status) "
                    + "VALUES (?, ?, ?) "
                    + "ON DUPLICATE KEY UPDATE status=VALUES(status)";

            try (PreparedStatement ps = con.prepareStatement(sql)) {

                ps.setInt(1, studentId);
                ps.setDate(2, getSelectedSQLDate());
                ps.setString(3, status);

                ps.executeUpdate();
            }

            updateDashboard();

        } catch (SQLException ex) {
            showError("Unable to save attendance:\n" + ex.getMessage());
        }
    }

    // =========================================================
    // DASHBOARD UPDATE
    // =========================================================

    private void updateDashboard() {

        if (totalLabel == null) return;

        ClassItem selected = getSelectedClass();

        if (selected == null) {

            totalLabel.setText("0");
            presentLabel.setText("0");
            absentLabel.setText("0");
            lateLabel.setText("0");

            return;
        }

        String sql =
                "SELECT COUNT(DISTINCT s.student_id) AS total, "
                + "SUM(CASE WHEN a.status='Present' THEN 1 ELSE 0 END) "
                + "AS present_count, "
                + "SUM(CASE WHEN a.status='Absent' THEN 1 ELSE 0 END) "
                + "AS absent_count, "
                + "SUM(CASE WHEN a.status='Late' THEN 1 ELSE 0 END) "
                + "AS late_count "
                + "FROM students s "
                + "INNER JOIN classes c ON s.class_id=c.class_id "
                + "LEFT JOIN attendance a "
                + "ON s.student_id=a.student_id "
                + "AND a.attendance_date=? "
                + "WHERE c.class_id=? "
                + classOwnershipCondition("c");

        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setDate(1, getSelectedSQLDate());
            ps.setInt(2, selected.id);
            setOwnershipParameter(ps, 3);

            try (ResultSet rs = ps.executeQuery()) {

                if (rs.next()) {

                    totalLabel.setText(
                            String.valueOf(rs.getInt("total"))
                    );

                    presentLabel.setText(
                            String.valueOf(rs.getInt("present_count"))
                    );

                    absentLabel.setText(
                            String.valueOf(rs.getInt("absent_count"))
                    );

                    lateLabel.setText(
                            String.valueOf(rs.getInt("late_count"))
                    );
                }
            }

        } catch (SQLException ex) {
            showError("Unable to update dashboard:\n" + ex.getMessage());
        }
    }

    // =========================================================
    // ATTENDANCE HISTORY
    // =========================================================

    private void showAttendanceHistory() {

        int row = studentTable.getSelectedRow();

        if (row < 0) {
            showError(
                    "Please select a student to view attendance history."
            );
            return;
        }

        String registration =
                studentTable.getValueAt(row, 0).toString();

        String name =
                studentTable.getValueAt(row, 1).toString();

        ClassItem selected = getSelectedClass();
        if (selected == null) return;

        String sql =
                "SELECT a.attendance_date, a.status "
                + "FROM attendance a "
                + "INNER JOIN students s ON a.student_id=s.student_id "
                + "INNER JOIN classes c ON s.class_id=c.class_id "
                + "WHERE s.registration_number=? AND c.class_id=? "
                + classOwnershipCondition("c")
                + "ORDER BY a.attendance_date DESC";

        DefaultTableModel historyModel = new DefaultTableModel(
                new Object[]{"DATE", "ATTENDANCE STATUS"}, 0
        ) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, registration);
            ps.setInt(2, selected.id);
            setOwnershipParameter(ps, 3);

            try (ResultSet rs = ps.executeQuery()) {

                while (rs.next()) {

                    historyModel.addRow(new Object[]{
                        rs.getDate("attendance_date"),
                        rs.getString("status")
                    });
                }
            }

        } catch (SQLException ex) {
            showError(
                    "Unable to load attendance history:\n"
                    + ex.getMessage()
            );
            return;
        }

        JTable historyTable = new JTable(historyModel);
        historyTable.setRowHeight(30);
        historyTable.setFont(new Font("Arial", Font.PLAIN, 13));

        JTableHeader header = historyTable.getTableHeader();
        header.setBackground(DARK_BLUE);
        header.setForeground(Color.WHITE);
        header.setFont(new Font("Arial", Font.BOLD, 12));

        JScrollPane scrollPane = new JScrollPane(historyTable);
        scrollPane.setPreferredSize(new Dimension(450, 350));

        JPanel panel = new JPanel(new BorderLayout(5, 10));

        JLabel title = new JLabel(
                "Attendance history for "
                + name + " (" + registration + ")"
        );

        title.setFont(new Font("Arial", Font.BOLD, 13));

        panel.add(title, BorderLayout.NORTH);
        panel.add(scrollPane, BorderLayout.CENTER);

        JOptionPane.showMessageDialog(
                this, panel, "STUDENT ATTENDANCE HISTORY",
                JOptionPane.PLAIN_MESSAGE
        );
    }

    // =========================================================
    // ATTENDANCE BUTTON RENDERER
    // =========================================================

    private class AttendanceRenderer extends JPanel
            implements TableCellRenderer {

        private final JButton button;

        AttendanceRenderer(Color color, String text) {

            setLayout(new GridBagLayout());
            setBackground(Color.WHITE);

            button = createButton(text, color);
            button.setFont(new Font("Arial", Font.BOLD, 10));
            button.setPreferredSize(new Dimension(105, 27));

            add(button);
        }

        @Override
        public Component getTableCellRendererComponent(
                JTable table,
                Object value,
                boolean isSelected,
                boolean hasFocus,
                int row,
                int column) {

            setBackground(Color.WHITE);
            return this;
        }
    }

    // =========================================================
    // ATTENDANCE BUTTON EDITOR
    // =========================================================

    private class AttendanceEditor extends AbstractCellEditor
            implements TableCellEditor {

        private final JButton button;
        private final String status;
        private int selectedRow;

        AttendanceEditor(String status) {

            this.status = status;

            Color color;
            String label;

            if (status.equals("Present")) {
                color = GREEN;
                label = "✓ PRESENT";
            } else if (status.equals("Absent")) {
                color = RED;
                label = "✕ ABSENT";
            } else {
                color = ORANGE;
                label = "◷ LATE";
            }

            button = createButton(label, color);
            button.setFont(new Font("Arial", Font.BOLD, 10));
            button.setPreferredSize(new Dimension(105, 27));

            button.addActionListener(e -> {

                int studentId = getStudentIdAtRow(selectedRow);

                fireEditingStopped();

                markAttendance(studentId, status);

                loadStudents();
            });
        }

        @Override
        public Component getTableCellEditorComponent(
                JTable table,
                Object value,
                boolean isSelected,
                int row,
                int column) {

            selectedRow = row;

            JPanel panel = new JPanel(new GridBagLayout());
            panel.setBackground(Color.WHITE);
            panel.add(button);

            return panel;
        }

        @Override
        public Object getCellEditorValue() {
            return status;
        }
    }

    // =========================================================
    // ADMINISTRATOR: ACCOUNT MANAGEMENT
    // =========================================================

    private void manageLecturerAccounts() {

        if (!isAdmin()) {
            showError("Administrator permission required.");
            return;
        }

        String[] columns = {
            "USER ID", "USERNAME", "ROLE"
        };

        DefaultTableModel model = new DefaultTableModel(
                columns, 0
        ) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        JTable accountsTable = new JTable(model);
        accountsTable.setRowHeight(30);

        String sql =
                "SELECT user_id, username, role "
                + "FROM users ORDER BY user_id";

        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {

                model.addRow(new Object[]{
                    rs.getInt("user_id"),
                    rs.getString("username"),
                    rs.getString("role")
                });
            }

        } catch (SQLException ex) {
            showError("Unable to load accounts:\n" + ex.getMessage());
            return;
        }

        JScrollPane scrollPane = new JScrollPane(accountsTable);
        scrollPane.setPreferredSize(new Dimension(480, 300));

        JButton createButton =
                createButton("+ CREATE LECTURER", GREEN);

        JButton resetButton =
                createButton("RESET PASSWORD", ORANGE);

        JButton refreshButton =
                createButton("REFRESH", BLUE);

        createButton.addActionListener(e -> {
            createLecturerAccount();
            refreshAccountTable(model);
        });

        resetButton.addActionListener(e -> {

            int row = accountsTable.getSelectedRow();

            if (row < 0) {
                showError("Select a lecturer account first.");
                return;
            }

            int userId = Integer.parseInt(
                    model.getValueAt(row, 0).toString()
            );

            String username =
                    model.getValueAt(row, 1).toString();

            String role =
                    model.getValueAt(row, 2).toString();

            if (!"LECTURER".equalsIgnoreCase(role)) {
                showError("You cannot reset the administrator password here.");
                return;
            }

            resetLecturerPassword(userId, username);
        });

        refreshButton.addActionListener(
                e -> refreshAccountTable(model)
        );

        JPanel buttons = new JPanel(
                new FlowLayout(FlowLayout.CENTER, 10, 5)
        );

        buttons.add(createButton);
        buttons.add(resetButton);
        buttons.add(refreshButton);

        JPanel panel = new JPanel(new BorderLayout(8, 10));
        panel.add(
                new JLabel("REGISTERED SYSTEM ACCOUNTS"),
                BorderLayout.NORTH
        );
        panel.add(scrollPane, BorderLayout.CENTER);
        panel.add(buttons, BorderLayout.SOUTH);

        JOptionPane.showMessageDialog(
                this,
                panel,
                "ADMINISTRATOR ACCOUNT MANAGEMENT",
                JOptionPane.PLAIN_MESSAGE
        );
    }

    private void refreshAccountTable(DefaultTableModel model) {

        model.setRowCount(0);

        String sql =
                "SELECT user_id, username, role "
                + "FROM users ORDER BY user_id";

        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {

                model.addRow(new Object[]{
                    rs.getInt("user_id"),
                    rs.getString("username"),
                    rs.getString("role")
                });
            }

        } catch (SQLException ex) {
            showError("Unable to refresh accounts:\n" + ex.getMessage());
        }
    }

    // =========================================================
    // CREATE LECTURER ACCOUNT
    // =========================================================

    private void createLecturerAccount() {

        if (!isAdmin()) return;

        JTextField usernameField = new JTextField(20);
        JPasswordField passwordField = new JPasswordField(20);
        JPasswordField confirmField = new JPasswordField(20);

        JPanel form = new JPanel(new GridLayout(3, 2, 8, 10));

        form.add(new JLabel("Lecturer username:"));
        form.add(usernameField);

        form.add(new JLabel("Temporary password:"));
        form.add(passwordField);

        form.add(new JLabel("Confirm password:"));
        form.add(confirmField);

        int result = JOptionPane.showConfirmDialog(
                this,
                form,
                "CREATE LECTURER ACCOUNT",
                JOptionPane.OK_CANCEL_OPTION
        );

        if (result != JOptionPane.OK_OPTION) return;

        String username = usernameField.getText().trim();

        char[] password = passwordField.getPassword();
        char[] confirm = confirmField.getPassword();

        try {

            if (username.isEmpty()) {
                showError("Username is required.");
                return;
            }

            if (password.length < 8) {
                showError("Password must contain at least 8 characters.");
                return;
            }

            if (!Arrays.equals(password, confirm)) {
                showError("Passwords do not match.");
                return;
            }

            String hash = hashPassword(password);

            String sql =
                    "INSERT INTO users "
                    + "(username, password_hash, role) "
                    + "VALUES (?, ?, 'LECTURER')";

            try (Connection con = DatabaseConnection.getConnection();
                 PreparedStatement ps = con.prepareStatement(sql)) {

                ps.setString(1, username);
                ps.setString(2, hash);
                ps.executeUpdate();

                JOptionPane.showMessageDialog(
                        this,
                        "Lecturer account created successfully.\n\n"
                        + "Username: " + username + "\n"
                        + "The lecturer should change the temporary "
                        + "password after receiving it.",
                        "ACCOUNT CREATED",
                        JOptionPane.INFORMATION_MESSAGE
                );
            }

        } catch (SQLIntegrityConstraintViolationException ex) {

            showError("This username already exists.");

        } catch (Exception ex) {

            showError("Unable to create lecturer account:\n"
                    + ex.getMessage());

        } finally {

            Arrays.fill(password, '\0');
            Arrays.fill(confirm, '\0');
        }
    }

    // =========================================================
    // RESET LECTURER PASSWORD
    // =========================================================

    private void resetLecturerPassword(
            int userId, String username) {

        if (!isAdmin()) return;

        JPasswordField passwordField = new JPasswordField(20);
        JPasswordField confirmField = new JPasswordField(20);

        JPanel form = new JPanel(new GridLayout(2, 2, 8, 10));

        form.add(new JLabel("New password:"));
        form.add(passwordField);

        form.add(new JLabel("Confirm password:"));
        form.add(confirmField);

        int result = JOptionPane.showConfirmDialog(
                this,
                form,
                "RESET PASSWORD: " + username,
                JOptionPane.OK_CANCEL_OPTION
        );

        if (result != JOptionPane.OK_OPTION) return;

        char[] password = passwordField.getPassword();
        char[] confirm = confirmField.getPassword();

        try {

            if (password.length < 8) {
                showError("Password must contain at least 8 characters.");
                return;
            }

            if (!Arrays.equals(password, confirm)) {
                showError("Passwords do not match.");
                return;
            }

            String sql =
                    "UPDATE users SET password_hash=? "
                    + "WHERE user_id=? AND role='LECTURER'";

            try (Connection con = DatabaseConnection.getConnection();
                 PreparedStatement ps = con.prepareStatement(sql)) {

                ps.setString(1, hashPassword(password));
                ps.setInt(2, userId);

                int updated = ps.executeUpdate();

                if (updated > 0) {

                    JOptionPane.showMessageDialog(
                            this,
                            "Password reset successfully for "
                            + username + "."
                    );

                } else {
                    showError("Lecturer account not found.");
                }
            }

        } catch (Exception ex) {

            showError("Unable to reset password:\n" + ex.getMessage());

        } finally {

            Arrays.fill(password, '\0');
            Arrays.fill(confirm, '\0');
        }
    }

    // =========================================================
    // CHANGE OWN PASSWORD
    // =========================================================

    private void changeOwnPassword() {

        JPasswordField currentPasswordField =
                new JPasswordField(20);

        JPasswordField newPasswordField =
                new JPasswordField(20);

        JPasswordField confirmPasswordField =
                new JPasswordField(20);

        JPanel form = new JPanel(new GridLayout(3, 2, 8, 12));

        form.add(new JLabel("Current password:"));
        form.add(currentPasswordField);

        form.add(new JLabel("New password:"));
        form.add(newPasswordField);

        form.add(new JLabel("Confirm new password:"));
        form.add(confirmPasswordField);

        int result = JOptionPane.showConfirmDialog(
                this,
                form,
                "CHANGE MY PASSWORD",
                JOptionPane.OK_CANCEL_OPTION,
                JOptionPane.PLAIN_MESSAGE
        );

        if (result != JOptionPane.OK_OPTION) return;

        char[] currentPassword =
                currentPasswordField.getPassword();

        char[] newPassword =
                newPasswordField.getPassword();

        char[] confirmPassword =
                confirmPasswordField.getPassword();

        try {

            if (currentPassword.length == 0
                    || newPassword.length == 0
                    || confirmPassword.length == 0) {

                showError("Please fill in all password fields.");
                return;
            }

            if (newPassword.length < 8) {
                showError(
                        "Your new password must contain "
                        + "at least 8 characters."
                );
                return;
            }

            if (Arrays.equals(currentPassword, newPassword)) {
                showError(
                        "Your new password must be different "
                        + "from your current password."
                );
                return;
            }

            if (!Arrays.equals(newPassword, confirmPassword)) {
                showError("The new passwords do not match.");
                return;
            }

            String storedHash = null;

            String selectSQL =
                    "SELECT password_hash FROM users "
                    + "WHERE user_id=? AND username=?";

            try (Connection con = DatabaseConnection.getConnection();
                 PreparedStatement ps = con.prepareStatement(selectSQL)) {

                ps.setInt(1, loggedInUserId);
                ps.setString(2, loggedInUsername);

                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) {
                        storedHash = rs.getString("password_hash");
                    }
                }
            }

            if (storedHash == null) {
                showError("Your account could not be found.");
                return;
            }

            if (!verifyPassword(currentPassword, storedHash)) {
                showError("Your current password is incorrect.");
                return;
            }

            String newPasswordHash = hashPassword(newPassword);

            String updateSQL =
                    "UPDATE users SET password_hash=? "
                    + "WHERE user_id=? AND username=?";

            try (Connection con = DatabaseConnection.getConnection();
                 PreparedStatement ps = con.prepareStatement(updateSQL)) {

                ps.setString(1, newPasswordHash);
                ps.setInt(2, loggedInUserId);
                ps.setString(3, loggedInUsername);

                int updated = ps.executeUpdate();

                if (updated > 0) {

                    JOptionPane.showMessageDialog(
                            this,
                            "Your password has been changed successfully.\n\n"
                            + "Use your new password the next time "
                            + "you log in.",
                            "PASSWORD UPDATED",
                            JOptionPane.INFORMATION_MESSAGE
                    );

                } else {
                    showError("Password was not changed. Please try again.");
                }
            }

        } catch (Exception ex) {

            showError(
                    "Unable to change password:\n" + ex.getMessage()
            );

        } finally {

            Arrays.fill(currentPassword, '\0');
            Arrays.fill(newPassword, '\0');
            Arrays.fill(confirmPassword, '\0');
        }
    }

    // =========================================================
    // VERIFY CURRENT PASSWORD
    // =========================================================

    private boolean verifyPassword(
            char[] password,
            String storedHash) throws Exception {

        String[] parts = storedHash.split(":");

        if (parts.length != 3) {
            return false;
        }

        int iterations = Integer.parseInt(parts[0]);

        if (iterations < 1) {
            return false;
        }

        byte[] salt = Base64.getDecoder().decode(parts[1]);

        byte[] expectedHash =
                Base64.getDecoder().decode(parts[2]);

        PBEKeySpec spec = new PBEKeySpec(
                password,
                salt,
                iterations,
                expectedHash.length * 8
        );

        try {

            SecretKeyFactory factory =
                    SecretKeyFactory.getInstance(
                            "PBKDF2WithHmacSHA256"
                    );

            byte[] actualHash =
                    factory.generateSecret(spec).getEncoded();

            return java.security.MessageDigest.isEqual(
                    expectedHash,
                    actualHash
            );

        } finally {

            spec.clearPassword();
        }
    }

    // =========================================================
    // PASSWORD HASHING
    // =========================================================

    private String hashPassword(char[] password) throws Exception {

        int iterations = 120000;
        int keyLength = 256;

        byte[] salt = new byte[16];
        new SecureRandom().nextBytes(salt);

        PBEKeySpec spec = new PBEKeySpec(
                password, salt, iterations, keyLength
        );

        try {

            SecretKeyFactory factory =
                    SecretKeyFactory.getInstance(
                            "PBKDF2WithHmacSHA256"
                    );

            byte[] hash = factory.generateSecret(spec).getEncoded();

            return iterations + ":"
                    + Base64.getEncoder().encodeToString(salt) + ":"
                    + Base64.getEncoder().encodeToString(hash);

        } finally {
            spec.clearPassword();
        }
    }

    // =========================================================
    // LOGOUT
    // =========================================================

    private void logout() {

        int confirm = JOptionPane.showConfirmDialog(
                this,
                "Are you sure you want to logout?",
                "LOGOUT",
                JOptionPane.YES_NO_OPTION
        );

        if (confirm == JOptionPane.YES_OPTION) {

            if (dateTimer != null) {
                dateTimer.stop();
            }

            dispose();

            new LoginGUI().setVisible(true);
        }
    }

    // =========================================================
    // ERROR MESSAGE
    // =========================================================

    private void showError(String message) {

        JOptionPane.showMessageDialog(
                this,
                message,
                "SYSTEM MESSAGE",
                JOptionPane.ERROR_MESSAGE
        );
    }

    // =========================================================
    // MAIN METHOD
    // =========================================================

    public static void main(String[] args) {

        SwingUtilities.invokeLater(() -> {
            new LoginGUI().setVisible(true);
        });
    }
}
