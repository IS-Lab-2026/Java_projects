/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package view;

/**
 *
 * @author Gueest
 */
import model.RoutePreset;
import javax.swing.*;
import java.awt.*;
public class AddRouteDialog extends JDialog {
    private final JTextField originField = new JTextField(15);
    private final JTextField destField = new JTextField(15);
    private final JTextField fareField = new JTextField(15);
    private RoutePreset createdRoute = null;

    public AddRouteDialog(JFrame parent) {
        super(parent, "Add New Route", true);
        setLayout(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 8, 6, 8);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        gbc.gridx = 0; gbc.gridy = 0; add(new JLabel("Origin:"), gbc);
        gbc.gridx = 1; add(originField, gbc);

        gbc.gridx = 0; gbc.gridy = 1; add(new JLabel("Destination:"), gbc);
        gbc.gridx = 1; add(destField, gbc);

        gbc.gridx = 0; gbc.gridy = 2; add(new JLabel("One-Way Fare (RWF):"), gbc);
        gbc.gridx = 1; add(fareField, gbc);

        JButton saveBtn = new JButton("Save Route");
        JButton cancelBtn = new JButton("Cancel");
        JPanel btnPanel = new JPanel();
        btnPanel.add(saveBtn);
        btnPanel.add(cancelBtn);

        gbc.gridx = 0; gbc.gridy = 3; gbc.gridwidth = 2;
        add(btnPanel, gbc);

        saveBtn.addActionListener(e -> onSave());
        cancelBtn.addActionListener(e -> dispose());

        pack();
        setLocationRelativeTo(parent);
    }

    private void onSave() {
        String origin = originField.getText().trim();
        String dest = destField.getText().trim();
        String fareText = fareField.getText().trim();

        if (origin.isEmpty() || dest.isEmpty() || fareText.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please fill in all fields.");
            return;
        }
        try {
            double fare = Double.parseDouble(fareText);
            if (fare <= 0) throw new NumberFormatException();
            createdRoute = new RoutePreset(origin, dest, fare,"Tap&Go");
            dispose();
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Enter a valid positive number for fare.");
        }
    }

    public RoutePreset getCreatedRoute() {
        return createdRoute;
    }
}
