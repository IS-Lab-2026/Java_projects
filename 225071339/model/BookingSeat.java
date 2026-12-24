package moviebookingsystem.model;

public class BookingSeat {

    private int bookingId;
    private int seatId;
    private int showtimeId;

    public BookingSeat(int bookingId, int seatId, int showtimeId) {
        this.bookingId = bookingId;
        this.seatId = seatId;
        this.showtimeId = showtimeId;
    }

    public int getBookingId() {
        return bookingId;
    }

    public void setBookingId(int bookingId) {
        this.bookingId = bookingId;
    }

    public int getSeatId() {
        return seatId;
    }

    public void setSeatId(int seatId) {
        this.seatId = seatId;
    }

    public int getShowtimeId() {
        return showtimeId;
    }

    public void setShowtimeId(int showtimeId) {
        this.showtimeId = showtimeId;
    }
}
