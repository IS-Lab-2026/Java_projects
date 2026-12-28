package celts;

import static celts.InputValidator.*;
import static celts.LoanDAO.*;

import java.awt.*;
import java.awt.event.*;
import java.time.LocalDate;
import javax.swing.*;
import javax.swing.table.*;
import javax.swing.text.JTextComponent;

final class Controller {
  static Session user;
  static String reset;
  static boolean addingStudent;
  static int approved;

  record Choice(int id, String label) {
    public String toString() {
      return label;
    }
  }

  // Find the visible controls without keeping old windows in memory.
  static <T> T find(Container c, Class<T> type) {
    for (Component a : c.getComponents()) {
      if (type.isInstance(a)) return type.cast(a);
      if (a instanceof Container child) {
        T found = find(child, type);
        if (found != null) return found;
      }
    }
    return null;
  }

  static JLabel status(JFrame f) {
    for (var a : f.getContentPane().getComponents())
      if (a instanceof JLabel label && "databaseStatus".equals(a.getName())) return label;
    return null;
  }

  static void display(JFrame old, JFrame next) {
    next.setVisible(true);
    old.dispose();
  }

  static void setup(JFrame f) {
    f.setDefaultCloseOperation(WindowConstants.DO_NOTHING_ON_CLOSE);
    f.addWindowListener(
        new WindowAdapter() {
          public void windowClosing(WindowEvent e) {
            click(
                f,
                f instanceof WelcomeFrame
                    ? "Exit"
                    : f instanceof AdminDashboard || f instanceof StudentDashboard
                        ? "Logout"
                        : "Back");
          }
        });
    if (f instanceof BorrowersFrame b)
      b.kind.setModel(new DefaultComboBoxModel<>(new String[] {"Lecturer", "Staff", "Student"}));
    if (f instanceof AdminLoginFrame a) f.getRootPane().setDefaultButton(a.btnLogin);
    if (f instanceof StudentLoginFrame a) f.getRootPane().setDefaultButton(a.btnLogin);
    if (f instanceof PasswordFrame a && reset != null) {
      a.current.setEnabled(false);
      a.heading.setText("   Reset password for " + reset);
    }
    if (f instanceof ReportsFrame a) {
      a.fromDate.setText(LocalDate.now().minusMonths(1).toString());
      a.toDate.setText(LocalDate.now().toString());
    }
    if (f instanceof IssueFrame a) {
      a.issued.setText(LocalDate.now().toString());
      a.due.setText(LocalDate.now().plusDays(7).toString());
    }
    if (f instanceof ReturnFrame a) a.returned.setText(LocalDate.now().toString());
    JTable table = find(f.getContentPane(), JTable.class);
    if (table != null) {
      table.setRowHeight(29);
      table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
      table.setAutoCreateRowSorter(true);
      table.getTableHeader().setBackground(new Color(0x102e59));
      table.getTableHeader().setForeground(Color.WHITE);
      table.getTableHeader().setFont(new Font("Dialog", 1, 13));
      table.setSelectionBackground(new Color(0xb9ebdd));
      table
          .getSelectionModel()
          .addListSelectionListener(
              e -> {
                if (e.getValueIsAdjusting() || table.getSelectedRow() < 0) return;
                if (f instanceof EquipmentFrame a) {
                  a.code.setText(cell(table, 1));
                  a.item.setText(cell(table, 2));
                  a.category.setText(cell(table, 3));
                  a.condition.setText(cell(table, 4));
                  a.maintenance.setSelected(cell(table, 5).equals("Maintenance"));
                }
                if (f instanceof BorrowersFrame a) {
                  a.reg.setText(cell(table, 1));
                  a.full.setText(cell(table, 2));
                  a.dept.setText(cell(table, 3));
                  a.phone.setText(cell(table, 4));
                  a.kind.setSelectedItem(cell(table, 5));
                }
              });
      for (var v : f.getContentPane().getComponents())
        if (v instanceof JTextField field && "search".equals(v.getName()))
          field.addActionListener(e -> click(f, "Search"));
    }
    click(f, "Refresh");
  }

