
package personalexpensetracker;

import java.sql.Connection;

public class DatabaseTest {

    public static void main(String[] args) {

        Connection con = DBConnection.getConnection();

        if (con != null) {

            System.out.println(
                "Personal Expense Tracker is connected!"
            );

            try {
                con.close();
            } catch (Exception e) {
                e.printStackTrace();
            }

        } else {

            System.out.println("Database connection failed!");
        }
    }
}

