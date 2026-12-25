package moviebookingsystem.model;

import java.math.BigDecimal;
import java.sql.Date;
import java.sql.Time;

public class ShowTime {

    // Attributes
    private int showtimeId;
    private int movieId;
    private int hallId;
    private Date showDate;
    private Time showTime;
    private BigDecimal ticketPrice;

    // Constructor
    public ShowTime(int showtimeId, int movieId, int hallId,
                    Date showDate, Time showTime, BigDecimal ticketPrice) {

        this.showtimeId = showtimeId;
        this.movieId = movieId;
        this.hallId = hallId;
        this.showDate = showDate;
        this.showTime = showTime;
        this.ticketPrice = ticketPrice;
    }

    // Getters and Setters

    public int getShowtimeId() {
        return showtimeId;
    }

    public void setShowtimeId(int showtimeId) {
        this.showtimeId = showtimeId;
    }

    public int getMovieId() {
        return movieId;
    }

    public void setMovieId(int movieId) {
        this.movieId = movieId;
    }

    public int getHallId() {
        return hallId;
    }

    public void setHallId(int hallId) {
        this.hallId = hallId;
    }

    public Date getShowDate() {
        return showDate;
    }

    public void setShowDate(Date showDate) {
        this.showDate = showDate;
    }

    public Time getShowTime() {
        return showTime;
    }

    public void setShowTime(Time showTime) {
        this.showTime = showTime;
    }

    public BigDecimal getTicketPrice() {
        return ticketPrice;
    }

    public void setTicketPrice(BigDecimal ticketPrice) {
        this.ticketPrice = ticketPrice;
    }
}