  static void home(JFrame f) {
    if (user == null) display(f, new WelcomeFrame());
    else if (user.admin()) display(f, new AdminDashboard());
    else display(f, new StudentDashboard());
  }

  static void back(JFrame f) {
    if (f instanceof PasswordFrame && reset != null) {
      reset = null;
      display(f, new AccountsFrame());
      return;
    }
    if (f instanceof RegisterFrame && addingStudent) {
      addingStudent = false;
      display(f, new AccountsFrame());
      return;
    }
    if (f instanceof IssueFrame) approved = 0;
    home(f);
  }

  static void message(JFrame f, String msg) {
    JOptionPane.showMessageDialog(f, msg, "CELTS", JOptionPane.INFORMATION_MESSAGE);
  }

  static boolean confirm(JFrame f, String msg) {
    return JOptionPane.showConfirmDialog(f, msg, "Confirm", JOptionPane.YES_NO_OPTION)
        == JOptionPane.YES_OPTION;
  }

  static String cell(JTable table, int col) {
    int r = table.getSelectedRow();
    check(r >= 0, "Select a row first.");
    return String.valueOf(table.getValueAt(r, col));
  }

  static int key(JTable table) {
    return Integer.parseInt(cell(table, 0));
  }

  static int chosen(JComboBox box) {
    check(box.getSelectedItem() != null, "Select a borrower and equipment first.");
    return ((Choice) box.getSelectedItem()).id();
  }

  static void choices(JComboBox box, DefaultTableModel m, int target) {
    box.removeAllItems();
    box.setSelectedIndex(-1);
    for (int i = 0; i < m.getRowCount(); i++) {
      var option =
          new Choice(
              Integer.parseInt(m.getValueAt(i, 0).toString()), m.getValueAt(i, 1).toString());
      box.addItem(option);
    }
    box.setSelectedIndex(-1);
    for (int i = 0; i < box.getItemCount(); i++)
      if (((Choice) box.getItemAt(i)).id() == target) box.setSelectedIndex(i);
  }

  static int[] counts(DBConnection d) throws Exception {
    var t =
        d.query(
            "SELECT"
                + " COUNT(*),COALESCE(SUM(availability='Available'),0),COALESCE(SUM(availability='Borrowed'),0),COALESCE(SUM(availability='Reserved'),0),COALESCE(SUM(availability='Maintenance'),0),(SELECT"
                + " COUNT(*) FROM loans WHERE returned IS NULL AND due<CURDATE()) FROM inventory");
    int[] n = new int[6];
    for (int i = 0; i < 6; i++) n[i] = Integer.parseInt(t.getValueAt(0, i).toString());
    return n;
  }

