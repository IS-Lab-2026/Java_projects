package beyond;

import java.sql.*;
import javax.swing.table.DefaultTableModel;

public class DatabaseConnection {
    // Local XAMPP defaults. Change 3306 here if your port differs.
    static final String URL = "jdbc:mariadb://127.0.0.1:3306/beyond_class_db?connectTimeout=2500&sslMode=disable";
    static final String USER = "root";
    static final String PASSWORD = "";

    public static Connection connect() throws SQLException {
        return DriverManager.getConnection(URL, USER, PASSWORD);
    }

    static PreparedStatement prepare(Connection c, String sql, Object... values) throws SQLException {
        PreparedStatement p = c.prepareStatement(sql);
        for (int i=0; i<values.length; i++) p.setObject(i+1, values[i]);
        return p;
    }

    static void update(String sql, Object... values) throws SQLException {
        try (Connection c=connect(); PreparedStatement p=prepare(c,sql,values)) {
            if (p.executeUpdate()!=1) throw new SQLException("Record changed. Refresh and try again.");
        }
    }

    static DefaultTableModel query(String sql, Object... values) throws SQLException {
        DefaultTableModel model = new DefaultTableModel() {
            public boolean isCellEditable(int row,int column) { return false; }
        };
        try (Connection c=connect(); PreparedStatement p=prepare(c,sql,values);
             ResultSet rs=p.executeQuery()) {
            ResultSetMetaData meta=rs.getMetaData();
            int n=meta.getColumnCount();
            for(int i=1;i<=n;i++) model.addColumn(meta.getColumnLabel(i));
            while(rs.next()) {
                Object[] row=new Object[n];
                for(int i=0;i<n;i++) row[i]=rs.getObject(i+1);
                model.addRow(row);
            }
        }
        return model;
    }
}
