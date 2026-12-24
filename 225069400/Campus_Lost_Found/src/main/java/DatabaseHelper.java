import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Statement;
import java.util.List;

public class DatabaseHelper {

    private static final String URL = "jdbc:mysql://localhost:3306/campus_lost_found";
    private static final String USER = "root";
    private static final String PASS = "";

    public static Connection connect() throws Exception {
        Class.forName("com.mysql.cj.jdbc.Driver");
        return DriverManager.getConnection(URL, USER, PASS);
    }

    public static void saveItem(Item item, String type) {
        String query = "INSERT INTO items VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
        try {
            Connection con = connect();
            PreparedStatement ps = con.prepareStatement(query);
            ps.setString(1, item.getId());
            ps.setString(2, type);
            ps.setString(3, item.getName());
            ps.setString(4, item.getCategory());
            ps.setString(5, item.getDescription());
            ps.setString(6, item.getLocation());
            ps.setString(7, item.getDate());
            ps.setString(8, item.getStatus());
            ps.executeUpdate();
            ps.close();
            con.close();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public static void changeStatus(String id, String status) {
        String query = "UPDATE items SET status = ? WHERE id = ?";
        try {
            Connection con = connect();
            PreparedStatement ps = con.prepareStatement(query);
            ps.setString(1, status);
            ps.setString(2, id);
            ps.executeUpdate();
            ps.close();
            con.close();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public static void deleteAll() {
        try {
            Connection con = connect();
            Statement st = con.createStatement();
            st.executeUpdate("DELETE FROM items");
            st.close();
            con.close();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public static void getItems(List<LostItem> lostList, List<FoundItem> foundList) {
        lostList.clear();
        foundList.clear();
        try {
            Connection con = connect();
            Statement st = con.createStatement();
            ResultSet rs = st.executeQuery("SELECT * FROM items");

            while (rs.next()) {
                String id = rs.getString("id");
                String type = rs.getString("report_type");
                String title = rs.getString("title");
                String cat = rs.getString("category");
                String desc = rs.getString("description");
                String loc = rs.getString("location");
                String date = rs.getString("item_date");
                String status = rs.getString("status");

                if (type.equals("Lost")) {
                    lostList.add(new LostItem(id, title, cat, desc, loc, date, status));
                } else {
                    foundList.add(new FoundItem(id, title, cat, desc, loc, date, status));
                }
            }
            rs.close();
            st.close();
            con.close();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
