package bloodbankmanagementsystem.view;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;

public class MainFrame_1 extends JFrame {

    // DONOR COMPONENTS
    public JTextField donorName = new JTextField();
    public JComboBox<String> donorGender =
            new JComboBox<>(new String[]{"Male", "Female"});
    public JTextField donorAge = new JTextField();
    public JComboBox<String> donorBloodGroup =
            new JComboBox<>(new String[]{
                "A+", "A-", "B+", "B-", "AB+", "AB-", "O+", "O-"
            });
    public JTextField donorPhone = new JTextField();
    public JTextField donorAddress = new JTextField();
    public JTextField donorSearch = new JTextField(15);

    public JButton saveDonor = new JButton("Register Donor");
    public JButton deleteDonor = new JButton("Delete Selected");
    public JButton searchDonor = new JButton("Search");
    public JButton showAllDonors = new JButton("Show All");
    public JButton clearDonor = new JButton("Clear");

    public DefaultTableModel donorModel =
            new DefaultTableModel(
                new String[]{"ID", "Name", "Gender", "Age",
                    "Blood Group", "Phone", "Address"}, 0) {
                @Override
                public boolean isCellEditable(int row, int column) {
                    return false;
                }
            };

    public JTable donorTable = new JTable(donorModel);


    // BLOOD UNIT COMPONENTS
    public JTextField unitCode = new JTextField();
    public JComboBox<String> unitBloodGroup =
            new JComboBox<>(new String[]{
                "A+", "A-", "B+", "B-", "AB+", "AB-", "O+", "O-"
            });
    public JComboBox<String> component =
            new JComboBox<>(new String[]{
                "Whole Blood", "Red Cells", "Plasma", "Platelets"
            });
    public JTextField collectionDate = new JTextField();
    public JTextField expiryDate = new JTextField();

    public JButton saveUnit = new JButton("Add Blood Unit");
    public JButton deleteUnit = new JButton("Delete Selected");
    public JButton clearUnit = new JButton("Clear");

    public DefaultTableModel stockModel =
            new DefaultTableModel(
                new String[]{"ID", "Unit Code", "Blood Group",
                    "Component", "Collection Date", "Expiry Date",
                    "Status"}, 0) {
                @Override
                public boolean isCellEditable(int row, int column) {
                    return false;
                }
            };

    public JTable stockTable = new JTable(stockModel);


    // HOSPITAL REQUEST COMPONENTS
    public JTextField hospitalName = new JTextField();
    public JComboBox<String> requestBloodGroup =
            new JComboBox<>(new String[]{
                "A+", "A-", "B+", "B-", "AB+", "AB-", "O+", "O-"
            });
    public JTextField unitsNeeded = new JTextField();
    public JComboBox<String> urgency =
            new JComboBox<>(new String[]{
                "Normal", "Urgent", "Emergency"
            });
    public JTextField patientReference = new JTextField();

    public JButton saveRequest = new JButton("Submit Request");
    public JButton deleteRequest = new JButton("Delete Selected");
    public JButton clearRequest = new JButton("Clear");

    public DefaultTableModel requestModel =
            new DefaultTableModel(
                new String[]{"ID", "Hospital", "Blood Group",
                    "Units", "Urgency", "Patient Reference", "Status"}, 0) {
                @Override
                public boolean isCellEditable(int row, int column) {
                    return false;
                }
            };

    public JTable requestTable = new JTable(requestModel);


    // MAIN WINDOW
    public MainFrame_1() {

        setTitle("Blood Bank Management System");
        setSize(1150, 720);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        JLabel heading = new JLabel(
                "BLOOD BANK MANAGEMENT SYSTEM",
                SwingConstants.CENTER);

        heading.setFont(new Font("Arial", Font.BOLD, 25));
        heading.setForeground(new Color(160, 20, 35));
        heading.setBorder(BorderFactory.createEmptyBorder(18, 5, 18, 5));

        add(heading, BorderLayout.NORTH);

        JTabbedPane tabs = new JTabbedPane();

        tabs.addTab("Donor Management", donorPanel());
        tabs.addTab("Blood Stock", stockPanel());
        tabs.addTab("Hospital Requests", requestPanel());

        add(tabs, BorderLayout.CENTER);

        JLabel footer = new JLabel(
                "Blood Bank Management System | Java Swing | MVC",
                SwingConstants.CENTER);

        footer.setBorder(BorderFactory.createEmptyBorder(10, 5, 10, 5));
        add(footer, BorderLayout.SOUTH);
    }


