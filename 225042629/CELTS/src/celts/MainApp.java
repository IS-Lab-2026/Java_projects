package celts;

import javax.swing.*;

public class MainApp {
  public static void main(String[] args) {
    SwingUtilities.invokeLater(() -> new WelcomeFrame().setVisible(true));
  }
}
