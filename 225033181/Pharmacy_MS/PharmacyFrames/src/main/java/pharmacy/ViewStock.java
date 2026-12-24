package pharmacy;

import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Font;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.ExecutionException;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;

/** Admin only: every medicine in stock, with a search box and stock totals. */
public class ViewStock extends JFrame {
    private final PharmacyDAO dao = new PharmacyDAO();
    private final JTextField searchField = new JTextField();
    private final JButton searchButton = Theme.primary("Search");
    private final JButton refreshButton = Theme.danger("Refresh");
    private final JButton backButton = Theme.danger("Back");
    private final JTable table = new JTable();
    private final JLabel summary = new JLabel(" ");
    private final JLabel status = new JLabel("Loading medicines...");
    private List<Medicine> inventory = List.of();

    public ViewStock() {
        setTitle("Medicines in Stock");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        if (!Session.guard(this, true)) return;

        FormSupport.configureTable(table, "ID", "Medicine", "Unit price (RWF)", "In stock", "Stock value (RWF)");
        table.getColumnModel().getColumn(0).setPreferredWidth(50);
        table.getColumnModel().getColumn(1).setPreferredWidth(220);
        table.getColumnModel().getColumn(4).setPreferredWidth(140);
        JScrollPane scroll = new JScrollPane(table);
        scroll.setPreferredSize(new Dimension(660, 300));

        searchField.setToolTipText("Enter a medicine name or ID. Clear and press Enter to show all.");
        JPanel searchRow = new JPanel(new BorderLayout(10, 0));
        searchRow.setOpaque(false);
        searchRow.add(searchField, BorderLayout.CENTER);
        searchRow.add(searchButton, BorderLayout.EAST);

        summary.setFont(summary.getFont().deriveFont(Font.BOLD));
        summary.setForeground(Theme.TITLE);

        JPanel panel = Theme.panel(Theme.PINK_PANEL);
        panel.add(searchRow, BorderLayout.NORTH);
        panel.add(scroll, BorderLayout.CENTER);
        panel.add(summary, BorderLayout.SOUTH);

        JPanel page = Theme.wideContent(this);
        page.add(Theme.header("Medicines in Stock", backButton, refreshButton), BorderLayout.NORTH);
        page.add(panel, BorderLayout.CENTER);
        page.add(status, BorderLayout.SOUTH);

        Session.addLogout(this, null);
        pack();
        setLocationRelativeTo(null);

        searchField.addActionListener(e -> filter());
        searchButton.addActionListener(e -> filter());
        refreshButton.addActionListener(e -> load());
        backButton.addActionListener(e -> {
            new MainMenu().setVisible(true);
            dispose();
        });
        load();
    }

    private void filter() {
        DefaultTableModel model = (DefaultTableModel) table.getModel();
        model.setRowCount(0);
        String term = searchField.getText().strip().toLowerCase(Locale.ROOT);
        int shown = 0, outOfStock = 0;
        long units = 0, value = 0;
        for (Medicine m : inventory) {
            if (!m.name().toLowerCase(Locale.ROOT).contains(term) && !String.valueOf(m.id()).equals(term)) continue;
            long worth = (long) m.price() * m.stock();
            model.addRow(new Object[]{m.id(), m.name(), FormSupport.money(m.price()), m.stock(), FormSupport.money(worth)});
            shown++;
            units += m.stock();
            value += worth;
            if (m.stock() == 0) outOfStock++;
        }
        summary.setText("Medicines: " + shown + "   |   Units in stock: " + FormSupport.money(units)
                + "   |   Stock value: " + FormSupport.money(value) + " RWF   |   Out of stock: " + outOfStock);
    }

    private void setBusy(boolean busy) {
        for (Component c : new Component[]{searchField, searchButton, refreshButton, table}) c.setEnabled(!busy);
    }

    private void load() {
        setBusy(true);
        status.setText("Loading medicines...");
        new SwingWorker<List<Medicine>, Void>() {
            @Override protected List<Medicine> doInBackground() throws Exception {
                return dao.listMedicines();
            }

            @Override protected void done() {
                if (!isDisplayable()) return;
                setBusy(false);
                try {
                    inventory = get();
                    filter();
                    status.setText("Connected to pharmacy_db");
                } catch (InterruptedException ex) {
                    Thread.currentThread().interrupt();
                    status.setText("Interrupted. Click Refresh.");
                } catch (ExecutionException ex) {
                    status.setText("Check XAMPP MySQL and database.properties, then click Refresh.");
                    JOptionPane.showMessageDialog(ViewStock.this, ex.getCause().getMessage(),
                            "Database message", JOptionPane.WARNING_MESSAGE);
                }
            }
        }.execute();
    }
}
