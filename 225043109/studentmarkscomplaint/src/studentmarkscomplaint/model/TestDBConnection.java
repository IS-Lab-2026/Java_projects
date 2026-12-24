
package studentmarkscomplaint.model;

import java.sql.Connection;
import java.sql.SQLException;

public class TestDBConnection {

    public static void main(String[] args) {

        try {
            Connection conn = DBConnection.getConnection();

            if (conn != null) {
                System.out.println("DATABASE CONNECTION SUCCESSFUL!");
                System.out.println("Students Marks Complaint System is connected to MySQL.");
                conn.close();
            }

        } catch (SQLException e) {
            System.out.println("DATABASE CONNECTION FAILED!");
            System.out.println(e.getMessage());
        }
    }
}
