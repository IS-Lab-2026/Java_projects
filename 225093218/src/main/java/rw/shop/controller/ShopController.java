package rw.shop.controller;

import java.sql.SQLException;
import java.time.LocalDate;
import javax.swing.*;
import rw.shop.model.Dao;
import rw.shop.view.*;

/** Controller: checks input, calls the model, updates the views. */
public class ShopController {
    private final Dao dao = new Dao("jdbc:mysql://localhost:3306/shop_credit_db?createDatabaseIfNotExist=true");
    private MainView v;
    private int customer; // id of the selected customer, 0 = none

    private interface Action { void run() throws Exception; }
    private void safely(Action a) {
        try { a.run(); }
        catch (NumberFormatException e) { say("Enter the amount as a whole number."); }
        catch (java.time.format.DateTimeParseException e) { say("Enter the date as YYYY-MM-DD."); }
        catch (java.sql.SQLIntegrityConstraintViolationException e) { say("A customer with this phone number already exists."); }
        catch (Exception e) { say(e.getMessage()); }
    }
    private void say(String text) { JOptionPane.showMessageDialog(v, text); }
    private static void require(boolean ok, String text) { if (!ok) throw new IllegalArgumentException(text); }

    public void start() {
        try { dao.setup(); }
        catch (SQLException e) { say("Cannot open the database. Start MySQL in XAMPP.\n" + e.getMessage()); return; }
        var login = new LoginView();
        // Demo owner account for coursework; change it before real use
        login.login.addActionListener(e -> {
            if (login.username.getText().equals("admin") && new String(login.password.getPassword()).equals("admin123")) {
                login.dispose();
                safely(this::open);
            } else say("Wrong username or password.");
        });
        login.setVisible(true);
    }

    private void open() throws SQLException {
        v = new MainView();
        v.date.setText(LocalDate.now().toString());
        v.find.addActionListener(e -> safely(() -> {
            refresh();
            if (v.customers.getRowCount() == 0) say("Customer not found. Fill in the details and click Register.");
        }));
        v.register.addActionListener(e -> safely(() -> saveCustomer(false)));
        v.edit.addActionListener(e -> safely(() -> saveCustomer(true)));
        v.customers.getSelectionModel().addListSelectionListener(e -> {
            int row = v.customers.getSelectedRow();
            if (e.getValueIsAdjusting() || row < 0) return;
            customer = (Integer) v.customers.getValueAt(row, 0);
            v.name.setText((String) v.customers.getValueAt(row, 1));
            v.phone.setText((String) v.customers.getValueAt(row, 2));
            v.address.setText((String) v.customers.getValueAt(row, 3));
            safely(this::showHistory);
        });
        v.credit.addActionListener(e -> safely(() -> record("CREDIT")));
        v.payment.addActionListener(e -> safely(() -> record("PAYMENT")));
        v.exit.addActionListener(e -> System.exit(0));
        refresh();
        v.setVisible(true);
    }

    private void saveCustomer(boolean update) throws SQLException {
        String name = v.name.getText().trim(), phone = v.phone.getText().trim(), address = v.address.getText().trim();
        require(!name.isEmpty() && !address.isEmpty() && name.length() <= 100 && address.length() <= 150, "Enter the name and address.");
        require(phone.matches("\\d{10}"), "Enter a 10-digit phone number.");
        if (update) {
            require(customer > 0, "Select a customer first.");
            dao.updateCustomer(customer, name, phone, address);
        } else dao.addCustomer(name, phone, address);
        v.search.setText("");
        refresh();
        say(update ? "Customer updated." : "Customer registered.");
    }

    private void record(String type) throws SQLException {
        require(customer > 0, "Select a customer on the Customers tab first.");
        String text = v.description.getText().trim();
        require(!text.isEmpty() && text.length() <= 200, "Enter a description.");
        LocalDate date = LocalDate.parse(v.date.getText().trim());
        require(!date.isAfter(LocalDate.now()), "The date cannot be in the future.");
        dao.record(customer, type, text, Long.parseLong(v.amount.getText().trim()), date);
        v.description.setText("");
        v.amount.setText("");
        refresh();
        say("Saved. New balance: " + dao.balance(customer) + " RWF");
    }

    private void showHistory() throws SQLException {
        MainView.fill(v.history, dao.history(customer));
        v.selected.setText(v.name.getText() + " owes " + dao.balance(customer) + " RWF");
    }

    private void refresh() throws SQLException {
        MainView.fill(v.customers, dao.search(v.search.getText().trim()));
        var debtors = dao.debtors();
        MainView.fill(v.debts, debtors);
        long sum = 0;
        for (var d : debtors) sum += ((Number) d[4]).longValue();
        v.total.setText(debtors.size() + " customers owe a total of " + sum + " RWF");
        if (customer > 0) showHistory();
    }
}
