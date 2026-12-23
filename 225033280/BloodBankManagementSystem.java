
package bloodbankmanagementsystem.view;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;

public class MainFrame_1 extends JFrame {

    // ================= DONOR FORM =================

    public JTextField donorNameField = new JTextField();

    public JComboBox<String> donorGenderBox =
            new JComboBox<>(new String[]{"Male", "Female", "Other"});

    public JTextField donorAgeField = new JTextField();

    public JComboBox<String> donorBloodGroupBox =
            new JComboBox<>(new String[]{
                "A+", "A-", "B+", "B-", "AB+", "AB-", "O+", "O-"
            });

    public JTextField donorPhoneField = new JTextField();
    public JTextField donorAddressField = new JTextField();

    public JButton registerDonorButton = new JButton("Register Donor");
    public JButton deleteDonorButton = new JButton("Delete Donor");
    public JButton searchDonorButton = new JButton("Search");
    public JButton showAllDonorsButton = new JButton("Show All");
    public JButton clearDonorButton = new JButton("Clear");

    public JTextField donorSearchField = new JTextField();

    public JTable donorTable = new JTable();


    // ================= BLOOD STOCK FORM =================

    public JTextField unitCodeField = new JTextField();

    public JComboBox<String> stockBloodGroupBox =
            new JComboBox<>(new String[]{
                "A+", "A-", "B+", "B-", "AB+", "AB-", "O+", "O-"
            });

    public JComboBox<String> componentBox =
            new JComboBox<>(new String[]{
                "Whole Blood",
                "Red Blood Cells",
                "Platelets",
                "Plasma"
            });

    public JTextField collectionDateField = new JTextField();
    public JTextField expiryDateField = new JTextField();

    public JButton addStockButton = new JButton("Add Blood Unit");
    public JButton deleteStockButton = new JButton("Delete Blood Unit");
    public JButton clearStockButton = new JButton("Clear");

    public JTable stockTable = new JTable();


    // ================= HOSPITAL REQUEST FORM =================

    public JTextField hospitalNameField = new JTextField();

    public JComboBox<String> requestBloodGroupBox =
            new JComboBox<>(new String[]{
                "A+", "A-", "B+", "B-", "AB+", "AB-", "O+", "O-"
            });

    public JTextField unitsNeededField = new JTextField();

    public JComboBox<String> urgencyBox =
            new JComboBox<>(new String[]{
                "Normal", "Urgent", "Emergency"
            });

    public JTextField patientReferenceField = new JTextField();

    public JButton submitRequestButton = new JButton("Submit Request");
    public JButton deleteRequestButton = new JButton("Delete Request");
    public JButton clearRequestButton = new JButton("Clear");

    public JTable requestTable = new JTable();


    // ================= MAIN WINDOW =================

    public MainFrame() {

        setTitle("Blood Bank Management System");

        setSize(1000, 650);

        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        setLocationRelativeTo(null);

        JTabbedPane tabs = new JTabbedPane();

        tabs.addTab("Donor Management", donorPanel());
        tabs.addTab("Blood Stock", stockPanel());
        tabs.addTab("Hospital Requests", requestPanel());

        add(tabs);
    }


    // ================= DONOR PANEL =================

    private JPanel donorPanel() {

        JPanel panel = new JPanel(new BorderLayout(10, 10));

        JPanel form = new JPanel(new GridLayout(6, 2, 5, 5));

        form.add(new JLabel("Full Name:"));
        form.add(donorNameField);

        form.add(new JLabel("Gender:"));
        form.add(donorGenderBox);

        form.add(new JLabel("Age:"));
        form.add(donorAgeField);

        form.add(new JLabel("Blood Group:"));
        form.add(donorBloodGroupBox);

        form.add(new JLabel("Phone:"));
        form.add(donorPhoneField);

        form.add(new JLabel("Address:"));
        form.add(donorAddressField);

        JPanel actions = new JPanel();

        actions.add(registerDonorButton);
        actions.add(deleteDonorButton);
        actions.add(clearDonorButton);

        JPanel searchPanel = new JPanel(new BorderLayout(5, 5));

        searchPanel.add(donorSearchField, BorderLayout.CENTER);
        searchPanel.add(searchDonorButton, BorderLayout.EAST);
        searchPanel.add(showAllDonorsButton, BorderLayout.WEST);

        JPanel top = new JPanel(new BorderLayout(5, 5));

        top.add(searchPanel, BorderLayout.NORTH);
        top.add(form, BorderLayout.CENTER);
        top.add(actions, BorderLayout.SOUTH);

        panel.add(top, BorderLayout.NORTH);

        donorTable.setRowHeight(24);

        panel.add(new JScrollPane(donorTable), BorderLayout.CENTER);

        return panel;
    }


    // ================= BLOOD STOCK PANEL =================

    private JPanel stockPanel() {

        JPanel panel = new JPanel(new BorderLayout(10, 10));

        JPanel form = new JPanel(new GridLayout(5, 2, 5, 5));

        form.add(new JLabel("Unit Code:"));
        form.add(unitCodeField);

        form.add(new JLabel("Blood Group:"));
        form.add(stockBloodGroupBox);

        form.add(new JLabel("Component:"));
        form.add(componentBox);

        form.add(new JLabel("Collection Date (YYYY-MM-DD):"));
        form.add(collectionDateField);

        form.add(new JLabel("Expiry Date (YYYY-MM-DD):"));
        form.add(expiryDateField);

        JPanel actions = new JPanel();

        actions.add(addStockButton);
        actions.add(deleteStockButton);
        actions.add(clearStockButton);

        // Corrected stock layout
        JPanel top = new JPanel(new BorderLayout());

        top.add(form, BorderLayout.CENTER);
        top.add(actions, BorderLayout.SOUTH);

        panel.add(top, BorderLayout.NORTH);

        stockTable.setRowHeight(24);

        panel.add(new JScrollPane(stockTable), BorderLayout.CENTER);

        return panel;
    }


    // ================= HOSPITAL REQUEST PANEL =================

    private JPanel requestPanel() {

        JPanel panel = new JPanel(new BorderLayout(10, 10));

        JPanel form = new JPanel(new GridLayout(5, 2, 5, 5));

        form.add(new JLabel("Hospital Name:"));
        form.add(hospitalNameField);

        form.add(new JLabel("Blood Group:"));
        form.add(requestBloodGroupBox);

        form.add(new JLabel("Units Needed:"));
        form.add(unitsNeededField);

        form.add(new JLabel("Urgency:"));
        form.add(urgencyBox);

        form.add(new JLabel("Patient Reference:"));
        form.add(patientReferenceField);

        JPanel actions = new JPanel();

        actions.add(submitRequestButton);
        actions.add(deleteRequestButton);
        actions.add(clearRequestButton);

        // Corrected request layout
        JPanel top = new JPanel(new BorderLayout());

        top.add(form, BorderLayout.CENTER);
        top.add(actions, BorderLayout.SOUTH);

        panel.add(top, BorderLayout.NORTH);

        requestTable.setRowHeight(24);

        panel.add(new JScrollPane(requestTable), BorderLayout.CENTER);

        return panel;
    }
}


