package pharmacy;

import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Dimension;
import java.sql.SQLException;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.ExecutionException;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;

/** Admin only: select a medicine and delete it. */
public class DeleteMedicine extends JFrame {
    private final PharmacyDAO dao = new PharmacyDAO();
    private final JTextField searchField = new JTextField();
    private final JButton searchButton = Theme.primary("Search");
    private final JButton refreshButton = Theme.danger("Refresh");
    private final JButton backButton = Theme.danger("Back");
    private final JButton deleteButton = Theme.danger("Delete selected medicine");
    private final JTable table = new JTable();
    private final JLabel status = new JLabel("Loading medicines...");
    private List<Medicine> inventory = List.of();

    public DeleteMedicine() {
        setTitle("Delete Medicine");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        if (!Session.guard(this, true)) return;

        FormSupport.configureTable(table, "ID", "Medicine", "Unit price (RWF)", "In stock");
        table.getColumnModel().getColumn(0).setPreferredWidth(50);
        table.getColumnModel().getColumn(1).setPreferredWidth(245);
        JScrollPane scroll = new JScrollPane(table);
        scroll.setPreferredSize(new Dimension(620, 300));

        searchField.setToolTipText("Enter a medicine name or ID. Clear and press Enter to show all.");
        JPanel searchRow = new JPanel(new BorderLayout(10, 0));
        searchRow.setOpaque(false);
        searchRow.add(searchField, BorderLayout.CENTER);
        searchRow.add(searchButton, BorderLayout.EAST);

        JPanel bottom = new JPanel(new BorderLayout());
        bottom.setOpaque(false);
        bottom.add(deleteButton, BorderLayout.EAST);

        JPanel panel = Theme.panel(Theme.PINK_PANEL);
        panel.add(searchRow, BorderLayout.NORTH);
        panel.add(scroll, BorderLayout.CENTER);
        panel.add(bottom, BorderLayout.SOUTH);

        JPanel page = Theme.wideContent(this);
        page.add(Theme.header("Delete Medicine", backButton, refreshButton), BorderLayout.NORTH);
        page.add(panel, BorderLayout.CENTER);
        page.add(status, BorderLayout.SOUTH);

        Session.addLogout(this, null);
        pack();
        setLocationRelativeTo(null);

        deleteButton.setEnabled(false);
        table.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) deleteButton.setEnabled(table.isEnabled() && table.getSelectedRow() >= 0);
        });
        searchField.addActionListener(e -> filter());
        searchButton.addActionListener(e -> filter());
        refreshButton.addActionListener(e -> run(null));
        deleteButton.addActionListener(e -> deleteSelected());
        backButton.addActionListener(e -> {
            new MainMenu().setVisible(true);
            dispose();
        });
        run(null);
    }

    private void filter() {
        DefaultTableModel model = (DefaultTableModel) table.getModel();
        model.setRowCount(0);
        String term = searchField.getText().strip().toLowerCase(Locale.ROOT);
        for (Medicine m : inventory) {
            if (m.name().toLowerCase(Locale.ROOT).contains(term) || String.valueOf(m.id()).equals(term)) {
                model.addRow(new Object[]{m.id(), m, FormSupport.money(m.price()), m.stock()});
            }
        }
        status.setText(model.getRowCount() == 0 ? "No matching medicines." : "Select a medicine to delete.");
    }

    private void deleteSelected() {
        int row = table.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Select a medicine to delete.");
            return;
        }
        Medicine medicine = (Medicine) table.getValueAt(row, 1);
        int answer = JOptionPane.showConfirmDialog(this,
                "Delete " + medicine.name() + " (" + medicine.stock() + " in stock)?\nThis cannot be undone.",
                "Confirm delete", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
        if (answer == JOptionPane.YES_OPTION) run(medicine);
    }

    private void setBusy(boolean busy) {
        for (Component c : new Component[]{searchField, searchButton, refreshButton, table}) c.setEnabled(!busy);
        deleteButton.setEnabled(!busy && table.getSelectedRow() >= 0);
    }

    /** Loads the list. When a medicine is given it is deleted first. */
    private void run(Medicine toDelete) {
        setBusy(true);
        backButton.setEnabled(toDelete == null);
        status.setText(toDelete == null ? "Loading medicines..." : "Deleting...");
        new SwingWorker<List<Medicine>, Void>() {
            private boolean deleted;

            @Override protected List<Medicine> doInBackground() throws Exception {
                if (toDelete != null) deleted = dao.deleteMedicine(toDelete);
                return dao.listMedicines();
            }

            @Override protected void done() {
                if (!isDisplayable()) return;
                backButton.setEnabled(true);
                setBusy(false);
                try {
                    inventory = get();
                    filter();
                    if (toDelete != null) {
                        status.setText(deleted ? toDelete.name() + " was deleted."
                                : "This medicine was already changed or removed. The list is refreshed.");
                    }
                } catch (InterruptedException ex) {
                    Thread.currentThread().interrupt();
                    status.setText("Interrupted. Click Refresh.");
                } catch (ExecutionException ex) {
                    Throwable cause = ex.getCause();
                    String message = cause.getMessage();
                    if (cause instanceof SQLException sql && sql.getErrorCode() == 1451) {
                        message = toDelete.name() + " already has sales records, so it cannot be deleted.\n"
                                + "Use Update Medicine to set its quantity to 0 instead.";
                        status.setText("Not deleted: the medicine has sales records.");
                    } else {
                        status.setText("Check XAMPP MySQL and database.properties, then click Refresh.");
                    }
                    JOptionPane.showMessageDialog(DeleteMedicine.this, message);
                }
            }
        }.execute();
    }
}
