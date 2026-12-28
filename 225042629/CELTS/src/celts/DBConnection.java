package celts;

import java.nio.file.*;
import java.sql.*;
import java.util.*;
import javax.swing.table.DefaultTableModel;

final class DBConnection implements AutoCloseable {
  final Connection db;

  DBConnection() throws Exception {
    var config = new Properties();
    try (var in = Files.newInputStream(Path.of("database.properties"))) {
      config.load(in);
    }
    db =
        DriverManager.getConnection(
            config.getProperty("url"), config.getProperty("user"), config.getProperty("password"));
    db.setTransactionIsolation(Connection.TRANSACTION_READ_COMMITTED);
    db.setAutoCommit(false);
  }

  public void close() throws SQLException {
    try {
      db.rollback();
    } finally {
      db.close();
    }
  }

  void commit() throws SQLException {
    db.commit();
  }

  PreparedStatement prepare(String sql, Object... args) throws SQLException {
    var p = db.prepareStatement(sql);
    for (int i = 0; i < args.length; i++) p.setObject(i + 1, args[i]);
    return p;
  }

  int update(String sql, Object... args) throws SQLException {
    try (var p = prepare(sql, args)) {
      return p.executeUpdate();
    }
  }

  DefaultTableModel query(String sql, Object... args) throws SQLException {
    try (var p = prepare(sql, args);
        var r = p.executeQuery()) {
      var m =
          new DefaultTableModel() {
            public boolean isCellEditable(int row, int col) {
              return false;
            }
          };
      int n = r.getMetaData().getColumnCount();
      for (int i = 1; i <= n; i++) m.addColumn(r.getMetaData().getColumnLabel(i));
      while (r.next()) {
        Object[] row = new Object[n];
        for (int i = 0; i < n; i++) row[i] = r.getObject(i + 1);
        m.addRow(row);
      }
      return m;
    }
  }

  String one(String sql, Object... args) throws SQLException {
    var t = query(sql, args);
    InputValidator.check(
        t.getRowCount() > 0, "No matching record. Check your selection and refresh.");
    return Objects.toString(t.getValueAt(0, 0), "");
  }

  int id(String sql, Object... args) throws SQLException {
    return Integer.parseInt(one(sql, args));
  }
}
