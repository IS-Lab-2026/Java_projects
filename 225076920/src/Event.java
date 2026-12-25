
public class Event {

    private int id;
    private String title;
    private String description;
    private String category;
    private String eventDate;
    private String startTime;
    private String endTime;
    private String venue;
    private String imagePath;

    public Event(
            int id,
            String title,
            String description,
            String category,
            String eventDate,
            String startTime,
            String endTime,
            String venue,
            String imagePath) {

        this.id = id;
        this.title = title;
        this.description = description;
        this.category = category;
        this.eventDate = eventDate;
        this.startTime = startTime;
        this.endTime = endTime;
        this.venue = venue;
        this.imagePath = imagePath;
    }

    public int getId() {
        return id;
    }

    public String getTitle() {
        return title;
    }

    public String getDescription() {
        return description;
    }

    public String getCategory() {
        return category;
    }

    public String getEventDate() {
        return eventDate;
    }

    public String getStartTime() {
        return startTime;
    }

    public String getEndTime() {
        return endTime;
    }

    public String getVenue() {
        return venue;
    }

    public String getImagePath() {
        return imagePath;
    }
}
