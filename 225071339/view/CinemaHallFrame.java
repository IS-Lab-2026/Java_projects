
package moviebookingsystem.view;

import moviebookingsystem.dao.CinemaHallDao;
import moviebookingsystem.model.CinemaHall;
import javax.swing.table.DefaultTableModel;
import java.util.List;
import javax.swing.*;
import java.awt.*;

public class CinemaHallFrame extends JFrame {

    private JTable hallTable;
    private JButton addButton;
    private JButton updateButton;
    private JButton deleteButton;
    private JButton backButton;

    private JTextField hallNameField;

    private CinemaHallDao hallDao = new CinemaHallDao();
    private DefaultTableModel tableModel;

    public CinemaHallFrame() {

        setTitle("Cinema Hall Management");
        setSize(600, 400);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);

        String[] columns = {"Hall ID", "Hall Name"};

        tableModel = new DefaultTableModel(columns, 0);
        hallTable = new JTable(tableModel);

        loadHalls();

        JScrollPane scrollPane = new JScrollPane(hallTable);

        hallNameField = new JTextField(20);

        JPanel inputPanel = new JPanel(new GridLayout(1, 2, 10, 10));
        inputPanel.add(new JLabel("Hall Name:"));
        inputPanel.add(hallNameField);

        addButton = new JButton("Add Hall");
        updateButton = new JButton("Update Hall");
        deleteButton = new JButton("Delete Hall");
        backButton = new JButton("Back");

        JPanel buttonPanel = new JPanel();
        buttonPanel.add(addButton);
        buttonPanel.add(updateButton);
        buttonPanel.add(deleteButton);
        buttonPanel.add(backButton);

        add(inputPanel, BorderLayout.NORTH);
        add(scrollPane, BorderLayout.CENTER);
        add(buttonPanel, BorderLayout.SOUTH);

        // ADD HALL
        addButton.addActionListener(e -> {

            String hallName = hallNameField.getText().trim();

            if (hallName.isEmpty()) {
                JOptionPane.showMessageDialog(this,
                        "Please enter the hall name.");
                return;
            }

            CinemaHall hall = new CinemaHall(0, hallName);

            if (hallDao.addCinemaHall(hall)) {
                JOptionPane.showMessageDialog(this,
                        "Hall added successfully!");
                loadHalls();
                clearField();
            } else {
                JOptionPane.showMessageDialog(this,
                        "Failed to add hall.");
            }
        });

        // DELETE HALL
        deleteButton.addActionListener(e -> {

            int selectedRow = hallTable.getSelectedRow();

            if (selectedRow == -1) {
                JOptionPane.showMessageDialog(this,
                        "Please select a hall.");
                return;
            }

            int hallId = (int) tableModel.getValueAt(selectedRow, 0);

            int confirm = JOptionPane.showConfirmDialog(this,
                    "Are you sure you want to delete this hall?",
                    "Confirm Delete",
                    JOptionPane.YES_NO_OPTION);

            if (confirm == JOptionPane.YES_OPTION) {

                if (hallDao.deleteCinemaHall(hallId)) {
                    JOptionPane.showMessageDialog(this,
                            "Hall deleted successfully!");
                    loadHalls();
                    clearField();
                } else {
                    JOptionPane.showMessageDialog(this,
                            "Failed to delete hall.");
                }
            }
        });

        // UPDATE HALL
        updateButton.addActionListener(e -> {

            int selectedRow = hallTable.getSelectedRow();

            if (selectedRow == -1) {
                JOptionPane.showMessageDialog(this,
                        "Please select a hall.");
                return;
            }

            String hallName = hallNameField.getText().trim();

            if (hallName.isEmpty()) {
                JOptionPane.showMessageDialog(this,
                        "Please enter the new hall name.");
                return;
            }

            int hallId = (int) tableModel.getValueAt(selectedRow, 0);

            CinemaHall hall = new CinemaHall(hallId, hallName);

            if (hallDao.updateCinemaHall(hall)) {
                JOptionPane.showMessageDialog(this,
                        "Hall updated successfully!");
                loadHalls();
                clearField();
            } else {
                JOptionPane.showMessageDialog(this,
                        "Failed to update hall.");
            }
        });

        // SELECT HALL
        hallTable.getSelectionModel().addListSelectionListener(e -> {

            if (!e.getValueIsAdjusting()) {
                int row = hallTable.getSelectedRow();

                if (row != -1) {
                    hallNameField.setText(
                            tableModel.getValueAt(row, 1).toString());
                }
            }
        });

        // BACK BUTTON
        backButton.addActionListener(e -> {
            new AdminDashboard().setVisible(true);
            dispose();
        });
    }

    // LOAD HALLS FROM DATABASE
    private void loadHalls() {

        tableModel.setRowCount(0);

        List<CinemaHall> halls = hallDao.getAllCinemaHalls();

        for (CinemaHall hall : halls) {

            Object[] row = {
                hall.getHallId(),
                hall.getHallName()
            };

            tableModel.addRow(row);
        }
    }

    // CLEAR INPUT FIELD
    private void clearField() {
        hallNameField.setText("");
    }
}

