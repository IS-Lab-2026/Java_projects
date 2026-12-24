package com.librarysystem.dao;

import com.librarysystem.database.DBconnection;
import com.librarysystem.model.Book;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;

public class BookDAO {
    public boolean addBook(Book book) {

    String sql = "INSERT INTO books "
            + "(book_id, book_name, author, status) "
            + "VALUES (?, ?, ?, ?)";

    try (Connection con = DBconnection.getConnection();
         PreparedStatement pst = con.prepareStatement(sql)) {

        pst.setString(1, book.getBookid());
        pst.setString(2, book.getBookname());
        pst.setString(3, book.getAuthor());
        pst.setString(4, "Available");

        pst.executeUpdate();

        return true;

    } catch (SQLException e) {
        System.out.println("Error adding book: " + e.getMessage());
        return false;
    }
}
    public ArrayList<Book> getAllBooks() {

    ArrayList<Book> books = new ArrayList<>();

   String sql = "SELECT * FROM books WHERE record_status = 'Active'";

    try (Connection con = DBconnection.getConnection();
         PreparedStatement pst = con.prepareStatement(sql);
         ResultSet rs = pst.executeQuery()) {

        while (rs.next()) {

            Book book = new Book(
                    rs.getString("book_id"),
                    rs.getString("book_name"),
                    rs.getString("author"),
                    rs.getString("status")
            );

            books.add(book);
        }

    } catch (SQLException e) {
        System.out.println("Error displaying books: " + e.getMessage());
    }

    return books;
}
public boolean updateBook(Book book) {

    String sql = "UPDATE books SET book_name = ?, "
            + "author = ? WHERE book_id = ?";

    try (Connection con = DBconnection.getConnection();
         PreparedStatement pst = con.prepareStatement(sql)) {

        pst.setString(1, book.getBookname());
        pst.setString(2, book.getAuthor());
        pst.setString(3, book.getBookid());

        int rows = pst.executeUpdate();

        return rows > 0;

    } catch (SQLException e) {
        System.out.println("Error updating book: " + e.getMessage());
        return false;
    }
}
public boolean deleteBook(String bookid) {

    String sql = "UPDATE books SET record_status = 'Inactive' "
            + "WHERE book_id = ?";

    try (Connection con = DBconnection.getConnection();
         PreparedStatement pst = con.prepareStatement(sql)) {

        pst.setString(1, bookid);

        int rows = pst.executeUpdate();

        System.out.println("Books updated: " + rows);

        return rows > 0;

    } catch (SQLException e) {
        e.printStackTrace();
        return false;
    }
}}