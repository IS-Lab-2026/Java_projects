package ikimina;

import ikimina.controller.Controllers;
import ikimina.i18n.I18n;
import ikimina.i18n.Lang;
import ikimina.view.swing.LoginFrame;
import ikimina.view.swing.MainFrame;

import javax.swing.*;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

/** Desktop entry point: creates the controllers (which create the model) and opens the first view. */
public class App {

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try { UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName()); } catch (Exception ignored) { }
            Path folder = Paths.get(System.getProperty("user.home"), ".ikimina");
            rememberLanguage(folder.resolve("lang.txt"));
            Controllers c = ikimina.db.Storage.open(folder,
                    msg -> JOptionPane.showMessageDialog(null, msg, "Database", JOptionPane.WARNING_MESSAGE));
            showLogin(c);
        });
    }

    /** Loads the language chosen last time and saves every new choice. */
    private static void rememberLanguage(Path file) {
        try {
            if (Files.exists(file)) I18n.set(Lang.fromCode(new String(Files.readAllBytes(file)).trim()));
        } catch (Exception ignored) { }
        I18n.onChange(lang -> {
            try {
                Files.createDirectories(file.getParent());
                Files.write(file, lang.name().getBytes());
            } catch (Exception ignored) { }
        });
    }

    private static void showLogin(Controllers c) {
        new LoginFrame(c, () -> showMain(c), () -> showLogin(c)).show();
    }

    private static void showMain(Controllers c) {
        new MainFrame(c, () -> showLogin(c), () -> showMain(c)).show();
    }
}
