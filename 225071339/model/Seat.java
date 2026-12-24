package moviebookingsystem.model;

public class Seat {

    // Attributes
    private int seatId;
    private int hallId;
    private String seatNumber;

    // Constructor
    public Seat(int seatId, int hallId, String seatNumber) {
        this.seatId = seatId;
        this.hallId = hallId;
        this.seatNumber = seatNumber;
    }

    // Getters and Setters

    public int getSeatId() {
        return seatId;
    }

    public void setSeatId(int seatId) {
        this.seatId = seatId;
    }

    public int getHallId() {
        return hallId;
    }

    public void setHallId(int hallId) {
        this.hallId = hallId;
    }

    public String getSeatNumber() {
        return seatNumber;
    }

    public void setSeatNumber(String seatNumber) {
        this.seatNumber = seatNumber;
    }
}