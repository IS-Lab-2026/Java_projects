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

public class AddMedicine extends JFrame {
    private final PharmacyDAO dao = new PharmacyDAO();
    private final DateTimeFormatter dateFormat = DateTimeFormatter.ofPattern("dd MMM yyyy, HH:mm", Locale.ENGLISH);
    private List<Medicine> inventory = List.of();
    private final Timer timer = new Timer(1000, event -> updateClock());

    public AddMedicine() {
        if (!Session.guard(this, true)) return;
        initComponents();
        Theme.centerExisting(this);
        configureTable(stockTable, "Medicine", "Unit price (RWF)", "In stock");
        stockTable.getColumnModel().getColumn(0).setPreferredWidth(200);
        getContentPane().setBackground(new Color(235, 241, 243));
        searchField.addActionListener(e -> filterInventory());
        searchField.setToolTipText("Enter a medicine name. Clear and press Enter to show all.");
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
        setTitle("Medicine Stock - " + time);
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
        inventory = data.medicines();
        filterInventory();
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
                } catch (InterruptedException ex) {
                    Thread.currentThread().interrupt();
                    status.setText("Interrupted. Refresh to check records.");
                } catch (ExecutionException ex) {
                    String message = saved ? "Saved. Refresh to reload records." : "Check XAMPP MySQL and database.properties, then click Refresh.";
                    status.setText(message);
                    addButton.setEnabled(false);
                    JOptionPane.showMessageDialog(AddMedicine.this, message + "\n" + ex.getCause().getMessage(),
                            "Database message", JOptionPane.WARNING_MESSAGE);
                }
            }
        }.execute();
    }

    private void setBusy(boolean busy) {
        for (java.awt.Component component : new java.awt.Component[]{
                refreshButton, stockTable,
                nameField, priceField, stockField, addButton}) {
            component.setEnabled(!busy);
        }
    }

    private void addMedicine() {
        try {
            String name = required(nameField, "medicine name", 120);
            int price = positive(priceField, "unit price");
            int units = positive(stockField, "quantity");
            for (Medicine m : inventory) {
                if (m.name().equalsIgnoreCase(name) && m.price() != price) {
                    int decision = JOptionPane.showConfirmDialog(this,
                            "Add units and change the selling price from " + m.price() + " to " + price + " RWF?",
                            "Confirm price change", JOptionPane.YES_NO_OPTION);
                    if (decision != JOptionPane.YES_OPTION) return;
                }
            }
            runTask(() -> {
                dao.addStock(name, price, units);
                return null;
            }, () -> {
                nameField.setText("");
                priceField.setText("");
                stockField.setText("");
                searchField.setText("");
            }, "Added " + units + " units of " + name + ".");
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
        addHeading = new javax.swing.JLabel();
        nameLabel = new javax.swing.JLabel();
        priceLabel = new javax.swing.JLabel();
        stockLabel = new javax.swing.JLabel();
        spaceLabel = new javax.swing.JLabel();
        nameField = new javax.swing.JTextField();
        priceField = new javax.swing.JTextField();
        stockField = new javax.swing.JTextField();
        addButton = new javax.swing.JButton();
        status = new javax.swing.JLabel();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);
        setTitle("Pharmacy Management System");

        backButton.setBackground(new java.awt.Color(255, 102, 102));
        backButton.setText("Back");
        backButton.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                backButtonActionPerformed(evt);
            }
        });

        title.setFont(new java.awt.Font("Dialog", 1, 24)); // NOI18N
        title.setForeground(new java.awt.Color(8, 76, 73));
        title.setText("Medicine Stock");

        refreshButton.setBackground(new java.awt.Color(255, 102, 102));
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

        stockScroll.setBackground(new java.awt.Color(255, 255, 204));
        stockScroll.setViewportView(stockTable);

        addHeading.setFont(new java.awt.Font("Dialog", 1, 19)); // NOI18N
        addHeading.setForeground(new java.awt.Color(8, 76, 73));
        addHeading.setText("Add new medicine");

        nameLabel.setText("Medicine name");

        priceLabel.setText("Unit price (RWF)");

        stockLabel.setText("Quantity");

        spaceLabel.setText(" ");

        addButton.setBackground(new java.awt.Color(0, 107, 96));
        addButton.setForeground(new java.awt.Color(255, 255, 255));
        addButton.setText("+ Add to stock");
        addButton.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                addButtonActionPerformed(evt);
            }
        });

        javax.swing.GroupLayout inventoryPanelLayout = new javax.swing.GroupLayout(inventoryPanel);
        inventoryPanel.setLayout(inventoryPanelLayout);
        inventoryPanelLayout.setHorizontalGroup(
            inventoryPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(inventoryPanelLayout.createSequentialGroup()
                .addGap(12, 12, 12)
                .addGroup(inventoryPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(inventoryPanelLayout.createSequentialGroup()
                        .addComponent(searchField, 170, 420, Short.MAX_VALUE)
                        .addGap(10, 10, 10)
                        .addComponent(searchButton, javax.swing.GroupLayout.PREFERRED_SIZE, 95, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addComponent(stockScroll, 390, 555, Short.MAX_VALUE)
                    .addComponent(addHeading)
                    .addGroup(inventoryPanelLayout.createSequentialGroup()
                        .addComponent(nameLabel, 125, 203, Short.MAX_VALUE)
                        .addGap(10, 10, 10)
                        .addComponent(priceLabel, javax.swing.GroupLayout.PREFERRED_SIZE, 122, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(10, 10, 10)
                        .addComponent(stockLabel, javax.swing.GroupLayout.PREFERRED_SIZE, 85, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(10, 10, 10)
                        .addComponent(spaceLabel, javax.swing.GroupLayout.PREFERRED_SIZE, 146, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addGroup(inventoryPanelLayout.createSequentialGroup()
                        .addComponent(nameField, 125, 195, Short.MAX_VALUE)
                        .addGap(10, 10, 10)
                        .addComponent(priceField, javax.swing.GroupLayout.PREFERRED_SIZE, 122, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(10, 10, 10)
                        .addComponent(stockField, javax.swing.GroupLayout.PREFERRED_SIZE, 85, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(10, 10, 10)
                        .addComponent(addButton, javax.swing.GroupLayout.PREFERRED_SIZE, 146, javax.swing.GroupLayout.PREFERRED_SIZE)))
                .addGap(12, 12, 12))
        );
        inventoryPanelLayout.setVerticalGroup(
            inventoryPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(inventoryPanelLayout.createSequentialGroup()
                .addGap(12, 12, 12)
                .addGroup(inventoryPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(searchField, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(searchButton, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(9, 9, 9)
                .addComponent(stockScroll, 90, 178, Short.MAX_VALUE)
                .addGap(9, 9, 9)
                .addComponent(addHeading, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(9, 9, 9)
                .addGroup(inventoryPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(nameLabel, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(priceLabel, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(stockLabel, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(spaceLabel, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(9, 9, 9)
                .addGroup(inventoryPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(nameField, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(priceField, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(stockField, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(addButton, javax.swing.GroupLayout.PREFERRED_SIZE, 32, javax.swing.GroupLayout.PREFERRED_SIZE))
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
                        .addComponent(title, 200, 312, Short.MAX_VALUE)
                        .addGap(101, 101, 101)
                        .addComponent(backButton, javax.swing.GroupLayout.PREFERRED_SIZE, 85, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                        .addComponent(refreshButton, javax.swing.GroupLayout.PREFERRED_SIZE, 100, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addComponent(inventoryPanel, 535, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(status, 405, 580, Short.MAX_VALUE))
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
                .addComponent(inventoryPanel, 321, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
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

    private void addButtonActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_addButtonActionPerformed
        addMedicine();
    }//GEN-LAST:event_addButtonActionPerformed

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton addButton;
    private javax.swing.JLabel addHeading;
    private javax.swing.JButton backButton;
    private javax.swing.JPanel inventoryPanel;
    private javax.swing.JTextField nameField;
    private javax.swing.JLabel nameLabel;
    private javax.swing.JTextField priceField;
    private javax.swing.JLabel priceLabel;
    private javax.swing.JButton refreshButton;
    private javax.swing.JButton searchButton;
    private javax.swing.JTextField searchField;
    private javax.swing.JLabel spaceLabel;
    private javax.swing.JLabel status;
    private javax.swing.JTextField stockField;
    private javax.swing.JLabel stockLabel;
    private javax.swing.JScrollPane stockScroll;
    private javax.swing.JTable stockTable;
    private javax.swing.JLabel title;
    // End of variables declaration//GEN-END:variables
}
