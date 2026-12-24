
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.*;

public class VenueManagementGUI extends JFrame {

    private JTable venueTable;
    private DefaultTableModel tableModel;

    private JTextField nameField;
    private JTextField locationField;
    private JTextField capacityField;
    private JTextField facilitiesField;
    private JTextArea descriptionArea;

    private int selectedVenueId = -1;

    public VenueManagementGUI() {
        setTitle("CampusConnect - Manage Venues");
        setSize(1100, 650);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLayout(new BorderLayout(10, 10));

        add(createHeader(), BorderLayout.NORTH);
        add(createTablePanel(), BorderLayout.CENTER);
        add(createFormPanel(), BorderLayout.EAST);
        add(createBottomPanel(), BorderLayout.SOUTH);

        loadVenues();
    }

    private JPanel createHeader() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(new Color(20, 35, 65));
        panel.setBorder(BorderFactory.createEmptyBorder(18, 20, 18, 20));

        JLabel title = new JLabel("Campus Venue Management");
        title.setForeground(Color.WHITE);
        title.setFont(new Font("Arial", Font.BOLD, 23));

        panel.add(title, BorderLayout.WEST);
        return panel;
    }

    private JPanel createTablePanel() {
        JPanel panel = new JPanel(new BorderLayout(5, 5));
        panel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 5));

        String[] columns = {
            "ID", "Venue Name", "Location",
            "Capacity", "Facilities", "Description"
        };

        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        venueTable = new JTable(tableModel);
        venueTable.setRowHeight(28);
        venueTable.setSelectionMode(
            ListSelectionModel.SINGLE_SELECTION
        );

        venueTable.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                showSelectedVenue();
            }
        });

        panel.add(new JScrollPane(venueTable), BorderLayout.CENTER);
        return panel;
    }

    private JPanel createFormPanel() {
        JPanel panel = new JPanel();
        panel.setPreferredSize(new Dimension(330, 0));
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createEmptyBorder(15, 5, 15, 15),
            BorderFactory.createTitledBorder("Venue Details")
        ));

        nameField = new JTextField();
        locationField = new JTextField();
        capacityField = new JTextField();
        facilitiesField = new JTextField();
        descriptionArea = new JTextArea(5, 20);
        descriptionArea.setLineWrap(true);
        descriptionArea.setWrapStyleWord(true);

        addField(panel, "Venue Name", nameField);
        addField(panel, "Location", locationField);
        addField(panel, "Capacity", capacityField);
        addField(panel, "Facilities", facilitiesField);

        panel.add(new JLabel("Description"));
        panel.add(new JScrollPane(descriptionArea));
        panel.add(Box.createVerticalStrut(15));

        JButton addButton = new JButton("Add Venue");
        JButton updateButton = new JButton("Update Venue");
        JButton deleteButton = new JButton("Delete Venue");
        JButton clearButton = new JButton("Clear Form");

        addButton.addActionListener(e -> addVenue());
        updateButton.addActionListener(e -> updateVenue());
        deleteButton.addActionListener(e -> deleteVenue());
        clearButton.addActionListener(e -> clearForm());

        styleButton(addButton, new Color(30, 140, 90));
        styleButton(updateButton, new Color(40, 100, 180));
        styleButton(deleteButton, new Color(190, 55, 55));
        styleButton(clearButton, new Color(90, 100, 115));

        panel.add(addButton);
        panel.add(Box.createVerticalStrut(8));
        panel.add(updateButton);
        panel.add(Box.createVerticalStrut(8));
        panel.add(deleteButton);
        panel.add(Box.createVerticalStrut(8));
        panel.add(clearButton);

        return panel;
    }

    private void addField(
            JPanel panel, String label, JTextField field) {

        panel.add(new JLabel(label));
        panel.add(field);
        panel.add(Box.createVerticalStrut(10));
    }

    private void styleButton(JButton button, Color color) {
        button.setBackground(color);
        button.setForeground(Color.WHITE);
        button.setFocusPainted(false);
        button.setMaximumSize(
            new Dimension(Integer.MAX_VALUE, 38)
        );
    }

    private JPanel createBottomPanel() {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.RIGHT));

        JButton refreshButton = new JButton("Refresh Venues");
        refreshButton.addActionListener(e -> loadVenues());

        panel.add(refreshButton);
        return panel;
    }

    private void loadVenues() {
        tableModel.setRowCount(0);

        String sql = """
            SELECT id, name, location, capacity,
                   facilities, description
            FROM venues
            ORDER BY name
        """;

        try (
            Connection con = Database.connect();
            PreparedStatement ps = con.prepareStatement(sql);
            ResultSet rs = ps.executeQuery()
        ) {
            while (rs.next()) {
                tableModel.addRow(new Object[] {
                    rs.getInt("id"),
                    rs.getString("name"),
                    rs.getString("location"),
                    rs.getInt("capacity"),
                    rs.getString("facilities"),
                    rs.getString("description")
                });
            }
        } catch (SQLException e) {
            showError("Could not load venues: " + e.getMessage());
        }
    }

    private void showSelectedVenue() {
        int row = venueTable.getSelectedRow();

        if (row < 0) {
            return;
        }

        selectedVenueId = Integer.parseInt(
            tableModel.getValueAt(row, 0).toString()
        );

        nameField.setText(
            tableModel.getValueAt(row, 1).toString()
        );
        locationField.setText(
            tableModel.getValueAt(row, 2).toString()
        );
        capacityField.setText(
            tableModel.getValueAt(row, 3).toString()
        );
        facilitiesField.setText(
            tableModel.getValueAt(row, 4).toString()
        );
        descriptionArea.setText(
            tableModel.getValueAt(row, 5).toString()
        );
    }

    private boolean validateForm() {
        if (nameField.getText().trim().isEmpty()
                || locationField.getText().trim().isEmpty()
                || capacityField.getText().trim().isEmpty()
                || facilitiesField.getText().trim().isEmpty()
                || descriptionArea.getText().trim().isEmpty()) {

            showError("Please complete all venue fields.");
            return false;
        }

        try {
            int capacity = Integer.parseInt(
                capacityField.getText().trim()
            );

            if (capacity <= 0) {
                showError("Capacity must be greater than zero.");
                return false;
            }
        } catch (NumberFormatException e) {
            showError("Capacity must be a valid whole number.");
            return false;
        }

        return true;
    }

    private void addVenue() {
        if (!validateForm()) {
            return;
        }

        String sql = """
            INSERT INTO venues
            (name, location, description, capacity, facilities)
            VALUES (?, ?, ?, ?, ?)
        """;

        try (
            Connection con = Database.connect();
            PreparedStatement ps = con.prepareStatement(sql)
        ) {
            ps.setString(1, nameField.getText().trim());
            ps.setString(2, locationField.getText().trim());
            ps.setString(3, descriptionArea.getText().trim());
            ps.setInt(4, Integer.parseInt(
                capacityField.getText().trim()
            ));
            ps.setString(5, facilitiesField.getText().trim());

            ps.executeUpdate();

            JOptionPane.showMessageDialog(
                this, "Venue added successfully!"
            );

            clearForm();
            loadVenues();

        } catch (SQLException e) {
            showError("Could not add venue: " + e.getMessage());
        }
    }

    private void updateVenue() {
        if (selectedVenueId == -1) {
            showError("Select a venue from the table first.");
            return;
        }

        if (!validateForm()) {
            return;
        }

        String sql = """
            UPDATE venues
            SET name = ?, location = ?, description = ?,
                capacity = ?, facilities = ?
            WHERE id = ?
        """;

        try (
            Connection con = Database.connect();
            PreparedStatement ps = con.prepareStatement(sql)
        ) {
            ps.setString(1, nameField.getText().trim());
            ps.setString(2, locationField.getText().trim());
            ps.setString(3, descriptionArea.getText().trim());
            ps.setInt(4, Integer.parseInt(
                capacityField.getText().trim()
            ));
            ps.setString(5, facilitiesField.getText().trim());
            ps.setInt(6, selectedVenueId);

            ps.executeUpdate();

            JOptionPane.showMessageDialog(
                this, "Venue updated successfully!"
            );

            clearForm();
            loadVenues();

        } catch (SQLException e) {
            showError("Could not update venue: " + e.getMessage());
        }
    }

    private void deleteVenue() {
        if (selectedVenueId == -1) {
            showError("Select a venue to delete.");
            return;
        }

        int confirm = JOptionPane.showConfirmDialog(
            this,
            "Are you sure you want to delete this venue?",
            "Confirm Deletion",
            JOptionPane.YES_NO_OPTION
        );

        if (confirm != JOptionPane.YES_OPTION) {
            return;
        }

        // Do not delete a venue that has booking records.
        String checkSql = """
            SELECT COUNT(*)
            FROM venue_bookings
            WHERE venue_id = ?
        """;

        try (Connection con = Database.connect()) {

            try (PreparedStatement check =
                    con.prepareStatement(checkSql)) {

                check.setInt(1, selectedVenueId);

                try (ResultSet rs = check.executeQuery()) {
                    if (rs.next() && rs.getInt(1) > 0) {
                        showError(
                            "This venue has booking records. " +
                            "It cannot be deleted."
                        );
                        return;
                    }
                }
            }

            String deleteSql =
                "DELETE FROM venues WHERE id = ?";

            try (PreparedStatement ps =
                    con.prepareStatement(deleteSql)) {

                ps.setInt(1, selectedVenueId);
                ps.executeUpdate();
            }

            JOptionPane.showMessageDialog(
                this, "Venue deleted successfully!"
            );

            clearForm();
            loadVenues();

        } catch (SQLException e) {
            showError("Could not delete venue: " + e.getMessage());
        }
    }

    private void clearForm() {
        selectedVenueId = -1;

        nameField.setText("");
        locationField.setText("");
        capacityField.setText("");
        facilitiesField.setText("");
        descriptionArea.setText("");

        venueTable.clearSelection();
    }

    private void showError(String message) {
        JOptionPane.showMessageDialog(
            this,
            message,
            "CampusConnect",
            JOptionPane.ERROR_MESSAGE
        );
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() ->
            new VenueManagementGUI().setVisible(true)
        );
    }
}
