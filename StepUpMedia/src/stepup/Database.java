package stepup;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.ResultSetMetaData;
import java.sql.SQLException;
import javax.swing.JTable;
import javax.swing.table.DefaultTableModel;

/**
 * Everything about talking to MySQL in XAMPP is in this file.
 * If your XAMPP settings are different, change only the 3 lines below.
 */
public class Database {

    private static final String URL = "jdbc:mariadb://localhost:3306/stepup_media";
    private static final String USER = "root";
    private static final String PASSWORD = "";   // XAMPP has an empty password by default

    /** Opens a connection to the database. */
    public static Connection connect() throws SQLException {
        return DriverManager.getConnection(URL, USER, PASSWORD);
    }

    /**
     * Runs INSERT, UPDATE or DELETE. Each ? in the SQL is replaced by one value.
     * Using ? (a PreparedStatement) protects the system from SQL injection.
     * Returns how many rows were changed.
     */
    public static int update(String sql, Object... values) throws SQLException {
        try (Connection con = connect();
             PreparedStatement ps = con.prepareStatement(sql)) {
            fill(ps, values);
            return ps.executeUpdate();
        }
    }

    /** Runs a SELECT that gives one number, for example COUNT(*) or SUM(amount). */
    public static BigDecimal number(String sql, Object... values) throws SQLException {
        try (Connection con = connect();
             PreparedStatement ps = con.prepareStatement(sql)) {
            fill(ps, values);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next() && rs.getBigDecimal(1) != null) {
                    return rs.getBigDecimal(1);
                }
                return BigDecimal.ZERO;
            }
        }
    }

    /** Runs a SELECT and shows the result inside a JTable. */
    public static void showInTable(JTable table, String sql, Object... values) throws SQLException {
        try (Connection con = connect();
             PreparedStatement ps = con.prepareStatement(sql)) {
            fill(ps, values);
            try (ResultSet rs = ps.executeQuery()) {
                ResultSetMetaData info = rs.getMetaData();
                int columns = info.getColumnCount();

                DefaultTableModel model = new DefaultTableModel() {
                    @Override
                    public boolean isCellEditable(int row, int column) {
                        return false;   // the user can look but not type in the table
                    }
                };
                for (int i = 1; i <= columns; i++) {
                    model.addColumn(info.getColumnLabel(i));
                }
                while (rs.next()) {
                    Object[] row = new Object[columns];
                    for (int i = 1; i <= columns; i++) {
                        row[i - 1] = rs.getString(i);
                    }
                    model.addRow(row);
                }
                table.setModel(model);
                if (info.getColumnLabel(1).equals("ID")) {
                    table.getColumnModel().getColumn(0).setMaxWidth(50);   // the ID needs little space
                }
            }
        }
    }

    /** Puts the values in place of the ? marks. */
    static void fill(PreparedStatement ps, Object... values) throws SQLException {
        for (int i = 0; i < values.length; i++) {
            ps.setObject(i + 1, values[i]);
        }
    }
}
