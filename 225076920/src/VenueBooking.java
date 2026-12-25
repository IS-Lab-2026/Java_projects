
public class VenueBooking {

    private int id;
    private String venueName;
    private String eventTitle;
    private String bookingDate;
    private String startTime;
    private String endTime;
    private String status;

    public VenueBooking(
            int id,
            String venueName,
            String eventTitle,
            String bookingDate,
            String startTime,
            String endTime,
            String status) {

        this.id = id;
        this.venueName = venueName;
        this.eventTitle = eventTitle;
        this.bookingDate = bookingDate;
        this.startTime = startTime;
        this.endTime = endTime;
        this.status = status;
    }

    public int getId() {
        return id;
    }

    public String getVenueName() {
        return venueName;
    }

    public String getEventTitle() {
        return eventTitle;
    }

    public String getBookingDate() {
        return bookingDate;
    }

    public String getStartTime() {
        return startTime;
    }

    public String getEndTime() {
        return endTime;
    }

    public String getStatus() {
        return status;
    }
}
