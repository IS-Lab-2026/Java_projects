# My Library

A Java Swing desktop application for borrowing books, recording returns, and viewing current availability and loan history. It follows MVC: `model` holds the library entities, `view` builds the Swing screens, `controller` handles user actions and validation, and `data` persists state in SQLite.

## Requirements

- Java 17 or newer
- Maven 3.8 or newer

## Run

From this directory, run:

```text
mvn clean compile exec:java
```

The SQLite database is created at `data/library-tracker.db` on first launch. A small starter catalog is seeded automatically. Loan history, borrower names, and exact borrow/return timestamps remain saved between launches.

## Main screens

- **Welcome menu:** open the borrow/return form, check books and loan history, or close.
- **Borrow or return:** choose a book, enter a name, then borrow or return it. Borrowing requires a name.
- **Books & loan history:** see what is on the shelf, what is out, and the full loan history.
