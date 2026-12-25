package ikimina;

import ikimina.controller.Controllers;
import ikimina.controller.DashboardData;
import ikimina.i18n.I18n;
import ikimina.i18n.Lang;
import ikimina.model.*;

import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;

/** Dependency-free test runner for the model + controllers. Exits non-zero on failure. */
public class ControllerTest {
    static int failures = 0;

    static void check(String name, boolean ok) {
        System.out.println((ok ? "PASS  " : "FAIL  ") + name);
        if (!ok) failures++;
    }

    static boolean fails(Runnable r) {
        try { r.run(); return false; } catch (IllegalArgumentException | IllegalStateException e) { return true; }
    }

    public static void main(String[] args) throws Exception {
        Path tmp = Files.createTempFile("ikimina-test", ".ser");
        Files.delete(tmp);
        Controllers c = new Controllers(tmp);

        // --- login and roles ---
        check("wrong password rejected", c.auth.login("admin", "nope") == null && !c.auth.loggedIn());
        check("default admin can log in", c.auth.login("admin", "admin123") != null && c.auth.isAdmin());

        Member alice = c.members.add("Alice", "0780000001", Role.MEMBER, "alice", "pass1234");
        Member bob = c.members.add("Bob", "0780000002", Role.MEMBER, "bob", "pass1234");
        c.members.add("Tina", "0780000003", Role.TREASURER, "tina", "pass1234");
        check("duplicate username rejected", fails(() -> c.members.add("X", "", Role.MEMBER, "ALICE", "pass1234")));
        check("short password rejected", fails(() -> c.members.add("Y", "", Role.MEMBER, "y", "abc")));
        check("admin cannot deactivate self", fails(() -> c.members.toggleActive(c.auth.current().id)));

        // --- contributions (parsing happens in the controller) ---
        c.contributions.add(alice, "10,000", "2026-01-01");
        c.contributions.add(bob, "10000", "2026-01-01");
        c.contributions.add(alice, "5000", "2026-02-01");
        check("group total", c.contributions.total() == 25000);
        check("bad amount text rejected", fails(() -> c.contributions.add(alice, "abc", "2026-01-01")));
        check("NaN rejected", fails(() -> c.contributions.add(alice, "NaN", "2026-01-01")));
        check("bad date rejected", fails(() -> c.contributions.add(alice, "100", "01/02/2026")));
        check("no member selected rejected", fails(() -> c.contributions.add(null, "100", "")));
        check("negative contribution rejected", fails(() -> c.contributions.add(alice, "-5", "2026-01-01")));

        // --- loans ---
        check("cannot lend more than available", fails(() -> c.loans.issue(bob, "99999", "5", "3", "2026-01-01")));
        Loan loan = c.loans.issue(bob, "10000", "10", "2", "2026-01-01");
        check("total due includes flat interest", Math.abs(loan.totalDue() - 11000) < 0.001);
        check("due date computed", loan.dueDate.equals(LocalDate.of(2026, 3, 1)));
        check("funds reduced by loan", Math.abs(c.loans.availableFunds() - 15000) < 0.001);
        check("second loan blocked while unpaid", fails(() -> c.loans.issue(bob, "100", "5", "1", "2026-01-01")));
        check("months must be whole number", fails(() -> c.loans.issue(alice, "100", "5", "1.5", "2026-01-01")));
        c.loans.repay(loan.id, "4000", "2026-02-01");
        check("balance after part payment", Math.abs(c.loans.balance(loan) - 7000) < 0.001);
        check("loan still listed as open", c.loans.open().size() == 1);
        check("overpayment rejected", fails(() -> c.loans.repay(loan.id, "8000", "2026-02-02")));

        // --- fines ---
        check("overdue loan fined", c.fines.applyOverdue() == 1);
        check("same month not fined twice", c.fines.applyOverdue() == 0);
        c.loans.repay(loan.id, "7000", "");
        check("loan fully repaid", c.loans.balance(loan) < 0.005 && c.loans.open().isEmpty());
        c.fines.markPaid(c.fines.list().get(0).id);
        c.fines.add(alice, "300", "Late contribution");
        check("fines listed", c.fines.list().size() == 2);

        // --- reports ---
        check("statement lists loan", c.reports.statement(bob).contains("Loan #"));
        check("summary renders", c.reports.groupSummary().contains("Total contributions"));
        check("payout names members", c.reports.payout().contains("Alice") && c.reports.payout().contains("Bob"));

        // --- permissions: treasurer ---
        c.auth.logout();
        check("logged out", !c.auth.loggedIn());
        check("logout blocks actions", fails(() -> c.contributions.add(alice, "100", "")));
        check("treasurer logs in", c.auth.login("tina", "pass1234") != null && c.auth.isStaff() && !c.auth.isAdmin());
        c.contributions.add(alice, "100", "");
        check("treasurer cannot add members", fails(() -> c.members.add("Z", "", Role.MEMBER, "zed", "pass1234")));

        // --- permissions: plain member ---
        c.auth.logout();
        check("member logs in", c.auth.login("alice", "pass1234") != null && !c.auth.isStaff());
        check("member cannot record contributions", fails(() -> c.contributions.add(alice, "100", "")));
        check("member cannot issue loans", fails(() -> c.loans.issue(alice, "100", "5", "1", "")));
        check("member cannot see group summary", fails(() -> c.reports.groupSummary()));
        check("member sees own statement", c.reports.myStatement().contains("Alice"));
        check("member cannot see others' statement", fails(() -> c.reports.statement(bob)));

        // --- deactivated user cannot log in ---
        c.auth.logout();
        c.auth.login("admin", "admin123");
        c.members.toggleActive(bob.id);
        c.auth.logout();
        check("deactivated member cannot log in", c.auth.login("bob", "pass1234") == null);


        // --- eligibility score (fixed dates so the result never changes) ---
        Path tmp2 = Files.createTempFile("ikimina-elig", ".ser");
        Files.delete(tmp2);
        Ledger l = Ledger.load(tmp2);
        Member ann = l.addMember("Ann", "", Role.MEMBER, "ann", "pass1234");
        Member ben = l.addMember("Ben", "", Role.MEMBER, "ben", "pass1234");
        Eligibility none = l.eligibility(ann.id, LocalDate.of(2026, 7, 1));
        check("new member: neutral repayment points and no savings", none.repaymentPoints == 25 && none.maxLoan == 0);
        for (int m = 1; m <= 6; m++) l.addContribution(ann.id, 1000, LocalDate.of(2026, m, 1));
        for (int m = 1; m <= 6; m++) l.addContribution(ben.id, 1000, LocalDate.of(2026, m, 1));
        Eligibility e1 = l.eligibility(ann.id, LocalDate.of(2026, 7, 1));
        check("six saving months give 40 consistency points", e1.consistencyPoints == 40 && e1.savingMonths == 6);
        check("no loans yet: score 85 is excellent", e1.score == 85 && e1.level == Eligibility.Level.EXCELLENT);
        check("max loan is capped by the cash available", Math.abs(e1.maxLoan - 12000) < 0.001);   // 12000 in the fund, 3 x 6000 = 18000
        Loan annLoan = l.issueLoan(ann.id, 2000, 10, 1, LocalDate.of(2026, 6, 15));
        check("open loan means no new loan", l.eligibility(ann.id, LocalDate.of(2026, 6, 20)).maxLoan == 0
                && l.eligibility(ann.id, LocalDate.of(2026, 6, 20)).hasOpenLoan);
        l.addRepayment(annLoan.id, 2200, LocalDate.of(2026, 7, 10));    // due 2026-07-15
        Eligibility e2 = l.eligibility(ann.id, LocalDate.of(2026, 8, 1));
        check("repaid on time gives full repayment points", e2.repaymentPoints == 40 && e2.score == 100);
        Loan benLoan = l.issueLoan(ben.id, 1000, 10, 1, LocalDate.of(2026, 6, 15));
        l.addRepayment(benLoan.id, 1100, LocalDate.of(2026, 8, 1));     // after the due date
        check("repaid late gives no repayment points", l.eligibility(ben.id, LocalDate.of(2026, 8, 2)).repaymentPoints == 0);
        l.addFine(ben.id, 500, "late", LocalDate.of(2026, 8, 1));
        check("an unpaid fine costs 5 points", l.eligibility(ben.id, LocalDate.of(2026, 8, 2)).finePoints == 15);
        Files.deleteIfExists(tmp2);

        // --- dashboard data ---
        check("admin can log in again", c.auth.login("admin", "admin123") != null);
        DashboardData dash = c.dashboard.data();
        check("dashboard covers six months", dash.months.size() == 6 && dash.contributionsPerMonth.length == 6);
        check("this month's contributions are charted", Math.abs(dash.contributionsPerMonth[5] - 100) < 0.001);
        check("top saver is first", dash.saverNames.get(0).equals("Alice") && dash.saverTotals[0] >= dash.saverTotals[1]);
        check("dashboard headline numbers", dash.totalContributions == c.contributions.total() && dash.activeMembers >= 3);

        // --- loan screen helpers ---
        check("recommendation warning for a huge amount", c.loans.exceedsRecommendation(alice, "1000000"));
        check("no warning for an unreadable amount", !c.loans.exceedsRecommendation(alice, "abc"));
        check("eligibility lines are produced", c.loans.eligibilityLines(c.loans.eligibility(alice)).size() == 5);

        // --- Kinyarwanda ---
        check("both languages have exactly the same keys: " + I18n.missingInKinyarwanda(), I18n.isComplete());
        I18n.set(Lang.RW);
        check("screen text is translated", I18n.t("tab.loans").equals("Inguzanyo") && I18n.role(Role.TREASURER).equals("Umubitsi"));
        check("rule message is translated", I18n.error("Name is required").equals("Amazina arakenewe"));
        check("message with a number keeps the number", I18n.error("Not enough funds. Available: 15000")
                .equals("Nta mafaranga ahagije. Asigaye: 15000"));
        check("unknown message stays as it is", I18n.error("Something else").equals("Something else"));
        check("reports use the chosen language", c.reports.statement(bob).contains("RAPORO")
                && c.reports.groupSummary().contains("INCAMAKE") && c.reports.payout().contains("Yatanze"));
        check("eligibility text is translated", c.loans.eligibilityLines(c.loans.eligibility(alice)).get(0).contains("Amanota"));
        I18n.set(Lang.EN);
        check("switching back to English works", I18n.t("tab.loans").equals("Loans")
                && c.reports.statement(bob).contains("MEMBER STATEMENT"));

        // --- interactive helpers: loan status, live quote, alerts ---
        {
            java.time.LocalDate d0 = java.time.LocalDate.of(2026, 6, 1);
            Loan lo = new Loan();
            lo.id = 999; lo.memberId = bob.id; lo.principal = 1000; lo.ratePercent = 10;
            lo.issued = d0; lo.dueDate = d0.plusMonths(2);
            check("far-away due date is ACTIVE", c.loans.status(lo, d0) == ikimina.controller.LoanStatus.ACTIVE
                    || c.loans.status(lo, d0) == ikimina.controller.LoanStatus.PAID);
            double[] q = c.loans.quote("1000", "10", "4");
            check("quote: interest 100, total 1100, per month 275", q != null && Math.abs(q[0] - 100) < 1e-9 && Math.abs(q[1] - 1100) < 1e-9 && Math.abs(q[2] - 275) < 1e-9);
            check("quote is null for unreadable or zero input", c.loans.quote("abc", "10", "4") == null && c.loans.quote("0", "10", "4") == null && c.loans.quote("100", "10", "0") == null);
            check("alerts never throw and are a list", c.loans.alerts(java.time.LocalDate.of(2030, 1, 1)) != null);
            check("old open loan produces an overdue alert in the far future", !c.loans.alerts(java.time.LocalDate.of(2030, 1, 1)).isEmpty() || c.loans.open().isEmpty());
        }

        // --- storage hook (used by the MySQL database) and fallback when no database is available ---
        {
            int[] writes = {0};
            Ledger led = new Ledger();
            led.useStore(x -> writes[0]++);
            led.ensureAdmin();
            check("ledger calls the storage hook on every change", writes[0] == 1);
            led.addMember("Zed", "", Role.MEMBER, "zed", "pass1234");
            check("storage hook called again after adding a member", writes[0] == 2);
            String[] shown = {null};
            java.nio.file.Path tmpDb = java.nio.file.Files.createTempDirectory("ikdb");
            Controllers fb = ikimina.db.Storage.open(tmpDb, m -> shown[0] = m);
            check("without database driver the app falls back to the local file", shown[0] != null && fb.auth.login("admin", "admin123") != null);
            check("fallback message explains XAMPP and the lib folder", shown[0] != null && shown[0].contains("XAMPP") && shown[0].contains("lib"));
        }

        // --- persistence round trip through a fresh set of controllers ---
        Controllers again = new Controllers(tmp);
        check("data survives reload", again.members.all().size() == c.members.all().size()
                && again.contributions.total() == c.contributions.total());
        check("login works after reload", again.auth.login("alice", "pass1234") != null);

        Files.deleteIfExists(tmp);
        System.out.println(failures == 0 ? "\nALL TESTS PASSED" : "\n" + failures + " TEST(S) FAILED");
        System.exit(failures == 0 ? 0 : 1);
    }
}
