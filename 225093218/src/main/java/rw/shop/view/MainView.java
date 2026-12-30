package rw.shop.view;

import java.awt.*;
import java.util.List;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;

public class MainView extends JFrame {
    public final JTabbedPane tabs = new JTabbedPane();
    public final JTextField search = new JTextField(14), name = new JTextField(12), phone = new JTextField(10),
            address = new JTextField(12), description = new JTextField(16), amount = new JTextField(8), date = new JTextField(9);
    public final JButton find = new JButton("Search"), register = new JButton("Register"), edit = new JButton("Update selected"),
            credit = new JButton("Record credit"), payment = new JButton("Record payment"), exit = new JButton("Exit");
    public final JTable customers = table("ID", "Name", "Phone", "Address", "Balance RWF"),
            history = table("Date", "Type", "Description", "Amount RWF"),
            debts = table("ID", "Name", "Phone", "Address", "Owes RWF");
    public final JLabel selected = new JLabel("Select a customer on the Customers tab."), total = new JLabel();

    public MainView() {
        super("Small Shop Credit and Debt Management");
        tabs.addTab("Customers", page(customers, row(new JLabel("Search"), search, find),
                row(new JLabel("Name"), name, new JLabel("Phone"), phone, new JLabel("Address"), address), row(register, edit)));
        tabs.addTab("Credit and payments", page(history, row(selected),
                row(new JLabel("Description"), description, new JLabel("Amount"), amount, new JLabel("Date"), date), row(credit, payment)));
        tabs.addTab("Debt overview", page(debts, row(total)));
        add(tabs);
        add(row(exit), BorderLayout.SOUTH);
        setSize(850, 550);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
    }
    private static JPanel row(JComponent... parts) {
        var p = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 6));
        for (var part : parts) p.add(part);
        return p;
    }
    private static JPanel page(JTable table, JPanel... rows) {
        var top = new JPanel(new GridLayout(0, 1));
        for (var r : rows) top.add(r);
        var p = new JPanel(new BorderLayout());
        p.add(top, BorderLayout.NORTH);
        p.add(new JScrollPane(table));
        return p;
    }
    private static JTable table(String... columns) {
        var t = new JTable(new DefaultTableModel(columns, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        });
        t.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        t.setRowHeight(26);
        return t;
    }
    public static void fill(JTable t, List<Object[]> rows) {
        var m = (DefaultTableModel) t.getModel();
        m.setRowCount(0);
        rows.forEach(m::addRow);
    }
}
