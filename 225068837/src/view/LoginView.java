 package rw.imizi.view;

import java.awt.*;
import java.io.File;
import javax.swing.*;

public class LoginView extends JFrame {
    public final JTextField name = new JTextField(), email = new JTextField();
    public final JPasswordField password = new JPasswordField();
    public final JComboBox<String> role = new JComboBox<>(new String[]{"CUSTOMER", "VENDOR"});
    public final JButton signIn = new JButton("Sign in"), register = new JButton("Create account");

    private static final Color GREEN = new Color(27, 94, 32);

    public LoginView() {
        super("Imizi Fresh - Sign in");
        setLayout(new BorderLayout());

        // ===== TOP GREEN HEADER =====
        JPanel header = new JPanel(new FlowLayout(FlowLayout.LEFT, 16, 10));
        header.setBackground(GREEN);
        JLabel headerLogo = new JLabel(new ImageIcon(Theme.logo(44)));
        JLabel headerTitle = new JLabel("Imizi Fresh: fresh produce to your home");
        headerTitle.setForeground(Color.WHITE);
        headerTitle.setFont(new Font("SansSerif", Font.BOLD, 20));
        header.add(headerLogo);
        header.add(headerTitle);
        add(header, BorderLayout.NORTH);

        // ===== LEFT PANEL: Photo with logo above Welcome =====
        JPanel leftWrapper = new JPanel(new BorderLayout());
        leftWrapper.setBackground(GREEN);
        leftWrapper.setBorder(BorderFactory.createEmptyBorder(16, 16, 16, 16));
        leftWrapper.setPreferredSize(new Dimension(440, 540));

        File bgFile = findBackground();
        JPanel leftPanel = new JPanel(new GridBagLayout());
        leftPanel.setBackground(GREEN);

        if (bgFile != null) {
            Image img = new ImageIcon(bgFile.getAbsolutePath()).getImage();
            JLabel bgLabel = new JLabel() {
                @Override
                protected void paintComponent(Graphics g) {
                    super.paintComponent(g);
                    g.drawImage(img, 0, 0, getWidth(), getHeight(), this);
                }
            };
            bgLabel.setLayout(new GridBagLayout());
            bgLabel.setBorder(BorderFactory.createLineBorder(new Color(200, 230, 200), 2));

            JPanel cardWrapper = new JPanel(new GridBagLayout());
            cardWrapper.setOpaque(false);
            cardWrapper.setBorder(BorderFactory.createEmptyBorder(30, 20, 30, 20));
            cardWrapper.add(createWelcomeCard());
            bgLabel.add(cardWrapper);

            leftPanel.setLayout(new BorderLayout());
            leftPanel.add(bgLabel, BorderLayout.CENTER);
        } else {
            JPanel cardWrapper = new JPanel(new GridBagLayout());
            cardWrapper.setOpaque(false);
            cardWrapper.setBorder(BorderFactory.createEmptyBorder(30, 20, 30, 20));
            cardWrapper.add(createWelcomeCard());
            leftPanel.add(cardWrapper);
        }
        leftWrapper.add(leftPanel, BorderLayout.CENTER);
        add(leftWrapper, BorderLayout.WEST);

        // ===== RIGHT PANEL: Login Form =====
        JPanel rightPanel = new JPanel(new GridBagLayout());
        rightPanel.setBackground(new Color(245, 247, 250));
        rightPanel.setBorder(BorderFactory.createEmptyBorder(20, 30, 20, 30));

        JPanel form = new JPanel(new GridBagLayout());
        form.setBackground(Color.WHITE);
        form.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(200, 220, 200)),
                BorderFactory.createEmptyBorder(25, 30, 25, 30)
        ));

        GridBagConstraints gc = new GridBagConstraints();
        gc.insets = new Insets(8, 8, 8, 8);
        gc.fill = GridBagConstraints.HORIZONTAL;
        gc.gridx = 0; gc.gridy = 0; gc.gridwidth = 2;

        // Logo above "Welcome back" in the form
        JLabel formLogo = new JLabel(new ImageIcon(Theme.logo(56)));
        formLogo.setHorizontalAlignment(SwingConstants.CENTER);
        form.add(formLogo, gc);

        gc.gridy++;
        JLabel heading = new JLabel("Welcome back");
        heading.setFont(new Font("SansSerif", Font.BOLD, 26));
        heading.setForeground(GREEN);
        form.add(heading, gc);

        gc.gridy++;
        JLabel subHeading = new JLabel("Sign in to Imizi Fresh");
        subHeading.setFont(new Font("SansSerif", Font.PLAIN, 14));
        subHeading.setForeground(Color.GRAY);
        form.add(subHeading, gc);

        gc.gridwidth = 1;

        gc.gridy++;
        form.add(new JLabel("Email"), gc);
        gc.gridx = 1;
        form.add(email, gc);

        gc.gridx = 0; gc.gridy++;
        form.add(new JLabel("Password"), gc);
        gc.gridx = 1;
        form.add(password, gc);

        gc.gridx = 0; gc.gridy++;
        form.add(new JLabel("Name (new account)"), gc);
        gc.gridx = 1;
        form.add(name, gc);

        gc.gridx = 0; gc.gridy++;
        form.add(new JLabel("Role (new account)"), gc);
        gc.gridx = 1;
        form.add(role, gc);

        gc.gridx = 0; gc.gridy++; gc.gridwidth = 2;
        JPanel buttons = new JPanel(new GridLayout(1, 2, 10, 0));
        buttons.setBackground(Color.WHITE);
        buttons.add(register);
        buttons.add(signIn);
        form.add(buttons, gc);

        rightPanel.add(form);
        add(rightPanel, BorderLayout.CENTER);

        setIconImage(Theme.logo(64));
        getRootPane().setDefaultButton(signIn);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(960, 620);
        setLocationRelativeTo(null);
    }

    private File findBackground() {
        File[] candidates = {
            new File("bg.jpg"),
            new File("bg.JPG"),
            new File("bg.jpeg"),
            new File("bg.png"),
            new File("src\\bg.jpg"),
            new File("C:\\Users\\nshim\\Downloads\\ImiziProject\\ImiziProject\\bg.jpg")
        };
        for (File f : candidates) {
            if (f.exists() && f.isFile()) return f;
        }
        return null;
    }

    private JPanel createWelcomeCard() {
        JPanel welcomeCard = new JPanel(new GridLayout(0, 1, 8, 8)) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setColor(new Color(15, 60, 25, 200));
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 20, 20);
                g2.dispose();
                super.paintComponent(g);
            }
        };
        welcomeCard.setOpaque(false);
        welcomeCard.setBorder(BorderFactory.createEmptyBorder(30, 30, 30, 30));

        // Logo above "Welcome to Imizi Fresh"
        JLabel logo = new JLabel(new ImageIcon(Theme.logo(64)), SwingConstants.CENTER);
        welcomeCard.add(logo);

        JLabel title = new JLabel("Welcome to Imizi Fresh", SwingConstants.CENTER);
        title.setFont(new Font("SansSerif", Font.BOLD, 24));
        title.setForeground(Color.WHITE);
        welcomeCard.add(title);

        JLabel sub = new JLabel("<html><center>Fresh fruits and vegetables,<br>delivered directly to your home.</center></html>", SwingConstants.CENTER);
        sub.setFont(new Font("SansSerif", Font.PLAIN, 14));
        sub.setForeground(new Color(225, 245, 225));
        welcomeCard.add(sub);

        return welcomeCard;
    }
}