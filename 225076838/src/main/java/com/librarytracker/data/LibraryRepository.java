package com.librarytracker.data;

import com.librarytracker.model.Book;
import com.librarytracker.model.LoanRecord;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.OffsetDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

public final class LibraryRepository {
    private final String connectionUrl;

    public LibraryRepository(Path databasePath) throws IOException, SQLException {
        Path absolutePath = databasePath.toAbsolutePath();
        Path parent = absolutePath.getParent();
        if (parent != null) {
            Files.createDirectories(parent);
        }
        connectionUrl = "jdbc:sqlite:" + absolutePath;
        initializeDatabase();
    }

    public List<Book> getBooks() throws SQLException {
        String sql = "SELECT book_id, title, available, borrower_name, last_return_time " +
                "FROM books ORDER BY title COLLATE NOCASE";
        List<Book> books = new ArrayList<>();
        try (Connection connection = openConnection();
             Statement statement = connection.createStatement();
             ResultSet results = statement.executeQuery(sql)) {
            while (results.next()) {
                books.add(new Book(
                        results.getString("book_id"),
                        results.getString("title"),
                        results.getInt("available") == 1,
                        results.getString("borrower_name"),
                        results.getString("last_return_time")
                ));
            }
        }
        return books;
    }

    public List<LoanRecord> getLoanHistory() throws SQLException {
        String sql = """
                SELECT books.title, loans.borrower_name, loans.borrowed_at, loans.returned_at
                FROM loans
                JOIN books ON books.book_id = loans.book_id
                ORDER BY loans.id DESC
                """;
        List<LoanRecord> records = new ArrayList<>();
        try (Connection connection = openConnection();
             Statement statement = connection.createStatement();
             ResultSet results = statement.executeQuery(sql)) {
            while (results.next()) {
                records.add(new LoanRecord(
                        results.getString("title"),
                        results.getString("borrower_name"),
                        results.getString("borrowed_at"),
                        results.getString("returned_at")
                ));
            }
        }
        return records;
    }

    public void borrowBook(String bookId, String studentName) throws SQLException {
        String name = studentName == null ? "" : studentName.trim();
        if (name.isEmpty()) {
            throw new IllegalArgumentException("Please add a name before borrowing a book.");
        }

        try (Connection connection = openConnection()) {
            connection.setAutoCommit(false);
            try {
                try (PreparedStatement query = connection.prepareStatement(
                        "SELECT available FROM books WHERE book_id = ?")) {
                    query.setString(1, bookId);
                    try (ResultSet result = query.executeQuery()) {
                        if (!result.next()) {
                            throw new IllegalStateException("That book isn't in the list anymore. Please update and try again.");
                        }
                        if (result.getInt("available") == 0) {
                            throw new IllegalStateException("That book is already out.");
                        }
                    }
                }

                String borrowedAt = now();
                try (PreparedStatement update = connection.prepareStatement(
                        "UPDATE books SET available = 0, borrower_name = ? WHERE book_id = ? AND available = 1")) {
                    update.setString(1, name);
                    update.setString(2, bookId);
                    if (update.executeUpdate() != 1) {
                        throw new IllegalStateException("Someone just borrowed it. Update and try again.");
                    }
                }
                try (PreparedStatement insert = connection.prepareStatement(
                        "INSERT INTO loans (book_id, borrower_name, borrowed_at) VALUES (?, ?, ?)")) {
                    insert.setString(1, bookId);
                    insert.setString(2, name);
                    insert.setString(3, borrowedAt);
                    insert.executeUpdate();
                }
                connection.commit();
            } catch (SQLException | RuntimeException exception) {
                connection.rollback();
                throw exception;
            }
        }
    }

    public String returnBook(String bookId) throws SQLException {
        try (Connection connection = openConnection()) {
            connection.setAutoCommit(false);
            try {
                try (PreparedStatement query = connection.prepareStatement(
                        "SELECT available FROM books WHERE book_id = ?")) {
                    query.setString(1, bookId);
                    try (ResultSet result = query.executeQuery()) {
                        if (!result.next()) {
                            throw new IllegalStateException("That book isn't in the list anymore. Please update and try again.");
                        }
                        if (result.getInt("available") == 1) {
                            throw new IllegalStateException("That book is already back.");
                        }
                    }
                }

                String returnedAt = now();
                try (PreparedStatement update = connection.prepareStatement(
                        "UPDATE books SET available = 1, borrower_name = NULL, last_return_time = ? " +
                                "WHERE book_id = ? AND available = 0")) {
                    update.setString(1, returnedAt);
                    update.setString(2, bookId);
                    if (update.executeUpdate() != 1) {
                        throw new IllegalStateException("The status changed. Update and try again.");
                    }
                }
                try (PreparedStatement updateLoan = connection.prepareStatement(
                        "UPDATE loans SET returned_at = ? WHERE book_id = ? AND returned_at IS NULL")) {
                    updateLoan.setString(1, returnedAt);
                    updateLoan.setString(2, bookId);
                    if (updateLoan.executeUpdate() != 1) {
                        throw new SQLException("The active loan record could not be found.");
                    }
                }
                connection.commit();
                return returnedAt;
            } catch (SQLException | RuntimeException exception) {
                connection.rollback();
                throw exception;
            }
        }
    }

    private void initializeDatabase() throws SQLException {
        try (Connection connection = openConnection();
             Statement statement = connection.createStatement()) {
            statement.execute("""
                    CREATE TABLE IF NOT EXISTS books (
                        book_id TEXT PRIMARY KEY,
                        title TEXT NOT NULL UNIQUE,
                        available INTEGER NOT NULL DEFAULT 1 CHECK (available IN (0, 1)),
                        borrower_name TEXT,
                        last_return_time TEXT
                    )
                    """);
            statement.execute("""
                    CREATE TABLE IF NOT EXISTS loans (
                        id INTEGER PRIMARY KEY AUTOINCREMENT,
                        book_id TEXT NOT NULL REFERENCES books(book_id),
                        borrower_name TEXT NOT NULL,
                        borrowed_at TEXT NOT NULL,
                        returned_at TEXT
                    )
                    """);
        }
        seedBooks();
    }

    private void seedBooks() throws SQLException {
        String[][] starterBooks = {
                {"BK-001", "Introduction to Computer Science"},
                {"BK-002", "Database Systems Fundamentals"},
                {"BK-003", "Object-Oriented Programming with Java"},
                {"BK-004", "Information Systems and Technology"},
                {"BK-005", "Research Methods for Students"}
        };
        try (Connection connection = openConnection();
             PreparedStatement insert = connection.prepareStatement(
                     "INSERT OR IGNORE INTO books (book_id, title) VALUES (?, ?)")) {
            for (String[] book : starterBooks) {
                insert.setString(1, book[0]);
                insert.setString(2, book[1]);
                insert.addBatch();
            }
            insert.executeBatch();
        }
    }

    private Connection openConnection() throws SQLException {
        Connection connection = DriverManager.getConnection(connectionUrl);
        try (Statement statement = connection.createStatement()) {
            statement.execute("PRAGMA foreign_keys = ON");
        }
        return connection;
    }

    private static String now() {
        return OffsetDateTime.now().format(DateTimeFormatter.ISO_OFFSET_DATE_TIME);
    }
}
