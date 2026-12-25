
package com.gym.management.view;

import com.gym.management.model.Member;
import com.gym.management.model.Payment;
import com.gym.management.model.memebership;

import com.gym.management.controller.MemberController;
import com.gym.management.controller.PaymentController;
import com.gym.management.controller.memebershipController;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.ArrayList;

public class GymManagementGUI extends JFrame {

    private ArrayList<Member> members = new ArrayList<>();
    private ArrayList<Payment> payments = new ArrayList<>();

    private MemberController memberController =
            new MemberController(members);

    private PaymentController paymentController =
            new PaymentController(members, payments);

    private memebershipController membershipController =
            new memebershipController();

    private DefaultTableModel memberTableModel;
    private DefaultTableModel paymentTableModel;
    private DefaultTableModel membershipTableModel;

    private JTable memberTable;
    private JTable paymentTable;
    private JTable membershipTable;

    private JTextField idField;
    private JTextField nameField;
    private JTextField phoneField;
    private JTextField emailField;
    private JComboBox<String> membershipBox;

    private JTextField paymentMemberId;
    private JTextField paymentAmount;
    private JComboBox<String> paymentMethod;

    public GymManagementGUI() {

        setTitle("Gym Management System");
        setSize(1000, 650);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        JTabbedPane tabs = new JTabbedPane();

        tabs.addTab("Dashboard", createDashboard());
        tabs.addTab("Register Member", createMemberForm());
        tabs.addTab("Members", createMembersPanel());
        tabs.addTab("Membership Plans", createMembershipPanel());
        tabs.addTab("Payments", createPaymentsPanel());

        add(tabs);

        refreshAllTables();
    }

    private JPanel createDashboard() {

        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(new Color(235, 240, 245));

        JLabel title = new JLabel(
                "GYM MANAGEMENT SYSTEM",
                SwingConstants.CENTER);

        title.setFont(new Font("Arial", Font.BOLD, 30));

        JLabel welcome = new JLabel(
                "<html><center>Welcome to your Gym Management System"
                + "<br><br>Manage members, memberships and payments here.</center></html>",
                SwingConstants.CENTER);

        welcome.setFont(new Font("Arial", Font.PLAIN, 20));

        panel.add(title, BorderLayout.NORTH);
        panel.add(welcome, BorderLayout.CENTER);

        return panel;
    }

    private JPanel createMemberForm() {

        JPanel panel = new JPanel(new GridLayout(7, 2, 10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(40, 100, 40, 100));

        idField = new JTextField();
        nameField = new JTextField();
        phoneField = new JTextField();
        emailField = new JTextField();

        membershipBox = new JComboBox<>();

        for (memebership m : membershipController.getAllMemberships()) {
            membershipBox.addItem(
                    m.getMembershipId() + " - "
                    + m.getMembershipName());
        }

        JButton registerButton = new JButton("Register Member");
        JButton clearButton = new JButton("Clear");

        panel.add(new JLabel("Member ID:"));
        panel.add(idField);

        panel.add(new JLabel("Full Name:"));
        panel.add(nameField);

        panel.add(new JLabel("Phone Number:"));
        panel.add(phoneField);

        panel.add(new JLabel("Email:"));
        panel.add(emailField);

        panel.add(new JLabel("Membership Plan:"));
        panel.add(membershipBox);

        panel.add(registerButton);
        panel.add(clearButton);

        registerButton.addActionListener(e -> registerMember());
        clearButton.addActionListener(e -> clearMemberForm());

        return panel;
    }

    private void registerMember() {

        try {
            int id = Integer.parseInt(idField.getText());

            String name = nameField.getText();
            String phone = phoneField.getText();
            String email = emailField.getText();

            if (name.isBlank() || phone.isBlank() || email.isBlank()) {
                JOptionPane.showMessageDialog(this,
                        "Please fill in all member details.");
                return;
            }

            String selected = (String) membershipBox.getSelectedItem();
            int membershipId = Integer.parseInt(
                    selected.split(" - ")[0]);

            memebership plan =
                    membershipController.searchMembership(membershipId);

            Member member = new Member(
                    id, name, phone, email,
                    plan.getMembershipName());

            if (memberController.registerMember(member)) {
                JOptionPane.showMessageDialog(this,
                        "Member registered successfully!");
                clearMemberForm();
                refreshAllTables();
            } else {
                JOptionPane.showMessageDialog(this,
                        "Member ID already exists!");
            }

        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this,
                    "Please enter a valid Member ID.");
        }
    }

    private void clearMemberForm() {
        idField.setText("");
        nameField.setText("");
        phoneField.setText("");
        emailField.setText("");
        membershipBox.setSelectedIndex(0);
    }

    private JPanel createMembersPanel() {

        JPanel panel = new JPanel(new BorderLayout());

        memberTableModel = new DefaultTableModel(
                new String[]{"ID", "Full Name", "Phone", "Email", "Membership"}, 0);

        memberTable = new JTable(memberTableModel);

        JPanel buttons = new JPanel();

        JButton updateButton = new JButton("Update Selected");
        JButton deleteButton = new JButton("Delete Selected");
        JButton refreshButton = new JButton("Refresh");

        buttons.add(updateButton);
        buttons.add(deleteButton);
        buttons.add(refreshButton);

        updateButton.addActionListener(e -> updateSelectedMember());
        deleteButton.addActionListener(e -> deleteSelectedMember());
        refreshButton.addActionListener(e -> refreshMemberTable());

        panel.add(new JScrollPane(memberTable), BorderLayout.CENTER);
        panel.add(buttons, BorderLayout.SOUTH);

        return panel;
    }

