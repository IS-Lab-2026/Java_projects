package marketbridge;
import javax.swing.*;
import java.awt.*;

public class MarketBridgeDesign extends JFrame {

    public MarketBridgeDesign() {

        setTitle("Market Bridge");
        setSize(600, 450);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        JPanel background = new JPanel(new GridBagLayout());
        background.setBackground(new Color(19, 66, 99));

        JPanel card = new JPanel(new GridLayout(0, 1, 10, 10));
        card.setBackground(Color.WHITE);
        card.setBorder(
            BorderFactory.createEmptyBorder(30, 40, 30, 40)
        );

        JLabel title = new JLabel("MARKET BRIDGE");
        title.setForeground(new Color(23, 80, 99));
        title.setFont(new Font("Arial", Font.BOLD, 25));

        JLabel subtitle = new JLabel("Connect Buyers and Sellers");

        JTextField username = new JTextField(20);
        JPasswordField password = new JPasswordField(20);

        JButton login = new JButton("LOGIN");
        login.setBackground(new Color(38, 117, 201));
        login.setForeground(Color.WHITE);
        login.setFont(new Font("Arial", Font.BOLD, 15));
        login.setFocusPainted(false);

        card.add(title);
        card.add(subtitle);
        card.add(new JLabel("Username"));
        card.add(username);
        card.add(new JLabel("Password"));
        card.add(password);
        card.add(login);

        background.add(card);
        add(background);

        setVisible(true);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(
            () -> new MarketBridgeDesign()
        );
    }
}
