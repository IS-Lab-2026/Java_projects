import javax.swing.JOptionPane;
import java.util.ArrayList;
import java.util.List;

public class Main {

    static MainFrame frame;
    static List<LostItem> lostItems = new ArrayList<>();
    static List<FoundItem> foundItems = new ArrayList<>();

    public static void main(String[] args) {
        frame = new MainFrame();

       
        DatabaseHelper.getItems(lostItems, foundItems);
        updateLists("");

        frame.addSubmitListener(e -> submitItem());
        frame.addClearFormListener(e -> frame.clearForm());
        frame.addSearchListener(e -> searchItems());
        frame.addMatchListener(e -> matchItems());
        frame.addReturnListener(e -> markReturned());
        frame.addClearAllListener(e -> clearAll());

        frame.setVisible(true);
    }

    static void submitItem() {
        String type = frame.getReportType();
        String name = frame.getItemName();
        String category = frame.getCategory();
        String location = frame.getItemLocation();
        String date = frame.getDate();
        String contact = frame.getContact();

        if (name.equals("") || category.equals("") || location.equals("")) {
            frame.showMessage("Please fill Item Name, Category, and Location.");
            return;
        }

        if (type.equals("Lost")) {
            String id = "L-" + (lostItems.size() + 1);
            LostItem item = new LostItem(id, name, category, contact, location, date, "Open");
            lostItems.add(item);
            DatabaseHelper.saveItem(item, "Lost");
        } else {
            String id = "F-" + (foundItems.size() + 1);
            FoundItem item = new FoundItem(id, name, category, contact, location, date, "Open");
            foundItems.add(item);
            DatabaseHelper.saveItem(item, "Found");
        }

        updateLists("");
        frame.clearForm();
        frame.showMessage(type + " item added.");
    }

    static void searchItems() {
        String text = frame.getSearchQuery().toLowerCase();
        updateLists(text);
    }

    static void matchItems() {
        int lIndex = frame.getSelectedLostIndex();
        int fIndex = frame.getSelectedFoundIndex();

        if (lIndex == -1 || fIndex == -1) {
            frame.showMessage("Select one Lost item and one Found item.");
            return;
        }

        LostItem lost = lostItems.get(lIndex);
        FoundItem found = foundItems.get(fIndex);

        lost.setStatus("Matched");
        found.setStatus("Matched");

        DatabaseHelper.changeStatus(lost.getId(), "Matched");
        DatabaseHelper.changeStatus(found.getId(), "Matched");

        updateLists("");
        frame.showMessage("Items matched successfully.");
    }

    static void markReturned() {
        int lIndex = frame.getSelectedLostIndex();
        int fIndex = frame.getSelectedFoundIndex();

        if (lIndex == -1 && fIndex == -1) {
            frame.showMessage("Select an item first.");
            return;
        }

        if (lIndex != -1) {
            LostItem lost = lostItems.get(lIndex);
            lost.setStatus("Returned");
            DatabaseHelper.changeStatus(lost.getId(), "Returned");
        }

        if (fIndex != -1) {
            FoundItem found = foundItems.get(fIndex);
            found.setStatus("Returned");
            DatabaseHelper.changeStatus(found.getId(), "Returned");
        }

        updateLists("");
        frame.showMessage("Status updated to Returned.");
    }

    static void clearAll() {
        int choice = JOptionPane.showConfirmDialog(frame, "Clear all records?", "Confirm", JOptionPane.YES_NO_OPTION);
        if (choice == JOptionPane.YES_OPTION) {
            lostItems.clear();
            foundItems.clear();
            DatabaseHelper.deleteAll();
            updateLists("");
        }
    }

    static void updateLists(String keyword) {
        frame.getLostListModel().clear();
        for (int i = 0; i < lostItems.size(); i++) {
            LostItem item = lostItems.get(i);
            if (keyword.equals("") || item.toString().toLowerCase().contains(keyword)) {
                frame.getLostListModel().addElement(item.toString());
            }
        }

        frame.getFoundListModel().clear();
        for (int i = 0; i < foundItems.size(); i++) {
            FoundItem item = foundItems.get(i);
            if (keyword.equals("") || item.toString().toLowerCase().contains(keyword)) {
                frame.getFoundListModel().addElement(item.toString());
            }
        }
    }
}
