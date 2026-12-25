package com.librarysystem.controller;

import com.librarysystem.dao.BookDAO;
import com.librarysystem.model.Book;
import java.util.ArrayList;

public class BookController {

    private BookDAO bookdao = new BookDAO();
public boolean addBook(String bookid, String bookname, String author) {

    Book book = new Book(bookid, bookname, author, "Available");

    return bookdao.addBook(book);
}
public ArrayList<Book> getAllBooks() {

    return bookdao.getAllBooks();
}
public boolean updateBook(String bookid, String bookname, String author) {

    Book book = new Book(bookid, bookname, author, "Available");

    return bookdao.updateBook(book);
}
public boolean deleteBook(String bookid) {

    return bookdao.deleteBook(bookid);
}
}
