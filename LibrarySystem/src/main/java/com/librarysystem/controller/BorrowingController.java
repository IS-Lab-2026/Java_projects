
package com.librarysystem.controller;

import com.librarysystem.dao.BorrowingDAO;
import com.librarysystem.model.Borrowing;
import java.util.ArrayList;

public class BorrowingController {

    private BorrowingDAO borrowingdao = new BorrowingDAO();

   public String borrowBook(int borrowingid, String studentid,
        String bookid, String borrowdate, String returndate) {

    Borrowing borrowing = new Borrowing(
            borrowingid, studentid, bookid,
            borrowdate, returndate, "Borrowed");

    return borrowingdao.borrowBook(borrowing);
}
    public ArrayList<Borrowing> getAllBorrowings() {
        return borrowingdao.getAllBorrowings();
    }

    public boolean returnBook(int borrowingid) {
        return borrowingdao.returnBook(borrowingid);
    }
    public boolean deleteBorrowing(int borrowingid) {
    return borrowingdao.deleteBorrowing(borrowingid);
}
}
