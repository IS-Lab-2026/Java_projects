package com.librarytracker.model;

public final class LoanRecord {
    private final String bookTitle;
    private final String borrowerName;
    private final String borrowedAt;
    private final String returnedAt;

    public LoanRecord(String bookTitle, String borrowerName, String borrowedAt, String returnedAt) {
        this.bookTitle = bookTitle;
        this.borrowerName = borrowerName;
        this.borrowedAt = borrowedAt;
        this.returnedAt = returnedAt;
    }

    public String getBookTitle() {
        return bookTitle;
    }

    public String getBorrowerName() {
        return borrowerName;
    }

    public String getBorrowedAt() {
        return borrowedAt;
    }

    public String getReturnedAt() {
        return returnedAt;
    }
}
