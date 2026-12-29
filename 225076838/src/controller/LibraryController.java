package com.librarytracker.controller;

import com.librarytracker.data.LibraryRepository;
import com.librarytracker.model.Book;
import com.librarytracker.model.LoanRecord;
import com.librarytracker.view.LibraryTrackerView;

import java.sql.SQLException;
import java.util.List;
import java.time.OffsetDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.FormatStyle;
import java.util.Locale;

public final class LibraryController {
    private final LibraryRepository repository;
    private final LibraryTrackerView view;

    public LibraryController(LibraryRepository repository, LibraryTrackerView view) {
        this.repository = repository;
        this.view = view;
        view.setBorrowHandler(this::borrowSelectedBook);
        view.setReturnHandler(this::returnSelectedBook);
        view.setRefreshHandler(this::refreshData);
    }

    public void start() {
        refreshData();
        view.showWindow();
    }

    private void borrowSelectedBook() {
        String bookId = view.getSelectedBookId();
        if (bookId == null) {
            view.showWarning("Please choose a book first.");
            return;
        }
        try {
            repository.borrowBook(bookId, view.getStudentName());
            view.showInformation("All set — the book is borrowed.");
            refreshData();
        } catch (IllegalArgumentException | IllegalStateException exception) {
            view.showWarning(exception.getMessage());
        } catch (SQLException exception) {
            view.showError("We couldn't save that borrow. Please try again.");
        }
    }

    private void returnSelectedBook() {
        String bookId = view.getSelectedBookId();
        if (bookId == null) {
            view.showWarning("Please choose a book first.");
            return;
        }
        try {
            String returnedAt = repository.returnBook(bookId);
            view.showInformation("Returned — thanks!");
            refreshData();
        } catch (IllegalStateException exception) {
            view.showWarning(exception.getMessage());
        } catch (SQLException exception) {
            view.showError("We couldn't save that return. Please try again.");
        }
    }

    private void refreshData() {
        try {
            List<Book> books = repository.getBooks();
            List<LoanRecord> history = repository.getLoanHistory();
            view.setBooks(books);
            view.setStatusLog(formatStatusLog(books, history));
        } catch (SQLException exception) {
            view.showError("We couldn't load the books right now. Please try again.");
        }
    }

    private static String formatStatusLog(List<Book> books, List<LoanRecord> history) {
        StringBuilder log = new StringBuilder("BOOKS RIGHT NOW\n");
        log.append("--------------------------------------------------------\n");
        for (Book book : books) {
            log.append(book.getTitle()).append("  |  ");
            if (book.isAvailable()) {
                log.append("On the shelf");
            } else {
                log.append("Out with ").append(book.getBorrowerName());
            }
            if (book.getReturnTime() != null) {
                log.append("  |  Last returned: ").append(formatTimestamp(book.getReturnTime()));
            }
            log.append('\n');
        }

        log.append("\nLOAN HISTORY\n");
        log.append("--------------------------------------------------------\n");
        if (history.isEmpty()) {
            log.append("Nothing has been borrowed or returned yet.\n");
        } else {
            for (LoanRecord record : history) {
                log.append(record.getBookTitle())
                        .append("  |  ")
                        .append(record.getBorrowerName())
                        .append("  |  Borrowed: ")
                        .append(formatTimestamp(record.getBorrowedAt()))
                        .append("  |  Returned: ")
                        .append(record.getReturnedAt() == null ? "Not yet" : formatTimestamp(record.getReturnedAt()))
                        .append('\n');
            }
        }
        return log.toString();
    }

    private static String formatTimestamp(String timestamp) {
        try {
            return OffsetDateTime.parse(timestamp)
                    .format(DateTimeFormatter.ofLocalizedDateTime(FormatStyle.MEDIUM)
                            .withLocale(Locale.getDefault()));
        } catch (RuntimeException exception) {
            return timestamp;
        }
    }
}
