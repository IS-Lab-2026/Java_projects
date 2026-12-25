package com.mycompany.scm;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.ResultSetMetaData;
import java.sql.SQLException;
import java.awt.Font;
import javax.swing.JEditorPane;
import javax.swing.JTextPane;

/**
 * DB = the ONLY class that talks to the database (XAMPP / MariaDB).
 * The screens never write JDBC code. They call the helper methods below:
 *
 *   DB.run(...)       INSERT / UPDATE / DELETE        -> number of rows changed
 *   DB.getRow(...)    SELECT one row                  -> String[] (null if none)
 *   DB.getValue(...)  SELECT one value                -> String   (null if none)
 *   DB.showTable(...) SELECT many rows into a screen  -> HTML table in a JTextPane
 *
 * Each "?" in the SQL text is filled by the extra arguments, in order.
 * (That is a PreparedStatement. It is safer than joining text into the SQL.)
 * "Object... params" is a varargs parameter, like in your Part 1 notes.
 */
public class DB {

    // XAMPP defaults: user "root", empty password, port 3306
    private static final String URL =
            "jdbc:mysql://localhost:3306/scm_db?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC";
    private static final String USER = "root";
    private static final String PASSWORD = "";

    private static Connection con = null;     // one connection shared by the program

    // last error message from the database ("" when everything worked)
    public static String error = "";

    // Opens the connection the first time, then reuses it.
    public static Connection getConnection() throws SQLException {
        if (con == null || con.isClosed()) {
            con = DriverManager.getConnection(URL, USER, PASSWORD);
        }
        return con;
    }

    // Puts each value into its "?" place.
    private static void setParams(PreparedStatement ps, Object[] params) throws SQLException {
        for (int i = 0; i < params.length; i++) {
            if (params[i] == null) {
                ps.setNull(i + 1, java.sql.Types.VARCHAR);
            } else {
                ps.setObject(i + 1, params[i]);
            }
        }
    }

    private static void close(PreparedStatement ps) {
        try {
            if (ps != null) {
                ps.close();
            }
        } catch (SQLException e) {
            // nothing more to do
        }
    }

    // INSERT / UPDATE / DELETE. Returns how many rows changed, or -1 if it failed.
    public static int run(String sql, Object... params) {
        PreparedStatement ps = null;
        try {
            ps = getConnection().prepareStatement(sql);
            setParams(ps, params);
            int changed = ps.executeUpdate();
            error = "";
            return changed;
        } catch (SQLException e) {
            error = e.getMessage();
            return -1;
        } finally {
            close(ps);
        }
    }

    // SELECT that gives ONE row as an array of text. Returns null if no row.
    public static String[] getRow(String sql, Object... params) {
        PreparedStatement ps = null;
        try {
            ps = getConnection().prepareStatement(sql);
            setParams(ps, params);
            ResultSet rs = ps.executeQuery();
            error = "";
            if (!rs.next()) {
                return null;
            }
            int columns = rs.getMetaData().getColumnCount();
            String[] row = new String[columns];
            for (int i = 0; i < columns; i++) {
                row[i] = rs.getString(i + 1);
            }
            return row;
        } catch (SQLException e) {
            error = e.getMessage();
            return null;
        } finally {
            close(ps);
        }
    }

    // SELECT that gives ONE value (the first column of the first row).
    public static String getValue(String sql, Object... params) {
        String[] row = getRow(sql, params);
        if (row == null) {
            return null;
        }
        return row[0];
    }

    // The id that the last INSERT created (AUTO_INCREMENT).
    public static String lastId() {
        return getValue("SELECT LAST_INSERT_ID()");
    }

    // Writes one line in the stock history (type is "IN" or "OUT").
    public static void logMovement(int productId, String type, int quantity, String reason) {
        run("INSERT INTO stock_movements (product_id, move_type, quantity, reason, moved_by) VALUES (?, ?, ?, ?, ?)",
                productId, type, quantity, reason, Session.username);
    }

    // Changes a username everywhere (the users table and the "who did it" columns).
    // Returns 1 if it worked, 0 if the user was not found, -1 if the new name is already used.
    public static int renameUser(String oldName, String newName) {
        int rows = run("UPDATE users SET username=? WHERE username=?", newName, oldName);
        if (rows == 1) {
            run("UPDATE stock_movements SET moved_by=? WHERE moved_by=?", newName, oldName);
            run("UPDATE purchase_orders SET created_by=? WHERE created_by=?", newName, oldName);
            run("UPDATE customer_orders SET created_by=? WHERE created_by=?", newName, oldName);
        }
        return rows;
    }

    // SELECT many rows and draw them as a table in a JTextPane
    // (the same HTML-table idea you used in Lab 2).
    public static void showTable(JTextPane pane, String sql, Object... params) {
        PreparedStatement ps = null;
        String html = "<table border='0' cellpadding='5' cellspacing='2' "
                + "style='font-family:sans-serif; font-size:12px; width:100%;'>";
        try {
            ps = getConnection().prepareStatement(sql);
            setParams(ps, params);
            ResultSet rs = ps.executeQuery();
            ResultSetMetaData meta = rs.getMetaData();
            int columns = meta.getColumnCount();

            // header row = the column names (the AS names in the SQL)
            html = html + "<tr style='background-color:" + Ui.TABLE_HEADER + "; color:white; font-weight:bold;'>";
            for (int i = 1; i <= columns; i++) {
                html = html + "<th align='left'>" + meta.getColumnLabel(i) + "</th>";
            }
            html = html + "</tr>";

            // one table row for each database row
            int count = 0;
            while (rs.next()) {
                String color = Ui.TABLE_ROW_1;
                if (count % 2 == 0) {
                    color = Ui.TABLE_ROW_2;
                }
                html = html + "<tr style='background-color:" + color + "; color:#333333;'>";
                for (int i = 1; i <= columns; i++) {
                    String value = rs.getString(i);
                    if (value == null) {
                        value = "";
                    }
                    html = html + "<td align='left'>" + value.replace("<", "&lt;") + "</td>";
                }
                html = html + "</tr>";
                count++;
            }
            if (count == 0) {
                html = html + "<tr><td colspan='" + columns + "'>No records found.</td></tr>";
            }
            error = "";
        } catch (SQLException e) {
            error = e.getMessage();
            html = html + "<tr><td>Database error: " + error + "</td></tr>";
        } finally {
            close(ps);
        }
        pane.setContentType("text/html");
        // use our own font for the HTML text (stops it looking too big on high-resolution screens)
        pane.putClientProperty(JEditorPane.HONOR_DISPLAY_PROPERTIES, Boolean.TRUE);
        pane.setFont(new Font("Arial", Font.PLAIN, 12));
        pane.setText(html + "</table>");
        pane.setCaretPosition(0);
    }
}
