package com.onlineticketing.ui;

import com.onlineticketing.dao.TicketingDAO;
import com.onlineticketing.model.RouteOption;
import java.awt.*;
import java.awt.print.PrinterException;
import java.time.LocalDate;
import java.util.List;
import javax.swing.*;
import javax.swing.border.EmptyBorder;

public class OnlineTicketingFrame extends JFrame {

    private final TicketingDAO dao = new TicketingDAO();

    private final JTextField txtFullName = new JTextField(22);
    private final JTextField txtPhone = new JTextField(22);
    private final JTextField txtEmail = new JTextField(22);
    private final JTextField txtLocation = new JTextField(22);

    private final JComboBox<RouteOption> cmbRoute = new JComboBox<>();
    private final JTextField txtTravelDate = new JTextField(LocalDate.now().plusDays(1).toString(), 12);
    private final JComboBox<String> cmbSeat = new JComboBox<>(new String[]{
        "A01", "A02", "A03", "A04", "B01", "B02", "B03", "B04", "C01", "C02"
    });
    private final JLabel lblFareDisplay = new JLabel("0 RWF");

    private final JRadioButton rdoMomo = new JRadioButton("MoMo (MTN / Airtel)", true);
    private final JRadioButton rdoVisa = new JRadioButton("Visa Card");
    private final JLabel lblPaymentInput = new JLabel("MoMo Number:");
    private final JTextField txtPaymentInput = new JTextField(20);

    private final JTextArea txtTicketPreview = new JTextArea(18, 42);
    private final JButton btnPrintTicket = new JButton("Print Travel Ticket");

    public OnlineTicketingFrame() {
        setTitle("Online Ticketing - Nyabugogo Bus Park Dispatch");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(1020, 640);
        setLocationRelativeTo(null);

        initStyling();
        initLayout();
        loadRoutes();
        wireEvents();
    }

    private void initStyling() {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception ignored) { }

        lblFareDisplay.setFont(new Font("SansSerif", Font.BOLD, 16));
        lblFareDisplay.setForeground(new Color(0, 112, 74));

