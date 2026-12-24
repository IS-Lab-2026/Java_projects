package pharmacy;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.GridLayout;
import java.util.function.Supplier;
import javax.swing.*;
import javax.swing.border.EmptyBorder;

/** The menu shown after login. An Admin sees every option, a Worker only sees Record Sales. */
public class MainMenu extends JFrame {
    private final JPanel menu = new JPanel(new GridLayout(0, 1, 0, 10));

    public MainMenu() {
        setTitle("Pharmacy Management System - " + Session.roleLabel());
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        if (!Session.guard(this, false)) return;

        JLabel heading = Theme.title("Welcome, " + Session.username(), 19);
        heading.setHorizontalAlignment(SwingConstants.CENTER);
        JLabel role = new JLabel(Session.roleLabel() + " menu", SwingConstants.CENTER);
        role.setForeground(Theme.TITLE);

        menu.setBackground(Theme.GREEN_PANEL);
        menu.setBorder(new EmptyBorder(20, 70, 24, 70));
        menu.add(heading);
        menu.add(role);

        if (Session.isAdmin()) {
            addOption("Add Medicine in Stock", AddMedicine::new);
            addOption("Update Medicine", UpdateMedicine::new);
            addOption("View Medicines in Stock", ViewStock::new);
            addOption("View Total Sales", TotalSales::new);
            addOption("Record Sales", RecordSales::new);
            addOption("Delete Medicine", DeleteMedicine::new);
        } else {
            addOption("Record Sales", RecordSales::new);
        }

        JButton logout = Theme.danger("Logout");
        logout.setPreferredSize(new Dimension(240, 40));
        logout.addActionListener(e -> Session.logoutFrom(this, null));
        menu.add(logout);

        JPanel page = Theme.content(this);
        page.add(Theme.title("Pharmacy Management System", 24), BorderLayout.NORTH);
        page.add(menu, BorderLayout.CENTER);

        pack();
        setLocationRelativeTo(null);
    }

    private void addOption(String text, Supplier<JFrame> screen) {
        JButton button = Theme.primary(text);
        button.setPreferredSize(new Dimension(240, 42));
        button.addActionListener(e -> {
            screen.get().setVisible(true);
            dispose();
        });
        menu.add(button);
    }
}
