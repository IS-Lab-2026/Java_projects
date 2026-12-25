
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.util.List;

public class OrganizerAttendanceGUI extends JFrame {

    private final int organizerId;

    private JComboBox<Event> eventBox;

    private JTable attendanceTable;

    private DefaultTableModel tableModel;

    private JLabel totalLabel;

    private final Color darkBlue =
            new Color(20, 43, 75);

    private final Color blue =
            new Color(38, 105, 190);

    private final Color background =
            new Color(245, 247, 251);

    public OrganizerAttendanceGUI(int organizerId) {

        this.organizerId = organizerId;

        setTitle("CampusConnect - Attendance Management");

        setSize(1000, 650);

        setLocationRelativeTo(null);

        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        JPanel main = new JPanel(new BorderLayout());

        main.setBackground(background);

        // HEADER
        JPanel header = new JPanel(new BorderLayout());

        header.setBackground(darkBlue);

        header.setBorder(
            BorderFactory.createEmptyBorder(
                20, 25, 20, 25
            )
        );

        JLabel title = new JLabel(
            "Event Attendance Management"
        );

        title.setFont(
            new Font("Arial", Font.BOLD, 25)
        );

        title.setForeground(Color.WHITE);

        header.add(title, BorderLayout.WEST);

        // TOP CONTROLS
        JPanel controls = new JPanel(
            new FlowLayout(FlowLayout.LEFT, 12, 18)
        );

        controls.setBackground(Color.WHITE);

        controls.add(new JLabel("Select Event:"));

        eventBox = new JComboBox<>();

        eventBox.setPreferredSize(
            new Dimension(320, 35)
        );

        eventBox.setRenderer(
            new DefaultListCellRenderer() {

                @Override
                public Component getListCellRendererComponent(
                        JList<?> list,
                        Object value,
                        int index,
                        boolean isSelected,
                        boolean cellHasFocus) {

                    super.getListCellRendererComponent(
                        list,
                        value,
                        index,
                        isSelected,
                        cellHasFocus
                    );

                    if (value instanceof Event) {
                        setText(((Event) value).getTitle());
                    }

                    return this;
                }
            }
        );

        JButton refreshButton =
            new JButton("Refresh Attendance");

        refreshButton.setBackground(blue);

        refreshButton.setForeground(Color.WHITE);

        JButton exportButton =
            new JButton("Export CSV");

        controls.add(eventBox);
        controls.add(refreshButton);
        controls.add(exportButton);

        // ATTENDANCE SUMMARY
        JPanel summary = new JPanel(
            new FlowLayout(FlowLayout.LEFT, 15, 15)
        );

        summary.setBackground(background);

        totalLabel = new JLabel(
            "Total Students Registered: 0"
        );

        totalLabel.setFont(
            new Font("Arial", Font.BOLD, 18)
        );

        totalLabel.setForeground(darkBlue);

        summary.add(totalLabel);

        // TABLE
        String[] columns = {
            "No.",
            "Student Name",
            "Student Email",
            "Registration Date"
        };

        tableModel = new DefaultTableModel(columns, 0) {

            @Override
            public boolean isCellEditable(
                    int row, int column) {
                return false;
            }
        };

        attendanceTable = new JTable(tableModel);

        attendanceTable.setRowHeight(32);

        attendanceTable.setFont(
            new Font("Arial", Font.PLAIN, 13)
        );

        attendanceTable.getTableHeader().setFont(
            new Font("Arial", Font.BOLD, 14)
        );

        attendanceTable.getTableHeader().setBackground(
            darkBlue
        );

        attendanceTable.getTableHeader().setForeground(
            Color.WHITE
        );

        attendanceTable.getColumnModel()
            .getColumn(0).setPreferredWidth(45);

        attendanceTable.getColumnModel()
            .getColumn(1).setPreferredWidth(200);

        attendanceTable.getColumnModel()
            .getColumn(2).setPreferredWidth(260);

        attendanceTable.getColumnModel()
            .getColumn(3).setPreferredWidth(190);

        JScrollPane tableScroll =
            new JScrollPane(attendanceTable);

        tableScroll.setBorder(
            BorderFactory.createEmptyBorder(
                10, 15, 15, 15
            )
        );

        // FOOTER
        JButton closeButton = new JButton("Close");

        closeButton.addActionListener(
            e -> dispose()
        );

        JPanel footer = new JPanel(
            new FlowLayout(FlowLayout.RIGHT, 15, 12)
        );

        footer.setBackground(Color.WHITE);

        footer.add(closeButton);

        // LAYOUT
        JPanel center = new JPanel(new BorderLayout());

        center.setBackground(background);

        center.add(controls, BorderLayout.NORTH);

        center.add(tableScroll, BorderLayout.CENTER);

        center.add(summary, BorderLayout.SOUTH);

        main.add(header, BorderLayout.NORTH);

        main.add(center, BorderLayout.CENTER);

        main.add(footer, BorderLayout.SOUTH);

        add(main);

        // ACTIONS
        eventBox.addActionListener(e ->
            loadAttendance()
        );

        refreshButton.addActionListener(e -> {
            loadEvents();
            loadAttendance();
        });

        exportButton.addActionListener(e ->
            exportAttendance()
        );

        // LOAD EVENTS
        loadEvents();

    }

