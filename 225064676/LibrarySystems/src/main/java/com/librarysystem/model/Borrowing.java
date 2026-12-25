
package com.librarysystem.model;

public class Borrowing {

    private int borrowingid;
    private String studentid;
    private String bookid;
    private String borrowdate;
    private String returndate;
    private String status;

    // Constructor
    public Borrowing(int borrowingid, String studentid,
            String bookid, String borrowdate,
            String returndate, String status) {

        this.borrowingid = borrowingid;
        this.studentid = studentid;
        this.bookid = bookid;
        this.borrowdate = borrowdate;
        this.returndate = returndate;
        this.status = status;
    }

    // Getters
    public int getBorrowingid() {
        return borrowingid;
    }

    public String getStudentid() {
        return studentid;
    }

    public String getBookid() {
        return bookid;
    }

    public String getBorrowdate() {
        return borrowdate;
    }

    public String getReturndate() {
        return returndate;
    }

    public String getStatus() {
        return status;
    }

    // Setters
    public void setStatus(String status) {
        this.status = status;
    }
}
