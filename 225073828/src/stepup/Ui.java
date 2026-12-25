package stepup;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.math.BigDecimal;
import java.sql.SQLException;
import java.text.DecimalFormat;
import java.time.YearMonth;
import java.time.format.DateTimeParseException;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTable;
import javax.swing.ListSelectionModel;

/** Small helpers shared by all windows, so we do not repeat code. */
public class Ui {

    public static final String CURRENCY = "RWF";   // change the currency here

    public static String money(BigDecimal amount) {
        return new DecimalFormat("#,##0.##").format(amount) + " " + CURRENCY;
    }

    public static void info(Component parent, String message) {
        JOptionPane.showMessageDialog(parent, message, "Step Up Media",
                JOptionPane.INFORMATION_MESSAGE);
    }

    public static void warn(Component parent, String message) {
        JOptionPane.showMessageDialog(parent, message, "Please check",
                JOptionPane.WARNING_MESSAGE);
    }

    /** Shows a database problem in words that are easy to understand. */
    public static void dbError(Component parent, SQLException e) {
        e.printStackTrace();
        String state = e.getSQLState() == null ? "" : e.getSQLState();
        String message;
        if (state.startsWith("08")) {
            message = "Cannot reach MySQL.\nOpen the XAMPP Control Panel and press Start next to MySQL.";
        } else if (e.getErrorCode() == 1049) {
            message = "Database 'stepup_media' was not found.\n"
                    + "Import database/stepup_media.sql in phpMyAdmin first.";
        } else if (e.getErrorCode() == 1045) {
            message = "MySQL refused the username or password.\nCheck USER and PASSWORD in Database.java.";
        } else {
            message = "Database error:\n" + e.getMessage();
        }
        JOptionPane.showMessageDialog(parent, message, "Database problem", JOptionPane.ERROR_MESSAGE);
    }

    /** True when the error means "this value already exists". */
    public static boolean isDuplicate(SQLException e) {
        return e.getErrorCode() == 1062;
    }

    /** The blue bar on top of each dashboard, with a Logout button. */
    public static JPanel header(JFrame frame, String title) {
        JLabel label = new JLabel(title);
        label.setFont(new Font("SansSerif", Font.BOLD, 20));
        label.setForeground(Color.WHITE);

        JButton logout = new JButton("Logout");
        logout.addActionListener(e -> {
            frame.dispose();
            new LoginFrame().setVisible(true);
        });

        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(new Color(30, 64, 110));
        panel.setBorder(BorderFactory.createEmptyBorder(12, 16, 12, 16));
        panel.add(label, BorderLayout.WEST);
        panel.add(logout, BorderLayout.EAST);
        return panel;
    }

    /** Builds a form: label, field, label, field ... one pair on each line. */
    public static JPanel form(Object... labelsAndFields) {
        JPanel panel = new JPanel(new GridBagLayout());
        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(5, 6, 5, 6);
        c.fill = GridBagConstraints.HORIZONTAL;
        for (int i = 0; i < labelsAndFields.length; i += 2) {
            c.gridy = i / 2;
            c.gridx = 0;
            c.weightx = 0;
            panel.add(new JLabel((String) labelsAndFields[i]), c);
            c.gridx = 1;
            c.weightx = 1;
            panel.add((Component) labelsAndFields[i + 1], c);
        }
        return panel;
    }

    public static JTable table() {
        JTable table = new JTable();
        table.setRowHeight(26);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.getTableHeader().setReorderingAllowed(false);
        return table;
    }

    /** Gives the text of one column in the selected row, or null if no row is selected. */
    public static String selected(Component parent, JTable table, int column) {
        int row = table.getSelectedRow();
        if (row < 0) {
            warn(parent, "Click a row in the table first.");
            return null;
        }
        Object value = table.getValueAt(row, column);
        return value == null ? "" : value.toString();
    }

    /** Reads an amount above zero. Shows a warning and gives null when it is wrong. */
    public static BigDecimal readAmount(Component parent, String text) {
        try {
            BigDecimal value = new BigDecimal(text.trim().replace(",", ""));
            if (value.signum() > 0 && value.compareTo(new BigDecimal("9999999999")) <= 0) {
                return value;
            }
        } catch (NumberFormatException e) {
            // not a number: the warning below is shown
        }
        warn(parent, "Enter a number greater than 0.");
        return null;
    }

    /** Reads a month like 2026-12. Gives null when wrong or in the future. */
    public static String readMonth(Component parent, String text) {
        try {
            YearMonth month = YearMonth.parse(text.trim());
            if (!month.isAfter(YearMonth.now())) {
                return month.toString();
            }
            warn(parent, "This month has not started yet.");
        } catch (DateTimeParseException e) {
            warn(parent, "Write the month like this: " + YearMonth.now());
        }
        return null;
    }
}
