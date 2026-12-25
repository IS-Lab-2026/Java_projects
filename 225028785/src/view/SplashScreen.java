package view;
import javax.swing.*;
import java.awt.*;

public class SplashScreen extends JFrame {

    private JProgressBar progressBar;
    private Timer timer;
    private int progress = 0;

    public SplashScreen() {

        setTitle("CRUX");
        setSize(800, 450);
        setUndecorated(true);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        // Main background panel
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(Color.BLACK);

        // Animated GIF
        ImageIcon gif = new ImageIcon(
    getClass().getResource("/assets/crux.gif")
);        JLabel imageLabel = new JLabel(gif);
        imageLabel.setHorizontalAlignment(SwingConstants.CENTER);

        // Branding
        JLabel title = new JLabel("CRUX");
        title.setFont(new Font("Monospaced", Font.BOLD, 25));
        title.setForeground(new Color(0, 255, 100));
        title.setHorizontalAlignment(SwingConstants.CENTER);

        JLabel subtitle = new JLabel("PASSWORD MANAGER");
        subtitle.setFont(new Font("Monospaced", Font.PLAIN, 14));
        subtitle.setForeground(Color.WHITE);
        subtitle.setHorizontalAlignment(SwingConstants.CENTER);

        // Branding panel
        JPanel brandingPanel = new JPanel(new GridLayout(2, 1));
        brandingPanel.setBackground(Color.BLACK);
        brandingPanel.add(title);
        brandingPanel.add(subtitle);

        // Loading bar
        progressBar = new JProgressBar(0, 100);
        progressBar.setValue(0);
        progressBar.setForeground(new Color(0, 255, 100));
        progressBar.setBackground(new Color(30, 30, 30));
        progressBar.setBorderPainted(false);

        JPanel bottomPanel = new JPanel(new BorderLayout(0, 10));
        bottomPanel.setBackground(Color.BLACK);
        bottomPanel.setBorder(
        BorderFactory.createEmptyBorder(20, 80, 30, 80));
        bottomPanel.add(progressBar, BorderLayout.CENTER);

        // Add everything
// Image section
JPanel imagePanel = new JPanel(new BorderLayout());
imagePanel.setBackground(Color.BLACK);
imagePanel.add(imageLabel, BorderLayout.CENTER);


// Middle section: GIF above branding
JPanel centerPanel = new JPanel(new BorderLayout());
centerPanel.setBackground(Color.BLACK);

centerPanel.add(imagePanel, BorderLayout.CENTER);
centerPanel.add(brandingPanel, BorderLayout.SOUTH);

// Add everything
panel.add(centerPanel, BorderLayout.CENTER);
panel.add(bottomPanel, BorderLayout.SOUTH);

add(panel);
        // Loading animation
        timer = new Timer(60, e -> {
            progress += 2;
            progressBar.setValue(progress);

            if (progress >= 100) {
                timer.stop();
                dispose();

                new TerminalUI();
            }
        });

        timer.start();
        setVisible(true);
    }
}
