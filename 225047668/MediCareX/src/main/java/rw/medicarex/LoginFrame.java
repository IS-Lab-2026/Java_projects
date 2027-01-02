package rw.medicarex;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

/** Branded demonstration sign-in. Replace demo credentials with database-backed auth before deployment. */
public class LoginFrame extends JFrame {
    private static final Color NAVY = new Color(18, 43, 58);
    private static final Color TEAL = new Color(18, 125, 119);
    private static final Color BG = new Color(242, 247, 249);

    public LoginFrame() {
        setTitle("MediCareX | Secure workspace sign in");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(980, 650);
        setMinimumSize(new Dimension(820, 560));
        setLocationRelativeTo(null);
        getContentPane().setBackground(BG);
        setLayout(new GridBagLayout());

        JPanel shell = new JPanel(new GridLayout(1, 2));
        shell.setPreferredSize(new Dimension(850, 510));
        shell.setBackground(Color.WHITE);

        JPanel brand = new JPanel();
        brand.setBackground(NAVY);
        brand.setBorder(new EmptyBorder(48, 42, 42, 42));
        brand.setLayout(new BoxLayout(brand, BoxLayout.Y_AXIS));
        JLabel logo = new JLabel("✚  MediCareX");
        logo.setFont(new Font("SansSerif", Font.BOLD, 30));
        logo.setForeground(Color.WHITE);
        brand.add(logo);
        JLabel eyebrow = new JLabel("MEDICATION CARE PLATFORM");
        eyebrow.setFont(new Font("SansSerif", Font.BOLD, 10));
        eyebrow.setForeground(new Color(153, 195, 197));
        eyebrow.setBorder(new EmptyBorder(10, 3, 48, 0));
        brand.add(eyebrow);
        JLabel headline = new JLabel("<html>Better organised care.<br>More confident<br>daily routines.</html>");
        headline.setFont(new Font("SansSerif", Font.BOLD, 27));
        headline.setForeground(Color.WHITE);
        brand.add(headline);
        JLabel supporting = new JLabel("<html><br>Manage medication schedules, dose activity<br>and refill awareness from one workspace.</html>");
        supporting.setFont(new Font("SansSerif", Font.PLAIN, 14));
        supporting.setForeground(new Color(203, 218, 222));
        brand.add(supporting);
        brand.add(Box.createVerticalGlue());
        JLabel footer = new JLabel("PATIENT SAFETY • CLARITY • CONSISTENCY");
        footer.setFont(new Font("SansSerif", Font.BOLD, 9));
        footer.setForeground(new Color(153, 195, 197));
        brand.add(footer);

        JPanel form = new JPanel();
        form.setBackground(Color.WHITE);
        form.setBorder(new EmptyBorder(48, 48, 42, 48));
        form.setLayout(new BoxLayout(form, BoxLayout.Y_AXIS));
        JLabel welcome = new JLabel("Welcome back");
        welcome.setFont(new Font("SansSerif", Font.BOLD, 26));
        welcome.setForeground(NAVY);
        form.add(welcome);
        JLabel intro = new JLabel("Sign in to open your role-based workspace.");
        intro.setForeground(new Color(105, 121, 130));
        intro.setBorder(new EmptyBorder(8, 0, 28, 0));
        form.add(intro);

        JTextField username = new JTextField("admin");
        JPasswordField password = new JPasswordField("admin123");
        JComboBox<UserRole> role = new JComboBox<>(UserRole.values());
        role.setSelectedItem(UserRole.ADMIN);
        styleField(username); styleField(password); styleField(role);
        addLabeled(form, "USERNAME", username);
        addLabeled(form, "PASSWORD", password);
        addLabeled(form, "WORKSPACE ROLE", role);

        JButton signIn = new JButton("Sign in to MediCareX   →");
        signIn.setAlignmentX(Component.LEFT_ALIGNMENT);
        signIn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 46));
        signIn.setBackground(TEAL);
        signIn.setForeground(Color.BLACK);
        signIn.setFont(new Font("SansSerif", Font.BOLD, 13));
        signIn.setFocusPainted(false);
        signIn.setBorder(BorderFactory.createEmptyBorder(12, 14, 12, 14));
        signIn.addActionListener(e -> authenticate(username.getText().trim(), new String(password.getPassword()), (UserRole) role.getSelectedItem()));
        form.add(Box.createVerticalStrut(14));
        form.add(signIn);
        JLabel demo = new JLabel("Demo: admin/admin123 • clinician/clinic123 • caregiver/care123 • patient/patient123");
        demo.setFont(new Font("SansSerif", Font.PLAIN, 9));
        demo.setForeground(new Color(125, 139, 146));
        demo.setBorder(new EmptyBorder(18, 0, 0, 0));
        form.add(demo);
        shell.add(brand);
        shell.add(form);
        add(shell);
        getRootPane().setDefaultButton(signIn);
    }

    private void authenticate(String username, String password, UserRole role) {
        String expectedUser;
        String expectedPassword;
        switch (role) {
            case ADMIN: expectedUser = "admin"; expectedPassword = "admin123"; break;
            case CLINICIAN: expectedUser = "clinician"; expectedPassword = "clinic123"; break;
            case CAREGIVER: expectedUser = "caregiver"; expectedPassword = "care123"; break;
            default: expectedUser = "patient"; expectedPassword = "patient123";
        }
        if (expectedUser.equalsIgnoreCase(username) && expectedPassword.equals(password)) {
            dispose();
            new DashboardFrame(username, role).setVisible(true);
        } else {
            JOptionPane.showMessageDialog(this, "The username, password or selected role is incorrect.", "Sign-in failed", JOptionPane.WARNING_MESSAGE);
        }
    }

    private void addLabeled(JPanel panel, String label, JComponent field) {
        JLabel caption = new JLabel(label);
        caption.setFont(new Font("SansSerif", Font.BOLD, 10));
        caption.setForeground(new Color(83, 102, 111));
        caption.setAlignmentX(Component.LEFT_ALIGNMENT);
        panel.add(caption);
        panel.add(Box.createVerticalStrut(7));
        field.setAlignmentX(Component.LEFT_ALIGNMENT);
        field.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        panel.add(field);
        panel.add(Box.createVerticalStrut(17));
    }

    private void styleField(JComponent field) {
        field.setFont(new Font("SansSerif", Font.PLAIN, 13));
        field.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(218, 228, 232)),
                BorderFactory.createEmptyBorder(8, 10, 8, 10)));
        field.setBackground(new Color(250, 252, 253));
    }
}
