/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package view;

/**
 *
 * @author maria
 */
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;

public class CashierView extends JFrame {
    public JTextField txtSearch = new JTextField(14);
    public JButton btnSearch = new JButton("Search");
    public JComboBox<String> cmbProducts = new JComboBox<>();
    public JTextField txtQty = new JTextField("1", 4);
    public JButton btnAddCart = new JButton("Add to Cart");
    public JButton btnRemoveItem = new JButton("Remove Item");
    public JButton btnUpdateQty = new JButton("Update Qty");

    public DefaultTableModel cartModel = new DefaultTableModel(
            new String[]{"Code", "Product", "Price", "Qty", "Subtotal"}, 0
    );
    public JTable tblCart = new JTable(cartModel);

    public JLabel lblTotal = new JLabel("Total: 0 Rwf");
    public JTextField txtPaid = new JTextField(8);
    public JLabel lblChange = new JLabel("Change: 0 Rwf");
    public JButton btnCheckout = new JButton("Pay & Print Receipt");
    public JTextArea txtReceipt = new JTextArea(12, 26);
    public JButton btnLogout = new JButton("Logout");

    public CashierView(String cashierName) {
        setTitle("POS Cashier - " + cashierName);
        setSize(1100, 600);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(8, 8));

        JPanel topPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        topPanel.add(new JLabel("Name/Code:"));
        topPanel.add(txtSearch);
        topPanel.add(btnSearch);
        topPanel.add(new JLabel("Product:"));
        topPanel.add(cmbProducts);
        topPanel.add(new JLabel("Qty:"));
        topPanel.add(txtQty);
        topPanel.add(btnAddCart);
        topPanel.add(btnUpdateQty);
        topPanel.add(btnRemoveItem);
        JPanel northBox = new JPanel(new BorderLayout());

        JPanel topBar = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        topBar.add(btnLogout);

        northBox.add(topBar, BorderLayout.NORTH);
        northBox.add(topPanel, BorderLayout.CENTER);
        add(northBox, BorderLayout.NORTH);
        add(new JScrollPane(tblCart), BorderLayout.CENTER);

        JPanel rightPanel = new JPanel(new BorderLayout(6, 6));
        rightPanel.setPreferredSize(new Dimension(280, 0));

        JPanel payPanel = new JPanel(new GridLayout(4, 2, 5, 5));
        lblTotal.setFont(new Font("SansSerif", Font.BOLD, 15));
        payPanel.add(lblTotal);
        payPanel.add(new JLabel(""));
        payPanel.add(new JLabel("Amount Paid:"));
        payPanel.add(txtPaid);
        payPanel.add(lblChange);
        payPanel.add(new JLabel(""));
        payPanel.add(btnCheckout);

        txtReceipt.setEditable(false);
        rightPanel.add(payPanel, BorderLayout.NORTH);
        rightPanel.add(new JScrollPane(txtReceipt), BorderLayout.CENTER);
        add(rightPanel, BorderLayout.EAST);
        
    }
}

