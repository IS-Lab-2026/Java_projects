/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package view;

 
    

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;

public class AdminDashboardView extends JFrame {
    // Products tab controls
    public JTextField txtProdCode = new JTextField(8);
    public JTextField txtProdName = new JTextField(12);
    public JTextField txtProdPrice = new JTextField(7);
    public JTextField txtProdQty = new JTextField(6);
    public JTextField txtProdSearch = new JTextField(12);
    public JButton btnAddProd = new JButton("Add");
    public JButton btnEditProd = new JButton("Update Selected");
    public JButton btnDelProd = new JButton("Delete Selected");
    public JButton btnSearchProd = new JButton("Search");
    public DefaultTableModel prodModel = new DefaultTableModel(
            new String[]{"ID", "Code", "Name", "Price", "Stock"}, 0
    );
    public JTable tblProducts = new JTable(prodModel);

    // Reports tab controls
    public JLabel lblDailyTotal = new JLabel("Today's Sales: 0 Rwf");
    public JTextArea txtTopProducts = new JTextArea(5, 30);
    public DefaultTableModel salesModel = new DefaultTableModel(
            new String[]{"Sale ID", "Cashier", "Total", "Paid", "Change", "Date"}, 0
    );
    public JTable tblSales = new JTable(salesModel);

    // Users tab controls
    public JTextField txtUserName = new JTextField(10);
    public JTextField txtUserPass = new JTextField(10);
    public JComboBox<String> cmbRole = new JComboBox<>(new String[]{"CASHIER", "ADMIN"});
    public JButton btnAddUser = new JButton("Add User");
    public JButton btnEditUser = new JButton("Update Selected");
    public JButton btnDelUser = new JButton("Remove Selected");
    public DefaultTableModel userModel = new DefaultTableModel(
            new String[]{"ID", "Username", "Role"}, 0
    );
    public JTable tblUsers = new JTable(userModel);
    public JButton btnLogout = new JButton("Logout");

    public AdminDashboardView(String adminName) {
        setTitle("POS Admin Dashboard - " + adminName);
        setSize(880, 540);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        JTabbedPane tabs = new JTabbedPane();
        tabs.add("Products & Stock", buildProductsTab());
        tabs.add("Sales & Reports", buildReportsTab());
        tabs.add("Users", buildUsersTab());
        add(tabs);
    }

    private JPanel buildProductsTab() {
        JPanel panel = new JPanel(new BorderLayout(8, 8));
        JPanel form = new JPanel(new FlowLayout(FlowLayout.LEFT));
        form.add(new JLabel("Code:")); form.add(txtProdCode);
        form.add(new JLabel("Name:")); form.add(txtProdName);
        form.add(new JLabel("Price:")); form.add(txtProdPrice);
        form.add(new JLabel("Qty:")); form.add(txtProdQty);
        form.add(btnAddProd);
        form.add(btnEditProd);
        form.add(btnDelProd);

        JPanel searchBar = new JPanel(new FlowLayout(FlowLayout.LEFT));
        searchBar.add(new JLabel("Search Name/Code:"));
        searchBar.add(txtProdSearch);
        searchBar.add(btnSearchProd);

        JPanel top = new JPanel(new BorderLayout());
        top.add(form, BorderLayout.NORTH);
        top.add(searchBar, BorderLayout.SOUTH);

        panel.add(top, BorderLayout.NORTH);
        panel.add(new JScrollPane(tblProducts), BorderLayout.CENTER);
        return panel;
    }

    private JPanel buildReportsTab() {
        JPanel panel = new JPanel(new BorderLayout(8, 8));
        JPanel top = new JPanel(new BorderLayout());
        lblDailyTotal.setFont(new Font("SansSerif", Font.BOLD, 15));
        txtTopProducts.setEditable(false);
        top.add(lblDailyTotal, BorderLayout.NORTH);
        top.add(new JScrollPane(txtTopProducts), BorderLayout.CENTER);

        panel.add(top, BorderLayout.NORTH);
        panel.add(new JScrollPane(tblSales), BorderLayout.CENTER);
        return panel;
    }

    private JPanel buildUsersTab() {
        JPanel panel = new JPanel(new BorderLayout(8, 8));
        JPanel form = new JPanel(new FlowLayout(FlowLayout.LEFT));
        form.add(new JLabel("Username:")); form.add(txtUserName);
        form.add(new JLabel("Password:")); form.add(txtUserPass);
        form.add(new JLabel("Role:")); form.add(cmbRole);
        form.add(btnAddUser);
        form.add(btnEditUser);
        form.add(btnDelUser);

        panel.add(form, BorderLayout.NORTH);
        panel.add(new JScrollPane(tblUsers), BorderLayout.CENTER);
        JPanel adminTopBar = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        adminTopBar.add(btnLogout);
        add(adminTopBar, BorderLayout.NORTH);
        return panel;
    }
}

