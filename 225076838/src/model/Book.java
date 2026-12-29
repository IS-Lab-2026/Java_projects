package com.librarytracker.model;

public final class Book {
    private final String bookId;
    private final String title;
    private final boolean available;
    private final String borrowerName;
    private final String returnTime;

    public Book(String bookId, String title, boolean available, String borrowerName, String returnTime) {
        this.bookId = bookId;
        this.title = title;
        this.available = available;
        this.borrowerName = borrowerName;
        this.returnTime = returnTime;
    }

    public String getBookId() {
        return bookId;
    }

    public String getTitle() {
        return title;
    }

    public boolean isAvailable() {
        return available;
    }

    public String getBorrowerName() {
        return borrowerName;
    }

    public String getReturnTime() {
        return returnTime;
    }

    @Override
    public String toString() {
        return title + (available ? "  -  Available" : "  -  Borrowed by " + borrowerName);
    }
}
