
package com.librarysystem.dao;

import com.librarysystem.database.DBconnection;
import com.librarysystem.model.Borrowing;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Date;
import java.util.ArrayList;

public class BorrowingDAO {

 
public String borrowBook(Borrowing borrowing) {

    String checkstudent =
            "SELECT status FROM students WHERE student_id = ?";

    String checkbook =
            "SELECT status, record_status FROM books "
            + "WHERE book_id = ? FOR UPDATE";

    String insertsql =
            "INSERT INTO borrowings "
            + "(student_id, book_id, borrow_date, return_date, status) "
            + "VALUES (?, ?, ?, ?, ?)";

    String updatesql =
            "UPDATE books SET status = 'Borrowed' WHERE book_id = ?";

    // Check dates
    java.time.LocalDate borrow;
    java.time.LocalDate ret;

    try {
        borrow = java.time.LocalDate.parse(borrowing.getBorrowdate());
        ret = java.time.LocalDate.parse(borrowing.getReturndate());

        if (ret.isBefore(borrow)) {
            return "INVALID_DATES";
        }

    } catch (Exception e) {
        return "INVALID_DATES";
    }

    try (Connection con = DBconnection.getConnection()) {

        con.setAutoCommit(false);

        try {

            // Check student
            try (PreparedStatement pst = con.prepareStatement(checkstudent)) {

                pst.setString(1, borrowing.getStudentid());

                try (ResultSet rs = pst.executeQuery()) {

                    if (!rs.next()) {
                        con.rollback();
                        return "STUDENT_NOT_FOUND";
                    }

                    if (!"Active".equalsIgnoreCase(rs.getString("status"))) {
                        con.rollback();
                        return "STUDENT_INACTIVE";
                    }
                }
            }

            // Check book
            try (PreparedStatement pst = con.prepareStatement(checkbook)) {

                pst.setString(1, borrowing.getBookid());

                try (ResultSet rs = pst.executeQuery()) {

                    if (!rs.next()) {
                        con.rollback();
                        return "BOOK_NOT_FOUND";
                    }

                    if (!"Active".equalsIgnoreCase(rs.getString("record_status"))) {
                        con.rollback();
                        return "BOOK_NOT_FOUND";
                    }

                    if (!"Available".equalsIgnoreCase(rs.getString("status"))) {
                        con.rollback();
                        return "BOOK_UNAVAILABLE";
                    }
                }
            }

            // Insert borrowing record
            try (PreparedStatement pst = con.prepareStatement(insertsql)) {

                pst.setString(1, borrowing.getStudentid());
                pst.setString(2, borrowing.getBookid());
                pst.setDate(3, java.sql.Date.valueOf(borrow));
                pst.setDate(4, java.sql.Date.valueOf(ret));
                pst.setString(5, "Borrowed");

                pst.executeUpdate();
            }

            // Update book status
            try (PreparedStatement pst = con.prepareStatement(updatesql)) {

                pst.setString(1, borrowing.getBookid());
                pst.executeUpdate();
            }

            con.commit();
            return "SUCCESS";

        } catch (SQLException e) {

            con.rollback();
            System.out.println("Error borrowing book: " + e.getMessage());
            return "ERROR";
        }

    } catch (SQLException e) {

        System.out.println("Database error: " + e.getMessage());
        return "ERROR";
    }
}
 


    // Display all borrowing records
    public ArrayList<Borrowing> getAllBorrowings() {

        ArrayList<Borrowing> borrowings = new ArrayList<>();

        String sql = "SELECT * FROM borrowings";

        try (Connection con = DBconnection.getConnection();
             PreparedStatement pst = con.prepareStatement(sql);
             ResultSet rs = pst.executeQuery()) {

            while (rs.next()) {

                Borrowing borrowing = new Borrowing(
                        rs.getInt("borrowing_id"),
                        rs.getString("student_id"),
                        rs.getString("book_id"),
                        rs.getString("borrow_date"),
                        rs.getString("return_date"),
                        rs.getString("status")
                );

                borrowings.add(borrowing);
            }

        } catch (SQLException e) {
            System.out.println("Error displaying borrowings: " + e.getMessage());
        }

        return borrowings;
    }

    // Return a borrowed book
    public boolean returnBook(int borrowingid) {

        String selectsql =
                "SELECT book_id FROM borrowings "
                + "WHERE borrowing_id = ? AND status = 'Borrowed'";

        String updatesql =
                "UPDATE borrowings SET status = 'Returned' "
                + "WHERE borrowing_id = ? AND status = 'Borrowed'";

        String booksql =
                "UPDATE books SET status = 'Available' WHERE book_id = ?";

        try (Connection con = DBconnection.getConnection()) {

            con.setAutoCommit(false);

            try {
                String bookid;

                // Find the borrowed book
                try (PreparedStatement pst = con.prepareStatement(selectsql)) {

                    pst.setInt(1, borrowingid);

                    try (ResultSet rs = pst.executeQuery()) {

                        if (!rs.next()) {
                            con.rollback();
                            return false;
                        }

                        bookid = rs.getString("book_id");
                    }
                }

                // Mark borrowing record as returned
                try (PreparedStatement pst = con.prepareStatement(updatesql)) {

                    pst.setInt(1, borrowingid);
                    pst.executeUpdate();
                }

                // Make the book available again
                try (PreparedStatement pst = con.prepareStatement(booksql)) {

                    pst.setString(1, bookid);
                    pst.executeUpdate();
                }

                con.commit();
                return true;

            } catch (SQLException e) {

                con.rollback();
                System.out.println("Error returning book: " + e.getMessage());
                return false;
            }

        } catch (SQLException e) {
            System.out.println("Database error: " + e.getMessage());
            return false;
        }
    }

public boolean deleteBorrowing(int borrowingid) {

    String sql = "DELETE FROM borrowings WHERE borrowing_id = ?";

    try (Connection con = DBconnection.getConnection();
         PreparedStatement pst = con.prepareStatement(sql)) {

        pst.setInt(1, borrowingid);

        int rows = pst.executeUpdate();

        return rows > 0;

    } catch (SQLException e) {
        System.out.println("Error deleting borrowing: " + e.getMessage());
        return false;
    }
}
}