    private void updateSelectedMember() {

        int row = memberTable.getSelectedRow();

        if (row == -1) {
            JOptionPane.showMessageDialog(this,
                    "Please select a member first.");
            return;
        }

        int id = (int) memberTableModel.getValueAt(row, 0);

        Member member = memberController.searchMember(id);

        JTextField name = new JTextField(member.getFullName());
        JTextField phone = new JTextField(member.getPhoneNumber());
        JTextField email = new JTextField(member.getEmail());

        JComboBox<String> planBox = new JComboBox<>();

        for (memebership m : membershipController.getAllMemberships()) {
            planBox.addItem(m.getMembershipName());
        }

        planBox.setSelectedItem(member.getMembershipType());

        Object[] fields = {
            "Full Name:", name,
            "Phone Number:", phone,
            "Email:", email,
            "Membership:", planBox
        };

        int result = JOptionPane.showConfirmDialog(
                this, fields, "Update Member",
                JOptionPane.OK_CANCEL_OPTION);

        if (result == JOptionPane.OK_OPTION) {

            boolean updated = memberController.updateMember(
                    id,
                    name.getText(),
                    phone.getText(),
                    email.getText(),
                    (String) planBox.getSelectedItem());

            if (updated) {
                JOptionPane.showMessageDialog(this,
                        "Member updated successfully!");
                refreshAllTables();
            }
        }
    }

    private void deleteSelectedMember() {

        int row = memberTable.getSelectedRow();

        if (row == -1) {
            JOptionPane.showMessageDialog(this,
                    "Please select a member first.");
            return;
        }

        int id = (int) memberTableModel.getValueAt(row, 0);

        int confirm = JOptionPane.showConfirmDialog(
                this,
                "Are you sure you want to delete this member?",
                "Confirm Delete",
                JOptionPane.YES_NO_OPTION);

        if (confirm == JOptionPane.YES_OPTION) {

            if (memberController.deleteMember(id)) {
                JOptionPane.showMessageDialog(this,
                        "Member deleted successfully!");
                refreshAllTables();
            }
        }
    }

    private JPanel createMembershipPanel() {

        JPanel panel = new JPanel(new BorderLayout());

        membershipTableModel = new DefaultTableModel(
                new String[]{"ID", "Plan Name", "Duration (Days)", "Fee (RWF)"}, 0);

        membershipTable = new JTable(membershipTableModel);

        panel.add(new JScrollPane(membershipTable), BorderLayout.CENTER);

        return panel;
    }

    private JPanel createPaymentsPanel() {

        JPanel panel = new JPanel(new BorderLayout(10, 10));

        JPanel form = new JPanel(new GridLayout(4, 2, 10, 10));

        paymentMemberId = new JTextField();
        paymentAmount = new JTextField();

        paymentMethod = new JComboBox<>(
                new String[]{"Cash", "Mobile Money", "Bank Transfer"});

        JButton recordButton = new JButton("Record Payment");

        form.add(new JLabel("Member ID:"));
        form.add(paymentMemberId);

        form.add(new JLabel("Amount (RWF):"));
        form.add(paymentAmount);

        form.add(new JLabel("Payment Method:"));
        form.add(paymentMethod);

        form.add(new JLabel(""));
        form.add(recordButton);

        paymentTableModel = new DefaultTableModel(
                new String[]{"Member ID", "Amount", "Method", "Date"}, 0);

        paymentTable = new JTable(paymentTableModel);

        recordButton.addActionListener(e -> recordPayment());

        panel.add(form, BorderLayout.NORTH);
        panel.add(new JScrollPane(paymentTable), BorderLayout.CENTER);

        return panel;
    }

    private void recordPayment() {

        try {
            int id = Integer.parseInt(paymentMemberId.getText());
            double amount = Double.parseDouble(paymentAmount.getText());

            String method = (String) paymentMethod.getSelectedItem();

            if (paymentController.recordPayment(id, amount, method)) {

                JOptionPane.showMessageDialog(this,
                        "Payment recorded successfully!");

                paymentMemberId.setText("");
                paymentAmount.setText("");

                refreshPaymentTable();

            } else {
                JOptionPane.showMessageDialog(this,
                        "Invalid Member ID or payment amount!");
            }

        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this,
                    "Please enter valid payment details.");
        }
    }

    private void refreshAllTables() {
        refreshMemberTable();
        refreshMembershipTable();
        refreshPaymentTable();
    }

    private void refreshMemberTable() {

        if (memberTableModel == null) return;

        memberTableModel.setRowCount(0);

        for (Member m : memberController.getAllMembers()) {
            memberTableModel.addRow(new Object[]{
                m.getMemberId(),
                m.getFullName(),
                m.getPhoneNumber(),
                m.getEmail(),
                m.getMembershipType()
            });
        }
    }

    private void refreshMembershipTable() {

        if (membershipTableModel == null) return;

        membershipTableModel.setRowCount(0);

        for (memebership m : membershipController.getAllMemberships()) {
            membershipTableModel.addRow(new Object[]{
                m.getMembershipId(),
                m.getMembershipName(),
                m.getDurationDays(),
                m.getFee()
            });
        }
    }

    private void refreshPaymentTable() {

        if (paymentTableModel == null) return;

        paymentTableModel.setRowCount(0);

        for (Payment p : paymentController.getPayments()) {
            paymentTableModel.addRow(new Object[]{
                p.getMemberId(),
                p.getAmount(),
                p.getPaymentMethod(),
                p.getPaymentDate()
            });
        }
    }

    public static void main(String[] args) {

        SwingUtilities.invokeLater(() -> {
            new GymManagementGUI().setVisible(true);
        });
    }
}
