package moviebookingsystem.controller;

import moviebookingsystem.dao.BookingDao;
import moviebookingsystem.model.Booking;
import java.util.List;

public class BookingController {

    private BookingDao bookingDao;

    public BookingController() {
        bookingDao = new BookingDao();
    }

    public boolean addBooking(Booking booking) {
        return bookingDao.addBooking(booking);
    }

    public List<Booking> getAllBookings() {
        return bookingDao.getAllBookings();
    }

    public boolean updateBooking(Booking booking) {
        return bookingDao.updateBooking(booking);
    }

    public boolean deleteBooking(int bookingId) {
        return bookingDao.deleteBooking(bookingId);
    }
}
