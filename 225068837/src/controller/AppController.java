 package rw.imizi.controller;

import java.awt.*;
import java.sql.SQLException;
import java.util.*;
import javax.swing.*;
import rw.imizi.model.*;
import rw.imizi.view.*;

/** Controller: validates input, calls the model, updates the views. */
public class AppController {
    private final Dao dao = new Dao();
    private static final java.nio.file.Path SAVED_EMAIL = java.nio.file.Path.of("saved_email.txt");

    private interface Action { void run() throws Exception; }

    private void safely(Action a) {
        try { a.run(); }
        catch (NumberFormatException e) { say("Enter whole numbers for quantity, price and stock."); }
        catch (java.sql.SQLIntegrityConstraintViolationException e) { say("That email is already registered."); }
        catch (Exception e) { say(e.getMessage()); }
    }
    private void say(String message) { JOptionPane.showMessageDialog(null, message); }
    private static void require(boolean ok, String message) { if (!ok) throw new IllegalArgumentException(message); }
    private static Object selected(JTable t) {
        require(t.getSelectedRow() >= 0, "Select a row first.");
        return t.getValueAt(t.getSelectedRow(), 0);
    }

    public void start() {
        try { dao.setup(); }
        catch (SQLException e) { say("Cannot use the database. Close any other copy of the app.\n" + e.getMessage()); return; }
        showLogin();
    }

    private void showLogin() {
        var v = new LoginView();

        // Auto-fill last saved email
        try {
            if (java.nio.file.Files.exists(SAVED_EMAIL)) {
                v.email.setText(java.nio.file.Files.readString(SAVED_EMAIL).trim());
            }
        } catch (Exception ignored) {}

        v.signIn.addActionListener(e -> safely(() -> {
            String email = v.email.getText().trim();
            User u = dao.login(email, new String(v.password.getPassword()));
            require(u != null, "Wrong email or password.");

            // Save email for next time
            try { java.nio.file.Files.writeString(SAVED_EMAIL, email); } catch (Exception ignored) {}

            v.dispose();
            showMain(u);
        }));

        v.register.addActionListener(e -> safely(() -> {
            String name = v.name.getText().trim(), email = v.email.getText().trim(), pass = new String(v.password.getPassword());
            require(!name.isEmpty() && email.contains("@") && pass.length() >= 6, "Enter a name, a valid email and a password of 6+ characters.");
            dao.register(name, email, pass, (String) v.role.getSelectedItem());
            say("Account created. You can sign in.");
        }));

        v.setVisible(true);
    }

    /** The latest delivery time for a slot: today, or tomorrow if that time has passed. */
    private static java.time.LocalDateTime due(String slot) {
        int hour = slot.equals("Morning") ? 12 : slot.equals("Afternoon") ? 17 : 21;
        var now = java.time.LocalDateTime.now();
        var end = now.toLocalDate().atTime(hour, 0);
        return now.isBefore(end) ? end : end.plusDays(1);
    }
    private static String timeLeft(String status, java.sql.Timestamp due) {
        if (status.equals("DELIVERED")) return "Your order has been delivered.";
        if (due == null) return "No delivery time for this order.";
        var end = due.toLocalDateTime();
        long minutes = java.time.Duration.between(java.time.LocalDateTime.now(), end).toMinutes();
        if (minutes <= 0) return "Running late. Please contact the vendor.";
        return "Arrives within " + minutes / 60 + " h " + minutes % 60 + " min (by "
                + end.format(java.time.format.DateTimeFormatter.ofPattern("d MMM, HH:mm")) + ")";
    }

