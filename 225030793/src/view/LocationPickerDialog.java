/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package view;

/**
 *
 * @author Gueest
 */
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.Frame;
import java.util.List;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.border.EmptyBorder;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
public class LocationPickerDialog extends JDialog {
    private static final List<String> PRESET_LOCATIONS = List.of(
            "Nyamata (Bugesera)",
            "Gikondo",
            "Nyabugogo",
            "Kicukiro Centre",
            "Remera",
            "Kimironko",
            "CBD / Town",
            "Kacyiru",
            "Nyanza (Kicukiro)",
            "Kanombe / Airport"
    );

    private String selectedLocation;
    private final JTextField searchField = new JTextField();
    private final JList<String> list = new JList<>(PRESET_LOCATIONS.toArray(new String[0]));

    public LocationPickerDialog(Frame owner, String title, String currentValue) {
        super(owner, title, true);
        setSize(360, 320);
        setLocationRelativeTo(owner);

        JPanel root = new JPanel(new BorderLayout(8, 8));
        root.setBorder(new EmptyBorder(12, 12, 12, 12));

        JPanel top = new JPanel(new BorderLayout(0, 4));
        top.add(new JLabel("Search or type a stop / landmark:"), BorderLayout.NORTH);
        if (currentValue != null) {
            searchField.setText(currentValue);
        }
        top.add(searchField, BorderLayout.CENTER);

        list.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        root.add(top, BorderLayout.NORTH);
        root.add(new JScrollPane(list), BorderLayout.CENTER);

        JButton useBtn = new JButton("Use Location");
        JButton cancelBtn = new JButton("Cancel");
        JPanel bottom = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        bottom.add(cancelBtn);
        bottom.add(useBtn);
        root.add(bottom, BorderLayout.SOUTH);

        searchField.getDocument().addDocumentListener(new DocumentListener() {
            @Override public void insertUpdate(DocumentEvent e) { filter(); }
            @Override public void removeUpdate(DocumentEvent e) { filter(); }
            @Override public void changedUpdate(DocumentEvent e) { filter(); }
        });

        list.addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && list.getSelectedValue() != null) {
                searchField.setText(list.getSelectedValue());
            }
        });

        useBtn.addActionListener(e -> {
            String typed = searchField.getText().trim();
            selectedLocation = typed.isEmpty() ? list.getSelectedValue() : typed;
            dispose();
        });
        cancelBtn.addActionListener(e -> dispose());

        setContentPane(root);
    }

    private void filter() {
        String q = searchField.getText().trim().toLowerCase();
        List<String> matches = PRESET_LOCATIONS.stream()
                .filter(loc -> loc.toLowerCase().contains(q))
                .toList();
        list.setListData(matches.toArray(new String[0]));
    }

    public String getSelectedLocation() {
        return selectedLocation;
    }
}