  static void refresh(JFrame f, DBConnection d) throws Exception {
    if (f instanceof WelcomeFrame
        || f instanceof StudentLoginFrame
        || f instanceof AdminLoginFrame
        || f instanceof RegisterFrame
        || f instanceof PasswordFrame) {
      d.id("SELECT COUNT(*) FROM users");
      return;
    }
    check(user != null, "Please log in.");
    if (f instanceof StudentDashboard a) {
      a.greeting.setText("Welcome, " + user.name() + "   •   " + user.username());
      a.table.setModel(d.query(loans + "WHERE l.borrower=? ORDER BY l.id DESC", user.borrower()));
      return;
    }
    if (f instanceof MyRequestsFrame a) {
      a.table.setModel(
          d.query(requests + "WHERE r.borrower=? ORDER BY r.id DESC", user.borrower()));
      return;
    }
    if (f instanceof FindFrame a) {
      a.table.setModel(d.query(EquipmentDAO.list));
      return;
    }
    user.requireAdmin();
    if (f instanceof AdminDashboard a) {
      int[] n = counts(d);
      a.total.setText("Total equipment     " + n[0]);
      a.available.setText("Available     " + n[1]);
      a.borrowed.setText("Borrowed     " + n[2]);
      a.reserved.setText("Reserved     " + n[3]);
      a.maintenance.setText("Maintenance     " + n[4]);
      a.overdue.setText("Overdue     " + n[5]);
      a.btnRequests.setText(
          "Requests (" + d.id("SELECT COUNT(*) FROM requests WHERE state='Pending'") + ")");
    }
    if (f instanceof EquipmentFrame a) a.table.setModel(d.query(EquipmentDAO.list));
    if (f instanceof BorrowersFrame a)
      a.table.setModel(
          d.query(
              "SELECT id AS ID,reg AS Identifier,full_name AS Name,department AS Department,phone"
                  + " AS Telephone,kind AS Type FROM borrowers ORDER BY full_name"));
    if (f instanceof AccountsFrame a)
      a.table.setModel(
          d.query(
              "SELECT username AS Registration,full_name AS Name,department AS Department,phone AS"
                  + " Telephone FROM users JOIN borrowers ON borrower=id WHERE role='Student' ORDER"
                  + " BY username"));
    if (f instanceof RequestsFrame a) a.table.setModel(d.query(requests + "ORDER BY r.id DESC"));
    if (f instanceof ReturnFrame a)
      a.table.setModel(d.query(loans + "WHERE returned IS NULL ORDER BY due"));
    if (f instanceof OverdueFrame a)
      a.table.setModel(
          d.query(
              "SELECT l.id AS Loan,b.reg AS Borrower,b.full_name AS Name,b.phone AS"
                  + " Telephone,e.code AS Code,e.item AS Item,l.due AS"
                  + " Due,DATEDIFF(CURDATE(),l.due) AS `Days late` FROM loans l JOIN equipment e ON"
                  + " e.id=l.equipment JOIN borrowers b ON b.id=l.borrower WHERE returned IS NULL"
                  + " AND due<CURDATE() ORDER BY due"));
    if (f instanceof IssueFrame a) {
      int b = 0, item = 0;
      if (approved != 0) {
        b = d.id("SELECT borrower FROM requests WHERE id=? AND state='Approved'", approved);
        item = d.id("SELECT equipment FROM requests WHERE id=?", approved);
      }
      choices(
          a.borrower,
          d.query("SELECT id,CONCAT(reg,'   /   ',full_name) FROM borrowers ORDER BY full_name"),
          b);
      choices(
          a.item,
          d.query(
              "SELECT id,CONCAT(code,'   /   ',item,'   /   ',availability) FROM inventory WHERE"
                  + " availability IN ('Available','Reserved') ORDER BY code"),
          item);
      a.item.setEnabled(approved == 0);
      a.borrower.setEnabled(approved == 0);
    }
    if (f instanceof ReportsFrame a) {
      var start = date(a.fromDate.getText());
      var end = date(a.toDate.getText());
      check(!end.isBefore(start), "Check report dates.");
      int[] n = counts(d);
      a.stats.setText(
          String.format(
              "Today     Total %d    Available %d    Borrowed %d    Reserved %d    Maintenance %d  "
                  + "  Overdue %d",
              n[0], n[1], n[2], n[3], n[4], n[5]));
      a.table.setModel(
          d.query(
              loans + "WHERE issued BETWEEN ? AND ? ORDER BY issued DESC,l.id DESC", start, end));
      a.summary.setText(
          "Loans issued in period: "
              + a.table.getRowCount()
              + "     •     Registered borrowers today: "
              + d.id("SELECT COUNT(*) FROM borrowers"));
    }
  }

  static void click(JFrame f, String cmd) {
    try {
      execute(f, cmd);
    } catch (Exception e) {
      String msg = e.getMessage();
      if (e instanceof java.sql.SQLException s && s.getErrorCode() == 1062)
        msg = "This registration number, ID or equipment code already exists.";
      if (e instanceof java.sql.SQLException s && s.getErrorCode() == 1406)
        msg = "An entry is too long. Shorten it and try again.";
      if (cmd.equals("Refresh") && status(f) != null) {
        status(f).setText("Check database / setup");
        status(f).setToolTipText(msg);
        status(f).setForeground(Color.RED.darker());
      }
      if (!cmd.equals("Refresh") || f.isShowing())
        JOptionPane.showMessageDialog(f, msg, "CELTS • Check details", JOptionPane.WARNING_MESSAGE);
    }
  }

