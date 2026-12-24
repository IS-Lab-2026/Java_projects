public class LostItem extends Item {

    public LostItem(String id, String name, String category, String description, String location, String date, String status) {
        super(id, name, category, description, location, date, status);
    }

    public String getType() {
        return "LOST";
    }
}
