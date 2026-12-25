package pharmacy;

import java.awt.Color;
import static pharmacy.FormSupport.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutionException;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;

public class RecordSales extends JFrame {
    private final PharmacyDAO dao = new PharmacyDAO();
    private final DateTimeFormatter dateFormat = DateTimeFormatter.ofPattern("dd MMM yyyy, HH:mm", Locale.ENGLISH);
    private List<Medicine> inventory = List.of();
    private final Timer timer = new Timer(1000, event -> updateClock());

    public RecordSales() {
        if (!Session.guard(this, false)) return;
        initComponents();
        Theme.centerExisting(this);
        // The sale is recorded under the logged-in user, so the worker name is filled in and locked.
        workerInput.setText(Session.username());
        workerInput.setEditable(false);
        configureTable(stockTable, "Medicine", "Unit price (RWF)", "In stock");
        configureTable(historyTable, "Date and time", "Customer", "Phone", "Medicine", "Qty", "Total (RWF)", "Worker");
        historyTable.getColumnModel().getColumn(0).setPreferredWidth(155);
        historyTable.getColumnModel().getColumn(4).setPreferredWidth(42);
        stockTable.getColumnModel().getColumn(0).setPreferredWidth(200);
        getContentPane().setBackground(new Color(235, 241, 243));
        unitsInput.setModel(new SpinnerNumberModel(1, 1, Integer.MAX_VALUE, 1));
        medicineInput.addActionListener(e -> updateTotal());
        unitsInput.addChangeListener(e -> updateTotal());
        searchField.addActionListener(e -> filterInventory());
        searchField.setToolTipText("Enter a medicine name. Clear and press Enter to show all.");
        stockTable.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && stockTable.getSelectedRow() >= 0) {
                Object name = stockTable.getValueAt(stockTable.getSelectedRow(), 0);
                for (Medicine m : inventory) {
                    if (m.name().equals(name)) {
                        medicineInput.setSelectedItem(m.stock() > 0 ? m : null);
                        break;
                    }
                }
            }
        });
        updateClock();
        timer.start();
        Session.addLogout(this, timer::stop);
        pack();
        setLocationRelativeTo(null);
        reload();
    }

    private void backToMenu() {
        timer.stop();
        dispose();
        new MainMenu().setVisible(true);
    }

    private void updateClock() {
        String time = dateFormat.format(LocalDateTime.now());
        setTitle("Record Sales - " + time);
        timeInput.setText(time + "   (Auto)");
    }

    private void updateTotal() {
        Medicine medicine = (Medicine) medicineInput.getSelectedItem();
        int units = (Integer) unitsInput.getValue();
        long total = medicine == null ? 0 : (long) medicine.price() * units;
        totalLabel.setText("Total: " + money(total) + " RWF");
    }

    private void filterInventory() {
        DefaultTableModel model = (DefaultTableModel) stockTable.getModel();
        model.setRowCount(0);
        String search = searchField.getText().strip().toLowerCase(Locale.ROOT);
        for (Medicine m : inventory) {
            if (m.name().toLowerCase(Locale.ROOT).contains(search)) {
                model.addRow(new Object[]{m.name(), money(m.price()), m.stock()});
            }
        }
    }

    private void display(PharmacyDAO.Snapshot data) {
        Medicine previous = (Medicine) medicineInput.getSelectedItem();
        inventory = data.medicines();
        medicineInput.removeAllItems();
        for (Medicine m : inventory) {
            if (m.stock() > 0) {
                medicineInput.addItem(m);
                if (previous != null && m.id() == previous.id()) medicineInput.setSelectedItem(m);
            }
        }
        filterInventory();
        DefaultTableModel model = (DefaultTableModel) historyTable.getModel();
        model.setRowCount(0);
        for (Sale sale : data.sales()) {
            model.addRow(new Object[]{dateFormat.format(sale.time()), sale.customer(), sale.phone(),
                    sale.medicine(), sale.quantity(), money(sale.total()), sale.worker()});
        }
        updateTotal();
    }

    private void reload() {
        runTask(null, () -> {}, "Connected to pharmacy_db");
    }

    // Keep JDBC work off the Swing event thread. A refresh failure must not repeat a completed write.
    private void runTask(Callable<Void> write, Runnable afterWrite, String success) {
        backButton.setEnabled(write == null);
        setBusy(true);
        status.setText(write == null ? "Loading records..." : "Saving...");
        new SwingWorker<PharmacyDAO.Snapshot, Void>() {
            private boolean saved;
            @Override protected PharmacyDAO.Snapshot doInBackground() throws Exception {
                if (write != null) {
                    write.call();
                    saved = true;
                }
                return dao.load();
            }
            @Override protected void done() {
                if (!isDisplayable()) return;
                backButton.setEnabled(true);
                setBusy(false);
                if (saved) afterWrite.run();
                try {
                    display(get());
                    status.setText(success);
                    sellButton.setEnabled(medicineInput.getItemCount() > 0);
                } catch (InterruptedException ex) {
                    Thread.currentThread().interrupt();
                    status.setText("Interrupted. Refresh to check records.");
                } catch (ExecutionException ex) {
                    String message = saved ? "Saved. Refresh to reload records." : "Check XAMPP MySQL and database.properties, then click Refresh.";
                    status.setText(message);
                    sellButton.setEnabled(false);
                    JOptionPane.showMessageDialog(RecordSales.this, message + "\n" + ex.getCause().getMessage(),
                            "Database message", JOptionPane.WARNING_MESSAGE);
                }
            }
        }.execute();
    }

    private void setBusy(boolean busy) {
        for (java.awt.Component component : new java.awt.Component[]{
                refreshButton, stockTable,
                medicineInput, unitsInput, customerInput, phoneInput, workerInput, sellButton}) {
            component.setEnabled(!busy);
        }
    }

    private void recordSale() {
        try {
            Medicine medicine = (Medicine) medicineInput.getSelectedItem();
            if (medicine == null) throw new IllegalArgumentException("Select a medicine with available stock.");
            unitsInput.commitEdit();
            int units = (Integer) unitsInput.getValue();
            long amount = medicine.total(units);
            String customer = required(customerInput, "customer name", 100);
            String phone = required(phoneInput, "phone number", 20).replace(" ", "").replace("-", "");
            if (!phone.matches("[+]?[0-9]{7,15}")) throw new IllegalArgumentException("Enter a phone number with 7 to 15 digits.");
            String worker = required(workerInput, "worker name", 100);
            runTask(() -> {
                dao.sell(medicine, units, customer, phone, worker);
                return null;
            }, () -> {
                unitsInput.setValue(1);
                customerInput.setText("");
                phoneInput.setText("");
            }, "Sale recorded: " + medicine.name() + " — " + money(amount) + " RWF.");
        } catch (java.text.ParseException ex) {
            JOptionPane.showMessageDialog(this, "Enter a positive whole number of units.");
        } catch (IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage());
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new Welcome().setVisible(true));
    }


    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        backButton = new javax.swing.JButton();
        title = new javax.swing.JLabel();
        refreshButton = new javax.swing.JButton();
        inventoryPanel = new javax.swing.JPanel();
        searchField = new javax.swing.JTextField();
        searchButton = new javax.swing.JButton();
        stockScroll = new javax.swing.JScrollPane();
        stockTable = new javax.swing.JTable();
        salePanel = new javax.swing.JPanel();
        saleHeading = new javax.swing.JLabel();
        medicineLabel = new javax.swing.JLabel();
        medicineInput = new javax.swing.JComboBox<>();
        unitsLabel = new javax.swing.JLabel();
        unitsInput = new javax.swing.JSpinner();
        customerLabel = new javax.swing.JLabel();
        customerInput = new javax.swing.JTextField();
        phoneLabel = new javax.swing.JLabel();
        phoneInput = new javax.swing.JTextField();
        workerLabel = new javax.swing.JLabel();
        workerInput = new javax.swing.JTextField();
        timeLabel = new javax.swing.JLabel();
        timeInput = new javax.swing.JLabel();
        totalLabel = new javax.swing.JLabel();
        sellButton = new javax.swing.JButton();
        historyPanel = new javax.swing.JPanel();
        historyHeading = new javax.swing.JLabel();
        historyScroll = new javax.swing.JScrollPane();
        historyTable = new javax.swing.JTable();
        status = new javax.swing.JLabel();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);
        setTitle("Pharmacy Management System");

        backButton.setBackground(new java.awt.Color(102, 255, 102));
        backButton.setText("Back");
        backButton.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                backButtonActionPerformed(evt);
            }
        });

        title.setFont(new java.awt.Font("Dialog", 1, 24)); // NOI18N
        title.setForeground(new java.awt.Color(8, 76, 73));
        title.setText("Record Sales");

        refreshButton.setBackground(new java.awt.Color(102, 255, 102));
        refreshButton.setText("Refresh");
        refreshButton.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                refreshButtonActionPerformed(evt);
            }
        });

        inventoryPanel.setBackground(new java.awt.Color(255, 204, 204));

        searchButton.setText("Search");
        searchButton.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                searchButtonActionPerformed(evt);
            }
        });

        stockScroll.setBackground(new java.awt.Color(204, 204, 255));
        stockScroll.setViewportView(stockTable);

        javax.swing.GroupLayout inventoryPanelLayout = new javax.swing.GroupLayout(inventoryPanel);
        inventoryPanel.setLayout(inventoryPanelLayout);
        inventoryPanelLayout.setHorizontalGroup(
            inventoryPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, inventoryPanelLayout.createSequentialGroup()
                .addGap(43, 43, 43)
                .addGroup(inventoryPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(inventoryPanelLayout.createSequentialGroup()
                        .addComponent(stockScroll, javax.swing.GroupLayout.PREFERRED_SIZE, 0, Short.MAX_VALUE)
                        .addGap(100, 100, 100))
                    .addGroup(inventoryPanelLayout.createSequentialGroup()
                        .addComponent(searchField, javax.swing.GroupLayout.PREFERRED_SIZE, 348, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(33, 33, 33)
                        .addComponent(searchButton, javax.swing.GroupLayout.PREFERRED_SIZE, 95, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addContainerGap(27, Short.MAX_VALUE))))
        );
        inventoryPanelLayout.setVerticalGroup(
            inventoryPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(inventoryPanelLayout.createSequentialGroup()
                .addGap(12, 12, 12)
                .addGroup(inventoryPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(searchField, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(searchButton, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(20, 20, 20)
                .addComponent(stockScroll, 240, 326, Short.MAX_VALUE))
        );

        salePanel.setBackground(new java.awt.Color(255, 204, 204));

        saleHeading.setFont(new java.awt.Font("Dialog", 1, 19)); // NOI18N
        saleHeading.setForeground(new java.awt.Color(8, 76, 73));
        saleHeading.setText("Record a sale");

        medicineLabel.setText("Medicine");

        unitsLabel.setText("Quantity");

        customerLabel.setText("Customer name");

        phoneLabel.setText("Phone number");

        workerLabel.setText("Pharmacy worker");

        timeLabel.setText("Date and time");

        timeInput.setText("Automatic");

        totalLabel.setFont(new java.awt.Font("Dialog", 1, 19)); // NOI18N
        totalLabel.setForeground(new java.awt.Color(8, 76, 73));
        totalLabel.setText("Total: 0 RWF");

        sellButton.setBackground(new java.awt.Color(0, 107, 96));
        sellButton.setForeground(new java.awt.Color(255, 255, 255));
        sellButton.setText("Record sale");
        sellButton.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                sellButtonActionPerformed(evt);
            }
        });

        javax.swing.GroupLayout salePanelLayout = new javax.swing.GroupLayout(salePanel);
        salePanel.setLayout(salePanelLayout);
        salePanelLayout.setHorizontalGroup(
            salePanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(salePanelLayout.createSequentialGroup()
                .addGap(12, 12, 12)
                .addGroup(salePanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(saleHeading)
                    .addGroup(salePanelLayout.createSequentialGroup()
                        .addComponent(medicineLabel, javax.swing.GroupLayout.PREFERRED_SIZE, 134, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(10, 10, 10)
                        .addComponent(medicineInput, 165, 264, Short.MAX_VALUE))
                    .addGroup(salePanelLayout.createSequentialGroup()
                        .addComponent(unitsLabel, javax.swing.GroupLayout.PREFERRED_SIZE, 134, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(10, 10, 10)
                        .addComponent(unitsInput, 165, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                    .addGroup(salePanelLayout.createSequentialGroup()
                        .addComponent(customerLabel, javax.swing.GroupLayout.PREFERRED_SIZE, 134, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(10, 10, 10)
                        .addComponent(customerInput, 165, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                    .addGroup(salePanelLayout.createSequentialGroup()
                        .addComponent(phoneLabel, javax.swing.GroupLayout.PREFERRED_SIZE, 134, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(10, 10, 10)
                        .addComponent(phoneInput, 165, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                    .addGroup(salePanelLayout.createSequentialGroup()
                        .addComponent(workerLabel, javax.swing.GroupLayout.PREFERRED_SIZE, 134, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(10, 10, 10)
                        .addComponent(workerInput, 165, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                    .addGroup(salePanelLayout.createSequentialGroup()
                        .addComponent(timeLabel, javax.swing.GroupLayout.PREFERRED_SIZE, 134, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(10, 10, 10)
                        .addComponent(timeInput, 165, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                    .addComponent(totalLabel, 240, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(sellButton, 240, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                .addGap(12, 12, 12))
        );
        salePanelLayout.setVerticalGroup(
            salePanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(salePanelLayout.createSequentialGroup()
                .addGap(12, 12, 12)
                .addComponent(saleHeading, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(9, 9, 9)
                .addGroup(salePanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(medicineLabel, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(medicineInput, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(9, 9, 9)
                .addGroup(salePanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(unitsLabel, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(unitsInput, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(9, 9, 9)
                .addGroup(salePanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(customerLabel, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(customerInput, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(9, 9, 9)
                .addGroup(salePanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(phoneLabel, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(phoneInput, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(9, 9, 9)
                .addGroup(salePanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(workerLabel, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(workerInput, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(9, 9, 9)
                .addGroup(salePanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(timeLabel, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(timeInput, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(9, 9, 9)
                .addComponent(totalLabel, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(9, 9, 9)
                .addComponent(sellButton, javax.swing.GroupLayout.PREFERRED_SIZE, 36, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(12, 12, 12))
        );

        historyPanel.setBackground(new java.awt.Color(255, 204, 204));

        historyHeading.setFont(new java.awt.Font("Dialog", 1, 19)); // NOI18N
        historyHeading.setForeground(new java.awt.Color(8, 76, 73));
        historyHeading.setText("Sales history");

        historyScroll.setViewportView(historyTable);

        javax.swing.GroupLayout historyPanelLayout = new javax.swing.GroupLayout(historyPanel);
        historyPanel.setLayout(historyPanelLayout);
        historyPanelLayout.setHorizontalGroup(
            historyPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(historyPanelLayout.createSequentialGroup()
                .addGap(45, 45, 45)
                .addGroup(historyPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(historyHeading)
                    .addComponent(historyScroll, javax.swing.GroupLayout.PREFERRED_SIZE, 940, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );
        historyPanelLayout.setVerticalGroup(
            historyPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(historyPanelLayout.createSequentialGroup()
                .addContainerGap()
                .addComponent(historyHeading, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(15, 15, 15)
                .addComponent(historyScroll, 70, 128, Short.MAX_VALUE)
                .addGap(12, 12, 12))
        );

        status.setText("Connecting to pharmacy_db...");

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addGap(12, 12, 12)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(layout.createSequentialGroup()
                        .addComponent(title, javax.swing.GroupLayout.PREFERRED_SIZE, 669, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(133, 133, 133)
                        .addComponent(backButton, javax.swing.GroupLayout.PREFERRED_SIZE, 85, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                        .addComponent(refreshButton, javax.swing.GroupLayout.PREFERRED_SIZE, 87, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(0, 0, Short.MAX_VALUE))
                    .addGroup(layout.createSequentialGroup()
                        .addComponent(inventoryPanel, 425, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(salePanel, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(37, 37, 37))
                    .addComponent(historyPanel, 810, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(status, 405, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                .addGap(12, 12, 12))
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addGap(7, 7, 7)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(refreshButton, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(backButton, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(title, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(9, 9, 9)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(inventoryPanel, 366, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(salePanel, 366, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                .addGap(9, 9, 9)
                .addComponent(historyPanel, 133, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addGap(9, 9, 9)
                .addComponent(status, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(12, 12, 12))
        );

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void backButtonActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_backButtonActionPerformed
        backToMenu();
    }//GEN-LAST:event_backButtonActionPerformed

    private void refreshButtonActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_refreshButtonActionPerformed
        reload();
    }//GEN-LAST:event_refreshButtonActionPerformed

    private void searchButtonActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_searchButtonActionPerformed
        filterInventory();
    }//GEN-LAST:event_searchButtonActionPerformed

    private void sellButtonActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_sellButtonActionPerformed
        recordSale();
    }//GEN-LAST:event_sellButtonActionPerformed

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton backButton;
    private javax.swing.JTextField customerInput;
    private javax.swing.JLabel customerLabel;
    private javax.swing.JLabel historyHeading;
    private javax.swing.JPanel historyPanel;
    private javax.swing.JScrollPane historyScroll;
    private javax.swing.JTable historyTable;
    private javax.swing.JPanel inventoryPanel;
    private javax.swing.JComboBox<Medicine> medicineInput;
    private javax.swing.JLabel medicineLabel;
    private javax.swing.JTextField phoneInput;
    private javax.swing.JLabel phoneLabel;
    private javax.swing.JButton refreshButton;
    private javax.swing.JLabel saleHeading;
    private javax.swing.JPanel salePanel;
    private javax.swing.JButton searchButton;
    private javax.swing.JTextField searchField;
    private javax.swing.JButton sellButton;
    private javax.swing.JLabel status;
    private javax.swing.JScrollPane stockScroll;
    private javax.swing.JTable stockTable;
    private javax.swing.JLabel timeInput;
    private javax.swing.JLabel timeLabel;
    private javax.swing.JLabel title;
    private javax.swing.JLabel totalLabel;
    private javax.swing.JSpinner unitsInput;
    private javax.swing.JLabel unitsLabel;
    private javax.swing.JTextField workerInput;
    private javax.swing.JLabel workerLabel;
    // End of variables declaration//GEN-END:variables
}
