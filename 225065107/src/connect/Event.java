package connect;

import java.time.LocalDate;

public class Event {
    private int id;
    private final String title;
    private final String description;
    private final LocalDate date;
    private final String location;
    private final String category;
    private final int campusId;
    private final String campusName; // filled when reading from the database
    private final int organizerId;

    public Event(int id, String title, String description, LocalDate date, String location,
                 String category, int campusId, String campusName, int organizerId) {
        this.id = id;
        this.title = title;
        this.description = description;
        this.date = date;
        this.location = location;
        this.category = category;
        this.campusId = campusId;
        this.campusName = campusName;
        this.organizerId = organizerId;
    }

    public int getId() { return id; }
    public String getTitle() { return title; }
    public String getDescription() { return description; }
    public LocalDate getDate() { return date; }
    public String getLocation() { return location; }
    public String getCategory() { return category; }
    public int getCampusId() { return campusId; }
    public String getCampusName() { return campusName; }
    public int getOrganizerId() { return organizerId; }

    @Override
    public String toString() {
        return String.format("[%d] %s | %s | %s | %s | %s", id, title, date, category, location, campusName);
    }
}
