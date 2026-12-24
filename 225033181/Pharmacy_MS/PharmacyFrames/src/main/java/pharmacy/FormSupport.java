package pharmacy;

import java.awt.Color;
import java.awt.Font;
import java.util.Locale;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;

final class FormSupport {
    private FormSupport() {}

    static void configureTable(JTable table, String... columns) {
        table.setModel(new DefaultTableModel(columns, 0) {
            @Override public boolean isCellEditable(int row, int column) { return false; }
        });
        table.setRowHeight(27);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.setSelectionBackground(new Color(198, 247, 222));
        table.setSelectionForeground(Color.BLACK);
        table.getTableHeader().setBackground(new Color(0, 99, 87));
        table.getTableHeader().setForeground(Color.WHITE);
        table.getTableHeader().setFont(table.getFont().deriveFont(Font.BOLD));
        table.getTableHeader().setReorderingAllowed(false);
    }

    static String money(long amount) {
        return String.format(Locale.US, "%,d", amount);
    }

    static String required(JTextField input, String label, int limit) {
        String value = input.getText().strip();
        if (value.isEmpty() || value.length() > limit) {
            throw new IllegalArgumentException("Enter " + label + " (1 to " + limit + " characters).");
        }
        return value;
    }

    static int positive(JTextField input, String label) {
        try {
            int value = Integer.parseInt(input.getText().strip());
            if (value > 0) return value;
        } catch (NumberFormatException ex) {
            // Report the same input rule for missing, invalid and out-of-range numbers.
        }
        throw new IllegalArgumentException("Enter a positive whole number for " + label + ".");
    }

}
