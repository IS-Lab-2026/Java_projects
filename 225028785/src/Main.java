import javax.swing.SwingUtilities;
import view.SplashScreen;

public class Main {

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new SplashScreen());
    }
}
