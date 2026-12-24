
package moviebookingsystem.view;

import moviebookingsystem.dao.ShowtimeDao;
import moviebookingsystem.model.ShowTime;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.math.BigDecimal;
import java.sql.Date;
import java.sql.Time;
import java.util.List;

public class ShowtimeFrame extends JFrame {

    private JTable showtimeTable;

    private JTextField movieIdField;
    private JTextField hallIdField;
    private JTextField showDateField;
    private JTextField showTimeField;
    private JTextField ticketPriceField;

    private JButton addButton;
    private JButton updateButton;
    private JButton deleteButton;
    private JButton backButton;

    private ShowtimeDao showtimeDao = new ShowtimeDao();
    private DefaultTableModel tableModel;

    public ShowtimeFrame() {

        setTitle("Showtime Management");
        setSize(850, 500);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);

        // TABLE
        String[] columns = {
            "Showtime ID", "Movie ID", "Hall ID",
            "Show Date", "Show Time", "Ticket Price"
        };

        tableModel = new DefaultTableModel(columns, 0);
        showtimeTable = new JTable(tableModel);

        loadShowtimes();

        JScrollPane scrollPane = new JScrollPane(showtimeTable);

        // INPUT FIELDS
        movieIdField = new JTextField(10);
        hallIdField = new JTextField(10);
        showDateField = new JTextField(10);
        showTimeField = new JTextField(10);
        ticketPriceField = new JTextField(10);

        JPanel inputPanel = new JPanel(new GridLayout(5, 2, 10, 10));

        inputPanel.add(new JLabel("Movie ID:"));
        inputPanel.add(movieIdField);

        inputPanel.add(new JLabel("Hall ID:"));
        inputPanel.add(hallIdField);

        inputPanel.add(new JLabel("Show Date (yyyy-mm-dd):"));
        inputPanel.add(showDateField);

        inputPanel.add(new JLabel("Show Time (HH:mm:ss):"));
        inputPanel.add(showTimeField);

        inputPanel.add(new JLabel("Ticket Price:"));
        inputPanel.add(ticketPriceField);

        // BUTTONS
        addButton = new JButton("Add Showtime");
        updateButton = new JButton("Update Showtime");
        deleteButton = new JButton("Delete Showtime");
        backButton = new JButton("Back");

        JPanel buttonPanel = new JPanel();

        buttonPanel.add(addButton);
        buttonPanel.add(updateButton);
        buttonPanel.add(deleteButton);
        buttonPanel.add(backButton);

        add(inputPanel, BorderLayout.NORTH);
        add(scrollPane, BorderLayout.CENTER);
        add(buttonPanel, BorderLayout.SOUTH);

        // ADD SHOWTIME
        addButton.addActionListener(e -> saveShowtime(false));

        // UPDATE SHOWTIME
        updateButton.addActionListener(e -> saveShowtime(true));

        // DELETE SHOWTIME
        deleteButton.addActionListener(e -> {

            int row = showtimeTable.getSelectedRow();

            if (row == -1) {
                JOptionPane.showMessageDialog(this,
                        "Please select a showtime to delete.");
                return;
            }

            int showtimeId = (int) tableModel.getValueAt(row, 0);

            int confirm = JOptionPane.showConfirmDialog(
                    this,
                    "Are you sure you want to delete this showtime?",
                    "Confirm Delete",
                    JOptionPane.YES_NO_OPTION
            );

            if (confirm == JOptionPane.YES_OPTION) {

                if (showtimeDao.deleteShowtime(showtimeId)) {
                    JOptionPane.showMessageDialog(this,
                            "Showtime deleted successfully!");
                    loadShowtimes();
                    clearFields();
                } else {
                    JOptionPane.showMessageDialog(this,
                            "Failed to delete showtime.");
                }
            }
        });

        // SELECT SHOWTIME
        showtimeTable.getSelectionModel().addListSelectionListener(e -> {

            if (!e.getValueIsAdjusting()) {

                int row = showtimeTable.getSelectedRow();

                if (row != -1) {
                    movieIdField.setText(
                            tableModel.getValueAt(row, 1).toString());

                    hallIdField.setText(
                            tableModel.getValueAt(row, 2).toString());

                    showDateField.setText(
                            tableModel.getValueAt(row, 3).toString());

                    showTimeField.setText(
                            tableModel.getValueAt(row, 4).toString());

                    ticketPriceField.setText(
                            tableModel.getValueAt(row, 5).toString());
                }
            }
        });

        // BACK BUTTON
        backButton.addActionListener(e -> {
            new AdminDashboard().setVisible(true);
            dispose();
        });
    }

    // ADD OR UPDATE SHOWTIME
    private void saveShowtime(boolean update) {

        try {

            int movieId = Integer.parseInt(movieIdField.getText().trim());
            int hallId = Integer.parseInt(hallIdField.getText().trim());

            Date showDate = Date.valueOf(showDateField.getText().trim());

            Time showTime = Time.valueOf(showTimeField.getText().trim());

            BigDecimal ticketPrice =
                    new BigDecimal(ticketPriceField.getText().trim());

            if (ticketPrice.compareTo(BigDecimal.ZERO) <= 0) {
                JOptionPane.showMessageDialog(this,
                        "Ticket price must be greater than zero.");
                return;
            }

            int showtimeId = 0;

            if (update) {

                int row = showtimeTable.getSelectedRow();

                if (row == -1) {
                    JOptionPane.showMessageDialog(this,
                            "Please select a showtime to update.");
                    return;
                }

                showtimeId = (int) tableModel.getValueAt(row, 0);
            }

            ShowTime showtime = new ShowTime(
                    showtimeId,
                    movieId,
                    hallId,
                    showDate,
                    showTime,
                    ticketPrice
            );

            boolean success;

            if (update) {
                success = showtimeDao.updateShowtime(showtime);
            } else {
                success = showtimeDao.addShowtime(showtime);
            }

            if (success) {
                JOptionPane.showMessageDialog(this,
                        update ? "Showtime updated successfully!"
                               : "Showtime added successfully!");

                loadShowtimes();
                clearFields();

            } else {
                JOptionPane.showMessageDialog(this,
                        "Operation failed. Check your Movie ID and Hall ID.");
            }

        } catch (NumberFormatException ex) {

            JOptionPane.showMessageDialog(this,
                    "Please enter valid numbers for IDs and ticket price.");

        } catch (IllegalArgumentException ex) {

            JOptionPane.showMessageDialog(this,
                    "Check the date and time formats.\n"
                    + "Date: 2026-12-20\n"
                    + "Time: 14:30:00");
        }
    }

    // LOAD SHOWTIMES
    private void loadShowtimes() {

        tableModel.setRowCount(0);

        List<ShowTime> showtimes = showtimeDao.getAllShowtimes();

        for (ShowTime showtime : showtimes) {

            Object[] row = {
                showtime.getShowtimeId(),
                showtime.getMovieId(),
                showtime.getHallId(),
                showtime.getShowDate(),
                showtime.getShowTime(),
                showtime.getTicketPrice()
            };

            tableModel.addRow(row);
        }
    }

    // CLEAR FIELDS
    private void clearFields() {

        movieIdField.setText("");
        hallIdField.setText("");
        showDateField.setText("");
        showTimeField.setText("");
        ticketPriceField.setText("");
    }
}
