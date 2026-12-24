/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package view;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;


public class Reportform extends JPanel {
    private final JComboBox<String> cmbProblemType;
    private final JTextField txtLocation;
    private final JTextArea txtDescription;
    private final JButton btnSubmit;
    private final JButton btnClear;

    public Reportform() {
        setLayout(new BorderLayout(20, 20));
        setBackground(new Color(245, 248, 252));
        setBorder(new EmptyBorder(30, 35, 30, 35));

        // Header
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setOpaque(false);
        JLabel title = new JLabel("Report a Community Water Problem");
        title.setFont(new Font("Segoe UI", Font.BOLD, 24));
        title.setForeground(new Color(15, 23, 42));

        JLabel sub = new JLabel("Provide accurate location details so water service teams can locate and resolve the issue quickly.");
        sub.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        sub.setForeground(new Color(100, 116, 139));

        headerPanel.add(title, BorderLayout.NORTH);
        headerPanel.add(sub, BorderLayout.SOUTH);
        add(headerPanel, BorderLayout.NORTH);

        // Form Card
        JPanel formCard = new JPanel(new GridBagLayout());
        formCard.setBackground(Color.WHITE);
        formCard.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(226, 232, 240)),
                new EmptyBorder(25, 30, 25, 30)
        ));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.anchor = GridBagConstraints.NORTHWEST;

        // Problem Type
        gbc.gridx = 0; gbc.gridy = 0; gbc.weightx = 0.25;
        formCard.add(createFieldLabel("Type of Problem *"), gbc);

        gbc.gridx = 1; gbc.weightx = 0.75;
        cmbProblemType = new JComboBox<>(new String[]{
                "Water Shortage",
                "Leaking Pipe",
                "Broken Pipe",
                "Low Water Pressure",
                "Water Contamination"
        });
        cmbProblemType.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        formCard.add(cmbProblemType, gbc);

        // Location
        gbc.gridx = 0; gbc.gridy = 1; gbc.weightx = 0.25;
        formCard.add(createFieldLabel("Location / Sector / Street *"), gbc);

        gbc.gridx = 1; gbc.weightx = 0.75;
        txtLocation = new JTextField();
        txtLocation.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        txtLocation.setToolTipText("e.g., Gasabo - Remera, near Giporoso market");
        formCard.add(txtLocation, gbc);

        // Description
        gbc.gridx = 0; gbc.gridy = 2; gbc.weightx = 0.25;
        formCard.add(createFieldLabel("Short Description *"), gbc);

        gbc.gridx = 1; gbc.weightx = 0.75; gbc.weighty = 1.0;
        gbc.fill = GridBagConstraints.BOTH;
        txtDescription = new JTextArea(5, 30);
        txtDescription.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        txtDescription.setLineWrap(true);
        txtDescription.setWrapStyleWord(true);
        JScrollPane scrollPane = new JScrollPane(txtDescription);
        formCard.add(scrollPane, gbc);

        // Action Buttons
        gbc.gridx = 1; gbc.gridy = 3; gbc.weighty = 0;
        gbc.fill = GridBagConstraints.NONE;
        gbc.anchor = GridBagConstraints.EAST;

        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        btnPanel.setOpaque(false);

        btnClear = new JButton("Clear Form");
        btnClear.setFont(new Font("Segoe UI", Font.PLAIN, 14));

        btnSubmit = new JButton("Submit Water Report");
        btnSubmit.setFont(new Font("Segoe UI", Font.BOLD, 14));
        btnSubmit.setBackground(new Color(14, 116, 144));
        btnSubmit.setForeground(Color.WHITE);
        btnSubmit.setFocusPainted(false);

        btnPanel.add(btnClear);
        btnPanel.add(btnSubmit);
        formCard.add(btnPanel, gbc);

        add(formCard, BorderLayout.CENTER);
    }

    private JLabel createFieldLabel(String text) {
        JLabel label = new JLabel(text);
        label.setFont(new Font("Segoe UI", Font.BOLD, 14));
        label.setForeground(new Color(51, 65, 85));
        return label;
    }

    public void clearForm() {
        cmbProblemType.setSelectedIndex(0);
        txtLocation.setText("");
        txtDescription.setText("");
    }

    public String getSelectedProblemType() { return (String) cmbProblemType.getSelectedItem(); }
    public String getLocationInput() { return txtLocation.getText(); }
    public String getDescriptionInput() { return txtDescription.getText(); }
    public JButton getBtnSubmit() { return btnSubmit; }
    public JButton getBtnClear() { return btnClear; }
}

