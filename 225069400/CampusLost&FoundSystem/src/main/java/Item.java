public abstract class Item {

    private String id;
    private String name;
    private String category;
    private String description;
    private String location;
    private String date;
    private String status;

    public Item(String id, String name, String category, String description, String location, String date, String status) {
        this.id = id;
        this.name = name;
        this.category = category;
        this.description = description;
        this.location = location;
        this.date = date;
        this.status = status;
    }

    public abstract String getType();

    public String getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getCategory() {
        return category;
    }

    public String getDescription() {
        return description;
    }

    public String getLocation() {
        return location;
    }

    public String getDate() {
        return date;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String toString() {
        return "[" + id + "] " + name + " (" + category + ") - " + location + " on " + date + " [" + status + "]";
    }
}