    // LOAD ORGANIZER EVENTS
    private void loadEvents() {

        eventBox.removeAllItems();

        List<Event> events =
            Database.getEventsByOrganizer(organizerId);

        for (Event event : events) {
            eventBox.addItem(event);
        }

        if (events.isEmpty()) {

            tableModel.setRowCount(0);

            totalLabel.setText(
                "Total Students Registered: 0"
            );

            return;
        }

        loadAttendance();
    }

    // LOAD STUDENTS REGISTERED FOR SELECTED EVENT
    private void loadAttendance() {

        tableModel.setRowCount(0);

        Event selectedEvent =
            (Event) eventBox.getSelectedItem();

        if (selectedEvent == null) {

            totalLabel.setText(
                "Total Students Registered: 0"
            );

            return;
        }

        List<AttendanceRecord> records =
            Database.getAttendanceForEvent(
                selectedEvent.getId()
            );

        int number = 1;

        for (AttendanceRecord record : records) {

            tableModel.addRow(new Object[] {
                number++,
                record.getStudentName(),
                record.getStudentEmail(),
                record.getRegisteredAt()
            });
        }

        totalLabel.setText(
            "Total Students Registered: " + records.size()
        );
    }

    // EXPORT ATTENDANCE TO CSV
    private void exportAttendance() {

        Event selectedEvent =
            (Event) eventBox.getSelectedItem();

        if (selectedEvent == null) {

            JOptionPane.showMessageDialog(
                this,
                "Please select an event first."
            );

            return;
        }

        List<AttendanceRecord> records =
            Database.getAttendanceForEvent(
                selectedEvent.getId()
            );

        if (records.isEmpty()) {

            JOptionPane.showMessageDialog(
                this,
                "There are no attendance records to export."
            );

            return;
        }

        JFileChooser chooser = new JFileChooser();

        chooser.setSelectedFile(
            new File(
                "Attendance_"
                + selectedEvent.getId()
                + ".csv"
            )
        );

        int choice = chooser.showSaveDialog(this);

        if (choice != JFileChooser.APPROVE_OPTION) {
            return;
        }

        File file = chooser.getSelectedFile();

        if (!file.getName().toLowerCase().endsWith(".csv")) {

            file = new File(file.getAbsolutePath() + ".csv");
        }

        if (file.exists()) {

            int overwrite = JOptionPane.showConfirmDialog(
                this,
                "This file already exists. Replace it?",
                "Confirm Export",
                JOptionPane.YES_NO_OPTION
            );

            if (overwrite != JOptionPane.YES_OPTION) {
                return;
            }
        }

        try (FileWriter writer = new FileWriter(file)) {

            writer.write(
                "No.,Student Name,Student Email,Registration Date\n"
            );

            int number = 1;

            for (AttendanceRecord record : records) {

                writer.write(
                    number++ + ","
                    + csv(record.getStudentName()) + ","
                    + csv(record.getStudentEmail()) + ","
                    + csv(record.getRegisteredAt())
                    + "\n"
                );
            }

            JOptionPane.showMessageDialog(
                this,
                "Attendance exported successfully!\n"
                + file.getAbsolutePath()
            );

        } catch (IOException e) {

            JOptionPane.showMessageDialog(
                this,
                "Could not export attendance: "
                + e.getMessage()
            );
        }
    }

    // ESCAPE CSV VALUES
    private String csv(String value) {

        if (value == null) {
            return "";
        }

        return "\"" + value.replace("\"", "\"\"") + "\"";
    }
}
