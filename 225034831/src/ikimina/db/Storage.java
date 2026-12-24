package ikimina.db;

import ikimina.controller.Controllers;
import ikimina.model.Ledger;

import java.nio.file.Path;
import java.util.function.Consumer;

/**
 * Chooses where the desktop app keeps its data: the MySQL database from XAMPP when it can be reached,
 * otherwise the local file, so the program always starts.
 */
public final class Storage {
    private Storage() {}

    private static String status = "";

    /** Short text for window titles, for example "MySQL: ikimina @ localhost:3306" or "local file". */
    public static String status() { return status; }

    public static Controllers open(Path folder, Consumer<String> warn) {
        Path file = folder.resolve("data.ser");
        try {
            Database db = Database.connect(folder);
            Ledger ledger = db.load(file);
            status = db.description();
            return new Controllers(ledger);
        } catch (Throwable e) {
            status = "local file";
            Throwable root = e;
            while (root.getCause() != null && root.getCause() != root) root = root.getCause();
            String why = e.getMessage() != null ? e.getMessage() : root.toString();
            warn.accept("The database is not used, the program is working with the local file instead.\n\n" + why
                    + "\n\nTo use the database: open XAMPP, start MySQL, and put the JDBC driver (.jar) in the 'lib' folder. Then restart this program.");
            return new Controllers(file);
        }
    }
}
