
package com.librarysystem.model;

public class Book {

    private String bookid;
    private String bookname;
    private String author;
    private String status;

    // Constructor
    public Book(String bookid, String bookname, String author, String status) {
        this.bookid = bookid;
        this.bookname = bookname;
        this.author = author;
        this.status = status;
    }

    // Getters
    public String getBookid() {
        return bookid;
    }

    public String getBookname() {
        return bookname;
    }

    public String getAuthor() {
        return author;
    }

    public String getStatus() {
        return status;
    }

    // Setters
    public void setBookid(String bookid) {
        this.bookid = bookid;
    }

    public void setBookname(String bookname) {
        this.bookname = bookname;
    }

    public void setAuthor(String author) {
        this.author = author;
    }

    public void setStatus(String status) {
        this.status = status;
    }
}
