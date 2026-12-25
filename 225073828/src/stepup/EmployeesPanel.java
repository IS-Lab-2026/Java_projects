package stepup;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import javax.swing.JComboBox;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTable;
import javax.swing.JTextField;

/** Admin tab: add, edit and disable journalists and other employees. */
public class EmployeesPanel extends JPanel implements AdminFrame.Refreshable {

    private static final String[] PAY_TYPES = {"HOURLY", "MONTHLY"};
    private static final String[] JOBS =
            {"Journalist", "Camera operator", "Video editor", "Presenter", "Accountant", "Other"};

    private final JTable table = Ui.table();

    public EmployeesPanel() {
        AdminFrame.arrange(this, table,
                AdminFrame.button("Add employee", this::addEmployee),
                AdminFrame.button("Edit job and pay", this::editEmployee),
                AdminFrame.button("Enable / disable account", this::toggleActive),
                AdminFrame.button("Refresh", this::load));
    }

    @Override
    public void load() {
        try {
            Database.showInTable(table,
                    "SELECT e.employee_id AS 'ID', u.full_name AS 'Name', u.username AS 'Username', "
                  + "u.phone AS 'Phone', e.job_title AS 'Job', e.pay_type AS 'Pay type', "
                  + "e.pay_amount AS 'Pay amount', IF(u.active, 'Yes', 'No') AS 'Active' "
                  + "FROM employees e JOIN users u ON u.user_id = e.user_id ORDER BY u.full_name");
        } catch (SQLException e) {
            Ui.dbError(this, e);
        }
    }

    private void addEmployee() {
        JTextField fullName = new JTextField(18);
        JTextField phone = new JTextField(18);
        JTextField username = new JTextField(18);
        JPasswordField password = new JPasswordField(18);
        JComboBox<String> job = jobBox();
        JComboBox<String> payType = new JComboBox<>(PAY_TYPES);
        JTextField pay = new JTextField(18);
        JPanel form = Ui.form("Full name", fullName, "Phone", phone, "Username", username,
                "Password", password, "Job", job, "Pay type", payType,
                "Amount per hour or month", pay);

        // The window opens again after a mistake, so the typed data is not lost.
        while (ask(form, "Add employee")) {
            String pass = new String(password.getPassword());
            if (fullName.getText().trim().isEmpty() || username.getText().trim().isEmpty()
                    || pass.length() < 6) {
                Ui.warn(this, "Fill in name and username. The password needs 6 characters or more.");
                continue;
            }
            BigDecimal amount = Ui.readAmount(this, pay.getText());
            if (amount == null) {
                continue;
            }
            try {
                insert(fullName.getText().trim(), phone.getText().trim(), username.getText().trim(),
                        pass, job.getSelectedItem().toString(), payType.getSelectedItem().toString(), amount);
                load();
                return;
            } catch (SQLException e) {
                if (Ui.isDuplicate(e)) {
                    Ui.warn(this, "This username is already used. Choose another one.");
                } else {
                    Ui.dbError(this, e);
                    return;
                }
            }
        }
    }

    /**
     * Saves in two tables: users (for login) and employees (for job and pay).
     * This is a transaction: both are saved, or none of them.
     */
    private void insert(String name, String phone, String username, String pass,
                        String job, String payType, BigDecimal pay) throws SQLException {
        try (Connection con = Database.connect()) {
            con.setAutoCommit(false);
            try (PreparedStatement user = con.prepareStatement(
                         "INSERT INTO users (full_name, phone, username, password_hash, role) "
                       + "VALUES (?, ?, ?, ?, 'EMPLOYEE')", Statement.RETURN_GENERATED_KEYS);
                 PreparedStatement employee = con.prepareStatement(
                         "INSERT INTO employees (user_id, job_title, pay_type, pay_amount) "
                       + "VALUES (?, ?, ?, ?)")) {
                Database.fill(user, name, phone, username, PasswordUtil.hash(pass));
                user.executeUpdate();
                try (ResultSet keys = user.getGeneratedKeys()) {
                    keys.next();
                    Database.fill(employee, keys.getInt(1), job, payType, pay);
                }
                employee.executeUpdate();
                con.commit();
            } catch (SQLException e) {
                con.rollback();
                throw e;
            }
        }
    }

    private void editEmployee() {
        String id = Ui.selected(this, table, 0);
        if (id == null) {
            return;
        }
        JComboBox<String> job = jobBox();
        job.setSelectedItem(Ui.selected(this, table, 4));
        JComboBox<String> payType = new JComboBox<>(PAY_TYPES);
        payType.setSelectedItem(Ui.selected(this, table, 5));
        JTextField pay = new JTextField(Ui.selected(this, table, 6), 18);
        JPanel form = Ui.form("Job", job, "Pay type", payType, "Amount per hour or month", pay);

        if (!ask(form, "Edit " + Ui.selected(this, table, 1))) {
            return;
        }
        BigDecimal amount = Ui.readAmount(this, pay.getText());
        if (amount == null) {
            return;
        }
        try {
            Database.update("UPDATE employees SET job_title = ?, pay_type = ?, pay_amount = ? "
                    + "WHERE employee_id = ?", job.getSelectedItem(), payType.getSelectedItem(), amount, id);
            load();
        } catch (SQLException e) {
            Ui.dbError(this, e);
        }
    }

    /** We disable instead of delete, so old payments stay in the reports. */
    private void toggleActive() {
        String id = Ui.selected(this, table, 0);
        if (id == null) {
            return;
        }
        try {
            Database.update("UPDATE users SET active = NOT active WHERE user_id = "
                    + "(SELECT user_id FROM employees WHERE employee_id = ?)", id);
            load();
        } catch (SQLException e) {
            Ui.dbError(this, e);
        }
    }

    private JComboBox<String> jobBox() {
        JComboBox<String> box = new JComboBox<>(JOBS);
        box.setEditable(true);   // the admin can also type a new job
        return box;
    }

    private boolean ask(JPanel form, String title) {
        return JOptionPane.showConfirmDialog(this, form, title, JOptionPane.OK_CANCEL_OPTION,
                JOptionPane.PLAIN_MESSAGE) == JOptionPane.OK_OPTION;
    }
}