        txtTicketPreview.setEditable(false);
        txtTicketPreview.setFont(new Font("Monospaced", Font.PLAIN, 12));
        txtTicketPreview.setBackground(new Color(250, 252, 251));
        btnPrintTicket.setEnabled(false);
    }

    private void initLayout() {
        JPanel root = new JPanel(new BorderLayout(14, 14));
        root.setBorder(new EmptyBorder(14, 14, 14, 14));
        root.setBackground(new Color(243, 246, 249));

        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(new Color(17, 45, 78));
        header.setBorder(new EmptyBorder(12, 16, 12, 16));
        JLabel title = new JLabel("ONLINE TICKETING SYSTEM");
        title.setForeground(Color.WHITE);
        title.setFont(new Font("SansSerif", Font.BOLD, 20));
        JLabel subtitle = new JLabel("Book direct from Nyabugogo • Pay via MoMo or Visa • Instant Ticket");
        subtitle.setForeground(new Color(200, 220, 240));
        header.add(title, BorderLayout.NORTH);
        header.add(subtitle, BorderLayout.SOUTH);
        root.add(header, BorderLayout.NORTH);

        JPanel formCard = new JPanel(new GridBagLayout());
        formCard.setBackground(Color.WHITE);
        formCard.setBorder(BorderFactory.createTitledBorder("Passenger, Route & Payment Details"));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 8, 6, 8);
        gbc.anchor = GridBagConstraints.WEST;
        gbc.fill = GridBagConstraints.HORIZONTAL;

        int row = 0;
        addField(formCard, gbc, row++, "Full Name:", txtFullName);
        addField(formCard, gbc, row++, "Telephone Number:", txtPhone);
        addField(formCard, gbc, row++, "Email Address:", txtEmail);
        addField(formCard, gbc, row++, "Exact Location:", txtLocation);
        addField(formCard, gbc, row++, "Destination Route:", cmbRoute);
        addField(formCard, gbc, row++, "Travel Date (YYYY-MM-DD):", txtTravelDate);
        addField(formCard, gbc, row++, "Seat Number:", cmbSeat);

        gbc.gridx = 0; gbc.gridy = row;
        formCard.add(new JLabel("Ticket Fare:"), gbc);
        gbc.gridx = 1;
        formCard.add(lblFareDisplay, gbc);
        row++;

        ButtonGroup payGroup = new ButtonGroup();
        payGroup.add(rdoMomo);
        payGroup.add(rdoVisa);

        JPanel payTypePanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        payTypePanel.setBackground(Color.WHITE);
        payTypePanel.add(rdoMomo);
        payTypePanel.add(rdoVisa);

        gbc.gridx = 0; gbc.gridy = row;
        formCard.add(new JLabel("Payment Method:"), gbc);
        gbc.gridx = 1;
        formCard.add(payTypePanel, gbc);
        row++;

        gbc.gridx = 0; gbc.gridy = row;
        formCard.add(lblPaymentInput, gbc);
        gbc.gridx = 1;
        formCard.add(txtPaymentInput, gbc);
        row++;

        JButton btnConfirmPay = new JButton("Confirm Payment & Issue Ticket");
        btnConfirmPay.setBackground(new Color(0, 128, 96));
        btnConfirmPay.setForeground(Color.WHITE);
        btnConfirmPay.setFont(new Font("SansSerif", Font.BOLD, 13));
        btnConfirmPay.setFocusPainted(false);

        gbc.gridx = 0; gbc.gridy = row; gbc.gridwidth = 2;
        formCard.add(btnConfirmPay, gbc);

        JPanel ticketCard = new JPanel(new BorderLayout(8, 8));
        ticketCard.setBackground(Color.WHITE);
        ticketCard.setBorder(BorderFactory.createTitledBorder("Instant Travel Ticket & Printout"));
        ticketCard.add(new JScrollPane(txtTicketPreview), BorderLayout.CENTER);
        ticketCard.add(btnPrintTicket, BorderLayout.SOUTH);

        JSplitPane split = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, formCard, ticketCard);
        split.setDividerLocation(490);
        root.add(split, BorderLayout.CENTER);

        setContentPane(root);

        btnConfirmPay.addActionListener(e -> handleConfirmAndPay());
        btnPrintTicket.addActionListener(e -> {
            try {
                txtTicketPreview.print();
            } catch (PrinterException ex) {
                JOptionPane.showMessageDialog(this, "Print failed: " + ex.getMessage());
            }
        });
    }

    private void addField(JPanel panel, GridBagConstraints gbc, int row, String label, JComponent comp) {
        gbc.gridwidth = 1;
        gbc.gridx = 0;
        gbc.gridy = row;
        panel.add(new JLabel(label), gbc);

        gbc.gridx = 1;
        panel.add(comp, gbc);
    }

    private void loadRoutes() {
        try {
            List<RouteOption> routes = dao.getNyabugogoRoutes();
            cmbRoute.removeAllItems();
            for (RouteOption r : routes) {
                cmbRoute.addItem(r);
            }
            updateFareLabel();
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(
                this,
                "Could not load routes from MySQL. Ensure XAMPP MySQL is running.\n" + ex.getMessage(),
                "Database Error",
                JOptionPane.ERROR_MESSAGE
            );
        }
    }

    private void wireEvents() {
        cmbRoute.addActionListener(e -> updateFareLabel());
        rdoMomo.addActionListener(e -> {
            lblPaymentInput.setText("MoMo Number (e.g. 078...):");
            txtPaymentInput.setText("");
        });
        rdoVisa.addActionListener(e -> {
            lblPaymentInput.setText("Visa Card Number (16 digits):");
            txtPaymentInput.setText("");
        });
    }

    private void updateFareLabel() {
        RouteOption selected = (RouteOption) cmbRoute.getSelectedItem();
        if (selected != null) {
            lblFareDisplay.setText(String.format("%,.0f RWF", selected.getFareRwf()));
        }
    }

    private void handleConfirmAndPay() {
        String name = txtFullName.getText().trim();
        String phone = txtPhone.getText().trim();
        String email = txtEmail.getText().trim();
        String location = txtLocation.getText().trim();
        String payDetail = txtPaymentInput.getText().trim();
        RouteOption route = (RouteOption) cmbRoute.getSelectedItem();

        if (name.isEmpty() || phone.isEmpty() || email.isEmpty() || location.isEmpty() || route == null) {
            JOptionPane.showMessageDialog(this, "Please fill in all passenger and route fields.");
            return;
        }

        String method = rdoMomo.isSelected() ? "MOMO" : "VISA";
        if ("MOMO".equals(method) && phone.length() < 9 && payDetail.length() < 9) {
            JOptionPane.showMessageDialog(this, "Enter a valid MoMo phone number.");
            return;
        }
        if ("VISA".equals(method) && payDetail.replaceAll("\\s+", "").length() < 12) {
            JOptionPane.showMessageDialog(this, "Enter a valid Visa card number.");
            return;
        }

        LocalDate date;
        try {
            date = LocalDate.parse(txtTravelDate.getText().trim());
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Date must be in YYYY-MM-DD format.");
            return;
        }

        String effectiveDetail = payDetail.isEmpty() ? phone : payDetail;

        try {
            String receipt = dao.bookAndPayTicket(
                name, phone, email, location, route, date,
                (String) cmbSeat.getSelectedItem(), method, effectiveDetail
            );
            txtTicketPreview.setText(receipt);
            btnPrintTicket.setEnabled(true);
            JOptionPane.showMessageDialog(
                this,
                "Payment confirmed! Your ticket is ready to print or save.",
                "Ticket Issued",
                JOptionPane.INFORMATION_MESSAGE
            );
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(
                this,
                "Booking failed: " + ex.getMessage(),
                "Transaction Error",
                JOptionPane.ERROR_MESSAGE
            );
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new OnlineTicketingFrame().setVisible(true));
    }
}