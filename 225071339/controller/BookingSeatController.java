package moviebookingsystem.controller;

import moviebookingsystem.dao.BookingSeatDao;
import moviebookingsystem.model.BookingSeat;
import java.util.List;

public class BookingSeatController {

    private BookingSeatDao bookingSeatDao;

    public BookingSeatController() {
        bookingSeatDao = new BookingSeatDao();
    }

    public boolean addBookingSeat(BookingSeat bookingSeat) {
        return bookingSeatDao.addBookingSeat(bookingSeat);
    }

    public List<BookingSeat> getAllBookingSeats() {
        return bookingSeatDao.getAllBookingSeats();
    }

    public boolean updateBookingSeat(BookingSeat bookingSeat, int oldSeatId) {
        return bookingSeatDao.updateBookingSeat(bookingSeat, oldSeatId);
    }

    public boolean deleteBookingSeat(int bookingId, int seatId) {
        return bookingSeatDao.deleteBookingSeat(bookingId, seatId);
    }
}
