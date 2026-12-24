public class FoundItem extends Item {

    public FoundItem(String id, String title, String category, String description, String location, String date, String status) {
        super(id, title, category, description, location, date, status);
    }

    public String getType() {
        return "FOUND";
    }
}
