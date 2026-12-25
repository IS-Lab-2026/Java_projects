
public class Venue {

    private int id;
    private String name;
    private String location;
    private String description;
    private int capacity;
    private String facilities;

    public Venue(
            int id,
            String name,
            String location,
            String description,
            int capacity,
            String facilities) {

        this.id = id;
        this.name = name;
        this.location = location;
        this.description = description;
        this.capacity = capacity;
        this.facilities = facilities;
    }

    public int getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getLocation() {
        return location;
    }

    public String getDescription() {
        return description;
    }

    public int getCapacity() {
        return capacity;
    }

    public String getFacilities() {
        return facilities;
    }

    @Override
    public String toString() {
        return name + " - " + location;
    }
}