    private void showMain(User u) {
        var v = new MainView("Imizi Fresh - " + u.name());
        v.signOut.addActionListener(e -> { v.dispose(); showLogin(); });
        boolean customer = u.role().equals("CUSTOMER"), vendor = u.role().equals("VENDOR");
        var reloads = new ArrayList<Action>();
        Action reload = () -> { for (var a : reloads) a.run(); };
        var cart = new LinkedHashMap<Integer, Integer>();
        String mine = vendor ? "vendor_id=?" : customer ? "customer_id=?" : "?>0";

        // Home page for customers, dashboard for vendors and admin
        String[][] cards = customer
                ? new String[][]{{"Products available", "SELECT COUNT(*) FROM products WHERE stock>0 AND ?>0"},
                    {"My orders", "SELECT COUNT(*) FROM orders WHERE " + mine},
                    {"On the way", "SELECT COUNT(*) FROM orders WHERE status='OUT_FOR_DELIVERY' AND " + mine}}
                : new String[][]{
                    {vendor ? "My sales (RWF)" : "Total sales (RWF)", "SELECT COALESCE(SUM(total),0) FROM orders WHERE " + mine},
                    {"Orders to deliver", "SELECT COUNT(*) FROM orders WHERE status<>'DELIVERED' AND " + mine},
                    vendor ? new String[]{"Low stock (under 10)", "SELECT COUNT(*) FROM products WHERE stock<10 AND vendor_id=?"}
                           : new String[]{"Vendors to approve", "SELECT COUNT(*) FROM users WHERE role='VENDOR' AND approved=false AND ?>0"},
                    {"Profit / Loss (RWF)", vendor
                        ? "SELECT COALESCE(SUM((oi.unit_price - oi.cost_price)*oi.qty),0) FROM order_items oi WHERE oi.vendor_id=?"
                        : "SELECT COALESCE(SUM((oi.unit_price - oi.cost_price)*oi.qty),0) FROM order_items oi"}
                };
        var home = new JPanel(new GridLayout(1, 0, 16, 0));
        for (var card : cards) {
            var value = new JLabel("0", SwingConstants.CENTER);
            value.setFont(value.getFont().deriveFont(Font.BOLD, 36f));
            value.setForeground(Theme.GREEN);
            value.setBorder(BorderFactory.createTitledBorder(card[0]));
            home.add(value);
            reloads.add(() -> {
                int val = Integer.parseInt(String.valueOf(dao.query(card[1], u.id()).get(0)[0]));
                if (card[0].startsWith("Profit")) {
                    value.setText((val >= 0 ? "+" : "") + val);
                    value.setForeground(val >= 0 ? Theme.GREEN : Color.RED);
                } else {
                    value.setText(String.valueOf(val));
                }
            });
        }
        var page = new JPanel(new BorderLayout(0, 20));
        page.setBorder(BorderFactory.createEmptyBorder(30, 30, 220, 30));
        page.add(new JLabel(customer ? "Welcome. Fresh fruits and vegetables, delivered to your home." : "Your business at a glance"), BorderLayout.NORTH);
        page.add(home);
        v.tabs.addTab(customer ? "Home" : "Dashboard", page);

        var products = MainView.table("ID", "Product", "Unit", "Price RWF", "Stock", "Vendor");
        var search = new JTextField(12);
        var find = new JButton("Search");
        reloads.add(() -> MainView.fill(products, dao.query(
                "SELECT p.id,p.name,p.unit,p.price,p.stock,u.name FROM products p JOIN users u ON u.id=p.vendor_id WHERE LOWER(p.name) LIKE LOWER(?)",
                "%" + search.getText().trim() + "%")));
        find.addActionListener(e -> safely(reload));

        // Orders table includes Customer name
        var orders = MainView.table("No.", "Customer", "Items", "Address", "Total RWF", "Payment", "Status", "Due");
        reloads.add(() -> MainView.fill(orders, dao.query(
                "SELECT id,customer_name,items,address,total,payment_ref,status,due FROM orders WHERE " + mine + " ORDER BY id DESC", u.id())));

        if (customer) {
            var qty = new JTextField("1", 4);
            var add = new JButton("Add to cart");
            v.addTab("Products", products, new JLabel("Search"), search, find, new JLabel("Qty"), qty, add);
            var basket = MainView.table("ID", "Product", "Qty", "Subtotal RWF");
            var total = new JLabel();
            reloads.add(() -> {
                var rows = new ArrayList<Object[]>();
                long sum = 0;
                for (var item : cart.entrySet()) {
                    var p = dao.query("SELECT name,price FROM products WHERE id=?", item.getKey()).get(0);
                    long line = (long) (Integer) p[1] * item.getValue();
                    rows.add(new Object[]{item.getKey(), p[0], item.getValue(), line});
                    sum += line;
                }
                MainView.fill(basket, rows);
                total.setText("Total to pay: " + sum + " RWF");
            });
            add.addActionListener(e -> safely(() -> {
                int id = (Integer) selected(products), n = Integer.parseInt(qty.getText().trim());
                require(n > 0 && n <= 1000, "Quantity must be from 1 to 1000.");
                cart.merge(id, n, Integer::sum);
                reload.run();
                say("Added to cart.");
            }));
            var remove = new JButton("Remove selected");
            var go = new JButton("Go to checkout");
            remove.addActionListener(e -> safely(() -> { cart.remove(selected(basket)); reload.run(); }));
            go.addActionListener(e -> v.tabs.setSelectedIndex(3));
            v.addTab("Cart", basket, remove, go);

            JTextField address = new JTextField(20), phone = new JTextField(12);
            var slot = new JComboBox<>(new String[]{"Morning", "Afternoon", "Evening"});
            var pay = new JButton("Pay now");
            var form = new JPanel(new GridLayout(0, 2, 10, 12));
            for (var part : new JComponent[]{total, new JLabel("Payment is simulated"), new JLabel("Delivery address"), address,
                    new JLabel("Delivery time"), slot, new JLabel("Mobile money number"), phone, new JLabel(), pay}) form.add(part);
            var checkout = new JPanel();
            checkout.add(form);
            v.tabs.addTab("Checkout", checkout);
            pay.addActionListener(e -> safely(() -> {
                String a = address.getText().trim();
                require(!cart.isEmpty(), "Your cart is empty.");
                require(!a.isEmpty() && a.length() <= 180, "Enter a delivery address.");
                require(phone.getText().trim().matches("07[2389]\\d{7}"), "Enter a mobile money number, e.g. 0781234567.");
                dao.order(u.id(), cart, a + " (" + slot.getSelectedItem() + ")", due((String) slot.getSelectedItem()));
                cart.clear();
                reload.run();
                say("Payment confirmed (simulated). Order placed.");
                v.tabs.setSelectedIndex(4);
            }));

            var progress = new JProgressBar(0, 4);
            progress.setStringPainted(true);
            progress.setString("Select an order to track it");
            progress.setPreferredSize(new Dimension(420, 28));
            var remaining = new JLabel();
            Runnable countdown = () -> {
                int row = orders.getSelectedRow();
                remaining.setText(row < 0 ? "" : timeLeft((String) orders.getValueAt(row, 6), (java.sql.Timestamp) orders.getValueAt(row, 7)));
            };
            orders.getSelectionModel().addListSelectionListener(e -> countdown.run());
            var timer = new javax.swing.Timer(30_000, e -> countdown.run());
            timer.start();
            v.signOut.addActionListener(e -> timer.stop());
            orders.getSelectionModel().addListSelectionListener(e -> {
                int row = orders.getSelectedRow();
                String status = row < 0 ? "" : (String) orders.getValueAt(row, 6);
                progress.setValue(java.util.List.of("", "PLACED", "PACKED", "OUT_FOR_DELIVERY", "DELIVERED").indexOf(status));
                progress.setString(row < 0 ? "Select an order to track it" : status.replace('_', ' '));
            });
            var refresh = new JButton("Refresh");
            refresh.addActionListener(e -> safely(reload));
            v.addTab("Track order", orders, progress, refresh, remaining);
        } else {
            if (vendor) {
                JTextField name = new JTextField(8), unit = new JTextField(4), price = new JTextField(5), stock = new JTextField(4);
                JButton add = new JButton("Add"), save = new JButton("Set stock of selected");
                add.addActionListener(e -> safely(() -> {
                    require(u.approved(), "An admin must approve you first. Then sign in again.");
                    int p = Integer.parseInt(price.getText().trim()), n = Integer.parseInt(stock.getText().trim());
                    require(!name.getText().isBlank() && !unit.getText().isBlank() && p > 0 && n >= 0, "Check the product details.");
                    dao.addProduct(u.id(), name.getText().trim(), unit.getText().trim(), p, n);
                    reload.run();
                }));
                save.addActionListener(e -> safely(() -> {
                    int n = Integer.parseInt(stock.getText().trim());
                    require(n >= 0, "Stock cannot be negative.");
                    require(dao.update("UPDATE products SET stock=? WHERE id=? AND vendor_id=?", n, selected(products), u.id()) == 1,
                            "You can only change your own products.");
                    reload.run();
                }));
                v.addTab("Products", products, new JLabel("Name"), name, new JLabel("Unit"), unit, new JLabel("Price"), price,
                        new JLabel("Stock"), stock, add, save);
            } else v.addTab("Products", products, new JLabel("Search"), search, find);

            var next = new JButton("Next status");
            next.addActionListener(e -> safely(() -> {
                dao.update("UPDATE orders SET status=CASE status WHEN 'PLACED' THEN 'PACKED' WHEN 'PACKED' THEN 'OUT_FOR_DELIVERY' "
                        + "ELSE 'DELIVERED' END WHERE id=?", selected(orders));
                reload.run();
            }));
            v.addTab("Orders", orders, next);

            if (!vendor) {
                var pending = MainView.table("ID", "Vendor", "Email");
                reloads.add(() -> MainView.fill(pending, dao.query("SELECT id,name,email FROM users WHERE role='VENDOR' AND approved=false")));
                var approve = new JButton("Approve");
                approve.addActionListener(e -> safely(() -> {
                    dao.update("UPDATE users SET approved=true WHERE id=?", selected(pending));
                    reload.run();
                }));
                v.addTab("Approve vendors", pending, approve);
            }
        }
        v.tabs.addChangeListener(e -> safely(reload));
        safely(reload);
        v.setVisible(true);
    }
}