    private JPanel donorPanel() {

        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JPanel form = new JPanel(new GridLayout(6, 2, 8, 8));
        form.setBorder(BorderFactory.createTitledBorder("DONOR REGISTRATION"));

        form.add(new JLabel("Full Name:"));
        form.add(donorName);

        form.add(new JLabel("Gender:"));
        form.add(donorGender);

        form.add(new JLabel("Age:"));
        form.add(donorAge);

        form.add(new JLabel("Blood Group:"));
        form.add(donorBloodGroup);

        form.add(new JLabel("Phone:"));
        form.add(donorPhone);

        form.add(new JLabel("Address:"));
        form.add(donorAddress);

        JPanel actions = new JPanel();
        actions.add(saveDonor);
        actions.add(clearDonor);

        JPanel top = new JPanel(new BorderLayout(5, 5));
        top.add(form, BorderLayout.CENTER);
        top.add(actions, BorderLayout.SOUTH);

        JPanel search = new JPanel(new FlowLayout(FlowLayout.LEFT));
        search.add(new JLabel("Search by name or blood group:"));
        search.add(donorSearch);
        search.add(searchDonor);
        search.add(showAllDonors);
        search.add(deleteDonor);

        JPanel center = new JPanel(new BorderLayout(5, 5));
        center.add(search, BorderLayout.NORTH);
        donorTable.setRowHeight(24);
        center.add(new JScrollPane(donorTable), BorderLayout.CENTER);

        panel.add(top, BorderLayout.NORTH);
        panel.add(center, BorderLayout.CENTER);

        return panel;
    }


    private JPanel stockPanel() {

        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JPanel form = new JPanel(new GridLayout(5, 2, 8, 8));
        form.setBorder(BorderFactory.createTitledBorder("BLOOD UNIT REGISTRATION"));

        form.add(new JLabel("Unit Code:"));
        form.add(unitCode);

        form.add(new JLabel("Blood Group:"));
        form.add(unitBloodGroup);

        form.add(new JLabel("Component:"));
        form.add(component);

        form.add(new JLabel("Collection Date (YYYY-MM-DD):"));
        form.add(collectionDate);

        form.add(new JLabel("Expiry Date (YYYY-MM-DD):"));
        form.add(expiryDate);

        JPanel actions = new JPanel();
        actions.add(saveUnit);
        actions.add(clearUnit);
        actions.add(deleteUnit);

        panel.add(form, BorderLayout.NORTH);
        panel.add(actions, BorderLayout.CENTER);

        stockTable.setRowHeight(24);
        panel.add(new JScrollPane(stockTable), BorderLayout.SOUTH);

        return panel;
    }


    private JPanel requestPanel() {

        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JPanel form = new JPanel(new GridLayout(5, 2, 8, 8));
        form.setBorder(BorderFactory.createTitledBorder("HOSPITAL BLOOD REQUEST"));

        form.add(new JLabel("Hospital Name:"));
        form.add(hospitalName);

        form.add(new JLabel("Blood Group:"));
        form.add(requestBloodGroup);

        form.add(new JLabel("Units Needed:"));
        form.add(unitsNeeded);

        form.add(new JLabel("Urgency:"));
        form.add(urgency);

        form.add(new JLabel("Patient Reference:"));
        form.add(patientReference);

        JPanel actions = new JPanel();
        actions.add(saveRequest);
        actions.add(clearRequest);
        actions.add(deleteRequest);

        panel.add(form, BorderLayout.NORTH);
        panel.add(actions, BorderLayout.CENTER);

        requestTable.setRowHeight(24);
        panel.add(new JScrollPane(requestTable), BorderLayout.SOUTH);

        return panel;
    }
}

