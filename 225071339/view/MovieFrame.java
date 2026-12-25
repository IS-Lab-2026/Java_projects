

package moviebookingsystem.view;

import moviebookingsystem.dao.MovieDao;
import moviebookingsystem.model.Movie;
import javax.swing.table.DefaultTableModel;
import java.util.List;
import javax.swing.*;
import java.awt.*;

public class MovieFrame extends JFrame {

    private JTextField titleField;
    private JTextField genreField;
    private JTextField durationField;
    private JTextArea descriptionArea;

    private JTable movieTable;
    private JButton addButton;
    private JButton updateButton;
    private JButton deleteButton;
    private JButton backButton;

    private MovieDao movieDao = new MovieDao();
    private DefaultTableModel tableModel;

    public MovieFrame() {

        setTitle("Movie Management");
        setSize(700, 450);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        String[] columns = {
            "Movie ID", "Title", "Genre", "Duration", "Description"
        };

        tableModel = new DefaultTableModel(columns, 0);
        movieTable = new JTable(tableModel);

        loadMovies();

        JScrollPane scrollPane = new JScrollPane(movieTable);

        titleField = new JTextField(15);
        genreField = new JTextField(15);
        durationField = new JTextField(15);
        descriptionArea = new JTextArea(3, 15);

        JPanel inputPanel = new JPanel(new GridLayout(4, 2, 10, 10));

        inputPanel.add(new JLabel("Movie Title:"));
        inputPanel.add(titleField);

        inputPanel.add(new JLabel("Genre:"));
        inputPanel.add(genreField);

        inputPanel.add(new JLabel("Duration (minutes):"));
        inputPanel.add(durationField);

        inputPanel.add(new JLabel("Description:"));
        inputPanel.add(new JScrollPane(descriptionArea));

        addButton = new JButton("Add Movie");
        updateButton = new JButton("Update Movie");
        deleteButton = new JButton("Delete Movie");
        backButton = new JButton("Back");

        JPanel buttonPanel = new JPanel();

        buttonPanel.add(addButton);
        buttonPanel.add(updateButton);
        buttonPanel.add(deleteButton);
        buttonPanel.add(backButton);

        add(inputPanel, BorderLayout.NORTH);
        add(scrollPane, BorderLayout.CENTER);
        add(buttonPanel, BorderLayout.SOUTH);

        // ADD MOVIE
        addButton.addActionListener(e -> {

            try {
                String title = titleField.getText();
                String genre = genreField.getText();
                int duration = Integer.parseInt(durationField.getText());
                String description = descriptionArea.getText();

                if (title.isEmpty() || genre.isEmpty()
                        || description.isEmpty()) {
                    JOptionPane.showMessageDialog(this,
                            "Please fill in all fields.");
                    return;
                }

                Movie movie = new Movie(
                        0, title, genre, duration, description
                );

                boolean success = movieDao.addMovie(movie);

                if (success) {
                    JOptionPane.showMessageDialog(this,
                            "Movie added successfully!");
                    loadMovies();
                    clearFields();
                } else {
                    JOptionPane.showMessageDialog(this,
                            "Failed to add movie.");
                }

            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(this,
                        "Please enter a valid number for duration.");
            }
        });

        // DELETE MOVIE
        deleteButton.addActionListener(e -> {

            int selectedRow = movieTable.getSelectedRow();

            if (selectedRow == -1) {
                JOptionPane.showMessageDialog(this,
                        "Please select a movie to delete.");
                return;
            }

            int movieId = (int) tableModel.getValueAt(selectedRow, 0);

            int confirm = JOptionPane.showConfirmDialog(this,
                    "Are you sure you want to delete this movie?",
                    "Confirm Delete",
                    JOptionPane.YES_NO_OPTION);

            if (confirm == JOptionPane.YES_OPTION) {

                boolean success = movieDao.deleteMovie(movieId);

                if (success) {
                    JOptionPane.showMessageDialog(this,
                            "Movie deleted successfully!");
                    loadMovies();
                    clearFields();
                } else {
                    JOptionPane.showMessageDialog(this,
                            "Failed to delete movie.");
                }
            }
        });

        // UPDATE MOVIE
        updateButton.addActionListener(e -> {

            int selectedRow = movieTable.getSelectedRow();

            if (selectedRow == -1) {
                JOptionPane.showMessageDialog(this,
                        "Please select a movie to update.");
                return;
            }

            int movieId = (int) tableModel.getValueAt(selectedRow, 0);

            try {
                String title = titleField.getText();
                String genre = genreField.getText();
                int duration = Integer.parseInt(durationField.getText());
                String description = descriptionArea.getText();

                if (title.isEmpty() || genre.isEmpty()
                        || description.isEmpty()) {
                    JOptionPane.showMessageDialog(this,
                            "Please fill in all fields.");
                    return;
                }

                Movie movie = new Movie(
                        movieId, title, genre, duration, description
                );

                boolean success = movieDao.updateMovie(movie);

                if (success) {
                    JOptionPane.showMessageDialog(this,
                            "Movie updated successfully!");
                    loadMovies();
                    clearFields();
                } else {
                    JOptionPane.showMessageDialog(this,
                            "Failed to update movie.");
                }

            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(this,
                        "Please enter a valid number for duration.");
            }
        });

        // SELECT MOVIE FROM TABLE
        movieTable.getSelectionModel().addListSelectionListener(e -> {

            if (!e.getValueIsAdjusting()) {

                int selectedRow = movieTable.getSelectedRow();

                if (selectedRow != -1) {
                    titleField.setText(
                            tableModel.getValueAt(selectedRow, 1).toString());

                    genreField.setText(
                            tableModel.getValueAt(selectedRow, 2).toString());

                    durationField.setText(
                            tableModel.getValueAt(selectedRow, 3).toString());

                    descriptionArea.setText(
                            tableModel.getValueAt(selectedRow, 4).toString());
                }
            }
        });

        // BACK BUTTON
        backButton.addActionListener(e -> {
            new AdminDashboard().setVisible(true);
            dispose();
        });
    }

    // LOAD MOVIES FROM DATABASE
    private void loadMovies() {

        tableModel.setRowCount(0);

        List<Movie> movies = movieDao.getAllMovies();

        for (Movie movie : movies) {

            Object[] row = {
                movie.getMovieId(),
                movie.getTitle(),
                movie.getGenre(),
                movie.getDuration(),
                movie.getDescription()
            };

            tableModel.addRow(row);
        }
    }

    // CLEAR INPUT FIELDS
    private void clearFields() {
        titleField.setText("");
        genreField.setText("");
        durationField.setText("");
        descriptionArea.setText("");
    }
}
