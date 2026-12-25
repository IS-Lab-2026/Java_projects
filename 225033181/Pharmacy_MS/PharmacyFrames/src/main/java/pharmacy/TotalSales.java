package pharmacy;

import java.awt.*;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.ExecutionException;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;

/** Admin only: total money sold and every recorded sale. The search box also recalculates the totals. */
public class TotalSales extends JFrame {
    private final PharmacyDAO dao = new PharmacyDAO();
    private final DateTimeFormatter dateFormat = DateTimeFormatter.ofPattern("dd MMM yyyy, HH:mm", Locale.ENGLISH);
    private final JTextField searchField = new JTextField();
    private final JButton searchButton = Theme.primary("Search");
    private final JButton refreshButton = Theme.danger("Refresh");
    private final JButton backButton = Theme.danger("Back");
    private final JTable table = new JTable();
    private final JLabel totalAmount = new JLabel("0 RWF");
    private final JLabel salesCount = new JLabel("0");
    private final JLabel unitsSold = new JLabel("0");
    private final JLabel status = new JLabel("Loading sales...");
    private List<Sale> sales = List.of();

    public TotalSales() {
        setTitle("Total Sales");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        if (!Session.guard(this, true)) return;

        FormSupport.configureTable(table, "Date and time", "Customer", "Phone", "Medicine", "Qty", "Total (RWF)", "Worker");
        table.getColumnModel().getColumn(0).setPreferredWidth(155);
        table.getColumnModel().getColumn(4).setPreferredWidth(42);
        JScrollPane scroll = new JScrollPane(table);
        scroll.setPreferredSize(new Dimension(760, 280));

        JPanel cards = new JPanel(new GridLayout(1, 3, 10, 0));
        cards.setOpaque(false);
        cards.add(card("Total sales", totalAmount));
        cards.add(card("Number of sales", salesCount));
        cards.add(card("Units sold", unitsSold));

        searchField.setToolTipText("Search by customer, phone, medicine or worker. Clear and press Enter to show all.");
        JPanel searchRow = new JPanel(new BorderLayout(10, 0));
        searchRow.setOpaque(false);
        searchRow.add(searchField, BorderLayout.CENTER);
        searchRow.add(searchButton, BorderLayout.EAST);

        JPanel top = new JPanel(new BorderLayout(0, 9));
        top.setOpaque(false);
        top.add(cards, BorderLayout.NORTH);
        top.add(searchRow, BorderLayout.SOUTH);

        JPanel panel = Theme.panel(Theme.PINK_PANEL);
        panel.add(top, BorderLayout.NORTH);
        panel.add(scroll, BorderLayout.CENTER);

        JPanel page = Theme.wideContent(this);
        page.add(Theme.header("Total Sales", backButton, refreshButton), BorderLayout.NORTH);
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

    private JPanel card(String caption, JLabel value) {
        value.setFont(new Font("Dialog", Font.BOLD, 20));
        value.setForeground(Theme.TITLE);
        JLabel name = new JLabel(caption);
        JPanel card = new JPanel(new GridLayout(2, 1));
        card.setBackground(Theme.GREEN_PANEL);
        card.setBorder(new EmptyBorder(8, 12, 8, 12));
        card.add(name);
        card.add(value);
        return card;
    }

    private void filter() {
        DefaultTableModel model = (DefaultTableModel) table.getModel();
        model.setRowCount(0);
        String term = searchField.getText().strip().toLowerCase(Locale.ROOT);
        long amount = 0, units = 0;
        int count = 0;
        for (Sale s : sales) {
            String text = (s.customer() + " " + s.phone() + " " + s.medicine() + " " + s.worker()).toLowerCase(Locale.ROOT);
            if (!text.contains(term)) continue;
            model.addRow(new Object[]{dateFormat.format(s.time()), s.customer(), s.phone(), s.medicine(),
                    s.quantity(), FormSupport.money(s.total()), s.worker()});
            amount += s.total();
            units += s.quantity();
            count++;
        }
        totalAmount.setText(FormSupport.money(amount) + " RWF");
        salesCount.setText(String.valueOf(count));
        unitsSold.setText(FormSupport.money(units));
    }

    private void setBusy(boolean busy) {
        for (Component c : new Component[]{searchField, searchButton, refreshButton, table}) c.setEnabled(!busy);
    }

    private void load() {
        setBusy(true);
        status.setText("Loading sales...");
        new SwingWorker<PharmacyDAO.Snapshot, Void>() {
            @Override protected PharmacyDAO.Snapshot doInBackground() throws Exception {
                return dao.load();
            }

            @Override protected void done() {
                if (!isDisplayable()) return;
                setBusy(false);
                try {
                    sales = get().sales();
                    filter();
                    status.setText("Connected to pharmacy_db");
                } catch (InterruptedException ex) {
                    Thread.currentThread().interrupt();
                    status.setText("Interrupted. Click Refresh.");
                } catch (ExecutionException ex) {
                    status.setText("Check XAMPP MySQL and database.properties, then click Refresh.");
                    JOptionPane.showMessageDialog(TotalSales.this, ex.getCause().getMessage(),
                            "Database message", JOptionPane.WARNING_MESSAGE);
                }
            }
        }.execute();
    }
}
