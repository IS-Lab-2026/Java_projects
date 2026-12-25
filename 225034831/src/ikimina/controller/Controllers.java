package ikimina.controller;

import ikimina.model.Ledger;

import java.nio.file.Path;

/**
 * Creates the model and wires every controller to it. A view only needs this one object:
 * the desktop app and the Android app both start here.
 */
public final class Controllers {
    public final AuthController auth;
    public final MemberController members;
    public final ContributionController contributions;
    public final LoanController loans;
    public final FineController fines;
    public final ReportController reports;
    public final DashboardController dashboard;

    public Controllers(Path dataFile) { this(Ledger.load(dataFile)); }

    /** Wires the controllers to a model that was prepared elsewhere (for example one backed by a database). */
    public Controllers(Ledger ledger) {
        auth = new AuthController(ledger);
        members = new MemberController(ledger, auth);
        contributions = new ContributionController(ledger, auth);
        loans = new LoanController(ledger, auth);
        fines = new FineController(ledger, auth);
        reports = new ReportController(ledger, auth);
        dashboard = new DashboardController(ledger, auth);
    }
}