  static void execute(JFrame f, String cmd) throws Exception {
    switch (cmd) {
      case "Exit" -> {
        f.dispose();
        return;
      }
      case "Back" -> {
        back(f);
        return;
      }
      case "Logout" -> {
        user = null;
        approved = 0;
        reset = null;
        addingStudent = false;
        home(f);
        return;
      }
      case "Admin" -> {
        display(f, new AdminLoginFrame());
        return;
      }
      case "Student" -> {
        display(f, new StudentLoginFrame());
        return;
      }
      case "Register" -> {
        addingStudent = user != null && user.admin();
        display(f, new RegisterFrame());
        return;
      }
      case "Show" -> {
        if (f instanceof AdminLoginFrame a)
          a.password.setEchoChar(a.show.isSelected() ? (char) 0 : '•');
        if (f instanceof StudentLoginFrame a)
          a.password.setEchoChar(a.show.isSelected() ? (char) 0 : '•');
        return;
      }
      case "Equipment" -> {
        display(f, new EquipmentFrame());
        return;
      }
      case "Borrowers" -> {
        display(f, new BorrowersFrame());
        return;
      }
      case "Requests" -> {
        display(f, new RequestsFrame());
        return;
      }
      case "Returns" -> {
        display(f, new ReturnFrame());
        return;
      }
      case "Overdue" -> {
        display(f, new OverdueFrame());
        return;
      }
      case "Reports" -> {
        display(f, new ReportsFrame());
        return;
      }
      case "Accounts" -> {
        display(f, new AccountsFrame());
        return;
      }
      case "Password" -> {
        reset = null;
        display(f, new PasswordFrame());
        return;
      }
      case "Reset" -> {
        user.requireAdmin();
        reset = cell(((AccountsFrame) f).table, 0);
        display(f, new PasswordFrame());
        return;
      }
      case "Find" -> {
        display(f, new FindFrame());
        return;
      }
      case "Mine" -> {
        display(f, new MyRequestsFrame());
        return;
      }
      case "Request" -> {
        if (f instanceof StudentDashboard) {
          display(f, new FindFrame());
          return;
        }
      }
      case "Issue" -> {
        if (!(f instanceof IssueFrame)) {
          approved = 0;
          if (f instanceof RequestsFrame a) {
            check(cell(a.table, 6).equals("Approved"), "Select an approved request.");
            approved = key(a.table);
          }
          display(f, new IssueFrame());
          return;
        }
      }
      case "Clear" -> {
        find(f.getContentPane(), JTable.class).clearSelection();
        for (var c : f.getContentPane().getComponents()) {
          if (c instanceof JTextComponent t) t.setText("");
          if (c instanceof JCheckBox b) b.setSelected(false);
          if (c instanceof JComboBox b) b.setSelectedIndex(0);
        }
        cmd = "Search";
      }
    }
    if (cmd.equals("Search")) {
      JTable table = find(f.getContentPane(), JTable.class);
      for (var c : f.getContentPane().getComponents())
        if (c instanceof JTextField t && "search".equals(c.getName())) {
          var sorter = (TableRowSorter<?>) table.getRowSorter();
          sorter.setRowFilter(
              RowFilter.regexFilter("(?i)" + java.util.regex.Pattern.quote(t.getText().strip())));
          table.clearSelection();
        }
      return;
    }
    try (var d = new DBConnection()) {
      if (cmd.equals("Refresh") || cmd.equals("Run")) {
        refresh(f, d);
        JLabel l = status(f);
        if (l != null) {
          l.setText("Database connected");
          l.setForeground(new Color(0x006040));
          l.setToolTipText(null);
        }
        return;
      }
      if (cmd.equals("Login")) {
        if (f instanceof AdminLoginFrame a)
          user = UserDAO.login(d, a.login.getText(), a.password.getPassword(), true);
        if (f instanceof StudentLoginFrame a)
          user = UserDAO.login(d, a.login.getText(), a.password.getPassword(), false);
        home(f);
        return;
      }
      if (f instanceof RegisterFrame a) {
        UserDAO.register(
            d,
            a.reg.getText(),
            a.full.getText(),
            a.dept.getText(),
            a.phone.getText(),
            a.pass.getPassword(),
            a.repeat.getPassword());
        d.commit();
        message(f, "Student account created. Sign in with " + a.reg.getText().strip() + ".");
        if (addingStudent) back(f);
        else {
          var next = new StudentLoginFrame();
          next.login.setText(a.reg.getText().strip());
          display(f, next);
        }
        return;
      }
      check(user != null, "Sign in first.");
      if (f instanceof PasswordFrame a) {
        if (reset == null) UserDAO.login(d, user.username(), a.current.getPassword(), user.admin());
        else user.requireAdmin();
        String hash = UserDAO.secret(a.pass.getPassword(), a.repeat.getPassword());
        check(
            d.update(
                    "UPDATE users SET password_hash=? WHERE username=?",
                    hash,
                    reset == null ? user.username() : reset)
                == 1,
            "Account unavailable.");
        d.commit();
        message(f, "Password saved.");
        back(f);
        return;
      }
      var dao = new LoanDAO(d, user);
      if (f instanceof EquipmentFrame a) {
        if (cmd.equals("Delete")) {
          int id = key(a.table);
          if (!confirm(f, "Delete " + cell(a.table, 2) + "?")) return;
          EquipmentDAO.remove(d, user, id);
        } else
          EquipmentDAO.save(
              d,
              user,
              cmd.equals("Save") ? 0 : key(a.table),
              a.code.getText(),
              a.item.getText(),
              a.category.getText(),
              a.condition.getText(),
              a.maintenance.isSelected());
      } else if (f instanceof BorrowersFrame a)
        BorrowerDAO.save(
            d,
            user,
            cmd.equals("Save") ? 0 : key(a.table),
            a.reg.getText(),
            a.full.getText(),
            a.dept.getText(),
            a.phone.getText(),
            a.kind.getSelectedItem().toString());
      else if (f instanceof FindFrame a) {
        int id = key(a.table);
        if (!confirm(f, "Request " + cell(a.table, 2) + "?")) return;
        dao.request(id);
      } else if (f instanceof MyRequestsFrame a) {
        check(
            d.update(
                    "UPDATE requests SET state='Cancelled' WHERE id=? AND borrower=? AND"
                        + " state='Pending'",
                    key(a.table),
                    user.borrower())
                == 1,
            "Only pending requests can be cancelled.");
      } else if (f instanceof RequestsFrame a) {
        int id = key(a.table);
        if (!confirm(f, cmd + " request #" + id + "?")) return;
        dao.review(id, cmd.equals("Approve") ? "Approved" : "Rejected");
      } else if (f instanceof IssueFrame a) {
        int item = chosen(a.item), borrower = chosen(a.borrower);
        if (!confirm(
            f, "Issue " + a.item.getSelectedItem() + " to " + a.borrower.getSelectedItem() + "?"))
          return;
        dao.issue(item, borrower, date(a.issued.getText()), date(a.due.getText()));
      } else if (f instanceof ReturnFrame a) {
        int loan = key(a.table);
        if (!confirm(f, "Return " + cell(a.table, 4) + "?")) return;
        dao.receive(loan, date(a.returned.getText()), a.maintenance.isSelected());
      } else throw new IllegalStateException("Unknown action.");
      d.commit();
    }
    if (f instanceof FindFrame) {
      message(f, "Request submitted.");
      display(f, new MyRequestsFrame());
      return;
    }
    if (f instanceof IssueFrame) {
      approved = 0;
      message(f, "Loan recorded.");
      home(f);
      return;
    }
    if (f instanceof EquipmentFrame || f instanceof BorrowersFrame) click(f, "Clear");
    if (f instanceof ReturnFrame a) a.maintenance.setSelected(false);
    message(f, "Changes saved.");
    click(f, "Refresh");
  }
}
